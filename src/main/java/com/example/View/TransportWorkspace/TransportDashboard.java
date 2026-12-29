package com.example.View.TransportWorkspace;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.View.Farmer.AddProduct.Product;
import com.example.View.HomePage;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TransportDashboard extends Application {

    private static final String NEW_REQUESTS_HEADER =
            "1. Today's New Requests (Product Cards — Accept or Reject)";
    private static final String CLOUDINARY_CLOUD_NAME = "bxg4iebl";

    private static final String PROJECT_ID = "dairyfarm-superx";
    private static final String API_KEY = "AIzaSyAkvHX2e4cHqv4BFbrRkV5wFT-2rOECWwE";
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String SIDEBAR_TOP = "#113d2d";
    private static final String SIDEBAR_BOT = "#19523c";
    private static final String DASHBOARD_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String TEXT_DARK = "#123426";
    private static final String TEXT_MUTED = "#4d6357";

    private static final String[][] CARD_PALETTE = {
            {"linear-gradient(to bottom right, #ecfdf5, #d1fae5)", "#34d399", "#047857", "#a7f3d0"},
            {"linear-gradient(to bottom right, #eff6ff, #dbeafe)", "#60a5fa", "#1d4ed8", "#bfdbfe"},
            {"linear-gradient(to bottom right, #f5f3ff, #ede9fe)", "#a78bfa", "#6d28d9", "#ddd6fe"}
    };

    private enum ActiveSection { NEW_REQUESTS, SCHEDULED_PICKUPS }

    private record RequestCardEntry(
            String orderId, String productName, String productImage, String customerName,
            String startAddress, String destinationAddress, String summary,
            double transportAmount, double totalAmount, String status, String dateText
    ) {}

    private record PickupEntry(String id, String title, String subtitle, String status, String dateText) {}
    private record TodaySnapshot(List<RequestCardEntry> todayRequests, List<PickupEntry> todayPickups) {}
    private record ItemMeta(String name, String image) {}

    private final BorderPane root = new BorderPane();
    private final Map<String, Button> navButtons = new HashMap<>();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private Stage primaryStage;
    private Scene dashboardScene;
    private Button selectedButton;

    private ActiveSection activeSection = ActiveSection.NEW_REQUESTS;
    private TodaySnapshot latestSnapshot = new TodaySnapshot(List.of(), List.of());

    private VBox requestsBoxCard, pickupsBoxCard, panel1RequestsList, panel2PickupsList;
    private Label newRequestsCountLabel, scheduledPickupsCountLabel, syncStatusLabel;
    private Label dashboardHeadingLabel;

    private static ImageView activeProfileImageView;
    private static Label activeProfileIconLabel;
    private static Label activeProfileNameLabel;
    private static Label activeDashboardHeadingLabel;
    private static String savedProfilePhotoUri;
    private static String savedProfileName;

    public static void setProfilePhoto(String photoUri) {
        savedProfilePhotoUri = normalizePhotoUri(photoUri);
        runOnFx(TransportDashboard::applySavedProfileIdentity);
    }

    public static void setProfileName(String name) {
        savedProfileName = (name == null || name.isBlank()) ? null : name.trim();
        runOnFx(TransportDashboard::applySavedProfileIdentity);
    }

    public static String getProfileName() {
        if (savedProfileName != null && !savedProfileName.isBlank()) {
            return savedProfileName;
        }
        String sessionName = AuthController.Session.getName();
        return (sessionName != null && !sessionName.isBlank()) ? sessionName.trim() : "Transport Manager";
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
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        openDashboardAfterAuth();
    }

    public void openDashboardAfterAuth() {
        root.setLeft(createSideNav());
        root.setCenter(getDashboardPage());
        root.setStyle("-fx-background-color: " + DASHBOARD_BG + "; -fx-font-family: " + FONT_FAMILY + ";");
        if (dashboardScene == null) dashboardScene = new Scene(root);
        if (primaryStage != null) {
            primaryStage.setTitle("My Dairy Farm — Transport Manager");
            primaryStage.setScene(dashboardScene);
            primaryStage.setMaximized(true);
            primaryStage.show();
        }
        applySavedProfileIdentity();
        invalidateAndReload();
    }

    private void invalidateAndReload() {
        firestoreService.invalidateCache("orders");
        firestoreService.invalidateCache("transport_requests");
        firestoreService.invalidateCache("pickups");
        fetchTodayTransportMetrics();
    }

    private void redirectToHome() {
        try {
            new HomePage().start(primaryStage != null ? primaryStage : new Stage());
        } catch (Exception e) {
            if (primaryStage != null) primaryStage.close();
        }
    }

    private VBox createSideNav() {
        StackPane profileAvatar = createInstagramProfileAvatar();

        activeProfileNameLabel = new Label(getProfileName());
        activeProfileNameLabel.setWrapText(true);
        activeProfileNameLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 16.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #ffffff;"
        );

        VBox nameBox = new VBox(activeProfileNameLabel);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(nameBox, Priority.ALWAYS);

        HBox profileHeader = new HBox(12, profileAvatar, nameBox);
        profileHeader.setAlignment(Pos.CENTER_LEFT);
        profileHeader.setPadding(new Insets(10, 12, 10, 12));
        profileHeader.setStyle(
                "-fx-background-color: linear-gradient(to right, rgba(52, 211, 153, 0.22), rgba(96, 165, 250, 0.14));" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: #6ee7b7;" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 16;" +
                "-fx-cursor: hand;"
        );
        profileHeader.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                navigateAndSelect("Profile");
            }
        });

        Region divider = new Region();
        divider.setPrefHeight(1.2);
        divider.setStyle("-fx-background-color: linear-gradient(to right, rgba(110,231,183,0.65), rgba(147,197,253,0.15));");

        Text heading = new Text("TRANSPORT PORTAL");
        heading.setStyle("-fx-font-size: 11.5px; -fx-font-weight: bold; -fx-fill: #bae6fd;");

        Button dashboard = navButton("▦", "Dashboard");
        Button myOrders = navButton("📦", "My Orders");
        Button ordersHistory = navButton("◷", "Orders History");
        Button wallet = navButton("₹", "Wallet");
        Button profile = navButton("👤", "Profile");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logoutBtn = new Button("↪   Logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setAlignment(Pos.CENTER_LEFT);
        logoutBtn.setPadding(new Insets(11, 14, 11, 14));
        String logoutBase = "-fx-font-family: " + FONT_FAMILY + ";-fx-background-color: rgba(239,68,68,0.24);-fx-text-fill: #fee2e2;-fx-font-size: 14px;-fx-font-weight: bold;-fx-background-radius: 12px;-fx-border-color: #fca5a5;-fx-border-radius: 12px;-fx-cursor: hand;";
        String logoutHover = "-fx-font-family: " + FONT_FAMILY + ";-fx-background-color: rgba(220,38,38,0.65);-fx-text-fill: white;-fx-font-size: 14px;-fx-font-weight: bold;-fx-background-radius: 12px;-fx-border-color: #ffffff;-fx-border-radius: 12px;-fx-cursor: hand;";
        logoutBtn.setStyle(logoutBase);
        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle(logoutHover));
        logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle(logoutBase));
        logoutBtn.setOnAction(e -> {
            AuthController.Session.clear();
            redirectToHome();
        });

        VBox sideNav = new VBox(10, profileHeader, divider, heading, dashboard, myOrders, ordersHistory, wallet, profile, spacer, logoutBtn);
        sideNav.setAlignment(Pos.TOP_LEFT);
        sideNav.setPadding(new Insets(22, 16, 22, 16));
        sideNav.setPrefWidth(275);
        URL sidebarImage = getClass().getResource("/assete/sidebarImages/Transport.jpeg");
        boolean imageLoaded = false;
        if (sidebarImage != null) {
            Image image = new Image(sidebarImage.toExternalForm(), false);
            if (image.isError()) {
                System.err.println("Could not load transport sidebar image: " + image.getException());
            } else {
                BackgroundImage backgroundImage = new BackgroundImage(
                        image,
                        BackgroundRepeat.NO_REPEAT,
                        BackgroundRepeat.NO_REPEAT,
                        BackgroundPosition.CENTER,
                        new BackgroundSize(100, 100, true, true, false, true)
                );
                sideNav.setBackground(new Background(
                        new BackgroundFill[] {
                                new BackgroundFill(Color.web(SIDEBAR_TOP), CornerRadii.EMPTY, Insets.EMPTY)
                        },
                        new BackgroundImage[] { backgroundImage }
                ));
                imageLoaded = true;
            }
        } else {
            System.err.println("Transport sidebar image not found: /assete/sidebarImages/Transport.jpeg");
        }
        String sidebarBackground = imageLoaded
                ? ""
                : "-fx-background-color: linear-gradient(to bottom, " + SIDEBAR_TOP + ", " + SIDEBAR_BOT + ");";
        sideNav.setStyle(sidebarBackground
                + "-fx-border-color: transparent #34d399 transparent transparent;"
                + "-fx-border-width: 0 1.8 0 0;"
                + "-fx-font-family: " + FONT_FAMILY + ";");
        selectButton(dashboard);
        applySavedProfileIdentity();
        return sideNav;
    }

    private StackPane createInstagramProfileAvatar() {
        double size = 56;
        double photoDiameter = size - 6.8;
        double photoRadius = photoDiameter / 2.0;

        Circle ring = new Circle(size / 2.0);
        ring.setFill(Color.TRANSPARENT);
        ring.setStroke(Color.web("#38bdf8"));
        ring.setStrokeWidth(2.8);

        Circle innerBg = new Circle(photoRadius);
        innerBg.setFill(Color.web("#1c5d45"));

        activeProfileIconLabel = new Label("◉");
        activeProfileIconLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e0f2fe;");

        activeProfileImageView = new ImageView();
        activeProfileImageView.setFitWidth(photoDiameter);
        activeProfileImageView.setFitHeight(photoDiameter);
        activeProfileImageView.setPreserveRatio(false);
        activeProfileImageView.setSmooth(true);
        activeProfileImageView.setVisible(false);

        StackPane photoClipPane = new StackPane(activeProfileImageView);
        photoClipPane.setPrefSize(photoDiameter, photoDiameter);
        photoClipPane.setMinSize(photoDiameter, photoDiameter);
        photoClipPane.setMaxSize(photoDiameter, photoDiameter);
        photoClipPane.setClip(new Circle(photoRadius, photoRadius, photoRadius));

        Label plusBadge = new Label("+");
        plusBadge.setAlignment(Pos.CENTER);
        plusBadge.setPrefSize(17, 17);
        plusBadge.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #0284c7, #8b5cf6);" +
                "-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold;" +
                "-fx-background-radius: 999; -fx-border-color: #113d2d; -fx-border-width: 1.5; -fx-border-radius: 999;"
        );
        StackPane.setAlignment(plusBadge, Pos.BOTTOM_RIGHT);

        StackPane avatar = new StackPane(ring, innerBg, activeProfileIconLabel, photoClipPane, plusBadge);
        avatar.setPrefSize(size, size);
        avatar.setMinSize(size, size);
        avatar.setMaxSize(size, size);
        avatar.setStyle("-fx-cursor: hand;");
        avatar.setEffect(softShadow(Color.rgb(56, 189, 248, 0.35)));

        ContextMenu menu = new ContextMenu();
        MenuItem openItem = new MenuItem("Open Profile");
        openItem.setOnAction(ev -> navigateAndSelect("Profile"));
        MenuItem uploadItem = new MenuItem("Upload Profile Photo");
        uploadItem.setOnAction(ev -> chooseProfilePhoto());
        MenuItem removeItem = new MenuItem("Remove Photo");
        removeItem.setOnAction(ev -> setProfilePhoto(null));
        menu.getItems().addAll(openItem, uploadItem, removeItem);

        avatar.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                menu.show(avatar, e.getScreenX(), e.getScreenY());
            } else {
                navigateAndSelect("Profile");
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
        chooser.setTitle("Choose Transport Profile Photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );
        File file = chooser.showOpenDialog(primaryStage);
        if (file != null) {
            setProfilePhoto(file.toURI().toString());
        }
    }

    private static void applySavedProfileIdentity() {
        String name = getProfileName();
        if (activeProfileNameLabel != null) {
            activeProfileNameLabel.setText(name);
        }
        if (activeDashboardHeadingLabel != null) {
            activeDashboardHeadingLabel.setText("Good Morning, " + name + " 🚚");
        }
        if (activeProfileImageView == null || activeProfileIconLabel == null) {
            return;
        }
        if (savedProfilePhotoUri != null && !savedProfilePhotoUri.isBlank()) {
            Image img = new Image(savedProfilePhotoUri, true);
            activeProfileImageView.setImage(img);
            activeProfileImageView.setVisible(true);
            activeProfileIconLabel.setVisible(false);
            img.errorProperty().addListener((obs, oldV, isErr) -> {
                if (Boolean.TRUE.equals(isErr)) {
                    activeProfileImageView.setVisible(false);
                    activeProfileIconLabel.setVisible(true);
                }
            });
        } else {
            activeProfileImageView.setImage(null);
            activeProfileImageView.setVisible(false);
            activeProfileIconLabel.setVisible(true);
        }
    }

    private Button navButton(String icon, String pageName) {
        Button button = new Button(icon + "    " + pageName);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 14, 10, 14));
        button.setStyle(navIdleStyle());
        button.setOnMouseEntered(e -> {
            if (button != selectedButton) button.setStyle(navHoverStyle());
        });
        button.setOnMouseExited(e -> {
            if (button != selectedButton) button.setStyle(navIdleStyle());
        });
        button.setOnAction(e -> navigateAndSelect(pageName));
        navButtons.put(pageName, button);
        return button;
    }

    private String navIdleStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";-fx-background-color: transparent;-fx-text-fill: #e3f2ea;-fx-font-size: 14.5px;-fx-font-weight: bold;-fx-background-radius: 12px;-fx-cursor: hand;";
    }

    private String navHoverStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";-fx-background-color: rgba(110,231,183,0.16);-fx-text-fill: #ffffff;-fx-font-size: 14.5px;-fx-font-weight: bold;-fx-background-radius: 12px;-fx-border-color: rgba(147,197,253,0.45);-fx-border-radius: 12px;-fx-cursor: hand;";
    }

    private String navSelectedStyle() {
        return "-fx-font-family: " + FONT_FAMILY + ";-fx-background-color: linear-gradient(to right, rgba(16,185,129,0.42), rgba(59,130,246,0.28));-fx-text-fill: #ffffff;-fx-font-size: 14.5px;-fx-font-weight: bold;-fx-background-radius: 12px;-fx-border-color: #6ee7b7;-fx-border-width: 1.4;-fx-border-radius: 12px;-fx-cursor: hand;";
    }

    private void navigateAndSelect(String pageName) {
        navigate(pageName);
        Button btn = navButtons.get(pageName);
        if (btn != null) selectButton(btn);
    }

    private void selectButton(Button button) {
        if (selectedButton != null) {
            selectedButton.setStyle(navIdleStyle());
        }
        selectedButton = button;
        selectedButton.setStyle(navSelectedStyle());
    }

    private void navigate(String pageName) {
        switch (pageName) {
            case "Dashboard" -> root.setCenter(getDashboardPage());
            case "My Orders" -> root.setCenter(new MyOrdersPage("", () -> {
                invalidateAndReload();
                navigateAndSelect("Dashboard");
            }).getContent());
            case "Orders History" -> root.setCenter(new MyOrdersPage("", () -> {
                invalidateAndReload();
                navigateAndSelect("Dashboard");
            }, true).getContent());
            case "Wallet" -> root.setCenter(new TransportWalletPage().getContent());
            case "Profile" -> root.setCenter(new TransportProfilePage().getContent());
            default -> root.setCenter(getDashboardPage());
        }
    }

    private void openMyOrdersPage(String orderId) {
        MyOrdersPage nextPage = new MyOrdersPage(
                orderId,
                () -> {
                    invalidateAndReload();
                    navigateAndSelect("Dashboard");
                }
        );
        root.setCenter(nextPage.getContent());
        Button myOrdersBtn = navButtons.get("My Orders");
        if (myOrdersBtn != null) selectButton(myOrdersBtn);
    }

    private ScrollPane getDashboardPage() {
        Label badge = new Label("✦  MY DAIRY FARM  •  TRANSPORT DASHBOARD");
        badge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #dbeafe;-fx-text-fill: #1d4ed8;-fx-font-size: 11.5px;-fx-font-weight: bold;" +
                "-fx-padding: 4 13;-fx-background-radius: 20;-fx-border-color: #93c5fd;-fx-border-radius: 20;"
        );

        dashboardHeadingLabel = new Label("Good Morning, " + getProfileName() + " 🚚");
        dashboardHeadingLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 27px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        activeDashboardHeadingLabel = dashboardHeadingLabel;

        syncStatusLabel = new Label("●  Syncing paid requests & pickups from Firestore...");
        syncStatusLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #0f766e;");

        Button btnSchedule = colorfulButton(
                "+  Schedule Collection",
                "linear-gradient(to right, #059669, #10b981)",
                "linear-gradient(to right, #047857, #059669)",
                "#ffffff",
                "#6ee7b7"
        );
        btnSchedule.setOnAction(e -> openScheduleCollectionDialog());

        Button btnRefresh = createStyledRefreshButton();
        btnRefresh.setOnAction(e -> invalidateAndReload());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox heroBanner = new HBox(14, new VBox(5, badge, dashboardHeadingLabel, syncStatusLabel), spacer, btnSchedule, btnRefresh);
        heroBanner.setAlignment(Pos.CENTER_LEFT);
        heroBanner.setPadding(new Insets(22, 26, 22, 26));
        heroBanner.setStyle(
                "-fx-background-color: linear-gradient(to right, #d1fae5, #e0f2fe, #ede9fe);" +
                "-fx-background-radius: 20px;-fx-border-color: #7dd3fc;-fx-border-width: 1.6px;-fx-border-radius: 20px;"
        );
        heroBanner.setEffect(softShadow(Color.rgb(14, 116, 144, 0.12)));

        newRequestsCountLabel = new Label("0");
        scheduledPickupsCountLabel = new Label("0");

        requestsBoxCard = createBigBox("📥  New Requests", newRequestsCountLabel, CARD_PALETTE[0]);
        requestsBoxCard.setOnMouseClicked(e -> { activeSection = ActiveSection.NEW_REQUESTS; updateBoxSelectionStyles(); renderTodayLists(); });

        pickupsBoxCard = createBigBox("🥛  Scheduled Pickups", scheduledPickupsCountLabel, CARD_PALETTE[1]);
        pickupsBoxCard.setOnMouseClicked(e -> { activeSection = ActiveSection.SCHEDULED_PICKUPS; updateBoxSelectionStyles(); renderTodayLists(); });

        HBox boxesRow = new HBox(20, requestsBoxCard, pickupsBoxCard);
        HBox.setHgrow(requestsBoxCard, Priority.ALWAYS);
        HBox.setHgrow(pickupsBoxCard, Priority.ALWAYS);

        panel1RequestsList = createDetailPanel(NEW_REQUESTS_HEADER, CARD_PALETTE[1]);
        panel2PickupsList = createDetailPanel("2. Today's Scheduled Pickups (Firestore)", CARD_PALETTE[2]);

        VBox content = new VBox(20, heroBanner, boxesRow, panel1RequestsList, panel2PickupsList);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: " + DASHBOARD_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        updateBoxSelectionStyles();
        invalidateAndReload();
        return scroll;
    }

    private Button createStyledRefreshButton() {
        return colorfulButton(
                "↻  Refresh",
                "linear-gradient(to right, #0284c7, #06b6d4)",
                "linear-gradient(to right, #0369a1, #0891b2)",
                "#ffffff",
                "#67e8f9"
        );
    }

    private Button colorfulButton(String text, String baseBg, String hoverBg, String fg, String borderColor) {
        Button btn = new Button(text);
        btn.setMinHeight(40);
        btn.setPadding(new Insets(10, 18, 10, 18));
        String baseStyle =
                "-fx-font-family: " + FONT_FAMILY + ";-fx-background-color: " + baseBg + ";-fx-text-fill: " + fg + ";" +
                "-fx-border-color: " + borderColor + ";-fx-border-width: 1.2px;-fx-border-radius: 11px;-fx-background-radius: 11px;" +
                "-fx-font-size: 13px;-fx-font-weight: bold;-fx-cursor: hand;";
        String hoverStyle =
                "-fx-font-family: " + FONT_FAMILY + ";-fx-background-color: " + hoverBg + ";-fx-text-fill: " + fg + ";" +
                "-fx-border-color: #ffffff;-fx-border-width: 1.4px;-fx-border-radius: 11px;-fx-background-radius: 11px;" +
                "-fx-font-size: 13px;-fx-font-weight: bold;-fx-cursor: hand;";
        btn.setStyle(baseStyle);
        btn.setEffect(softShadow(Color.rgb(15, 23, 42, 0.14)));
        btn.setOnMouseEntered(e -> { btn.setStyle(hoverStyle); btn.setScaleX(1.03); btn.setScaleY(1.03); });
        btn.setOnMouseExited(e -> { btn.setStyle(baseStyle); btn.setScaleX(1.0); btn.setScaleY(1.0); });
        return btn;
    }

    private VBox createBigBox(String titleText, Label countLabel, String[] palette) {
        Label title = new Label(titleText);
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
        countLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: " + palette[2] + ";");
        Label hint = new Label("Click to view active list");
        hint.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");
        VBox box = new VBox(10, title, countLabel, hint);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(24));
        box.setMinHeight(140);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setUserData(palette);
        box.setEffect(softShadow(Color.rgb(15, 23, 42, 0.08)));

        box.setOnMouseEntered(e -> box.setTranslateY(-2.5));
        box.setOnMouseExited(e -> box.setTranslateY(0));
        return box;
    }

    private void updateBoxSelectionStyles() {
        String[] reqPalette = (String[]) requestsBoxCard.getUserData();
        String[] pkpPalette = (String[]) pickupsBoxCard.getUserData();

        boolean reqSelected = activeSection == ActiveSection.NEW_REQUESTS;
        boolean pkpSelected = activeSection == ActiveSection.SCHEDULED_PICKUPS;

        requestsBoxCard.setStyle(
                "-fx-background-color: " + reqPalette[0] + ";-fx-background-radius: 18px;" +
                "-fx-border-color: " + (reqSelected ? reqPalette[2] : reqPalette[1]) + ";" +
                "-fx-border-width: " + (reqSelected ? "2.6px" : "1.5px") + ";" +
                "-fx-border-radius: 18px;-fx-cursor: hand;"
        );
        pickupsBoxCard.setStyle(
                "-fx-background-color: " + pkpPalette[0] + ";-fx-background-radius: 18px;" +
                "-fx-border-color: " + (pkpSelected ? pkpPalette[2] : pkpPalette[1]) + ";" +
                "-fx-border-width: " + (pkpSelected ? "2.6px" : "1.5px") + ";" +
                "-fx-border-radius: 18px;-fx-cursor: hand;"
        );
    }

    private VBox createDetailPanel(String headerText, String[] palette) {
        Label header = new Label(headerText);
        header.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + palette[2] + ";");
        VBox box = new VBox(12, header);
        box.setPadding(new Insets(18));
        box.setMinHeight(140);
        box.setUserData(palette);
        box.setStyle(
                "-fx-background-color: " + palette[0] + ";" +
                "-fx-border-color: " + palette[1] + ";-fx-border-width: 1.6px;-fx-border-radius: 18px;-fx-background-radius: 18px;"
        );
        box.setEffect(softShadow(Color.rgb(15, 23, 42, 0.08)));
        return box;
    }

    private DropShadow softShadow(Color color) {
        DropShadow s = new DropShadow();
        s.setRadius(12);
        s.setOffsetY(4);
        s.setColor(color);
        return s;
    }

    private void openScheduleCollectionDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Schedule Milk Collection");
        dialog.setHeaderText("Store new pickup dynamically into Firestore (pickups)");
        ButtonType saveBtnType = new ButtonType("Save to Firestore", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        TextField farmerField = new TextField();
        farmerField.setPromptText("Farmer / Village Name");
        TextField slotField = new TextField("Morning");
        TextField litresField = new TextField();
        litresField.setPromptText("Litres (e.g. 120)");
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Scheduled", "In Transit", "Collected");
        statusBox.setValue("Scheduled");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Farmer Name:"), 0, 0); grid.add(farmerField, 1, 0);
        grid.add(new Label("Route Slot:"), 0, 1); grid.add(slotField, 1, 1);
        grid.add(new Label("Litres:"), 0, 2); grid.add(litresField, 1, 2);
        grid.add(new Label("Status:"), 0, 3); grid.add(statusBox, 1, 3);
        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(res -> {
            if (res != saveBtnType) return;
            String farmer = farmerField.getText().trim();
            String slot = slotField.getText().trim();
            String litresRaw = litresField.getText().trim();
            if (farmer.isEmpty() || litresRaw.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please enter farmer name and litres.").showAndWait();
                return;
            }
            double litres;
            try { litres = Double.parseDouble(litresRaw); } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.WARNING, "Please enter a valid numeric litres value.").showAndWait();
                return;
            }
            syncStatusLabel.setText("●  Saving pickup to Firestore...");
            Task<Boolean> pushTask = new Task<>() {
                @Override protected Boolean call() {
                    return firestoreService.upsertPickup("PKP-" + System.currentTimeMillis(), farmer, slot, litres, statusBox.getValue(), AuthController.Session.getUid());
                }
            };
            pushTask.setOnSucceeded(ev -> { if (Boolean.TRUE.equals(pushTask.getValue())) invalidateAndReload(); });
            Thread t = new Thread(pushTask); t.setDaemon(true); t.start();
        });
    }

    private boolean isPaidStatus(String raw) {
        if (raw == null) return false;
        String s = raw.trim().toLowerCase();
        return "paid".equals(s) || "captured".equals(s) || "success".equals(s) || "completed".equals(s);
    }

    private void fetchTodayTransportMetrics() {
        if (syncStatusLabel != null) syncStatusLabel.setText("●  Syncing paid orders & pickups from Firestore...");
        Task<TodaySnapshot> task = new Task<>() {
            @Override protected TodaySnapshot call() {
                LocalDate today = LocalDate.now(ZoneId.systemDefault());
                String currentUid = AuthController.Session.getUid();
                JSONArray orders = firestoreService.fetchAllOrders(true);
                JSONArray transportRequests = firestoreService.fetchTransportRequests();
                JSONArray pickups = firestoreService.fetchPickups();
                Map<String, String> imgLookup = buildProductImageLookup();

                Map<String, JSONObject> orderFieldsById = new HashMap<>();
                if (orders != null) {
                    for (int i = 0; i < orders.length(); i++) {
                        JSONObject doc = orders.optJSONObject(i);
                        JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
                        if (f == null) continue;
                        String oid = firstNonBlank(FirestoreProductService.getStr(f, "orderId"), FirestoreProductService.extractDocId(doc.optString("name", ""), "ORD-" + i));
                        orderFieldsById.put(oid, f);
                    }
                }

                List<RequestCardEntry> todayRequests = new ArrayList<>();
                Set<String> seenOrderIds = new HashSet<>();
                Set<String> closedOrderIds = new HashSet<>();

                if (transportRequests != null) {
                    for (int i = 0; i < transportRequests.length(); i++) {
                        JSONObject doc = transportRequests.optJSONObject(i);
                        JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
                        if (f == null) continue;
                        String orderId = firstNonBlank(FirestoreProductService.getStr(f, "orderId"), FirestoreProductService.extractDocId(doc.optString("name", ""), "TR-" + i));
                        String status = firstNonBlank(FirestoreProductService.getStr(f, "status"), "NEW");
                        String upper = status.toUpperCase();
                        if ("DELIVERED".equals(upper) || "CANCELLED".equals(upper) || "ACCEPTED".equals(upper) || "ESCALATED".equals(upper)) {
                            closedOrderIds.add(orderId);
                            continue;
                        }
                        if (currentUid != null && !currentUid.isBlank() && csvContains(FirestoreProductService.getStr(f, "rejectedByCsv"), currentUid)) continue;

                        JSONObject ord = orderFieldsById.get(orderId);
                        String payStatus = firstNonBlank(
                                FirestoreProductService.getStr(f, "paymentStatus"),
                                ord != null ? FirestoreProductService.getStr(ord, "paymentStatus") : ""
                        );
                        String paidAt = firstNonBlank(
                                FirestoreProductService.getStr(f, "paidAt"),
                                ord != null ? FirestoreProductService.getStr(ord, "paidAt") : ""
                        );
                        if (!isPaidStatus(payStatus) && paidAt.isBlank()) continue;

                        String dateRaw = firstNonBlank(
                                FirestoreProductService.getStr(f, "date"),
                                paidAt,
                                FirestoreProductService.getStr(f, "createdAt"),
                                FirestoreProductService.getStr(f, "updatedAt")
                        );
                        if (!dateRaw.isBlank() && !isSameDayAsToday(dateRaw, today)) continue;
                        if (!seenOrderIds.add(orderId)) continue;

                        ItemMeta meta = extractFirstItemMeta(ord, imgLookup);
                        double totalAmt = ord != null ? FirestoreProductService.getNum(ord, "totalAmount") : 0.0;
                        double trAmt = FirestoreProductService.getNum(f, "transportAmount");
                        if (trAmt <= 0.0 && totalAmt > 0.0) {
                            trAmt = Math.round((totalAmt - (totalAmt / 1.20)) * 100.0) / 100.0;
                        }

                        todayRequests.add(new RequestCardEntry(
                                orderId, meta.name(), meta.image(),
                                ord != null ? firstNonBlank(FirestoreProductService.getStr(ord, "customerName"), "Customer") : "Customer",
                                resolveStartAddress(f, ord), resolveDestinationAddress(f, ord),
                                ord != null ? firstNonBlank(FirestoreProductService.getStr(ord, "summary"), meta.name()) : meta.name(),
                                trAmt, totalAmt,
                                "PAID • " + status, dateRaw.isBlank() ? today.toString() : dateRaw
                        ));
                    }
                }

                if (orders != null) {
                    for (Map.Entry<String, JSONObject> e : orderFieldsById.entrySet()) {
                        String orderId = e.getKey();
                        JSONObject f = e.getValue();
                        if (closedOrderIds.contains(orderId) || !seenOrderIds.add(orderId)) continue;

                        String lp = FirestoreProductService.getStr(f, "paymentStatus");
                        if (!isPaidStatus(lp)) continue;

                        String lo = firstNonBlank(FirestoreProductService.getStr(f, "orderStatus"), FirestoreProductService.getStr(f, "status")).toLowerCase();
                        if (lo.contains("deliver") || lo.contains("cancel") || lo.contains("complet") || lo.contains("assign") || lo.contains("schedule")) continue;

                        String dateRaw = firstNonBlank(FirestoreProductService.getStr(f, "date"), FirestoreProductService.getStr(f, "paidAt"), FirestoreProductService.getStr(f, "confirmedAt"), FirestoreProductService.getStr(f, "createdAt"), FirestoreProductService.getStr(f, "orderDate"), FirestoreProductService.getStr(f, "updatedAt"));
                        if (!dateRaw.isBlank() && !isSameDayAsToday(dateRaw, today)) continue;

                        ItemMeta meta = extractFirstItemMeta(f, imgLookup);
                        double totalAmt = FirestoreProductService.getNum(f, "totalAmount");
                        double trAmt = FirestoreProductService.getNum(f, "transportAmount");
                        if (trAmt <= 0.0 && totalAmt > 0.0) {
                            trAmt = Math.round((totalAmt - (totalAmt / 1.20)) * 100.0) / 100.0;
                        }

                        todayRequests.add(new RequestCardEntry(
                                orderId, meta.name(), meta.image(),
                                firstNonBlank(FirestoreProductService.getStr(f, "customerName"), "Customer"),
                                resolveStartAddress(null, f), resolveDestinationAddress(null, f),
                                firstNonBlank(FirestoreProductService.getStr(f, "summary"), meta.name()),
                                trAmt, totalAmt,
                                "PAID • NEW REQUEST", dateRaw.isBlank() ? today.toString() : dateRaw
                        ));
                    }
                }

                List<PickupEntry> todayPickups = new ArrayList<>();
                if (pickups != null) {
                    for (int i = 0; i < pickups.length(); i++) {
                        JSONObject doc = pickups.optJSONObject(i);
                        JSONObject f = doc != null ? doc.optJSONObject("fields") : null;
                        if (f == null) continue;
                        String dateRaw = firstNonBlank(FirestoreProductService.getStr(f, "scheduledDate"), FirestoreProductService.getStr(f, "date"), FirestoreProductService.getStr(f, "createdAt"), FirestoreProductService.getStr(f, "updatedAt"));
                        if (!dateRaw.isBlank() && !isSameDayAsToday(dateRaw, today)) continue;
                        String id = firstNonBlank(FirestoreProductService.getStr(f, "pickupId"), FirestoreProductService.extractDocId(doc.optString("name", ""), "PKP-" + i));
                        String farmer = firstNonBlank(FirestoreProductService.getStr(f, "farmerName"), "Farmer / Village");
                        String slot = firstNonBlank(FirestoreProductService.getStr(f, "routeSlot"), "Morning");
                        todayPickups.add(new PickupEntry(id, farmer + " (" + slot + ")", String.format("%.0f L", FirestoreProductService.getNum(f, "litres")), firstNonBlank(FirestoreProductService.getStr(f, "status"), "Scheduled"), today.toString()));
                    }
                }
                return new TodaySnapshot(todayRequests, todayPickups);
            }
        };

        task.setOnSucceeded(ev -> {
            TodaySnapshot snap = task.getValue();
            if (snap == null) return;
            latestSnapshot = snap;
            newRequestsCountLabel.setText(String.valueOf(snap.todayRequests().size()));
            scheduledPickupsCountLabel.setText(String.valueOf(snap.todayPickups().size()));
            renderTodayLists();
            syncStatusLabel.setText("●  Synced " + snap.todayRequests().size() + " paid requests.");
        });
        Thread worker = new Thread(task); worker.setDaemon(true); worker.start();
    }

    private Map<String, String> buildProductImageLookup() {
        Map<String, String> map = new HashMap<>();
        try {
            for (Product p : firestoreService.fetchAllProducts()) {
                if (p.getName() != null && p.getImagePath() != null && !p.getImagePath().isBlank()) {
                    map.put(p.getName().trim().toLowerCase(), p.getImagePath().trim());
                }
            }
        } catch (Exception ignored) {}
        return map;
    }

    private String resolveStartAddress(JSONObject tr, JSONObject ord) {
        return firstNonBlank(FirestoreProductService.getStr(tr, "pickupAddress"), FirestoreProductService.getStr(tr, "startAddress"), FirestoreProductService.getStr(ord, "pickupAddress"), FirestoreProductService.getStr(ord, "sourceAddress"), FirestoreProductService.getStr(ord, "farmerAddress"), "Farmer Address Not Set");
    }

    private String resolveDestinationAddress(JSONObject tr, JSONObject ord) {
        return firstNonBlank(FirestoreProductService.getStr(tr, "destinationAddress"), FirestoreProductService.getStr(tr, "customerAddress"), FirestoreProductService.getStr(ord, "deliveryAddress"), FirestoreProductService.getStr(ord, "customerAddress"), FirestoreProductService.getStr(ord, "address"), "Customer Address Not Set");
    }

    private ItemMeta extractFirstItemMeta(JSONObject ord, Map<String, String> lookup) {
        if (ord == null) return new ItemMeta("Dairy Product", "");
        JSONObject itemsField = ord.optJSONObject("items");
        JSONArray values = (itemsField != null && itemsField.optJSONObject("arrayValue") != null) ? itemsField.optJSONObject("arrayValue").optJSONArray("values") : null;
        String name = firstNonBlank(FirestoreProductService.getStr(ord, "summary"), "Dairy Product");
        String img = "";
        if (values != null && values.length() > 0) {
            JSONObject mapVal = values.optJSONObject(0);
            JSONObject f = (mapVal != null && mapVal.optJSONObject("mapValue") != null) ? mapVal.optJSONObject("mapValue").optJSONObject("fields") : null;
            if (f != null) {
                name = firstNonBlank(FirestoreProductService.getStr(f, "name"), name);
                img = firstNonBlank(FirestoreProductService.getStr(f, "imageUrl"), FirestoreProductService.getStr(f, "imagePath"), FirestoreProductService.getStr(f, "photoPublicId"));
            }
        }
        if (img.isBlank() && lookup != null) img = lookup.getOrDefault(name.trim().toLowerCase(), "");
        return new ItemMeta(name, img);
    }

    private void renderTodayLists() {
        renderRequestCardsPanel(panel1RequestsList, latestSnapshot.todayRequests(), activeSection == ActiveSection.NEW_REQUESTS);
        populatePickupsPanel(panel2PickupsList, latestSnapshot.todayPickups(), activeSection == ActiveSection.SCHEDULED_PICKUPS);
    }

    private void renderRequestCardsPanel(VBox panel, List<RequestCardEntry> items, boolean highlighted) {
        String[] palette = (String[]) panel.getUserData();
        Label header = new Label(NEW_REQUESTS_HEADER + (highlighted ? "  •  Selected" : ""));
        header.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 17px;-fx-font-weight: bold;-fx-text-fill: " + palette[2] + ";");
        panel.getChildren().setAll(header);
        panel.setStyle(
                "-fx-background-color: " + palette[0] + ";" +
                "-fx-border-color: " + (highlighted ? palette[2] : palette[1]) + ";" +
                "-fx-border-width: " + (highlighted ? "2.4px" : "1.6px") + ";" +
                "-fx-border-radius: 18px;-fx-background-radius: 18px;"
        );
        if (items == null || items.isEmpty()) {
            Label empty = new Label("No new transport requests for today.");
            empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            panel.getChildren().add(empty);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            panel.getChildren().add(createProductRequestCard(items.get(i), i));
        }
    }

    private HBox createProductRequestCard(RequestCardEntry entry, int index) {
        String[] theme = CARD_PALETTE[index % CARD_PALETTE.length];

        StackPane photoBox = createProductPhotoBox(entry.productName(), entry.productImage(), theme);
        Label title = new Label(entry.productName());
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16.5px; -fx-font-weight: bold; -fx-text-fill: " + theme[2] + ";");
        Label chip = new Label(entry.status());
        chip.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-background-color: " + theme[3] + ";-fx-text-fill: " + theme[2] + ";-fx-font-size: 11px;-fx-font-weight: bold;-fx-padding: 4 11;-fx-background-radius: 999px;-fx-border-color: " + theme[1] + ";-fx-border-radius: 999px;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        HBox titleRow = new HBox(10, title, sp, chip); titleRow.setAlignment(Pos.CENTER_LEFT);

        Button acceptBtn = colorfulButton(
                "✓  Accept",
                "linear-gradient(to right, #059669, #10b981)",
                "linear-gradient(to right, #047857, #059669)",
                "#ffffff",
                "#6ee7b7"
        );
        acceptBtn.setOnAction(e -> { e.consume(); handleAcceptRequest(entry, acceptBtn); });

        Button rejectBtn = colorfulButton(
                "✕  Reject",
                "linear-gradient(to right, #ef4444, #dc2626)",
                "linear-gradient(to right, #dc2626, #b91c1c)",
                "#ffffff",
                "#fca5a5"
        );
        rejectBtn.setOnAction(e -> { e.consume(); handleRejectRequest(entry.orderId(), rejectBtn); });

        Label lOrder = new Label("Order ID: " + entry.orderId() + "  •  Customer: " + entry.customerName());
        Label lFrom = new Label("From (Start): " + entry.startAddress());
        Label lTo = new Label("To (User Address): " + entry.destinationAddress());
        Label lItems = new Label("Items: " + entry.summary());
        Label lFee = new Label("Transport Fee (20%): ₹" + String.format("%.2f", entry.transportAmount()) + (entry.totalAmount() > 0 ? "  |  Total: ₹" + String.format("%.2f", entry.totalAmount()) : ""));
        for (Label lbl : List.of(lOrder, lFrom, lTo, lItems, lFee)) {
            lbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        }

        VBox col = new VBox(5, titleRow, lOrder, lFrom, lTo, lItems, lFee, new HBox(10, acceptBtn, rejectBtn));
        HBox.setHgrow(col, Priority.ALWAYS);

        HBox card = new HBox(16, photoBox, col);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14));
        String base = "-fx-background-color: #ffffff;-fx-border-color: " + theme[1] + ";-fx-border-width: 1.6px;-fx-border-radius: 14px;-fx-background-radius: 14px;";
        String hover = "-fx-background-color: " + theme[0] + ";-fx-border-color: " + theme[2] + ";-fx-border-width: 2.0px;-fx-border-radius: 14px;-fx-background-radius: 14px;";
        card.setStyle(base);
        card.setEffect(softShadow(Color.rgb(15, 23, 42, 0.08)));
        card.setOnMouseEntered(e -> { card.setStyle(hover); card.setTranslateY(-2); });
        card.setOnMouseExited(e -> { card.setStyle(base); card.setTranslateY(0); });
        return card;
    }

    private String resolveImageUrl(String ref) {
        if (ref == null || ref.isBlank()) return "";
        String t = ref.trim();
        if (t.startsWith("http://") || t.startsWith("https://") || t.startsWith("file:")) return t;
        File local = new File(t);
        if (local.exists() && local.isFile()) return local.toURI().toString();
        String id = t.replaceAll("^/+", "");
        if (!id.contains(".")) id += ".jpg";
        return "https://res.cloudinary.com/" + CLOUDINARY_CLOUD_NAME + "/image/upload/" + id;
    }

    private StackPane createProductPhotoBox(String name, String ref, String[] theme) {
        StackPane box = new StackPane();
        box.setPrefSize(108, 108);
        box.setStyle("-fx-background-color: " + theme[3] + ";-fx-background-radius: 12px;-fx-border-color: " + theme[1] + ";-fx-border-width: 1.4px;-fx-border-radius: 12px;");
        Label fallback = new Label(buildInitials(name));
        fallback.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + theme[2] + ";");
        box.getChildren().add(fallback);
        String url = resolveImageUrl(ref);
        if (!url.isBlank()) {
            try {
                Image img = new Image(url, 104, 104, true, true, true);
                ImageView iv = new ImageView(img);
                iv.setFitWidth(104); iv.setFitHeight(104); iv.setPreserveRatio(true);
                img.errorProperty().addListener((o, ov, err) -> { if (Boolean.TRUE.equals(err)) box.getChildren().setAll(fallback); });
                box.getChildren().setAll(iv);
            } catch (Exception ignored) {}
        }
        return box;
    }

    private void handleAcceptRequest(RequestCardEntry entry, Button btn) {
        btn.setDisable(true);
        String orderId = entry.orderId();
        String driverUid = AuthController.Session.getUid() == null ? "" : AuthController.Session.getUid();
        String driverName = getProfileName();

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                boolean ok = firestoreService.confirmTransportRequestToPickup(orderId);
                String now = Instant.now().toString();

                patchDoc("orders", orderId, new JSONObject()
                        .put("transportDecision", new JSONObject().put("stringValue", "ACCEPTED"))
                        .put("farmerDecision", new JSONObject().put("stringValue", "PENDING"))
                        .put("orderStatus", new JSONObject().put("stringValue", "WAITING_FARMER_APPROVAL"))
                        .put("assignedDriverUid", new JSONObject().put("stringValue", driverUid))
                        .put("assignedDriverName", new JSONObject().put("stringValue", driverName))
                        .put("transportAcceptedAt", new JSONObject().put("stringValue", now)));

                patchDoc("transport_requests", "TR-REQ-" + orderId, new JSONObject()
                        .put("status", new JSONObject().put("stringValue", "ACCEPTED"))
                        .put("transportDecision", new JSONObject().put("stringValue", "ACCEPTED"))
                        .put("driverUid", new JSONObject().put("stringValue", driverUid))
                        .put("driverName", new JSONObject().put("stringValue", driverName))
                        .put("acceptedAt", new JSONObject().put("stringValue", now)));

                patchDoc("transport_schedules", "SCH-" + orderId, new JSONObject()
                        .put("scheduleId", new JSONObject().put("stringValue", "SCH-" + orderId))
                        .put("orderId", new JSONObject().put("stringValue", orderId))
                        .put("productName", new JSONObject().put("stringValue", entry.productName()))
                        .put("customerName", new JSONObject().put("stringValue", entry.customerName()))
                        .put("farmerAddress", new JSONObject().put("stringValue", entry.startAddress()))
                        .put("customerAddress", new JSONObject().put("stringValue", entry.destinationAddress()))
                        .put("transportAmount", new JSONObject().put("doubleValue", entry.transportAmount()))
                        .put("status", new JSONObject().put("stringValue", "SCHEDULED_PICKUP"))
                        .put("assignedDriverUid", new JSONObject().put("stringValue", driverUid))
                        .put("scheduledAt", new JSONObject().put("stringValue", now)));

                patchDoc("notifications", "NOTIF-FARMER-APPROVAL-" + orderId, new JSONObject()
                        .put("targetRole", new JSONObject().put("stringValue", "FARMER"))
                        .put("orderId", new JSONObject().put("stringValue", orderId))
                        .put("type", new JSONObject().put("stringValue", "ORDER_READY_FOR_FARMER"))
                        .put("decision", new JSONObject().put("stringValue", "PENDING"))
                        .put("message", new JSONObject().put("stringValue",
                                "Transport (" + driverName + ") accepted " + orderId + ". Accept or Reject."))
                        .put("read", new JSONObject().put("booleanValue", false))
                        .put("createdAt", new JSONObject().put("stringValue", now)));

                return ok;
            }
        };

        task.setOnSucceeded(ev -> {
            if (Boolean.TRUE.equals(task.getValue())) {
                openMyOrdersPage(orderId);
            } else {
                btn.setDisable(false);
            }
        });
        task.setOnFailed(ev -> btn.setDisable(false));
        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private void handleRejectRequest(String orderId, Button btn) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reject Transport Request");
        dialog.setHeaderText("Reject order " + orderId + " and forward it to the next transport manager?");
        dialog.setContentText("Enter a reason for forwarding this request (optional):");
        dialog.showAndWait().ifPresent(reason -> {
            btn.setDisable(true);
            Task<Boolean> task = new Task<>() {
                @Override
                protected Boolean call() throws Exception {
                    boolean ok = firestoreService.rejectTransportRequestToNextManager(orderId, reason);
                    patchDoc("orders", orderId, new JSONObject()
                            .put("transportDecision", new JSONObject().put("stringValue", "REJECTED"))
                            .put("orderStatus", new JSONObject().put("stringValue", "WAITING_TRANSPORT"))
                            .put("updatedAt", new JSONObject().put("stringValue", Instant.now().toString())));
                    return ok;
                }
            };
            task.setOnSucceeded(ev -> {
                if (Boolean.TRUE.equals(task.getValue())) {
                    new Alert(Alert.AlertType.INFORMATION,
                            "Order " + orderId + " was rejected and forwarded to the next transport manager.")
                            .showAndWait();
                    invalidateAndReload();
                } else {
                    btn.setDisable(false);
                    new Alert(Alert.AlertType.ERROR,
                            "We couldn't forward order " + orderId
                                    + ". Please check your connection and permissions, then try again.")
                            .showAndWait();
                }
            });
            task.setOnFailed(ev -> {
                btn.setDisable(false);
                Throwable error = task.getException();
                System.err.println("Could not forward order " + orderId + " to the next transport manager.");
                if (error != null) {
                    error.printStackTrace();
                }
                new Alert(Alert.AlertType.ERROR,
                        "We couldn't forward order " + orderId
                                + ". Please check your connection and try again.")
                        .showAndWait();
            });
            Thread t = new Thread(task);
            t.setDaemon(true);
            t.start();
        });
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

    private void populatePickupsPanel(VBox panel, List<PickupEntry> items, boolean highlighted) {
        String[] palette = (String[]) panel.getUserData();
        Label header = new Label("2. Today's Scheduled Pickups (Firestore)" + (highlighted ? "  •  Selected" : ""));
        header.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 17px;-fx-font-weight: bold;-fx-text-fill: " + palette[2] + ";");
        panel.getChildren().setAll(header);
        panel.setStyle(
                "-fx-background-color: " + palette[0] + ";" +
                "-fx-border-color: " + (highlighted ? palette[2] : palette[1]) + ";" +
                "-fx-border-width: " + (highlighted ? "2.4px" : "1.6px") + ";" +
                "-fx-border-radius: 18px;-fx-background-radius: 18px;"
        );
        if (items == null || items.isEmpty()) {
            Label empty = new Label("No scheduled pickups for today in Firestore.");
            empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            panel.getChildren().add(empty);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            PickupEntry entry = items.get(i);
            String[] theme = CARD_PALETTE[i % CARD_PALETTE.length];
            Label tLbl = new Label(entry.title());
            tLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + theme[2] + ";");
            Label sLbl = new Label(entry.subtitle() + "  |  " + entry.dateText());
            sLbl.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");
            VBox info = new VBox(2, tLbl, sLbl);
            Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
            Label badge = new Label(entry.status());
            badge.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-background-color: " + theme[3] + ";-fx-text-fill: " + theme[2] + ";-fx-font-size: 11px;-fx-font-weight: bold;-fx-padding: 4 11;-fx-background-radius: 999px;-fx-border-color: " + theme[1] + ";-fx-border-radius: 999px;");
            HBox row = new HBox(10, info, sp, badge);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(11, 14, 11, 14));
            row.setStyle("-fx-background-color: #ffffff;-fx-border-color: " + theme[1] + ";-fx-border-width: 1.4px;-fx-border-radius: 12px;-fx-background-radius: 12px;");
            panel.getChildren().add(row);
        }
    }

    private String buildInitials(String name) {
        if (name == null || name.isBlank()) return "DP";
        String[] parts = name.trim().split("\\s+");
        return parts.length == 1 ? parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase()
                : (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    private boolean csvContains(String csv, String target) {
        if (csv == null || csv.isBlank() || target == null || target.isBlank()) return false;
        for (String p : csv.split(",")) if (p.trim().equalsIgnoreCase(target.trim())) return true;
        return false;
    }

    private boolean isSameDayAsToday(String rawDate, LocalDate today) {
        if (rawDate == null || rawDate.isBlank()) return false;
        String t = rawDate.trim();
        try { return OffsetDateTime.parse(t).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate().equals(today); } catch (Exception ignored) {}
        if (t.length() >= 10) { try { return LocalDate.parse(t.substring(0, 10)).equals(today); } catch (Exception ignored) {} }
        return false;
    }

    private String firstNonBlank(String... values) {
        for (String v : values) if (v != null && !v.isBlank()) return v.trim();
        return "";
    }
}