package fr.u_paris.gla.project.io;

import fr.u_paris.gla.project.utils.Horaire;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.util.*;

public class HoraireGenerator {

    public static void main(String[] args) {
        LocalTime start = LocalTime.of(8, 30);
        LocalTime end = LocalTime.of(22, 0);
        int baseInterval = 8;

        if (args.length < 3) {
            System.err.println("Usage: HoraireGenerator <stops> <traces> <out> [--start=HH:mm] [--end=HH:mm] [--interval=N]");
            System.exit(1);
        }
        String stopsPath  = args[0];
        String tracesPath = args[1];
        String outPath    = args[2];

        // parser les options facultatives
        for (int i = 3; i < args.length; i++) {
            String a = args[i];
            if (a.startsWith("--start=")) {
                start = LocalTime.parse(a.substring(8), ScheduleFormat.getTimeFormatter());
            } else if (a.startsWith("--end=")) {
                end = LocalTime.parse(a.substring(6), ScheduleFormat.getTimeFormatter());
            } else if (a.startsWith("--interval=")) {
                baseInterval = Integer.parseInt(a.substring(11));
            } else {
                System.err.println("Option inconnue : " + a);
                System.exit(1);
            }
        }

        try {
            // 1. lire les données brutes
            Map<String, List<Integer>> tripSeqByLine = ScheduleFormat.readTripSequences(tracesPath);
            Map<String, Set<String>> stopsByLine      = readStops(stopsPath);

            // 2. construire la liste d’objets Horaire
            List<Horaire> horaires = buildHoraires(tripSeqByLine, stopsByLine, start, end, baseInterval);

            // 3. écrire le CSV
            writeCsv(outPath, horaires);

            System.out.println("✓ Fichier '" + outPath + "' généré.");
        } catch (IOException e) {
            System.err.println("Impossible de lire/écrire les fichiers : " + e.getMessage());
            System.exit(2);
        }
    }

    private static Map<String, Set<String>> readStops(String path) throws IOException {
        Map<String, Set<String>> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] v = line.split(";");
                if (v.length < 3) continue;  // skip malformed
                map.computeIfAbsent(v[0], k -> new HashSet<>())
                   .add(v[2].replace("\"", "").trim());
            }
        }
        return map;
    }

    private static List<Horaire> buildHoraires(
        Map<String, List<Integer>> tripSeqByLine,
        Map<String, Set<String>> stopsByLine,
        LocalTime start,
        LocalTime end,
        int baseInterval
    ) {
        List<Horaire> list = new ArrayList<>();
        int countChat = 0, countCour = 0;

        for (Map.Entry<String, Set<String>> entry : stopsByLine.entrySet()) {
            String ligne = entry.getKey();
            List<Integer> sequenceOrig = tripSeqByLine.get(ligne);
            if (sequenceOrig == null) {
                // remplace List.of() par Collections.emptyList()
                sequenceOrig = Collections.emptyList();
            }

            // 5. tri des terminus
            List<String> terminusList = new ArrayList<>(entry.getValue());
            Collections.sort(terminusList);

            for (String terminus : terminusList) {
                if (isSpecialStop(terminus)) continue;
                LocalTime t = start;
                int offset = 0;
                while (t.isBefore(end)) {
                    // 3. clonage + logique spéciale
                    List<Integer> seq = new ArrayList<>(sequenceOrig);
                    if ("Châtillon-Montrouge".equals(terminus)) {
                        seq = Collections.singletonList((countChat++ % 2 == 0) ? 1 : 2);
                    } else if ("La Courneuve - 8 Mai 1945".equals(terminus)) {
                        seq = Collections.singletonList((countCour++ % 2 == 0) ? 1 : 2);
                    }
                    list.add(new Horaire(ligne, seq, terminus, t));
                    t = t.plusMinutes(baseInterval + (++offset));
                }
            }
        }

        Collections.sort(list);
        return list;
    }

    private static void writeCsv(String outPath, List<Horaire> horaires) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(outPath))) {
            w.write("nomLigne;tripSequence;terminusDepart;heureDepart");
            w.newLine();
            for (Horaire h : horaires) {
                w.write(String.join(";",
                  h.getNomLigne(),
                  ScheduleFormat.formatTripSequence(h.getTripSequence()),
                  h.getTerminusDepart(),
                  h.getHeureDepart().format(ScheduleFormat.getTimeFormatter())
                ));
                w.newLine();
            }
        }
    }

    private static boolean isSpecialStop(String s) {
        return Arrays.asList("Danube","Place des Fêtes","Porte d'Auteuil").contains(s);
    }
}


/* Version Nis

package fr.u_paris.gla.project.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class HoraireGenerator {

    public static void main(String[] args) {
        String inputStopsFilePath = "src/main/resources/data/cleaned_stops.csv"; // Chemin vers le fichier des arrêts
        String inputTracesFilePath = "src/main/resources/data/cleaned_traces.csv"; // Chemin vers le fichier des traces
        String outputFilePath = "horaire.csv"; // Chemin vers le fichier de sortie

        try {
            Map<String, Set<String>> stopsByLine = new HashMap<>();
            Map<String, Set<String>> duplicateStopsByLine = new HashMap<>();
            readInputFiles(inputStopsFilePath, inputTracesFilePath, stopsByLine, duplicateStopsByLine);
            writeFile(outputFilePath, stopsByLine, duplicateStopsByLine);
            System.out.println("Fichier 'horaire.csv' créé avec succès.");
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Une erreur est survenue lors de la lecture ou de l'écriture des fichiers.");
        }
    }

    private static void readInputFiles(String stopsFilePath, String tracesFilePath, Map<String, Set<String>> stopsByLine, Map<String, Set<String>> duplicateStopsByLine) throws IOException {
        // Lire les arrêts à partir du fichier stops.csv
        try (BufferedReader br = new BufferedReader(new FileReader(stopsFilePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(";");
                String lineId = values[0];
                String stopName = values[2].replace("\"", "").trim();

                stopsByLine.putIfAbsent(lineId, new HashSet<>());
                if (!stopsByLine.get(lineId).add(stopName)) {
                    duplicateStopsByLine.putIfAbsent(lineId, new HashSet<>());
                    duplicateStopsByLine.get(lineId).add(stopName);
                }
            }
        }

        // Lire les traces à partir du fichier traces.csv (si nécessaire)
        // Ajouter une logique similaire pour gérer les traces si nécessaire
    }

    private static void writeFile(String filePath, Map<String, Set<String>> stopsByLine, Map<String, Set<String>> duplicateStopsByLine) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            generateSchedules(writer, stopsByLine, duplicateStopsByLine);
        }
    }

    private static void generateSchedules(FileWriter writer, Map<String, Set<String>> stopsByLine, Map<String, Set<String>> duplicateStopsByLine) throws IOException {
        LocalTime startTime = LocalTime.of(8, 30);
        LocalTime endTime = LocalTime.of(22, 0);

        int countChat = 0;
        int countCour = 0;

        for (Map.Entry<String, Set<String>> entry : stopsByLine.entrySet()) {
            String lineId = entry.getKey();
            Set<String> stops = entry.getValue();
            Set<String> duplicates = duplicateStopsByLine.getOrDefault(lineId, new HashSet<>());

            stops.removeAll(duplicates);

            int interval = 8;
            int temp = 1;
            for (String terminus : stops) {
                if (!isSpecialStop(terminus)) {
                    LocalTime time = startTime.plusMinutes(temp);
                    while (time.isBefore(endTime)) {
                        String valueColumn = "[0]";
                        if ("Châtillon-Montrouge".equals(terminus)) {
                            valueColumn = countChat % 2 == 0 ? "[1]" : "[2]";
                            countChat++;
                        }
                        if ("La Courneuve - 8 Mai 1945".equals(terminus)) {
                            valueColumn = countCour % 2 == 0 ? "[1]" : "[2]";
                            countCour++;
                        }
                        writer.write(lineId + "; " + valueColumn + "; " + terminus + "; " + time.toString() + ";\n");
                        time = time.plusMinutes(interval + temp);
                    }
                    temp++;
                }
            }
        }
    }

    private static boolean isSpecialStop(String terminus) {
        return terminus.equals("Danube") || terminus.equals("Place des Fêtes") || terminus.equals("Porte d'Auteuil");
    }
}

*/