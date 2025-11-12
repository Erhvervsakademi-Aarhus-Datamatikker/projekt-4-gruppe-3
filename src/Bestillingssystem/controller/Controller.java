package Bestillingssystem.controller;

import Bestillingssystem.model.*;
import Bestillingssystem.storage.Storage;
import java.time.LocalDate;
import java.util.ArrayList;

public class Controller {

    // ---------- FORESTILLING ----------
    public static Forestilling createForestilling(String navn, LocalDate startDato, LocalDate slutDato) throws DuplicateException {
        String trimmedNavn = navn.trim();
        for (Forestilling forestilling : Storage.getForestillinger()) {
            if (forestilling.getNavn().equalsIgnoreCase(trimmedNavn)) {
                throw new DuplicateException("En forestilling med navnet '" + trimmedNavn + "' findes allerede.");
            }
        }

        Forestilling forestilling = new Forestilling(trimmedNavn, startDato, slutDato);
        Storage.addForestilling(forestilling);
        return forestilling;
    }

    // ---------- KUNDE ----------
    public static Kunde createKunde(String navn, String mobil) throws DuplicateException, IllegalArgumentException {
        String trimmedNavn = navn.trim();
        String trimmedMobil = mobil.trim();

        if (!trimmedMobil.matches("\\d{8}")) {
            throw new IllegalArgumentException("Mobilnummer er ugyldigt. Det skal bestå af præcis 8 tal.");
        }

        for (Kunde kunde : Storage.getKunder()) {
            if (kunde.getMobil().equals(trimmedMobil)) {
                throw new DuplicateException("En kunde med mobilnummeret '" + trimmedMobil + "' findes allerede.");
            }
        }

        Kunde kunde = new Kunde(trimmedNavn, trimmedMobil);
        Storage.addKunde(kunde);
        return kunde;
    }

    // ---------- PLADS ----------
    public static Plads createPlads(int række, int nr, int pris, PladsType pladsType) {
        Plads plads = new Plads(række, nr, pris, pladsType);
        Storage.addPlads(plads);
        return plads;
    }

    // ---------- GETTERS ----------
    public static ArrayList<Forestilling> getForestillinger() {
        return Storage.getForestillinger();
    }

    public static ArrayList<Kunde> getKunder() {
        return Storage.getKunder();
    }

    public static ArrayList<Plads> getPladser() {
        return Storage.getPladser();
    }

    // ---------- BESTILLING ----------
    public static Bestilling opretBestillingMedPladser(Forestilling forestilling, Kunde kunde, LocalDate dato, ArrayList<Plads> pladser) {

        // Tjek at datoen er indenfor perioden
        if (dato.isBefore(forestilling.getStartDato()) || dato.isAfter(forestilling.getSlutDato())) {
            return null;
        }

        // Tjek at ALLE pladser er ledige
        for (Plads plads : pladser) {
            if (!forestilling.erPladsLedig(plads.getRække(), plads.getNr(), dato)) {
                return null;
            }
        }

        // Opret bestilling
        Bestilling bestilling = new Bestilling(dato);
        bestilling.setForestilling(forestilling);
        bestilling.setKunde(kunde);
        for (Plads plads : pladser) {
            bestilling.addPlads(plads);
        }

        forestilling.addBestilling(bestilling);
        kunde.addBestilling(bestilling);

        return bestilling;
    }
}
