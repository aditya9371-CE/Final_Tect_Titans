package com.example.View.Customer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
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
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MyCart {

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "#f7faf8";
    private static final String CARD_BG = "#fcfdfb";
    private static final String GOLD_LIGHT = "#eadcb9";
    private static final String GOLD_ACCENT = "#d8b874";
    private static final String GREEN_DARK = "#103828";
    private static final String GREEN_MID = "#197a57";

    private static final String[][] ITEM_CARD_PALETTES = {
            {"#e3f5ec", "#0f5c3e", "#9ed5bc"},
            {"#fff6e0", "#8a5a08", "#e5cb94"}
    };

    private static final BigDecimal TRANSPORT_RATE = new BigDecimal("0.20");
    private static BigDecimal lockedTransportFee = null;

    private static final String PROJECT_ID = "dairyfarm-superx";
    private static final String API_KEY = "AIzaSyAkvHX2e4cHqv4BFbrRkV5wFT-2rOECWwEY";
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private VBox content;
    private VBox cartItemsBox;
    private Label farmerSubtotalLabel;
    private Label transportFeeLabel;
    private Label totalLabel;
    private Button checkoutButton;

    public MyCart() {
        createPage();
    }

    public Parent getContent() {
        return content;
    }

    private void createPage() {
        content = new VBox(22);
        content.setPadding(new Insets(28, 32, 36, 32));
        content.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        Label eyebrow = new Label("MY DAIRY FARM  •  SHOPPING BAG");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fff9eb;" +
                "-fx-text-fill: " + GREEN_DARK + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 3 12;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-radius: 20;"
        );

        Label title = new Label("My Cart");
        title.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 31px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        Label subtitle = new Label("Review your selected dairy products (one-time transport fee per order).");
        subtitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_MID + ";"
        );

        VBox headerBox = new VBox(5, eyebrow, title, subtitle);
        headerBox.setPadding(new Insets(22, 28, 22, 28));
        headerBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #c8ebd9 0%, #ddf4e8 52%, #fff7e4 100%);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;"
        );
        headerBox.setEffect(softShadow());
        attachPopHover(headerBox);

        cartItemsBox = new VBox(14);

        VBox summaryBox = new VBox(12);
        summaryBox.setPadding(new Insets(22, 26, 24, 26));
        summaryBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #e3f5ec 0%, " + CARD_BG + " 50%, #fff5dc 100%);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;"
        );
        summaryBox.setEffect(softShadow());
        attachPopHover(summaryBox);

        Label summaryTitle = new Label("Order Summary");
        summaryTitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 21px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        farmerSubtotalLabel = new Label("Farmer Subtotal (100%): ₹0.00");
        farmerSubtotalLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_MID + ";"
        );

        transportFeeLabel = new Label("Transport Fee (One-time 20%): ₹0.00");
        transportFeeLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #8a5a08;"
        );

        Region sep = new Region();
        sep.setPrefHeight(1.2);
        sep.setStyle("-fx-background-color: " + GOLD_LIGHT + ";");

        totalLabel = new Label("Total: ₹0.00");
        totalLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        checkoutButton = new Button("✓   Place Order");
        checkoutButton.setMaxWidth(Double.MAX_VALUE);
        applyCheckoutButtonStyle(checkoutButton);
        checkoutButton.setOnAction(e -> placeOrder());

        summaryBox.getChildren().addAll(
                summaryTitle,
                farmerSubtotalLabel,
                transportFeeLabel,
                sep,
                totalLabel,
                checkoutButton
        );

        content.getChildren().addAll(headerBox, cartItemsBox, summaryBox);
        refreshCart();
    }

    private void refreshCart() {
        cartItemsBox.getChildren().clear();

        if (BrowseProducts.cartItems.isEmpty()) {
            lockedTransportFee = null;

            Label empty = new Label("Your cart is empty!");
            empty.setStyle(
                    "-fx-font-family: " + FONT_FAMILY + ";" +
                    "-fx-font-size: 18px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: " + GREEN_MID + ";"
            );

            VBox emptyBox = new VBox(empty);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(42));
            emptyBox.setStyle(
                    "-fx-background-color: " + CARD_BG + ";" +
                    "-fx-background-radius: 16;" +
                    "-fx-border-color: " + GOLD_LIGHT + ";" +
                    "-fx-border-width: 1.4;" +
                    "-fx-border-radius: 16;"
            );
            emptyBox.setEffect(softShadow());

            cartItemsBox.getChildren().add(emptyBox);
        } else {
            for (int i = 0; i < BrowseProducts.cartItems.size(); i++) {
                BrowseProducts.CartItem item = BrowseProducts.cartItems.get(i);
                cartItemsBox.getChildren().add(createCartItem(item, i));
            }
        }

        updateTotal();
    }

    private HBox createCartItem(BrowseProducts.CartItem item, int index) {
        String[] palette = ITEM_CARD_PALETTES[index % ITEM_CARD_PALETTES.length];
        double unitFarmerPrice = round2(item.getPrice());
        double lineFarmerTotal = round2(unitFarmerPrice * Math.max(0, item.getQuantity()));

        HBox card = new HBox(16);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(18, 22, 18, 22));
        card.setStyle(
                "-fx-background-color: " + palette[0] + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + palette[2] + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 16;"
        );
        card.setEffect(softShadow());
        attachPopHover(card);

        VBox details = new VBox(6);
        Label name = new Label(item.getName());
        name.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        Label price = new Label(
                "Price: ₹" + String.format("%.2f", unitFarmerPrice) + " / " + item.getPack()
        );
        price.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + palette[1] + ";"
        );
        details.getChildren().addAll(name, price);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button minus = new Button("-");
        Button plus = new Button("+");
        styleQtyButton(minus, palette[1], palette[2]);
        styleQtyButton(plus, palette[1], palette[2]);

        Label quantity = new Label(String.valueOf(item.getQuantity()));
        quantity.setMinWidth(30);
        quantity.setAlignment(Pos.CENTER);
        quantity.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        minus.setOnAction(e -> {
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
                BrowseProducts.syncCartItemToFirestoreAsync(item);
            } else {
                BrowseProducts.cartItems.remove(item);
                BrowseProducts.deleteCartItemFromFirestoreAsync(item);
            }
            refreshCart();
        });

        plus.setOnAction(e -> {
            item.setQuantity(item.getQuantity() + 1);
            BrowseProducts.syncCartItemToFirestoreAsync(item);
            refreshCart();
        });

        HBox quantityBox = new HBox(8, minus, quantity, plus);
        quantityBox.setAlignment(Pos.CENTER);
        quantityBox.setPadding(new Insets(4, 8, 4, 8));
        quantityBox.setStyle(
                "-fx-background-color: #ffffff;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;"
        );

        Label itemTotal = new Label("₹" + String.format("%.2f", lineFarmerTotal));
        itemTotal.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 16.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        Button remove = new Button("Remove");
        remove.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #fde4e2;" +
                "-fx-text-fill: #b82920;" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #f3b8b4;" +
                "-fx-border-radius: 9;" +
                "-fx-background-radius: 9;" +
                "-fx-padding: 7 14;" +
                "-fx-cursor: hand;"
        );

        remove.setOnAction(e -> {
            BrowseProducts.cartItems.remove(item);
            BrowseProducts.deleteCartItemFromFirestoreAsync(item);
            refreshCart();
        });

        card.getChildren().addAll(details, spacer, quantityBox, itemTotal, remove);
        return card;
    }

    private void styleQtyButton(Button btn, String textColor, String borderColor) {
        btn.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #f7faf8;" +
                "-fx-text-fill: " + textColor + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-padding: 3 10;" +
                "-fx-cursor: hand;"
        );
    }

    private void applyCheckoutButtonStyle(Button btn) {
        String base =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, " + GREEN_DARK + ", " + GREEN_MID + ");" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 13;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-background-radius: 11;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #0b291d, " + GREEN_DARK + ");" +
                "-fx-text-fill: #fff9eb;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 13;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-background-radius: 11;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> {
            if (!btn.isDisabled()) {
                btn.setStyle(hover);
                btn.setTranslateY(-2);
            }
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(base);
            btn.setTranslateY(0);
        });
    }

    private void attachPopHover(Region box) {
        box.setOnMouseEntered(e -> {
            box.setTranslateY(-3);
            box.setScaleX(1.01);
            box.setScaleY(1.01);
            box.setEffect(popShadow());
        });
        box.setOnMouseExited(e -> {
            box.setTranslateY(0);
            box.setScaleX(1.0);
            box.setScaleY(1.0);
            box.setEffect(softShadow());
        });
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(10);
        shadow.setOffsetY(3);
        shadow.setColor(Color.rgb(16, 56, 40, 0.07));
        return shadow;
    }

    private DropShadow popShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(18);
        shadow.setOffsetY(6);
        shadow.setColor(Color.rgb(216, 184, 116, 0.35));
        return shadow;
    }

    private OrderTotals calculateOrderTotals(List<BrowseProducts.CartItem> items) {
        if (items == null || items.isEmpty()) {
            lockedTransportFee = null;
            return new OrderTotals(0.0, 0.0, 0.0);
        }

        BigDecimal farmerSubtotal = BigDecimal.ZERO;
        for (BrowseProducts.CartItem item : items) {
            BigDecimal line = BigDecimal.valueOf(Math.max(0.0, item.getPrice()))
                    .multiply(BigDecimal.valueOf(Math.max(0, item.getQuantity())));
            farmerSubtotal = farmerSubtotal.add(line);
        }

        BigDecimal farmerRounded = farmerSubtotal.setScale(2, RoundingMode.HALF_UP);
        if (lockedTransportFee == null) {
            lockedTransportFee = farmerRounded.multiply(TRANSPORT_RATE)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal customerTotal = farmerRounded.add(lockedTransportFee)
                .setScale(2, RoundingMode.HALF_UP);

        return new OrderTotals(
                farmerRounded.doubleValue(),
                lockedTransportFee.doubleValue(),
                customerTotal.doubleValue()
        );
    }

    private void updateTotal() {
        OrderTotals totals = calculateOrderTotals(BrowseProducts.cartItems);
        farmerSubtotalLabel.setText("Farmer Subtotal (100%): ₹" + String.format("%.2f", totals.farmerAmount));
        transportFeeLabel.setText("Transport Fee (One-time 20%): ₹" + String.format("%.2f", totals.transportAmount));
        totalLabel.setText("Total: ₹" + String.format("%.2f", totals.totalAmount));
    }

    private void placeOrder() {
        if (BrowseProducts.cartItems.isEmpty()) {
            showAlert("Your cart is empty. Please add products first.");
            return;
        }

        List<BrowseProducts.CartItem> snapshot = new ArrayList<>(BrowseProducts.cartItems);
        StringBuilder orderDetails = new StringBuilder();
        JSONArray itemsArray = new JSONArray();

        for (BrowseProducts.CartItem item : snapshot) {
            double unitFarmerPrice = round2(item.getPrice());
            double lineFarmerTotal = round2(unitFarmerPrice * Math.max(0, item.getQuantity()));

            if (orderDetails.length() > 0) orderDetails.append(", ");
            orderDetails.append(item.getName()).append(" x ").append(item.getQuantity());

            itemsArray.put(new JSONObject()
                    .put("mapValue", new JSONObject().put("fields", new JSONObject()
                            .put("name", new JSONObject().put("stringValue", item.getName()))
                            .put("pack", new JSONObject().put("stringValue", item.getPack()))
                            .put("farmerBasePrice", new JSONObject().put("doubleValue", unitFarmerPrice))
                            .put("price", new JSONObject().put("doubleValue", unitFarmerPrice))
                            .put("quantity", new JSONObject().put("integerValue", item.getQuantity()))
                            .put("farmerTotal", new JSONObject().put("doubleValue", lineFarmerTotal))
                            .put("total", new JSONObject().put("doubleValue", lineFarmerTotal)))));
        }

        OrderTotals totals = calculateOrderTotals(snapshot);
        final double finalFarmerAmount = totals.farmerAmount;
        final double finalTransportAmount = totals.transportAmount;
        final double finalTotal = totals.totalAmount;

        final String summary = orderDetails.toString();
        final String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        final String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        checkoutButton.setDisable(true);
        checkoutButton.setText("Placing Order...");

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                String uid = AuthController.Session.getUid() == null ? "" : AuthController.Session.getUid();
                String customerName = AuthController.Session.getName();
                if (customerName == null || customerName.isBlank()) {
                    customerName = AuthController.Session.getEmail();
                }
                if (customerName == null || customerName.isBlank()) {
                    customerName = "Customer";
                }
                String now = Instant.now().toString();
                String today = LocalDate.now().toString();

                boolean orderOk = upsertDocument("orders", orderId, new JSONObject()
                        .put("orderId", new JSONObject().put("stringValue", orderId))
                        .put("customerUid", new JSONObject().put("stringValue", uid))
                        .put("customerName", new JSONObject().put("stringValue", customerName))
                        .put("summary", new JSONObject().put("stringValue", summary))
                        .put("farmerAmount", new JSONObject().put("doubleValue", finalFarmerAmount))
                        .put("transportAmount", new JSONObject().put("doubleValue", finalTransportAmount))
                        .put("transportRate", new JSONObject().put("doubleValue", 0.20))
                        .put("transportFeeType", new JSONObject().put("stringValue", "ONE_TIME_PER_ORDER"))
                        .put("totalAmount", new JSONObject().put("doubleValue", finalTotal))
                        .put("orderStatus", new JSONObject().put("stringValue", "PENDING_PAYMENT"))
                        .put("paymentStatus", new JSONObject().put("stringValue", "Pending"))
                        .put("transportPayoutStatus", new JSONObject().put("stringValue", "PENDING"))
                        .put("date", new JSONObject().put("stringValue", today))
                        .put("items", new JSONObject().put("arrayValue", new JSONObject().put("values", itemsArray)))
                        .put("createdAt", new JSONObject().put("stringValue", now)));

                boolean paymentOk = upsertDocument("payments", paymentId, new JSONObject()
                        .put("paymentId", new JSONObject().put("stringValue", paymentId))
                        .put("orderId", new JSONObject().put("stringValue", orderId))
                        .put("customerUid", new JSONObject().put("stringValue", uid))
                        .put("farmerAmount", new JSONObject().put("doubleValue", finalFarmerAmount))
                        .put("transportAmount", new JSONObject().put("doubleValue", finalTransportAmount))
                        .put("amount", new JSONObject().put("doubleValue", finalTotal))
                        .put("status", new JSONObject().put("stringValue", "Pending"))
                        .put("date", new JSONObject().put("stringValue", today))
                        .put("createdAt", new JSONObject().put("stringValue", now)));

                upsertDocument("notifications", "NOTIF-FARMER-" + orderId, new JSONObject()
                        .put("targetRole", new JSONObject().put("stringValue", "FARMER"))
                        .put("orderId", new JSONObject().put("stringValue", orderId))
                        .put("type", new JSONObject().put("stringValue", "NEW_ORDER_PENDING_PAYMENT"))
                        .put("message", new JSONObject().put("stringValue",
                                "New order " + orderId + " placed — Farmer share ₹" + String.format("%.2f", finalFarmerAmount) + "."))
                        .put("read", new JSONObject().put("booleanValue", false))
                        .put("createdAt", new JSONObject().put("stringValue", now)));

                upsertDocument("notifications", "NOTIF-TRANSPORT-" + orderId, new JSONObject()
                        .put("targetRole", new JSONObject().put("stringValue", "TRANSPORT"))
                        .put("orderId", new JSONObject().put("stringValue", orderId))
                        .put("type", new JSONObject().put("stringValue", "TRANSPORT_FEE_QUEUED"))
                        .put("message", new JSONObject().put("stringValue",
                                "Order " + orderId + " one-time transport fee (20%): ₹" + String.format("%.2f", finalTransportAmount) + "."))
                        .put("read", new JSONObject().put("booleanValue", false))
                        .put("createdAt", new JSONObject().put("stringValue", now)));

                firestoreService.invalidateCache("orders");
                firestoreService.invalidateCache("payments");
                return orderOk && paymentOk;
            }
        };

        task.setOnSucceeded(ev -> {
            checkoutButton.setDisable(false);
            checkoutButton.setText("✓   Place Order");

            MyOrders.addOrder(summary, finalTotal);
            MyOrders.updateOrderStatus(orderId, "PENDING_PAYMENT");
            Payments.addPayment(paymentId, orderId, finalTotal, "Pending");

            BrowseProducts.clearCartInFirestoreAsync(snapshot);
            BrowseProducts.cartItems.clear();
            lockedTransportFee = null;
            refreshCart();

            String syncNote = Boolean.TRUE.equals(task.getValue())
                    ? "Synced to Firestore (Order ID: " + orderId + ")."
                    : "Saved locally (check Firestore rules/network).";

            showAlert("Order placed successfully!\n" +
                    "Farmer Share (100%): ₹" + String.format("%.2f", finalFarmerAmount) + "\n" +
                    "Transport Fee (One-time 20%): ₹" + String.format("%.2f", finalTransportAmount) + "\n" +
                    "Total Amount: ₹" + String.format("%.2f", finalTotal) + "\n" + syncNote);
        });

        task.setOnFailed(ev -> {
            checkoutButton.setDisable(false);
            checkoutButton.setText("✓   Place Order");

            MyOrders.addOrder(summary, finalTotal);
            MyOrders.updateOrderStatus(orderId, "PENDING_PAYMENT");
            Payments.addPayment(paymentId, orderId, finalTotal, "Pending");

            BrowseProducts.cartItems.clear();
            lockedTransportFee = null;
            refreshCart();

            Throwable ex = task.getException();
            String msg = (ex != null && ex.getMessage() != null) ? ex.getMessage() : "Firestore error";
            showAlert("Order placed locally, but Firestore sync failed:\n" + msg);
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private static double round2(double value) {
        return BigDecimal.valueOf(Math.max(0.0, value)).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private static String encode(String s) {
        return URLEncoder.encode(s.trim(), StandardCharsets.UTF_8);
    }

    private boolean upsertDocument(String collection, String docId, JSONObject fields) throws Exception {
        JSONObject body = new JSONObject().put("fields", fields);
        String url = FIRESTORE_BASE + "/" + encode(collection) + "/" + encode(docId) + "?key=" + API_KEY;
        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()));

        String token = AuthController.Session.getIdToken();
        if (token != null && !token.isBlank()) {
            reqBuilder.header("Authorization", "Bearer " + token);
        }

        HttpResponse<String> resp = httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            System.out.println("Firestore " + collection + " error: " + resp.statusCode() + " -> " + resp.body());
            return false;
        }
        return true;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("My Dairy Farm");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static final class OrderTotals {
        final double farmerAmount;
        final double transportAmount;
        final double totalAmount;

        OrderTotals(double farmerAmount, double transportAmount, double totalAmount) {
            this.farmerAmount = farmerAmount;
            this.transportAmount = transportAmount;
            this.totalAmount = totalAmount;
        }
    }
}