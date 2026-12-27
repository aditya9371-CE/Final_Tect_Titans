package com.example.View.TransportWorkspace;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

public class TransportReportsPage {

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String TEXT_DARK = "#123426";
    private static final String TEXT_MUTED = "#4d6357";

    private VBox tabContainer;
    private Button selectedTab;

    public ScrollPane getContent() {

        Label title = new Label("Transport Planning & Reports");
        title.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_DARK + ";");

        Label subTitle = new Label("Plan routes, check vehicle utilization, and review estimated vs. actual expenses.");
        subTitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_MUTED + ";");

        VBox titleBox = new VBox(4, title, subTitle);

        Region headSpacer = new Region();
        HBox.setHgrow(headSpacer, Priority.ALWAYS);

        Button exportBtn = colorfulButton(
                "⬇  Export Date-wise Report",
                "linear-gradient(to right, #059669, #10b981)",
                "linear-gradient(to right, #047857, #059669)",
                "#ffffff",
                "#6ee7b7"
        );
        exportBtn.setOnAction(e -> System.out.println("Export report clicked (UI only)"));

        HBox headerRow = new HBox(14, titleBox, headSpacer, exportBtn);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.setPadding(new Insets(18, 24, 18, 24));
        headerRow.setStyle(
                "-fx-background-color: linear-gradient(to right, #d1fae5, #e0f2fe, #ede9fe);" +
                "-fx-border-color: #7dd3fc;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;");
        headerRow.setEffect(softShadow(Color.rgb(14, 116, 144, 0.12)));

        HBox kpiRow = new HBox(
                16,
                createKpiCard("Total Distance", "185 km", "linear-gradient(to bottom right, #eff6ff, #dbeafe)", "#60a5fa", "#1d4ed8"),
                createKpiCard("Milk Transported", "670 L", "linear-gradient(to bottom right, #ecfdf5, #d1fae5)", "#34d399", "#047857"),
                createKpiCard("Completed Trips", "12", "linear-gradient(to bottom right, #f5f3ff, #ede9fe)", "#a78bfa", "#5b21b6"),
                createKpiCard("Actual Expenses", "₹3,420", "linear-gradient(to bottom right, #fdf2f8, #fce7f3)", "#f472b6", "#9d174d"));

        Button routeTab = createTabButton("🗺  Route Planning", "#0284c7", "#7dd3fc");
        Button vehiclesTab = createTabButton("🚚  Vehicles", "#059669", "#6ee7b7");
        Button expensesTab = createTabButton("📊  Transport Expenses", "#7c3aed", "#c4b5fd");

        HBox tabBar = new HBox(10, routeTab, vehiclesTab, expensesTab);
        tabBar.setPadding(new Insets(9));
        tabBar.setStyle(
                "-fx-background-color: linear-gradient(to right, #f0f9ff, #f5f3ff, #ecfdf5);" +
                "-fx-border-color: #93c5fd;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;");
        tabBar.setEffect(softShadow(Color.rgb(15, 23, 42, 0.08)));

        tabContainer = new VBox();

        routeTab.setOnAction(e -> {
            selectTab(routeTab, "#0284c7", "#7dd3fc");
            tabContainer.getChildren().setAll(createRoutePlanningTab());
        });

        vehiclesTab.setOnAction(e -> {
            selectTab(vehiclesTab, "#059669", "#6ee7b7");
            tabContainer.getChildren().setAll(createVehiclesTab());
        });

        expensesTab.setOnAction(e -> {
            selectTab(expensesTab, "#7c3aed", "#c4b5fd");
            tabContainer.getChildren().setAll(createExpensesTab());
        });

        selectTab(routeTab, "#0284c7", "#7dd3fc");
        tabContainer.getChildren().add(createRoutePlanningTab());

        VBox content = new VBox(20, headerRow, kpiRow, tabBar, tabContainer);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scrollPane;
    }

    // Route Planning
    private HBox createRoutePlanningTab() {
        Text routeTitle = new Text("Today's Planned Route");
        routeTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #065f46;");

        VBox timelineCard = coloredCard(
                "linear-gradient(to bottom right, #ecfdf5, #d1fae5)",
                "#34d399",
                10,
                routeTitle,
                routeStep("06:00 AM", "Start — Rampur Village (Collect 200 L)", "#eff6ff", "#93c5fd", "#1d4ed8"),
                routeStep("07:15 AM", "Bhavani Collection Point (Collect 150 L)", "#f0fdfa", "#5eead4", "#0f766e"),
                routeStep("08:05 AM", "City Collection Center (Weigh & Unload)", "#f5f3ff", "#c4b5fd", "#5b21b6"),
                routeStep("09:30 AM", "Kothrud & Baner City Deliveries (18 orders)", "#fdf2f8", "#f9a8d4", "#9d174d"),
                routeStep("12:30 PM", "Return to Depot", "#fefce8", "#fde047", "#a16207"));
        HBox.setHgrow(timelineCard, Priority.ALWAYS);

        Text summaryTitle = new Text("Trip Summary");
        summaryTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #5b21b6;");

        Label note = new Label("Live GPS tracking is not integrated in v2.0. Times are updated manually.");
        note.setWrapText(true);
        note.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fef3c7;" +
                "-fx-border-color: #f59e0b;" +
                "-fx-border-width: 1.3px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 11;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #92400e;");

        VBox summaryCard = coloredCard(
                "linear-gradient(to bottom right, #f5f3ff, #ede9fe)",
                "#a78bfa",
                12,
                summaryTitle,
                summaryItem("Estimated Fuel Cost", "₹3,200", "#e0f2fe", "#7dd3fc", "#0369a1"),
                summaryItem("Actual Cost (So Far)", "₹3,420", "#dcfce7", "#86efac", "#166534"),
                summaryItem("Delayed Stops", "1 Stop (Wakad)", "#fce7f3", "#f9a8d4", "#9d174d"),
                note);
        summaryCard.setPrefWidth(320);

        return new HBox(18, timelineCard, summaryCard);
    }

    private HBox routeStep(String time, String detail, String bg, String border, String timeColor) {
        Label timeLbl = new Label(time);
        timeLbl.setPrefWidth(86);
        timeLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + timeColor + ";");

        Label detailLbl = new Label(detail);
        detailLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        HBox row = new HBox(10, timeLbl, detailLbl);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 12, 10, 12));
        row.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-border-color: " + border + ";" +
                "-fx-border-width: 1.2px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;");
        return row;
    }

    private VBox summaryItem(String label, String value, String bg, String border, String valColor) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        Label val = new Label(value);
        val.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 17.5px; -fx-font-weight: bold; -fx-text-fill: " + valColor + ";");

        VBox box = new VBox(2, lbl, val);
        box.setPadding(new Insets(10, 12, 10, 12));
        box.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-border-color: " + border + ";" +
                "-fx-border-width: 1.2px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;");
        return box;
    }

    // Vehicles
    private VBox createVehiclesTab() {
        Text title = new Text("Available Transport Resources");
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #065f46;");

        VBox card = coloredCard(
                "linear-gradient(to bottom right, #f0fdf4, #dcfce7)",
                "#34d399",
                10,
                title,
                vehicleRow("MH-12-AB-1234", "Can Carrier (400 L)", "Bhavani → Kheda", 0.75, "On Trip", "#0284c7"),
                vehicleRow("MH-12-CD-5678", "Insulated Tank (600 L)", "Chandpur Loop", 0.84, "Available", "#059669"),
                vehicleRow("Reefer Van #2", "Chilled Van (2-4°C)", "City Product Run", 0.91, "Scheduled", "#7c3aed"),
                vehicleRow("Van #1", "City Distribution", "Kothrud / Wakad", 0.58, "Available", "#db2777"));
        return card;
    }

    private HBox vehicleRow(String name, String type, String route, double utilization, String status, String barColor) {
        Label nameLbl = new Label(name);
        nameLbl.setPrefWidth(150);
        nameLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label typeLbl = new Label(type);
        typeLbl.setPrefWidth(175);
        typeLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #334155;");

        Label routeLbl = new Label(route);
        routeLbl.setPrefWidth(160);
        routeLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        ProgressBar bar = new ProgressBar(utilization);
        bar.setPrefWidth(150);
        bar.setStyle("-fx-accent: " + barColor + ";");

        Label pctLbl = new Label((int) (utilization * 100) + "%");
        pctLbl.setPrefWidth(48);
        pctLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + barColor + ";");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        String bg = status.equals("Available") ? "#dcfce7" : (status.equals("On Trip") ? "#e0e7ff" : "#f3e8ff");
        String fg = status.equals("Available") ? "#166534" : (status.equals("On Trip") ? "#3730a3" : "#6b21a8");
        String border = status.equals("Available") ? "#86efac" : (status.equals("On Trip") ? "#a5b4fc" : "#d8b4fe");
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

        HBox row = new HBox(12, nameLbl, typeLbl, routeLbl, bar, pctLbl, sp, badge);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12));
        row.setStyle(
                "-fx-background-color: rgba(255,255,255,0.88);" +
                "-fx-border-color: #93c5fd;" +
                "-fx-border-width: 1.2px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        return row;
    }

    // Expenses
    private VBox createExpensesTab() {
        Text title = new Text("Estimated vs. Actual Expenses (₹)");
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #5b21b6;");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Day");

        NumberAxis yAxis = new NumberAxis(0, 1600, 400);
        yAxis.setLabel("Amount (₹)");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setPrefHeight(330);

        XYChart.Series<String, Number> estimated = new XYChart.Series<>();
        estimated.setName("Estimated");
        estimated.getData().add(new XYChart.Data<>("Mon", 1100));
        estimated.getData().add(new XYChart.Data<>("Tue", 1200));
        estimated.getData().add(new XYChart.Data<>("Wed", 1150));
        estimated.getData().add(new XYChart.Data<>("Thu", 1300));
        estimated.getData().add(new XYChart.Data<>("Fri", 1230));

        XYChart.Series<String, Number> actual = new XYChart.Series<>();
        actual.setName("Actual");
        actual.getData().add(new XYChart.Data<>("Mon", 1050));
        actual.getData().add(new XYChart.Data<>("Tue", 1320));
        actual.getData().add(new XYChart.Data<>("Wed", 1120));
        actual.getData().add(new XYChart.Data<>("Thu", 1410));
        actual.getData().add(new XYChart.Data<>("Fri", 1290));

        chart.getData().addAll(estimated, actual);

        return coloredCard(
                "linear-gradient(to bottom right, #f5f3ff, #ede9fe)",
                "#a78bfa",
                12,
                title,
                chart);
    }

    // Helpers
    private VBox createKpiCard(String label, String value, String bgGradient, String borderColor, String valueColor) {
        Text tLabel = new Text(label);
        tLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-fill: " + TEXT_MUTED + ";");

        Text tValue = new Text(value);
        tValue.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 24px; -fx-font-weight: bold; -fx-fill: " + valueColor + ";");

        VBox card = new VBox(5, tLabel, tValue);
        card.setPadding(new Insets(16));
        String base =
                "-fx-background-color: " + bgGradient + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.6px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;";
        String hover =
                "-fx-background-color: " + bgGradient + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 2.3px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;";
        card.setStyle(base);
        card.setEffect(softShadow(Color.rgb(15, 23, 42, 0.08)));
        card.setOnMouseEntered(e -> { card.setStyle(hover); card.setTranslateY(-2.5); });
        card.setOnMouseExited(e -> { card.setStyle(base); card.setTranslateY(0); });
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox coloredCard(String bgGradient, String borderColor, double spacing, javafx.scene.Node... children) {
        VBox box = new VBox(spacing, children);
        box.setPadding(new Insets(20));
        String base =
                "-fx-background-color: " + bgGradient + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.6px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;";
        String hover =
                "-fx-background-color: " + bgGradient + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 2.3px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;";
        box.setStyle(base);
        box.setEffect(softShadow(Color.rgb(15, 23, 42, 0.08)));
        box.setOnMouseEntered(e -> { box.setStyle(hover); box.setTranslateY(-2.5); });
        box.setOnMouseExited(e -> { box.setStyle(base); box.setTranslateY(0); });
        return box;
    }

    private Button createTabButton(String text, String activeColor, String borderColor) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(9, 18, 9, 18));
        btn.setUserData(new String[]{activeColor, borderColor});
        btn.setStyle(idleTabStyle());
        btn.setEffect(softShadow(Color.rgb(15, 23, 42, 0.06)));
        btn.setOnMouseEntered(e -> {
            if (btn != selectedTab) {
                btn.setScaleX(1.03);
                btn.setScaleY(1.03);
            }
        });
        btn.setOnMouseExited(e -> {
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
        });
        return btn;
    }

    private String idleTabStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: " + TEXT_DARK + ";" +
                "-fx-border-color: #cbd5e1;" +
                "-fx-border-width: 1.2px;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;" +
                "-fx-cursor: hand;";
    }

    private void selectTab(Button btn, String activeColor, String borderColor) {
        if (selectedTab != null) {
            selectedTab.setStyle(idleTabStyle());
        }
        selectedTab = btn;
        selectedTab.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + activeColor + ";" +
                "-fx-text-fill: #ffffff;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.5px;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10px;" +
                "-fx-border-radius: 10px;" +
                "-fx-cursor: hand;");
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