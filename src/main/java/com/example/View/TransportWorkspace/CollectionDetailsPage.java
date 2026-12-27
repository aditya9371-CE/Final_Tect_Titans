package com.example.View.TransportWorkspace;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import com.example.Controller.ImageUploadController;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.json.JSONObject;

import java.io.File;
import java.net.URL;
import java.time.Instant;
import java.util.Optional;

public class CollectionDetailsPage {

    private static final String COLLECTION_NAME = "collection_requests";
    private static final String CLOUDINARY_FOLDER = "dairyfarm/collections";

    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String PAGE_BG = "linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5)";
    private static final String TEXT_DARK = "#123426";
    private static final String TEXT_MUTED = "#4d6357";

    private final FirestoreProductService firestoreService = new FirestoreProductService();
    private final ImageUploadController imageUploader = new ImageUploadController();

    private final String requestId;
    private final Runnable onBack;

    private Label statusBadge;
    private Label slotLabel;
    private Label syncStatusLabel;
    private StackPane photoBox;
    private String farmPhotoUrl = "/images/farm_location.jpg";
    private String farmPhotoPublicId = "";

    public CollectionDetailsPage() {
        this("REQ-001", null);
    }

    public CollectionDetailsPage(String requestId, Runnable onBack) {
        this.requestId = (requestId == null || requestId.isBlank()) ? "REQ-001" : requestId.trim();
        this.onBack = onBack;
    }

    public ScrollPane getContent() {
        // Top action bar
        Button backBtn = colorfulButton(
                "←  Back to Requests",
                "linear-gradient(to right, #334155, #475569)",
                "linear-gradient(to right, #1e293b, #334155)",
                "#ffffff",
                "#64748b"
        );
        backBtn.setOnAction(e -> {
            if (onBack != null) onBack.run();
        });

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        Button rejectBtn = colorfulButton(
                "✕  Reject",
                "linear-gradient(to right, #ef4444, #dc2626)",
                "linear-gradient(to right, #dc2626, #b91c1c)",
                "#ffffff",
                "#fca5a5"
        );
        Button rescheduleBtn = colorfulButton(
                "⏱  Reschedule",
                "linear-gradient(to right, #2563eb, #0284c7)",
                "linear-gradient(to right, #1d4ed8, #0369a1)",
                "#ffffff",
                "#93c5fd"
        );
        Button acceptBtn = colorfulButton(
                "✓  Accept & Schedule",
                "linear-gradient(to right, #059669, #10b981)",
                "linear-gradient(to right, #047857, #059669)",
                "#ffffff",
                "#6ee7b7"
        );

        rejectBtn.setOnAction(e -> updateRequestStatus("Rejected", null));
        acceptBtn.setOnAction(e -> updateRequestStatus("Scheduled", null));
        rescheduleBtn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog("13 Mar 2025, 08:30 AM");
            dialog.setTitle("Reschedule Collection");
            dialog.setHeaderText("Select new collection slot for #" + requestId);
            dialog.setContentText("Slot:");
            Optional<String> result = dialog.showAndWait();
            result.filter(s -> !s.isBlank()).ifPresent(slot -> updateRequestStatus("Rescheduled", slot.trim()));
        });

        HBox topActions = new HBox(10, backBtn, topSpacer, rejectBtn, rescheduleBtn, acceptBtn);
        topActions.setAlignment(Pos.CENTER_LEFT);

        // Title + status badge banner (no golden border)
        Label title = new Label("Collection Request #" + requestId);
        title.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_DARK + ";");

        statusBadge = new Label("Pending");
        applyStatusBadgeStyle("Pending");

        syncStatusLabel = new Label("●  Ready");
        syncStatusLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #0f766e;");

        HBox titleLine = new HBox(14, title, statusBadge);
        titleLine.setAlignment(Pos.CENTER_LEFT);

        VBox titleBanner = new VBox(5, titleLine, syncStatusLabel);
        titleBanner.setPadding(new Insets(18, 24, 18, 24));
        titleBanner.setStyle(
                "-fx-background-color: linear-gradient(to right, #d1fae5, #e0f2fe, #ede9fe);" +
                "-fx-border-color: #7dd3fc;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;");
        titleBanner.setEffect(softShadow(Color.rgb(14, 116, 144, 0.12)));

        // Middle 3-card row: Farmer Info | Collection Details | Farm Photo
        VBox farmerCard = createFarmerCard();
        VBox detailsCard = createDetailsCard();
        VBox photoCard = createFarmPhotoCard();

        HBox.setHgrow(farmerCard, Priority.ALWAYS);
        HBox.setHgrow(detailsCard, Priority.ALWAYS);
        HBox.setHgrow(photoCard, Priority.ALWAYS);

        HBox middleRow = new HBox(18, farmerCard, detailsCard, photoCard);

        // Bottom 2-card row: Quality Test Records | Notes & Actual Quantity
        VBox qualityCard = createQualityCard();
        VBox notesCard = createNotesCard();

        HBox.setHgrow(qualityCard, Priority.ALWAYS);
        HBox.setHgrow(notesCard, Priority.ALWAYS);

        HBox bottomRow = new HBox(18, qualityCard, notesCard);

        VBox content = new VBox(20, topActions, titleBanner, middleRow, bottomRow);
        content.setPadding(new Insets(28));
        content.setStyle("-fx-background-color: " + PAGE_BG + "; -fx-font-family: " + FONT_FAMILY + ";");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        loadRequestFromFirestore();
        return scrollPane;
    }

    private VBox createFarmerCard() {
        Text heading = sectionHeading("Farmer Information", "#1e40af");

        Label name = new Label("Ramesh Patel");
        name.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #0f172a;");

        Label phone = new Label("+91 98765 43210");
        phone.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1d4ed8;");

        Label address = new Label("Rampur Village, Block A, Tehsil - Kheda");
        address.setWrapText(true);
        address.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: rgba(255,255,255,0.85);" +
                "-fx-border-color: #93c5fd;" +
                "-fx-border-width: 1.2px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 11;" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #334155;");

        Button callBtn = colorfulButton(
                "📞  Call Authorized Contact",
                "linear-gradient(to right, #0284c7, #06b6d4)",
                "linear-gradient(to right, #0369a1, #0891b2)",
                "#ffffff",
                "#67e8f9"
        );
        callBtn.setMaxWidth(Double.MAX_VALUE);
        callBtn.setOnAction(e -> syncStatusLabel.setText("●  Contact: +91 98765 43210"));

        VBox card = coloredCard(
                "linear-gradient(to bottom right, #eff6ff, #dbeafe)",
                "#60a5fa",
                14,
                heading, name, phone, address, callBtn
        );
        card.setPrefWidth(290);
        return card;
    }

    private VBox createDetailsCard() {
        Text heading = sectionHeading("Collection Details", "#065f46");

        HBox row1 = new HBox(
                12,
                miniInfoBox("Requested Qty (Locked)", "200 Litres", "#d1fae5", "#6ee7b7", "#065f46"),
                miniInfoBox("Milk Type", "Cow Milk", "#ccfbf1", "#5eead4", "#115e59"));

        HBox row2 = new HBox(
                12,
                miniInfoBox("Agreed Price (Read-Only)", "₹42 / Litre", "#e0f2fe", "#7dd3fc", "#075985"),
                miniInfoBox("Expected Amt (Read-Only)", "₹8,400", "#ede9fe", "#c4b5fd", "#5b21b6"));

        slotLabel = new Label("Collection Slot:  12 Mar 2025, 08:00 AM");
        slotLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #064e3b;" +
                "-fx-background-color: rgba(255,255,255,0.75);" +
                "-fx-padding: 8 12;" +
                "-fx-background-radius: 9px;");

        Label pickup = new Label("Pickup Point:  Rampur Village, House No. 12");
        pickup.setWrapText(true);
        pickup.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #134e4a;" +
                "-fx-background-color: rgba(255,255,255,0.75);" +
                "-fx-padding: 8 12;" +
                "-fx-background-radius: 9px;");

        VBox card = coloredCard(
                "linear-gradient(to bottom right, #ecfdf5, #d1fae5)",
                "#34d399",
                12,
                heading, row1, row2, slotLabel, pickup
        );
        card.setPrefWidth(360);
        return card;
    }

    private VBox createFarmPhotoCard() {
        Text heading = sectionHeading("Farmer Location", "#6d28d9");

        photoBox = new StackPane();
        photoBox.setPrefHeight(175);
        photoBox.setStyle(
                "-fx-background-color: rgba(255,255,255,0.8);" +
                "-fx-border-color: #a78bfa;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        renderPhotoBox(farmPhotoUrl);

        Button uploadBtn = colorfulButton(
                "📷  Upload Location Photo",
                "linear-gradient(to right, #7c3aed, #a855f7)",
                "linear-gradient(to right, #6d28d9, #9333ea)",
                "#ffffff",
                "#d8b4fe"
        );
        uploadBtn.setMaxWidth(Double.MAX_VALUE);
        uploadBtn.setOnAction(e -> uploadFarmPhotoToCloudinary());

        Label caption = new Label("Direct farm collection point • Rampur");
        caption.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #5b21b6;");

        VBox card = coloredCard(
                "linear-gradient(to bottom right, #f5f3ff, #ede9fe)",
                "#a78bfa",
                11,
                heading, photoBox, uploadBtn, caption
        );
        card.setPrefWidth(300);
        return card;
    }

    private void renderPhotoBox(String source) {
        photoBox.getChildren().clear();
        Image image = loadLocationImage(source);
        if (image != null && !image.isError()) {
            ImageView iv = new ImageView(image);
            iv.setPreserveRatio(true);
            iv.setFitWidth(280);
            iv.setFitHeight(170);
            photoBox.getChildren().add(iv);
        } else {
            Label placeholder = new Label("Farm Location Photo\n(Add farm_location.jpg in resources/images)");
            placeholder.setStyle(
                    "-fx-font-family: " + FONT_FAMILY + ";" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #5b21b6;" +
                    "-fx-text-alignment: center;");
            photoBox.getChildren().add(placeholder);
        }
    }

    private Image loadLocationImage(String source) {
        if (source == null || source.isBlank()) return null;
        try {
            if (source.startsWith("http://") || source.startsWith("https://") || source.startsWith("file:")) {
                return new Image(source, 280, 170, true, true, true);
            }
            URL imgUrl = getClass().getResource(source);
            if (imgUrl != null) {
                return new Image(imgUrl.toExternalForm(), 280, 170, true, true, true);
            }
            File f = new File(source);
            if (f.exists()) {
                return new Image(f.toURI().toString(), 280, 170, true, true, true);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void uploadFarmPhotoToCloudinary() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Farm Location Photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );
        Stage owner = (photoBox != null && photoBox.getScene() != null)
                ? (Stage) photoBox.getScene().getWindow()
                : null;
        File file = chooser.showOpenDialog(owner);
        if (file == null) return;

        renderPhotoBox(file.toURI().toString());
        syncStatusLabel.setText("●  Uploading location photo to Cloudinary...");

        Task<ImageUploadController.UploadResult> task = new Task<>() {
            @Override
            protected ImageUploadController.UploadResult call() {
                return imageUploader.uploadImage(file, CLOUDINARY_FOLDER);
            }
        };

        task.setOnSucceeded(ev -> {
            ImageUploadController.UploadResult res = task.getValue();
            if (res != null && res.ok()) {
                farmPhotoUrl = res.secureUrl();
                farmPhotoPublicId = res.publicId();
                renderPhotoBox(farmPhotoUrl);
                savePhotoToFirestore(farmPhotoUrl, farmPhotoPublicId);
            } else {
                String msg = (res != null && res.message() != null) ? res.message() : "Upload failed.";
                syncStatusLabel.setText("●  " + msg);
            }
        });

        task.setOnFailed(ev -> syncStatusLabel.setText("●  Cloudinary upload error."));

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void savePhotoToFirestore(String url, String publicId) {
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                JSONObject fields = new JSONObject()
                        .put("photoUrl", FirestoreProductService.strVal(url))
                        .put("imageUrl", FirestoreProductService.strVal(url))
                        .put("photoPublicId", FirestoreProductService.strVal(publicId))
                        .put("updatedAt", FirestoreProductService.strVal(Instant.now().toString()));
                return firestoreService.patchDocument(COLLECTION_NAME, requestId, fields);
            }
        };

        task.setOnSucceeded(ev -> syncStatusLabel.setText(
                Boolean.TRUE.equals(task.getValue())
                        ? "●  Photo uploaded & synced to Firestore."
                        : "●  Photo uploaded; Firestore sync pending."
        ));

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void loadRequestFromFirestore() {
        Task<JSONObject> task = new Task<>() {
            @Override
            protected JSONObject call() {
                return firestoreService.getDocument(COLLECTION_NAME, requestId);
            }
        };

        task.setOnSucceeded(ev -> {
            JSONObject doc = task.getValue();
            if (doc == null) return;
            JSONObject f = doc.optJSONObject("fields");
            if (f == null) return;

            String status = FirestoreProductService.getStr(f, "status");
            if (!status.isBlank()) {
                statusBadge.setText(status);
                applyStatusBadgeStyle(status);
            }

            String slot = FirestoreProductService.getStr(f, "slot");
            if (!slot.isBlank() && slotLabel != null) {
                slotLabel.setText("Collection Slot:  " + slot);
            }

            String url = FirestoreProductService.getStr(f, "photoUrl");
            if (url.isBlank()) url = FirestoreProductService.getStr(f, "imageUrl");
            if (!url.isBlank()) {
                farmPhotoUrl = url;
                renderPhotoBox(farmPhotoUrl);
            }
            syncStatusLabel.setText("●  Synced #" + requestId + " from Firestore.");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void updateRequestStatus(String newStatus, String newSlot) {
        syncStatusLabel.setText("●  Updating status...");
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                JSONObject fields = new JSONObject()
                        .put("status", FirestoreProductService.strVal(newStatus))
                        .put("updatedAt", FirestoreProductService.strVal(Instant.now().toString()));
                if (newSlot != null && !newSlot.isBlank()) {
                    fields.put("slot", FirestoreProductService.strVal(newSlot));
                }
                String uid = AuthController.Session.getUid();
                if (uid != null && !uid.isBlank()) {
                    fields.put("updatedByUid", FirestoreProductService.strVal(uid));
                }
                return firestoreService.patchDocument(COLLECTION_NAME, requestId, fields);
            }
        };

        task.setOnSucceeded(ev -> {
            statusBadge.setText(newStatus);
            applyStatusBadgeStyle(newStatus);
            if (newSlot != null && !newSlot.isBlank() && slotLabel != null) {
                slotLabel.setText("Collection Slot:  " + newSlot);
            }
            syncStatusLabel.setText(Boolean.TRUE.equals(task.getValue())
                    ? "●  Status updated to " + newStatus + " in Firestore."
                    : "●  Status updated locally to " + newStatus + ".");
        });

        Thread worker = new Thread(task);
        worker.setDaemon(true);
        worker.start();
    }

    private void applyStatusBadgeStyle(String status) {
        String bg = "#e0e7ff";
        String fg = "#3730a3";
        String border = "#a5b4fc";
        if ("Scheduled".equalsIgnoreCase(status)) {
            bg = "#dcfce7";
            fg = "#166534";
            border = "#86efac";
        } else if ("Rejected".equalsIgnoreCase(status)) {
            bg = "#fee2e2";
            fg = "#991b1b";
            border = "#fca5a5";
        } else if ("Rescheduled".equalsIgnoreCase(status)) {
            bg = "#e0f2fe";
            fg = "#075985";
            border = "#7dd3fc";
        }
        statusBadge.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + bg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-border-color: " + border + ";" +
                "-fx-border-width: 1.3px;" +
                "-fx-border-radius: 999px;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 5 14 5 14;" +
                "-fx-background-radius: 999px;");
    }

    private VBox createQualityCard() {
        Text heading = sectionHeading("Quality Test Records (If Available)", "#0f766e");

        HBox boxes = new HBox(
                12,
                miniInfoBox("Fat Content", "3.8%", "#e0f2fe", "#7dd3fc", "#0369a1"),
                miniInfoBox("SNF", "8.5%", "#f3e8ff", "#d8b4fe", "#6b21a8"),
                miniInfoBox("Test Date", "11 Mar 2025", "#fce7f3", "#f9a8d4", "#9d174d"),
                miniInfoBox("Status", "Good", "#dcfce7", "#86efac", "#166534"));

        VBox card = coloredCard(
                "linear-gradient(to bottom right, #f0fdfa, #ccfbf1)",
                "#2dd4bf",
                14,
                heading, boxes
        );
        card.setPrefWidth(540);
        return card;
    }

    private VBox createNotesCard() {
        Text heading = sectionHeading("Notes & Actual Quantity", "#9d174d");

        Label farmerNote = new Label("Farmer Note: Please collect in clean cans. Milk is fresh and cooled.");
        farmerNote.setWrapText(true);
        farmerNote.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: rgba(255,255,255,0.85);" +
                "-fx-border-color: #f9a8d4;" +
                "-fx-border-width: 1.2px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 11;" +
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #334155;");

        TextField actualQtyField = new TextField();
        actualQtyField.setPromptText("Actual collected quantity in L");
        actualQtyField.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: #ffffff;" +
                "-fx-border-color: #f472b6;" +
                "-fx-border-width: 1.4px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 9 12 9 12;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;");

        Button saveQtyBtn = colorfulButton(
                "💾  Save Actual Qty",
                "linear-gradient(to right, #db2777, #ec4899)",
                "linear-gradient(to right, #be185d, #db2777)",
                "#ffffff",
                "#f9a8d4"
        );
        saveQtyBtn.setOnAction(e -> {
            String raw = actualQtyField.getText().trim();
            if (raw.isEmpty()) {
                syncStatusLabel.setText("●  Enter actual collected quantity first.");
                return;
            }
            double qty;
            try {
                qty = Double.parseDouble(raw);
            } catch (NumberFormatException ex) {
                syncStatusLabel.setText("●  Enter a valid number for actual quantity.");
                return;
            }

            Task<Boolean> task = new Task<>() {
                @Override
                protected Boolean call() {
                    JSONObject fields = new JSONObject()
                            .put("actualQtyLitres", FirestoreProductService.numVal(qty))
                            .put("updatedAt", FirestoreProductService.strVal(Instant.now().toString()));
                    return firestoreService.patchDocument(COLLECTION_NAME, requestId, fields);
                }
            };
            task.setOnSucceeded(ev -> syncStatusLabel.setText(
                    Boolean.TRUE.equals(task.getValue())
                            ? "●  Saved actual qty (" + qty + " L) to Firestore."
                            : "●  Saved actual qty locally."
            ));
            Thread worker = new Thread(task);
            worker.setDaemon(true);
            worker.start();
        });

        HBox qtyRow = new HBox(10, actualQtyField, saveQtyBtn);
        HBox.setHgrow(actualQtyField, Priority.ALWAYS);
        qtyRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = coloredCard(
                "linear-gradient(to bottom right, #fdf2f8, #fce7f3)",
                "#f472b6",
                12,
                heading, farmerNote, qtyRow
        );
        card.setPrefWidth(410);
        return card;
    }

    private VBox miniInfoBox(String label, String value, String bgColor, String borderColor, String valueColor) {
        Text tLabel = new Text(label);
        tLabel.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-fill: " + TEXT_MUTED + ";");

        Text tValue = new Text(value);
        tValue.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 15.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-fill: " + valueColor + ";");

        VBox box = new VBox(4, tLabel, tValue);
        box.setPadding(new Insets(12));
        box.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.4px;" +
                "-fx-border-radius: 12px;" +
                "-fx-background-radius: 12px;");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private VBox coloredCard(String bgGradient, String borderColor, double spacing, javafx.scene.Node... children) {
        VBox box = new VBox(spacing, children);
        box.setPadding(new Insets(20));
        String baseStyle =
                "-fx-background-color: " + bgGradient + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.6px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;";
        String hoverStyle =
                "-fx-background-color: " + bgGradient + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 2.3px;" +
                "-fx-border-radius: 16px;" +
                "-fx-background-radius: 16px;";
        box.setStyle(baseStyle);
        box.setEffect(softShadow(Color.rgb(15, 23, 42, 0.08)));

        box.setOnMouseEntered(e -> {
            box.setStyle(hoverStyle);
            box.setTranslateY(-2.5);
        });
        box.setOnMouseExited(e -> {
            box.setStyle(baseStyle);
            box.setTranslateY(0);
        });
        return box;
    }

    private Text sectionHeading(String text, String colorHex) {
        Text t = new Text(text);
        t.setStyle(
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-font-size: 16.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-fill: " + colorHex + ";");
        return t;
    }

    private Button colorfulButton(String text, String baseBg, String hoverBg, String fg, String borderColor) {
        Button btn = new Button(text);
        btn.setPadding(new Insets(9, 16, 9, 16));
        String baseStyle =
                "-fx-font-family: " + FONT_FAMILY + ";" +
                "-fx-background-color: " + baseBg + ";" +
                "-fx-text-fill: " + fg + ";" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 1.2px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-font-size: 12.5px;" +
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
                "-fx-font-size: 12.5px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;";
        btn.setStyle(baseStyle);
        btn.setEffect(softShadow(Color.rgb(15, 23, 42, 0.14)));

        btn.setOnMouseEntered(e -> {
            btn.setStyle(hoverStyle);
            btn.setScaleX(1.03);
            btn.setScaleY(1.03);
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle(baseStyle);
            btn.setScaleX(1.0);
            btn.setScaleY(1.0);
        });
        return btn;
    }

    private DropShadow softShadow(Color color) {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(12);
        shadow.setOffsetY(4);
        shadow.setColor(color);
        return shadow;
    }
}