package Bestillingssystem.gui;

import Bestillingssystem.controller.Controller;
import Bestillingssystem.model.Forestilling;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;

public class ForestillingPane extends GridPane {

    private final ListView<Forestilling> lvwForestillinger;
    private final TextField txfNavn, txfStartDato, txfSlutDato;

    public ForestillingPane() {
        setPadding(new Insets(10));
        setHgap(10);
        setVgap(10);

        Label lblForestillinger = new Label("Forestillinger");
        add(lblForestillinger, 0, 0);

        lvwForestillinger = new ListView<>();
        lvwForestillinger.setItems(FXCollections.observableArrayList(Controller.getForestillinger()));
        add(lvwForestillinger, 0, 1, 1, 5);
        lvwForestillinger.setPrefHeight(200);

        txfNavn = new TextField();
        txfStartDato = new TextField();
        txfSlutDato = new TextField();
        Button btnOpretForestilling = new Button("Opret forestilling");

        add(new Label("Navn"), 0, 6);
        add(txfNavn, 0, 7);
        add(new Label("Start dato (YYYY-MM-DD)"), 0, 8);
        add(txfStartDato, 0, 9);
        add(new Label("Slut dato (YYYY-MM-DD)"), 0, 10);
        add(txfSlutDato, 0, 11);
        add(btnOpretForestilling, 0, 12);

        btnOpretForestilling.setOnAction(event -> opretForestillingAction());
    }

    public ListView<Forestilling> getLvwForestillinger() {
        return lvwForestillinger;
    }

    private void opretForestillingAction() {
        try {
            String navn = txfNavn.getText().trim();
            if (navn.isEmpty()) {
                showError("Navn må ikke være tomt.");
                return;
            }
            LocalDate startDato = LocalDate.parse(txfStartDato.getText().trim());
            LocalDate slutDato = LocalDate.parse(txfSlutDato.getText().trim());
            Controller.createForestilling(navn, startDato, slutDato);
            lvwForestillinger.setItems(FXCollections.observableArrayList(Controller.getForestillinger()));
            txfNavn.clear();
            txfStartDato.clear();
            txfSlutDato.clear();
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
