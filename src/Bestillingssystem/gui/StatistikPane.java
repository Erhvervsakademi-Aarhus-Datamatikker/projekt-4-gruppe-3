package Bestillingssystem.gui;

import Bestillingssystem.model.Forestilling;
import Bestillingssystem.model.Kunde;
import Bestillingssystem.model.Plads;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.util.List;

public class StatistikPane extends GridPane {

    private final DatePicker datePicker;
    private final TextArea txaStatistik;
    private final ListView<Forestilling> lvwForestillinger;
    private final ListView<Kunde> lvwKunder;

    public StatistikPane(ListView<Forestilling> lvwForestillinger, ListView<Kunde> lvwKunder) {
        this.lvwForestillinger = lvwForestillinger;
        this.lvwKunder = lvwKunder;

        setPadding(new Insets(10));
        setHgap(10);
        setVgap(10);

        Label lblStatistik = new Label("Statistik");
        add(lblStatistik, 0, 0);

        add(new Label("Vælg dato"), 0, 1);
        datePicker = new DatePicker();
        add(datePicker, 0, 2);

        Button btnVisStatistik = new Button("Vis Statistik");
        add(btnVisStatistik, 0, 3);
        btnVisStatistik.setOnAction(event -> visStatistikAction());

        txaStatistik = new TextArea();
        txaStatistik.setEditable(false);
        txaStatistik.setPrefHeight(200);
        add(txaStatistik, 0, 4);
    }

    private void visStatistikAction() {
        Forestilling forestilling = lvwForestillinger.getSelectionModel().getSelectedItem();
        Kunde kunde = lvwKunder.getSelectionModel().getSelectedItem();
        LocalDate dato = datePicker.getValue();

        StringBuilder sb = new StringBuilder();

        if (forestilling != null) {
            sb.append("--- Forestilling: ").append(forestilling.getNavn()).append(" --- ");
            LocalDate succesDato = forestilling.succesDato();
            sb.append("Succesdato: ").append(succesDato != null ? succesDato : "N/A").append(" ");

            if (dato != null) {
                int antalPladser = forestilling.antalBestiltePladserPåDag(dato);
                sb.append("Antal bestilte pladser på ").append(dato).append(": ").append(antalPladser).append(" ");
            }
        }

        if (kunde != null && forestilling != null && dato != null) {
            sb.append("--- Kunde: ").append(kunde.getNavn()).append(" --- ");
            sb.append("Bestilte pladser til '").append(forestilling.getNavn()).append("' på ").append(dato).append(": ");
            List<Plads> pladser = kunde.bestiltePladserTilForestillingPådag(forestilling, dato);
            if (pladser.isEmpty()) {
                sb.append("  Ingen pladser bestilt. ");
            } else {
                for (Plads plads : pladser) {
                    sb.append("  - ").append(plads).append(" ");
                }
            }
        }

        txaStatistik.setText(sb.toString());
    }
}
