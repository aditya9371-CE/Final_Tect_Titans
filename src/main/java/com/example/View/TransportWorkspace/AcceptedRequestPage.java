package com.example.View.TransportWorkspace;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class AcceptedRequestPage {

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String TEXT_DARK = "#123426";
    private static final String TEXT_MUTED = "#4d6357";

    private final String orderId;
    private final Runnable onBackToDashboard;

    public AcceptedRequestPage(String orderId, Runnable onBackToDashboard) {
        this.orderId = (orderId == null || orderId.isBlank()) ? "—" : orderId.trim();
        this.onBackToDashboard = onBackToDashboard;
    }

    public ScrollPane getContent() {
        Button backBtn = new Button("←  Back to Dashboard");
        backBtn.setPadding(new Insets(10, 18, 10, 18));
        backBtn.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #047857, #10b981);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-border-color: #6ee7b7;" +
                "-fx-border-width: 1.2px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
        );
        backBtn.setOnAction(e -> {
            if (onBackToDashboard != null) onBackToDashboard.run();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statusBadge = new Label("ACCEPTED");
        statusBadge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #dcfce7;" +
                "-fx-text-fill: #166534;" +
                "-fx-border-color: #86efac;" +
                "-fx-border-width: 1.2px;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 14;" +
                "-fx-background-radius: 999px;" +
                "-fx-border-radius: 999px;"
        );

        HBox topBar = new HBox(12, backBtn, spacer, statusBadge);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Request Accepted");
        title.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_DARK + ";"
        );

        Label orderLbl = new Label("Order ID: " + orderId);
        orderLbl.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #047857;"
        );

        Label infoLbl = new Label("ही ऑर्डर Accept झाली आहे. पुढचा फ्लो सांग — मी तो या पेजमध्ये लगेच जोडून देतो.");
        infoLbl.setWrapText(true);
        infoLbl.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_MUTED + ";"
        );

        VBox card = new VBox(14, title, orderLbl, infoLbl);
        card.setPadding(new Insets(28));
        card.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #ecfdf5, #d1fae5);" +
                "-fx-border-color: #34d399;" +
                "-fx-border-width: 1.8px;" +
                "-fx-border-radius: 18px;" +
                "-fx-background-radius: 18px;"
        );
        DropShadow shadow = new DropShadow();
        shadow.setRadius(12);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(15, 23, 42, 0.08));
        card.setEffect(shadow);

        VBox content = new VBox(20, topBar, card);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scrollPane;
    }
}