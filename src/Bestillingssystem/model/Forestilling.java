package Bestillingssystem.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Forestilling {
    private final String navn;
    private final LocalDate startDato;
    private final LocalDate slutDato;
    private final ArrayList<Bestilling> bestillinger = new ArrayList<>();

    public Forestilling(String navn, LocalDate startDato, LocalDate slutDato) {
        this.navn = navn;
        this.startDato = startDato;
        this.slutDato = slutDato;
    }

    public String getNavn() { return navn; }
    public LocalDate getStartDato() { return startDato; }
    public LocalDate getSlutDato() { return slutDato; }

    public ArrayList<Bestilling> getBestillinger() {
        return new ArrayList<>(bestillinger);
    }

    public java.util.Set<LocalDate> getDatoerMedBestillinger() {
        java.util.Set<LocalDate> datoer = new java.util.HashSet<>();
        for (Bestilling bestilling : bestillinger) {
            datoer.add(bestilling.getDato());
        }
        return datoer;
    }

    public void addBestilling(Bestilling bestilling) {
        if (!bestillinger.contains(bestilling)) {
            bestillinger.add(bestilling);
            bestilling.setForestilling(this);
        }
    }

    public boolean erPladsLedig(int række, int nr, LocalDate dato) {
        for (Bestilling bestilling : bestillinger) {
            if (bestilling.getDato().equals(dato)) {
                for (Plads plads : bestilling.getPladser()) {
                    if (plads.getRække() == række && plads.getNr() == nr) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public int antalBestiltePladserPåDag(LocalDate dato) {
        int antalPladser = 0;
        for (Bestilling bestilling : bestillinger) {
            if (bestilling.getDato().equals(dato)) {
                antalPladser += bestilling.getPladser().size();
            }
        }
        return antalPladser;
    }

    public LocalDate succesDato() {
        if (bestillinger.isEmpty()) {
            return null;
        }

        Map<LocalDate, Integer> pladserPerDato = new HashMap<>();
        for (Bestilling bestilling : bestillinger) {
            LocalDate dato = bestilling.getDato();
            int antalPladser = bestilling.getPladser().size();
            pladserPerDato.put(dato, pladserPerDato.getOrDefault(dato, 0) + antalPladser);
        }

        LocalDate succesDato = null;
        int maxAntal = -1;
        for (Map.Entry<LocalDate, Integer> entry : pladserPerDato.entrySet()) {
            if (entry.getValue() > maxAntal) {
                maxAntal = entry.getValue();
                succesDato = entry.getKey();
            }
        }
        return succesDato;
    }

    @Override
    public String toString() {
        return navn + " (fra " + startDato + " til  " + slutDato + ")";
    }
}
