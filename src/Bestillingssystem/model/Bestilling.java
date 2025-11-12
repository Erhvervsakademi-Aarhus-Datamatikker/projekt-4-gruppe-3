package Bestillingssystem.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Bestilling {
    private final LocalDate dato;

    // relationer
    private Forestilling forestilling;
    private Kunde kunde;
    private final List<Plads> pladser = new ArrayList<>();

    public Bestilling(LocalDate dato) {
        this.dato = dato;
    }

    public LocalDate getDato() {
        return dato;
    }

    // --- relationer ---
    public Forestilling getForestilling() {
        return forestilling;
    }

    public void setForestilling(Forestilling forestilling) {
        this.forestilling = forestilling;
    }

    public Kunde getKunde() {
        return kunde;
    }

    public void setKunde(Kunde kunde) {
        this.kunde = kunde;
        if (!kunde.getBestillinger().contains(this)) {
            kunde.addBestilling(this);
        }
    }

    public List<Plads> getPladser() {
        return new ArrayList<>(pladser);
    }

    public void addPlads(Plads plads) {
        if (!pladser.contains(plads)) {
            pladser.add(plads);
        }
    }

    public int samletPris() {
        int samletPris = 0;
        for (Plads plads : pladser) {
            samletPris += plads.getPris();
        }
        return samletPris;
    }
}
