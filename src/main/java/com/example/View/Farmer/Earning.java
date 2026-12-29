package com.example.View.Farmer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Earning {

    // Kept original page background + Luxury Organic Light Gold & Poppins Font
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String BG = "#F3F7F1";
    private static final String LIGHT_GOLD = "#e3cb98";
    private static final String LIGHT_GOLD_GLOW = "#edd8aa";
    private static final String FOREST_DARK = "#103828";
    private static final String GREEN = "#0d6e4c";
    private static final String MINT = "#E5F3E8";
    private static final String TEXT = "#1c3326";
    private static final String MUTED = "#55685d";

    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private Label revenueValue;
    private Label expenseValue;
    private Label profitValue;
    private Label ordersValue;
    private Label syncStatusLabel;

    private LineChart<String, Number> revenueChart;
    private BarChart<String, Number> comparisonChart;
    private PieChart expenseChart;

    private ComboBox<String> periodBox;
    private VBox transactionList;

    private final List<EarningEntry> remoteEntries = new ArrayList<>();
    private final List<PaidOrder> remoteOrders = new ArrayList<>();

    public Parent getContent() {

        BorderPane root = new BorderPane();
        root.setStyle(
                "-fx-background-color: " + BG + ";" +
                "-fx-font-family: " + FONT_FAMILY + ";"
        );

        VBox page = new VBox(22);
        page.setPadding(new Insets(26, 30, 34, 30));
        page.setMaxWidth(1320);
        page.setStyle("-fx-background-color: transparent; -fx-font-family: " + FONT_FAMILY + ";");

        // ================= 1. PREMIUM HEADER =================

        HBox header = new HBox(18);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(24, 28, 24, 28));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, #104d37, #197a57, #279c71);" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 20;"
        );
        header.setEffect(softGoldShadow());

        VBox heading = new VBox(7);

        Label eyebrow = new Label("✦  MY DAIRY FARM  •  FARMER PORTAL");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: rgba(246, 228, 188, 0.22);" +
                "-fx-text-fill: #f9eccd;" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 4 12;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );

        Label title = new Label("Earnings & Finance");
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 31px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Label subtitle = new Label("Track your sales, customer payments, and dairy business performance.");
        subtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #dff3e8;");
        subtitle.setWrapText(true);

        syncStatusLabel = new Label("●  Syncing earnings from Firestore...");
        syncStatusLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #f9eccd;");

        heading.getChildren().addAll(eyebrow, title, subtitle, syncStatusLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button refreshBtn = new Button("↻  Sync Earnings");
        String refBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #fff8e6, #f4e2b6);" +
                "-fx-text-fill: " + FOREST_DARK + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 18;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String refHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #f9eccd, #e7c986);" +
                "-fx-text-fill: #0b2b1e;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 18;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #ffffff;" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        refreshBtn.setStyle(refBase);
        refreshBtn.setOnMouseEntered(e -> refreshBtn.setStyle(refHover));
        refreshBtn.setOnMouseExited(e -> refreshBtn.setStyle(refBase));
        refreshBtn.setOnAction(e -> syncEarningsFromFirestore());

        VBox dateBox = new VBox(4);
        dateBox.setAlignment(Pos.CENTER_RIGHT);
        dateBox.setPadding(new Insets(10, 16, 10, 16));
        dateBox.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.14);" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: rgba(249, 236, 205, 0.5);" +
                "-fx-border-radius: 14;"
        );

        Label dateCaption = new Label("TODAY");
        dateCaption.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #f9eccd;");

        Label today = new Label(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        today.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        dateBox.getChildren().addAll(dateCaption, today);
        header.getChildren().addAll(heading, headerSpacer, refreshBtn, dateBox);

        // ================= 2. FILTER BAR =================

        HBox filterBar = new HBox(14);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(16, 22, 16, 22));
        filterBar.setStyle(cardStyle("linear-gradient(to right, #ffffff, #f3faf6, #fbf5e6)"));
        filterBar.setEffect(softShadow());

        VBox filterText = new VBox(3);
        Label filterTitle = headingLabel("Financial Overview");
        Label filterSubtitle = mutedLabel("Totals use this farmer's paid orders and recorded manufacturing costs.");
        filterSubtitle.setWrapText(true);
        filterText.getChildren().addAll(filterTitle, filterSubtitle);

        Region filterSpacer = new Region();
        HBox.setHgrow(filterSpacer, Priority.ALWAYS);

        periodBox = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Last 7 Days",
                        "Last 30 Days",
                        "Last 6 Months",
                        "This Year"
                )
        );
        periodBox.setValue("Last 6 Months");
        periodBox.setPrefWidth(185);
        styleControl(periodBox);

        filterBar.getChildren().addAll(filterText, filterSpacer, periodBox);

        // ================= 3. COLORFUL SUMMARY CARDS =================

        HBox cards = new HBox(18);

        revenueValue = new Label("₹0");
        expenseValue = new Label("₹0");
        profitValue = new Label("₹0");
        ordersValue = new Label("0");

        cards.getChildren().addAll(
                summaryCard("TOTAL REVENUE", "₹", revenueValue, "Total value of paid orders",
                        "linear-gradient(to bottom right, #e1f7ec, #c5ebd9)", "#0b6b45", "#ffffff"),
                summaryCard("TOTAL EXPENSES", "↘", expenseValue, "Recorded manufacturing costs",
                        "linear-gradient(to bottom right, #ffece5, #fbd3c4)", "#b84423", "#ffffff"),
                summaryCard("NET PROFIT", "↗", profitValue, "Revenue minus recorded costs",
                        "linear-gradient(to bottom right, #fff4d6, #f9e0a2)", "#9c6309", "#ffffff"),
                summaryCard("ORDERS SOLD", "▤", ordersValue, "Paid orders in selected period",
                        "linear-gradient(to bottom right, #e6f1ff, #c9e0fd)", "#18599e", "#ffffff")
        );

        // ================= 4. CHARTS =================

        CategoryAxis revenueXAxis = new CategoryAxis();
        revenueXAxis.setLabel("Period");
        NumberAxis revenueYAxis = new NumberAxis();
        revenueYAxis.setLabel("Amount (₹)");
        revenueYAxis.setForceZeroInRange(true);

        revenueChart = new LineChart<>(revenueXAxis, revenueYAxis);
        revenueChart.setTitle("Revenue vs Expenses");
        revenueChart.setAnimated(false);
        revenueChart.setCreateSymbols(true);
        revenueChart.setLegendVisible(true);
        revenueChart.setMinHeight(330);
        revenueChart.setPrefHeight(330);
        revenueChart.setStyle(chartStyle());

        VBox lineCard = new VBox(12);
        lineCard.setPadding(new Insets(22, 24, 22, 24));
        styleCard(lineCard, "linear-gradient(to bottom right, #ffffff, #f2fbf6)");
        lineCard.setEffect(softShadow());

        HBox lineHeading = new HBox(10);
        lineHeading.setAlignment(Pos.CENTER_LEFT);
        VBox lineTitleBox = new VBox(3, headingLabel("Revenue Analytics"),
                mutedLabel("Paid order totals and recorded manufacturing costs by period."));
        Region lineSpacer = new Region();
        HBox.setHgrow(lineSpacer, Priority.ALWAYS);
        lineHeading.getChildren().addAll(lineTitleBox, lineSpacer, softBadge("FINANCIAL TREND", "#d5f2e3", "#0b6b45"));
        lineCard.getChildren().addAll(lineHeading, revenueChart);

        expenseChart = new PieChart();
        expenseChart.setTitle("Recorded Production Costs");
        expenseChart.setLegendVisible(true);
        expenseChart.setLabelsVisible(true);
        expenseChart.setMinHeight(330);
        expenseChart.setPrefHeight(330);
        expenseChart.setStyle(chartStyle());

        VBox expenseCard = new VBox(12);
        expenseCard.setPadding(new Insets(22, 24, 22, 24));
        styleCard(expenseCard, "linear-gradient(to bottom right, #ffffff, #fdf7e8)");
        expenseCard.setEffect(softShadow());
        expenseCard.setPrefWidth(420);
        expenseCard.getChildren().addAll(
                headingLabel("Where Money Goes"),
                mutedLabel("Manufacturing costs grouped by product."),
                expenseChart
        );

        HBox analyticsRow = new HBox(20);
        HBox.setHgrow(lineCard, Priority.ALWAYS);
        analyticsRow.getChildren().addAll(lineCard, expenseCard);

        // Compact net-profit chart for the selected period.
        CategoryAxis comparisonXAxis = new CategoryAxis();
        comparisonXAxis.setLabel("Period");
        NumberAxis comparisonYAxis = new NumberAxis();
        comparisonYAxis.setLabel("Profit (₹)");
        comparisonYAxis.setForceZeroInRange(true);

        comparisonChart = new BarChart<>(comparisonXAxis, comparisonYAxis);
        comparisonChart.setTitle("Net Profit by Period");
        comparisonChart.setAnimated(false);
        comparisonChart.setLegendVisible(false);
        comparisonChart.setCategoryGap(38);
        comparisonChart.setBarGap(6);
        comparisonChart.setMinHeight(235);
        comparisonChart.setPrefHeight(245);
        comparisonChart.setMaxHeight(255);
        comparisonChart.setStyle(chartStyle());

        VBox barCard = new VBox(10);
        barCard.setPadding(new Insets(20, 24, 20, 24));
        styleCard(barCard, "linear-gradient(to bottom right, #ffffff, #f2f7fd)");
        barCard.setEffect(softShadow());

        HBox barTop = new HBox(12);
        barTop.setAlignment(Pos.CENTER_LEFT);
        VBox barTitleBox = new VBox(2,
                headingLabel("Net Profit by Period"),
                mutedLabel("Revenue minus recorded manufacturing costs.")
        );
        Region barSpacer = new Region();
        HBox.setHgrow(barSpacer, Priority.ALWAYS);
        Label growthChip = softBadge("ACTUAL DATA", "#fae8be", "#8a560b");
        barTop.getChildren().addAll(barTitleBox, barSpacer, growthChip);
        barCard.getChildren().addAll(barTop, comparisonChart);

        // ================= 5. COLORFUL TRANSACTION STRIPS =================

        VBox transactionsCard = new VBox(14);
        transactionsCard.setPadding(new Insets(24, 26, 26, 26));
        styleCard(transactionsCard, "linear-gradient(to bottom right, #ffffff, #f7fbf8, #fbf6ea)");
        transactionsCard.setEffect(softGoldShadow());

        HBox transactionHeading = new HBox(12);
        transactionHeading.setAlignment(Pos.CENTER_LEFT);
        VBox transactionTitleBox = new VBox(3,
                headingLabel("Recent Transactions"),
                mutedLabel("Earnings and manufacturing costs recorded for your farmer account")
        );
        Region transactionSpacer = new Region();
        HBox.setHgrow(transactionSpacer, Priority.ALWAYS);
        transactionHeading.getChildren().addAll(
                transactionTitleBox,
                transactionSpacer,
                softBadge("LIVE + RECENT", "#d5f2e3", "#0b6b45")
        );

        GridPane tableHeader = new GridPane();
        tableHeader.setHgap(12);
        tableHeader.setPadding(new Insets(12, 18, 12, 18));
        tableHeader.setStyle(
                "-fx-background-color: linear-gradient(to right, #103b2a, #19573f);" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 12;"
        );

        ColumnConstraints tc1 = new ColumnConstraints(); tc1.setPercentWidth(38);
        ColumnConstraints tc2 = new ColumnConstraints(); tc2.setPercentWidth(22);
        ColumnConstraints tc3 = new ColumnConstraints(); tc3.setPercentWidth(20);
        ColumnConstraints tc4 = new ColumnConstraints(); tc4.setPercentWidth(20);
        tableHeader.getColumnConstraints().addAll(tc1, tc2, tc3, tc4);

        tableHeader.add(headerTableLabel("DESCRIPTION"), 0, 0);
        tableHeader.add(headerTableLabel("DATE"), 1, 0);
        tableHeader.add(headerTableLabel("STATUS"), 2, 0);
        tableHeader.add(headerTableLabel("AMOUNT"), 3, 0);

        transactionList = new VBox(10);
        renderTransactions();

        transactionsCard.getChildren().addAll(transactionHeading, tableHeader, transactionList);

        // ================= 6. INSIGHT & FOOTER =================

        HBox insight = new HBox(16);
        insight.setAlignment(Pos.CENTER_LEFT);
        insight.setPadding(new Insets(20, 24, 20, 24));
        insight.setStyle(
                "-fx-background-color: linear-gradient(to right, #f9e8be, #fff8e6);" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 16;" +
                "-fx-background-radius: 16;"
        );
        insight.setEffect(softShadow());

        Label insightIcon = new Label("✦");
        insightIcon.setAlignment(Pos.CENTER);
        insightIcon.setPrefSize(46, 46);
        insightIcon.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #8f5c0d;" +
                "-fx-background-color: #ffffff;" +
                "-fx-background-radius: 13;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 13;"
        );

        Label insightTitle = new Label("Smart Business Insight");
        insightTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #6e4809;");

        Label insightBody = new Label("Revenue and expenses below are calculated from your Firestore earnings and manufacturing batch records.");
        insightBody.setWrapText(true);
        insightBody.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #7a5414;");

        VBox insightText = new VBox(4, insightTitle, insightBody);
        insight.getChildren().addAll(insightIcon, insightText);

        Label footer = new Label("MY DAIRY FARM  •  Earnings Dashboard  ");
        footer.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + MUTED + ";");
        footer.setMaxWidth(Double.MAX_VALUE);
        footer.setAlignment(Pos.CENTER);

        page.getChildren().addAll(header, filterBar, cards, analyticsRow, barCard, transactionsCard, insight, footer);

        periodBox.setOnAction(e -> updateCharts());
        updateCharts();
        syncEarningsFromFirestore();

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle(
                "-fx-background: " + BG + ";" +
                "-fx-background-color: " + BG + ";" +
                "-fx-border-color: transparent;"
        );

        root.setCenter(scroll);
        return root;
    }

    private void syncEarningsFromFirestore() {
        if (syncStatusLabel != null) {
            syncStatusLabel.setText("●  Syncing earnings from Firestore...");
        }

        String farmerUid = AuthController.Session.getUid();
        String farmerName = AuthController.Session.getName();
        if (farmerUid == null || farmerUid.isBlank()) {
            remoteEntries.clear();
            remoteOrders.clear();
            syncStatusLabel.setText("●  Farmer account identity is missing. Please sign in again.");
            renderTransactions();
            updateCharts();
            return;
        }

        Task<FinanceSnapshot> task = new Task<>() {
            @Override
            protected FinanceSnapshot call() {
                JSONArray orderDocs = firestoreService.fetchAllOrders(true);
                JSONArray earningDocs = firestoreService.fetchEarnings();
                JSONArray batchDocs = firestoreService.listDocuments("manufacturing_batches", 100, true);
                if (orderDocs == null || earningDocs == null || batchDocs == null) {
                    throw new IllegalStateException("Could not load farmer financial data from Firestore.");
                }

                Map<String, PaidOrder> farmerPaidOrders = new HashMap<>();
                Map<String, LocalDate> farmerOrderDates = new HashMap<>();
                List<EarningEntry> entries = new ArrayList<>();
                Set<String> orderRevenueKeys = new HashSet<>();
                for (int i = 0; i < orderDocs.length(); i++) {
                    JSONObject doc = orderDocs.optJSONObject(i);
                    JSONObject fields = doc == null ? null : doc.optJSONObject("fields");
                    if (fields == null || !belongsToFarmer(fields, farmerUid)) continue;

                    String docId = FirestoreProductService.extractDocId(
                            doc.optString("name", ""), "");
                    String orderId = firstNonBlank(
                            FirestoreProductService.getStr(fields, "orderId"),
                            docId
                    );
                    if (orderId.isBlank()) continue;
                    LocalDate orderDate = parseDate(firstNonBlank(
                            FirestoreProductService.getStr(fields, "createdAt"),
                            FirestoreProductService.getStr(fields, "date")
                    ));
                    String orderKey = orderId.toUpperCase(Locale.ROOT);
                    farmerOrderDates.put(orderKey, orderDate);
                    String paymentStatus = firstNonBlank(
                            FirestoreProductService.getStr(fields, "paymentStatus"),
                            FirestoreProductService.getStr(fields, "payment_status")
                    );
                    if (isPaid(paymentStatus)) {
                        farmerPaidOrders.put(orderKey, new PaidOrder(orderDate));
                        double orderAmount = FirestoreProductService.getNum(fields, "totalAmount");
                        if (orderAmount <= 0.0) {
                            orderAmount = FirestoreProductService.getNum(fields, "amount");
                        }
                        if (orderAmount > 0.0) {
                            entries.add(new EarningEntry(
                                    "Customer Order " + orderId,
                                    "Paid order total",
                                    orderDate,
                                    paymentStatus,
                                    orderAmount,
                                    true,
                                    "Customer Orders"
                            ));
                            orderRevenueKeys.add(orderKey);
                        }
                    }
                }

                Set<String> earningKeys = new HashSet<>();
                for (int i = 0; i < earningDocs.length(); i++) {
                    JSONObject doc = earningDocs.optJSONObject(i);
                    JSONObject fields = doc == null ? null : doc.optJSONObject("fields");
                    if (fields == null) continue;

                    String docId = FirestoreProductService.extractDocId(
                            doc.optString("name", ""), "");
                    String orderId = FirestoreProductService.getStr(fields, "orderId");
                    if (orderId.isBlank() && docId.startsWith("ERN-")) {
                        orderId = docId.substring("ERN-".length());
                    }
                    String entryFarmerUid = getOwnerUid(fields);
                    String orderKey = orderId.toUpperCase(Locale.ROOT);
                    boolean belongsToSignedInFarmer = !entryFarmerUid.isBlank()
                            ? farmerUid.equals(entryFarmerUid)
                            : farmerOrderDates.containsKey(orderKey);
                    if (!belongsToSignedInFarmer) continue;

                    String status = firstNonBlank(FirestoreProductService.getStr(fields, "status"), "Paid");
                    if (!isPaid(status)) continue;
                    String uniqueKey = orderKey.isBlank() ? docId : orderKey;
                    if (uniqueKey.isBlank() || !earningKeys.add(uniqueKey)) continue;
                    if (orderRevenueKeys.contains(uniqueKey)) continue;

                    double amount = FirestoreProductService.getNum(fields, "amount");
                    if (amount <= 0.0) amount = FirestoreProductService.getNum(fields, "farmerAmount");
                    if (amount <= 0.0) continue;
                    LocalDate entryDate = parseDate(firstNonBlank(
                            FirestoreProductService.getStr(fields, "createdAt"),
                            FirestoreProductService.getStr(fields, "date")
                    ));
                    if (entryDate == null && !orderKey.isBlank()) {
                        entryDate = farmerOrderDates.get(orderKey);
                    }
                    entries.add(new EarningEntry(
                            "Customer Order " + (orderId.isBlank() ? docId : orderId),
                            "Recorded earnings",
                            entryDate,
                            status,
                            amount,
                            true,
                            "Customer Orders"
                    ));
                }

                for (int i = 0; i < batchDocs.length(); i++) {
                    JSONObject doc = batchDocs.optJSONObject(i);
                    JSONObject fields = doc == null ? null : doc.optJSONObject("fields");
                    if (fields == null || !batchBelongsToFarmer(fields, farmerUid, farmerName)) continue;

                    double cost = FirestoreProductService.getNum(fields, "productionCost");
                    if (cost <= 0.0) continue;
                    String product = firstNonBlank(
                            FirestoreProductService.getStr(fields, "product"),
                            "Manufacturing"
                    );
                    String batchId = firstNonBlank(
                            FirestoreProductService.getStr(fields, "batchId"),
                            FirestoreProductService.extractDocId(doc.optString("name", ""), "Batch")
                    );
                    LocalDate expenseDate = parseDate(firstNonBlank(
                            FirestoreProductService.getStr(fields, "manufactureDate"),
                            FirestoreProductService.getStr(fields, "createdAt"),
                            FirestoreProductService.getStr(fields, "date")
                    ));
                    entries.add(new EarningEntry(
                            product + " Batch " + batchId,
                            "Manufacturing production cost",
                            expenseDate,
                            "Recorded",
                            cost,
                            false,
                            product
                    ));
                }

                entries.sort(Comparator.comparing(
                        EarningEntry::date,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ));
                return new FinanceSnapshot(entries, new ArrayList<>(farmerPaidOrders.values()));
            }
        };

        task.setOnSucceeded(e -> {
            FinanceSnapshot snapshot = task.getValue();
            remoteEntries.clear();
            remoteOrders.clear();
            remoteEntries.addAll(snapshot.entries());
            remoteOrders.addAll(snapshot.orders());

            if (syncStatusLabel != null) {
                syncStatusLabel.setText("●  Loaded " + remoteOrders.size()
                        + " paid orders and " + remoteEntries.size()
                        + " earnings / expense records for your farm.");
            }
            renderTransactions();
            updateCharts();
        });

        task.setOnFailed(e -> {
            remoteEntries.clear();
            remoteOrders.clear();
            Throwable error = task.getException();
            if (syncStatusLabel != null) {
                syncStatusLabel.setText("●  Could not load financial data: "
                        + (error == null || error.getMessage() == null
                        ? "Firestore request failed."
                        : error.getMessage()));
            }
            renderTransactions();
            updateCharts();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void renderTransactions() {
        if (transactionList == null) return;
        transactionList.getChildren().clear();

        List<PeriodBucket> buckets = createBuckets(periodBox.getValue(), LocalDate.now());
        int idx = 0;
        for (EarningEntry entry : remoteEntries) {
            if (entry.date() == null || !isInPeriod(entry.date(), buckets)) continue;
            transactionList.getChildren().add(transactionStrip(
                    entry.title(),
                    entry.detail(),
                    entry.date().format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                    entry.status(),
                    (entry.income() ? "+₹" : "-₹") + formatMoney(entry.amount()),
                    entry.income(),
                    idx++
            ));
        }

        if (idx == 0) {
            Label empty = mutedLabel("No earnings or manufacturing expenses recorded for this period.");
            empty.setWrapText(true);
            empty.setPadding(new Insets(18));
            transactionList.getChildren().add(empty);
        }
    }

    private boolean belongsToFarmer(JSONObject fields, String farmerUid) {
        String ownerUid = getOwnerUid(fields);
        if (!ownerUid.isBlank()) return farmerUid.equals(ownerUid);

        JSONObject itemsField = fields.optJSONObject("items");
        JSONObject arrayValue = itemsField == null ? null : itemsField.optJSONObject("arrayValue");
        JSONArray values = arrayValue == null ? null : arrayValue.optJSONArray("values");
        if (values == null) return false;
        for (int i = 0; i < values.length(); i++) {
            JSONObject item = values.optJSONObject(i);
            JSONObject mapValue = item == null ? null : item.optJSONObject("mapValue");
            JSONObject itemFields = mapValue == null ? null : mapValue.optJSONObject("fields");
            if (itemFields != null && farmerUid.equals(getOwnerUid(itemFields))) return true;
        }
        return false;
    }

    private boolean batchBelongsToFarmer(JSONObject fields, String farmerUid, String farmerName) {
        String ownerUid = getOwnerUid(fields);
        if (!ownerUid.isBlank()) return farmerUid.equals(ownerUid);
        String batchFarmerName = FirestoreProductService.getStr(fields, "farmer");
        return farmerName != null && !farmerName.isBlank()
                && farmerName.trim().equalsIgnoreCase(batchFarmerName.trim());
    }

    private static String getOwnerUid(JSONObject fields) {
        return firstNonBlank(
                FirestoreProductService.getStr(fields, "farmerUid"),
                FirestoreProductService.getStr(fields, "farmerId"),
                FirestoreProductService.getStr(fields, "ownerUid"),
                FirestoreProductService.getStr(fields, "createdByUid")
        );
    }

    private static boolean isPaid(String status) {
        return "PAID".equalsIgnoreCase(status)
                || "SUCCESS".equalsIgnoreCase(status)
                || "RECEIVED".equalsIgnoreCase(status)
                || "COMPLETED".equalsIgnoreCase(status);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value.trim();
        }
        return "";
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDate.parse(value.trim());
        } catch (Exception ignored) {
            try {
                return Instant.parse(value.trim()).atZone(ZoneId.systemDefault()).toLocalDate();
            } catch (Exception ignoredAgain) {
                try {
                    return OffsetDateTime.parse(value.trim()).toLocalDate();
                } catch (Exception ignoredDate) {
                    return null;
                }
            }
        }
    }

    private String formatMoney(double val) {
        return (val == (long) val) ? String.format("%,d", (long) val) : String.format("%,.2f", val);
    }

    private VBox summaryCard(String heading, String symbol, Label value, String description,
                             String gradientBg, String accentColor, String iconBg) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setMinWidth(180);
        card.setPrefWidth(290);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);

        String base =
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 2.2;" +
                "-fx-border-radius: 18;" +
                "-fx-cursor: hand;";
        card.setStyle(base);
        card.setEffect(softShadow());
        card.setOnMouseEntered(e -> {
            card.setStyle(hover);
            card.setEffect(hoverGoldShadow());
            card.setTranslateY(-3);
        });
        card.setOnMouseExited(e -> {
            card.setStyle(base);
            card.setEffect(softShadow());
            card.setTranslateY(0);
        });

        HBox top = new HBox(10);
        top.setAlignment(Pos.CENTER_LEFT);

        Label icon = new Label(symbol);
        icon.setMinSize(42, 42);
        icon.setAlignment(Pos.CENTER);
        icon.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: " + iconBg + ";" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 12;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label category = new Label(heading);
        category.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
        category.setWrapText(true);

        top.getChildren().addAll(icon, spacer, category);

        value.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
        value.setWrapText(true);

        Label desc = new Label(description);
        desc.setWrapText(true);
        desc.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + MUTED + ";");

        card.getChildren().addAll(top, value, desc);
        return card;
    }

    private void updateCharts() {
        List<PeriodBucket> buckets = createBuckets(periodBox.getValue(), LocalDate.now());
        double[] revenues = new double[buckets.size()];
        double[] expenses = new double[buckets.size()];
        double totalRevenue = 0.0;
        double totalExpenses = 0.0;
        Map<String, Double> expenseByProduct = new HashMap<>();

        for (EarningEntry entry : remoteEntries) {
            if (entry.date() == null) continue;
            for (int i = 0; i < buckets.size(); i++) {
                if (!buckets.get(i).contains(entry.date())) continue;
                if (entry.income()) {
                    revenues[i] += entry.amount();
                    totalRevenue += entry.amount();
                } else {
                    expenses[i] += entry.amount();
                    totalExpenses += entry.amount();
                    expenseByProduct.merge(entry.category(), entry.amount(), Double::sum);
                }
                break;
            }
        }

        long paidOrdersInPeriod = remoteOrders.stream()
                .filter(order -> order.date() != null && isInPeriod(order.date(), buckets))
                .count();

        revenueValue.setText("₹" + formatMoney(totalRevenue));
        expenseValue.setText("₹" + formatMoney(totalExpenses));
        profitValue.setText("₹" + formatMoney(totalRevenue - totalExpenses));
        ordersValue.setText(String.format("%,d", paidOrdersInPeriod));

        revenueChart.getData().clear();
        XYChart.Series<String, Number> revenueSeries = new XYChart.Series<>();
        revenueSeries.setName("Revenue");
        XYChart.Series<String, Number> expenseSeries = new XYChart.Series<>();
        expenseSeries.setName("Expenses");
        for (int i = 0; i < buckets.size(); i++) {
            revenueSeries.getData().add(new XYChart.Data<>(buckets.get(i).label(), revenues[i]));
            expenseSeries.getData().add(new XYChart.Data<>(buckets.get(i).label(), expenses[i]));
        }
        revenueChart.getData().addAll(revenueSeries, expenseSeries);

        comparisonChart.getData().clear();
        XYChart.Series<String, Number> profitSeries = new XYChart.Series<>();
        profitSeries.setName("Net Profit");
        String[] barColors = {"#0e7a52", "#1b64b0", "#c47d12", "#6d2eb0", "#0d7d77", "#b84423"};

        for (int i = 0; i < buckets.size(); i++) {
            XYChart.Data<String, Number> d = new XYChart.Data<>(
                    buckets.get(i).label(), revenues[i] - expenses[i]);
            profitSeries.getData().add(d);
        }
        comparisonChart.getData().add(profitSeries);

        // Apply premium colorful fills to bars after layout pass
        Platform.runLater(() -> {
            for (int i = 0; i < profitSeries.getData().size(); i++) {
                Node bar = profitSeries.getData().get(i).getNode();
                if (bar != null) {
                    String color = barColors[i % barColors.length];
                    bar.setStyle(
                            "-fx-bar-fill: " + color + ";" +
                            "-fx-background-radius: 8 8 0 0;"
                    );
                }
            }
            applyChartPalette();
        });

        List<PieChart.Data> expenseData = expenseByProduct.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(entry -> new PieChart.Data(
                        entry.getKey() + " (₹" + formatMoney(entry.getValue()) + ")",
                        entry.getValue()))
                .toList();
        expenseChart.setData(FXCollections.observableArrayList(expenseData));

        String[] pieColors = {"#0e7a52", "#d98218", "#1b64b0", "#6d2eb0", "#c24b3a"};
        Platform.runLater(() -> {
            for (int i = 0; i < expenseChart.getData().size(); i++) {
                Node slice = expenseChart.getData().get(i).getNode();
                if (slice != null) {
                    slice.setStyle("-fx-pie-color: " + pieColors[i % pieColors.length] + ";");
                }
            }
        });
        renderTransactions();
    }

    private List<PeriodBucket> createBuckets(String selectedPeriod, LocalDate today) {
        List<PeriodBucket> buckets = new ArrayList<>();
        if ("Last 7 Days".equals(selectedPeriod)) {
            LocalDate start = today.minusDays(6);
            for (int i = 0; i < 7; i++) {
                LocalDate day = start.plusDays(i);
                buckets.add(new PeriodBucket(
                        day.format(DateTimeFormatter.ofPattern("EEE d")),
                        day,
                        day.plusDays(1)
                ));
            }
        } else if ("Last 30 Days".equals(selectedPeriod)) {
            LocalDate start = today.minusDays(29);
            for (int i = 0; i < 30; i += 7) {
                LocalDate bucketStart = start.plusDays(i);
                LocalDate bucketEnd = bucketStart.plusDays(7);
                if (bucketEnd.isAfter(today.plusDays(1))) bucketEnd = today.plusDays(1);
                buckets.add(new PeriodBucket("Week " + (i / 7 + 1), bucketStart, bucketEnd));
            }
        } else if ("This Year".equals(selectedPeriod)) {
            YearMonth month = YearMonth.of(today.getYear(), 1);
            for (int i = 0; i < 12; i++) {
                YearMonth current = month.plusMonths(i);
                buckets.add(new PeriodBucket(
                        current.format(DateTimeFormatter.ofPattern("MMM")),
                        current.atDay(1),
                        current.plusMonths(1).atDay(1)
                ));
            }
        } else {
            YearMonth start = YearMonth.from(today).minusMonths(5);
            for (int i = 0; i < 6; i++) {
                YearMonth current = start.plusMonths(i);
                buckets.add(new PeriodBucket(
                        current.format(DateTimeFormatter.ofPattern("MMM yy")),
                        current.atDay(1),
                        current.plusMonths(1).atDay(1)
                ));
            }
        }
        return buckets;
    }

    private boolean isInPeriod(LocalDate date, List<PeriodBucket> buckets) {
        return buckets.stream().anyMatch(bucket -> bucket.contains(date));
    }

    private void applyChartPalette() {
        Node lineRev = revenueChart.lookup(".default-color0.chart-series-line");
        if (lineRev != null) {
            lineRev.setStyle("-fx-stroke: #0e7a52; -fx-stroke-width: 3px;");
        }
        Node lineExp = revenueChart.lookup(".default-color1.chart-series-line");
        if (lineExp != null) {
            lineExp.setStyle("-fx-stroke: #d98218; -fx-stroke-width: 3px;");
        }
    }

    // ===== COLORFUL HORIZONTAL TRANSACTION STRIPS =====
    private HBox transactionStrip(String name, String detail, String date, String status,
                                    String amount, boolean income, int index) {
        String[][] incomeThemes = {
                {"linear-gradient(to right, #e3f7ec, #f3fbf7)", "#0b6b45", "#c8f0da"},
                {"linear-gradient(to right, #e6f2ff, #f5f9ff)", "#175ba3", "#d0e6fd"},
                {"linear-gradient(to right, #e7faf8, #f4fcfb)", "#0c756e", "#ccf2ef"}
        };
        String[][] expenseThemes = {
                {"linear-gradient(to right, #fff1e8, #fff9f5)", "#b84423", "#fad6c5"},
                {"linear-gradient(to right, #fff5dc, #fffcf2)", "#9c6309", "#f8e2ae"}
        };

        String[] theme = income
                ? incomeThemes[index % incomeThemes.length]
                : expenseThemes[index % expenseThemes.length];

        GridPane row = new GridPane();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setHgap(12);
        HBox.setHgrow(row, Priority.ALWAYS);

        ColumnConstraints c1 = new ColumnConstraints(); c1.setPercentWidth(38);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setPercentWidth(22);
        ColumnConstraints c3 = new ColumnConstraints(); c3.setPercentWidth(20);
        ColumnConstraints c4 = new ColumnConstraints(); c4.setPercentWidth(20);
        row.getColumnConstraints().addAll(c1, c2, c3, c4);

        VBox description = new VBox(2);
        Label title = new Label(name);
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");
        Label sub = new Label(detail);
        sub.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: " + MUTED + ";");
        description.getChildren().addAll(title, sub);

        Label dateLabel = new Label("📅 " + date);
        dateLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        boolean isPaid = "Paid".equalsIgnoreCase(status) || "Received".equalsIgnoreCase(status);
        Label statusLabel = new Label(isPaid ? "✓  " + status : "●  " + status);
        statusLabel.setPadding(new Insets(5, 12, 5, 12));
        statusLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #ffffff;" +
                "-fx-background-color: " + (income ? theme[1] : "#c24b3a") + ";" +
                "-fx-background-radius: 20;"
        );

        Label amountLabel = new Label(amount);
        amountLabel.setPadding(new Insets(5, 12, 5, 12));
        amountLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + theme[1] + ";" +
                "-fx-background-color: " + theme[2] + ";" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 10;"
        );

        row.add(description, 0, 0);
        row.add(dateLabel, 1, 0);
        row.add(statusLabel, 2, 0);
        row.add(amountLabel, 3, 0);

        HBox strip = new HBox(row);
        strip.setAlignment(Pos.CENTER_LEFT);
        strip.setPadding(new Insets(13, 18, 13, 18));

        String base =
                "-fx-background-color: " + theme[0] + ";" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 14;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: linear-gradient(to right, #fdf4df, #fffaf0);" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: " + LIGHT_GOLD_GLOW + ";" +
                "-fx-border-width: 1.9;" +
                "-fx-border-radius: 14;" +
                "-fx-cursor: hand;";

        strip.setStyle(base);
        strip.setOnMouseEntered(e -> strip.setStyle(hover));
        strip.setOnMouseExited(e -> strip.setStyle(base));
        return strip;
    }

    private String cardStyle(String bg) {
        return "-fx-background-color: " + bg + ";" +
               "-fx-background-radius: 20;" +
               "-fx-border-color: " + LIGHT_GOLD + ";" +
               "-fx-border-width: 1.6;" +
               "-fx-border-radius: 20;";
    }

    private void styleCard(VBox card) {
        card.setStyle(cardStyle("#ffffff"));
    }

    private void styleCard(VBox card, String bg) {
        card.setStyle(cardStyle(bg));
    }

    private Label headingLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");
        return l;
    }

    private Label mutedLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + MUTED + ";");
        return l;
    }

    private Label headerTableLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #f9eccd; -fx-letter-spacing: 0.6px;");
        return l;
    }

    private Label softBadge(String text, String background, String foreground) {
        Label l = new Label(text);
        l.setPadding(new Insets(7, 13, 7, 13));
        l.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + foreground + ";" +
                "-fx-background-color: " + background + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-radius: 20;"
        );
        return l;
    }

    private void styleControl(Node node) {
        node.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fffdf9;" +
                "-fx-border-color: " + LIGHT_GOLD + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 11;" +
                "-fx-background-radius: 11;" +
                "-fx-padding: 6 10;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;"
        );
    }

    private String chartStyle() {
        return "-fx-font-family: " + FONT_FAMILY + "; -fx-background-color: transparent; -fx-legend-visible: true; -fx-padding: 6;";
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(16, 56, 40, 0.10));
        return shadow;
    }

    private DropShadow softGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(16);
        shadow.setOffsetY(5);
        shadow.setColor(Color.rgb(214, 188, 133, 0.28));
        return shadow;
    }

    private DropShadow hoverGoldShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(20);
        shadow.setOffsetY(6);
        shadow.setColor(Color.rgb(214, 188, 133, 0.45));
        return shadow;
    }

    private record EarningEntry(
            String title,
            String detail,
            LocalDate date,
            String status,
            double amount,
            boolean income,
            String category
    ) { }

    private record PaidOrder(LocalDate date) { }

    private record FinanceSnapshot(List<EarningEntry> entries, List<PaidOrder> orders) { }

    private record PeriodBucket(String label, LocalDate start, LocalDate end) {
        private boolean contains(LocalDate date) {
            return !date.isBefore(start) && date.isBefore(end);
        }
    }
}