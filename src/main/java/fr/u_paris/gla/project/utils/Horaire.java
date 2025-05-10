package fr.u_paris.gla.project.utils;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import fr.u_paris.gla.project.io.ScheduleFormat;

public final class Horaire implements Comparable<Horaire> {
  private final String nomLigne;
  private final List<Integer> tripSequence;
  private final String terminusDepart;
  private final LocalTime heureDepart;

    public Horaire(String nomLigne,
                List<Integer> tripSequence,
                String terminusDepart,
                LocalTime heureDepart) {
    this.nomLigne = nomLigne;
    List<Integer> tmp = new ArrayList<>(tripSequence);
    this.tripSequence = Collections.unmodifiableList(tmp);
    this.terminusDepart = terminusDepart;
    this.heureDepart = heureDepart;
    }

  public String getNomLigne() { return nomLigne; }
  public List<Integer> getTripSequence() { return tripSequence; }
  public String getTerminusDepart() { return terminusDepart; }
  public LocalTime getHeureDepart() { return heureDepart; }

  @Override
  public String toString() {
    return String.format(
      "Ligne %s %s → %s à %s",
      nomLigne,
      tripSequence,
      terminusDepart,
      heureDepart.format(ScheduleFormat.getTimeFormatter())
    );
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Horaire)) return false;
    Horaire h = (Horaire) o;
    return nomLigne.equals(h.nomLigne)
        && tripSequence.equals(h.tripSequence)
        && terminusDepart.equals(h.terminusDepart)
        && heureDepart.equals(h.heureDepart);
  }

  @Override
  public int hashCode() {
    return Objects.hash(nomLigne, tripSequence, terminusDepart, heureDepart);
  }

  @Override
  public int compareTo(Horaire o) {
    return heureDepart.compareTo(o.heureDepart);
  }

  /** Construit un Horaire à partir d’une ligne CSV formatée “nomLigne;tripSequence;terminus;heure” */
  public static Horaire fromCSVLine(String csvLine) {
    String[] parts = csvLine.split(";");
    String nom = parts[ScheduleFormat.LINE_INDEX].trim();
    List<Integer> seq = ScheduleFormat.getTripSequence(
      parts[ScheduleFormat.TRIP_SEQUENCE_INDEX].trim());
    String term = parts[ScheduleFormat.TERMINUS_INDEX].trim();
    LocalTime time = LocalTime.parse(
      parts[ScheduleFormat.TIME_INDEX].trim(),
      ScheduleFormat.getTimeFormatter());
    return new Horaire(nom, seq, term, time);
  }
}

