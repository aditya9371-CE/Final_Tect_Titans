package com.example.View.Admin;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.net.URL;

public class Admin extends Application {

    private final BorderPane root = new BorderPane();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    // Theme background preserved; cards & panels use non-gold vibrant accents
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String SIDEBAR_TOP = "#113d2d";
    private static final String SIDEBAR_BOT = "#19523c";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String FOREST_DARK = "#103828";
    private static final String TEXT_DARK = "#142e22";
    private static final String TEXT_MUTED = "#4e665a";

    private static final String BORDER_MINT = "#34d399";
    private static final String BORDER_BLUE = "#60a5fa";
    private static final String BORDER_VIOLET = "#a78bfa";
    private static final String BORDER_ROSE = "#f472b6";

    private static Admin activeInstance;
    private Stage primaryStage;
    private Button selectedButton;

    private VBox productsCard;
    private VBox customersCard;
    private VBox ordersCard;
    private VBox revenueCard;
    private VBox summarySection;

    private Label totalProductsValue;
    private Label totalCustomersValue;
    private Label totalOrdersValue;
    private Label totalRevenueValue;
    private Label syncStatusLabel;
    private Label welcomeLabel;
    private VBox activityBox;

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

    public static String getProfileName() {
        if (savedProfileName != null && !savedProfileName.isBlank()) {
            return savedProfileName;
        }
        String sessionName = AuthController.Session.getName();
        return (sessionName != null && !sessionName.isBlank()) ? sessionName.trim() : "Admin";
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

        root.setLeft(createSidebar(stage));
        root.setCenter(createDashboard());
        root.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        Scene scene = new Scene(root, 1280, 800);

        stage.setTitle("My Dairy Farm — Admin Dashboard");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
        applyProfileIdentity();
    }

    private void openAdminProfilePage() {
        if (selectedButton != null) {
            selectedButton.setStyle(navIdleStyle());
            selectedButton = null;
        }
        root.setCenter(new AdminProfile().getContent());
    }

    private VBox createSidebar(Stage stage) {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(24, 16, 20, 16));
        sidebar.setPrefWidth(268);

        StackPane profileAvatar = createProfileCircleAvatar();

        profileNameLabel = new Label(getProfileName());
        profileNameLabel.setWrapText(true);
        profileNameLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16.5px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        VBox nameBox = new VBox(profileNameLabel);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(nameBox, Priority.ALWAYS);

        HBox profileHeader = new HBox(12, profileAvatar, nameBox);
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
                openAdminProfilePage();
            }
        });

        URL sidebarImage = getClass().getResource("/assete/sidebarImages/Admin (2).jpeg");
        boolean imageLoaded = false;
        if (sidebarImage != null) {
            Image image = new Image(sidebarImage.toExternalForm(), false);
            if (image.isError()) {
                System.err.println("Could not load admin sidebar image: " + image.getException());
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
                                new BackgroundFill(Color.web(SIDEBAR_TOP), CornerRadii.EMPTY, Insets.EMPTY)
                        },
                        new BackgroundImage[] { backgroundImage }
                ));
                imageLoaded = true;
            }
        } else {
            System.err.println("Admin sidebar image not found: /assete/sidebarImages/Admin (2).jpeg");
        }
        String sidebarBackground = imageLoaded
                ? ""
                : "-fx-background-color: linear-gradient(to bottom, " + SIDEBAR_TOP + ", " + SIDEBAR_BOT + ");";
        sidebar.setStyle(sidebarBackground
                + "-fx-border-color: transparent " + BORDER_MINT + " transparent transparent;"
                + "-fx-border-width: 0 1.6 0 0;"
                + "-fx-font-family: " + FONT_FAMILY + ";");

        Region divider = new Region();
        divider.setPrefHeight(1.2);
        divider.setStyle("-fx-background-color: linear-gradient(to right, rgba(52,211,153,0.7), rgba(96,165,250,0.15));");

        Label menuHeading = new Label("ADMIN MENU");
        menuHeading.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: #bae6fd; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 8 0 2 10; -fx-letter-spacing: 1px;");

        Button dashboard = createNavButton("▦", "Dashboard");
        Button products = createNavButton("📦", "Manage Products");
        Button customers = createNavButton("👥", "Manage Customers");
        Button farmers = createNavButton("🌾", "Manage Farmers");
        Button orders = createNavButton("🛒", "Manage Orders");
        Button payments = createNavButton("💳", "Manage Payments");
        Button reports = createNavButton("📊", "Reports");

        dashboard.setOnAction(e -> {
            setActive(dashboard);
            root.setCenter(createDashboard());
        });

        products.setOnAction(e -> {
            setActive(products);
            root.setCenter(new ManageProducts().getContent());
        });

        customers.setOnAction(e -> {
            setActive(customers);
            root.setCenter(new ManageCustomers().getContent());
        });

        farmers.setOnAction(e -> {
            setActive(farmers);
            root.setCenter(new ManageFarmers().getContent());
        });

        orders.setOnAction(e -> {
            setActive(orders);
            root.setCenter(new ManageOrders().getContent());
        });

        payments.setOnAction(e -> {
            setActive(payments);
            root.setCenter(new ManagePayments().getContent());
        });

        reports.setOnAction(e -> {
            setActive(reports);
            root.setCenter(new Reports().getContent());
        });

        Button logout = createNavButton("⎋", "Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setMinHeight(46);
        logout.setAlignment(Pos.CENTER_LEFT);
        logout.setPadding(new Insets(10, 16, 10, 16));
        String logoutBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #e11d48, #be123c);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #fda4af;" +
                "-fx-border-width: 1.2;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String logoutHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #be123c, #9f1239);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #ffffff;" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";

        logout.setStyle(logoutBase);
        logout.setOnMouseEntered(e -> logout.setStyle(logoutHover));
        logout.setOnMouseExited(e -> logout.setStyle(logoutBase));

        logout.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Logout");
            alert.setHeaderText("Are you sure you want to logout?");
            alert.setContentText("Click OK to logout.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    AuthController.Session.clear();
                    stage.close();
                }
            });
        });

        VBox navigationItems = new VBox(10,
                menuHeading,
                dashboard,
                products,
                customers,
                farmers,
                orders,
                payments,
                reports
        );
        navigationItems.setFillWidth(true);

        ScrollPane navigationScroll = new ScrollPane(navigationItems);
        navigationScroll.setFitToWidth(true);
        navigationScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        navigationScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        navigationScroll.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-background: transparent;" +
                "-fx-padding: 0;"
        );
        VBox.setVgrow(navigationScroll, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                profileHeader,
                divider,
                navigationScroll,
                logout
        );

        setActive(dashboard);
        applyProfileIdentity();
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
        profileIconLabel.setStyle("-fx-font-size: 21px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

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
                "-fx-text-fill: #ffffff; -fx-font-size: 11px; -fx-font-weight: bold;" +
                "-fx-background-radius: 999; -fx-border-color: " + SIDEBAR_TOP + "; -fx-border-width: 1.5; -fx-border-radius: 999;"
        );
        StackPane.setAlignment(plusBadge, Pos.BOTTOM_RIGHT);

        StackPane avatar = new StackPane(ring, innerBg, profileIconLabel, photoClipPane, plusBadge);
        avatar.setPrefSize(size, size);
        avatar.setMinSize(size, size);
        avatar.setMaxSize(size, size);
        avatar.setStyle("-fx-cursor: hand;");
        avatar.setEffect(softShadow(Color.rgb(56, 189, 248, 0.35)));

        ContextMenu menu = new ContextMenu();
        MenuItem openItem = new MenuItem("Open Profile");
        openItem.setOnAction(ev -> openAdminProfilePage());
        MenuItem uploadItem = new MenuItem("Upload Profile Photo");
        uploadItem.setOnAction(ev -> chooseProfilePhoto());
        MenuItem removeItem = new MenuItem("Remove Photo");
        removeItem.setOnAction(ev -> setProfilePhoto(null));
        menu.getItems().addAll(openItem, uploadItem, removeItem);

        avatar.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                menu.show(avatar, e.getScreenX(), e.getScreenY());
            } else {
                openAdminProfilePage();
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
        chooser.setTitle("Choose Admin Profile Photo");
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
        if (welcomeLabel != null) {
            welcomeLabel.setText("Welcome back, " + name + "! Live Firestore overview.");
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

    private String navIdleStyle() {
        return "-fx-font-family: " + FONT_FAMILY + "; -fx-background-color: transparent; -fx-text-fill: #e3f2ea; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-background-radius: 12; -fx-cursor: hand;";
    }

    private String navHoverStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: rgba(110, 231, 183, 0.16);" +
               "-fx-text-fill: #ffffff;" +
               "-fx-font-size: 14.5px;" +
               "-fx-font-weight: bold;" +
               "-fx-background-radius: 12;" +
               "-fx-border-color: " + BORDER_MINT + ";" +
               "-fx-border-radius: 12;" +
               "-fx-cursor: hand;";
    }

    private String navActiveStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";" +
               "-fx-background-color: linear-gradient(to right, rgba(16,185,129,0.42), rgba(59,130,246,0.28));" +
               "-fx-text-fill: #ffffff;" +
               "-fx-font-size: 14.5px;" +
               "-fx-font-weight: bold;" +
               "-fx-background-radius: 12;" +
               "-fx-border-color: " + BORDER_MINT + ";" +
               "-fx-border-width: 1.4;" +
               "-fx-border-radius: 12;" +
               "-fx-cursor: hand;";
    }

    private Button createNavButton(String icon, String text) {
        Button button = new Button(icon + "    " + text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinHeight(45);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 14, 10, 14));
        button.setStyle(navIdleStyle());

        button.setOnMouseEntered(e -> {
            if (button != selectedButton) {
                button.setStyle(navHoverStyle());
            }
        });
        button.setOnMouseExited(e -> {
            if (button != selectedButton) {
                button.setStyle(navIdleStyle());
            }
        });
        button.setOnMousePressed(e -> button.setStyle(navActiveStyle()));
        return button;
    }

    private void setActive(Button button) {
        if (selectedButton != null) {
            selectedButton.setStyle(navIdleStyle());
        }
        selectedButton = button;
        selectedButton.setStyle(navActiveStyle());
    }

    private ScrollPane createDashboard() {
        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 32, 36, 32));
        page.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        // 1. Hero Header (No gold)
        Label eyebrow = new Label("✦  MY DAIRY FARM  •  ADMIN CONTROL CENTER");
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #dbeafe;" +
                "-fx-text-fill: #1d4ed8;" +
                "-fx-font-size: 11.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 14;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: #93c5fd;" +
                "-fx-border-radius: 20;"
        );

        Label heading = new Label("Admin Dashboard");
        heading.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        welcomeLabel = new Label("Welcome back, " + getProfileName() + "! Live Firestore overview.");
        welcomeLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2e4d3f;");

        syncStatusLabel = new Label("●  Syncing metrics from Firestore...");
        syncStatusLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #0f766e;");

        VBox titleBox = new VBox(5, eyebrow, heading, welcomeLabel, syncStatusLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("↻   Refresh");
        String refBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #0284c7, #06b6d4);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 24;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #bae6fd;" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        String refHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #0369a1, #0891b2);" +
                "-fx-text-fill: #f0f9ff;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 24;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #ffffff;" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";
        refreshBtn.setStyle(refBase);
        refreshBtn.setEffect(softShadow(Color.rgb(2, 132, 199, 0.25)));
        refreshBtn.setOnMouseEntered(e -> refreshBtn.setStyle(refHover));
        refreshBtn.setOnMouseExited(e -> refreshBtn.setStyle(refBase));
        refreshBtn.setOnAction(e -> loadDashboardMetrics());

        HBox topHeader = new HBox(18, titleBox, spacer, refreshBtn);
        topHeader.setAlignment(Pos.CENTER_LEFT);
        topHeader.setPadding(new Insets(26, 32, 26, 32));
        topHeader.setStyle(
                "-fx-background-color: linear-gradient(to right, #d1fae5, #e0f2fe, #ede9fe);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + BORDER_BLUE + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 22;"
        );
        topHeader.setEffect(softShadow(Color.rgb(14, 116, 144, 0.14)));

        // 2. KPI Summary Cards (Mint, Sky Blue, Lavender, Rose — No gold)
        totalProductsValue = new Label("0");
        totalCustomersValue = new Label("0");
        totalOrdersValue = new Label("0");
        totalRevenueValue = new Label("₹0");

        productsCard = createCard("📦", "Total Products", totalProductsValue,
                "linear-gradient(to bottom right, #ecfdf5, #d1fae5)", "#047857", BORDER_MINT);
        customersCard = createCard("👥", "Total Customers", totalCustomersValue,
                "linear-gradient(to bottom right, #eff6ff, #dbeafe)", "#1d4ed8", BORDER_BLUE);
        ordersCard = createCard("🛒", "Total Orders", totalOrdersValue,
                "linear-gradient(to bottom right, #f5f3ff, #ede9fe)", "#5b21b6", BORDER_VIOLET);
        revenueCard = createCard("₹", "Total Revenue", totalRevenueValue,
                "linear-gradient(to bottom right, #fdf2f8, #fce7f3)", "#9d174d", BORDER_ROSE);

        HBox cards = new HBox(20, productsCard, customersCard, ordersCard, revenueCard);

        // 3. Live Firestore Summary Panel
        summarySection = new VBox(0);
        summarySection.setStyle(panelStyle(false));
        summarySection.setEffect(softShadow(Color.rgb(15, 23, 42, 0.10)));

        Label sumIcon = new Label("✦");
        sumIcon.setAlignment(Pos.CENTER);
        sumIcon.setPrefSize(42, 42);
        sumIcon.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-color: #e0f2fe;" +
                "-fx-text-fill: #0369a1;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + BORDER_BLUE + ";" +
                "-fx-border-radius: 12;"
        );

        Label activityHeading = new Label("Live Firestore Summary");
        activityHeading.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label activitySub = new Label("Real-time catalog, customer, order & payment counts");
        activitySub.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        HBox summaryHeader = new HBox(14, sumIcon, new VBox(2, activityHeading, activitySub));
        summaryHeader.setAlignment(Pos.CENTER_LEFT);
        summaryHeader.setPadding(new Insets(18, 24, 18, 24));
        summaryHeader.setStyle(
                "-fx-background-color: linear-gradient(to right, #d1fae5, #e0f2fe, #ede9fe);" +
                "-fx-background-radius: 20 20 0 0;" +
                "-fx-border-color: transparent transparent " + BORDER_BLUE + " transparent;" +
                "-fx-border-width: 0 0 1.5 0;"
        );

        activityBox = new VBox(12);
        activityBox.setPadding(new Insets(22, 24, 24, 24));
        activityBox.getChildren().add(summaryStrip("⏳", "Loading latest records...", "linear-gradient(to right, #ecfdf5, #f0fdf4)", "#047857", BORDER_MINT, false));

        summarySection.getChildren().addAll(summaryHeader, activityBox);

        page.getChildren().addAll(topHeader, cards, summarySection);

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");

        loadDashboardMetrics();
        applyProfileIdentity();
        return scrollPane;
    }

    private String panelStyle(boolean activeData) {
        return activeData
                ? "-fx-background-color: #ffffff;" +
                  "-fx-background-radius: 22;" +
                  "-fx-border-color: " + BORDER_MINT + ";" +
                  "-fx-border-width: 2.0;" +
                  "-fx-border-radius: 22;"
                : "-fx-background-color: #ffffff;" +
                  "-fx-background-radius: 22;" +
                  "-fx-border-color: " + BORDER_BLUE + ";" +
                  "-fx-border-width: 1.5;" +
                  "-fx-border-radius: 22;";
    }

    private record DashboardMetrics(
            int productsCount,
            int customersCount,
            int ordersCount,
            double revenueSum,
            int paidPaymentsCount
    ) {}

    private void loadDashboardMetrics() {
        if (syncStatusLabel != null) {
            syncStatusLabel.setText("●  Syncing metrics from Firestore...");
        }

        Task<DashboardMetrics> task = new Task<>() {
            @Override
            protected DashboardMetrics call() {
                JSONArray products = firestoreService.listDocuments("products");
                JSONArray users = firestoreService.fetchUsers();
                JSONArray orders = firestoreService.fetchOrders();
                JSONArray payments = firestoreService.fetchPayments();

                int prodCount = products != null ? products.length() : 0;

                int custCount = 0;
                if (users != null) {
                    for (int i = 0; i < users.length(); i++) {
                        JSONObject doc = users.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject f = doc.optJSONObject("fields");
                        String role = FirestoreProductService.getStr(f, "role").trim().toLowerCase();
                        if (role.isEmpty() || "customer".equals(role)) {
                            custCount++;
                        }
                    }
                }

                int ordCount = orders != null ? orders.length() : 0;

                double revenue = 0.0;
                int paidCount = 0;
                if (payments != null) {
                    for (int i = 0; i < payments.length(); i++) {
                        JSONObject doc = payments.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject f = doc.optJSONObject("fields");
                        if (f == null) continue;
                        String status = FirestoreProductService.getStr(f, "status");
                        if ("Paid".equalsIgnoreCase(status) || "Success".equalsIgnoreCase(status)) {
                            revenue += FirestoreProductService.getNum(f, "amount");
                            paidCount++;
                        }
                    }
                }

                if (revenue == 0.0 && orders != null) {
                    for (int i = 0; i < orders.length(); i++) {
                        JSONObject doc = orders.optJSONObject(i);
                        if (doc == null) continue;
                        JSONObject f = doc.optJSONObject("fields");
                        if (f == null) continue;
                        String payStatus = FirestoreProductService.getStr(f, "paymentStatus");
                        if ("Paid".equalsIgnoreCase(payStatus)) {
                            revenue += FirestoreProductService.getNum(f, "totalAmount");
                        }
                    }
                }

                return new DashboardMetrics(prodCount, custCount, ordCount, revenue, paidCount);
            }
        };

        task.setOnSucceeded(e -> {
            DashboardMetrics m = task.getValue();
            if (m == null) return;

            totalProductsValue.setText(String.format("%,d", m.productsCount()));
            totalCustomersValue.setText(String.format("%,d", m.customersCount()));
            totalOrdersValue.setText(String.format("%,d", m.ordersCount()));
            totalRevenueValue.setText("₹" + formatMoney(m.revenueSum()));

            applyCardDataEffect(productsCard, BORDER_MINT, m.productsCount() > 0);
            applyCardDataEffect(customersCard, BORDER_BLUE, m.customersCount() > 0);
            applyCardDataEffect(ordersCard, BORDER_VIOLET, m.ordersCount() > 0);
            applyCardDataEffect(revenueCard, BORDER_ROSE, m.revenueSum() > 0 || m.paidPaymentsCount() > 0);

            boolean hasAnyData = (m.productsCount() + m.customersCount() + m.ordersCount() + m.paidPaymentsCount()) > 0;
            if (summarySection != null) {
                summarySection.setStyle(panelStyle(hasAnyData));
            }

            syncStatusLabel.setText("●  Live Firestore sync complete.");

            activityBox.getChildren().setAll(
                    summaryStrip("📦", "Products in catalog: " + m.productsCount(), "linear-gradient(to right, #ecfdf5, #d1fae5)", "#047857", BORDER_MINT, m.productsCount() > 0),
                    summaryStrip("👥", "Registered customers: " + m.customersCount(), "linear-gradient(to right, #eff6ff, #dbeafe)", "#1d4ed8", BORDER_BLUE, m.customersCount() > 0),
                    summaryStrip("🛒", "Total orders placed: " + m.ordersCount(), "linear-gradient(to right, #f5f3ff, #ede9fe)", "#5b21b6", BORDER_VIOLET, m.ordersCount() > 0),
                    summaryStrip("💳", "Paid transactions: " + m.paidPaymentsCount() + " (₹" + formatMoney(m.revenueSum()) + ")", "linear-gradient(to right, #fdf2f8, #fce7f3)", "#9d174d", BORDER_ROSE, m.paidPaymentsCount() > 0 || m.revenueSum() > 0)
            );
        });

        task.setOnFailed(e -> {
            syncStatusLabel.setText("●  Could not reach Firestore (showing 0).");
            activityBox.getChildren().setAll(
                    summaryStrip("⚠", "Firestore sync failed. Check network or API rules.", "linear-gradient(to right, #fee2e2, #fef2f2)", "#991b1b", "#f87171", false)
            );
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void applyCardDataEffect(VBox card, String borderColor, boolean hasData) {
        if (card == null || card.getUserData() == null) return;
        String baseGradient = (String) card.getUserData();
        double borderWidth = hasData ? 2.2 : 1.5;

        card.setStyle(
                "-fx-background-color: " + baseGradient + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: " + borderWidth + ";" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;"
        );
        card.setEffect(softShadow(Color.web(borderColor, hasData ? 0.30 : 0.14)));
    }

    private HBox summaryStrip(String icon, String text, String bg, String accentColor, String borderColor, boolean highlight) {
        Label ic = new Label(icon);
        ic.setStyle("-fx-font-size: 16px;");

        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        Label tag = new Label(highlight ? "ACTIVE" : "LIVE");
        tag.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 10.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-padding: 3 10;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-radius: 12;"
        );

        HBox row = new HBox(12, ic, lbl, gap, tag);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(12, 16, 12, 16));
        row.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: 13;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: " + (highlight ? "1.8" : "1.2") + ";" +
                "-fx-border-radius: 13;"
        );
        return row;
    }

    private String formatMoney(double val) {
        return (val == (long) val) ? String.format("%,d", (long) val) : String.format("%,.2f", val);
    }

    private VBox createCard(String icon, String title, Label valueLabel,
                            String gradientBg, String accentColor, String borderColor) {
        Label iconLbl = new Label(icon);
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(44, 44);
        iconLbl.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-background-radius: 13;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-radius: 13;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        HBox topRow = new HBox(12, iconLbl, titleLabel);
        topRow.setAlignment(Pos.CENTER_LEFT);

        valueLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        VBox card = new VBox(14, topRow, valueLabel);
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setPrefWidth(250);
        card.setMinHeight(140);
        card.setUserData(gradientBg);

        String base =
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: " + gradientBg + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + accentColor + ";" +
                "-fx-border-width: 2.2;" +
                "-fx-border-radius: 20;" +
                "-fx-cursor: hand;";

        card.setStyle(base);
        card.setEffect(softShadow(Color.web(borderColor, 0.22)));
        card.setOnMouseEntered(e -> {
            card.setStyle(hover);
            card.setTranslateY(-3);
        });
        card.setOnMouseExited(e -> {
            card.setStyle(base);
            card.setTranslateY(0);
        });

        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private DropShadow softShadow(Color color) {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(color);
        return shadow;
    }

    public static void main(String[] args) {
        launch(args);
    }
}