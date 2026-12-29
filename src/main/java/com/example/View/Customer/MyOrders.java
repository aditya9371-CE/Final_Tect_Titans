package com.example.View.Customer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class MyOrders {

    private static final String FONT_FAMILY = "Poppins";
    private static final String FOREST_GREEN = "#144633";
    private static final String PAGE_BG = "#F4F3E8";
    private static final String BORDER_GOLD = "#E2CE9F";
    private static final String TEXT_DARK = "#1A2E23";
    private static final String TEXT_MUTED = "#4F6358";

    private static final String HERO_STYLE =
            "-fx-font-family: '" + FONT_FAMILY + "';" +
            "-fx-background-color: linear-gradient(to right, #DDF2E6, #F7EBC9);" +
            "-fx-background-radius: 18;" +
            "-fx-border-color: " + BORDER_GOLD + ";" +
            "-fx-border-width: 1.2;" +
            "-fx-border-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(20,70,51,0.08), 14, 0, 0, 4);";

    private static volatile MyOrders activeInstance;

    private VBox content;
    private VBox ordersContainer;
    private Label statusLabel;
    private Button refreshBtn;

    private static final FirestoreProductService FIRESTORE_SERVICE =
            new FirestoreProductService();

    private static final ObservableList<Order> orders =
            FXCollections.observableArrayList();

    private static final Map<String, String> PENDING_STATUS_UPDATES =
            new ConcurrentHashMap<>();

    private static final AtomicInteger orderCounter =
            new AtomicInteger(1001);

    private final AtomicBoolean isFetching = new AtomicBoolean(false);

    public MyOrders() {
        activeInstance = this;
        createPage();
    }

    public Parent getContent() {
        activeInstance = this;
        FIRESTORE_SERVICE.invalidateCache("orders");
        fetchOrdersFromFirestore(true);
        return content;
    }

    public static void addOrder(String products, double total) {
        String id = "ORD" + orderCounter.getAndIncrement();
        String initialStatus = PENDING_STATUS_UPDATES.getOrDefault(id, "Pending");

        Order order = new Order(
                id,
                products,
                LocalDate.now().toString(),
                total,
                initialStatus
        );

        Runnable insert = () -> {
            orders.removeIf(o -> id.equalsIgnoreCase(o.orderId));
            orders.add(0, order);
            if (activeInstance != null) {
                activeInstance.displayOrders();
            }
        };

        if (Platform.isFxApplicationThread()) {
            insert.run();
        } else {
            Platform.runLater(insert);
        }
    }

    public static void updateOrderStatus(String orderId, String newStatus) {
        if (orderId == null || orderId.isBlank() || "N/A".equalsIgnoreCase(orderId)) {
            return;
        }
        String cleanId = orderId.trim();
        String cleanStatus = newStatus == null ? "Pending" : newStatus.trim();

        if (isPaidOrConfirmedStatus(cleanStatus)) {
            PENDING_STATUS_UPDATES.remove(cleanId);
        } else {
            PENDING_STATUS_UPDATES.put(cleanId, cleanStatus);
        }

        FIRESTORE_SERVICE.invalidateCache("orders");

        Runnable apply = () -> {
            boolean found = false;
            for (Order order : orders) {
                if (cleanId.equalsIgnoreCase(order.orderId)) {
                    order.status = cleanStatus;
                    found = true;
                    break;
                }
            }
            if (!found) {
                orders.add(0, new Order(cleanId, "Dairy Pack", LocalDate.now().toString(), 0.0, cleanStatus));
            }
            if (activeInstance != null) {
                activeInstance.displayOrders();
            }
        };

        if (Platform.isFxApplicationThread()) {
            apply.run();
        } else {
            Platform.runLater(apply);
        }
    }

    private static boolean isPaidOrConfirmedStatus(String status) {
        if (status == null) return false;
        String s = status.trim().toUpperCase();
        return "PAID".equals(s)
                || "CONFIRMED".equals(s)
                || "SUCCESSFUL".equals(s)
                || "WAITING_TRANSPORT".equals(s)
                || "SCHEDULED_PICKUP".equals(s)
                || "DELIVERED".equals(s);
    }

    private void applyPendingUpdates() {
        for (Order order : orders) {
            String pending = PENDING_STATUS_UPDATES.get(order.orderId);
            if (pending != null && !isPaidOrConfirmedStatus(order.status)) {
                order.status = pending;
            }
        }
    }

    private void createPage() {
        content = new VBox(20);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-background-color: " + PAGE_BG + ";");

        Label eyebrow = new Label("✦  MY DAIRY FARM • CUSTOMER ORDERS");
        eyebrow.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 11));
        eyebrow.setStyle(
                "-fx-font-family: '" + FONT_FAMILY + "';" +
                "-fx-background-color: #F6E2B3;" +
                "-fx-text-fill: #5C4312;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 12;" +
                "-fx-background-radius: 999;"
        );

        Label title = new Label("My Orders");
        title.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 28));
        title.setTextFill(Color.web(TEXT_DARK));
        title.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 28px; -fx-font-weight: bold;");

        Label subtitle = new Label("View and manage your dairy product orders synced with Firestore.");
        subtitle.setFont(Font.font(FONT_FAMILY, 13.5));
        subtitle.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13.5px;");

        VBox titleBox = new VBox(6, eyebrow, title, subtitle);

        refreshBtn = new Button("↻ Refresh");
        refreshBtn.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 13));
        String refreshBaseStyle =
                "-fx-font-family: '" + FONT_FAMILY + "';" +
                "-fx-background-color: rgba(255,255,255,0.92);" +
                "-fx-text-fill: " + FOREST_GREEN + ";" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 10 16;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + BORDER_GOLD + ";" +
                "-fx-border-radius: 10;" +
                "-fx-cursor: hand;";
        refreshBtn.setStyle(refreshBaseStyle);

        Tooltip refreshTooltip = new Tooltip("Refresh orders from Firestore");
        refreshTooltip.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-font-size: 12px;");
        refreshBtn.setTooltip(refreshTooltip);

        refreshBtn.setOnAction(e -> {
            FIRESTORE_SERVICE.invalidateCache("orders");
            fetchOrdersFromFirestore(true);
        });

        ScaleTransition popIn = new ScaleTransition(Duration.millis(140), refreshBtn);
        popIn.setToX(1.08);
        popIn.setToY(1.08);

        ScaleTransition popOut = new ScaleTransition(Duration.millis(140), refreshBtn);
        popOut.setToX(1.0);
        popOut.setToY(1.0);

        refreshBtn.setOnMouseEntered(e -> {
            popOut.stop();
            popIn.playFromStart();
            refreshBtn.setStyle(
                    "-fx-font-family: '" + FONT_FAMILY + "';" +
                    "-fx-background-color: #E7F4EC;" +
                    "-fx-text-fill: " + FOREST_GREEN + ";" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 10 16;" +
                    "-fx-background-radius: 10;" +
                    "-fx-border-color: " + FOREST_GREEN + ";" +
                    "-fx-border-width: 1.4;" +
                    "-fx-border-radius: 10;" +
                    "-fx-effect: dropshadow(gaussian, rgba(20,70,51,0.22), 12, 0, 0, 4);" +
                    "-fx-cursor: hand;"
            );
        });

        refreshBtn.setOnMouseExited(e -> {
            popIn.stop();
            popOut.playFromStart();
            refreshBtn.setStyle(refreshBaseStyle);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(16, titleBox, spacer, refreshBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(22, 26, 22, 26));
        header.setStyle(HERO_STYLE);

        statusLabel = new Label("Syncing orders...");
        statusLabel.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 12.5));
        statusLabel.setStyle(
                "-fx-font-family: '" + FONT_FAMILY + "';" +
                "-fx-background-color: #E7F4EC;" +
                "-fx-text-fill: " + FOREST_GREEN + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 14;" +
                "-fx-background-radius: 999;" +
                "-fx-border-color: #B9DEC8;" +
                "-fx-border-radius: 999;"
        );

        ordersContainer = new VBox(16);
        ordersContainer.setPadding(new Insets(6));
        ordersContainer.setStyle("-fx-font-family: '" + FONT_FAMILY + "';");

        ScrollPane scrollPane = new ScrollPane(ordersContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        VBox ordersSection = new VBox(scrollPane);
        ordersSection.setPadding(new Insets(14));
        ordersSection.setStyle(
                "-fx-font-family: '" + FONT_FAMILY + "';" +
                "-fx-background-color: rgba(255, 255, 255, 0.58);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + BORDER_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;"
        );
        VBox.setVgrow(ordersSection, Priority.ALWAYS);

        content.getChildren().addAll(header, statusLabel, ordersSection);

        applyPendingUpdates();
        displayOrders();
        fetchOrdersFromFirestore(false);
    }

    private void fetchOrdersFromFirestore(boolean forceRefresh) {
        if (!isFetching.compareAndSet(false, true)) {
            return;
        }

        refreshBtn.setDisable(true);
        statusLabel.setText("Syncing orders from Firestore...");

        String sessionUid = AuthController.Session.getUid();
        List<Order> localSnapshot = new ArrayList<>(orders);

        Task<List<Order>> task = new Task<>() {
            @Override
            protected List<Order> call() {
                JSONArray docs = FIRESTORE_SERVICE.fetchOrders(forceRefresh);
                Map<String, Order> merged = new LinkedHashMap<>();

                if (docs != null) {
                    for (int i = 0; i < docs.length(); i++) {
                        JSONObject doc = docs.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject fields = doc.optJSONObject("fields");
                        if (fields == null) continue;

                        String customerUid = FirestoreProductService.getStr(fields, "customerUid");
                        if (sessionUid != null && !sessionUid.isBlank()
                                && !customerUid.isBlank()
                                && !sessionUid.equals(customerUid)) {
                            continue;
                        }

                        String docId = FirestoreProductService.extractDocId(
                                doc.optString("name", ""),
                                "ORD" + (1000 + i)
                        );
                        String orderId = FirestoreProductService.getStr(fields, "orderId");
                        if (orderId.isBlank()) orderId = docId;

                        String products = FirestoreProductService.getStr(fields, "summary");
                        if (products.isBlank()) {
                            products = FirestoreProductService.getStr(fields, "quantitySummary");
                        }
                        if (products.isBlank()) products = "Dairy Pack";

                        double total = FirestoreProductService.getNum(fields, "totalAmount");
                        if (total <= 0) total = FirestoreProductService.getNum(fields, "amount");

                        String paymentStatus = FirestoreProductService.getStr(fields, "paymentStatus");
                        String status = FirestoreProductService.getStr(fields, "orderStatus");
                        if (status.isBlank()) status = FirestoreProductService.getStr(fields, "status");
                        if ("Paid".equalsIgnoreCase(paymentStatus) && (status.isBlank() || "Pending".equalsIgnoreCase(status))) {
                            status = "Paid";
                        }
                        if (status.isBlank()) status = "Pending";

                        String dateStr = parseDate(FirestoreProductService.getStr(fields, "createdAt")).toString();

                        if (isPaidOrConfirmedStatus(status)) {
                            PENDING_STATUS_UPDATES.remove(orderId);
                        } else {
                            String pendingOverride = PENDING_STATUS_UPDATES.get(orderId);
                            if (pendingOverride != null && !"Cancelled".equalsIgnoreCase(status)) {
                                status = pendingOverride;
                            }
                        }

                        String deliveryOtp = sessionUid != null && !sessionUid.isBlank()
                                && sessionUid.equals(customerUid)
                                && "PENDING".equalsIgnoreCase(FirestoreProductService.getStr(fields, "deliveryOtpStatus"))
                                ? FirestoreProductService.getStr(fields, "deliveryOtp")
                                : "";
                        merged.put(orderId, new Order(orderId, products, dateStr, total, status, deliveryOtp));
                        syncCounterWithId(orderId);
                    }
                }

                for (Order local : localSnapshot) {
                    Order existing = merged.get(local.orderId);
                    if (existing == null) {
                        merged.put(local.orderId, local);
                    } else if (isPaidOrConfirmedStatus(local.status) && !isPaidOrConfirmedStatus(existing.status)) {
                        existing.status = local.status;
                    }
                }

                return new ArrayList<>(merged.values());
            }
        };

        task.setOnSucceeded(ev -> {
            isFetching.set(false);
            refreshBtn.setDisable(false);

            List<Order> result = task.getValue();
            if (result != null && !result.isEmpty()) {
                orders.setAll(result);
                statusLabel.setText("Synced " + result.size() + " orders.");
            } else {
                statusLabel.setText("No orders found in Firestore yet.");
            }
            applyPendingUpdates();
            displayOrders();
        });

        task.setOnFailed(ev -> {
            isFetching.set(false);
            refreshBtn.setDisable(false);

            applyPendingUpdates();
            displayOrders();
            statusLabel.setText("Offline / fallback mode — showing local orders.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private static void syncCounterWithId(String orderId) {
        if (orderId == null) return;
        String digits = orderId.replaceAll("\\D+", "");
        if (!digits.isEmpty()) {
            try {
                int parsed = Integer.parseInt(digits);
                orderCounter.accumulateAndGet(parsed + 1, Math::max);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private static LocalDate parseDate(String iso) {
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

    private void displayOrders() {
        ordersContainer.getChildren().clear();

        if (orders.isEmpty()) {
            VBox emptyBox = new VBox(8);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(42));
            emptyBox.setStyle(
                    "-fx-font-family: '" + FONT_FAMILY + "';" +
                    "-fx-background-color: linear-gradient(to right, #EAF3FF, #F4F8FF);" +
                    "-fx-background-radius: 16;" +
                    "-fx-border-color: #BDD3F5;" +
                    "-fx-border-style: dashed;" +
                    "-fx-border-width: 1.5;" +
                    "-fx-border-radius: 16;"
            );

            Label empty = new Label("📦 No orders available yet.");
            empty.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 18));
            empty.setTextFill(Color.web(FOREST_GREEN));
            empty.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-text-fill: " + FOREST_GREEN + "; -fx-font-size: 18px; -fx-font-weight: bold;");

            Label hint = new Label("Orders placed from your cart will appear here with live status updates.");
            hint.setFont(Font.font(FONT_FAMILY, 13));
            hint.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px;");

            emptyBox.getChildren().addAll(empty, hint);
            ordersContainer.getChildren().add(emptyBox);
            return;
        }

        for (int i = 0; i < orders.size(); i++) {
            ordersContainer.getChildren().add(createOrderCard(orders.get(i), i));
        }
    }

    private VBox createOrderCard(Order order, int index) {
        String displayId = (order.orderId == null || order.orderId.isBlank()) ? "N/A" : order.orderId;
        String displayDate = (order.date == null || order.date.isBlank()) ? LocalDate.now().toString() : order.date;
        String displayProducts = (order.products == null || order.products.isBlank()) ? "Dairy Pack" : order.products;
        String displayStatus = (order.status == null || order.status.isBlank()) ? "Pending" : order.status;

        boolean isPaidOrConfirmed = isPaidOrConfirmedStatus(displayStatus);
        String badgeText = "WAITING_TRANSPORT".equalsIgnoreCase(displayStatus)
                ? "Paid • Waiting Transport"
                : displayStatus;

        String cardBg;
        if ("Cancelled".equalsIgnoreCase(displayStatus)) {
            cardBg = "linear-gradient(to right, #FFF2F2, #FFE8EC)";
        } else if (isPaidOrConfirmed) {
            cardBg = "linear-gradient(to right, #E6F8EE, #F3FBF6)";
        } else {
            String[] pendingGradients = {
                    "linear-gradient(to right, #FFF6E0, #E9F6EE)",
                    "linear-gradient(to right, #EAF3FF, #F6EEFF)",
                    "linear-gradient(to right, #E8F8F3, #FFF4DC)"
            };
            cardBg = pendingGradients[index % pendingGradients.length];
        }

        VBox card = new VBox(12);
        card.setPadding(new Insets(22));
        card.setStyle(
                "-fx-font-family: '" + FONT_FAMILY + "';" +
                "-fx-background-color: " + cardBg + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + BORDER_GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 16;" +
                "-fx-effect: dropshadow(gaussian, rgba(20,70,51,0.09), 12, 0, 0, 3);"
        );

        Label orderId = new Label("Order ID: " + displayId);
        orderId.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 17));
        orderId.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-text-fill: " + FOREST_GREEN + "; -fx-font-weight: bold; -fx-font-size: 17px;");

        Label status = new Label(badgeText);
        status.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 12));
        if ("Cancelled".equalsIgnoreCase(displayStatus)) {
            status.setStyle(
                    "-fx-font-family: '" + FONT_FAMILY + "';" +
                    "-fx-background-color: #FFD8D8;" +
                    "-fx-text-fill: #A61B1B;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 12px;" +
                    "-fx-padding: 5 12;" +
                    "-fx-background-radius: 999;"
            );
        } else if (isPaidOrConfirmed) {
            status.setStyle(
                    "-fx-font-family: '" + FONT_FAMILY + "';" +
                    "-fx-background-color: #B9ECCE;" +
                    "-fx-text-fill: " + FOREST_GREEN + ";" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 12px;" +
                    "-fx-padding: 5 12;" +
                    "-fx-background-radius: 999;"
            );
        } else {
            status.setStyle(
                    "-fx-font-family: '" + FONT_FAMILY + "';" +
                    "-fx-background-color: #FBE0A6;" +
                    "-fx-text-fill: #6E4706;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 12px;" +
                    "-fx-padding: 5 12;" +
                    "-fx-background-radius: 999;"
            );
        }

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        HBox topRow = new HBox(10, orderId, topSpacer, status);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label date = new Label("Order Date: " + displayDate);
        date.setFont(Font.font(FONT_FAMILY, 13.5));
        date.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13.5px;");

        Label products = new Label("Products: " + displayProducts);
        products.setFont(Font.font(FONT_FAMILY, FontWeight.MEDIUM, 14));
        products.setWrapText(true);
        products.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 14px;");

        Label amount = new Label("Total Amount: ₹" + String.format("%.2f", order.total));
        amount.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 15));
        amount.setStyle(
                "-fx-font-family: '" + FONT_FAMILY + "';" +
                "-fx-background-color: #CFE5FF;" +
                "-fx-text-fill: #123B6B;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 15px;" +
                "-fx-padding: 6 12;" +
                "-fx-background-radius: 10;"
        );

        Label deliveryOtp = new Label("Delivery OTP: " + order.deliveryOtp
                + "  •  Share this code with the transporter within 10 minutes to confirm delivery.");
        deliveryOtp.setWrapText(true);
        deliveryOtp.setStyle(
                "-fx-font-family: '" + FONT_FAMILY + "';" +
                "-fx-background-color: #e0f2fe;" +
                "-fx-text-fill: #075985;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 9 12;" +
                "-fx-background-radius: 10;"
        );
        deliveryOtp.setVisible(!order.deliveryOtp.isBlank()
                && !"DELIVERED".equalsIgnoreCase(displayStatus)
                && !"Cancelled".equalsIgnoreCase(displayStatus));
        deliveryOtp.setManaged(deliveryOtp.isVisible());

        Button cancelButton = new Button("Cancel Order");
        cancelButton.setFont(Font.font(FONT_FAMILY, FontWeight.BOLD, 13));
        cancelButton.setStyle(
                "-fx-font-family: '" + FONT_FAMILY + "';" +
                "-fx-background-color: #FFE5E5;" +
                "-fx-text-fill: #B32B2B;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #F2B8B8;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 9 16;" +
                "-fx-cursor: hand;"
        );

        cancelButton.setDisable(!"Pending".equalsIgnoreCase(displayStatus));

        cancelButton.setOnAction(e -> {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Cancel Order");
            confirmation.setHeaderText("Cancel this order?");
            confirmation.setContentText("Are you sure you want to cancel " + displayId + "?");
            DialogPane pane = confirmation.getDialogPane();
            pane.setStyle("-fx-font-family: '" + FONT_FAMILY + "';");

            confirmation.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    String previousStatus = order.status;
                    order.status = "Cancelled";
                    PENDING_STATUS_UPDATES.put(order.orderId, "Cancelled");
                    Payments.updatePaymentStatus(order.orderId, "Cancelled");
                    cancelButton.setDisable(true);
                    displayOrders();

                    Task<Boolean> cancelTask = new Task<>() {
                        @Override
                        protected Boolean call() {
                            return FIRESTORE_SERVICE.updateOrderStatus(order.orderId, "Cancelled");
                        }
                    };
                    cancelTask.setOnSucceeded(ev -> {
                        if (Boolean.TRUE.equals(cancelTask.getValue())) {
                            statusLabel.setText("Cancelled " + order.orderId + " in Firestore.");
                        } else {
                            order.status = previousStatus;
                            PENDING_STATUS_UPDATES.put(order.orderId, previousStatus);
                            Payments.updatePaymentStatus(order.orderId, previousStatus);
                            displayOrders();
                            statusLabel.setText("Could not cancel " + order.orderId + " in Firestore; reverted.");
                        }
                    });
                    cancelTask.setOnFailed(ev -> {
                        order.status = previousStatus;
                        PENDING_STATUS_UPDATES.put(order.orderId, previousStatus);
                        Payments.updatePaymentStatus(order.orderId, previousStatus);
                        displayOrders();
                        statusLabel.setText("Failed to cancel " + order.orderId + "; reverted.");
                    });
                    Thread worker = new Thread(cancelTask);
                    worker.setDaemon(true);
                    worker.start();
                }
            });
        });

        card.getChildren().addAll(topRow, date, products, amount, deliveryOtp, cancelButton);
        return card;
    }

    private static class Order {
        String orderId;
        String products;
        String date;
        double total;
        String status;
        String deliveryOtp;

        Order(String orderId, String products, String date, double total, String status) {
            this(orderId, products, date, total, status, "");
        }

        Order(String orderId, String products, String date, double total, String status, String deliveryOtp) {
            this.orderId = orderId;
            this.products = products;
            this.date = date;
            this.total = total;
            this.status = status;
            this.deliveryOtp = deliveryOtp == null ? "" : deliveryOtp;
        }
    }
}