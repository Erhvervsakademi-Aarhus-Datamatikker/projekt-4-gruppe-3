package Bestillingssystem.gui;

import Bestillingssystem.controller.Controller;
import Bestillingssystem.controller.SeatNotAvailableException;
import Bestillingssystem.model.Bestilling;
import Bestillingssystem.model.Forestilling;
import Bestillingssystem.model.Kunde;
import Bestillingssystem.model.Plads;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.util.ArrayList;

public class BestillingPane extends GridPane {

    private final ListView<Plads> lvwPladser;
    private final DatePicker datePicker;
    private final ListView<Forestilling> lvwForestillinger;
    private final ListView<Kunde> lvwKunder;
    private final Label lblTotalPris;
    private final StatistikPane statistikPane; // New field

    public BestillingPane(ListView<Forestilling> lvwForestillinger, ListView<Kunde> lvwKunder, StatistikPane statistikPane) { // Modified constructor
        this.lvwForestillinger = lvwForestillinger;
        this.lvwKunder = lvwKunder;
        this.statistikPane = statistikPane; // Assign new field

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
        datePicker.setDisable(true); // Deaktiveret indtil en forestilling er valgt

        Button btnOpretBestilling = new Button("Opret bestilling");

        add(new Label("Dato"), 0, 6);
        add(datePicker, 0, 7);

        HBox totalPrisBox = new HBox(5);
        totalPrisBox.getChildren().addAll(new Label("Total pris:"), lblTotalPris = new Label("0 kr"));
        add(totalPrisBox, 0, 8);

        add(btnOpretBestilling, 0, 9);

        // Listeners
        btnOpretBestilling.setOnAction(event -> opretBestillingAction());
        lvwForestillinger.getSelectionModel().selectedItemProperty().addListener((obs, old, newValue) -> updateUIForSelectedForestilling(newValue));
        lvwPladser.getSelectionModel().selectedItemProperty().addListener((obs, old, newValue) -> updateTotalPris());
    }

    private void updateUIForSelectedForestilling(Forestilling forestilling) {
        if (forestilling != null) {
            datePicker.setDisable(false);
            datePicker.setValue(null); // Nulstil dato
            // Begræns datoer til forestillingens periode
            datePicker.setDayCellFactory(picker -> new DateCell() {
                @Override
                public void updateItem(LocalDate date, boolean empty) {
                    super.updateItem(date, empty);
                    setDisable(empty || date.isAfter(forestilling.getSlutDato()) || date.isBefore(forestilling.getStartDato()));
                }
            });
        } else {
            datePicker.setDisable(true);
            datePicker.setValue(null);
        }
    }

    private void updateTotalPris() {
        int total = 0;
        for (Plads plads : lvwPladser.getSelectionModel().getSelectedItems()) {
            total += plads.getPris();
        }
        lblTotalPris.setText(total + " kr");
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

        try {
            Bestilling bestilling = Controller.opretBestillingMedPladser(forestilling, kunde, dato, valgtePladser);
            int samletPris = bestilling.samletPris();
            showInfo("Bestilling for " + kunde.getNavn() + " til " + forestilling.getNavn() +
                    " den " + dato + " er oprettet.\n\nSamlet pris: " + samletPris + " kr.");
            // Nulstil valg efter vellykket bestilling
            lvwPladser.getSelectionModel().clearSelection();
            datePicker.setValue(null);
            statistikPane.updateUIForSelectedForestilling(forestilling); // Call to update StatistikPane
        } catch (SeatNotAvailableException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fejl");
        alert.setHeaderText(null);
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
