package com.example.View.Admin;

import com.example.Controller.FirestoreProductService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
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
    private static final DateTimeFormatter PAYMENT_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a").withZone(ZoneId.systemDefault());

    private final ObservableList<Payment> payments = FXCollections.observableArrayList();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private TableView<Payment> table;
    private TextField searchField;
    private Label countLabel;
    private Label statusLabel;

    public VBox getContent() {
        VBox page = new VBox(18);
        page.setPadding(new Insets(28, 32, 34, 32));
        page.setStyle("-fx-background-color: #f7faf8; -fx-font-family: 'Poppins', 'Segoe UI', 'Arial', sans-serif;");

        Label heading = new Label("Manage Payments");
        heading.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK + ";");
        statusLabel = new Label("Loading successful payments from Firestore...");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_MID + ";");

        VBox titleBox = new VBox(5, heading, statusLabel);
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(event -> fetchPayments());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, titleBox, spacer, refreshButton);
        header.setAlignment(Pos.CENTER_LEFT);

        searchField = new TextField();
        searchField.setPromptText("Search by payment ID, order ID, customer or status...");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterPayments(newValue));
        countLabel = new Label("Successful payments: 0");
        countLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK + ";");
        HBox toolbar = new HBox(14, searchField, countLabel);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        table = new TableView<>(payments);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No successful payments found."));

        TableColumn<Payment, String> paymentIdColumn = new TableColumn<>("Payment ID");
        paymentIdColumn.setCellValueFactory(new PropertyValueFactory<>("paymentId"));
        TableColumn<Payment, String> orderIdColumn = new TableColumn<>("Order ID");
        orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        TableColumn<Payment, String> customerColumn = new TableColumn<>("Customer");
        customerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        TableColumn<Payment, String> dateColumn = new TableColumn<>("Paid At");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("paidAt"));
        TableColumn<Payment, Double> amountColumn = new TableColumn<>("Amount (₹)");
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        TableColumn<Payment, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        table.getColumns().addAll(paymentIdColumn, orderIdColumn, customerColumn, dateColumn, amountColumn, statusColumn);
        table.setStyle("-fx-background-color: white; -fx-border-color: #eadcb9; -fx-border-radius: 10;");
        VBox.setVgrow(table, Priority.ALWAYS);

        page.getChildren().addAll(header, toolbar, table);
        fetchPayments();
        return page;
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
        double total = payments.stream().mapToDouble(Payment::getAmount).sum();
        countLabel.setText("Successful payments: " + payments.size() + "  |  Total: ₹"
                + String.format("%,.2f", total));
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
