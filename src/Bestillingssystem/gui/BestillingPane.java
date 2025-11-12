package Bestillingssystem.gui;

import Bestillingssystem.controller.Controller;
import Bestillingssystem.model.Bestilling;
import Bestillingssystem.model.Forestilling;
import Bestillingssystem.model.Kunde;
import Bestillingssystem.model.Plads;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.util.ArrayList;

public class BestillingPane extends GridPane {

    private final ListView<Plads> lvwPladser;
    private final DatePicker datePicker;
    private final ListView<Forestilling> lvwForestillinger;
    private final ListView<Kunde> lvwKunder;

    public BestillingPane(ListView<Forestilling> lvwForestillinger, ListView<Kunde> lvwKunder) {
        this.lvwForestillinger = lvwForestillinger;
        this.lvwKunder = lvwKunder;

        setPadding(new Insets(10));
        setHgap(10);
        setVgap(10);

        Label lblPladser = new Label("Pladser");
        add(lblPladser, 0, 0);

        lvwPladser = new ListView<>();
        lvwPladser.setItems(FXCollections.observableArrayList(Controller.getPladser()));
        lvwPladser.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        add(lvwPladser, 0, 1, 1, 5);
        lvwPladser.setPrefHeight(200);

        datePicker = new DatePicker();
        Button btnOpretBestilling = new Button("Opret bestilling");

        add(new Label("Dato"), 0, 6);
        add(datePicker, 0, 7);
        add(btnOpretBestilling, 0, 8);

        btnOpretBestilling.setOnAction(event -> opretBestillingAction());
    }

    private void opretBestillingAction() {
        Forestilling forestilling = lvwForestillinger.getSelectionModel().getSelectedItem();
        Kunde kunde = lvwKunder.getSelectionModel().getSelectedItem();
        LocalDate dato = datePicker.getValue();
        ArrayList<Plads> valgtePladser = new ArrayList<>(lvwPladser.getSelectionModel().getSelectedItems());

        if (forestilling == null || kunde == null || dato == null || valgtePladser.isEmpty()) {
            showError("Vælg forestilling, kunde, dato og mindst én plads før bestilling.");
            return;
        }

        Bestilling bestilling = Controller.opretBestillingMedPladser(forestilling, kunde, dato, valgtePladser);
        if (bestilling != null) {
            showInfo("Bestilling for " + kunde.getNavn() + " til " + forestilling.getNavn() +
                    " den " + dato + " er oprettet.");
        } else {
            showError("Bestilling kunne ikke oprettes. En eller flere pladser er ikke ledige på den valgte dato.");
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fejl");
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText("Bestilling oprettet!");
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
