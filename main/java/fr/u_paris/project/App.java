package fr.u_paris.project;


import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;
import javax.swing.*;

import fr.u_paris.project.Data.Network;
import fr.u_paris.project.Data.Stop;
import fr.u_paris.project.Data.Segment;

import fr.u_paris.project.idfm.IDFMNetworkExtractor;
import fr.u_paris.project.Horaire.horaireGenerator;
import fr.u_paris.project.Algo.Dijkstra;


public class App {
    private static final String UNSPECIFIED = "Unspecified";
    private static final String LOGO_NAME = "uparis_logo_rvb.png";
    private static final int HEIGHT = 256;
    private static final int WIDTH = HEIGHT;

    public static void main(String[] args) {
        boolean generateHoraires = Arrays.asList(args).contains("--time");
        boolean showInfo = Arrays.asList(args).contains("--info");
        boolean showGui = Arrays.asList(args).contains("--gui");
        boolean debugGraph = Arrays.asList(args).contains("--debug");

        if (showInfo) {
            printAppInfos(System.out);
            return;
        }

        String csvFile = "network.csv";
        IDFMNetworkExtractor.extract(new String[]{csvFile});

        if (generateHoraires) {
            horaireGenerator.main(new String[]{csvFile, "horaire.csv"});
        }

        Network network = new Network();
        Network.CreateFinal_NetworkFromCSV(csvFile, network);

        if (debugGraph) {
            network.printAdjacencyList();
        }

        if (showGui) {
            MainFX.launch(MainFX.class);
            return;
        }

        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("\n🚉 Quelle est la gare de départ ? ");
            String fromName = sc.nextLine().trim();
            System.out.print("🏁 Quelle est la gare d'arrivée ? ");
            String toName = sc.nextLine().trim();

            Stop s1 = findStopByName(network, fromName);
            Stop s2 = findStopByName(network, toName);

            if (s1 == null || s2 == null) {
                System.out.println("❌ Erreur : une ou les deux gares spécifiées n'existent pas dans le réseau.");
                return;
            }

            displayShortestPath(network, s1, s2);
        }
    }

    public static List<String> getFormattedShortestPaths(Network network, Stop s1, Stop s2) {
        List<String> output = new ArrayList<>();
        List<Segment> shortestPath = Dijkstra.dijkstra_dist(network, s1, s2);
        output.add("\n🧭 Le chemin le plus court de " + s1.getStopName() + " à " + s2.getStopName() + " :");
        for (Segment segment : shortestPath) {
            String mode = guessTransportType(segment.getLineName());
            output.add(String.format("  → %s [%ds, %.2fkm, %s: %s]",
                    segment.getDestination().getStopName(),
                    segment.getTime(),
                    segment.getDistance(),
                    mode,
                    segment.getLineName()));
        }

        List<Segment> shortestTimePath = Dijkstra.dijkstra_time(network, s1, s2, 8 * 3600);

        output.add("\n⏱️  Le chemin le plus rapide de " + s1.getStopName() + " à " + s2.getStopName() + " :");
        double totalTime = 0;
        for (Segment segment : shortestTimePath) {
            String mode = guessTransportType(segment.getLineName());
            output.add(String.format("  → %s [%ds, %.2fkm, %s: %s]",
                    segment.getDestination().getStopName(),
                    segment.getTime(),
                    segment.getDistance(),
                    mode,
                    segment.getLineName()));
            totalTime += segment.getTime();
        }
        output.add(String.format("\n🕒 Temps total estimé : %.1f secondes.", totalTime));
        return output;
    }

    private static Stop findStopByName(Network network, String name) {
        return network.getStops().stream()
                .filter(stop -> stop.getStopName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public static void displayShortestPath(Network network, Stop s1, Stop s2) {
        getFormattedShortestPaths(network, s1, s2).forEach(System.out::println);
    }

    private static String guessTransportType(String lineName) {
        if (lineName == null) return "Ligne";
        lineName = lineName.toUpperCase();
        if (lineName.startsWith("T")) return "Tramway";
        if (lineName.matches("[A-Z]")) return "Métro";
        if (lineName.matches("RER ?[A-E]")) return "RER";
        if (lineName.matches("\\d{1,4}")) return "Bus";
        return "Ligne";
    }

    public static void printAppInfos(PrintStream out) {
        Properties props = new Properties();
        try (InputStream is = App.class.getResourceAsStream("application.properties")) {
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de lire les informations de l'application", e);
        }

        out.println("Application: " + props.getProperty("app.name", UNSPECIFIED));
        out.println("Version: " + props.getProperty("app.version", UNSPECIFIED));
        out.println("By: " + props.getProperty("app.team", UNSPECIFIED));
    }

    private static Image getScaledImage(Image src, int w, int h) {
        BufferedImage resizedImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resizedImg.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(src, 0, 0, w, h, null);
        g2d.dispose();
        return resizedImg;
    }
}


//