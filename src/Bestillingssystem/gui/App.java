package Bestillingssystem.gui;

import Bestillingssystem.controller.Controller;
import Bestillingssystem.controller.DuplicateException;
import Bestillingssystem.controller.SeatNotAvailableException;
import Bestillingssystem.gui.Gui;
import Bestillingssystem.model.*;
import Bestillingssystem.storage.Storage;
import javafx.application.Application;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static Bestillingssystem.controller.Controller.createForestilling;

public class App {

    public static void initStorage() throws DuplicateException, SeatNotAvailableException {

        //Forestillinger
        Forestilling evita = Controller.createForestilling("Evita", LocalDate.of(2023, 8, 10), LocalDate.of(2023, 8, 20));
        Forestilling lykkePer = Controller.createForestilling("Lykke Per", LocalDate.of(2023, 9, 1), LocalDate.of(2023, 9, 10));
        Forestilling chess = Controller.createForestilling("Chess", LocalDate.of(2023, 8, 21), LocalDate.of(2023, 8, 30));

        //Kunder
        Kunde andersHansen = Controller.createKunde("Anders Hansen", "11223344");
        Kunde peterJensen = Controller.createKunde("Peter Jensen", "12345678");
        Kunde nielsMadsen = Controller.createKunde("Niels Madsen", "12341234");

        // Opret alle pladser i teatret
        Controller.opretAllePladser();

        // Opret et par test-bestillinger
        ArrayList<Plads> allePladser = Controller.getPladser();

        ArrayList<Plads> pladser1 = new ArrayList<>();
        pladser1.add(allePladser.get(10)); // Række 1, nr 11
        pladser1.add(allePladser.get(11)); // Række 1, nr 12

        ArrayList<Plads> pladser2 = new ArrayList<>();
        pladser2.add(allePladser.get(100)); // Række 6, nr 1
    }

    public static void testPrint() {
        // Fjernet for at undgå for meget output
    }

    public static void testOpgave7() {
        // TODO: Opdater testmetode til at afspejle de nye data
        System.out.println("Test af opgave 7 er deaktiveret og skal opdateres.");
    }

    public static void main(String[] args) throws DuplicateException, SeatNotAvailableException {
        initStorage();
        //testPrint();
        //testOpgave7();
        Application.launch(Gui.class);
    }
}
