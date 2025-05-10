package fr.u_paris.project.Horaire;

import java.io.*;
import java.time.LocalTime;
import java.util.*;

public class ScheduleGenerator {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: java ScheduleGenerator <input.csv> <output.csv>");
            return;
        }

        String inputFilePath = args[0];
        String outputFilePath = args[1];

        try {
            Map<String, String> terminusByLine = readTerminuses(inputFilePath);
            writeSchedule(outputFilePath, terminusByLine);
            System.out.println("Fichier 'horaire.csv' créé avec succès.");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erreur lors de la lecture ou de l'écriture des fichiers.");
        }
    }

    private static Map<String, String> readTerminuses(String filePath) throws IOException {
        Map<String, String> terminusByLine = new HashMap<>();
        Set<String> seenLines = new HashSet<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] values = line.split(";");
                if (values.length < 3) continue;

                String lineId = values[0].trim();
                if (seenLines.contains(lineId)) continue;

                String stopName = values[2].replace("\"", "").trim();
                terminusByLine.put(lineId, stopName);
                seenLines.add(lineId);
            }
        }

        return terminusByLine;
    }

    private static void writeSchedule(String filePath, Map<String, String> terminusByLine) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            LocalTime time = LocalTime.of(7, 0);
            LocalTime endTime = LocalTime.of(23, 0);

            while (!time.isAfter(endTime)) {
                for (Map.Entry<String, String> entry : terminusByLine.entrySet()) {
                    String lineId = entry.getKey();
                    String terminus = entry.getValue();
                    writer.write(String.format("%s; [0]; %s; %s;%n", lineId, terminus, time));
                }
                time = time.plusHours(1);
            }
        }
    }
}
