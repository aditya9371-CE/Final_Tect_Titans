package com.example.View.Admin;

import com.example.Controller.FirestoreProductService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ManagePayments {

    private static final String GREEN_DARK = "#103828";
    private static final String GREEN_MID = "#197a57";
    private static final String GOLD_LIGHT = "#eadcb9";
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String[][] ROW_PALETTES = {
            {"#e4f5ec", "#0f5c3e", "#cbead9"},
            {"#fff5dc", "#8a5a08", "#f7e2ad"},
            {"#e5f0fa", "#1b558a", "#cde2f5"},
            {"#f2e9fb", "#5d2e8c", "#dfd0f2"},
            {"#e6f6f4", "#0e665f", "#c9eae6"}
    };
    private static final DateTimeFormatter PAYMENT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a").withZone(ZoneId.systemDefault());

    private final ObservableList<Payment> payments = FXCollections.observableArrayList();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private TableView<Payment> table;
    private TextField searchField;
    private Label countLabel;
    private Label statusLabel;
    private Label paymentCountValue;
    private Label totalAmountValue;
    private Label latestPaymentValue;

    public VBox getContent() {
        VBox page = new VBox(18);
        page.setPadding(new Insets(28, 32, 34, 32));
        page.setStyle("-fx-background-color: #f7faf8; -fx-font-family: " + FONT_FAMILY + ";");

        Label eyebrow = new Label("MY DAIRY FARM  •  ADMIN FINANCE");
        eyebrow.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK
                + "; -fx-background-color: #fff6dc; -fx-padding: 5 13; -fx-background-radius: 20;"
                + "-fx-border-color: " + GOLD_LIGHT + "; -fx-border-radius: 20;");
        Label heading = new Label("Manage Payments");
        heading.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK + ";");
        Label subtitle = new Label("Review successful transactions, payment status, and collected revenue.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_MID + ";");
        statusLabel = new Label("Loading successful payments from Firestore...");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_MID + ";");

        VBox titleBox = new VBox(5, eyebrow, heading, subtitle, statusLabel);
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        Button refreshButton = new Button("↻  Refresh");
        styleButton(refreshButton, GREEN_MID, "#ffffff");
        refreshButton.setOnAction(event -> fetchPayments());

        HBox header = new HBox(18, titleBox, headerSpacer, refreshButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(22, 28, 22, 28));
        header.setStyle("-fx-background-color: linear-gradient(to right, #c4e6d5, #e3f3ea, #f5e6c4);"
                + "-fx-background-radius: 18; -fx-border-color: " + GOLD_LIGHT
                + "; -fx-border-width: 1.4; -fx-border-radius: 18;");
        header.setEffect(new DropShadow(14, 0, 4, Color.rgb(16, 56, 40, 0.09)));

        paymentCountValue = new Label("0");
        totalAmountValue = new Label("₹0.00");
        latestPaymentValue = new Label("—");
        HBox summaryCards = new HBox(14,
                createSummaryCard("Successful Payments", paymentCountValue, "Completed transactions",
                        "linear-gradient(to bottom right, #d6f5e5, #a9e6c7)", "#12754d"),
                createSummaryCard("Total Collected", totalAmountValue, "Successful payment value",
                        "linear-gradient(to bottom right, #cfe8fc, #a3d0f7)", "#155187"),
                createSummaryCard("Most Recent", latestPaymentValue, "Latest successful payment",
                        "linear-gradient(to bottom right, #ffefcf, #f7dca1)", "#8a5405"));
        for (javafx.scene.Node card : summaryCards.getChildren()) {
            HBox.setHgrow(card, Priority.ALWAYS);
        }

        searchField = new TextField();
        searchField.setPromptText("Search by payment ID, order ID, customer or status...");
        searchField.setPrefHeight(44);
        searchField.setStyle("-fx-background-color: white; -fx-border-color: " + GOLD_LIGHT
                + "; -fx-border-radius: 11; -fx-background-radius: 11; -fx-padding: 7 13;"
                + "-fx-font-size: 13px;");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterPayments(newValue));
        countLabel = new Label("Showing 0 payments");
        countLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK
                + "; -fx-background-color: #e5f4eb; -fx-padding: 10 14; -fx-background-radius: 20;");
        HBox toolbar = new HBox(14, searchField, countLabel);
        toolbar.setPadding(new Insets(12, 14, 12, 14));
        toolbar.setStyle("-fx-background-color: #fcfdfb; -fx-background-radius: 14;"
                + "-fx-border-color: " + GOLD_LIGHT + "; -fx-border-radius: 14;");
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        table = new TableView<>(payments);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No successful payments found."));
        table.setFixedCellSize(54);
        table.setPrefHeight(600);
        table.setMinHeight(420);
        table.setMaxHeight(Double.MAX_VALUE);
        table.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"
                + "-fx-table-cell-border-color: #edf1ed;");

        TableColumn<Payment, String> paymentIdColumn = new TableColumn<>("Payment ID");
        paymentIdColumn.setCellValueFactory(new PropertyValueFactory<>("paymentId"));
        TableColumn<Payment, String> orderIdColumn = new TableColumn<>("Order ID");
        orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        TableColumn<Payment, String> customerColumn = new TableColumn<>("Customer");
        customerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        TableColumn<Payment, String> dateColumn = new TableColumn<>("Paid At");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("paidAt"));
        stylePaymentColumn(paymentIdColumn, true);
        stylePaymentColumn(orderIdColumn, true);
        stylePaymentColumn(customerColumn, false);
        stylePaymentColumn(dateColumn, false);
        TableColumn<Payment, Double> amountColumn = new TableColumn<>("Amount (₹)");
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                setText(empty || amount == null ? null : "₹" + String.format("%,.2f", amount));
                setAlignment(Pos.CENTER_RIGHT);
                setStyle(empty ? "-fx-background-color: transparent;" : paymentCellStyle(this, false));
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                if (!isEmpty() && getItem() != null) {
                    updateItem(getItem(), false);
                }
            }
        });
        TableColumn<Payment, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null || status.isBlank()) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }
                Label badge = new Label(status.replace('_', ' '));
                badge.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #126344;"
                        + "-fx-background-color: #d8f3e4; -fx-padding: 5 10; -fx-background-radius: 20;");
                setText(null);
                setGraphic(badge);
                setAlignment(Pos.CENTER);
                setStyle(paymentCellStyle(this, false));
                Tooltip.install(badge, new Tooltip(status));
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                if (!isEmpty() && getItem() != null) {
                    updateItem(getItem(), false);
                }
            }
        });
        table.getColumns().addAll(paymentIdColumn, orderIdColumn, customerColumn, dateColumn, amountColumn, statusColumn);
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox tableCard = new VBox(12, table);
        tableCard.setPadding(new Insets(16));
        tableCard.setStyle("-fx-background-color: #fcfdfb; -fx-background-radius: 18;"
                + "-fx-border-color: " + GOLD_LIGHT + "; -fx-border-width: 1.4; -fx-border-radius: 18;");
        tableCard.setEffect(new DropShadow(12, 0, 4, Color.rgb(16, 56, 40, 0.08)));
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        page.getChildren().addAll(header, summaryCards, toolbar, tableCard);
        updatePaymentSummary();
        fetchPayments();
        return page;
    }

    private VBox createSummaryCard(String title, Label value, String subtitle, String background, String accent) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK + ";");
        value.setWrapText(true);
        value.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + accent + ";");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setWrapText(true);
        subtitleLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " + GREEN_MID + ";");
        VBox card = new VBox(7, titleLabel, value, subtitleLabel);
        card.setPadding(new Insets(16, 18, 16, 18));
        card.setMinHeight(112);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: " + background + "; -fx-background-radius: 16;"
                + "-fx-border-color: " + GOLD_LIGHT + "; -fx-border-radius: 16;");
        return card;
    }

    private <T> void stylePaymentColumn(TableColumn<Payment, T> column, boolean accentText) {
        column.setCellFactory(tableColumn -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }
                setText(String.valueOf(item));
                setAlignment(Pos.CENTER);
                setStyle(paymentCellStyle(this, accentText));
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                if (!isEmpty() && getItem() != null) {
                    updateItem(getItem(), false);
                }
            }
        });
    }

    private String paymentCellStyle(TableCell<?, ?> cell, boolean accentText) {
        int rowIndex = cell.getTableRow() == null ? cell.getIndex() : cell.getTableRow().getIndex();
        String[] palette = ROW_PALETTES[Math.max(0, rowIndex) % ROW_PALETTES.length];
        boolean selected = cell.getTableRow() != null && cell.getTableRow().isSelected();
        return "-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px;"
                + " -fx-font-weight: bold; -fx-text-fill: "
                + (accentText ? palette[1] : GREEN_DARK) + "; -fx-background-color: "
                + (selected ? palette[2] : palette[0])
                + "; -fx-border-color: transparent transparent #e8dec5 transparent;"
                + " -fx-border-width: 0 0 1 0; -fx-padding: 8 12;";
    }

    private void styleButton(Button button, String background, String foreground) {
        button.setStyle("-fx-background-color: " + background + "; -fx-text-fill: " + foreground + ";"
                + "-fx-font-weight: bold; -fx-padding: 10 18; -fx-background-radius: 10;"
                + "-fx-border-color: " + GOLD_LIGHT + "; -fx-border-radius: 10; -fx-cursor: hand;");
    }

    private void updatePaymentSummary() {
        if (paymentCountValue == null) return;
        paymentCountValue.setText(String.valueOf(payments.size()));
        totalAmountValue.setText("₹" + String.format("%,.2f",
                payments.stream().mapToDouble(Payment::getAmount).sum()));
        latestPaymentValue.setText(payments.isEmpty() ? "—" : payments.get(0).getPaidAt());
        latestPaymentValue.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #8a5405;");
    }

    private void fetchPayments() {
        statusLabel.setText("Loading successful payments from Firestore...");
        Task<List<Payment>> task = new Task<>() {
            @Override
            protected List<Payment> call() {
                JSONArray paymentDocuments = firestoreService.fetchPayments();
                if (paymentDocuments == null) {
                    throw new IllegalStateException("Could not read the payments collection.");
                }

                JSONArray orderDocuments = firestoreService.fetchAllOrders(true);
                if (orderDocuments == null) {
                    throw new IllegalStateException("Could not read order details for payment history.");
                }
                Map<String, JSONObject> ordersById = indexOrders(orderDocuments);

                List<Payment> loaded = new ArrayList<>();
                for (int i = 0; i < paymentDocuments.length(); i++) {
                    JSONObject document = paymentDocuments.optJSONObject(i);
                    JSONObject fields = document == null ? null : document.optJSONObject("fields");
                    if (fields == null) continue;

                    String status = firstNonBlank(
                            fieldString(fields, "status"),
                            fieldString(fields, "paymentStatus")
                    );
                    if (!isSuccessful(status)) continue;

                    String docId = FirestoreProductService.extractDocId(
                            document.optString("name", ""), "");
                    String paymentId = firstNonBlank(fieldString(fields, "paymentId"), docId);
                    String orderId = fieldString(fields, "orderId");
                    JSONObject order = ordersById.get(orderId);
                    JSONObject orderFields = order == null ? null : order.optJSONObject("fields");

                    String customerName = firstNonBlank(
                            FirestoreProductService.getStr(orderFields, "customerName"),
                            fieldString(fields, "customerName"),
                            fieldString(fields, "customerEmail"),
                            fieldString(fields, "customerUid"),
                            "-"
                    );
                    double amount = FirestoreProductService.getNum(fields, "amount");
                    if (amount <= 0.0 && orderFields != null) {
                        amount = FirestoreProductService.getNum(orderFields, "totalAmount");
                        if (amount <= 0.0) {
                            amount = FirestoreProductService.getNum(orderFields, "farmerAmount")
                                    + FirestoreProductService.getNum(orderFields, "transportAmount");
                        }
                    }

                    Instant paidTimestamp = parseTimestamp(firstNonBlank(
                            fieldString(fields, "paidAt"),
                            fieldString(fields, "createdAt"),
                            fieldString(fields, "date")
                    ));
                    loaded.add(new Payment(
                            paymentId,
                            orderId.isBlank() ? "-" : orderId,
                            customerName,
                            paidTimestamp,
                            amount,
                            status
                    ));
                }

                loaded.sort(Comparator.comparing(Payment::getSortTimestamp).reversed());
                return loaded;
            }
        };

        task.setOnSucceeded(event -> {
            payments.setAll(task.getValue());
            statusLabel.setText("Loaded " + payments.size() + " successful payments, newest first.");
            updatePaymentSummary();
            filterPayments(searchField.getText());
        });
        task.setOnFailed(event -> {
            Throwable error = task.getException();
            statusLabel.setText("Failed to load payments: "
                    + (error == null || error.getMessage() == null ? "Firestore request failed." : error.getMessage()));
        });

        Thread worker = new Thread(task, "admin-payments-fetch");
        worker.setDaemon(true);
        worker.start();
    }

    private Map<String, JSONObject> indexOrders(JSONArray orderDocuments) {
        Map<String, JSONObject> ordersById = new HashMap<>();
        for (int i = 0; i < orderDocuments.length(); i++) {
            JSONObject document = orderDocuments.optJSONObject(i);
            JSONObject fields = document == null ? null : document.optJSONObject("fields");
            if (fields == null) continue;
            String docId = FirestoreProductService.extractDocId(document.optString("name", ""), "");
            String orderId = firstNonBlank(FirestoreProductService.getStr(fields, "orderId"), docId);
            if (!orderId.isBlank()) ordersById.put(orderId, document);
        }
        return ordersById;
    }

    private void filterPayments(String keyword) {
        if (table == null) return;
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            table.setItems(payments);
        } else {
            ObservableList<Payment> filtered = FXCollections.observableArrayList();
            for (Payment payment : payments) {
                if (payment.paymentId.toLowerCase(Locale.ROOT).contains(query)
                        || payment.orderId.toLowerCase(Locale.ROOT).contains(query)
                        || payment.customerName.toLowerCase(Locale.ROOT).contains(query)
                        || payment.status.toLowerCase(Locale.ROOT).contains(query)) {
                    filtered.add(payment);
                }
            }
            table.setItems(filtered);
        }
        countLabel.setText("Showing " + table.getItems().size() + " of " + payments.size() + " payments");
    }

    private static boolean isSuccessful(String status) {
        return switch (status == null ? "" : status.trim().toUpperCase(Locale.ROOT)) {
            case "PAID", "SUCCESSFUL", "SUCCESS", "SUCCEEDED", "COMPLETED" -> true;
            default -> false;
        };
    }

    private static Instant parseTimestamp(String value) {
        if (value == null || value.isBlank()) return Instant.EPOCH;
        String timestamp = value.trim();
        try {
            return Instant.parse(timestamp);
        } catch (Exception ignored) {
            try {
                return OffsetDateTime.parse(timestamp).toInstant();
            } catch (Exception ignoredAgain) {
                try {
                    return LocalDate.parse(timestamp).atStartOfDay(ZoneId.systemDefault()).toInstant();
                } catch (Exception ignoredDate) {
                    return Instant.EPOCH;
                }
            }
        }
    }

    private static String fieldString(JSONObject fields, String key) {
        JSONObject value = fields == null ? null : fields.optJSONObject(key);
        if (value == null) return "";
        return firstNonBlank(value.optString("stringValue", ""), value.optString("timestampValue", ""));
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value.trim();
        }
        return "";
    }

    public static class Payment {
        private final String paymentId;
        private final String orderId;
        private final String customerName;
        private final Instant sortTimestamp;
        private final String paidAt;
        private final double amount;
        private final String status;

        Payment(String paymentId, String orderId, String customerName, Instant sortTimestamp, double amount, String status) {
            this.paymentId = paymentId;
            this.orderId = orderId;
            this.customerName = customerName;
            this.sortTimestamp = sortTimestamp;
            this.paidAt = sortTimestamp.equals(Instant.EPOCH) ? "Date unavailable" : PAYMENT_DATE_FORMAT.format(sortTimestamp);
            this.amount = amount;
            this.status = status;
        }

        public String getPaymentId() { return paymentId; }
        public String getOrderId() { return orderId; }
        public String getCustomerName() { return customerName; }
        public String getPaidAt() { return paidAt; }
        public double getAmount() { return amount; }
        public String getStatus() { return status; }
        public Instant getSortTimestamp() { return sortTimestamp; }
    }
}
