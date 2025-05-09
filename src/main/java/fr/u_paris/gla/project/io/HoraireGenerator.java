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

