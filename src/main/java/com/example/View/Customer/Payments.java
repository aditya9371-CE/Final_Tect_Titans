package com.example.View.Customer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.Razorpay;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class Payments {

    private static final BigDecimal TRANSPORT_RATE = new BigDecimal("0.20");

    private static final String GREEN = "#114e3e";
    private static final String LIGHT_GREEN = "#37a987";
    private static final DateTimeFormatter PAYMENT_TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a").withZone(ZoneId.systemDefault());

    public static final String PROJECT_ID = "dairyfarm-superx";
    public static final String API_KEY = "AIzaSyAkvHX2e4cHqv4BFbrRkV5wFT-2rOECWwEY";
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private static final ObservableList<Payment> payments =
            FXCollections.observableArrayList();

    private Label totalLabel;
    private Label statusLabel;
    private VBox paymentList;
    private ScrollPane scrollPane;

    public VBox getContent() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: #f5f8f6;");

        Label heading = new Label("Payment History");
        heading.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN + ";"
        );

        Label subtitle = new Label("View and pay your pending dairy orders (includes one-time 20% transport fee)");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #777;");

        statusLabel = new Label("Syncing payments...");
        statusLabel.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #4f6358;");

        VBox titleBox = new VBox(4, heading, subtitle, statusLabel);

        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + GREEN + ";" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #cfe0d5;" +
                "-fx-border-radius: 8;" +
                "-fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> fetchPaymentsFromFirestore());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox headerRow = new HBox(12, titleBox, spacer, refreshBtn);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        totalLabel = new Label();
        totalLabel.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN + ";"
        );

        paymentList = new VBox(12);
        refreshPaymentsUI();

        scrollPane = new ScrollPane(paymentList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        page.getChildren().addAll(headerRow, totalLabel, new Separator(), scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        fetchPaymentsFromFirestore();
        return page;
    }

    private void refreshPaymentsUI() {
        if (paymentList == null) return;
        double prevVvalue = scrollPane != null ? scrollPane.getVvalue() : 0.0;
        paymentList.getChildren().clear();
        List<Payment> newestFirst = payments.stream()
                .filter(Payments::isHistoryPayment)
                .sorted(Comparator.comparing((Payment payment) -> payment.sortTimestamp).reversed())
                .toList();

        if (newestFirst.isEmpty()) {
            Label empty = new Label("No payment history with a positive amount is available.");
            empty.setStyle("-fx-font-size: 15px; -fx-text-fill: #888;");
            paymentList.getChildren().add(empty);
        } else {
            for (Payment payment : newestFirst) {
                paymentList.getChildren().add(createPaymentCard(payment));
            }
        }
        updateTotal();
        if (scrollPane != null) {
            final double v = prevVvalue;
            Platform.runLater(() -> scrollPane.setVvalue(v));
        }
    }

    private void updateTotal() {
        if (totalLabel == null) return;
        double total = payments.stream()
                .filter(Payments::isHistoryPayment)
                .filter(p -> !p.status.equalsIgnoreCase("Cancelled"))
                .mapToDouble(p -> p.amount)
                .sum();
        double farmerTotal = payments.stream()
                .filter(Payments::isHistoryPayment)
                .filter(p -> !p.status.equalsIgnoreCase("Cancelled"))
                .mapToDouble(p -> p.farmerAmount)
                .sum();
        double transportTotal = payments.stream()
                .filter(Payments::isHistoryPayment)
                .filter(p -> !p.status.equalsIgnoreCase("Cancelled"))
                .mapToDouble(p -> p.transportAmount)
                .sum();

        totalLabel.setText(
                "Total Payments: ₹" + String.format("%.2f", total) +
                "  (Farmer: ₹" + String.format("%.2f", farmerTotal) +
                " • Transport 20%: ₹" + String.format("%.2f", transportTotal) + ")"
        );
    }

    private VBox createPaymentCard(Payment payment) {
        boolean isPaid = "Paid".equalsIgnoreCase(payment.status)
                || "Successful".equalsIgnoreCase(payment.status);

        VBox card = new VBox(10);
        card.setPadding(new Insets(18));
        card.setStyle(
                "-fx-background-color: " + (isPaid ? "#f2fbf6;" : "white;") +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + (isPaid ? "#86efac;" : "#e0e8e3;") +
                "-fx-border-radius: 12;"
        );

        Label amount = new Label("₹" + String.format("%.2f", payment.amount));
        amount.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + GREEN + ";");

        Label splitInfo = new Label(
                "Farmer (100%): ₹" + String.format("%.2f", payment.farmerAmount) +
                "  |  Transport (20%): ₹" + String.format("%.2f", payment.transportAmount)
        );
        splitInfo.setStyle("-fx-text-fill: #3f5248; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        Label meta = new Label("Order: " + payment.orderId + "  |  Payment ID: " + payment.paymentId);
        meta.setStyle("-fx-text-fill: #555; -fx-font-size: 12px;");

        Label date = new Label("Payment Date: " + payment.date);
        date.setStyle("-fx-text-fill: #666;");

        Label status = new Label("Status: " + (isPaid ? "Successful" : payment.status));
        status.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + getStatusColor(isPaid ? "Successful" : payment.status) + ";"
        );

        String timeText = payment.sortTimestamp == null || Instant.EPOCH.equals(payment.sortTimestamp)
                ? "Time unavailable"
                : PAYMENT_TIME_FORMAT.format(payment.sortTimestamp);
        Label time = new Label(timeText);
        time.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + GREEN
                + "; -fx-background-color: #e8f4ed; -fx-padding: 5 9; -fx-background-radius: 12;");

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        VBox paymentMeta = new VBox(5, time, status);
        paymentMeta.setAlignment(Pos.CENTER_RIGHT);
        topRow.getChildren().addAll(amount, gap, paymentMeta);

        Label cardMsg = new Label(isPaid ? "Successful ✅ Payment verified & Paid!" : "");
        cardMsg.setVisible(isPaid);
        cardMsg.setManaged(isPaid);
        cardMsg.setStyle(
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #166534;" +
                "-fx-background-color: #dcfce7;" +
                "-fx-padding: 5 10;" +
                "-fx-background-radius: 6;"
        );

        card.getChildren().addAll(topRow, splitInfo, meta, date, cardMsg);

        if (!isPaid && !"Cancelled".equalsIgnoreCase(payment.status)) {
            Button payNowBtn = new Button("Pay Now");
            payNowBtn.setStyle(
                    "-fx-background-color: " + LIGHT_GREEN + ";" +
                    "-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 9 18;" +
                    "-fx-background-radius: 8;" +
                    "-fx-cursor: hand;"
            );

            HBox actionRow = new HBox(10, payNowBtn);
            actionRow.setAlignment(Pos.CENTER_LEFT);
            card.getChildren().add(actionRow);

            payNowBtn.setOnAction(e -> {
                if ("Verify Payment".equals(payNowBtn.getText())) {
                    String linkId = payment.paymentLinkId != null ? payment.paymentLinkId : "";
                    verifyAndFinalizePayment(payment, linkId, payNowBtn, status, cardMsg, card, amount, splitInfo);
                } else {
                    payPendingPayment(payment, payNowBtn, status, cardMsg);
                }
            });
        }

        return card;
    }

    private void payPendingPayment(Payment payment, Button payNowBtn, Label statusLbl, Label cardMsg) {
        payNowBtn.setDisable(true);
        payNowBtn.setText("Opening Razorpay...");
        if (statusLabel != null) {
            statusLabel.setText("Creating Razorpay payment link for " + payment.orderId + "...");
        }

        Task<Razorpay.PaymentLinkResult> linkTask = new Task<>() {
            @Override
            protected Razorpay.PaymentLinkResult call() throws Exception {
                return Razorpay.startPaymentLinkWithResult(
                        payment.amount,
                        payment.orderId,
                        "My Dairy Farm - Order " + payment.orderId
                );
            }
        };

        linkTask.setOnSucceeded(ev -> {
            Razorpay.PaymentLinkResult result = linkTask.getValue();
            final String linkId = result != null ? result.id() : "";
            payment.paymentLinkId = linkId;

            payNowBtn.setDisable(false);
            payNowBtn.setText("Verify Payment");

            cardMsg.setVisible(true);
            cardMsg.setManaged(true);
            cardMsg.setText("Razorpay link opened. Complete payment & click Verify Payment.");
            cardMsg.setStyle(
                    "-fx-font-size: 12.5px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #075985;" +
                    "-fx-background-color: #e0f2fe;" +
                    "-fx-padding: 5 10;" +
                    "-fx-background-radius: 6;"
            );

            if (statusLabel != null) {
                statusLabel.setText("Razorpay link opened for " + payment.orderId + ". Click Verify Payment.");
            }
            statusLbl.setText("Status: Pending (Awaiting Verification)");
        });

        linkTask.setOnFailed(ev -> {
            payNowBtn.setDisable(false);
            payNowBtn.setText("Pay Now");
            Throwable ex = linkTask.getException();
            String msg = (ex != null && ex.getMessage() != null) ? ex.getMessage() : "Unable to open Razorpay";
            if (statusLabel != null) statusLabel.setText("Razorpay failed: " + msg);
            new Alert(Alert.AlertType.ERROR, msg).showAndWait();
        });

        Thread worker = new Thread(linkTask);
        worker.setDaemon(true);
        worker.start();
    }

    private void verifyAndFinalizePayment(
            Payment payment,
            String paymentLinkId,
            Button payNowBtn,
            Label statusLbl,
            Label cardMsg,
            VBox card,
            Label amountLbl,
            Label splitLbl
    ) {
        payNowBtn.setDisable(true);
        payNowBtn.setText("Verifying...");
        if (statusLabel != null) {
            statusLabel.setText("Verifying payment for " + payment.orderId + "...");
        }

        Task<Boolean> verifyTask = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                return Razorpay.isPaymentLinkPaid(paymentLinkId);
            }
        };

        verifyTask.setOnSucceeded(ev -> {
            if (Boolean.TRUE.equals(verifyTask.getValue())) {
                finalizePaymentInFirestore(payment, paymentLinkId, payNowBtn, statusLbl, cardMsg, card, amountLbl, splitLbl);
            } else {
                payNowBtn.setDisable(false);
                payNowBtn.setText("Verify Payment");
                cardMsg.setVisible(true);
                cardMsg.setManaged(true);
                cardMsg.setText("Not Paid yet on Razorpay. Complete payment and click Verify Payment again.");
                cardMsg.setStyle(
                        "-fx-font-size: 12.5px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #92400e;" +
                        "-fx-background-color: #fef3c7;" +
                        "-fx-padding: 5 10;" +
                        "-fx-background-radius: 6;"
                );
                if (statusLabel != null) {
                    statusLabel.setText("Payment not completed yet on Razorpay.");
                }
            }
        });

        verifyTask.setOnFailed(ev -> {
            payNowBtn.setDisable(false);
            payNowBtn.setText("Verify Payment");
            Throwable ex = verifyTask.getException();
            String msg = (ex != null && ex.getMessage() != null) ? ex.getMessage() : "Verification failed";
            cardMsg.setVisible(true);
            cardMsg.setManaged(true);
            cardMsg.setText("Verification error: " + msg);
            cardMsg.setStyle(
                    "-fx-font-size: 12.5px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #991b1b;" +
                    "-fx-background-color: #fee2e2;" +
                    "-fx-padding: 5 10;" +
                    "-fx-background-radius: 6;"
            );
            if (statusLabel != null) statusLabel.setText("Verification error: " + msg);
        });

        Thread worker = new Thread(verifyTask);
        worker.setDaemon(true);
        worker.start();
    }

    private void finalizePaymentInFirestore(
            Payment payment,
            String paymentLinkId,
            Button payNowBtn,
            Label statusLbl,
            Label cardMsg,
            VBox card,
            Label amountLbl,
            Label splitLbl
    ) {
        payNowBtn.setDisable(true);
        payNowBtn.setText("Processing...");
        if (statusLabel != null) statusLabel.setText("Confirming payment for " + payment.orderId + "...");

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                String paidAt = Instant.now().toString();
                String today = LocalDate.now().toString();
                String safeLinkId = paymentLinkId == null ? "" : paymentLinkId;
                String customerUid = AuthController.Session.getUid() == null ? "" : AuthController.Session.getUid();
                if (!payment.customerUid.isBlank()) customerUid = payment.customerUid;

                boolean orderOk = false;
                boolean hasOrderId = payment.orderId != null
                        && !payment.orderId.isBlank()
                        && !"N/A".equals(payment.orderId);

                if (hasOrderId) {
                    orderOk = patchFields("orders", payment.orderId, new JSONObject()
                            .put("paymentStatus", new JSONObject().put("stringValue", "Paid"))
                            .put("orderStatus", new JSONObject().put("stringValue", "WAITING_TRANSPORT"))
                            .put("transportDecision", new JSONObject().put("stringValue", "PENDING"))
                            .put("farmerDecision", new JSONObject().put("stringValue", "PENDING"))
                            .put("paymentLinkId", new JSONObject().put("stringValue", safeLinkId))
                            .put("farmerAmount", new JSONObject().put("doubleValue", payment.farmerAmount))
                            .put("transportAmount", new JSONObject().put("doubleValue", payment.transportAmount))
                            .put("farmerUid", new JSONObject().put("stringValue", payment.farmerUid))
                            .put("farmerAddress", new JSONObject().put("stringValue", payment.farmerAddress))
                            .put("pickupAddress", new JSONObject().put("stringValue", payment.farmerAddress))
                            .put("sourceAddress", new JSONObject().put("stringValue", payment.farmerAddress))
                            .put("customerAddress", new JSONObject().put("stringValue", payment.customerAddress))
                            .put("deliveryAddress", new JSONObject().put("stringValue", payment.customerAddress))
                            .put("address", new JSONObject().put("stringValue", payment.customerAddress))
                            .put("paidAt", new JSONObject().put("stringValue", paidAt))
                            .put("confirmedAt", new JSONObject().put("stringValue", paidAt)));
                }

                boolean trReqOk = false;
                if (hasOrderId) {
                    String trReqId = "TR-REQ-" + payment.orderId;
                    trReqOk = patchFields("transport_requests", trReqId, new JSONObject()
                            .put("requestId", new JSONObject().put("stringValue", trReqId))
                            .put("orderId", new JSONObject().put("stringValue", payment.orderId))
                            .put("paymentId", new JSONObject().put("stringValue", payment.paymentId))
                            .put("paymentLinkId", new JSONObject().put("stringValue", safeLinkId))
                            .put("customerUid", new JSONObject().put("stringValue", customerUid))
                            .put("farmerUid", new JSONObject().put("stringValue", payment.farmerUid))
                            .put("farmerAddress", new JSONObject().put("stringValue", payment.farmerAddress))
                            .put("pickupAddress", new JSONObject().put("stringValue", payment.farmerAddress))
                            .put("sourceAddress", new JSONObject().put("stringValue", payment.farmerAddress))
                            .put("customerAddress", new JSONObject().put("stringValue", payment.customerAddress))
                            .put("deliveryAddress", new JSONObject().put("stringValue", payment.customerAddress))
                            .put("destinationAddress", new JSONObject().put("stringValue", payment.customerAddress))
                            .put("farmerAmount", new JSONObject().put("doubleValue", payment.farmerAmount))
                            .put("transportAmount", new JSONObject().put("doubleValue", payment.transportAmount))
                            .put("transportFeeType", new JSONObject().put("stringValue", "ONE_TIME_PER_ORDER"))
                            .put("paymentStatus", new JSONObject().put("stringValue", "Paid"))
                            .put("transportDecision", new JSONObject().put("stringValue", "PENDING"))
                            .put("farmerDecision", new JSONObject().put("stringValue", "PENDING"))
                            .put("status", new JSONObject().put("stringValue", "NEW"))
                            .put("date", new JSONObject().put("stringValue", today))
                            .put("createdAt", new JSONObject().put("stringValue", paidAt))
                            .put("paidAt", new JSONObject().put("stringValue", paidAt)));
                }

                boolean payOk = hasOrderId && patchFields("payments", payment.paymentId, new JSONObject()
                        .put("status", new JSONObject().put("stringValue", "Paid"))
                        .put("amount", new JSONObject().put("doubleValue", 0.0))
                        .put("farmerAmount", new JSONObject().put("doubleValue", 0.0))
                        .put("transportAmount", new JSONObject().put("doubleValue", 0.0))
                        .put("paymentLinkId", new JSONObject().put("stringValue", safeLinkId))
                        .put("paidAt", new JSONObject().put("stringValue", paidAt)));

                patchFields("notifications", "NOTIF-TRANSPORT-PAID-" + payment.paymentId, new JSONObject()
                        .put("targetRole", new JSONObject().put("stringValue", "TRANSPORT"))
                        .put("orderId", new JSONObject().put("stringValue", payment.orderId))
                        .put("paymentId", new JSONObject().put("stringValue", payment.paymentId))
                        .put("type", new JSONObject().put("stringValue", "TRANSPORT_FEE_READY"))
                        .put("amount", new JSONObject().put("doubleValue", payment.transportAmount))
                        .put("message", new JSONObject().put("stringValue",
                                "New paid delivery request " + payment.orderId + " (20% fee: ₹"
                                        + String.format("%.2f", payment.transportAmount) + "). Accept or Reject."))
                        .put("read", new JSONObject().put("booleanValue", false))
                        .put("createdAt", new JSONObject().put("stringValue", paidAt)));

                return hasOrderId && orderOk && trReqOk && payOk;
            }
        };

        task.setOnSucceeded(ev -> {
            if (!Boolean.TRUE.equals(task.getValue())) {
                payNowBtn.setDisable(false);
                payNowBtn.setText("Verify Payment");
                statusLbl.setText("Status: Sync Failed");
                statusLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #d64545;");
                cardMsg.setVisible(true);
                cardMsg.setManaged(true);
                cardMsg.setText("Firestore update failed. Check Console / Token & retry.");
                cardMsg.setStyle(
                        "-fx-font-size: 12.5px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #991b1b;" +
                        "-fx-background-color: #fee2e2;" +
                        "-fx-padding: 5 10;" +
                        "-fx-background-radius: 6;"
                );
                if (statusLabel != null) statusLabel.setText("Payment sync incomplete. Please retry.");
                return;
            }

            payment.status = "Paid";
            payment.amount = 0.0;
            payment.farmerAmount = 0.0;
            payment.transportAmount = 0.0;

            amountLbl.setText("₹0.00");
            splitLbl.setText("Farmer (100%): ₹0.00  |  Transport (20%): ₹0.00");

            MyOrders.updateOrderStatus(payment.orderId, "WAITING_TRANSPORT");

            statusLbl.setText("Status: Successful");
            statusLbl.setStyle(
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #16a34a;"
            );

            cardMsg.setVisible(true);
            cardMsg.setManaged(true);
            cardMsg.setText("Successful ✅ Payment verified & Paid!");
            cardMsg.setStyle(
                    "-fx-font-size: 12.5px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #166534;" +
                    "-fx-background-color: #dcfce7;" +
                    "-fx-padding: 5 10;" +
                    "-fx-background-radius: 6;"
            );

            card.setStyle(
                    "-fx-background-color: #f2fbf6;" +
                    "-fx-background-radius: 12;" +
                    "-fx-border-color: #86efac;" +
                    "-fx-border-radius: 12;"
            );

            payNowBtn.setVisible(false);
            payNowBtn.setManaged(false);
            refreshPaymentsUI();

            if (statusLabel != null) {
                statusLabel.setText("Successful • Payment verified & sent to Transport.");
            }
        });

        task.setOnFailed(ev -> {
            payNowBtn.setDisable(false);
            payNowBtn.setText("Verify Payment");
            Throwable ex = task.getException();
            String msg = (ex != null && ex.getMessage() != null) ? ex.getMessage() : "Firestore error";
            statusLbl.setText("Status: Sync Failed");
            statusLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #d64545;");
            cardMsg.setVisible(true);
            cardMsg.setManaged(true);
            cardMsg.setText("Payment sync failed: " + msg);
            cardMsg.setStyle(
                    "-fx-font-size: 12.5px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #991b1b;" +
                    "-fx-background-color: #fee2e2;" +
                    "-fx-padding: 5 10;" +
                    "-fx-background-radius: 6;"
            );
            if (statusLabel != null) statusLabel.setText("Payment sync failed: " + msg);
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void fetchPaymentsFromFirestore() {
        if (statusLabel != null) statusLabel.setText("Loading payments from Firestore...");

        Task<List<Payment>> task = new Task<>() {
            @Override
            protected List<Payment> call() throws Exception {
                HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                        .uri(URI.create(FIRESTORE_BASE + "/payments?key=" + API_KEY))
                        .GET();

                String token = AuthController.Session.getIdToken();
                if (token != null && !token.isBlank()) {
                    reqBuilder.header("Authorization", "Bearer " + token);
                }

                HttpResponse<String> resp = HTTP_CLIENT.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
                List<Payment> list = new ArrayList<>();
                if (resp.statusCode() != 200) {
                    System.out.println("GET payments -> " + resp.statusCode() + " | " + resp.body());
                    return list;
                }

                JSONObject root = new JSONObject(resp.body());
                JSONArray docs = root.optJSONArray("documents");
                if (docs == null) return list;

                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.optJSONObject(i);
                    if (doc == null) continue;
                    JSONObject f = doc.optJSONObject("fields");
                    if (f == null) continue;

                    String docName = doc.optString("name", "");
                    String fallbackId = docName.contains("/")
                            ? docName.substring(docName.lastIndexOf('/') + 1)
                            : "PAY-" + i;

                    String payId = str(f, "paymentId", fallbackId);
                    String ordId = str(f, "orderId", "N/A");
                    double amt = num(f, "amount");
                    String st = str(f, "status", "Pending");
                    LocalDate dt = parseDateOrToday(str(f, "date", ""));
                    String linkId = str(f, "paymentLinkId", "");
                    String paidAt = str(f, "paidAt", "");
                    String createdAt = str(f, "createdAt", "");
                    String paymentTimestamp = paidAt.isBlank() ? createdAt : paidAt;
                    Instant sortTimestamp = parseSortTimestamp(paymentTimestamp, str(f, "date", ""));

                    boolean isPaid = "Paid".equalsIgnoreCase(st) || "Successful".equalsIgnoreCase(st);
                    double farmerAmt = isPaid ? 0.0 : num(f, "farmerAmount");
                    double transportAmt = isPaid ? 0.0 : num(f, "transportAmount");
                    if (isPaid) {
                        amt = 0.0;
                    } else if (farmerAmt <= 0.0 && transportAmt <= 0.0 && amt > 0.0) {
                        double[] derived = deriveSplitFromCustomerTotal(amt);
                        farmerAmt = derived[0];
                        transportAmt = derived[1];
                    }

                    Payment p = new Payment(payId, ordId, amt, farmerAmt, transportAmt, dt, st);
                    p.sortTimestamp = sortTimestamp;
                    p.paymentLinkId = linkId;
                    p.customerUid = str(f, "customerUid", "");
                    p.farmerUid = str(f, "farmerUid", "");
                    p.farmerAddress = str(f, "farmerAddress", "");
                    p.customerAddress = str(f, "customerAddress", "");
                    list.add(p);
                }
                return list;
            }
        };

        task.setOnSucceeded(ev -> {
            List<Payment> remote = task.getValue();
            if (remote != null && !remote.isEmpty()) {
                payments.setAll(remote);
                if (statusLabel != null) {
                    statusLabel.setText("Synced " + remote.size() + " payments from Firestore.");
                }
            } else if (statusLabel != null) {
                statusLabel.setText("Showing local payments.");
            }
            refreshPaymentsUI();
        });

        task.setOnFailed(ev -> {
            if (statusLabel != null) statusLabel.setText("Offline • Showing local payments.");
            refreshPaymentsUI();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private static double[] deriveSplitFromCustomerTotal(double customerTotal) {
        BigDecimal total = BigDecimal.valueOf(Math.max(0.0, customerTotal))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal divisor = BigDecimal.ONE.add(TRANSPORT_RATE);
        BigDecimal farmer = total.divide(divisor, 2, RoundingMode.HALF_UP);
        BigDecimal transport = total.subtract(farmer).setScale(2, RoundingMode.HALF_UP);
        return new double[]{farmer.doubleValue(), transport.doubleValue()};
    }

    private static boolean isHistoryPayment(Payment payment) {
        return payment != null && Double.isFinite(payment.amount) && payment.amount > 0.0;
    }

    private static LocalDate parseDateOrToday(String raw) {
        if (raw == null || raw.isBlank()) return LocalDate.now();
        try {
            return LocalDate.parse(raw.trim());
        } catch (Exception ignored) {
            return LocalDate.now();
        }
    }

    private static Instant parseSortTimestamp(String raw, String fallbackDate) {
        if (raw != null && !raw.isBlank()) {
            String value = raw.trim();
            try {
                return Instant.parse(value);
            } catch (Exception ignored) {
                try {
                    return OffsetDateTime.parse(value).toInstant();
                } catch (Exception ignoredAgain) {
                    try {
                        return LocalDate.parse(value).atStartOfDay(ZoneOffset.UTC).toInstant();
                    } catch (Exception ignoredDate) {
                        // Fall back to the payment's date when its timestamp is missing or malformed.
                    }
                }
            }
        }
        if (fallbackDate != null && !fallbackDate.isBlank()) {
            try {
                return LocalDate.parse(fallbackDate.trim()).atStartOfDay(ZoneOffset.UTC).toInstant();
            } catch (Exception ignored) {
                return Instant.EPOCH;
            }
        }
        return Instant.EPOCH;
    }

    private static String encodeSegment(String s) {
        return URLEncoder.encode(s.trim(), StandardCharsets.UTF_8);
    }

    private static boolean patchFields(String collection, String docId, JSONObject fields) throws Exception {
        if (docId == null || docId.isBlank()) return false;
        JSONObject body = new JSONObject().put("fields", fields);

        StringBuilder mask = new StringBuilder();
        Iterator<String> keys = fields.keys();
        while (keys.hasNext()) {
            mask.append("&updateMask.fieldPaths=").append(encodeSegment(keys.next()));
        }

        String url = FIRESTORE_BASE + "/" + encodeSegment(collection) + "/"
                + encodeSegment(docId) + "?key=" + API_KEY + mask;
        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()));

        String token = AuthController.Session.getIdToken();
        if (token != null && !token.isBlank()) {
            reqBuilder.header("Authorization", "Bearer " + token);
        }

        HttpResponse<String> resp = HTTP_CLIENT.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() == 404) {
            String createUrl = FIRESTORE_BASE + "/" + encodeSegment(collection)
                    + "?documentId=" + encodeSegment(docId) + "&key=" + API_KEY;
            HttpRequest.Builder postBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(createUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()));
            if (token != null && !token.isBlank()) {
                postBuilder.header("Authorization", "Bearer " + token);
            }
            resp = HTTP_CLIENT.send(postBuilder.build(), HttpResponse.BodyHandlers.ofString());
        }
        System.out.println("PATCH " + collection + "/" + docId + " -> " + resp.statusCode() + " | " + resp.body());
        return resp.statusCode() >= 200 && resp.statusCode() < 300;
    }

    private static String str(JSONObject f, String key, String def) {
        JSONObject o = f.optJSONObject(key);
        return o == null ? def : o.optString("stringValue", o.optString("timestampValue", def));
    }

    private static double num(JSONObject f, String key) {
        JSONObject o = f.optJSONObject(key);
        if (o == null) return 0.0;
        if (o.has("doubleValue")) return o.optDouble("doubleValue", 0.0);
        if (o.has("integerValue")) return o.optLong("integerValue", 0L);
        return 0.0;
    }

    private String getStatusColor(String status) {
        if ("Paid".equalsIgnoreCase(status) || "Successful".equalsIgnoreCase(status)) return "#16a34a";
        if ("Cancelled".equalsIgnoreCase(status)) return "#d64545";
        return "#d99a20";
    }

    public static void addPayment(double amount, String status) {
        String id = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        double[] derived = deriveSplitFromCustomerTotal(amount);
        payments.add(new Payment(id, "N/A", amount, derived[0], derived[1], LocalDate.now(), status));
    }

    public static void addPayment(String paymentId, String orderId, double amount, String status) {
        double[] derived = deriveSplitFromCustomerTotal(amount);
        payments.add(new Payment(paymentId, orderId, amount, derived[0], derived[1], LocalDate.now(), status));
    }

    public static void updatePaymentStatus(String orderId, String status) {
        for (int i = payments.size() - 1; i >= 0; i--) {
            Payment payment = payments.get(i);
            boolean matchesOrder = orderId != null && !orderId.isBlank() && orderId.equals(payment.orderId);
            if (matchesOrder || payment.status.equalsIgnoreCase("Pending")) {
                payment.status = status;
                if ("Paid".equalsIgnoreCase(status) || "Successful".equalsIgnoreCase(status)) {
                    payment.amount = 0.0;
                    payment.farmerAmount = 0.0;
                    payment.transportAmount = 0.0;
                }
                if (matchesOrder) break;
            }
        }
    }

    private static class Payment {
        String paymentId;
        String orderId;
        double amount;
        double farmerAmount;
        double transportAmount;
        LocalDate date;
        Instant sortTimestamp;
        String status;
        String paymentLinkId = "";
        String customerUid = "";
        String farmerUid = "";
        String farmerAddress = "";
        String customerAddress = "";

        Payment(String paymentId, String orderId, double amount,
                double farmerAmount, double transportAmount, LocalDate date, String status) {
            this.paymentId = paymentId;
            this.orderId = orderId;
            this.amount = amount;
            this.farmerAmount = farmerAmount;
            this.transportAmount = transportAmount;
            this.date = date;
            this.sortTimestamp = Instant.now();
            this.status = status;
        }
    }
}