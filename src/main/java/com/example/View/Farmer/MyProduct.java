package com.example.View.Farmer;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.Controller.ImageUploadController;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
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
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class MyProduct {

    // Stylish Poppins Palette (No Gold borders on cards)
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #e6f4ec, #eef6fb, #f3eefc)";
    private static final String FOREST_DARK = "#103828";
    private static final String TEXT_DARK = "#142e22";
    private static final String TEXT_MUTED = "#445c50";
    private static final String CLOUDINARY_FOLDER = "dairyfarm/products";

    private static final String PROJECT_ID = "mydairyfarm-f9925";
    private static final String API_KEY = "AIzaSyAdHI_kayRpzHaub0sZNDwpXqj_IM_PKVI";
    private static final String FIRESTORE_BASE =
            "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID +
            "/databases/(default)/documents";

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private final FirestoreProductService productService = new FirestoreProductService();
    private final ImageUploadController imageUploader = new ImageUploadController();

    private GridPane grid;
    private VBox orderedProductsBox;
    private Label totalValueLabel;
    private Label stockValueLabel;
    private Label lowStockValueLabel;
    private Label statusLabel;
    private Button refreshButton;

    private final List<ProductItem> items = new ArrayList<>();
    private final List<CustomerOrderProduct> orderedProducts = new ArrayList<>();
    private boolean listenerAttached = false;

    public ScrollPane getContent() {

        VBox page = new VBox(24);
        page.setPadding(new Insets(28, 32, 34, 32));
        page.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        // ===== 1. HERO HEADER =====
        Label eyebrow = new Label("✦  MY DAIRY FARM  •  INVENTORY CATALOG");
        eyebrow.setFont(poppins(12, true));
        eyebrow.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: #0f6342;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 14;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: #8fd4b8;" +
                "-fx-border-radius: 20;"
        );

        Label title = new Label("My Products");
        title.setFont(poppins(34, true));
        title.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label subtitle = new Label("Manage your fresh dairy products, prices, stock, and live customer orders.");
        subtitle.setFont(poppins(14.5, true));
        subtitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #2e4d3f;");

        statusLabel = new Label("●  Loading farmer products...");
        statusLabel.setFont(poppins(12.5, true));
        statusLabel.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #145038;");

        VBox heading = new VBox(6, eyebrow, title, subtitle, statusLabel);

        refreshButton = new Button("↻  Refresh");
        styleRefreshButton(refreshButton);
        refreshButton.setOnAction(e -> syncProducts(true));

        Button addButton = new Button("＋  Add Product");
        styleAddButton(addButton);
        addButton.setOnAction(e -> addNewProduct());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(14, heading, spacer, refreshButton, addButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(26, 32, 26, 32));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, #b9e6d2, #d4ecfa, #e5dcfb);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: #82c8ad;" +
                "-fx-border-width: 1.8;" +
                "-fx-border-radius: 22;"
        );
        header.setEffect(softShadow());

        // ===== 2. SUMMARY CARDS =====
        VBox totalCard = summaryCard(
                "📦", "Total Products", "00", "Listed dairy products",
                "linear-gradient(to bottom right, #bcecd6, #96dec0)",
                "#e4f9ef", "#0b4f31", "#57b992"
        );
        totalValueLabel = (Label) totalCard.getUserData();

        VBox stockCard = summaryCard(
                "🥛", "Available Stock", "0", "Total units across catalog",
                "linear-gradient(to bottom right, #c7e5fb, #9fd0f5)",
                "#e7f4fe", "#114c87", "#5aa4dc"
        );
        stockValueLabel = (Label) stockCard.getUserData();

        VBox lowStockCard = summaryCard(
                "⚠", "Low Stock", "00", "Items needing restock",
                "linear-gradient(to bottom right, #fbd1ce, #f5b0aa)",
                "#ffeceb", "#99241c", "#e08179"
        );
        lowStockValueLabel = (Label) lowStockCard.getUserData();

        HBox summary = new HBox(20, totalCard, stockCard, lowStockCard);
        summary.setAlignment(Pos.CENTER_LEFT);

        // ===== 3. STATIC 3-COLUMN PRODUCT GRID =====
        grid = new GridPane();
        grid.setHgap(22);
        grid.setVgap(22);

        ColumnConstraints c1 = new ColumnConstraints(); c1.setPercentWidth(33.33); c1.setHgrow(Priority.ALWAYS);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setPercentWidth(33.33); c2.setHgrow(Priority.ALWAYS);
        ColumnConstraints c3 = new ColumnConstraints(); c3.setPercentWidth(33.34); c3.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2, c3);

        // ===== 4. CUSTOMER ORDERED & PAID PRODUCTS SECTION =====
        VBox orderedSection = new VBox(14);
        orderedSection.setPadding(new Insets(26, 28, 26, 28));
        orderedSection.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #d6e9fb, #e7f2fd, #ebe4fb);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: #98c2e8;" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 22;"
        );
        orderedSection.setEffect(softShadow());

        Label orderedTitle = new Label("🛒  Customer Ordered & Paid Products (Firestore)");
        orderedTitle.setFont(poppins(22, true));
        orderedTitle.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + FOREST_DARK + ";");

        Label orderedSub = new Label("Products placed by customers from Cart & Payments.");
        orderedSub.setFont(poppins(13.5, true));
        orderedSub.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");

        orderedProductsBox = new VBox(12);
        orderedSection.getChildren().addAll(orderedTitle, orderedSub, sectionDivider("#98c2e8"), orderedProductsBox);

        attachSharedListListener();
        mergeLocalProducts();
        renderGrid();
        renderOrderedProducts();
        syncProducts(false);

        page.getChildren().addAll(header, summary, grid, orderedSection);

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle(
                "-fx-background: transparent;" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: transparent;");

        return scrollPane;
    }

    private void attachSharedListListener() {
        if (listenerAttached) return;
        listenerAttached = true;
        AddProduct.getProducts().addListener((ListChangeListener<AddProduct.Product>) change ->
                Platform.runLater(() -> {
                    mergeLocalProducts();
                    renderGrid();
                }));
    }

    private void mergeLocalProducts() {
        Map<String, ProductItem> byKey = new LinkedHashMap<>();
        for (ProductItem existing : items) {
            byKey.put(keyFor(existing.name, existing.priceText), existing);
        }
        for (AddProduct.Product p : AddProduct.getProducts()) {
            ProductItem mapped = fromAddProduct(p);
            byKey.put(keyFor(mapped.name, mapped.priceText), mapped);
        }
        items.clear();
        items.addAll(byKey.values());
    }

    private void syncProducts(boolean manualRefresh) {
        if (refreshButton != null) {
            refreshButton.setDisable(true);
            refreshButton.setText("Loading...");
        }
        if (statusLabel != null) {
            statusLabel.setText("●  Fetching products & customer orders from Firestore...");
        }

        Task<SyncResult> task = new Task<>() {
            @Override
            protected SyncResult call() throws Exception {
                List<AddProduct.Product> remoteProducts = productService.fetchAllProducts();
                List<CustomerOrderProduct> remoteOrders = fetchOrderedProductsFromFirestore();
                return new SyncResult(remoteProducts, remoteOrders);
            }
        };

        task.setOnSucceeded(e -> {
            if (refreshButton != null) {
                refreshButton.setDisable(false);
                refreshButton.setText("↻  Refresh");
            }

            SyncResult res = task.getValue();
            Map<String, ProductItem> merged = new LinkedHashMap<>();

            if (res != null && res.products != null) {
                for (AddProduct.Product p : res.products) {
                    ProductItem item = fromAddProduct(p);
                    merged.put(keyFor(item.name, item.priceText), item);
                }
            }
            for (AddProduct.Product p : AddProduct.getProducts()) {
                ProductItem item = fromAddProduct(p);
                merged.put(keyFor(item.name, item.priceText), item);
            }

            items.clear();
            items.addAll(merged.values());

            orderedProducts.clear();
            if (res != null && res.orders != null) {
                orderedProducts.addAll(res.orders);
            }

            if (statusLabel != null) {
                statusLabel.setText("●  Synced " + items.size() + " products & "
                        + orderedProducts.size() + " ordered records.");
            }

            renderGrid();
            renderOrderedProducts();
        });

        task.setOnFailed(e -> {
            if (refreshButton != null) {
                refreshButton.setDisable(false);
                refreshButton.setText("↻  Refresh");
            }
            mergeLocalProducts();
            if (statusLabel != null) {
                statusLabel.setText("●  Firestore unreachable — showing local added products.");
            }
            renderGrid();
            renderOrderedProducts();
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private List<CustomerOrderProduct> fetchOrderedProductsFromFirestore() throws Exception {
        List<CustomerOrderProduct> list = new ArrayList<>();
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(FIRESTORE_BASE + "/orders?key=" + API_KEY))
                .GET();
        addAuthHeader(builder);

        HttpResponse<String> resp = HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) return list;

        JSONObject root = new JSONObject(resp.body());
        JSONArray docs = root.optJSONArray("documents");
        if (docs == null) return list;

        for (int i = 0; i < docs.length(); i++) {
            JSONObject doc = docs.optJSONObject(i);
            if (doc == null) continue;
            JSONObject f = doc.optJSONObject("fields");
            if (f == null) continue;

            String orderId = str(f, "orderId", "ORD");
            String summary = str(f, "summary", "Dairy Items");
            String paymentStatus = str(f, "paymentStatus", "Pending");
            double amount = num(f, "totalAmount");

            list.add(new CustomerOrderProduct(orderId, summary, amount, paymentStatus));
        }
        return list;
    }

    private void renderOrderedProducts() {
        if (orderedProductsBox == null) return;
        orderedProductsBox.getChildren().clear();

        if (orderedProducts.isEmpty()) {
            Label empty = new Label("No customer orders synced yet.");
            empty.setFont(poppins(14, true));
            empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 14px; -fx-font-weight: bold;");
            orderedProductsBox.getChildren().add(empty);
            return;
        }

        String[][] themes = {
                {"#e2f7ec", "#0b5435", "#c8f0db", "#7fd0ad"},
                {"#e4f1fe", "#104782", "#cce4fc", "#82bce8"},
                {"#efe6fe", "#4c1e7d", "#dfd0fc", "#b394e8"},
                {"#e2f5f4", "#0f635d", "#c7ece9", "#7ec7c1"}
        };

        for (int i = 0; i < orderedProducts.size(); i++) {
            CustomerOrderProduct cop = orderedProducts.get(i);
            String[] theme = themes[i % themes.length];

            HBox row = new HBox(14);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(14, 18, 14, 18));
            String base =
                    "-fx-background-color: " + theme[0] + ";" +
                    "-fx-background-radius: 14;" +
                    "-fx-border-color: " + theme[3] + ";" +
                    "-fx-border-width: 1.4;" +
                    "-fx-border-radius: 14;";
            row.setStyle(base);

            Label ord = new Label("#" + cop.orderId);
            ord.setFont(poppins(14.5, true));
            ord.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: " + theme[1] + ";");

            Label summary = new Label(cop.summary);
            summary.setFont(poppins(14, true));
            summary.setWrapText(true);
            summary.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");
            HBox.setHgrow(summary, Priority.ALWAYS);

            Label amt = new Label("₹" + formatNumber(cop.amount));
            amt.setFont(poppins(15, true));
            amt.setStyle(
                    "-fx-font-family: " + FONT_FAMILY + ";" +
                    "-fx-font-size: 15px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: " + theme[1] + ";" +
                    "-fx-background-color: " + theme[2] + ";" +
                    "-fx-padding: 5 12;" +
                    "-fx-background-radius: 10;" +
                    "-fx-border-color: " + theme[3] + ";" +
                    "-fx-border-radius: 10;"
            );

            boolean paid = "Paid".equalsIgnoreCase(cop.paymentStatus);
            Label badge = new Label(cop.paymentStatus);
            badge.setFont(poppins(12, true));
            badge.setPadding(new Insets(6, 12, 6, 12));
            badge.setStyle(paid
                    ? "-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-color: #b7ebd0; -fx-text-fill: #085738; -fx-background-radius: 14;"
                    : "-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-color: #d9ecfc; -fx-text-fill: #134d85; -fx-background-radius: 14;");

            row.getChildren().addAll(ord, summary, amt, badge);
            orderedProductsBox.getChildren().add(row);
        }
    }

    private void saveProductToFirestoreAsync(
            ProductItem item,
            double price,
            String priceUnit,
            double qty,
            String qtyUnit,
            String imageUrl,
            String publicId
    ) {
        Thread t = new Thread(() -> {
            try {
                String docId = "PROD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                JSONObject fields = new JSONObject()
                        .put("name", new JSONObject().put("stringValue", item.name))
                        .put("category", new JSONObject().put("stringValue", "Dairy"))
                        .put("description", new JSONObject().put("stringValue", "Fresh farm product"))
                        .put("price", new JSONObject().put("doubleValue", price))
                        .put("priceUnit", new JSONObject().put("stringValue", priceUnit))
                        .put("quantity", new JSONObject().put("doubleValue", qty))
                        .put("quantityUnit", new JSONObject().put("stringValue", qtyUnit))
                        .put("imageUrl", new JSONObject().put("stringValue", imageUrl == null ? "" : imageUrl))
                        .put("imagePath", new JSONObject().put("stringValue", imageUrl == null ? "" : imageUrl))
                        .put("photoPublicId", new JSONObject().put("stringValue", publicId == null ? "" : publicId))
                        .put("createdAt", new JSONObject().put("stringValue", Instant.now().toString()));

                JSONObject body = new JSONObject().put("fields", fields);
                HttpRequest.Builder builder = HttpRequest.newBuilder()
                        .uri(URI.create(FIRESTORE_BASE + "/products/" + docId + "?key=" + API_KEY))
                        .header("Content-Type", "application/json")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()));
                addAuthHeader(builder);

                HttpResponse<String> resp = HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() >= 200 && resp.statusCode() < 300 && imageUrl != null && !imageUrl.isBlank()) {
                    Platform.runLater(() -> {
                        item.imageSource = imageUrl;
                        renderGrid();
                    });
                } else if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                    System.out.println("Firestore Product Error: " + resp.body());
                }
            } catch (Exception ex) {
                System.out.println("Firestore Product Sync Error: " + ex.getMessage());
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void addAuthHeader(HttpRequest.Builder builder) {
        String idToken = AuthController.Session.getIdToken();
        if (idToken != null && !idToken.isBlank()) {
            builder.header("Authorization", "Bearer " + idToken);
        }
    }

    private static String str(JSONObject f, String key, String def) {
        JSONObject o = f.optJSONObject(key);
        return o == null ? def : o.optString("stringValue", def);
    }

    private static double num(JSONObject f, String key) {
        JSONObject o = f.optJSONObject(key);
        if (o == null) return 0.0;
        if (o.has("doubleValue")) return o.optDouble("doubleValue", 0.0);
        if (o.has("integerValue")) return o.optLong("integerValue", 0L);
        return 0.0;
    }

    private ProductItem fromAddProduct(AddProduct.Product p) {
        String priceUnit = (p.getPriceUnit() == null || p.getPriceUnit().isBlank()) ? "Unit" : p.getPriceUnit();
        String qtyUnit = (p.getQuantityUnit() == null || p.getQuantityUnit().isBlank()) ? "" : p.getQuantityUnit();
        String priceText = "₹" + formatNumber(p.getPrice()) + " / " + priceUnit;
        return new ProductItem(p.getName(), priceText, p.getQuantity(), qtyUnit, p.getImagePath());
    }

    private String keyFor(String name, String priceText) {
        return (name == null ? "" : name.trim().toLowerCase()) + "|" +
               (priceText == null ? "" : priceText.trim().toLowerCase());
    }

    private String formatNumber(double value) {
        return (value == (long) value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    private void renderGrid() {
        if (grid == null) return;
        grid.getChildren().clear();

        if (items.isEmpty()) {
            Label empty = new Label("No products added yet. Click '＋ Add Product' to add one.");
            empty.setFont(poppins(15, true));
            empty.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_MUTED + ";");
            grid.add(empty, 0, 0);
            updateSummaryCards();
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            ProductItem item = items.get(i);
            VBox card = createProductCard(item, i);
            grid.add(card, i % 3, i / 3);
            GridPane.setHgrow(card, Priority.ALWAYS);
        }
        updateSummaryCards();
    }

    private void updateSummaryCards() {
        int total = items.size();
        double totalStock = 0;
        int lowStock = 0;

        for (ProductItem item : items) {
            totalStock += item.stockQty;
            if (item.stockQty <= 15) lowStock++;
        }

        if (totalValueLabel != null) totalValueLabel.setText(String.format("%02d", total));
        if (stockValueLabel != null) stockValueLabel.setText(formatNumber(totalStock));
        if (lowStockValueLabel != null) lowStockValueLabel.setText(String.format("%02d", lowStock));
    }

    private VBox summaryCard(String icon, String heading, String value, String description,
                             String cardGradient, String iconBg, String accentColor, String borderHex) {
        Label iconLbl = new Label(icon);
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(46, 46);
        iconLbl.setStyle(
                "-fx-font-size: 21px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: " + iconBg + ";" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: " + borderHex + ";" +
                "-fx-border-radius: 14;"
        );

        Label name = new Label(heading);
        name.setFont(poppins(15, true));
        name.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        HBox top = new HBox(12, iconLbl, name);
        top.setAlignment(Pos.CENTER_LEFT);

        Label number = new Label(value);
        number.setFont(poppins(36, true));
        number.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");

        Label info = new Label(description);
        info.setFont(poppins(12, true));
        info.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + accentColor + ";" +
                "-fx-background-color: rgba(255, 255, 255, 0.72);" +
                "-fx-padding: 4 12;" +
                "-fx-background-radius: 12;"
        );

        VBox card = new VBox(10, top, number, info);
        card.setPadding(new Insets(20, 24, 20, 24));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setUserData(number);
        HBox.setHgrow(card, Priority.ALWAYS);

        card.setStyle(
                "-fx-background-color: " + cardGradient + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + borderHex + ";" +
                "-fx-border-width: 1.6;" +
                "-fx-border-radius: 20;"
        );
        card.setEffect(softShadow());
        return card;
    }

    private ProductTheme resolveProductTheme(String name, int index) {
        String lower = (name == null) ? "" : name.trim().toLowerCase();
        if (lower.contains("paneer")) {
            return new ProductTheme("paneer.jpg", "#e8e2d8", "#f6f3ed", "#b8aa96", "#147a57");
        }
        if (lower.contains("ghee")) {
            return new ProductTheme("ghee.jpg", "#ece9e2", "#f8f6f2", "#c7beae", "#9c6b19");
        }
        if (lower.contains("curd") || lower.contains("dahi")) {
            return new ProductTheme("curd.jpg", "#e4dacb", "#f5f0e8", "#bfa98d", "#8a5828");
        }
        if (lower.contains("butter")) {
            return new ProductTheme("butter.jpg", "#e5e3dc", "#f6f5f0", "#bdb6a6", "#1d6fa5");
        }
        if (lower.contains("cheese")) {
            return new ProductTheme("cheese.jpg", "#e9e4d7", "#f8f6f0", "#c2b69c", "#b47b14");
        }
        if (lower.contains("shrikhand") || lower.contains("lassi")) {
            return new ProductTheme("shrikhand.jpg", "#e3e6e5", "#f3f5f4", "#b5bfbc", "#147d73");
        }

        ProductTheme[] fallbackThemes = {
                new ProductTheme(null, "#d8f2e5", "#eefaf3", "#7ec7a6", "#0b5435"),
                new ProductTheme(null, "#d8ecfc", "#eef7fe", "#7eb8e6", "#104782"),
                new ProductTheme(null, "#e7ddfc", "#f4effe", "#b399e8", "#4c1e7d"),
                new ProductTheme(null, "#d7f0ee", "#ecf9f8", "#7bc4bf", "#0f635d")
        };
        return fallbackThemes[index % fallbackThemes.length];
    }

    private VBox createProductCard(ProductItem item, int index) {
        ProductTheme theme = resolveProductTheme(item.name, index);

        VBox card = new VBox(0);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: " + theme.bottomBg() + ";" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + theme.borderHex() + ";" +
                "-fx-border-width: 1.7;" +
                "-fx-border-radius: 20;"
        );
        card.setEffect(softShadow());

        // Static image box: height locked to 175px, overflow hidden inside rounded clip
        final double imageHeight = 175.0;
        StackPane imageArea = new StackPane();
        imageArea.setAlignment(Pos.CENTER);
        imageArea.setMaxWidth(Double.MAX_VALUE);
        imageArea.setMinHeight(imageHeight);
        imageArea.setPrefHeight(imageHeight);
        imageArea.setMaxHeight(imageHeight);
        imageArea.setStyle(
                "-fx-background-color: " + theme.topBg() + ";" +
                "-fx-border-color: transparent transparent " + theme.borderHex() + " transparent;" +
                "-fx-border-width: 0 0 1.4 0;"
        );

        Rectangle overflowClip = new Rectangle();
        overflowClip.setArcWidth(34);
        overflowClip.setArcHeight(34);
        overflowClip.widthProperty().bind(imageArea.widthProperty());
        overflowClip.heightProperty().set(imageHeight);
        imageArea.setClip(overflowClip);

        loadCardImage(imageArea, item, theme, imageHeight);

        VBox details = new VBox(10);
        details.setPadding(new Insets(18, 20, 20, 20));
        details.setStyle(
                "-fx-background-color: " + theme.bottomBg() + ";" +
                "-fx-background-radius: 0 0 18 18;"
        );

        Label productName = new Label(item.name);
        productName.setFont(poppins(19, true));
        productName.setWrapText(true);
        productName.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label productPrice = new Label(item.priceText);
        productPrice.setFont(poppins(17, true));
        productPrice.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + theme.accentHex() + ";");

        String stockText = "Stock: " + formatNumber(item.stockQty)
                + (item.stockUnit.isBlank() ? "" : " " + item.stockUnit);
        Label stockLabel = new Label(stockText);
        stockLabel.setFont(poppins(12.5, true));
        stockLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + (item.stockQty <= 15 ? "#99241c" : TEXT_MUTED) + ";" +
                "-fx-background-color: rgba(255, 255, 255, 0.78);" +
                "-fx-padding: 4 10;" +
                "-fx-background-radius: 10;"
        );

        Button edit = new Button("✎  Edit");
        edit.setFont(poppins(13, true));
        edit.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(edit, Priority.ALWAYS);
        edit.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-text-fill: " + theme.accentHex() + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + theme.borderHex() + ";" +
                "-fx-border-radius: 10;" +
                "-fx-padding: 10;" +
                "-fx-cursor: hand;"
        );
        edit.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog(item.name);
            dialog.setTitle("Edit Product");
            dialog.setHeaderText("Edit Product Details");
            dialog.setContentText("Product name:");
            FarmerLanguage.translateDialog(dialog);
            dialog.showAndWait().ifPresent(updatedName -> {
                if (!updatedName.trim().isEmpty()) {
                    item.name = updatedName.trim();
                    renderGrid();
                }
            });
        });

        Button delete = new Button("🗑  Delete");
        delete.setFont(poppins(13, true));
        delete.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(delete, Priority.ALWAYS);
        delete.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffe8e6;" +
                "-fx-text-fill: #99241c;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #e59b95;" +
                "-fx-border-radius: 10;" +
                "-fx-padding: 10;" +
                "-fx-cursor: hand;"
        );
        delete.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete " + item.name + "?");
            alert.setHeaderText("Delete Product");
            FarmerLanguage.translateDialog(alert);
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                items.remove(item);
                renderGrid();
            }
        });

        HBox buttons = new HBox(10, edit, delete);
        buttons.setAlignment(Pos.CENTER);

        details.getChildren().addAll(productName, productPrice, stockLabel, buttons);
        card.getChildren().addAll(imageArea, details);
        return card;
    }

    private void loadCardImage(StackPane imageArea, ProductItem item, ProductTheme theme, double height) {
        try {
            Image image = null;
            String src = item.imageSource;
            if (src != null && !src.isBlank()) {
                if (src.startsWith("file:") || src.startsWith("http://") || src.startsWith("https://")) {
                    image = new Image(src, 0, 0, true, true, true);
                } else {
                    File f = new File(src);
                    if (f.exists()) {
                        image = new Image(f.toURI().toString(), 0, 0, true, true, true);
                    }
                }
            }

            if ((image == null || image.isError()) && theme.assetFile() != null) {
                image = loadAssetImage(theme.assetFile());
            }

            if (image != null && !image.isError()) {
                ImageView imageView = new ImageView(image);
                imageView.setPreserveRatio(false);
                imageView.setSmooth(true);
                imageView.setManaged(false);

                final Image loadedImg = image;
                Runnable applyCoverCrop = () -> {
                    double boxW = imageArea.getWidth();
                    double boxH = height;
                    if (boxW <= 0) return;

                    imageView.setLayoutX(0);
                    imageView.setLayoutY(0);
                    imageView.setFitWidth(boxW);
                    imageView.setFitHeight(boxH);

                    double imgW = loadedImg.getWidth();
                    double imgH = loadedImg.getHeight();
                    if (imgW > 0 && imgH > 0) {
                        double boxRatio = boxW / boxH;
                        double imgRatio = imgW / imgH;
                        if (imgRatio > boxRatio) {
                            double cropW = imgH * boxRatio;
                            double cropX = (imgW - cropW) / 2.0;
                            imageView.setViewport(new Rectangle2D(cropX, 0, cropW, imgH));
                        } else {
                            double cropH = imgW / boxRatio;
                            double cropY = (imgH - cropH) / 2.0;
                            imageView.setViewport(new Rectangle2D(0, cropY, imgW, cropH));
                        }
                    }
                };

                imageArea.widthProperty().addListener((obs, oldV, newV) -> applyCoverCrop.run());
                loadedImg.progressProperty().addListener((obs, oldP, newP) -> {
                    if (newP.doubleValue() >= 1.0) applyCoverCrop.run();
                });

                imageArea.getChildren().add(imageView);
                applyCoverCrop.run();
            } else {
                showPlaceholder(imageArea, item.name, theme.accentHex());
            }
        } catch (Exception ex) {
            showPlaceholder(imageArea, item.name, theme.accentHex());
        }
    }

    private Image loadAssetImage(String fileName) {
        String[] resourcePaths = {"/assete/" + fileName, "/assets/" + fileName};
        for (String resPath : resourcePaths) {
            URL url = getClass().getResource(resPath);
            if (url != null) {
                return new Image(url.toExternalForm(), 0, 0, true, true);
            }
            InputStream stream = getClass().getResourceAsStream(resPath);
            if (stream != null) {
                return new Image(stream, 0, 0, true, true);
            }
        }
        Path[] localPaths = {
                Paths.get("src/main/resources/assete/" + fileName),
                Paths.get("assete/" + fileName)
        };
        for (Path path : localPaths) {
            if (Files.exists(path)) {
                return new Image(path.toUri().toString(), 0, 0, true, true);
            }
        }
        return null;
    }

    private void showPlaceholder(StackPane area, String name, String accentColor) {
        Label placeholder = new Label("🥛\n" + name);
        placeholder.setFont(poppins(16, true));
        placeholder.setAlignment(Pos.CENTER);
        placeholder.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + "; -fx-text-alignment: center;");
        area.getChildren().add(placeholder);
    }

    private void addNewProduct() {
        TextInputDialog nameDialog = new TextInputDialog();
        nameDialog.setTitle("Add Product");
        nameDialog.setHeaderText("New Dairy Product");
        nameDialog.setContentText("Product name (e.g. Paneer, Ghee, Curd, Butter, Cheese, Shrikhand):");
        FarmerLanguage.translateDialog(nameDialog);
        Optional<String> name = nameDialog.showAndWait();
        if (name.isEmpty() || name.get().trim().isEmpty()) return;

        TextInputDialog priceDialog = new TextInputDialog();
        priceDialog.setTitle("Product Price");
        priceDialog.setHeaderText("Enter product price");
        priceDialog.setContentText("Price (e.g. 80):");
        FarmerLanguage.translateDialog(priceDialog);
        Optional<String> price = priceDialog.showAndWait();
        if (price.isEmpty() || price.get().trim().isEmpty()) return;

        TextInputDialog stockDialog = new TextInputDialog();
        stockDialog.setTitle("Product Stock");
        stockDialog.setHeaderText("Enter available stock");
        stockDialog.setContentText("Stock (e.g. 20):");
        FarmerLanguage.translateDialog(stockDialog);
        Optional<String> stock = stockDialog.showAndWait();
        if (stock.isEmpty() || stock.get().trim().isEmpty()) return;

        double numericPrice = 0;
        try {
            numericPrice = Double.parseDouble(price.get().trim().replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException ignored) { }

        double qty = 0;
        try {
            qty = Double.parseDouble(stock.get().trim().replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException ignored) { }

        FileChooser chooser = new FileChooser();
        chooser.setTitle(FarmerLanguage.translate("Choose Product Photo (Optional)"));
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(FarmerLanguage.translate("Image Files"), "*.png", "*.jpg", "*.jpeg", "*.webp")
        );
        Stage stage = (grid != null && grid.getScene() != null) ? (Stage) grid.getScene().getWindow() : null;
        File chosenPhoto = chooser.showOpenDialog(stage);

        String pName = name.get().trim();
        String priceText = "₹" + formatNumber(numericPrice) + " / Unit";
        String initialImage = chosenPhoto != null ? chosenPhoto.toURI().toString() : null;

        ProductItem newItem = new ProductItem(pName, priceText, qty, "Units", initialImage);
        items.add(newItem);
        renderGrid();

        final double finalPrice = numericPrice;
        final double finalQty = qty;

        if (chosenPhoto != null) {
            if (statusLabel != null) {
                statusLabel.setText("●  Uploading product photo to Cloudinary...");
            }
            Task<ImageUploadController.UploadResult> uploadTask = new Task<>() {
                @Override
                protected ImageUploadController.UploadResult call() {
                    return imageUploader.uploadImage(chosenPhoto, CLOUDINARY_FOLDER);
                }
            };
            uploadTask.setOnSucceeded(ev -> {
                ImageUploadController.UploadResult res = uploadTask.getValue();
                if (res != null && res.ok()) {
                    newItem.imageSource = res.secureUrl();
                    renderGrid();
                    if (statusLabel != null) {
                        statusLabel.setText("●  Photo uploaded to Cloudinary; saving product...");
                    }
                    saveProductToFirestoreAsync(newItem, finalPrice, "Unit", finalQty, "Units", res.secureUrl(), res.publicId());
                } else {
                    if (res != null && res.message() != null) {
                        System.err.println("Farmer product photo upload failed: " + res.message());
                    }
                    if (statusLabel != null) {
                        statusLabel.setText("●  Product photo upload failed. Try again.");
                    }
                    saveProductToFirestoreAsync(newItem, finalPrice, "Unit", finalQty, "Units", "", "");
                }
            });
            uploadTask.setOnFailed(ev -> {
                if (statusLabel != null) {
                    statusLabel.setText("●  Cloudinary upload error; saving product locally/Firestore.");
                }
                saveProductToFirestoreAsync(newItem, finalPrice, "Unit", finalQty, "Units", "", "");
            });
            Thread worker = new Thread(uploadTask);
            worker.setDaemon(true);
            worker.start();
        } else {
            saveProductToFirestoreAsync(newItem, finalPrice, "Unit", finalQty, "Units", "", "");
        }
    }

    private Font poppins(double size, boolean bold) {
        Font f = Font.font("Poppins", bold ? FontWeight.BOLD : FontWeight.NORMAL, size);
        if (f != null && f.getName() != null && !f.getName().isBlank()) {
            return f;
        }
        return Font.font("Segoe UI", bold ? FontWeight.BOLD : FontWeight.NORMAL, size);
    }

    private void styleAddButton(Button btn) {
        btn.setFont(poppins(14.5, true));
        btn.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #0f6342, #1c9665);" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-size: 14.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #79cfa9;" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 13 24;" +
                "-fx-cursor: hand;"
        );
        btn.setEffect(softShadow());
    }

    private void styleRefreshButton(Button btn) {
        btn.setFont(poppins(14, true));
        btn.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: linear-gradient(to right, #dccafd, #c7aef9);" +
                "-fx-text-fill: #441a70;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #9e7ce6;" +
                "-fx-border-width: 1.4;" +
                "-fx-border-radius: 12;" +
                "-fx-padding: 13 20;" +
                "-fx-cursor: hand;"
        );
    }

    private Region sectionDivider(String colorHex) {
        Region div = new Region();
        div.setPrefHeight(1.3);
        div.setStyle("-fx-background-color: " + colorHex + ";");
        return div;
    }

    private DropShadow softShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(17, 61, 45, 0.14));
        return shadow;
    }

    private record SyncResult(List<AddProduct.Product> products, List<CustomerOrderProduct> orders) { }
    private record CustomerOrderProduct(String orderId, String summary, double amount, String paymentStatus) { }
    private record ProductTheme(String assetFile, String topBg, String bottomBg, String borderHex, String accentHex) { }

    private static class ProductItem {
        String name;
        String priceText;
        double stockQty;
        String stockUnit;
        String imageSource;

        ProductItem(String name, String priceText, double stockQty, String stockUnit, String imageSource) {
            this.name = name;
            this.priceText = priceText;
            this.stockQty = stockQty;
            this.stockUnit = stockUnit == null ? "" : stockUnit;
            this.imageSource = imageSource;
        }
    }
}