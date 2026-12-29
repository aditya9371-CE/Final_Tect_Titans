package com.example.View.Customer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.View.HomePage;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class customer extends Application {

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "#f4f8f6";
    private static final String CARD_BG = "#ffffff";
    private static final String BORDER_TEAL = "#7dd3fc";
    private static final String BORDER_MINT = "#6ee7b7";
    private static final String BORDER_VIOLET = "#c4b5fd";
    private static final String GREEN_DARK = "#0f3d2e";
    private static final String GREEN_MID = "#0f766e";

    private static final String[][] ORDER_ROW_PALETTES = {
            {"#ecfdf5", "#047857", "#6ee7b7"},
            {"#eff6ff", "#1d4ed8", "#93c5fd"},
            {"#f5f3ff", "#5b21b6", "#c4b5fd"}
    };

    private static final Map<String, String> NAV_ICONS = Map.of(
            "Dashboard", "▦",
            "Browse Products", "🥛",
            "My Cart", "🛒",
            "My Orders", "📦",
            "Payments", "💳",
            "My Profile", "👤"
    );

    private static customer activeInstance;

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
    private Label welcomeTitleLabel;

    private ImageView profileImageView;
    private Label profileIconLabel;
    private Label profileNameLabel;

    private static String savedProfilePhotoUri;
    private static String savedProfileName;

    public static void setProfilePhoto(String photoUri) {
        savedProfilePhotoUri = normalizePhotoUri(photoUri);
        runOnFx(() -> {
            if (activeInstance != null) {
                activeInstance.applyProfileIdentity();
            }
        });
    }

    public static void setProfileName(String name) {
        savedProfileName = (name == null || name.isBlank()) ? null : name.trim();
        runOnFx(() -> {
            if (activeInstance != null) {
                activeInstance.applyProfileIdentity();
            }
        });
    }

    public static void syncProfile(String name, String photoUri) {
        savedProfileName = (name == null || name.isBlank()) ? savedProfileName : name.trim();
        savedProfilePhotoUri = normalizePhotoUri(photoUri);
        runOnFx(() -> {
            if (activeInstance != null) {
                activeInstance.applyProfileIdentity();
            }
        });
    }

    public static String getProfileName() {
        if (savedProfileName != null && !savedProfileName.isBlank()) {
            return savedProfileName;
        }
        String sessionName = AuthController.Session.getName();
        return (sessionName != null && !sessionName.isBlank()) ? sessionName.trim() : "Customer";
    }

    private static String normalizePhotoUri(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String s = raw.trim();
        if (s.startsWith("file:") || s.startsWith("http://") || s.startsWith("https://") || s.startsWith("jar:")) {
            return s;
        }
        File f = new File(s);
        return f.exists() ? f.toURI().toString() : s;
    }

    private static void runOnFx(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        activeInstance = this;

        root = new BorderPane();
        root.setLeft(createSidebar());
        root.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");
        openPage("Dashboard", false);

        Scene scene = new Scene(root, 1280, 800);

        stage.setTitle("My Dairy Farm — Customer");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
        applyProfileIdentity();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(16);
        sidebar.setPadding(new Insets(30, 15, 22, 15));
        sidebar.setPrefWidth(258);
        sidebar.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " + GREEN_DARK + ", #155e47);" +
                "-fx-border-color: transparent " + BORDER_MINT + " transparent transparent;" +
                "-fx-border-width: 0 1.4 0 0;"
        );

        StackPane profileAvatar = createProfileCircleAvatar();

        profileNameLabel = new Label(getProfileName());
        profileNameLabel.setWrapText(true);
        profileNameLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 16.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #ffffff;"
        );

        HBox profileHeader = new HBox(12, profileAvatar, profileNameLabel);
        profileHeader.setAlignment(Pos.CENTER_LEFT);
        profileHeader.setPadding(new Insets(10, 12, 10, 12));
        profileHeader.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.10);" +
                "-fx-border-color: " + BORDER_MINT + ";" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 14;" +
                "-fx-background-radius: 14;" +
                "-fx-cursor: hand;"
        );
        profileHeader.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                navigate("My Profile");
            }
        });

        Region divider = new Region();
        divider.setPrefHeight(1.2);
        divider.setStyle("-fx-background-color: rgba(110, 231, 183, 0.45);");

        Region topGap = new Region();
        topGap.setPrefHeight(10);

        sidebar.getChildren().addAll(profileHeader, divider, topGap);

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
                "-fx-background-color: linear-gradient(to right, #e11d48, #be123c);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #fda4af;" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;";
        String logoutHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #be123c, #9f1239);" +
                "-fx-text-fill: #fff1f2;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #ffffff;" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-cursor: hand;";
        logout.setStyle(logoutBase);
        logout.setEffect(softShadow());
        logout.setOnMouseEntered(e -> {
            logout.setStyle(logoutHover);
            logout.setTranslateY(-2);
            logout.setScaleX(1.02);
            logout.setScaleY(1.02);
        });
        logout.setOnMouseExited(e -> {
            logout.setStyle(logoutBase);
            logout.setTranslateY(0);
            logout.setScaleX(1.0);
            logout.setScaleY(1.0);
        });
        logout.setOnAction(e -> handleLogout());

        sidebar.getChildren().addAll(spacer, logout);
        setActiveNav("Dashboard");
        applyProfileIdentity();

        URL sidebarImage = getClass().getResource("/assete/sidebarImages/customer.jpeg");
        boolean imageLoaded = false;
        if (sidebarImage != null) {
            Image image = new Image(sidebarImage.toExternalForm(), false);
            if (image.isError()) {
                System.err.println("Could not load customer sidebar image: " + image.getException());
            } else {
                BackgroundImage backgroundImage = new BackgroundImage(
                        image,
                        BackgroundRepeat.NO_REPEAT,
                        BackgroundRepeat.NO_REPEAT,
                        BackgroundPosition.CENTER,
                        new BackgroundSize(100, 100, true, true, false, true)
                );
                sidebar.setBackground(new Background(
                        new BackgroundFill[] {
                                new BackgroundFill(Color.web(GREEN_DARK), CornerRadii.EMPTY, Insets.EMPTY)
                        },
                        new BackgroundImage[] { backgroundImage }
                ));
                imageLoaded = true;
            }
        } else {
            System.err.println("Customer sidebar image not found: /assete/sidebarImages/customer.jpeg");
        }
        String sidebarBackground = imageLoaded
                ? ""
                : "-fx-background-color: linear-gradient(to bottom, " + GREEN_DARK + ", #155e47);";
        sidebar.setStyle(sidebarBackground
                + "-fx-border-color: transparent " + BORDER_MINT + " transparent transparent;"
                + "-fx-border-width: 0 1.4 0 0;");
        return sidebar;
    }

    private StackPane createProfileCircleAvatar() {
        double size = 54;
        double photoDiameter = size - 6.4;
        double photoRadius = photoDiameter / 2.0;

        Circle ring = new Circle(size / 2.0);
        ring.setFill(Color.TRANSPARENT);
        ring.setStroke(Color.web("#38bdf8"));
        ring.setStrokeWidth(2.6);

        Circle innerBg = new Circle(photoRadius);
        innerBg.setFill(Color.web("#0f766e"));

        profileIconLabel = new Label("◉");
        profileIconLabel.setStyle(
                "-fx-font-size: 21px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #ffffff;"
        );

        profileImageView = new ImageView();
        profileImageView.setFitWidth(photoDiameter);
        profileImageView.setFitHeight(photoDiameter);
        profileImageView.setPreserveRatio(false);
        profileImageView.setSmooth(true);
        profileImageView.setVisible(false);

        StackPane photoClipPane = new StackPane(profileImageView);
        photoClipPane.setPrefSize(photoDiameter, photoDiameter);
        photoClipPane.setMinSize(photoDiameter, photoDiameter);
        photoClipPane.setMaxSize(photoDiameter, photoDiameter);
        photoClipPane.setClip(new Circle(photoRadius, photoRadius, photoRadius));

        Label plusBadge = new Label("+");
        plusBadge.setAlignment(Pos.CENTER);
        plusBadge.setPrefSize(17, 17);
        plusBadge.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #0284c7, #6366f1);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 999;" +
                "-fx-border-color: " + GREEN_DARK + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 999;"
        );
        StackPane.setAlignment(plusBadge, Pos.BOTTOM_RIGHT);

        StackPane avatar = new StackPane(ring, innerBg, profileIconLabel, photoClipPane, plusBadge);
        avatar.setPrefSize(size, size);
        avatar.setMinSize(size, size);
        avatar.setMaxSize(size, size);
        avatar.setStyle("-fx-cursor: hand;");
        avatar.setEffect(popShadow());

        ContextMenu menu = new ContextMenu();
        MenuItem openItem = new MenuItem("Open Profile");
        openItem.setOnAction(ev -> navigate("My Profile"));
        MenuItem uploadItem = new MenuItem("Upload Profile Photo");
        uploadItem.setOnAction(ev -> chooseProfilePhoto());
        MenuItem removeItem = new MenuItem("Remove Photo");
        removeItem.setOnAction(ev -> setProfilePhoto(null));
        menu.getItems().addAll(openItem, uploadItem, removeItem);

        avatar.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                menu.show(avatar, e.getScreenX(), e.getScreenY());
            } else {
                navigate("My Profile");
            }
            e.consume();
        });
        avatar.setOnMouseEntered(e -> {
            avatar.setScaleX(1.07);
            avatar.setScaleY(1.07);
            ring.setStroke(Color.web("#a78bfa"));
        });
        avatar.setOnMouseExited(e -> {
            avatar.setScaleX(1.0);
            avatar.setScaleY(1.0);
            ring.setStroke(Color.web("#38bdf8"));
        });

        return avatar;
    }

    private void chooseProfilePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Customer Profile Photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );
        File file = chooser.showOpenDialog(primaryStage);
        if (file != null) {
            setProfilePhoto(file.toURI().toString());
        }
    }

    private void applyProfileIdentity() {
        String name = getProfileName();
        if (profileNameLabel != null) {
            profileNameLabel.setText(name);
        }
        if (welcomeTitleLabel != null) {
            welcomeTitleLabel.setText("Welcome, " + name + "!");
        }
        if (profileImageView == null || profileIconLabel == null) {
            return;
        }
        if (savedProfilePhotoUri != null && !savedProfilePhotoUri.isBlank()) {
            String uri = savedProfilePhotoUri.startsWith("http")
                    ? savedProfilePhotoUri + (savedProfilePhotoUri.contains("?") ? "&" : "?") + "t=" + System.currentTimeMillis()
                    : savedProfilePhotoUri;
            Image img = new Image(uri, true);
            profileImageView.setImage(img);
            profileImageView.setVisible(true);
            profileIconLabel.setVisible(false);
            img.errorProperty().addListener((obs, oldV, isErr) -> {
                if (Boolean.TRUE.equals(isErr)) {
                    profileImageView.setVisible(false);
                    profileIconLabel.setVisible(true);
                }
            });
        } else {
            profileImageView.setImage(null);
            profileImageView.setVisible(false);
            profileIconLabel.setVisible(true);
        }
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
               "-fx-background-color: rgba(255, 255, 255, 0.12);" +
               "-fx-text-fill: #ffffff;" +
               "-fx-font-size: 14px;" +
               "-fx-font-weight: bold;" +
               "-fx-border-color: " + BORDER_MINT + ";" +
               "-fx-border-width: 1;" +
               "-fx-border-radius: 10;" +
               "-fx-background-radius: 10;" +
               "-fx-cursor: hand;";
    }

    private String navActiveStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: rgba(110, 231, 183, 0.22);" +
               "-fx-text-fill: #ffffff;" +
               "-fx-font-size: 14px;" +
               "-fx-font-weight: bold;" +
               "-fx-border-color: " + BORDER_MINT + ";" +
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
                "-fx-background-color: #ecfdf5;" +
                "-fx-text-fill: #047857;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 3 12;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + BORDER_MINT + ";" +
                "-fx-border-radius: 20;"
        );

        String name = getProfileName();
        String greeting = (name != null && !name.isBlank() && !"Customer".equals(name))
                ? "Welcome, " + name + "!"
                : "Welcome to My Dairy Farm!";

        welcomeTitleLabel = new Label(greeting);
        welcomeTitleLabel.setStyle(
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

        VBox titleBox = new VBox(4, eyebrow, welcomeTitleLabel, subtitle, syncStatusLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button refresh = new Button("↻  Refresh");
        applyPopButtonStyle(
                refresh,
                "linear-gradient(to right, #0284c7, #06b6d4)", "#ffffff",
                "linear-gradient(to right, #0369a1, #0891b2)", "#f0f9ff",
                BORDER_TEAL
        );
        refresh.setOnAction(e -> fetchDashboardData());

        HBox welcomeBox = new HBox(18, titleBox, headerSpacer, refresh);
        welcomeBox.setAlignment(Pos.CENTER_LEFT);
        welcomeBox.setPadding(new Insets(22, 28, 22, 28));
        welcomeBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #d1fae5 0%, #e0f2fe 55%, #ede9fe 100%);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + BORDER_TEAL + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 18;"
        );
        welcomeBox.setEffect(softShadow());

        productsCountLabel = new Label("8");
        cartCountLabel = new Label("0");
        ordersCountLabel = new Label("0");

        HBox cards = new HBox(18);
        cards.getChildren().addAll(
                createCard("Available Products", productsCountLabel, "🥛",
                        "linear-gradient(to bottom right, #ecfdf5, #d1fae5)", "#047857", "#34d399"),
                createCard("My Cart", cartCountLabel, "🛒",
                        "linear-gradient(to bottom right, #eff6ff, #dbeafe)", "#1d4ed8", "#60a5fa"),
                createCard("My Orders", ordersCountLabel, "📦",
                        "linear-gradient(to bottom right, #f5f3ff, #ede9fe)", "#5b21b6", "#a78bfa")
        );

        recentOrdersBox = new VBox(12);
        recentOrdersBox.setPadding(new Insets(22, 24, 24, 24));
        recentOrdersBox.setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + BORDER_VIOLET + ";" +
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
        empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: #64748b;");
        recentOrdersBox.getChildren().addAll(recentTitle, empty);

        Button browse = new Button("🥛   Browse Products");
        applyPopButtonStyle(
                browse,
                "linear-gradient(to right, #059669, #10b981)", "#ffffff",
                "linear-gradient(to right, #047857, #059669)", "#ecfdf5",
                BORDER_MINT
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
        applyProfileIdentity();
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
                empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: #64748b;");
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

    private VBox createCard(String title, Label numberLabel, String emoji,
                            String gradientBg, String accentColor, String borderColor) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(22, 24, 22, 24));
        card.setPrefWidth(240);
        String baseStyle =
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.5;" +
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
                "-fx-border-color: #ffffff;" +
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
                btn.setScaleX(1.03);
                btn.setScaleY(1.03);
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
        shadow.setColor(Color.rgb(15, 23, 42, 0.08));
        return shadow;
    }

    private DropShadow popShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(18);
        shadow.setOffsetY(6);
        shadow.setColor(Color.rgb(14, 116, 144, 0.24));
        return shadow;
    }

    public static void main(String[] args) {
        launch(args);
    }
}