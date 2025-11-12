package Bestillingssystem.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Kunde {
    private final String navn;
    private final String mobil;

    // relation til Bestilling
    private final List<Bestilling> bestillinger = new ArrayList<>();

    public Kunde(String navn, String mobil) {
        this.navn = navn;
        this.mobil = mobil;
    }

    public String getNavn() {
        return navn;
    }

    public String getMobil() {
        return mobil;
    }

    // relationsmetoder
    public List<Bestilling> getBestillinger() {
        return new ArrayList<>(bestillinger);
    }

    public void addBestilling(Bestilling bestilling) {
        if (!bestillinger.contains(bestilling)) {
            bestillinger.add(bestilling);
            bestilling.setKunde(this); // tovejs sammenhæng
        }
    }

    public List<Plads> bestiltePladserTilForestillingPådag(Forestilling forestilling, LocalDate dato) {
        List<Plads> bestiltePladser = new ArrayList<>();
        for (Bestilling bestilling : bestillinger) {
            if (bestilling.getForestilling().equals(forestilling) && bestilling.getDato().equals(dato)) {
                bestiltePladser.addAll(bestilling.getPladser());
            }
        }
        return bestiltePladser;
    }

    @Override
    public String toString() {
        return navn + " (" + mobil + ")";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        Kunde kunde = (Kunde) object;
        return java.util.Objects.equals(mobil, kunde.mobil);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(mobil);
    }
}
