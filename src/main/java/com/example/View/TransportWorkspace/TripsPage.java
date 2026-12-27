package com.example.View.TransportWorkspace;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

public class TripsPage {

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String TEXT_DARK = "#123426";
    private static final String TEXT_MUTED = "#4d6357";

    public ScrollPane getContent() {

        Label title = new Label("Milk Transport & Batch Management");
        title.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_DARK + ";");

        Label subTitle = new Label("Track trips, preserve source-batch links, and log destination quantities.");
        subTitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_MUTED + ";");

        VBox titleBox = new VBox(4, title, subTitle);
        titleBox.setPadding(new Insets(18, 24, 18, 24));
        titleBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #d1fae5, #e0f2fe, #ede9fe);" +
                "-fx-border-color: #7dd3fc;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;");
        titleBox.setEffect(softShadow(Color.rgb(14, 116, 144, 0.12)));

        // Search & filter bar
        TextField searchField = new TextField();
        searchField.setPromptText("Search trip ID, batch ID or vehicle...");
        searchField.setPrefWidth(295);
        searchField.setStyle(filterInputStyle("#93c5fd"));
        searchField.focusedProperty().addListener((obs, o, focused) ->
                searchField.setStyle(filterInputStyle(focused ? "#2563eb" : "#93c5fd")));

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("All Status", "In Transit", "Received (Variance)", "Completed");
        statusBox.setValue("All Status");
        statusBox.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-border-color: #c4b5fd;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 3 6 3 6;" +
                "-fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button newTripBtn = colorfulButton(
                "+  Create Trip",
                "linear-gradient(to right, #059669, #10b981)",
                "linear-gradient(to right, #047857, #059669)",
                "#ffffff",
                "#6ee7b7"
        );

        HBox filterBar = new HBox(12, searchField, statusBox, spacer, newTripBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(14));
        filterBar.setStyle(
                "-fx-background-color: linear-gradient(to right, #f0f9ff, #f5f3ff, #ecfdf5);" +
                "-fx-border-color: #93c5fd;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;");
        filterBar.setEffect(softShadow(Color.rgb(15, 23, 42, 0.08)));

        // Trip 1
        VBox trip1 = createTripCard(
                "TRIP-108",
                "CB-108-A",
                "Chandpur → Rampur → City Collection Center",
                "MH-12-CD-5678 (Insulated Tank 600L)",
                "06:30 AM",
                "08:05 AM",
                "Received (Variance)",
                new String[][] {
                    {"MB-401", "Laxman Yadav • Buffalo", "Req: 300 L  |  Col: 298.0 L  |  Pass (Fat 6.5%)"},
                    {"MB-402", "Anita Sharma • Cow", "Req: 180 L  |  Col: 180.0 L  |  Pass (Fat 4.2%)"}
                },
                "478.0 L",
                "478.0 L",
                "476.5 L",
                "-1.5 L",
                "Audit Note: 1.5 L transfer foam loss logged at hub weighbridge (original quantities preserved).",
                "Est: ₹850  |  Actual: ₹910",
                false,
                new String[]{"linear-gradient(to bottom right, #eff6ff, #dbeafe)", "#60a5fa", "#1e40af", "#bfdbfe"});

        // Trip 2
        VBox trip2 = createTripCard(
                "TRIP-109",
                "CB-109-M",
                "Bhavani → Kheda → City Hub (Kothrud)",
                "MH-12-AB-1234 (Can Carrier 400L)",
                "08:40 AM",
                "Pending",
                "In Transit",
                new String[][] {
                    {"MB-403", "Sita Devi • Buffalo", "Req: 150 L  |  Col: 150.0 L  |  Check at Hub"}
                },
                "150.0 L",
                "150.0 L",
                "Pending",
                "—",
                null,
                "Est: ₹620  |  Actual: Not logged",
                true,
                new String[]{"linear-gradient(to bottom right, #f5f3ff, #ede9fe)", "#a78bfa", "#5b21b6", "#ddd6fe"});

        VBox content = new VBox(20, titleBox, filterBar, trip1, trip2);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scrollPane;
    }

    private String filterInputStyle(String borderHex) {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: " + TEXT_DARK + ";" +
                "-fx-border-color: " + borderHex + ";" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 9 12 9 12;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;";
    }

    private VBox createTripCard(
            String tripId,
            String combinedBatch,
            String route,
            String vehicle,
            String departed,
            String arrived,
            String status,
            String[][] sourceBatches,
            String collectedQty,
            String dispatchedQty,
            String receivedQty,
            String discrepancy,
            String auditNote,
            String expenseText,
            boolean showRecordBtn,
            String[] theme) {

        Label idLbl = new Label(tripId);
        idLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 18.5px; -fx-font-weight: bold; -fx-text-fill: " + theme[2] + ";");

        Label batchPill = new Label("Combined Batch: " + combinedBatch);
        batchPill.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + theme[3] + ";" +
                "-fx-text-fill: " + theme[2] + ";" +
                "-fx-border-color: " + theme[1] + ";" +
                "-fx-border-width: 1.2px;" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 11 4 11;" +
                "-fx-background-radius: 999px;" +
                "-fx-border-radius: 999px;");

        Label statusBadge = makeStatusBadge(status);

        Region headSpacer = new Region();
        HBox.setHgrow(headSpacer, Priority.ALWAYS);

        Label timeLbl = new Label("Departed: " + departed + "  |  Arrived: " + arrived);
        timeLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        HBox headerRow = new HBox(10, idLbl, batchPill, statusBadge, headSpacer, timeLbl);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label routeLbl = new Label(route + "  •  " + vehicle);
        routeLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #334155;");

        Text lineageTitle = new Text("Source-Batch Lineage (Preserved when Combined)");
        lineageTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-fill: " + theme[2] + ";");

        VBox sourceList = new VBox(8);
        for (int i = 0; i < sourceBatches.length; i++) {
            String[] b = sourceBatches[i];
            sourceList.getChildren().add(createSourceBatchRow(b[0], b[1], b[2], i));
        }
        HBox.setHgrow(sourceList, Priority.ALWAYS);

        Label arrow = new Label("→");
        arrow.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #059669;");

        VBox tankBox = new VBox(
                5,
                new Label("Bulk Load: " + combinedBatch),
                new Label("Total: " + collectedQty),
                new Label(sourceBatches.length + " source IDs linked"));
        tankBox.setAlignment(Pos.CENTER);
        tankBox.setPadding(new Insets(14));
        tankBox.setPrefWidth(210);
        tankBox.getChildren().forEach(n -> {
            if (n instanceof Label l) {
                l.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #065f46;");
            }
        });
        tankBox.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #ecfdf5, #d1fae5);" +
                "-fx-border-color: #34d399;" +
                "-fx-border-width: 1.8px;" +
                "-fx-border-style: dashed;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");

        HBox lineageRow = new HBox(14, sourceList, arrow, tankBox);
        lineageRow.setAlignment(Pos.CENTER_LEFT);

        boolean hasVariance = !discrepancy.equals("—") && !discrepancy.equals("0.0 L");
        HBox qtyRow = new HBox(
                12,
                qtyBox("Collected Total", collectedQty, "#e0f2fe", "#7dd3fc", "#0369a1"),
                qtyBox("Dispatched", dispatchedQty, "#f0fdfa", "#5eead4", "#0f766e"),
                qtyBox("Hub Received", receivedQty, "#dcfce7", "#86efac", "#166534"),
                qtyBox("Discrepancy", discrepancy, hasVariance ? "#fef3c7" : "#f3e8ff", hasVariance ? "#f59e0b" : "#d8b4fe", hasVariance ? "#92400e" : "#6b21a8"));

        VBox card = new VBox(14, headerRow, routeLbl, lineageTitle, lineageRow, qtyRow);

        if (auditNote != null) {
            Label noteLbl = new Label(auditNote);
            noteLbl.setWrapText(true);
            noteLbl.setMaxWidth(Double.MAX_VALUE);
            noteLbl.setStyle(
                    "-fx-font-family: " + FONT_FAMILY + ";" +
                    "-fx-background-color: #fef3c7;" +
                    "-fx-border-color: #f59e0b;" +
                    "-fx-border-width: 1.4px;" +
                    "-fx-border-radius: 10px;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-padding: 10 14 10 14;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #92400e;");
            card.getChildren().add(noteLbl);
        }

        Label expLbl = new Label("Trip Expenses — " + expenseText);
        expLbl.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #9d174d;" +
                "-fx-background-color: #fce7f3;" +
                "-fx-border-color: #f9a8d4;" +
                "-fx-border-width: 1.2px;" +
                "-fx-padding: 6 12;" +
                "-fx-background-radius: 9px;" +
                "-fx-border-radius: 9px;");

        Region footSpacer = new Region();
        HBox.setHgrow(footSpacer, Priority.ALWAYS);

        HBox footer = new HBox(10, expLbl, footSpacer);
        footer.setAlignment(Pos.CENTER_LEFT);

        if (showRecordBtn) {
            Button recordBtn = colorfulButton(
                    "🧾  Record Hub Receipt",
                    "linear-gradient(to right, #2563eb, #0284c7)",
                    "linear-gradient(to right, #1d4ed8, #0369a1)",
                    "#ffffff",
                    "#93c5fd"
            );
            recordBtn.setOnAction(e -> System.out.println("Record receipt clicked for " + tripId));
            footer.getChildren().add(recordBtn);
        }

        card.getChildren().add(footer);
        card.setPadding(new Insets(20));
        String base =
                "-fx-background-color: " + theme[0] + ";" +
                "-fx-border-color: " + theme[1] + ";" +
                "-fx-border-width: 1.7px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;";
        String hover =
                "-fx-background-color: " + theme[0] + ";" +
                "-fx-border-color: " + theme[2] + ";" +
                "-fx-border-width: 2.3px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;";
        card.setStyle(base);
        card.setEffect(softShadow(Color.rgb(15, 23, 42, 0.08)));
        card.setOnMouseEntered(e -> { card.setStyle(hover); card.setTranslateY(-2.5); });
        card.setOnMouseExited(e -> { card.setStyle(base); card.setTranslateY(0); });
        return card;
    }

    private HBox createSourceBatchRow(String batchId, String farmerMilk, String details, int index) {
        String[][] rowThemes = {
                {"#ffffff", "#93c5fd", "#1d4ed8"},
                {"#ffffff", "#6ee7b7", "#047857"},
                {"#ffffff", "#f9a8d4", "#9d174d"}
        };
        String[] rt = rowThemes[index % rowThemes.length];

        Label idLbl = new Label(batchId);
        idLbl.setPrefWidth(78);
        idLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + rt[2] + ";");

        Label farmerLbl = new Label(farmerMilk);
        farmerLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label detailLbl = new Label(details);
        detailLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        HBox row = new HBox(10, idLbl, farmerLbl, sp, detailLbl);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(9, 13, 9, 13));
        row.setStyle(
                "-fx-background-color: " + rt[0] + ";" +
                "-fx-border-color: " + rt[1] + ";" +
                "-fx-border-width: 1.3px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;");
        return row;
    }

    private VBox qtyBox(String label, String value, String bgColor, String borderColor, String valueColor) {
        Text tLabel = new Text(label);
        tLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-fill: " + TEXT_MUTED + ";");

        Text tValue = new Text(value);
        tValue.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: " + valueColor + ";");

        VBox box = new VBox(4, tLabel, tValue);
        box.setPadding(new Insets(12));
        box.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.4px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private Label makeStatusBadge(String status) {
        String bg = "#e0e7ff";
        String fg = "#3730a3";
        String border = "#a5b4fc";

        if (status.equals("In Transit")) {
            bg = "#e0f2fe";
            fg = "#075985";
            border = "#7dd3fc";
        } else if (status.equals("Received (Variance)")) {
            bg = "#fef3c7";
            fg = "#92400e";
            border = "#fcd34d";
        } else if (status.equals("Completed")) {
            bg = "#dcfce7";
            fg = "#166534";
            border = "#86efac";
        }

        Label badge = new Label(status);
        badge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + bg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-border-color: " + border + ";" +
                "-fx-border-width: 1.2px;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 11 4 11;" +
                "-fx-background-radius: 999px;" +
                "-fx-border-radius: 999px;");
        return badge;
    }

    private Button colorfulButton(String text, String baseBg, String hoverBg, String fg, String borderColor) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(9, 16, 9, 16));
        String baseStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + baseBg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.2px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;";
        String hoverStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + hoverBg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-border-color: #ffffff;" +
                "-fx-border-width: 1.4px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;";
        btn.setStyle(baseStyle);
        btn.setEffect(softShadow(Color.rgb(15, 23, 42, 0.14)));

        btn.setOnMouseEntered(e -> {
            btn.setStyle(hoverStyle);
            btn.setScaleX(1.03);
            btn.setScaleY(1.03);
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(baseStyle);
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
        });
        return btn;
    }

    private DropShadow softShadow(Color color) {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(12);
        shadow.setOffsetY(4);
        shadow.setColor(color);
        return shadow;
    }
}