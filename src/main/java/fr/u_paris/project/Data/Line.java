package fr.u_paris.project.Data;

import java.util.ArrayList;
import java.util.List;

public class Line {
    private String LineName;
    private List<Stop> LineStops;
    private List<Segment> LineLinks;

    public Line(String LineName) {
        this.LineName = LineName;
        this.LineStops = new ArrayList<>();
        this.LineLinks = new ArrayList<>();
    }

    public String getLineName() {
        return this.LineName;
    }

    public List<Stop> getLineStops() {
        return this.LineStops;
    }

    public void setLineStops(List<Stop> LineStops) {
        this.LineStops = LineStops;
    }

    public List<Segment> getLineLinks() {
        return this.LineLinks;
    }

    public void setLineLinks(List<Segment> LineLinks) {
        this.LineLinks = LineLinks;
    }

    public void addLineStop(Stop stop) {
        LineStops.add(stop);
    }

    public void addLineLink(Segment segment) {
        LineLinks.add(segment);
    }

    @Override
    public String toString() {
        return "{" +
            "LineStops='" + getLineStops() + "'" +
            "LineLinks='" + getLineLinks() + "'" +
            "}";
    }
}
