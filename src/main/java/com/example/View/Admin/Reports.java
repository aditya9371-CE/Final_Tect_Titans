package com.example.View.Admin;

import com.example.Controller.FirestoreProductService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Reports {

    // Clean Light Theme with Forest Green & Soft Light Gold + Poppins Font
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "#f7faf8";
    private static final String CARD_BG = "#fcfdfb";
    private static final String GOLD_LIGHT = "#eadcb9";
    private static final String GOLD_ACCENT = "#d8b874";
    private static final String GREEN_DARK = "#103828";
    private static final String GREEN_MID = "#197a57";

    // Warm red accent for the order-value chart.
    private static final String RED_PRIMARY = "#c93b4b";

    private static final String[] PIE_COLORS = {
            "#c93b4b", "#e58e6b", "#197a57", "#1d6fa5", "#6b3fa0"
    };

    private final FirestoreProductService firestoreService = new FirestoreProductService();
    private final ObservableList<ManufacturingBatch> manufacturingBatches =
            FXCollections.observableArrayList();

    private Label revenueValueLabel;
    private Label totalOrdersValueLabel;
    private Label deliveredValueLabel;
    private Label pendingValueLabel;
    private Label statusLabel;
    private Label manufacturingStatusLabel;
    private Label batchCountValueLabel;
    private Label milkUsedValueLabel;
    private Label quantityProducedValueLabel;
    private Label productionCostValueLabel;
    private Label qualityPassedValueLabel;
    private TableView<ManufacturingBatch> manufacturingBatchTable;

    private BarChart<String, Number> salesChart;
    private PieChart productChart;
    private BarChart<String, Number> batchProductionChart;
    private PieChart batchQualityChart;

    private double currentRevenue = 0.0;
    private int currentTotalOrders = 0;
    private int currentDeliveredOrders = 0;
    private int currentPendingOrders = 0;

    public VBox getContent() {

        VBox page = new VBox(22);
        page.setPadding(new Insets(28, 32, 34, 32));
        page.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        // ===== 1. VIBRANT COLORFUL HEADER BOX WITH REFRESH BUTTON =====
        Label eyebrow = new Label("MY DAIRY FARM  •  ADMIN ANALYTICS");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fff6dc;" +
                "-fx-text-fill: " + GREEN_DARK + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 12;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-radius: 20;"
        );

        Label heading = new Label("Business Reports");
        heading.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 32px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        Label subtitle = new Label("Live sales, order, payment, and manufacturing analytics from Firestore.");
        subtitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_MID + ";"
        );

        statusLabel = new Label("●  Syncing report metrics from Firestore...");
        statusLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        VBox titleBox = new VBox(5, eyebrow, heading, subtitle, statusLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button refreshButton = new Button("↻   Refresh");
        applyStyledButton(
                refreshButton,
                "linear-gradient(to right, #148a5c, #22ab76)", "#ffffff",
                "linear-gradient(to right, #0e6644, #148a5c)", "#fff9eb",
                "#a9dfd0"
        );
        refreshButton.setOnAction(e -> {
            fetchReportMetricsFromFirestore();
            fetchManufacturingBatches();
        });

        HBox headerBox = new HBox(18, titleBox, headerSpacer, refreshButton);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(22, 28, 22, 28));
        headerBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #a9e3c6 0%, #d5f2e4 48%, #f8e3b0 100%);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 18;"
        );
        headerBox.setEffect(softGoldShadow());

        // ===== 2. FOUR COLORFUL KPI CARDS (NO SIDE ACCENT LINE) =====
        revenueValueLabel = new Label("₹0.00");
        totalOrdersValueLabel = new Label("0");
        deliveredValueLabel = new Label("0");
        pendingValueLabel = new Label("0");

        HBox summaryCards = new HBox(16);
        summaryCards.getChildren().addAll(
                createCard("Total Revenue", revenueValueLabel,
                        "linear-gradient(to bottom right, #c7f0dc, #9ee0c1)", "#0c593b"),
                createCard("Total Orders", totalOrdersValueLabel,
                        "linear-gradient(to bottom right, #cfe8fc, #a3d0f7)", "#155187"),
                createCard("Delivered", deliveredValueLabel,
                        "linear-gradient(to bottom right, #d6f5e5, #a9e6c7)", "#12754d"),
                createCard("Pending", pendingValueLabel,
                        "linear-gradient(to bottom right, #ffeaBA, #f7d07c)", "#8a5405")
        );

        // ===== 3. 30-DAY CLUSTERED COLUMN SALES REPORT CARD =====
        Label monthlyHeading = new Label("30-Day Order Value");
        monthlyHeading.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        Label monthlySub = new Label("Actual order value by day for the previous 30 days.");
        monthlySub.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_MID + ";"
        );

        HBox legendRow = new HBox(12);
        legendRow.setAlignment(Pos.CENTER_RIGHT);
        legendRow.getChildren().add(legendChip("Actual order value", RED_PRIMARY));

        Region cSpacer = new Region();
        HBox.setHgrow(cSpacer, Priority.ALWAYS);
        HBox candleHeader = new HBox(14, new VBox(2, monthlyHeading, monthlySub), cSpacer, legendRow);
        candleHeader.setAlignment(Pos.CENTER_LEFT);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Date");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Amount (₹)");
        yAxis.setForceZeroInRange(true);

        salesChart = new BarChart<>(xAxis, yAxis);
        salesChart.setAnimated(false);
        salesChart.setLegendVisible(false);
        salesChart.setCategoryGap(18);
        salesChart.setBarGap(3);
        salesChart.setMinHeight(215);
        salesChart.setPrefHeight(230);
        salesChart.setMaxHeight(245);
        salesChart.setPrefWidth(2100);
        salesChart.setMinWidth(2100);
        salesChart.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-background-radius: 12;" +
                "-fx-padding: 10 14 6 14;"
        );

        ScrollPane chartScroll = new ScrollPane(salesChart);
        chartScroll.setFitToHeight(true);
        chartScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        chartScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        chartScroll.setPrefHeight(252);
        chartScroll.setStyle(
                "-fx-background: #ffffff;" +
                "-fx-background-color: #ffffff;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-radius: 12;"
        );

        VBox chartCard = new VBox(12, candleHeader, chartScroll);
        chartCard.setPadding(new Insets(20, 24, 20, 24));
        chartCard.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #fff4f5, " + CARD_BG + ", #fff8ee);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;"
        );
        chartCard.setEffect(softShadow());

        // ===== 4. PRODUCT SALES PIE CHART CARD =====
        Label productHeading = new Label("Product Sales Report");
        productHeading.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        Label productSub = new Label("Category-wise contribution across orders");
        productSub.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_MID + ";"
        );

        productChart = new PieChart();
        productChart.setTitle("Product Sales Distribution");
        productChart.setLabelsVisible(true);
        productChart.setLegendVisible(true);
        productChart.setPrefHeight(300);
        productChart.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-background-radius: 14;" +
                "-fx-padding: 12;"
        );

        VBox productCard = new VBox(12, new VBox(2, productHeading, productSub), productChart);
        productCard.setPadding(new Insets(22, 24, 22, 24));
        productCard.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, " + CARD_BG + ", #f5faf7, #fff8e8);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 18;"
        );
        productCard.setEffect(softShadow());

        // ===== 5. PREMIUM GENERATE REPORT ACTION BOX =====
        Label genTitle = new Label("Export & Summary Snapshot");
        genTitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );
        Label genSub = new Label("Generate a quick dialog summary from live Firestore metrics.");
        genSub.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_MID + ";"
        );

        Region genSpacer = new Region();
        HBox.setHgrow(genSpacer, Priority.ALWAYS);

        Button generateButton = new Button("📄   Generate Report");
        applyStyledButton(
                generateButton,
                "linear-gradient(to right, " + GREEN_DARK + ", " + GREEN_MID + ")", "#ffffff",
                "linear-gradient(to right, #0b291d, " + GREEN_DARK + ")", "#fff9eb",
                GOLD_ACCENT
        );
        generateButton.setOnAction(e -> generateReport());

        HBox buttonBox = new HBox(16, new VBox(2, genTitle, genSub), genSpacer, generateButton);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        buttonBox.setPadding(new Insets(18, 24, 18, 24));
        buttonBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #cdeee0, " + CARD_BG + ", #f9e4b3);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 16;"
        );
        buttonBox.setEffect(softShadow());

        VBox manufacturingReportsCard = createManufacturingBatchesCard();

        page.getChildren().addAll(
                headerBox,
                summaryCards,
                chartCard,
                productCard,
                manufacturingReportsCard,
                buttonBox
        );

        VBox wrapper = new VBox();
        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-background: " + PAGE_BG + "; -fx-border-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        wrapper.getChildren().add(scrollPane);

        apply30DayClusteredChart(new LinkedHashMap<>());
        fetchReportMetricsFromFirestore();
        fetchManufacturingBatches();
        return wrapper;
    }

    private VBox createManufacturingBatchesCard() {
        Label heading = new Label("Manufacturing Batches");
        heading.setStyle("-fx-font-family: " + FONT_FAMILY
                + "; -fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK + ";");
        Label description = new Label("Farmer production records from the manufacturing_batches collection.");
        description.setStyle("-fx-font-family: " + FONT_FAMILY
                + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_MID + ";");
        manufacturingStatusLabel = new Label("Loading manufacturing batches...");

        Button refreshButton = new Button("↻ Refresh Batches");
        applyStyledButton(
                refreshButton,
                "linear-gradient(to right, #148a5c, #22ab76)", "#ffffff",
                "linear-gradient(to right, #0e6644, #148a5c)", "#fff9eb",
                "#a9dfd0"
        );
        refreshButton.setOnAction(event -> fetchManufacturingBatches());

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox header = new HBox(12, new VBox(4, heading, description, manufacturingStatusLabel),
                headerSpacer, refreshButton);
        header.setAlignment(Pos.CENTER_LEFT);

        batchCountValueLabel = new Label("0");
        milkUsedValueLabel = new Label("0 L");
        quantityProducedValueLabel = new Label("0");
        productionCostValueLabel = new Label("₹0.00");
        qualityPassedValueLabel = new Label("0");
        HBox batchSummaryCards = new HBox(14,
                createCard("Batch Records", batchCountValueLabel,
                        "linear-gradient(to bottom right, #cfe8fc, #a3d0f7)", "#155187"),
                createCard("Milk Used", milkUsedValueLabel,
                        "linear-gradient(to bottom right, #c7f0dc, #9ee0c1)", "#0c593b"),
                createCard("Quantity Produced", quantityProducedValueLabel,
                        "linear-gradient(to bottom right, #f8e6b6, #f2d48a)", "#8a5405"),
                createCard("Production Cost", productionCostValueLabel,
                        "linear-gradient(to bottom right, #f6dce0, #edbfc8)", "#9f2d3f"),
                createCard("Passed & Verified", qualityPassedValueLabel,
                        "linear-gradient(to bottom right, #d6f5e5, #a9e6c7)", "#12754d"));

        CategoryAxis productAxis = new CategoryAxis();
        productAxis.setLabel("Product");
        NumberAxis quantityAxis = new NumberAxis();
        quantityAxis.setLabel("Quantity Produced");
        batchProductionChart = new BarChart<>(productAxis, quantityAxis);
        batchProductionChart.setTitle("Produced Quantity by Product");
        batchProductionChart.setLegendVisible(false);
        batchProductionChart.setAnimated(false);
        batchProductionChart.setCategoryGap(24);
        batchProductionChart.setPrefHeight(300);
        batchProductionChart.setMinHeight(260);

        batchQualityChart = new PieChart();
        batchQualityChart.setTitle("Batch Quality Status");
        batchQualityChart.setLabelsVisible(true);
        batchQualityChart.setLegendVisible(true);
        batchQualityChart.setPrefHeight(300);
        batchQualityChart.setMinHeight(260);

        VBox productionChartCard = new VBox(8,
                new Label("Production by Product"),
                batchProductionChart);
        VBox qualityChartCard = new VBox(8,
                new Label("Quality Verification"),
                batchQualityChart);
        for (VBox chartCard : List.of(productionChartCard, qualityChartCard)) {
            chartCard.setPadding(new Insets(14));
            chartCard.setStyle("-fx-background-color: white; -fx-background-radius: 12;"
                    + "-fx-border-color: " + GOLD_LIGHT + "; -fx-border-radius: 12;");
            HBox.setHgrow(chartCard, Priority.ALWAYS);
        }
        HBox charts = new HBox(14, productionChartCard, qualityChartCard);

        manufacturingBatchTable = new TableView<>(manufacturingBatches);
        manufacturingBatchTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        manufacturingBatchTable.setPlaceholder(new Label("No manufacturing batches found."));
        manufacturingBatchTable.setPrefHeight(520);
        manufacturingBatchTable.setMinHeight(400);

        TableColumn<ManufacturingBatch, String> batchIdColumn = new TableColumn<>("Batch ID");
        batchIdColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("batchId"));
        TableColumn<ManufacturingBatch, String> farmerColumn = new TableColumn<>("Farmer");
        farmerColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("farmer"));
        TableColumn<ManufacturingBatch, String> productColumn = new TableColumn<>("Product");
        productColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("product"));
        TableColumn<ManufacturingBatch, String> dateColumn = new TableColumn<>("Manufacture Date");
        dateColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("manufactureDate"));
        TableColumn<ManufacturingBatch, Double> quantityColumn = new TableColumn<>("Quantity Produced");
        quantityColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("quantityProduced"));
        TableColumn<ManufacturingBatch, String> qualityColumn = new TableColumn<>("Quality");
        qualityColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("qualitySummary"));

        TableColumn<ManufacturingBatch, Void> viewColumn = new TableColumn<>("Details");
        viewColumn.setCellFactory(column -> new TableCell<>() {
            private final Button viewButton = new Button("View");

            {
                viewButton.setOnAction(event -> {
                    int rowIndex = getIndex();
                    if (rowIndex >= 0 && rowIndex < getTableView().getItems().size()) {
                        showManufacturingBatch(getTableView().getItems().get(rowIndex));
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : viewButton);
            }
        });
        manufacturingBatchTable.getColumns().addAll(
                batchIdColumn, farmerColumn, productColumn, dateColumn, quantityColumn, qualityColumn, viewColumn);

        VBox card = new VBox(14, header, batchSummaryCards, charts, manufacturingBatchTable);
        card.setPadding(new Insets(20, 24, 20, 24));
        card.setStyle("-fx-background-color: " + CARD_BG + ";"
                + "-fx-background-radius: 18;"
                + "-fx-border-color: " + GOLD_LIGHT + ";"
                + "-fx-border-width: 1.4;"
                + "-fx-border-radius: 18;");
        card.setEffect(softShadow());
        return card;
    }

    private void fetchManufacturingBatches() {
        manufacturingStatusLabel.setText("Loading manufacturing_batches from Firestore...");
        Task<List<ManufacturingBatch>> task = new Task<>() {
            @Override
            protected List<ManufacturingBatch> call() {
                JSONArray documents = firestoreService.listDocuments("manufacturing_batches", 200, true);
                if (documents == null) {
                    throw new IllegalStateException("Could not read the manufacturing_batches collection.");
                }

                List<ManufacturingBatch> loaded = new ArrayList<>();
                for (int i = 0; i < documents.length(); i++) {
                    JSONObject document = documents.optJSONObject(i);
                    JSONObject fields = document == null ? null : document.optJSONObject("fields");
                    if (fields == null) continue;
                    String documentId = FirestoreProductService.extractDocId(
                            document.optString("name", ""), "");
                    String batchId = firstNonBlank(
                            FirestoreProductService.getStr(fields, "batchId"),
                            documentId
                    );
                    loaded.add(new ManufacturingBatch(
                            batchId,
                            FirestoreProductService.getStr(fields, "farmer"),
                            FirestoreProductService.getStr(fields, "product"),
                            FirestoreProductService.getNum(fields, "milkUsed"),
                            FirestoreProductService.getNum(fields, "quantityProduced"),
                            FirestoreProductService.getNum(fields, "productionCost"),
                            FirestoreProductService.getStr(fields, "manufactureDate"),
                            FirestoreProductService.getStr(fields, "expiryDate"),
                            FirestoreProductService.getStr(fields, "ingredients"),
                            FirestoreProductService.getStr(fields, "processType"),
                            FirestoreProductService.getStr(fields, "processNotes"),
                            FirestoreProductService.getStr(fields, "qualityStatus"),
                            FirestoreProductService.getBool(fields, "qualityVerified", false),
                            FirestoreProductService.getStr(fields, "photoName"),
                            FirestoreProductService.getStr(fields, "photoUrl"),
                            FirestoreProductService.getStr(fields, "photoPublicId"),
                            parseBatchTimestamp(firstNonBlank(
                                    FirestoreProductService.getStr(fields, "createdAt"),
                                    FirestoreProductService.getStr(fields, "manufactureDate")
                            ))
                    ));
                }
                loaded.sort(Comparator.comparing(ManufacturingBatch::getSortTimestamp).reversed());
                return loaded;
            }
        };

        task.setOnSucceeded(event -> {
            manufacturingBatches.setAll(task.getValue());
            updateManufacturingSummaryAndCharts();
            manufacturingStatusLabel.setText("Loaded " + manufacturingBatches.size()
                    + " manufacturing batches, newest first.");
        });
        task.setOnFailed(event -> {
            Throwable error = task.getException();
            manufacturingStatusLabel.setText("Could not load manufacturing batches: "
                    + (error == null || error.getMessage() == null
                    ? "Firestore request failed."
                    : error.getMessage()));
        });

        Thread worker = new Thread(task, "admin-manufacturing-batches");
        worker.setDaemon(true);
        worker.start();
    }

    private void updateManufacturingSummaryAndCharts() {
        double milkUsed = manufacturingBatches.stream().mapToDouble(ManufacturingBatch::getMilkUsed).sum();
        double quantityProduced = manufacturingBatches.stream()
                .mapToDouble(ManufacturingBatch::getQuantityProduced).sum();
        double productionCost = manufacturingBatches.stream()
                .mapToDouble(ManufacturingBatch::getProductionCost).sum();
        long passedAndVerified = manufacturingBatches.stream()
                .filter(batch -> batch.isQualityVerified()
                        && "PASSED".equalsIgnoreCase(batch.getQualityStatus()))
                .count();

        batchCountValueLabel.setText(String.valueOf(manufacturingBatches.size()));
        milkUsedValueLabel.setText(String.format("%,.2f L", milkUsed));
        quantityProducedValueLabel.setText(String.format("%,.2f", quantityProduced));
        productionCostValueLabel.setText("₹" + String.format("%,.2f", productionCost));
        qualityPassedValueLabel.setText(String.valueOf(passedAndVerified));

        Map<String, Double> quantityByProduct = new LinkedHashMap<>();
        Map<String, Integer> qualityCounts = new LinkedHashMap<>();
        for (ManufacturingBatch batch : manufacturingBatches) {
            String product = batch.getProduct().isBlank() ? "Unspecified" : batch.getProduct();
            quantityByProduct.merge(product, batch.getQuantityProduced(), Double::sum);

            String quality = batch.getQualityStatus().isBlank()
                    ? "Not specified"
                    : batch.getQualityStatus().trim();
            if (batch.isQualityVerified() && "PASSED".equalsIgnoreCase(quality)) {
                quality = "Passed & verified";
            } else if ("PASSED".equalsIgnoreCase(quality)) {
                quality = "Passed, unverified";
            }
            qualityCounts.merge(quality, 1, Integer::sum);
        }
        updateBatchProductionChart(quantityByProduct);
        updateBatchQualityChart(qualityCounts);
    }

    private void updateBatchProductionChart(Map<String, Double> quantityByProduct) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Quantity produced");
        quantityByProduct.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(entry -> series.getData().add(
                        new XYChart.Data<>(entry.getKey(), entry.getValue())));
        batchProductionChart.getData().setAll(series);

        Platform.runLater(() -> {
            for (XYChart.Data<String, Number> data : series.getData()) {
                if (data.getNode() != null) {
                    data.getNode().setStyle("-fx-bar-fill: " + GREEN_MID + ";");
                    Tooltip.install(data.getNode(), new Tooltip(
                            data.getXValue() + ": " + String.format("%,.2f", data.getYValue().doubleValue())));
                }
            }
        });
    }

    private void updateBatchQualityChart(Map<String, Integer> qualityCounts) {
        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        qualityCounts.forEach((quality, count) ->
                data.add(new PieChart.Data(quality + " (" + count + ")", count)));
        batchQualityChart.setData(data);

        Platform.runLater(() -> {
            for (int i = 0; i < batchQualityChart.getData().size(); i++) {
                Node slice = batchQualityChart.getData().get(i).getNode();
                if (slice != null) {
                    slice.setStyle("-fx-pie-color: " + PIE_COLORS[i % PIE_COLORS.length] + ";");
                }
            }
        });
    }

    private void showManufacturingBatch(ManufacturingBatch batch) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Manufacturing Batch Details");
        dialog.setHeaderText(null);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefWidth(860);
        dialog.getDialogPane().setStyle(
                "-fx-background-color: " + PAGE_BG + ";" +
                "-fx-font-family: " + FONT_FAMILY + ";"
        );

        Label eyebrow = new Label("MANUFACTURING BATCH");
        eyebrow.setStyle(
                "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_MID + ";" +
                "-fx-background-color: #e5f4eb; -fx-background-radius: 20; -fx-padding: 5 10;"
        );
        Label title = new Label(emptyFallback(batch.getProduct()));
        title.setWrapText(true);
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK + ";");
        Label batchId = new Label("Batch ID  •  " + emptyFallback(batch.getBatchId()));
        batchId.setStyle("-fx-font-size: 12px; -fx-text-fill: #62736a;");
        VBox heading = new VBox(6, eyebrow, title, batchId);

        HBox hero = new HBox(20, createBatchPhotoPreview(batch), heading);
        hero.setAlignment(Pos.CENTER_LEFT);
        hero.setPadding(new Insets(18));
        hero.setStyle(
                "-fx-background-color: linear-gradient(to right, #e1f3e8, #f3f7ed);" +
                "-fx-background-radius: 16; -fx-border-color: #c9dfd0; -fx-border-radius: 16;"
        );

        GridPane details = new GridPane();
        details.setHgap(12);
        details.setVgap(12);
        details.add(createBatchDetail("Farmer", batch.getFarmer()), 0, 0);
        details.add(createBatchDetail("Milk used", String.format("%,.2f L", batch.getMilkUsed())), 1, 0);
        details.add(createBatchDetail("Quantity produced", String.format("%,.2f", batch.getQuantityProduced())), 0, 1);
        details.add(createBatchDetail("Production cost", "₹" + String.format("%,.2f", batch.getProductionCost())), 1, 1);
        details.add(createBatchDetail("Manufacture date", batch.getManufactureDate()), 0, 2);
        details.add(createBatchDetail("Expiry / best before", batch.getExpiryDate()), 1, 2);
        details.add(createBatchDetail("Ingredients", batch.getIngredients()), 0, 3);
        details.add(createBatchDetail("Process", batch.getProcessType()), 1, 3);
        details.add(createBatchDetail("Process notes", batch.getProcessNotes()), 0, 4);
        details.add(createBatchDetail("Quality status", batch.getQualityStatus()), 1, 4);
        details.add(createBatchDetail("Quality verified", batch.isQualityVerified() ? "Verified" : "Not verified"), 0, 5);
        details.add(createBatchDetail("Photo", batch.getPhotoName().isBlank() ? "Product image" : batch.getPhotoName()), 1, 5);
        details.add(createBatchDetail("Created", batch.getCreatedAt()), 0, 6, 2, 1);

        ColumnConstraints firstColumn = new ColumnConstraints();
        firstColumn.setPercentWidth(50);
        firstColumn.setHgrow(Priority.ALWAYS);
        ColumnConstraints secondColumn = new ColumnConstraints();
        secondColumn.setPercentWidth(50);
        secondColumn.setHgrow(Priority.ALWAYS);
        details.getColumnConstraints().addAll(firstColumn, secondColumn);

        VBox content = new VBox(16, hero, details);
        content.setPadding(new Insets(4, 8, 8, 8));
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPrefViewportHeight(560);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        dialog.getDialogPane().setContent(scrollPane);
        dialog.showAndWait();
    }

    private StackPane createBatchPhotoPreview(ManufacturingBatch batch) {
        Label placeholder = new Label("No image available");
        placeholder.setWrapText(true);
        placeholder.setAlignment(Pos.CENTER);
        placeholder.setStyle("-fx-text-fill: #64746b; -fx-font-size: 13px; -fx-font-weight: bold;");

        StackPane preview = new StackPane(placeholder);
        preview.setMinSize(260, 170);
        preview.setPrefSize(320, 190);
        preview.setMaxSize(320, 190);
        preview.setStyle(
                "-fx-background-color: #edf3ee; -fx-background-radius: 12;" +
                "-fx-border-color: #d4e0d7; -fx-border-radius: 12;"
        );

        String photoUrl = batch.getPhotoUrl();
        if (photoUrl == null || photoUrl.isBlank()) {
            return preview;
        }

        try {
            URI uri = URI.create(photoUrl.trim());
            String scheme = uri.getScheme();
            if (scheme == null || !(scheme.equalsIgnoreCase("https") || scheme.equalsIgnoreCase("http"))) {
                return preview;
            }

            Image image = new Image(uri.toString(), 640, 380, true, true, true);
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(320);
            imageView.setFitHeight(190);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            imageView.setAccessibleText("Manufactured product image");

            Rectangle clip = new Rectangle(320, 190);
            clip.setArcWidth(24);
            clip.setArcHeight(24);
            imageView.setClip(clip);
            preview.getChildren().setAll(imageView);
            image.errorProperty().addListener((observable, oldValue, failed) -> {
                if (failed) {
                    preview.getChildren().setAll(placeholder);
                }
            });
        } catch (IllegalArgumentException ex) {
            System.err.println("Invalid manufacturing batch photo URL for batch " + batch.getBatchId() + ".");
        }
        return preview;
    }

    private VBox createBatchDetail(String label, String value) {
        Label labelNode = new Label(label.toUpperCase(Locale.ROOT));
        labelNode.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #6b7c72;");
        Label valueNode = new Label(emptyFallback(value));
        valueNode.setWrapText(true);
        valueNode.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK + ";");

        VBox card = new VBox(6, labelNode, valueNode);
        card.setPadding(new Insets(12, 14, 12, 14));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: #ffffff; -fx-background-radius: 12;" +
                "-fx-border-color: #e0e9e3; -fx-border-radius: 12;"
        );
        return card;
    }

    private static Instant parseBatchTimestamp(String value) {
        if (value == null || value.isBlank()) return Instant.EPOCH;
        try {
            return Instant.parse(value.trim());
        } catch (Exception ignored) {
            try {
                return OffsetDateTime.parse(value.trim()).toInstant();
            } catch (Exception ignoredAgain) {
                try {
                    return LocalDate.parse(value.trim()).atStartOfDay(ZoneId.systemDefault()).toInstant();
                } catch (Exception ignoredDate) {
                    return Instant.EPOCH;
                }
            }
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value.trim();
        }
        return "";
    }

    private static String emptyFallback(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    public static class ManufacturingBatch {
        private static final DateTimeFormatter DISPLAY_DATE =
                DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a").withZone(ZoneId.systemDefault());

        private final String batchId;
        private final String farmer;
        private final String product;
        private final double milkUsed;
        private final double quantityProduced;
        private final double productionCost;
        private final String manufactureDate;
        private final String expiryDate;
        private final String ingredients;
        private final String processType;
        private final String processNotes;
        private final String qualityStatus;
        private final boolean qualityVerified;
        private final String photoName;
        private final String photoUrl;
        private final String photoPublicId;
        private final Instant sortTimestamp;

        ManufacturingBatch(String batchId, String farmer, String product,
                           double milkUsed, double quantityProduced, double productionCost,
                           String manufactureDate, String expiryDate, String ingredients,
                           String processType, String processNotes, String qualityStatus,
                           boolean qualityVerified, String photoName, String photoUrl,
                           String photoPublicId, Instant sortTimestamp) {
            this.batchId = batchId;
            this.farmer = farmer == null ? "" : farmer;
            this.product = product == null ? "" : product;
            this.milkUsed = milkUsed;
            this.quantityProduced = quantityProduced;
            this.productionCost = productionCost;
            this.manufactureDate = manufactureDate == null ? "" : manufactureDate;
            this.expiryDate = expiryDate == null ? "" : expiryDate;
            this.ingredients = ingredients == null ? "" : ingredients;
            this.processType = processType == null ? "" : processType;
            this.processNotes = processNotes == null ? "" : processNotes;
            this.qualityStatus = qualityStatus == null ? "" : qualityStatus;
            this.qualityVerified = qualityVerified;
            this.photoName = photoName == null ? "" : photoName;
            this.photoUrl = photoUrl == null ? "" : photoUrl;
            this.photoPublicId = photoPublicId == null ? "" : photoPublicId;
            this.sortTimestamp = sortTimestamp == null ? Instant.EPOCH : sortTimestamp;
        }

        public String getBatchId() { return batchId; }
        public String getFarmer() { return farmer; }
        public String getProduct() { return product; }
        public double getMilkUsed() { return milkUsed; }
        public double getQuantityProduced() { return quantityProduced; }
        public double getProductionCost() { return productionCost; }
        public String getManufactureDate() { return manufactureDate; }
        public String getExpiryDate() { return expiryDate; }
        public String getIngredients() { return ingredients; }
        public String getProcessType() { return processType; }
        public String getProcessNotes() { return processNotes; }
        public String getQualityStatus() { return qualityStatus; }
        public boolean isQualityVerified() { return qualityVerified; }
        public String getQualitySummary() {
            return qualityVerified ? qualityStatus + " (Verified)" : emptyFallback(qualityStatus);
        }
        public String getPhotoName() { return photoName; }
        public String getPhotoUrl() { return photoUrl; }
        public String getPhotoPublicId() { return photoPublicId; }
        public Instant getSortTimestamp() { return sortTimestamp; }
        public String getCreatedAt() {
            return sortTimestamp.equals(Instant.EPOCH)
                    ? "Date unavailable"
                    : DISPLAY_DATE.format(sortTimestamp);
        }
    }

    private Label legendChip(String text, String hexColor) {
        Label l = new Label("■ " + text);
        l.setPadding(new Insets(4, 11, 4, 11));
        l.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + hexColor + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: " + hexColor + ";" +
                "-fx-border-width: 1.1;" +
                "-fx-border-radius: 14;"
        );
        return l;
    }

    private record ReportMetrics(
            double totalRevenue,
            int totalOrders,
            int deliveredOrders,
            int pendingOrders,
            Map<Integer, Double> dailySales30,
            Map<String, Double> productBreakdown
    ) {}

    private void fetchReportMetricsFromFirestore() {
        if (statusLabel != null) {
            statusLabel.setText("●  Syncing orders & payments from Firestore...");
        }

        Task<ReportMetrics> task = new Task<>() {
            @Override
            protected ReportMetrics call() {
                JSONArray ordersDocs = firestoreService.fetchOrders();
                JSONArray paymentsDocs = firestoreService.fetchPayments();

                int totalOrders = 0;
                int delivered = 0;
                int pending = 0;
                double orderRevenueSum = 0.0;

                Map<Integer, Double> dailySales30 = new LinkedHashMap<>();
                LocalDate today = LocalDate.now();
                LocalDate start30 = today.minusDays(29);

                Map<String, Double> categories = new LinkedHashMap<>();
                categories.put("Milk", 0.0);
                categories.put("Paneer", 0.0);
                categories.put("Curd", 0.0);
                categories.put("Ghee", 0.0);
                categories.put("Other", 0.0);

                if (ordersDocs != null) {
                    for (int i = 0; i < ordersDocs.length(); i++) {
                        JSONObject doc = ordersDocs.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject fields = doc.optJSONObject("fields");
                        if (fields == null) continue;

                        totalOrders++;
                        String status = FirestoreProductService.getStr(fields, "orderStatus");
                        if (status.isBlank()) status = FirestoreProductService.getStr(fields, "status");
                        String lowerStatus = status.toLowerCase(Locale.ROOT);

                        if (lowerStatus.contains("deliver")) {
                            delivered++;
                        } else if (lowerStatus.contains("pend") || lowerStatus.isBlank()) {
                            pending++;
                        }

                        double amount = FirestoreProductService.getNum(fields, "totalAmount");
                        if (amount <= 0) amount = FirestoreProductService.getNum(fields, "amount");
                        orderRevenueSum += amount;

                        LocalDate orderDate = parseDate(FirestoreProductService.getStr(fields, "createdAt"));
                        if (!orderDate.isBefore(start30) && !orderDate.isAfter(today)) {
                            int dayIndex = (int) java.time.temporal.ChronoUnit.DAYS.between(start30, orderDate) + 1;
                            dailySales30.merge(dayIndex, amount, Double::sum);
                        }

                        String summary = (FirestoreProductService.getStr(fields, "summary") + " "
                                + FirestoreProductService.getStr(fields, "quantitySummary"))
                                .toLowerCase(Locale.ROOT);
                        double weight = amount > 0 ? amount : 1.0;
                        if (summary.contains("milk")) {
                            categories.merge("Milk", weight, Double::sum);
                        } else if (summary.contains("paneer")) {
                            categories.merge("Paneer", weight, Double::sum);
                        } else if (summary.contains("curd")) {
                            categories.merge("Curd", weight, Double::sum);
                        } else if (summary.contains("ghee")) {
                            categories.merge("Ghee", weight, Double::sum);
                        } else {
                            categories.merge("Other", weight, Double::sum);
                        }
                    }
                }

                double paidRevenue = 0.0;
                if (paymentsDocs != null) {
                    for (int i = 0; i < paymentsDocs.length(); i++) {
                        JSONObject doc = paymentsDocs.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject fields = doc.optJSONObject("fields");
                        if (fields == null) continue;

                        String status = FirestoreProductService.getStr(fields, "status");
                        if ("Paid".equalsIgnoreCase(status) || "Success".equalsIgnoreCase(status)) {
                            paidRevenue += FirestoreProductService.getNum(fields, "amount");
                        }
                    }
                }

                double revenue = paidRevenue > 0 ? paidRevenue : orderRevenueSum;
                return new ReportMetrics(revenue, totalOrders, delivered, pending, dailySales30, categories);
            }
        };

        task.setOnSucceeded(ev -> {
            ReportMetrics m = task.getValue();
            if (m == null) return;

            currentRevenue = m.totalRevenue();
            currentTotalOrders = m.totalOrders();
            currentDeliveredOrders = m.deliveredOrders();
            currentPendingOrders = m.pendingOrders();

            applyCards();
            apply30DayClusteredChart(m.dailySales30());
            applyProductChart(m.productBreakdown());

            if (currentTotalOrders == 0 && currentRevenue == 0.0) {
                statusLabel.setText("●  No orders or payments found in Firestore for the selected period.");
            } else {
                statusLabel.setText("●  Synced live metrics from Firestore orders & payments.");
            }
        });

        task.setOnFailed(ev -> {
            currentRevenue = 0.0;
            currentTotalOrders = 0;
            currentDeliveredOrders = 0;
            currentPendingOrders = 0;

            applyCards();
            apply30DayClusteredChart(new LinkedHashMap<>());
            productChart.setData(FXCollections.observableArrayList());
            statusLabel.setText("●  Failed to sync report metrics from Firestore.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void apply30DayClusteredChart(Map<Integer, Double> dailySales30) {
        XYChart.Series<String, Number> salesSeries = new XYChart.Series<>();
        salesSeries.setName("Actual order value");
        LocalDate firstDate = LocalDate.now().minusDays(29);

        for (int day = 1; day <= 30; day++) {
            double actual = dailySales30 != null ? dailySales30.getOrDefault(day, 0.0) : 0.0;
            LocalDate date = firstDate.plusDays(day - 1);
            String label = date.format(DateTimeFormatter.ofPattern("d MMM"));
            XYChart.Data<String, Number> sales = new XYChart.Data<>(label, actual);
            Tooltip tip = new Tooltip(
                    date.format(DateTimeFormatter.ISO_LOCAL_DATE) + "  •  Order value: ₹" + Math.round(actual));
            sales.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-bar-fill: " + RED_PRIMARY + "; -fx-background-radius: 5 5 0 0;");
                    Tooltip.install(newNode, tip);
                }
            });
            salesSeries.getData().add(sales);
        }

        salesChart.getData().setAll(salesSeries);

        Platform.runLater(() -> {
            for (XYChart.Data<String, Number> data : salesSeries.getData()) {
                if (data.getNode() != null) {
                    data.getNode().setStyle("-fx-bar-fill: " + RED_PRIMARY + "; -fx-background-radius: 5 5 0 0;");
                }
            }
        });
    }

    private LocalDate parseDate(String iso) {
        if (iso == null || iso.isBlank()) return LocalDate.now();
        try {
            return Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate();
        } catch (Exception ignored) {
            try {
                return OffsetDateTime.parse(iso).toLocalDate();
            } catch (Exception ignored2) {
                return LocalDate.now();
            }
        }
    }

    private void applyCards() {
        revenueValueLabel.setText("₹" + String.format("%,.2f", currentRevenue));
        totalOrdersValueLabel.setText(String.valueOf(currentTotalOrders));
        deliveredValueLabel.setText(String.valueOf(currentDeliveredOrders));
        pendingValueLabel.setText(String.valueOf(currentPendingOrders));
    }

    private void applyProductChart(Map<String, Double> categories) {
        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        if (categories != null) {
            for (Map.Entry<String, Double> e : categories.entrySet()) {
                if (e.getValue() > 0) {
                    data.add(new PieChart.Data(e.getKey(), e.getValue()));
                }
            }
        }
        productChart.setData(data);

        Platform.runLater(() -> {
            for (int i = 0; i < productChart.getData().size(); i++) {
                Node slice = productChart.getData().get(i).getNode();
                if (slice != null) {
                    slice.setStyle("-fx-pie-color: " + PIE_COLORS[i % PIE_COLORS.length] + ";");
                }
            }
        });
    }

    private VBox createCard(String title, Label valueLabel, String gradientBg, String accentColor) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setPrefHeight(120);
        card.setPrefWidth(240);

        card.setStyle(
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 16;"
        );
        card.setEffect(softShadow());

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        valueLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";"
        );

        card.getChildren().addAll(titleLabel, valueLabel);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private void applyStyledButton(Button btn,
                                   String baseBg, String baseText,
                                   String hoverBg, String hoverText,
                                   String borderColor) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + baseBg + ";" +
                "-fx-text-fill: " + baseText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 22;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + hoverBg + ";" +
                "-fx-text-fill: " + hoverText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 22;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: " + GREEN_DARK + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> {
            if (!btn.isDisabled()) btn.setStyle(hover);
        });
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(10);
        shadow.setOffsetY(3);
        shadow.setColor(Color.rgb(16, 56, 40, 0.07));
        return shadow;
    }

    private DropShadow softGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(16);
        shadow.setOffsetY(5);
        shadow.setColor(Color.rgb(214, 188, 133, 0.30));
        return shadow;
    }

    private void generateReport() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Generate Report");
        alert.setHeaderText("Report Generated Successfully");
        alert.setContentText(
                "Dairy Farm Business Report\n\n" +
                "Total Revenue: ₹" + String.format("%,.2f", currentRevenue) + "\n" +
                "Total Orders: " + currentTotalOrders + "\n" +
                "Delivered Orders: " + currentDeliveredOrders + "\n" +
                "Pending Orders: " + currentPendingOrders + "\n\n" +
                "Manufacturing Batches: " + (batchCountValueLabel == null ? "0" : batchCountValueLabel.getText()) + "\n" +
                "Milk Used: " + (milkUsedValueLabel == null ? "0 L" : milkUsedValueLabel.getText()) + "\n" +
                "Quantity Produced: " + (quantityProducedValueLabel == null ? "0" : quantityProducedValueLabel.getText()) + "\n" +
                "Production Cost: " + (productionCostValueLabel == null ? "₹0.00" : productionCostValueLabel.getText()) + "\n\n" +
                "Source: Live Firestore orders, payments, and manufacturing batches."
        );
        alert.showAndWait();
    }
}