package com.example.View.Customer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.View.HomePage;
import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class customer extends Application {

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "#f7faf8";
    private static final String CARD_BG = "#fcfdfb";
    private static final String GOLD_LIGHT = "#eadcb9";
    private static final String GOLD_ACCENT = "#d8b874";
    private static final String GREEN_DARK = "#103828";
    private static final String GREEN_MID = "#197a57";

    private static final String[][] ORDER_ROW_PALETTES = {
            {"#e4f5ec", "#0f5c3e", "#9ed5bc"},
            {"#e6f2fc", "#18558c", "#a7cde9"},
            {"#fff5dc", "#8a5a08", "#ebd399"}
    };

    private static final Map<String, String> NAV_ICONS = Map.of(
            "Dashboard", "▦",
            "Browse Products", "🥛",
            "My Cart", "🛒",
            "My Orders", "📦",
            "Payments", "💳",
            "My Profile", "👤"
    );

    private BorderPane root;
    private Stage primaryStage;

    private final FirestoreProductService firestoreService =
            new FirestoreProductService();

    private final Deque<String> navigationHistory = new ArrayDeque<>();
    private final Map<String, Button> navButtons = new HashMap<>();
    private Button selectedNavButton;

    private String currentPage = "Dashboard";

    private Label productsCountLabel;
    private Label cartCountLabel;
    private Label ordersCountLabel;
    private VBox recentOrdersBox;
    private Label syncStatusLabel;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        root = new BorderPane();
        root.setLeft(createSidebar());
        root.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");
        openPage("Dashboard", false);

        Scene scene = new Scene(root, 1280, 800);

        stage.setTitle("My Dairy Farm — Customer");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(16);
        sidebar.setPadding(new Insets(38, 15, 22, 15));
        sidebar.setPrefWidth(250);
        sidebar.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " + GREEN_DARK + ", #17543c);" +
                "-fx-border-color: transparent " + GOLD_LIGHT + " transparent transparent;" +
                "-fx-border-width: 0 1.4 0 0;"
        );

        Label logoBadge = new Label("🥛");
        logoBadge.setAlignment(Pos.CENTER);
        logoBadge.setPrefSize(42, 42);
        logoBadge.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-background-color: rgba(255, 249, 235, 0.16);" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-radius: 11;" +
                "-fx-background-radius: 11;"
        );

        Label logo = new Label("My Dairy Farm");
        logo.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #ffffff;"
        );

        String sessionName = AuthController.Session.getName();
        String panelText = (sessionName != null && !sessionName.isBlank())
                ? "CUSTOMER • " + sessionName
                : "CUSTOMER PANEL";
        Label panel = new Label(panelText);
        panel.setWrapText(true);
        panel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #f3e4bf;"
        );

        HBox logoBox = new HBox(10, logoBadge, new VBox(2, logo, panel));
        logoBox.setAlignment(Pos.CENTER_LEFT);

        Region divider = new Region();
        divider.setPrefHeight(1.2);
        divider.setStyle("-fx-background-color: rgba(234, 220, 185, 0.45);");

        Region topGap = new Region();
        topGap.setPrefHeight(12);

        sidebar.getChildren().addAll(logoBox, divider, topGap);

        addButton(sidebar, "Dashboard");
        addButton(sidebar, "Browse Products");
        addButton(sidebar, "My Cart");
        addButton(sidebar, "My Orders");
        addButton(sidebar, "Payments");
        addButton(sidebar, "My Profile");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = new Button("⎋   Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setAlignment(Pos.CENTER_LEFT);
        logout.setPadding(new Insets(12, 14, 12, 14));
        String logoutBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #b8372c, #8f261e);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;";
        String logoutHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #d14337, #a82e24);" +
                "-fx-text-fill: #fff9eb;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;";
        logout.setStyle(logoutBase);
        logout.setOnMouseEntered(e -> {
            logout.setStyle(logoutHover);
            logout.setTranslateY(-2);
        });
        logout.setOnMouseExited(e -> {
            logout.setStyle(logoutBase);
            logout.setTranslateY(0);
        });
        logout.setOnAction(e -> handleLogout());

        sidebar.getChildren().addAll(spacer, logout);
        setActiveNav("Dashboard");
        return sidebar;
    }

    private void handleLogout() {
        AuthController.Session.clear();
        navigationHistory.clear();
        try {
            if (primaryStage != null) {
                HomePage home = new HomePage();
                home.start(primaryStage);
                return;
            }
        } catch (Exception ignored) {
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("My Dairy Farm");
        alert.setHeaderText(null);
        alert.setContentText("Logged out successfully!");
        alert.showAndWait();
    }

    private void addButton(VBox sidebar, String name) {
        Button button = createNavButton(name);
        button.setOnAction(e -> navigate(name));
        navButtons.put(name, button);
        sidebar.getChildren().add(button);
    }

    private Button createNavButton(String name) {
        String icon = NAV_ICONS.getOrDefault(name, "•");
        Button button = new Button(icon + "   " + name);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(12, 14, 12, 14));
        button.setStyle(navIdleStyle());
        button.setOnMouseEntered(e -> {
            if (button != selectedNavButton) {
                button.setStyle(navHoverStyle());
                button.setTranslateX(2);
            }
        });
        button.setOnMouseExited(e -> {
            if (button != selectedNavButton) {
                button.setStyle(navIdleStyle());
                button.setTranslateX(0);
            }
        });
        button.setOnMousePressed(e -> button.setStyle(navActiveStyle()));
        return button;
    }

    private String navIdleStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: transparent;" +
               "-fx-text-fill: #e7f4ed;" +
               "-fx-font-size: 14px;" +
               "-fx-font-weight: bold;" +
               "-fx-background-radius: 10;" +
               "-fx-cursor: hand;";
    }

    private String navHoverStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: rgba(255, 249, 235, 0.14);" +
               "-fx-text-fill: #fff9eb;" +
               "-fx-font-size: 14px;" +
               "-fx-font-weight: bold;" +
               "-fx-border-color: " + GOLD_LIGHT + ";" +
               "-fx-border-width: 1;" +
               "-fx-border-radius: 10;" +
               "-fx-background-radius: 10;" +
               "-fx-cursor: hand;";
    }

    private String navActiveStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: rgba(255, 249, 235, 0.24);" +
               "-fx-text-fill: #ffffff;" +
               "-fx-font-size: 14px;" +
               "-fx-font-weight: bold;" +
               "-fx-border-color: " + GOLD_LIGHT + ";" +
               "-fx-border-width: 1.2;" +
               "-fx-border-radius: 10;" +
               "-fx-background-radius: 10;" +
               "-fx-cursor: hand;";
    }

    private void setActiveNav(String page) {
        if (selectedNavButton != null) {
            selectedNavButton.setStyle(navIdleStyle());
            selectedNavButton.setTranslateX(0);
        }
        Button target = navButtons.get(page);
        if (target != null) {
            selectedNavButton = target;
            selectedNavButton.setStyle(navActiveStyle());
        }
    }

    private void navigate(String page) {
        if (page.equals(currentPage)) {
            if ("Dashboard".equals(page)) {
                setActiveNav("Dashboard");
                showDashboard();
            }
            return;
        }
        navigationHistory.push(currentPage);
        openPage(page, true);
    }

    private void openPage(String page, boolean recordHistory) {
        currentPage = page;
        setActiveNav(page);
        Node centerView;

        switch (page) {
            case "Browse Products":
                centerView = new BrowseProducts().getContent();
                root.setCenter(centerView);
                break;
            case "My Cart":
                centerView = new MyCart().getContent();
                root.setCenter(centerView);
                break;
            case "My Orders":
                centerView = new MyOrders().getContent();
                root.setCenter(centerView);
                break;
            case "Payments":
                centerView = new Payments().getContent();
                root.setCenter(centerView);
                break;
            case "My Profile":
                centerView = new CustomerProfilePage().getContent();
                root.setCenter(centerView);
                break;
            case "Dashboard":
            default:
                currentPage = "Dashboard";
                showDashboard();
                break;
        }
    }

    private void showDashboard() {
        VBox content = new VBox(22);
        content.setPadding(new Insets(28, 32, 36, 32));
        content.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        Label eyebrow = new Label("MY DAIRY FARM  •  CUSTOMER PORTAL");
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

        String sessionName = AuthController.Session.getName();
        String greeting = (sessionName != null && !sessionName.isBlank())
                ? "Welcome, " + sessionName + "!"
                : "Welcome to My Dairy Farm!";

        Label title = new Label(greeting);
        title.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 29px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        Label subtitle = new Label("Fresh and pure dairy products at your doorstep.");
        subtitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_MID + ";"
        );

        syncStatusLabel = new Label("●  Syncing dashboard stats from Firestore...");
        syncStatusLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        VBox titleBox = new VBox(4, eyebrow, title, subtitle, syncStatusLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button refresh = new Button("↻  Refresh");
        applyPopButtonStyle(
                refresh,
                "linear-gradient(to right, #168065, #1f9e7e)", "#ffffff",
                "linear-gradient(to right, #10634e, #168065)", "#fff9eb",
                GOLD_LIGHT
        );
        refresh.setOnAction(e -> fetchDashboardData());

        HBox welcomeBox = new HBox(18, titleBox, headerSpacer, refresh);
        welcomeBox.setAlignment(Pos.CENTER_LEFT);
        welcomeBox.setPadding(new Insets(22, 28, 22, 28));
        welcomeBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #c8ebd9 0%, #ddf4e8 52%, #fff7e4 100%);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 18;"
        );
        welcomeBox.setEffect(softShadow());

        productsCountLabel = new Label("8");
        cartCountLabel = new Label("0");
        ordersCountLabel = new Label("0");

        HBox cards = new HBox(18);
        cards.getChildren().addAll(
                createCard("Available Products", productsCountLabel, "🥛",
                        "linear-gradient(to bottom right, #dff6ec, #c2ebd8)", "#0f5c3e"),
                createCard("My Cart", cartCountLabel, "🛒",
                        "linear-gradient(to bottom right, #e3f1fc, #c4e1f8)", "#18558c"),
                createCard("My Orders", ordersCountLabel, "📦",
                        "linear-gradient(to bottom right, #fff4d8, #f8e1a9)", "#8a5a08")
        );

        recentOrdersBox = new VBox(12);
        recentOrdersBox.setPadding(new Insets(22, 24, 24, 24));
        recentOrdersBox.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + GOLD_LIGHT + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 18;"
        );
        recentOrdersBox.setEffect(softShadow());

        Label recentTitle = new Label("Recent Orders");
        recentTitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );
        Label empty = new Label("Loading recent orders...");
        empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: #777777;");
        recentOrdersBox.getChildren().addAll(recentTitle, empty);

        Button browse = new Button("🥛   Browse Products");
        applyPopButtonStyle(
                browse,
                "linear-gradient(to right, " + GREEN_DARK + ", " + GREEN_MID + ")", "#ffffff",
                "linear-gradient(to right, #0b291d, " + GREEN_DARK + ")", "#fff9eb",
                GOLD_ACCENT
        );
        browse.setOnAction(e -> navigate("Browse Products"));

        HBox actions = new HBox(12, browse);
        actions.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(
                welcomeBox,
                cards,
                recentOrdersBox,
                actions
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: " + PAGE_BG + "; -fx-background-color: " + PAGE_BG + "; -fx-border-color: transparent;");

        root.setCenter(scrollPane);
        fetchDashboardData();
    }

    private record DashboardSnapshot(
            int productsCount,
            int cartCount,
            int ordersCount,
            List<String> recentOrderLines
    ) {}

    private void fetchDashboardData() {
        if (syncStatusLabel != null) {
            syncStatusLabel.setText("●  Syncing products, cart & orders...");
        }

        String sessionUid = AuthController.Session.getUid();

        Task<DashboardSnapshot> task = new Task<>() {
            @Override
            protected DashboardSnapshot call() {
                JSONArray productsDocs = firestoreService.listDocuments("products");
                JSONArray cartDocs = firestoreService.fetchCartItems();
                JSONArray ordersDocs = firestoreService.fetchOrders();

                int prodCount = productsDocs != null ? productsDocs.length() : 8;
                int cartCount = cartDocs != null ? cartDocs.length() : 0;

                int orderCount = 0;
                List<String> lines = new ArrayList<>();

                if (ordersDocs != null) {
                    for (int i = 0; i < ordersDocs.length(); i++) {
                        JSONObject doc = ordersDocs.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject fields = doc.optJSONObject("fields");
                        if (fields == null) continue;

                        String customerUid = FirestoreProductService.getStr(fields, "customerUid");
                        if (sessionUid != null && !sessionUid.isBlank()
                                && !customerUid.isBlank()
                                && !sessionUid.equals(customerUid)) {
                            continue;
                        }

                        orderCount++;
                        String orderId = FirestoreProductService.getStr(fields, "orderId");
                        if (orderId.isBlank()) {
                            orderId = FirestoreProductService.extractDocId(doc.optString("name", ""), "ORD");
                        }
                        String summary = FirestoreProductService.getStr(fields, "summary");
                        double total = FirestoreProductService.getNum(fields, "totalAmount");
                        String status = FirestoreProductService.getStr(fields, "orderStatus");
                        if (status.isBlank()) status = "Pending";

                        if (lines.size() < 5) {
                            lines.add(orderId + " • " + (summary.isBlank() ? "Dairy Order" : summary)
                                    + " • ₹" + String.format("%.2f", total) + " • " + status);
                        }
                    }
                }

                return new DashboardSnapshot(prodCount, cartCount, orderCount, lines);
            }
        };

        task.setOnSucceeded(ev -> {
            DashboardSnapshot snap = task.getValue();
            if (snap == null) return;

            productsCountLabel.setText(String.valueOf(snap.productsCount()));
            cartCountLabel.setText(String.valueOf(snap.cartCount()));
            ordersCountLabel.setText(String.valueOf(snap.ordersCount()));

            Label recentTitle = new Label("Recent Orders");
            recentTitle.setStyle(
                    "-fx-font-family: " + FONT_FAMILY + ";" +
                    "-fx-font-size: 20px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: " + GREEN_DARK + ";"
            );
            recentOrdersBox.getChildren().setAll(recentTitle);

            if (snap.recentOrderLines().isEmpty()) {
                Label empty = new Label("No orders available yet.");
                empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: #777777;");
                recentOrdersBox.getChildren().add(empty);
            } else {
                for (int i = 0; i < snap.recentOrderLines().size(); i++) {
                    String line = snap.recentOrderLines().get(i);
                    String[] palette = ORDER_ROW_PALETTES[i % ORDER_ROW_PALETTES.length];

                    Label row = new Label("•  " + line);
                    row.setMaxWidth(Double.MAX_VALUE);
                    row.setPadding(new Insets(11, 16, 11, 16));
                    row.setStyle(
                            "-fx-font-family: " + FONT_FAMILY + ";" +
                            "-fx-font-size: 13.5px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: " + palette[1] + ";" +
                            "-fx-background-color: " + palette[0] + ";" +
                            "-fx-border-color: " + palette[2] + ";" +
                            "-fx-border-width: 1.2;" +
                            "-fx-border-radius: 10;" +
                            "-fx-background-radius: 10;"
                    );
                    recentOrdersBox.getChildren().add(row);
                }
            }

            syncStatusLabel.setText("●  Synced with Firestore.");
        });

        task.setOnFailed(ev -> {
            if (syncStatusLabel != null) {
                syncStatusLabel.setText("●  Offline / fallback mode.");
            }
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private VBox createCard(String title, Label numberLabel, String emoji, String gradientBg, String accentColor) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(22, 24, 22, 24));
        card.setPrefWidth(240);
        String baseStyle =
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + GOLD_ACCENT + ";" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 16;" +
                "-fx-cursor: hand;";
        card.setStyle(baseStyle);
        card.setEffect(softShadow());

        Label icon = new Label(emoji);
        icon.setFont(Font.font(28));

        numberLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";"
        );

        Label name = new Label(title);
        name.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN_DARK + ";"
        );

        card.getChildren().addAll(icon, numberLabel, name);
        card.setOnMouseEntered(e -> {
            card.setTranslateY(-3);
            card.setScaleX(1.02);
            card.setScaleY(1.02);
            card.setEffect(popShadow());
        });
        card.setOnMouseExited(e -> {
            card.setTranslateY(0);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
            card.setEffect(softShadow());
        });
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private void applyPopButtonStyle(Button btn,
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
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + hoverBg + ";" +
                "-fx-text-fill: " + hoverText + ";" +
                "-fx-font-size: 13.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 11 22;" +
                "-fx-border-color: " + GREEN_DARK + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setEffect(softShadow());
        btn.setOnMouseEntered(e -> {
            if (!btn.isDisabled()) {
                btn.setStyle(hover);
                btn.setTranslateY(-2);
                btn.setScaleX(1.02);
                btn.setScaleY(1.02);
            }
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(base);
            btn.setTranslateY(0);
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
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

    public static void main(String[] args) {
        launch(args);
    }
}