package Bestillingssystem.gui;

import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;

public class ForestillingKundePane extends GridPane {

    public ForestillingKundePane() {
        setPadding(new Insets(10));
        setHgap(10);
        setVgap(10);

        ForestillingPane forestillingPane = new ForestillingPane();
        add(forestillingPane, 0, 0);

        KundePane kundePane = new KundePane();
        add(kundePane, 1, 0);

        StatistikPane statistikPane = new StatistikPane(
                forestillingPane.getLvwForestillinger(),
                kundePane.getLvwKunder()
        );

        BestillingPane bestillingPane = new BestillingPane(
                forestillingPane.getLvwForestillinger(),
                kundePane.getLvwKunder(),
                statistikPane
        );
        add(bestillingPane, 2, 0);
        add(statistikPane, 3, 0);

        setPrefWidth(1200);
        setPrefHeight(450);
    }
}
