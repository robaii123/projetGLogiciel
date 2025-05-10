package fr.u_paris.project.Data;

import fr.u_paris.project.Data.Stop;
import fr.u_paris.project.Algo.Dijkstra;


public class Segment {
    private Stop departure;
    private Stop arrival;
    private int duration; // in seconds
    private double distance; // in kilometers
    private String lineName;

    public Segment(Stop departure, Stop arrival, int duration, double distance, String lineName) {
        this.departure = departure;
        this.arrival = arrival;
        this.duration = duration;
        this.distance = distance;
        this.lineName = lineName;
    }

    // Getters
    public Stop getDeparture() { return departure; }
    public Stop getArrival() { return arrival; }
    public Stop getSource() { return departure; } // for compatibility with Link
    public Stop getDestination() { return arrival; }

    public int getDuration() { return duration; }
    public int getTime() { return duration; } // alias
    public double getDistance() { return distance; }

    public String getLineName() { return lineName; }
    public void setLineName(String lineName) { this.lineName = lineName; }

    @Override
    public String toString() {
        return "\n\nSegment: {\n" +
                "Line= " + lineName + "\n" +
                "Time= " + duration + " (sec)\n" +
                "Distance =" + distance + "km\n" +
                "\tFROM= " + departure + "\n" +
                "\tTO= " + arrival +
                "}\n";
    }
}
