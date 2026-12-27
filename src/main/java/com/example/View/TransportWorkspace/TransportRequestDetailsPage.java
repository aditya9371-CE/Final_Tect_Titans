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
import javafx.scene.control.TextField;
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
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class TransportRequestDetailsPage {

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String TEXT_DARK = "#123426";
    private static final String TEXT_MUTED = "#4d6357";
    private static final String DEFAULT_START_LOCATION = "Kothrud, Pune, Maharashtra";

    private final String orderId;
    private final Runnable onBackToDashboard;
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private TextField startLocationField;
    private TextField destinationField;
    private Label orderIdLabel;
    private Label customerLabel;
    private Label addressLabel;
    private Label phoneLabel;
    private Label quantityLabel;
    private Label amountLabel;
    private Label statusBadge;
    private Button finishedBtn;

    private String loadedPaymentId = "";
    private double loadedTransportAmount = 0.0;

    public TransportRequestDetailsPage(String orderId, Runnable onBackToDashboard) {
        this.orderId = orderId;
        this.onBackToDashboard = onBackToDashboard;
    }

    public ScrollPane getContent() {
        Button backBtn = colorfulButton(
                "←",
                "linear-gradient(to right, #047857, #10b981)",
                "linear-gradient(to right, #065f46, #059669)",
                "#ffffff",
                "#6ee7b7"
        );
        backBtn.setStyle(
                backBtn.getStyle() +
                "-fx-font-size: 16px;" +
                "-fx-padding: 6 14;"
        );
        backBtn.setOnAction(e -> {
            if (onBackToDashboard != null) onBackToDashboard.run();
        });

        Label headerTitle = new Label("Delivery Progress");
        headerTitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;");

        statusBadge = new Label("IN PROGRESS");
        statusBadge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: rgba(255,255,255,0.22);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-border-color: #bae6fd;" +
                "-fx-border-width: 1.2px;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 13;" +
                "-fx-background-radius: 999px;" +
                "-fx-border-radius: 999px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topHeader = new HBox(14, backBtn, headerTitle, spacer, statusBadge);
        topHeader.setAlignment(Pos.CENTER_LEFT);
        topHeader.setPadding(new Insets(18, 26, 18, 26));
        topHeader.setStyle(
                "-fx-background-color: linear-gradient(to right, #0f766e, #0284c7, #4f46e5);" +
                "-fx-border-color: #7dd3fc;" +
                "-fx-border-width: 0 0 2px 0;");
        topHeader.setEffect(softShadow(Color.rgb(15, 23, 42, 0.16)));

        Label dirHeading = new Label("🧭  Get Directions");
        dirHeading.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1e40af;");

        Label startLbl = new Label("Start Location");
        startLbl.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1d4ed8;");
        startLocationField = new TextField(DEFAULT_START_LOCATION);
        startLocationField.setStyle(inputStyle("#60a5fa", "#1d4ed8"));

        Label destLbl = new Label("Destination Location");
        destLbl.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1d4ed8;");
        destinationField = new TextField();
        destinationField.setPromptText("Enter destination address");
        destinationField.setStyle(inputStyle("#60a5fa", "#1d4ed8"));

        Button directionsBtn = colorfulButton(
                "◈  Get Directions",
                "linear-gradient(to right, #0284c7, #06b6d4)",
                "linear-gradient(to right, #0369a1, #0891b2)",
                "#ffffff",
                "#67e8f9"
        );
        directionsBtn.setMaxWidth(Double.MAX_VALUE);
        directionsBtn.setPrefHeight(44);
        directionsBtn.setOnAction(e -> openGoogleMapsDirections());

        VBox directionsCard = coloredCard(
                "linear-gradient(to bottom right, #eff6ff, #dbeafe)",
                "#60a5fa",
                10,
                dirHeading, startLbl, startLocationField, destLbl, destinationField, directionsBtn
        );

        Label orderHeading = new Label("📦  Order Details");
        orderHeading.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 17.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #065f46;");

        orderIdLabel = new Label("Order ID: " + (orderId == null || orderId.isBlank() ? "—" : orderId));
        orderIdLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #0f766e;" +
                "-fx-background-color: rgba(255,255,255,0.82);" +
                "-fx-padding: 8 12;" +
                "-fx-background-radius: 9px;");

        customerLabel = new Label("Customer: Loading...");
        customerLabel.setStyle(detailBoxStyle("#e0f2fe", "#7dd3fc", "#0369a1"));

        addressLabel = new Label("Delivery Address: Loading...");
        addressLabel.setWrapText(true);
        addressLabel.setStyle(detailBoxStyle("#f5f3ff", "#c4b5fd", "#5b21b6"));

        phoneLabel = new Label("Phone: —");
        phoneLabel.setStyle(detailBoxStyle("#fdf2f8", "#f9a8d4", "#9d174d"));

        quantityLabel = new Label("Quantity: 0");
        quantityLabel.setStyle(detailBoxStyle("#fefce8", "#fde047", "#a16207"));

        amountLabel = new Label("₹0.0");
        amountLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #047857;" +
                "-fx-background-color: #dcfce7;" +
                "-fx-border-color: #34d399;" +
                "-fx-border-width: 1.4px;" +
                "-fx-padding: 10 16;" +
                "-fx-background-radius: 12px;" +
                "-fx-border-radius: 12px;");

        finishedBtn = colorfulButton(
                "✓  Finished",
                "linear-gradient(to right, #059669, #10b981)",
                "linear-gradient(to right, #047857, #059669)",
                "#ffffff",
                "#6ee7b7"
        );
        finishedBtn.setMaxWidth(Double.MAX_VALUE);
        finishedBtn.setPrefHeight(46);
        finishedBtn.setOnAction(e -> markDeliveryFinished());

        VBox orderCard = coloredCard(
                "linear-gradient(to bottom right, #ecfdf5, #d1fae5)",
                "#34d399",
                11,
                orderHeading,
                orderIdLabel,
                customerLabel,
                addressLabel,
                phoneLabel,
                quantityLabel,
                amountLabel,
                finishedBtn
        );

        VBox body = new VBox(18, directionsCard, orderCard);
        body.setPadding(new Insets(24));
        body.setMaxWidth(780);

        VBox centerWrapper = new VBox(body);
        centerWrapper.setAlignment(Pos.TOP_CENTER);
        centerWrapper.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        VBox rootPage = new VBox(topHeader, centerWrapper);
        rootPage.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        ScrollPane scrollPane = new ScrollPane(rootPage);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        loadOrderDetails();
        return scrollPane;
    }

    private void loadOrderDetails() {
        if (orderId == null || orderId.isBlank()) {
            orderIdLabel.setText("Order ID: —");
            customerLabel.setText("Customer: Select a request from Dashboard");
            addressLabel.setText("Delivery Address: —");
            statusBadge.setText("IDLE");
            finishedBtn.setDisable(true);
            return;
        }

        Task<JSONObject> task = new Task<>() {
            @Override
            protected JSONObject call() {
                return firestoreService.getDocument("orders", orderId);
            }
        };

        task.setOnSucceeded(ev -> {
            JSONObject doc = task.getValue();
            if (doc == null || !doc.has("fields")) {
                statusBadge.setText("NOT FOUND");
                return;
            }

            JSONObject f = doc.getJSONObject("fields");
            String ordId = firstNonBlank(FirestoreProductService.getStr(f, "orderId"), orderId);
            String customer = firstNonBlank(FirestoreProductService.getStr(f, "customerName"), "Customer");
            String address = firstNonBlank(
                    FirestoreProductService.getStr(f, "address"),
                    FirestoreProductService.getStr(f, "deliveryAddress"),
                    "Pune"
            );
            String startAddr = firstNonBlank(
                    FirestoreProductService.getStr(f, "pickupAddress"),
                    FirestoreProductService.getStr(f, "sourceAddress"),
                    DEFAULT_START_LOCATION
            );
            String phone = firstNonBlank(
                    FirestoreProductService.getStr(f, "phone"),
                    FirestoreProductService.getStr(f, "customerPhone"),
                    "—"
            );
            String orderStatus = firstNonBlank(FirestoreProductService.getStr(f, "orderStatus"), "CONFIRMED");
            double totalAmt = FirestoreProductService.getNum(f, "totalAmount");
            loadedTransportAmount = FirestoreProductService.getNum(f, "transportAmount");
            loadedPaymentId = FirestoreProductService.getStr(f, "paymentId");

            int totalQty = extractTotalQuantity(f.optJSONObject("items"));

            orderIdLabel.setText("Order ID: " + ordId);
            customerLabel.setText("Customer: " + customer);
            addressLabel.setText("Delivery Address: " + address);
            phoneLabel.setText("Phone: " + phone);
            quantityLabel.setText("Quantity: " + (totalQty > 0 ? totalQty : 1));
            amountLabel.setText("₹" + String.format("%.1f", totalAmt));
            statusBadge.setText(orderStatus);

            if (startLocationField.getText().isBlank()) {
                startLocationField.setText(startAddr);
            }
            if (destinationField.getText().isBlank()) {
                destinationField.setText(address);
            }

            if ("DELIVERED".equalsIgnoreCase(orderStatus)) {
                finishedBtn.setDisable(true);
                finishedBtn.setText("✓  Delivered");
            }
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private int extractTotalQuantity(JSONObject itemsField) {
        if (itemsField == null) return 0;
        JSONObject arrObj = itemsField.optJSONObject("arrayValue");
        if (arrObj == null) return 0;
        JSONArray values = arrObj.optJSONArray("values");
        if (values == null) return 0;

        int sum = 0;
        for (int i = 0; i < values.length(); i++) {
            JSONObject mapVal = values.optJSONObject(i);
            JSONObject fields = mapVal != null && mapVal.optJSONObject("mapValue") != null
                    ? mapVal.optJSONObject("mapValue").optJSONObject("fields")
                    : null;
            if (fields == null) continue;
            JSONObject qtyObj = fields.optJSONObject("quantity");
            if (qtyObj != null) {
                sum += (int) qtyObj.optLong("integerValue", 1L);
            }
        }
        return sum;
    }

    private void openGoogleMapsDirections() {
        String origin = startLocationField.getText() == null ? DEFAULT_START_LOCATION : startLocationField.getText().trim();
        String destination = destinationField.getText() == null ? "" : destinationField.getText().trim();

        if (destination.isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Destination location टाका.").showAndWait();
            return;
        }

        try {
            String url = "https://www.google.com/maps/dir/?api=1"
                    + "&origin=" + URLEncoder.encode(origin, StandardCharsets.UTF_8)
                    + "&destination=" + URLEncoder.encode(destination, StandardCharsets.UTF_8)
                    + "&travelmode=driving";
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Maps उघडता आले नाही: " + ex.getMessage()).showAndWait();
        }
    }

    private void markDeliveryFinished() {
        if (orderId == null || orderId.isBlank()) return;
        finishedBtn.setDisable(true);
        finishedBtn.setText("Updating...");

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                String now = Instant.now().toString();
                String uid = AuthController.Session.getUid();

                boolean orderOk = firestoreService.patchDocument("orders", orderId, new JSONObject()
                        .put("orderStatus", FirestoreProductService.strVal("DELIVERED"))
                        .put("deliveredAt", FirestoreProductService.strVal(now))
                        .put("updatedAt", FirestoreProductService.strVal(now)));

                String reqId = "TR-REQ-" + orderId;
                JSONObject trFields = new JSONObject()
                        .put("status", FirestoreProductService.strVal("DELIVERED"))
                        .put("deliveredAt", FirestoreProductService.strVal(now))
                        .put("updatedAt", FirestoreProductService.strVal(now));
                if (uid != null && !uid.isBlank()) {
                    trFields.put("deliveredByUid", FirestoreProductService.strVal(uid));
                }
                boolean trOk = firestoreService.patchDocument("transport_requests", reqId, trFields);

                if (loadedPaymentId != null && !loadedPaymentId.isBlank()) {
                    String trnId = "TRN-" + loadedPaymentId;
                    firestoreService.patchDocument("transport_earnings", trnId, new JSONObject()
                            .put("status", FirestoreProductService.strVal("Completed"))
                            .put("completedAt", FirestoreProductService.strVal(now)));
                }

                firestoreService.createNotification(
                        "NOTIF-DELIVERED-" + orderId,
                        "CUSTOMER",
                        orderId,
                        loadedPaymentId,
                        "ORDER_DELIVERED",
                        "Order " + orderId + " delivered successfully.",
                        loadedTransportAmount
                );

                return orderOk || trOk;
            }
        };

        task.setOnSucceeded(ev -> {
            if (!Boolean.TRUE.equals(task.getValue())) {
                finishedBtn.setDisable(false);
                finishedBtn.setText("✓  Finished");
                new Alert(Alert.AlertType.ERROR, "Firestore मध्ये status अपडेट होऊ शकला नाही.").showAndWait();
                return;
            }

            new Alert(Alert.AlertType.INFORMATION, "Order " + orderId + " Delivered म्हणून नोंदवला गेला!").showAndWait();
            if (onBackToDashboard != null) {
                onBackToDashboard.run();
            }
        });

        task.setOnFailed(ev -> {
            finishedBtn.setDisable(false);
            finishedBtn.setText("✓  Finished");
            new Alert(Alert.AlertType.ERROR, "Delivery update करताना एरर आला.").showAndWait();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private static String inputStyle(String borderColor, String textColor) {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: " + textColor + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.4px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 10 13;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;";
    }

    private static VBox coloredCard(String bgGradient, String borderColor, double spacing, javafx.scene.Node... children) {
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

    private static String detailBoxStyle(String bgColor, String borderColor, String textColor) {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + textColor + ";" +
                "-fx-background-color: " + bgColor + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.2px;" +
                "-fx-padding: 9 13;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;";
    }

    private static Button colorfulButton(String text, String baseBg, String hoverBg, String fg, String borderColor) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(10, 18, 10, 18));
        String baseStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + baseBg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.2px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-font-size: 13px;" +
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
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;";
        btn.setStyle(baseStyle);
        btn.setEffect(softShadow(Color.rgb(15, 23, 42, 0.14)));

        btn.setOnMouseEntered(e -> {
            if (!btn.isDisabled()) {
                btn.setStyle(hoverStyle);
                btn.setScaleX(1.03);
                btn.setScaleY(1.03);
            }
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(baseStyle);
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
        });
        return btn;
    }

    private static DropShadow softShadow(Color color) {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(12);
        shadow.setOffsetY(4);
        shadow.setColor(color);
        return shadow;
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v.trim();
        }
        return "";
    }
}