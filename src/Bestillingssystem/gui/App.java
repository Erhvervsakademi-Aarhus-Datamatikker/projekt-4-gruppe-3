package Bestillingssystem.gui;

import Bestillingssystem.controller.Controller;
import Bestillingssystem.controller.DuplicateException;
import Bestillingssystem.model.*;
import Bestillingssystem.storage.Storage;
import javafx.application.Application;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static Bestillingssystem.controller.Controller.createForestilling;

public class App {

    public static void initStorage() throws DuplicateException {

        //Forestillinger
        Forestilling evita = Controller.createForestilling("Evita", LocalDate.of(2023, 8, 10), LocalDate.of(2023, 8, 20));
        Forestilling lykkePer = Controller.createForestilling("Lykke Per", LocalDate.of(2023, 9, 1), LocalDate.of(2023, 9, 10));
        Forestilling chess = Controller.createForestilling("Chess", LocalDate.of(2023, 8, 21), LocalDate.of(2023, 8, 30));

        //Kunder
        Kunde andersHansen = Controller.createKunde("Anders Hansen", "11223344");
        Kunde peterJensen = Controller.createKunde("Peter Jensen", "12345678");
        Kunde nielsMadsen = Controller.createKunde("Niels Madsen", "12341234");

        //Pladser
        Plads p1Gul = Controller.createPlads(1, 1, 500, PladsType.STANDARD);
        Plads p2BlåEkstraBen = Controller.createPlads(10, 10, 400, PladsType.EKSTRABEN);
        Plads p3GrønKøreStol = Controller.createPlads(11, 10, 450, PladsType.KØRESTOL);

        // Opret bestillinger
        ArrayList<Plads> pladser1 = new ArrayList<>();
        pladser1.add(p1Gul);
        Controller.opretBestillingMedPladser(evita, andersHansen, LocalDate.of(2023, 8, 15), pladser1);

        ArrayList<Plads> pladser2 = new ArrayList<>();
        pladser2.add(p2BlåEkstraBen);
        pladser2.add(p3GrønKøreStol);
        Controller.opretBestillingMedPladser(evita, peterJensen, LocalDate.of(2023, 8, 16), pladser2);

        ArrayList<Plads> pladser3 = new ArrayList<>();
        Plads p4 = Controller.createPlads(2, 2, 500, PladsType.STANDARD);
        pladser3.add(p4);
        Controller.opretBestillingMedPladser(evita, andersHansen, LocalDate.of(2023, 8, 16), pladser3);
    }

    public static void testPrint() {
        System.out.println("=== Forestillinger ===");
        for (Forestilling forestilling : Storage.getForestillinger()) {
            System.out.println("Forestilling: " + forestilling.getNavn() + " (" + forestilling.getStartDato() + " - " + forestilling.getSlutDato() + ")");
            for (Bestilling bestilling : forestilling.getBestillinger()) {
                System.out.println("  Bestilling d. " + bestilling.getDato() + " af kunde: " + bestilling.getKunde().getNavn());
                for (Plads plads : bestilling.getPladser()) {
                    System.out.println("    Plads: række " + plads.getRække() + ", nr " + plads.getNr() + ", pris " + plads.getPris() + ", type " + plads.getPladsType());
                }
            }
        }

        System.out.println("\n=== Kunder ===");
        for (Kunde kunde : Storage.getKunder()) {
            System.out.println("Kunde: " + kunde.getNavn() + " (" + kunde.getMobil() + ")");
            for (Bestilling bestilling : kunde.getBestillinger()) {
                System.out.println("  Har bestilling til: " + bestilling.getForestilling().getNavn());
            }
        }

        System.out.println("\n=== Pladser ===");
        for (Plads plads : Storage.getPladser()) {
            System.out.println("Plads: række " + plads.getRække() + ", nr " + plads.getNr() + ", pris " + plads.getPris() + ", type " + plads.getPladsType());
        }
    }

    public static void testOpgave7() {
        System.out.println("\n--- Forbedret Test af Opgave 7 ---");

        // Find test data
        Forestilling evita = Storage.getForestillinger().stream().filter(f -> f.getNavn().equals("Evita")).findFirst().orElse(null);
        Kunde anders = Storage.getKunder().stream().filter(k -> k.getNavn().equals("Anders Hansen")).findFirst().orElse(null);

        if (evita == null || anders == null) {
            System.out.println("Fejl: Kunne ikke finde test data (Evita eller Anders Hansen). Test afbrudt.");
            return;
        }

        // --- Test 1: Bestilling.samletPris() ---
        System.out.println("1) Tester Bestilling.samletPris()");
        Bestilling andersBestilling1 = anders.getBestillinger().get(0); // Første bestilling for Anders
        int forventetPris = 500;
        int faktiskPris = andersBestilling1.samletPris();
        System.out.println("   Forventet pris for Anders' første bestilling: " + forventetPris);
        System.out.println("   Faktisk pris: " + faktiskPris);
        System.out.println("   Test " + (faktiskPris == forventetPris ? "bestået" : "fejlet"));
        System.out.println();

        // --- Test 1b: Bestilling.samletPris() for multi-billet bestilling ---
        System.out.println("1b) Tester Bestilling.samletPris() for bestilling med flere billetter");
        Kunde peter = Storage.getKunder().stream().filter(k -> k.getNavn().equals("Peter Jensen")).findFirst().orElse(null);
        if (peter == null) {
            System.out.println("   Fejl: Kunne ikke finde Peter Jensen. Test afbrudt.");
        } else {
            // Peter Jensen's first booking has two seats (p2BlåEkstraBen: 400, p3GrønKøreStol: 450)
            Bestilling peterBestilling = peter.getBestillinger().get(0);
            int forventetPrisMulti = 400 + 450; // 850
            int faktiskPrisMulti = peterBestilling.samletPris();
            System.out.println("   Forventet pris for Peter Jensens bestilling (flere billetter): " + forventetPrisMulti);
            System.out.println("   Faktisk pris: " + faktiskPrisMulti);
            System.out.println("   Test " + (faktiskPrisMulti == forventetPrisMulti ? "bestået" : "fejlet"));
        }
        System.out.println();

        // --- Test 2: Forestilling.antalBestiltePladserPåDag() ---
        System.out.println("2) Tester Forestilling.antalBestiltePladserPåDag()");
        LocalDate dato1 = LocalDate.of(2023, 8, 16);
        int forventetAntal1 = 3;
        int faktiskAntal1 = evita.antalBestiltePladserPåDag(dato1);
        System.out.println("   Antal bestilte pladser til Evita på " + dato1);
        System.out.println("   Forventet: " + forventetAntal1);
        System.out.println("   Faktisk: " + faktiskAntal1);
        System.out.println("   Test " + (faktiskAntal1 == forventetAntal1 ? "bestået" : "fejlet"));

        LocalDate dato2 = LocalDate.of(2023, 8, 17); // En dag uden bestillinger
        int forventetAntal2 = 0;
        int faktiskAntal2 = evita.antalBestiltePladserPåDag(dato2);
        System.out.println("\n   Antal bestilte pladser til Evita på " + dato2);
        System.out.println("   Forventet: " + forventetAntal2);
        System.out.println("   Faktisk: " + faktiskAntal2);
        System.out.println("   Test " + (faktiskAntal2 == forventetAntal2 ? "bestået" : "fejlet"));
        System.out.println();

        // --- Test 3: Forestilling.succesDato() ---
        System.out.println("3) Tester Forestilling.succesDato()");
        LocalDate forventetDato = LocalDate.of(2023, 8, 16);
        LocalDate faktiskDato = evita.succesDato();
        System.out.println("   Succesdato for Evita");
        System.out.println("   Forventet: " + forventetDato);
        System.out.println("   Faktisk: " + faktiskDato);
        System.out.println("   Test " + (forventetDato.equals(faktiskDato) ? "bestået" : "fejlet"));
        System.out.println();

        // --- Test 4: Kunde.bestiltePladserTilForestillingPådag() ---
        System.out.println("4) Tester Kunde.bestiltePladserTilForestillingPådag()");
        LocalDate dato3 = LocalDate.of(2023, 8, 16);
        System.out.println("   Anders Hansens bestilte pladser til Evita på " + dato3);
        List<Plads> andersPladser = anders.bestiltePladserTilForestillingPådag(evita, dato3);
        System.out.println("   Forventet antal pladser: 1");
        System.out.println("   Faktisk antal pladser: " + andersPladser.size());
        if (andersPladser.size() == 1) {
            System.out.println("   Faktisk plads: " + andersPladser.get(0));
            System.out.println("   Test bestået (antal er korrekt)");
        } else {
            System.out.println("   Test fejlet");
        }

        System.out.println("\n--- Test Slut ---");
    }

    public static void main(String[] args) throws DuplicateException {
        initStorage();
        testPrint();
        testOpgave7();
        Application.launch(Gui.class);
    }
}
