package Bestillingssystem.gui;

import Bestillingssystem.controller.Controller;
import Bestillingssystem.model.Forestilling;
import Bestillingssystem.model.Kunde;
import Bestillingssystem.model.Plads;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class StatistikPane extends GridPane {

    private final DatePicker datePicker;
    private final TextArea txaStatistik;
    private final ListView<Forestilling> lvwForestillinger;

    public StatistikPane(ListView<Forestilling> lvwForestillinger, ListView<Kunde> lvwKunder) {
        this.lvwForestillinger = lvwForestillinger;

        setPadding(new Insets(10));
        setHgap(10);
        setVgap(10);

        Label lblStatistik = new Label("Statistik");
        add(lblStatistik, 0, 0);

        add(new Label("Vælg dato"), 0, 1);
        datePicker = new DatePicker();
        datePicker.setDisable(true); // Deaktiveret indtil en forestilling er valgt
        add(datePicker, 0, 2);

        Button btnVisStatistik = new Button("Vis Statistik");
        add(btnVisStatistik, 0, 3);
        btnVisStatistik.setOnAction(event -> visStatistikAction());

        txaStatistik = new TextArea();
        txaStatistik.setEditable(false);
        txaStatistik.setPrefHeight(200);
        add(txaStatistik, 0, 4);

        // Listener for forestilling selection
        lvwForestillinger.getSelectionModel().selectedItemProperty().addListener((obs, old, newValue) -> updateUIForSelectedForestilling(newValue));
    }

    public void updateUIForSelectedForestilling(Forestilling forestilling) {
        if (forestilling != null) {
            datePicker.setDisable(false);
            datePicker.setValue(null); // Nulstil dato
            txaStatistik.clear(); // Ryd statistik når ny forestilling vælges

            Set<LocalDate> datoerMedBestillinger = forestilling.getDatoerMedBestillinger();

            // Begræns datoer til kun dem med bestillinger
            // Reset DayCellFactory to ensure a full refresh
            datePicker.setDayCellFactory(null);
            datePicker.setDayCellFactory(picker -> new DateCell() {
                @Override
                public void updateItem(LocalDate date, boolean empty) {
                    super.updateItem(date, empty);
                    setDisable(empty || !datoerMedBestillinger.contains(date));
                }
            });
        } else {
            datePicker.setDisable(true);
            datePicker.setValue(null);
            txaStatistik.clear();
        }
    }

    private void visStatistikAction() {
        Forestilling forestilling = lvwForestillinger.getSelectionModel().getSelectedItem();
        LocalDate dato = datePicker.getValue();

        StringBuilder sb = new StringBuilder();

        if (forestilling != null) {
            sb.append("--- Forestilling: ").append(forestilling.getNavn()).append(" ---\n");
            LocalDate succesDato = forestilling.succesDato();
            sb.append("Succesdato: ").append(succesDato != null ? succesDato : "N/A").append("\n");

            if (dato != null) {
                int antalPladser = forestilling.antalBestiltePladserPåDag(dato);
                sb.append("Antal bestilte pladser på ").append(dato).append(": ").append(antalPladser).append("\n\n");

                sb.append("--- Kunder med bestillinger på ").append(dato).append(" ---\n");
                boolean kunderFundet = false;
                for (Kunde kunde : Controller.getKunder()) {
                    List<Plads> pladser = kunde.bestiltePladserTilForestillingPådag(forestilling, dato);
                    if (!pladser.isEmpty()) {
                        kunderFundet = true;
                        sb.append(kunde.getNavn()).append(" (").append(kunde.getMobil()).append("):\n");
                        for (Plads plads : pladser) {
                            sb.append("  - ").append(plads).append("\n");
                        }
                    }
                }
                if (!kunderFundet) {
                    sb.append("Ingen kunder har bestillinger på denne dato.\n");
                }
            }
        }

        txaStatistik.setText(sb.toString());
    }
}
