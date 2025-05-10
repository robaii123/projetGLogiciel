package fr.u_paris.project.Data;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

import fr.u_paris.project.Algo.Dijkstra;


public class Network {
    private List<Line> All_Lines;
    private List<Stop> stops;
    private List<Segment> segments;
    private Map<Stop, List<Segment>> adjacencyList;

    public Network() {
        this.All_Lines = new ArrayList<>();
        this.stops = new ArrayList<>();
        this.segments = new ArrayList<>();
        this.adjacencyList = new HashMap<>();
    }

    public List<Line> getLines() {
        return All_Lines;
    }

    public List<Segment> getSegments() {
        return segments;
    }

    public List<Stop> getStops() {
        return stops;
    }

    public void addStop(Stop stop) {
        stops.add(stop);
    }

    public void addSegment(Segment segment) {
        segments.add(segment);
    }

    public Map<Stop, List<Segment>> getAdjacencyList() {
        return this.adjacencyList;
    }

    public void printAdjacencyList() {
        for (Stop stop : adjacencyList.keySet()) {
            System.out.print(stop.getStopName() + ":\n");
            List<Segment> segs = adjacencyList.get(stop);
            for (Segment segment : segs) {
                System.out.println("\t(" + segment.getDestination().getStopName() + ", " + segment.getTime() + "s, " + segment.getDistance() + "km, opéré par la ligne: " + segment.getLineName() + ")");
            }
            System.out.println();
        }
    }

    public static int convertToSec(int minutes, int seconds) {
        return minutes * 60 + seconds;
    }

    public static Line getOrCreateLine(Network Final_Network, String LineName) {
        for (Line l : Final_Network.All_Lines) {
            if (l.getLineName().equals(LineName)) {
                return l;
            }
        }
        Line NewLine = new Line(LineName);
        Final_Network.All_Lines.add(NewLine);
        return NewLine;
    }

    public static Stop getOrCreateStop(Network Final_Network, String name, double latitude, double longitude, Line Line) {
        Stop newStop = new Stop(name, latitude, longitude);
        for (Stop s : Line.getLineStops()) {
            if (s.getStopName().equals(name)) {
                return s;
            }
        }
        Line.addLineStop(newStop);
        boolean contains = false;
        for (Stop s : Final_Network.getStops()) {
            if (s.getStopName().equals(name)) {
                contains = true;
            }
        }
        if (!contains) {
            Final_Network.addStop(newStop);
            List<Segment> segmentList = new ArrayList<>();
            Final_Network.adjacencyList.put(newStop, segmentList);
        }
        return newStop;
    }

    public static void CreateFinal_NetworkFromCSV(String filename, Network Final_Network) {
        String line = "";
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 8) {
                    String lineName = parts[0].trim().replace("\"", "");
                    String sourceName = parts[2].trim().replace("\"", "");
                    String[] coordinatesSourceArray = parts[3].trim().replace("\"", "").split(",");
                    double sourceLatitude = Double.parseDouble(coordinatesSourceArray[0].trim());
                    double sourceLongitude = Double.parseDouble(coordinatesSourceArray[1].trim());
                    String destinationName = parts[4].trim().replace("\"", "");
                    String[] coordinatesDestArray = parts[5].trim().replace("\"", "").split(",");
                    double destinationLatitude = Double.parseDouble(coordinatesDestArray[0].trim());
                    double destinationLongitude = Double.parseDouble(coordinatesDestArray[1].trim());
                    String[] timeParts = parts[6].trim().split(":");
                    int minutes = Integer.parseInt(timeParts[0].replace("\"", ""));
                    int seconds = Integer.parseInt(timeParts[1].replace("\"", ""));
                    int time = convertToSec(minutes, seconds);
                    double distance = Double.parseDouble(parts[7].trim().replace("\"", ""));

                    Line net_line = getOrCreateLine(Final_Network, lineName);
                    Stop source = getOrCreateStop(Final_Network, sourceName, sourceLatitude, sourceLongitude, net_line);
                    Stop destination = getOrCreateStop(Final_Network, destinationName, destinationLatitude, destinationLongitude, net_line);

                    Segment segment = new Segment(source, destination, time, distance, lineName);
                    net_line.addLineLink(segment);
                    Final_Network.addSegment(segment);
                    Final_Network.adjacencyList.get(source).add(segment);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
