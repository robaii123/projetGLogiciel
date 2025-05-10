package fr.u_paris.project.Algo;

import java.util.*;

import fr.u_paris.project.Data.Network;
import fr.u_paris.project.Data.Stop;
import fr.u_paris.project.Data.Segment;


public class Dijkstra {

    public static List<Segment> dijkstra_dist(Network network, Stop source, Stop destination) {
        Map<Stop, Double> distances = new HashMap<>();
        Map<Stop, Boolean> visited = new HashMap<>();
        Map<Stop, Segment> previousSegment = new HashMap<>();
        PriorityQueue<Stop> pq = new PriorityQueue<>(Comparator.comparingDouble(distances::get));

        for (Stop stop : network.getStops()) {
            distances.put(stop, Double.MAX_VALUE);
            visited.put(stop, false);
        }
        distances.put(source, 0.0);
        pq.add(source);

        while (!pq.isEmpty()) {
            Stop current = pq.poll();
            visited.put(current, true);

            if (current.equals(destination)) break;

            for (Segment seg : network.getAdjacencyList().get(current)) {
                Stop neighbor = seg.getDestination();
                if (!visited.get(neighbor)) {
                    double newDistance = distances.get(current) + seg.getDistance();
                    if (newDistance < distances.get(neighbor)) {
                        distances.put(neighbor, newDistance);
                        pq.add(neighbor);
                        previousSegment.put(neighbor, seg);
                    }
                }
            }
        }

        List<Segment> path = new ArrayList<>();
        Stop step = destination;
        while (previousSegment.containsKey(step)) {
            Segment seg = previousSegment.get(step);
            path.add(seg);
            step = seg.getSource();
        }
        Collections.reverse(path);
        return path;
    }

    public static List<Segment> dijkstra_time(Network network, Stop source, Stop destination, double startTime) {
        Map<Stop, Double> arrivalTimes = new HashMap<>();
        Map<Stop, Boolean> visited = new HashMap<>();
        Map<Stop, Segment> previousSegment = new HashMap<>();
        PriorityQueue<Stop> pq = new PriorityQueue<>(Comparator.comparingDouble(arrivalTimes::get));

        for (Stop stop : network.getStops()) {
            arrivalTimes.put(stop, Double.MAX_VALUE);
            visited.put(stop, false);
        }
        arrivalTimes.put(source, startTime);
        pq.add(source);

        while (!pq.isEmpty()) {
            Stop current = pq.poll();
            visited.put(current, true);

            if (current.equals(destination)) break;

            for (Segment seg : network.getAdjacencyList().get(current)) {
                Stop neighbor = seg.getDestination();
                if (!visited.get(neighbor)) {
                    double penalty = 0.0;
                    if (previousSegment.containsKey(current)) {
                        Segment prev = previousSegment.get(current);
                        if (!prev.getLineName().equals(seg.getLineName())) {
                            penalty = 120.0;
                        }
                    }
                    double arrivalTime = arrivalTimes.get(current) + seg.getTime() + penalty;
                    if (arrivalTime < arrivalTimes.get(neighbor)) {
                        arrivalTimes.put(neighbor, arrivalTime);
                        pq.add(neighbor);
                        previousSegment.put(neighbor, seg);
                    }
                }
            }
        }

        List<Segment> path = new ArrayList<>();
        Stop step = destination;
        while (previousSegment.containsKey(step)) {
            Segment seg = previousSegment.get(step);
            path.add(seg);
            step = seg.getSource();
        }
        Collections.reverse(path);
        return path;
    }
}
