package Bestillingssystem.gui;

import Bestillingssystem.controller.Controller;
import Bestillingssystem.model.Kunde;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class KundePane extends GridPane {

    private final ListView<Kunde> lvwKunder;
    private final TextField txfKundeNavn, txfKundeMobil;

    public KundePane() {
        setPadding(new Insets(10));
        setHgap(10);
        setVgap(10);

        Label lblKunder = new Label("Kunder");
        add(lblKunder, 0, 0);

        lvwKunder = new ListView<>();
        lvwKunder.setItems(FXCollections.observableArrayList(Controller.getKunder()));
        add(lvwKunder, 0, 1, 1, 5);
        lvwKunder.setPrefHeight(200);

        txfKundeNavn = new TextField();
        txfKundeMobil = new TextField();
        Button btnOpretKunde = new Button("Opret kunde");

        add(new Label("Kunde navn"), 0, 6);
        add(txfKundeNavn, 0, 7);
        add(new Label("Kunde mobil"), 0, 8);
        add(txfKundeMobil, 0, 9);
        add(btnOpretKunde, 0, 10);

        btnOpretKunde.setOnAction(event -> opretKundeAction());
    }

    public ListView<Kunde> getLvwKunder() {
        return lvwKunder;
    }

    private void opretKundeAction() {
        try {
            String navn = txfKundeNavn.getText().trim();
            String mobil = txfKundeMobil.getText().trim();
            if (navn.isEmpty() || mobil.isEmpty()) {
                showError("Navn og mobil må ikke være tomme.");
                return;
            }
            Controller.createKunde(navn, mobil);
            lvwKunder.setItems(FXCollections.observableArrayList(Controller.getKunder()));
            txfKundeNavn.clear();
            txfKundeMobil.clear();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fejl");
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
