/**
 * 
 */
package fr.u_paris.gla.project.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;

/** A tool class for the schedule format.
 * 
 * @author Emmanuel Bigeon */
public final class ScheduleFormat {
    public static final int LINE_INDEX          = 0;
    public static final int TRIP_SEQUENCE_INDEX = 1;
    public static final int TERMINUS_INDEX      = 2;
    public static final int TIME_INDEX          = 3;

    /** Hidden constructor for tool class */
    private ScheduleFormat() {
        // Tool class
    }

    
    public static DateTimeFormatter getTimeFormatter() {
        return DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.LENIENT);
    }
    public static List<Integer> getTripSequence(String representation) {
        String s = representation.trim();
        // on retourne une liste vide Java 8-compatible si pas de séquence
        if (s.isEmpty() || s.equals("[]")) {
            return Collections.emptyList();
        }

        s = s.replaceAll("[\\[\\]\\s]", "");
        String[] tokens = s.split("[-,]");
        List<Integer> seq = new ArrayList<>();
        for (String tok : tokens) {
            if (tok.isEmpty()) continue;
            try {
                seq.add(Integer.parseInt(tok));
            } catch (NumberFormatException e) {
                System.err.println("jeton invalide dans getTripSequence : '" + tok + "'");
            }
        }
        return seq;
    }


    public static String formatTripSequence(List<Integer> seq) {
        if (seq.isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < seq.size(); i++) {
            sb.append(seq.get(i));
            if (i < seq.size() - 1) sb.append("-");
        }
        return sb.append("]").toString();
    }

    public static Map<String, List<Integer>> readTripSequences(String tracesCsvPath)
        throws IOException 
    {
        Map<String, List<Integer>> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(tracesCsvPath))) {

            // 1) Sauter la ligne de header
            br.readLine();

            String line;
            while ((line = br.readLine()) != null) {
                // 2) ignorer les lignes vides
                if (line.trim().isEmpty()) {
                    continue;
                }
                // 3) ignorer les lignes qui n'ont pas assez de colonnes
                String[] parts = line.split(";");
                if (parts.length <= TRIP_SEQUENCE_INDEX) {
                    System.err.println("Ignorée (colonnes insuffisantes) : " + line);
                    continue;
                }
                // 4) n’accepter que si la "séquence" a la forme [..]
                String repr = parts[TRIP_SEQUENCE_INDEX].trim();
                if (!repr.startsWith("[") || !repr.endsWith("]")) {
                    System.err.println("Ignorée (format de séquence invalide) : " + repr);
                    continue;
                }

                // Tout est OK : on parse
                String ligne = parts[LINE_INDEX].trim();
                map.put(ligne, getTripSequence(repr));
            }
        }
        return map;
    }


}
