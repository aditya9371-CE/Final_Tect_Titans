package com.example.View.Farmer;

import com.example.Controller.FirestoreProductService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;

public class AddProduct {

        private final String GREEN = "#087F55";
        private final String DARK_GREEN = "#075C40";
        private final String LIGHT_GREEN = "#EAF7F0";
        private final String TEXT = "#24352D";

        // Shared product list: MyProduct page can access this list.
        private static final ObservableList<Product> products = FXCollections.observableArrayList();

        public static ObservableList<Product> getProducts() {
                return products;
        }

        private TextField nameField;
        private TextField priceField;
        private TextField quantityField;
        private ComboBox<String> categoryBox;
        private ComboBox<String> priceUnitBox;
        private ComboBox<String> quantityUnitBox;
        private TextArea descriptionArea;
        private ImageView imagePreview;
        private Label imageStatus;
        private File selectedImage;
        private Button addButton;
        private Button cancelButton;

        private ScrollPane scrollPane;

        public ScrollPane getContent() {
                BorderPane page = new BorderPane();
                page.setStyle("-fx-background-color: #F5F9F6;");

                VBox main = new VBox(22);
                main.setPadding(new Insets(28, 32, 30, 32));

                // Page heading
                Label title = new Label("Add New Product");
                title.setFont(Font.font("Arial", FontWeight.BOLD, 29));
                title.setTextFill(Color.web(TEXT));

                Label subtitle = new Label(
                                "Add your fresh dairy products for customers to discover.");
                subtitle.setFont(Font.font("Arial", 14));
                subtitle.setTextFill(Color.web("#74847B"));

                VBox heading = new VBox(7, title, subtitle);

                // Main form card
                VBox formCard = new VBox(22);
                formCard.setPadding(new Insets(28));
                formCard.setStyle(
                                "-fx-background-color: white;" +
                                                "-fx-background-radius: 18;" +
                                                "-fx-border-color: #E4EEE7;" +
                                                "-fx-border-radius: 18;");

                // Top: form fields and image uploader
                HBox topSection = new HBox(26);
                topSection.setAlignment(Pos.TOP_LEFT);

                VBox leftForm = new VBox(18);
                HBox.setHgrow(leftForm, Priority.ALWAYS);

                nameField = new TextField();
                nameField.setPromptText("e.g. Fresh Cow Milk");
                styleInput(nameField);

                categoryBox = new ComboBox<>(
                                FXCollections.observableArrayList(
                                                "Milk", "Paneer", "Ghee", "Curd",
                                                "Butter", "Cheese", "Buttermilk", "Other"));
                categoryBox.setPromptText("Select product category");
                categoryBox.setMaxWidth(Double.MAX_VALUE);
                styleInput(categoryBox);

                priceField = new TextField();
                priceField.setPromptText("e.g. 60");
                styleInput(priceField);

                priceUnitBox = new ComboBox<>(
                                FXCollections.observableArrayList(
                                                "Per Litre", "Per Kg", "Per 500 g",
                                                "Per 250 g", "Per Piece"));
                priceUnitBox.setValue("Per Litre");
                styleInput(priceUnitBox);

                HBox priceRow = new HBox(12, priceField, priceUnitBox);
                priceRow.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(priceField, Priority.ALWAYS);
                HBox.setHgrow(priceUnitBox, Priority.ALWAYS);

                quantityField = new TextField();
                quantityField.setPromptText("e.g. 50");
                styleInput(quantityField);

                quantityUnitBox = new ComboBox<>(
                                FXCollections.observableArrayList(
                                                "Litre", "Kg", "Gram", "Pieces"));
                quantityUnitBox.setValue("Litre");
                styleInput(quantityUnitBox);

                HBox quantityRow = new HBox(
                                12, quantityField, quantityUnitBox);
                quantityRow.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(quantityField, Priority.ALWAYS);
                HBox.setHgrow(quantityUnitBox, Priority.ALWAYS);

                leftForm.getChildren().addAll(
                                field("Product Name *", nameField),
                                field("Category *", categoryBox),
                                field("Price (₹) *", priceRow),
                                field("Available Quantity *", quantityRow));

                // Image upload card
                VBox uploadCard = new VBox(12);
                uploadCard.setAlignment(Pos.CENTER);
                uploadCard.setPadding(new Insets(18));
                uploadCard.setMinWidth(220);
                uploadCard.setPrefWidth(280);
                uploadCard.setMinHeight(270);
                uploadCard.setStyle(
                                "-fx-background-color: #F9FCFA;" +
                                                "-fx-border-color: #B8D9C6;" +
                                                "-fx-border-style: dashed;" +
                                                "-fx-border-radius: 15;" +
                                                "-fx-background-radius: 15;");

                imagePreview = new ImageView();
                imagePreview.setFitWidth(160);
                imagePreview.setFitHeight(125);
                imagePreview.setPreserveRatio(true);

                Label uploadIcon = new Label("＋");
                uploadIcon.setFont(Font.font("Arial", FontWeight.BOLD, 35));
                uploadIcon.setTextFill(Color.web(GREEN));

                Label uploadTitle = new Label("Upload Product Image");
                uploadTitle.setFont(Font.font("Arial", FontWeight.BOLD, 15));
                uploadTitle.setTextFill(Color.web(DARK_GREEN));

                imageStatus = new Label("PNG, JPG or JPEG");
                imageStatus.setFont(Font.font(12));
                imageStatus.setTextFill(Color.web("#7A8B81"));

                Button uploadButton = new Button("Choose Image");
                styleButton(uploadButton, false);
                uploadButton.setOnAction(e -> chooseImage());

                uploadCard.getChildren().addAll(
                                uploadIcon, imagePreview,
                                uploadTitle, imageStatus, uploadButton);

                topSection.getChildren().addAll(leftForm, uploadCard);

                // Description
                descriptionArea = new TextArea();
                descriptionArea.setPromptText(
                                "Enter product details, freshness, quality and storage information...");
                descriptionArea.setWrapText(true);
                descriptionArea.setPrefRowCount(4);
                descriptionArea.setStyle(
                                "-fx-background-color: white;" +
                                                "-fx-border-color: #DDE8E0;" +
                                                "-fx-border-radius: 10;" +
                                                "-fx-background-radius: 10;" +
                                                "-fx-font-size: 14px;");

                VBox descriptionBox = field(
                                "Product Description *", descriptionArea);

                // Information note
                Label note = new Label(
                                "ⓘ  Please check the price and stock quantity before adding.");
                note.setWrapText(true);
                note.setPadding(new Insets(12));
                note.setMaxWidth(Double.MAX_VALUE);
                note.setStyle(
                                "-fx-background-color: " + LIGHT_GREEN + ";" +
                                                "-fx-background-radius: 10;" +
                                                "-fx-text-fill: " + DARK_GREEN + ";" +
                                                "-fx-font-size: 13px;");

                // Buttons
                cancelButton = new Button("Cancel");
                addButton = new Button("＋  Add Product");

                styleButton(cancelButton, false);
                styleButton(addButton, true);

                cancelButton.setOnAction(e -> clearForm());
                addButton.setOnAction(e -> addProduct());

                HBox buttons = new HBox(12, cancelButton, addButton);
                buttons.setAlignment(Pos.CENTER_RIGHT);

                formCard.getChildren().addAll(
                                topSection, descriptionBox, note, buttons);

                main.getChildren().addAll(heading, formCard);
                page.setCenter(main);

                scrollPane = new ScrollPane(page);
                scrollPane.setFitToWidth(true);
                scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                scrollPane.setStyle(
                                "-fx-background: #F5F9F6;" +
                                                "-fx-background-color: #F5F9F6;");

                return scrollPane;
        }

        private VBox field(String labelText, Node input) {
                Label label = new Label(labelText);
                label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
                label.setTextFill(Color.web(TEXT));

                VBox box = new VBox(8, label, input);
                VBox.setVgrow(input, Priority.NEVER);

                return box;
        }

        private void styleInput(Control control) {
                control.setPrefHeight(43);
                control.setMaxWidth(Double.MAX_VALUE);
                control.setStyle(
                                "-fx-background-color: white;" +
                                                "-fx-border-color: #DDE8E0;" +
                                                "-fx-border-radius: 9;" +
                                                "-fx-background-radius: 9;" +
                                                "-fx-font-size: 14px;");
        }

        private void styleButton(Button button, boolean primary) {
                button.setFont(Font.font("Arial", FontWeight.BOLD, 13));
                button.setPadding(new Insets(13, 22, 13, 22));
                button.setCursor(javafx.scene.Cursor.HAND);

                if (primary) {
                        button.setTextFill(Color.WHITE);
                        button.setStyle(
                                        "-fx-background-color: " + GREEN + ";" +
                                                        "-fx-background-radius: 9;");
                } else {
                        button.setTextFill(Color.web(DARK_GREEN));
                        button.setStyle(
                                        "-fx-background-color: #E5F3E9;" +
                                                        "-fx-background-radius: 9;");
                }
        }

        private void chooseImage() {
                FileChooser chooser = new FileChooser();
                chooser.setTitle("Select Product Image");
                chooser.getExtensionFilters().add(
                                new FileChooser.ExtensionFilter(
                                                "Image Files", "*.png", "*.jpg", "*.jpeg"));

                Window window = scrollPane.getScene() == null
                                ? null
                                : scrollPane.getScene().getWindow();

                File file = chooser.showOpenDialog(window);

                if (file != null) {
                        try {
                                Image image = new Image(file.toURI().toString());

                                if (image.isError()) {
                                        showAlert(
                                                        Alert.AlertType.ERROR,
                                                        "Image Error",
                                                        "This image could not be opened.");
                                        return;
                                }

                                selectedImage = file;
                                imagePreview.setImage(image);
                                imageStatus.setText(file.getName());
                        } catch (Exception ex) {
                                showAlert(
                                                Alert.AlertType.ERROR,
                                                "Image Error",
                                                "Could not load the selected image.");
                        }
                }
        }

        private void addProduct() {
                String name = nameField.getText().trim();
                String category = categoryBox.getValue();
                String priceText = priceField.getText().trim();
                String quantityText = quantityField.getText().trim();
                String priceUnit = priceUnitBox.getValue();
                String quantityUnit = quantityUnitBox.getValue();
                String description = descriptionArea.getText().trim();

                if (name.isEmpty() || category == null ||
                                priceText.isEmpty() || quantityText.isEmpty() ||
                                description.isEmpty()) {

                        showAlert(
                                        Alert.AlertType.WARNING,
                                        "Missing Information",
                                        "Please fill in all required fields.");
                        return;
                }

                double price;
                double quantity;

                try {
                        price = Double.parseDouble(priceText);
                        quantity = Double.parseDouble(quantityText);

                        if (!Double.isFinite(price) || !Double.isFinite(quantity)
                                        || price <= 0 || quantity <= 0) {
                                throw new NumberFormatException();
                        }
                } catch (NumberFormatException ex) {
                        showAlert(
                                        Alert.AlertType.WARNING,
                                        "Invalid Number",
                                        "Price and quantity must be positive numbers.");
                        return;
                }

                Product product = new Product(
                                name,
                                category,
                                price,
                                priceUnit,
                                quantity,
                                quantityUnit,
                                description,
                                selectedImage == null ? null : selectedImage.toURI().toString());

                setSubmitting(true);
                FirestoreProductService service = new FirestoreProductService();

                Task<Boolean> task = new Task<>() {
                        @Override
                        protected Boolean call() {
                                return service.addProduct(product);
                        }
                };

                task.setOnSucceeded(ev -> {
                        setSubmitting(false);
                        if (Boolean.TRUE.equals(task.getValue())) {
                                products.add(product);
                                showAlert(
                                                Alert.AlertType.INFORMATION,
                                                "Product Added",
                                                name + " Firestore मध्ये सेव्ह झालं!");
                                clearForm();
                        } else {
                                showAlert(
                                                Alert.AlertType.ERROR,
                                                "Firestore Error",
                                                "Product Firestore मध्ये सेव्ह होऊ शकलं नाही. Console तपासून पाहा.");
                        }
                });

                task.setOnFailed(ev -> {
                        setSubmitting(false);
                        Throwable ex = task.getException();
                        showAlert(
                                        Alert.AlertType.ERROR,
                                        "Error",
                                        ex != null ? ex.getMessage() : "Could not save product.");
                });

                Thread worker = new Thread(task);
                worker.setDaemon(true);
                worker.start();
        }

        private void setSubmitting(boolean submitting) {
                if (addButton != null) {
                        addButton.setDisable(submitting);
                        addButton.setText(submitting ? "Saving..." : "＋  Add Product");
                }
                if (cancelButton != null) {
                        cancelButton.setDisable(submitting);
                }
        }

        private void clearForm() {
                nameField.clear();
                categoryBox.getSelectionModel().clearSelection();
                priceField.clear();
                quantityField.clear();
                descriptionArea.clear();

                priceUnitBox.setValue("Per Litre");
                quantityUnitBox.setValue("Litre");

                selectedImage = null;
                imagePreview.setImage(null);
                imageStatus.setText("PNG, JPG or JPEG");
        }

        private void showAlert(
                        Alert.AlertType type, String title, String message) {

                Alert alert = new Alert(type);
                alert.setTitle(title);
                alert.setHeaderText(null);
                alert.setContentText(message);
                alert.showAndWait();
        }

        // Product data model shared with MyProduct page.
        public static class Product {
                private final String name;
                private final String category;
                private final double price;
                private final String priceUnit;
                private final double quantity;
                private final String quantityUnit;
                private final String description;
                private final String imagePath;

                public Product(
                                String name,
                                String category,
                                double price,
                                String priceUnit,
                                double quantity,
                                String quantityUnit,
                                String description,
                                String imagePath) {

                        this.name = name;
                        this.category = category;
                        this.price = price;
                        this.priceUnit = priceUnit;
                        this.quantity = quantity;
                        this.quantityUnit = quantityUnit;
                        this.description = description;
                        this.imagePath = imagePath;
                }

                public String getName() {
                        return name;
                }

                public String getCategory() {
                        return category;
                }

                public double getPrice() {
                        return price;
                }

                public String getPriceUnit() {
                        return priceUnit;
                }

                public double getQuantity() {
                        return quantity;
                }

                public String getQuantityUnit() {
                        return quantityUnit;
                }

                public String getDescription() {
                        return description;
                }

                public String getImagePath() {
                        return imagePath;
                }
        }
}