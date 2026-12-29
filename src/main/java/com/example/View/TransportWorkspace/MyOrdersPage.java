package com.example.View.TransportWorkspace;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.json.JSONArray;
import org.json.JSONObject;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MyOrdersPage {

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String TEXT_DARK = "#123426";
    private static final String TEXT_MUTED = "#4d6357";

    private static final String PROJECT_ID = FirestoreProductService.PROJECT_ID;
    private static final String API_KEY = FirestoreProductService.API_KEY;
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private static final Set<String> INVALID_TOKENS = Set.of(
            "", "—", "-", "n/a", "na", "null", "undefined",
            "farmer address (profile)", "farmer address not set", "customer address (profile)",
            "customer address not set"
    );

    private final String highlightedOrderId;
    private final Runnable onBackToDashboard;
    private final boolean historyOnly;
    private final FirestoreProductService firestoreService = new FirestoreProductService();
    private final VBox cardsContainer = new VBox(14);
    private final Label countLabel = new Label("0 Orders");

    public MyOrdersPage(String highlightedOrderId, Runnable onBackToDashboard) {
        this(highlightedOrderId, onBackToDashboard, false);
    }

    public MyOrdersPage(String highlightedOrderId, Runnable onBackToDashboard, boolean historyOnly) {
        this.highlightedOrderId = (highlightedOrderId == null) ? "" : highlightedOrderId.trim();
        this.onBackToDashboard = onBackToDashboard;
        this.historyOnly = historyOnly;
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

        Button refreshBtn = new Button("↻  Refresh");
        refreshBtn.setPadding(new Insets(10, 16, 10, 16));
        refreshBtn.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: " + TEXT_DARK + ";" +
                "-fx-border-color: #34d399;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
        );
        refreshBtn.setOnAction(e -> loadAcceptedOrdersFromFirestore());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        countLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #dcfce7;" +
                "-fx-text-fill: #166534;" +
                "-fx-border-color: #86efac;" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 6 14;" +
                "-fx-background-radius: 999px;"
        );

        HBox topBar = new HBox(10, backBtn, refreshBtn, spacer, countLabel);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label(historyOnly ? "Orders History" : "My Orders");
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label subtitle = new Label(historyOnly
                ? "Completed deliveries and their final status."
                : "Review accepted orders and schedules, then accept or reject each delivery request.");
        subtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        VBox content = new VBox(18, topBar, new VBox(4, title, subtitle), cardsContainer);
        content.setPadding(new Insets(26));
        content.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        loadAcceptedOrdersFromFirestore();
        return scrollPane;
    }

    private void loadAcceptedOrdersFromFirestore() {
        cardsContainer.getChildren().setAll(new Label("Loading active orders..."));

        Task<List<OrderCardData>> task = new Task<>() {
            @Override
            protected List<OrderCardData> call() throws Exception {
                Map<String, String> userAddrMap = fetchUserAddresses();
                JSONArray ordersDocs = fetchCollection("orders");
                JSONArray reqDocs = fetchCollection("transport_requests");
                JSONArray schedDocs = fetchCollection("transport_schedules");
                JSONArray earningDocs = fetchCollection("transport_earnings");
                String currentUid = AuthController.Session.getUid();
                Set<String> creditedOrderIds = new java.util.HashSet<>();
                for (int i = 0; i < earningDocs.length(); i++) {
                    JSONObject doc = earningDocs.optJSONObject(i);
                    JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
                    if (f == null || currentUid == null || !currentUid.equals(str(f, "transportUid", ""))) continue;
                    creditedOrderIds.add(str(f, "orderId", ""));
                }

                Map<String, JSONObject> ordersById = new HashMap<>();
                for (int i = 0; i < ordersDocs.length(); i++) {
                    JSONObject doc = ordersDocs.optJSONObject(i);
                    JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
                    if (f == null) continue;
                    String assignedUid = firstNonBlank(str(f, "assignedDriverUid", ""), str(f, "assignedTransportUid", ""));
                    if (assignedUid.isBlank() || !assignedUid.equals(currentUid)) continue;
                    String docName = doc.optString("name", "");
                    String oid = firstNonBlank(
                            str(f, "orderId", ""),
                            docName.contains("/") ? docName.substring(docName.lastIndexOf('/') + 1) : ""
                    ).trim();
                    if (!oid.isBlank()) ordersById.put(oid, f);
                }

                Map<String, JSONObject> reqByOrder = new HashMap<>();
                for (int i = 0; i < reqDocs.length(); i++) {
                    JSONObject doc = reqDocs.optJSONObject(i);
                    JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
                    if (f == null) continue;
                    String oid = str(f, "orderId", "").trim();
                    if (!oid.isBlank()) reqByOrder.put(oid, f);
                }

                Map<String, OrderCardData> merged = new LinkedHashMap<>();

                for (int i = 0; i < schedDocs.length(); i++) {
                    JSONObject doc = schedDocs.optJSONObject(i);
                    JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
                    if (f == null) continue;

                    String schedStatus = str(f, "status", "");
                    if ("REJECTED".equalsIgnoreCase(schedStatus)) continue;

                    String oid = str(f, "orderId", "").trim();
                    if (oid.isBlank()) continue;

                    JSONObject ord = ordersById.get(oid);
                    JSONObject req = reqByOrder.get(oid);

                    String decision = firstNonBlank(
                            str(f, "transportDecision", ""),
                            str(req, "transportDecision", ""),
                            str(ord, "transportDecision", "")
                    );
                    if ("REJECTED".equalsIgnoreCase(decision)) continue;

                    String farmerUid = firstNonBlank(str(f, "farmerUid", ""), str(ord, "farmerUid", ""));
                    String customerUid = firstNonBlank(str(f, "customerUid", ""), str(ord, "customerUid", ""));

                    String product = firstNonBlank(
                            str(f, "productName", ""),
                            extractItemsSummary(ord),
                            str(ord, "summary", ""),
                            str(ord, "quantitySummary", ""),
                            str(ord, "productName", "")
                    );
                    String customer = firstNonBlank(
                            str(f, "customerName", ""),
                            str(ord, "customerName", ""),
                            str(ord, "userName", "")
                    );
                    String sourceAddr = firstNonBlank(
                            str(f, "farmerAddress", ""),
                            str(f, "pickupAddress", ""),
                            str(ord, "farmerAddress", ""),
                            str(ord, "pickupAddress", ""),
                            str(req, "pickupAddress", ""),
                            userAddrMap.getOrDefault(farmerUid, "")
                    );
                    String destAddr = firstNonBlank(
                            str(f, "customerAddress", ""),
                            str(f, "deliveryAddress", ""),
                            str(ord, "customerAddress", ""),
                            str(ord, "deliveryAddress", ""),
                            str(ord, "address", ""),
                            userAddrMap.getOrDefault(customerUid, "")
                    );
                    String status = firstNonBlank(str(ord, "orderStatus", ""), schedStatus, "SCHEDULED_PICKUP");

                    merged.put(oid, new OrderCardData(oid, product, customer, sourceAddr, destAddr, status,
                            "DELIVERED".equalsIgnoreCase(status), creditedOrderIds.contains(oid),
                            "VERIFIED".equalsIgnoreCase(str(ord, "deliveryOtpStatus", ""))));
                }

                for (Map.Entry<String, JSONObject> entry : ordersById.entrySet()) {
                    String oid = entry.getKey().trim();
                    if (merged.containsKey(oid)) continue;

                    JSONObject f = entry.getValue();
                    JSONObject req = reqByOrder.get(oid);

                    String decision = firstNonBlank(str(req, "transportDecision", ""), str(f, "transportDecision", ""));
                    String orderStatus = firstNonBlank(str(f, "orderStatus", ""), str(req, "status", ""));
                    String upperStatus = orderStatus.toUpperCase();

                    if ("REJECTED".equalsIgnoreCase(decision)
                            || upperStatus.contains("REJECT")
                            || upperStatus.contains("CANCEL")
                            || (upperStatus.contains("COMPLET") && !upperStatus.contains("DELIVER"))) {
                        continue;
                    }

                    String assignedUid = firstNonBlank(
                            str(req, "driverUid", ""),
                            str(req, "assignedToUid", ""),
                            str(f, "assignedDriverUid", ""),
                            str(f, "assignedTransportUid", "")
                    );
                    if (assignedUid.isBlank() || !assignedUid.equals(currentUid)) continue;

                    boolean isAccepted = "DELIVERED".equalsIgnoreCase(orderStatus)
                            || "ACCEPTED".equalsIgnoreCase(decision)
                            || upperStatus.contains("ACCEPT")
                            || upperStatus.contains("SCHEDULE")
                            || upperStatus.contains("FARMER_APPROVAL")
                            || "CONFIRMED".equalsIgnoreCase(upperStatus)
                            || (!highlightedOrderId.isEmpty() && oid.equalsIgnoreCase(highlightedOrderId));
                    if (!isAccepted) continue;

                    String farmerUid = str(f, "farmerUid", "");
                    String customerUid = str(f, "customerUid", "");

                    String product = firstNonBlank(
                            extractItemsSummary(f),
                            str(f, "summary", ""),
                            str(f, "quantitySummary", ""),
                            str(f, "productName", "")
                    );
                    String customer = firstNonBlank(str(f, "customerName", ""), str(f, "userName", ""));
                    String sourceAddr = firstNonBlank(
                            str(req, "pickupAddress", ""),
                            str(f, "farmerAddress", ""),
                            str(f, "pickupAddress", ""),
                            userAddrMap.getOrDefault(farmerUid, "")
                    );
                    String destAddr = firstNonBlank(
                            str(f, "customerAddress", ""),
                            str(f, "deliveryAddress", ""),
                            str(f, "address", ""),
                            str(req, "destinationAddress", ""),
                            userAddrMap.getOrDefault(customerUid, "")
                    );

                    merged.put(oid, new OrderCardData(
                            oid, product, customer, sourceAddr, destAddr,
                            orderStatus.isBlank() ? "ACCEPTED" : orderStatus,
                            "DELIVERED".equalsIgnoreCase(orderStatus),
                            creditedOrderIds.contains(oid),
                            "VERIFIED".equalsIgnoreCase(str(f, "deliveryOtpStatus", ""))
                    ));
                }

                return new ArrayList<>(merged.values());
            }
        };

        task.setOnSucceeded(ev -> {
            List<OrderCardData> items = task.getValue();
            List<OrderCardData> visibleItems = items.stream()
                    .filter(item -> historyOnly == item.deliveryComplete)
                    .toList();
            countLabel.setText(visibleItems.size() + " Orders");
            cardsContainer.getChildren().clear();

            if (visibleItems.isEmpty()) {
                Label empty = new Label(historyOnly
                        ? "No completed orders yet."
                        : "No active or accepted orders are available right now.");
                empty.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");
                cardsContainer.getChildren().add(empty);
                return;
            }
            for (OrderCardData item : visibleItems) {
                cardsContainer.getChildren().add(createCard(item));
            }
        });

        task.setOnFailed(ev -> {
            Throwable error = task.getException();
            System.err.println("Could not load transport orders.");
            if (error != null) {
                error.printStackTrace();
            }
            cardsContainer.getChildren().setAll(
                    new Label("We couldn't load orders. Please check your connection and try again.")
            );
        });

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private VBox createCard(OrderCardData item) {
        List<String> issues = findMissingFields(item);
        boolean hasMissingData = !issues.isEmpty();
        boolean isHighlighted = !highlightedOrderId.isEmpty() && item.orderId.equalsIgnoreCase(highlightedOrderId);

        String productText = isValidField(item.productName) ? item.productName : "Not provided in Firestore";
        String customerText = isValidField(item.customerName) ? item.customerName : "Not provided in Firestore";
        String sourceText = isValidField(item.sourceAddress) ? item.sourceAddress : "Not provided in Firestore";
        String destText = isValidField(item.destinationAddress) ? item.destinationAddress : "Not provided in Firestore";

        Label productLbl = new Label("Product: " + productText);
        productLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label badge = new Label(hasMissingData ? "REVIEW REQUIRED" : item.status);
        badge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                (hasMissingData
                        ? "-fx-background-color: #fef3c7; -fx-text-fill: #92400e;"
                        : "-fx-background-color: #dcfce7; -fx-text-fill: #166534;") +
                "-fx-font-size: 11.5px;-fx-font-weight: bold;-fx-padding: 4 12;-fx-background-radius: 999px;"
        );

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox top = new HBox(10, productLbl, sp, badge);
        top.setAlignment(Pos.CENTER_LEFT);

        Label custLbl = new Label("Order: " + item.orderId + "  |  Customer: " + customerText);
        custLbl.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Label srcLbl = new Label("Source (Farmer Address): " + sourceText);
        srcLbl.setWrapText(true);
        srcLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #047857;");

        Label dstLbl = new Label("Destination (Customer Address): " + destText);
        dstLbl.setWrapText(true);
        dstLbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #8a5a08;");

        Button dirBtn = new Button("Get Direction");
        dirBtn.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #059669, #10b981);" +
                "-fx-text-fill: #ffffff;-fx-font-size: 13px;-fx-font-weight: bold;-fx-padding: 9 18;-fx-background-radius: 10px;-fx-cursor: hand;"
        );
        dirBtn.setOnAction(e -> openGoogleMaps(item.sourceAddress, item.destinationAddress));

        Button rejectBtn = new Button("Reject");
        rejectBtn.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #ef4444, #dc2626);" +
                "-fx-text-fill: #ffffff;-fx-font-size: 13px;-fx-font-weight: bold;-fx-padding: 9 18;-fx-background-radius: 10px;-fx-cursor: hand;"
        );
        rejectBtn.setOnAction(e -> handleRejectOrder(item, issues, rejectBtn));

        Button verifyOtpBtn = new Button(item.otpVerified ? "OTP Verified" : "Verify OTP");
        verifyOtpBtn.setVisible(!item.deliveryComplete);
        verifyOtpBtn.setManaged(verifyOtpBtn.isVisible());
        verifyOtpBtn.setDisable(item.otpVerified);
        verifyOtpBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 16; -fx-background-radius: 10; -fx-cursor: hand;");

        Button deliveryBtn = new Button(item.deliveryComplete
                ? (item.walletCredited ? "Delivered • Credited" : "Retry Wallet Credit")
                : "Complete Order");
        deliveryBtn.setVisible(true);
        deliveryBtn.setManaged(deliveryBtn.isVisible());
        deliveryBtn.setDisable((item.deliveryComplete && item.walletCredited)
                || (!item.deliveryComplete && !item.otpVerified));
        deliveryBtn.setStyle("-fx-background-color: #047857; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 16; -fx-background-radius: 10; -fx-cursor: hand;");
        deliveryBtn.setOnAction(e -> handleCompleteDelivery(item, deliveryBtn));
        verifyOtpBtn.setOnAction(e -> handleVerifyOtp(item, verifyOtpBtn, deliveryBtn));

        VBox card = new VBox(8, top, custLbl, srcLbl, dstLbl);

        if (hasMissingData) {
            Label hintLbl = new Label("Missing information: " + String.join(", ", issues)
                    + ". Review the order details before accepting or rejecting it.");
            hintLbl.setWrapText(true);
            hintLbl.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #92400e;");
            card.getChildren().add(hintLbl);
        }

        HBox actions = new HBox(10);
        actions.getChildren().add(dirBtn);
        if (verifyOtpBtn.isVisible()) actions.getChildren().add(verifyOtpBtn);
        actions.getChildren().add(deliveryBtn);
        if (!item.deliveryComplete) actions.getChildren().add(rejectBtn);
        card.getChildren().add(actions);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #ecfdf5, #d1fae5);" +
                "-fx-border-color: " + (isHighlighted ? "#047857" : "#34d399") + ";" +
                "-fx-border-width: " + (isHighlighted ? "2.4px" : "1.6px") + ";" +
                "-fx-border-radius: 16px;-fx-background-radius: 16px;"
        );
        DropShadow shadow = new DropShadow();
        shadow.setRadius(10);
        shadow.setOffsetY(3);
        shadow.setColor(Color.rgb(15, 23, 42, 0.08));
        card.setEffect(shadow);
        return card;
    }

    private void handleCompleteDelivery(OrderCardData item, Button deliveryBtn) {
        deliveryBtn.setDisable(true);
        deliveryBtn.setText(item.deliveryComplete ? "Crediting..." : "Completing...");
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return firestoreService.completeTransportDelivery(
                        item.orderId, AuthController.Session.getUid(), TransportDashboard.getProfileName());
            }
        };
        task.setOnSucceeded(e -> {
            if (Boolean.TRUE.equals(task.getValue())) {
                loadAcceptedOrdersFromFirestore();
            } else {
                deliveryBtn.setDisable(false);
                deliveryBtn.setText(item.deliveryComplete ? "Retry Wallet Credit" : "Complete Order");
                new Alert(Alert.AlertType.ERROR,
                        "Could not complete the order. Verify the OTP first and confirm the order is assigned to you.").showAndWait();
            }
        });
        task.setOnFailed(e -> {
            deliveryBtn.setDisable(false);
            deliveryBtn.setText(item.deliveryComplete ? "Retry Wallet Credit" : "Complete Order");
            new Alert(Alert.AlertType.ERROR, "Delivery confirmation failed: " + task.getException().getMessage()).showAndWait();
        });
        Thread worker = new Thread(task, "transport-delivery-otp");
        worker.setDaemon(true);
        worker.start();
    }

    private void handleVerifyOtp(OrderCardData item, Button verifyOtpBtn, Button deliveryBtn) {
        verifyOtpBtn.setDisable(true);
        verifyOtpBtn.setText("Preparing OTP...");
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return firestoreService.issueTransportDeliveryOtp(
                        item.orderId, AuthController.Session.getUid());
            }
        };
        task.setOnSucceeded(e -> {
            if (!Boolean.TRUE.equals(task.getValue())) {
                verifyOtpBtn.setDisable(false);
                verifyOtpBtn.setText("Verify OTP");
                new Alert(Alert.AlertType.ERROR,
                        "Could not create a practice OTP. Verify this order has a customer and is assigned to you.").showAndWait();
                return;
            }
            TextInputDialog otpDialog = new TextInputDialog();
            otpDialog.setTitle("Verify Delivery OTP");
            otpDialog.setHeaderText("Practice OTP is on the customer's My Orders page");
            otpDialog.setContentText("Ask the customer to refresh My Orders and enter the 4-digit OTP:");
            otpDialog.getEditor().setPromptText("4-digit OTP");
            java.util.Optional<String> enteredOtp = otpDialog.showAndWait();
            if (enteredOtp.isPresent()) {
                verifyDeliveryOtp(item, verifyOtpBtn, deliveryBtn, enteredOtp.get());
            } else {
                verifyOtpBtn.setDisable(false);
                verifyOtpBtn.setText("Verify OTP");
            }
        });
        task.setOnFailed(e -> {
            verifyOtpBtn.setDisable(false);
            verifyOtpBtn.setText("Verify OTP");
            new Alert(Alert.AlertType.ERROR, "Could not prepare OTP: " + task.getException().getMessage()).showAndWait();
        });
        Thread worker = new Thread(task, "transport-delivery-otp-issue");
        worker.setDaemon(true);
        worker.start();
    }

    private void verifyDeliveryOtp(OrderCardData item, Button verifyOtpBtn, Button deliveryBtn, String otp) {
        if (otp == null || !otp.trim().matches("\\d{4}")) {
            verifyOtpBtn.setDisable(false);
            verifyOtpBtn.setText("Verify OTP");
            new Alert(Alert.AlertType.WARNING, "Enter the 4-digit OTP shown in the customer's order page.").showAndWait();
            return;
        }
        verifyOtpBtn.setDisable(true);
        verifyOtpBtn.setText("Verifying...");
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                return firestoreService.verifyTransportDeliveryOtp(
                        item.orderId, AuthController.Session.getUid(), otp.trim());
            }
        };
        task.setOnSucceeded(e -> {
            if (Boolean.TRUE.equals(task.getValue())) {
                verifyOtpBtn.setText("OTP Verified");
                deliveryBtn.setDisable(false);
                new Alert(Alert.AlertType.INFORMATION,
                        "OTP verified. Click Complete Order to finish delivery and credit the wallet.").showAndWait();
            } else {
                verifyOtpBtn.setDisable(false);
                verifyOtpBtn.setText("Verify OTP");
                new Alert(Alert.AlertType.ERROR,
                        "OTP is incorrect or expired. Refresh the customer's My Orders page and try again.").showAndWait();
            }
        });
        task.setOnFailed(e -> {
            verifyOtpBtn.setDisable(false);
            verifyOtpBtn.setText("Verify OTP");
            new Alert(Alert.AlertType.ERROR, "OTP verification failed: " + task.getException().getMessage()).showAndWait();
        });
        Thread worker = new Thread(task, "transport-delivery-otp-verification");
        worker.setDaemon(true);
        worker.start();
    }

    private void handleRejectOrder(OrderCardData item, List<String> issues, Button rejectBtn) {
        String defaultReason = issues.isEmpty()
                ? "Rejected by Transport Manager"
                : "Incomplete data (" + String.join(", ", issues) + ") - rejected by Transport Manager";

        TextInputDialog dialog = new TextInputDialog(defaultReason);
        dialog.setTitle("Reject Order");
        dialog.setHeaderText("Reject order " + item.orderId + "?");
        dialog.setContentText("Enter a reason for rejecting this order:");

        dialog.showAndWait().ifPresent(reason -> {
            String finalReason = (reason == null || reason.isBlank()) ? defaultReason : reason.trim();
            rejectBtn.setDisable(true);
            rejectBtn.setText("Rejecting...");

            Task<Boolean> task = new Task<>() {
                @Override
                protected Boolean call() throws Exception {
                    String now = Instant.now().toString();
                    String uid = AuthController.Session.getUid() == null ? "" : AuthController.Session.getUid();

                    boolean oOk = patchDoc("orders", item.orderId, new JSONObject()
                            .put("transportDecision", new JSONObject().put("stringValue", "REJECTED"))
                            .put("orderStatus", new JSONObject().put("stringValue", "WAITING_TRANSPORT"))
                            .put("rejectReason", new JSONObject().put("stringValue", finalReason))
                            .put("rejectedByUid", new JSONObject().put("stringValue", uid))
                            .put("rejectedAt", new JSONObject().put("stringValue", now)));

                    boolean rOk = patchDoc("transport_requests", "TR-REQ-" + item.orderId, new JSONObject()
                            .put("status", new JSONObject().put("stringValue", "REJECTED"))
                            .put("transportDecision", new JSONObject().put("stringValue", "REJECTED"))
                            .put("rejectReason", new JSONObject().put("stringValue", finalReason))
                            .put("rejectedAt", new JSONObject().put("stringValue", now)));

                    boolean sOk = patchDoc("transport_schedules", "SCH-" + item.orderId, new JSONObject()
                            .put("status", new JSONObject().put("stringValue", "REJECTED"))
                            .put("transportDecision", new JSONObject().put("stringValue", "REJECTED"))
                            .put("rejectReason", new JSONObject().put("stringValue", finalReason))
                            .put("rejectedAt", new JSONObject().put("stringValue", now)));

                    patchDoc("notifications", "NOTIF-TRANSPORT-REJECT-" + item.orderId, new JSONObject()
                            .put("targetRole", new JSONObject().put("stringValue", "ADMIN"))
                            .put("orderId", new JSONObject().put("stringValue", item.orderId))
                            .put("type", new JSONObject().put("stringValue", "TRANSPORT_REJECTED"))
                            .put("message", new JSONObject().put("stringValue",
                                    "Order " + item.orderId + " rejected by transport: " + finalReason))
                            .put("read", new JSONObject().put("booleanValue", false))
                            .put("createdAt", new JSONObject().put("stringValue", now)));

                    return oOk && rOk && sOk;
                }
            };

            task.setOnSucceeded(ev -> {
                if (Boolean.TRUE.equals(task.getValue())) {
                    showMessage(
                            Alert.AlertType.INFORMATION,
                            "Order Rejected",
                            "Order " + item.orderId + " was rejected",
                            "The order has been returned to the transport queue.");
                    loadAcceptedOrdersFromFirestore();
                } else {
                    rejectBtn.setDisable(false);
                    rejectBtn.setText("Reject");
                    showMessage(
                            Alert.AlertType.ERROR,
                            "Could Not Reject Order",
                            "Order " + item.orderId + " was not updated",
                            "Please check your connection and permissions, then try again.");
                }
            });

            task.setOnFailed(ev -> {
                rejectBtn.setDisable(false);
                rejectBtn.setText("Reject");
                Throwable error = task.getException();
                System.err.println("Could not reject order " + item.orderId + ".");
                if (error != null) {
                    error.printStackTrace();
                }
                showMessage(
                        Alert.AlertType.ERROR,
                        "Could Not Reject Order",
                        "Order " + item.orderId + " could not be rejected",
                        "Please check your connection and permissions, then try again.");
            });

            Thread t = new Thread(task);
            t.setDaemon(true);
            t.start();
        });
    }

    private static List<String> findMissingFields(OrderCardData item) {
        List<String> issues = new ArrayList<>();
        if (!isValidField(item.productName)) issues.add("Product Name");
        if (!isValidField(item.customerName)) issues.add("Customer Name");
        if (!isValidField(item.sourceAddress)) issues.add("Source Address");
        if (!isValidField(item.destinationAddress)) issues.add("Destination Address");
        return issues;
    }

    private static boolean isValidField(String v) {
        if (v == null) return false;
        String clean = v.trim().toLowerCase();
        if (clean.length() < 2) return false;
        return !INVALID_TOKENS.contains(clean);
    }

    private void openGoogleMaps(String source, String destination) {
        if (!isValidField(source) || !isValidField(destination)) {
            showMessage(
                    Alert.AlertType.WARNING,
                    "Directions Unavailable",
                    "An order address is missing",
                    "Add both the pickup and delivery addresses before opening directions.");
            return;
        }
        try {
            String url = "https://www.google.com/maps/dir/?api=1"
                    + "&origin=" + URLEncoder.encode(source.trim(), StandardCharsets.UTF_8)
                    + "&destination=" + URLEncoder.encode(destination.trim(), StandardCharsets.UTF_8)
                    + "&travelmode=driving";
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            } else {
                new Alert(Alert.AlertType.INFORMATION, url).showAndWait();
            }
        } catch (Exception ex) {
            System.err.println("Could not open Google Maps directions.");
            ex.printStackTrace();
            showMessage(
                    Alert.AlertType.ERROR,
                    "Could Not Open Directions",
                    "Google Maps could not be opened",
                    "Please check your browser settings and try again.");
        }
    }

    private void showMessage(Alert.AlertType type, String title, String header, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static boolean patchDoc(String collection, String docId, JSONObject fields) throws Exception {
        if (docId == null || docId.isBlank()) return false;
        JSONObject body = new JSONObject().put("fields", fields);
        StringBuilder mask = new StringBuilder();
        Iterator<String> it = fields.keys();
        while (it.hasNext()) {
            mask.append("&updateMask.fieldPaths=").append(URLEncoder.encode(it.next(), StandardCharsets.UTF_8));
        }
        String url = FIRESTORE_BASE + "/" + URLEncoder.encode(collection, StandardCharsets.UTF_8)
                + "/" + URLEncoder.encode(docId, StandardCharsets.UTF_8) + "?key=" + API_KEY + mask;
        HttpRequest.Builder req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()));
        String token = AuthController.Session.getIdToken();
        if (token != null && !token.isBlank()) req.header("Authorization", "Bearer " + token);
        HttpResponse<String> resp = HTTP_CLIENT.send(req.build(), HttpResponse.BodyHandlers.ofString());
        return resp.statusCode() >= 200 && resp.statusCode() < 300;
    }

    private static String extractItemsSummary(JSONObject ord) {
        if (ord == null) return "";
        JSONObject itemsField = ord.optJSONObject("items");
        JSONObject arrayVal = itemsField != null ? itemsField.optJSONObject("arrayValue") : null;
        JSONArray values = arrayVal != null ? arrayVal.optJSONArray("values") : null;
        if (values == null || values.length() == 0) return "";

        List<String> parts = new ArrayList<>();
        for (int i = 0; i < values.length(); i++) {
            JSONObject mapVal = values.optJSONObject(i);
            JSONObject fields = mapVal != null ? mapVal.optJSONObject("mapValue") : null;
            JSONObject f = fields != null ? fields.optJSONObject("fields") : null;
            if (f == null) continue;
            String name = str(f, "name", "");
            if (!name.isBlank()) parts.add(name);
        }
        return String.join(", ", parts);
    }

    private Map<String, String> fetchUserAddresses() throws Exception {
        Map<String, String> map = new HashMap<>();
        JSONArray docs = fetchCollection("users");
        for (int i = 0; i < docs.length(); i++) {
            JSONObject doc = docs.optJSONObject(i);
            JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
            if (f == null) continue;
            String name = doc.optString("name", "");
            String uid = firstNonBlank(
                    str(f, "uid", ""),
                    name.contains("/") ? name.substring(name.lastIndexOf('/') + 1) : ""
            );
            String addr = firstNonBlank(
                    str(f, "address", ""),
                    str(f, "farmAddress", ""),
                    str(f, "location", "")
            );
            if (!uid.isBlank() && isValidField(addr)) map.put(uid, addr);
        }
        return map;
    }

    private JSONArray fetchCollection(String col) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(FIRESTORE_BASE + "/" + col + "?pageSize=200&key=" + API_KEY))
                .GET();
        String token = AuthController.Session.getIdToken();
        if (token != null && !token.isBlank()) b.header("Authorization", "Bearer " + token);
        HttpResponse<String> resp = HTTP_CLIENT.send(b.build(), HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            System.err.println("MyOrdersPage fetchCollection [" + col + "] HTTP " + resp.statusCode() + ": " + resp.body());
            return new JSONArray();
        }
        JSONArray docs = new JSONObject(resp.body()).optJSONArray("documents");
        return docs == null ? new JSONArray() : docs;
    }

    private static String str(JSONObject f, String key, String def) {
        if (f == null || key == null) return def;
        JSONObject o = f.optJSONObject(key);
        if (o == null) return def;
        if (o.has("stringValue")) return o.optString("stringValue", def);
        JSONObject mapVal = o.optJSONObject("mapValue");
        JSONObject mf = mapVal != null ? mapVal.optJSONObject("fields") : null;
        if (mf != null) {
            String combined = firstNonBlank(
                    str(mf, "fullAddress", ""),
                    str(mf, "address", ""),
                    str(mf, "line1", ""),
                    str(mf, "street", ""),
                    str(mf, "village", ""),
                    str(mf, "city", ""),
                    str(mf, "district", ""),
                    str(mf, "pincode", "")
            );
            if (!combined.isBlank()) return combined;
        }
        return def;
    }

    private static String firstNonBlank(String... vals) {
        for (String v : vals) if (v != null && !v.isBlank()) return v.trim();
        return "";
    }

    private record OrderCardData(
            String orderId, String productName, String customerName,
            String sourceAddress, String destinationAddress, String status,
            boolean deliveryComplete, boolean walletCredited, boolean otpVerified
    ) {}
}