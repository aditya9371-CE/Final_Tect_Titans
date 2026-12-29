package com.example.View.Farmer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.awt.Desktop;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.prefs.Preferences;

public class MilkProductGuide {

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String GREEN = "#114e3e";
    private static final String BG = "linear-gradient(to bottom right, #e8f3ec, #f7f4ec, #efe7d6)";
    private static final String DARK = "#1a2b23";

    private static final Preferences PREFS =
            Preferences.userNodeForPackage(MilkProductGuide.class);
    private static final String PREF_PREFIX = "yt_link_";

    private final Map<String, String> videoLinks = new LinkedHashMap<>();
    private final Map<String, String> assetFiles = new LinkedHashMap<>();
    private final Map<String, CardPalette> cardPalettes = new LinkedHashMap<>();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private GridPane videoGrid;
    private Label statusLabel;

    public MilkProductGuide() {
        seedLinks();
        seedAssetsAndPalettes();
        loadSavedLinksFromPrefs();
    }

    public ScrollPane getContent() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(26, 30, 34, 30));
        page.setStyle("-fx-background-color: " + BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        // Complete Header Box with Reset Defaults button inside
        Label eyebrow = new Label("✦  FARMER PORTAL  •  VIDEO GUIDE");
        eyebrow.setFont(poppins(11, true));
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: " + GREEN + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 3 12;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: #9ad3ba;" +
                "-fx-border-radius: 20;"
        );

        Label title = new Label("Milk Product Videos");
        title.setFont(poppins(30, true));
        title.setTextFill(Color.web(GREEN));
        title.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + GREEN + ";"
        );

        Label subtitle = new Label("Select any product to watch its YouTube tutorial video.");
        subtitle.setFont(poppins(14, false));
        subtitle.setTextFill(Color.web("#4f6358"));
        subtitle.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #4f6358;"
        );

        statusLabel = new Label("");
        statusLabel.setFont(poppins(12.5, true));
        statusLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #197a57;"
        );

        VBox headerLeft = new VBox(5, eyebrow, title, subtitle, statusLabel);
        HBox.setHgrow(headerLeft, Priority.ALWAYS);

        Button resetBtn = new Button("↻  Reset Defaults");
        resetBtn.setFont(poppins(13, true));
        resetBtn.setMinHeight(42);
        resetBtn.setPrefHeight(42);
        resetBtn.setMaxHeight(42);
        String resetBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #114e3e, #1f7a60);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0 18;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: #d8b874;" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";
        String resetHover =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #0b382c, #165e49);" +
                "-fx-text-fill: #fff9eb;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0 18;" +
                "-fx-background-radius: 11;" +
                "-fx-border-color: #f3dc9e;" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 11;" +
                "-fx-cursor: hand;";
        resetBtn.setStyle(resetBase);
        resetBtn.setEffect(buttonShadow());
        resetBtn.setOnMouseEntered(e -> resetBtn.setStyle(resetHover));
        resetBtn.setOnMouseExited(e -> resetBtn.setStyle(resetBase));
        resetBtn.setOnAction(e -> {
            for (String key : videoLinks.keySet()) {
                PREFS.remove(prefKey(key));
            }
            videoLinks.clear();
            seedLinks();
            renderGrid();
            statusLabel.setText("Default YouTube links restored.");
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox headerBox = new HBox(18, headerLeft, spacer, resetBtn);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(20, 24, 20, 24));
        headerBox.setStyle(
                "-fx-background-color: linear-gradient(to right, #d6f1e4, #e7f3ec, #f5ecd8);" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: #197a57;" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 18;"
        );
        headerBox.setEffect(cardShadow());

        videoGrid = new GridPane();
        videoGrid.setHgap(18);
        videoGrid.setVgap(18);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        c1.setHgrow(Priority.ALWAYS);

        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        c2.setHgrow(Priority.ALWAYS);

        videoGrid.getColumnConstraints().addAll(c1, c2);

        renderGrid();

        page.getChildren().addAll(headerBox, videoGrid);

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        return scrollPane;
    }

    private void renderGrid() {
        videoGrid.getChildren().clear();
        int i = 0;
        for (Map.Entry<String, String> entry : videoLinks.entrySet()) {
            String itemName = entry.getKey();
            String url = entry.getValue();

            VBox card = createVideoCard(itemName, url);
            videoGrid.add(card, i % 2, i / 2);
            GridPane.setHgrow(card, Priority.ALWAYS);
            i++;
        }
    }

    private VBox createVideoCard(String itemName, String url) {
        CardPalette palette = cardPalettes.getOrDefault(
                itemName,
                new CardPalette(
                        "linear-gradient(to bottom right, #ece7dc, #f6f3ec)",
                        "#cfc5b2",
                        GREEN
                )
        );

        VBox card = new VBox(12);
        card.setPadding(new Insets(18, 20, 18, 20));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(178);
        card.setPrefHeight(178);
        card.setMaxHeight(178);
        card.setStyle(
                "-fx-background-color: " + palette.bgGradient() + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + palette.borderHex() + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 16;"
        );
        card.setEffect(cardShadow());

        // Boxless product image on the left
        StackPane productImage = createBoxlessProductImage(itemName, palette.borderHex());

        Label nameLbl = new Label("▶  " + itemName);
        nameLbl.setFont(poppins(18, true));
        nameLbl.setTextFill(Color.web(DARK));
        nameLbl.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + DARK + ";"
        );

        // Static-size link box (never expands on tap/focus)
        TextField urlField = new TextField(url);
        urlField.setFont(poppins(12.5, false));
        urlField.setPromptText("Paste YouTube video link...");
        urlField.setMinHeight(38);
        urlField.setPrefHeight(38);
        urlField.setMaxHeight(38);
        urlField.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(urlField, Priority.ALWAYS);

        String fieldBase =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: rgba(255, 255, 255, 0.92);" +
                "-fx-border-color: " + palette.borderHex() + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 9;" +
                "-fx-background-radius: 9;" +
                "-fx-padding: 0 12;";
        String fieldFocus =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-border-color: " + palette.accentHex() + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 9;" +
                "-fx-background-radius: 9;" +
                "-fx-padding: 0 12;";
        urlField.setStyle(fieldBase);
        urlField.focusedProperty().addListener((obs, oldV, isFocused) ->
                urlField.setStyle(isFocused ? fieldFocus : fieldBase));

        Button watchBtn = new Button("▶  Watch on YouTube");
        watchBtn.setFont(poppins(12.5, true));
        watchBtn.setMinHeight(38);
        watchBtn.setPrefHeight(38);
        watchBtn.setMaxHeight(38);
        watchBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(watchBtn, Priority.ALWAYS);
        watchBtn.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #c62828;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 9;" +
                "-fx-cursor: hand;"
        );
        watchBtn.setOnAction(e -> openUrl(urlField.getText()));

        Button saveBtn = new Button("Upload Report");
        saveBtn.setFont(poppins(12.5, true));
        saveBtn.setMinHeight(38);
        saveBtn.setPrefHeight(38);
        saveBtn.setMaxHeight(38);
        saveBtn.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + palette.accentHex() + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0 18;" +
                "-fx-background-radius: 9;" +
                "-fx-cursor: hand;"
        );
        saveBtn.setOnAction(e -> {
            String updated = urlField.getText() == null ? "" : urlField.getText().trim();
            if (!isValidYouTubeUrl(updated)) {
                statusLabel.setText("Enter a valid YouTube URL (youtube.com or youtu.be).");
                return;
            }

            String farmerUid = AuthController.Session.getUid();
            if (farmerUid == null || farmerUid.isBlank()) {
                statusLabel.setText("Sign in with a farmer account before uploading a guide report.");
                return;
            }

            String farmerName = AuthController.Session.getName();
            saveBtn.setDisable(true);
            saveBtn.setText("Uploading...");
            statusLabel.setText("Uploading " + itemName + " guide details to Firestore...");

            Task<Boolean> uploadTask = new Task<>() {
                @Override
                protected Boolean call() {
                    return firestoreService.submitProductionGuideReport(
                            farmerUid,
                            farmerName,
                            itemName,
                            updated
                    );
                }
            };
            uploadTask.setOnSucceeded(event -> {
                saveBtn.setDisable(false);
                saveBtn.setText("Upload Report");
                if (Boolean.TRUE.equals(uploadTask.getValue())) {
                    videoLinks.put(itemName, updated);
                    PREFS.put(prefKey(itemName), updated);
                    statusLabel.setText("Uploaded " + itemName + " report. Admin can now view it in Reports.");
                } else {
                    statusLabel.setText("Upload failed. Check Firestore access and try again.");
                }
            });
            uploadTask.setOnFailed(event -> {
                saveBtn.setDisable(false);
                saveBtn.setText("Upload Report");
                Throwable error = uploadTask.getException();
                FarmerLanguage.logError("Could not upload farmer guide report", error);
                statusLabel.setText("Could not upload the guide report. Please try again.");
            });

            Thread worker = new Thread(uploadTask, "production-guide-upload");
            worker.setDaemon(true);
            worker.start();
        });

        HBox buttons = new HBox(10, watchBtn, saveBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox rightColumn = new VBox(8, nameLbl, urlField, buttons);
        HBox.setHgrow(rightColumn, Priority.ALWAYS);

        HBox row = new HBox(14, productImage, rightColumn);
        row.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().add(row);
        return card;
    }

    private StackPane createBoxlessProductImage(String itemName, String rimHex) {
        double size = 86;
        StackPane holder = new StackPane();
        holder.setMinSize(size, size);
        holder.setPrefSize(size, size);
        holder.setMaxSize(size, size);
        holder.setMouseTransparent(true);
        holder.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        Label fallback = new Label("🥛");
        fallback.setStyle("-fx-font-size: 36px;");
        holder.getChildren().add(fallback);

        String fileName = assetFiles.get(itemName);
        if (fileName != null) {
            Image img = loadAssetImage(fileName);
            if (img != null && !img.isError()) {
                ImageView view = new ImageView(img);
                view.setFitWidth(size);
                view.setFitHeight(size);
                view.setPreserveRatio(false);
                view.setSmooth(true);
                view.setClip(new Circle(size / 2.0, size / 2.0, size / 2.0));
                holder.getChildren().add(view);
                fallback.setVisible(false);
            }
        }
        return holder;
    }

    private Image loadAssetImage(String fileName) {
        String[] resourcePaths = {
                "/assete/" + fileName,
                "/assets/" + fileName
        };
        for (String resPath : resourcePaths) {
            URL url = getClass().getResource(resPath);
            if (url != null) {
                return new Image(url.toExternalForm(), 180, 180, false, true);
            }
            InputStream stream = getClass().getResourceAsStream(resPath);
            if (stream != null) {
                return new Image(stream, 180, 180, false, true);
            }
        }

        Path[] localPaths = {
                Paths.get("src/main/resources/assete/" + fileName),
                Paths.get("assete/" + fileName)
        };
        for (Path path : localPaths) {
            if (Files.exists(path)) {
                return new Image(path.toUri().toString(), 180, 180, false, true);
            }
        }
        return null;
    }

    private Font poppins(double size, boolean bold) {
        Font f = Font.font("Poppins", bold ? FontWeight.BOLD : FontWeight.NORMAL, size);
        if (f != null && f.getName() != null && !f.getName().isBlank()) {
            return f;
        }
        return Font.font("Segoe UI", bold ? FontWeight.BOLD : FontWeight.NORMAL, size);
    }

    private DropShadow cardShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(12);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(17, 78, 62, 0.09));
        return shadow;
    }

    private DropShadow buttonShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(10);
        shadow.setOffsetY(3);
        shadow.setColor(Color.rgb(17, 78, 62, 0.22));
        return shadow;
    }

    private void loadSavedLinksFromPrefs() {
        for (String key : videoLinks.keySet()) {
            String saved = PREFS.get(prefKey(key), "");
            if (saved != null && !saved.isBlank() && isValidYouTubeUrl(saved)) {
                videoLinks.put(key, saved);
            }
        }
    }

    private String prefKey(String itemName) {
        return PREF_PREFIX + itemName.toLowerCase().replaceAll("[^a-z0-9]+", "_");
    }

    private void openUrl(String url) {
        String trimmed = url == null ? "" : url.trim();
        if (!isValidYouTubeUrl(trimmed)) {
            statusLabel.setText("Enter a valid YouTube URL first.");
            return;
        }
        statusLabel.setText("Opening YouTube in browser...");
        Thread t = new Thread(() -> {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(URI.create(trimmed));
                }
            } catch (Exception ex) {
                FarmerLanguage.logError("Could not open farmer guide video", ex);
                Platform.runLater(() -> statusLabel.setText("Could not open YouTube in your browser."));
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private boolean isValidYouTubeUrl(String url) {
        if (url == null) return false;
        String u = url.trim();
        return u.startsWith("https://www.youtube.com/")
                || u.startsWith("https://youtube.com/")
                || u.startsWith("https://m.youtube.com/")
                || u.startsWith("https://youtu.be/");
    }

    private void seedAssetsAndPalettes() {
        assetFiles.put("Paneer", "paneer.jpg");
        assetFiles.put("Desi Ghee", "ghee.jpg");
        assetFiles.put("Curd (Dahi)", "curd.jpg");
        assetFiles.put("Butter & Buttermilk", "butter.jpg");
        assetFiles.put("Cheese", "cheese.jpg");
        assetFiles.put("Shrikhand / Lassi", "shrikhand.jpg");

        // Matched to each product image's natural surface/background tone
        cardPalettes.put("Paneer", new CardPalette(
                "linear-gradient(to bottom right, #e6dfd4, #f5f2ec)",
                "#cbbda8",
                "#197a57"
        ));
        cardPalettes.put("Desi Ghee", new CardPalette(
                "linear-gradient(to bottom right, #e9e7e4, #f7f6f4)",
                "#cfc9c0",
                "#9c6b19"
        ));
        cardPalettes.put("Curd (Dahi)", new CardPalette(
                "linear-gradient(to bottom right, #e2d8c8, #f4efe6)",
                "#c5b49b",
                "#8a5828"
        ));
        cardPalettes.put("Butter & Buttermilk", new CardPalette(
                "linear-gradient(to bottom right, #e4e1d9, #f5f3ee)",
                "#c7c1b4",
                "#1d6fa5"
        ));
        cardPalettes.put("Cheese", new CardPalette(
                "linear-gradient(to bottom right, #e6e2d8, #f5f3ed)",
                "#c8c1b1",
                "#9c6b19"
        ));
        cardPalettes.put("Shrikhand / Lassi", new CardPalette(
                "linear-gradient(to bottom right, #e4e6e5, #f3f5f4)",
                "#c4cac7",
                "#147d73"
        ));
    }

    private void seedLinks() {
        videoLinks.put("Paneer", "https://www.youtube.com/results?search_query=fresh+paneer+making+process+dairy");
        videoLinks.put("Desi Ghee", "https://www.youtube.com/results?search_query=desi+ghee+making+from+malai");
        videoLinks.put("Curd (Dahi)", "https://www.youtube.com/results?search_query=thick+curd+dahi+making+method");
        videoLinks.put("Butter & Buttermilk", "https://www.youtube.com/results?search_query=homemade+butter+and+buttermilk+recipe");
        videoLinks.put("Cheese", "https://www.youtube.com/results?search_query=homemade+cheese+making+guide");
        videoLinks.put("Shrikhand / Lassi", "https://www.youtube.com/results?search_query=shrikhand+and+lassi+recipe");
    }

    private record CardPalette(String bgGradient, String borderHex, String accentHex) {}
}