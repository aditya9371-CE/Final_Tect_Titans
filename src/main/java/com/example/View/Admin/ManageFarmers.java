package com.example.View.Admin;

import com.example.Controller.FirestoreProductService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ManageFarmers {

    private static final String GREEN_DARK = "#103828";
    private static final String GREEN_MID = "#197a57";
    private static final String GOLD_LIGHT = "#eadcb9";
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String[][] ROW_PALETTES = {
            {"#e4f5ec", "#0f5c3e", "#cbead9"},
            {"#fff5dc", "#8a5a08", "#f7e2ad"},
            {"#e5f0fa", "#1b558a", "#cde2f5"},
            {"#f2e9fb", "#5d2e8c", "#dfd0f2"},
            {"#e6f6f4", "#0e665f", "#c9eae6"}
    };

    private final ObservableList<Farmer> farmers = FXCollections.observableArrayList();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private TableView<Farmer> table;
    private TextField searchField;
    private Label countLabel;
    private Label statusLabel;

    public VBox getContent() {
        VBox page = new VBox(18);
        page.setPadding(new Insets(28, 32, 34, 32));
        page.setStyle("-fx-background-color: #f7faf8; -fx-font-family: " + FONT_FAMILY + ";");

        Label eyebrow = new Label("MY DAIRY FARM  •  ADMIN DIRECTORY");
        eyebrow.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK
                + "; -fx-background-color: #fff6dc; -fx-padding: 5 13; -fx-background-radius: 20;"
                + "-fx-border-color: " + GOLD_LIGHT + "; -fx-border-radius: 20;");
        Label heading = new Label("Manage Farmers");
        heading.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK + ";");
        Label subtitle = new Label("Review farmer accounts and their contact and farm details.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_MID + ";");

        statusLabel = new Label("Loading farmer accounts from Firestore...");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_MID + ";");

        VBox titleBox = new VBox(5, eyebrow, heading, subtitle, statusLabel);
        Button refreshButton = new Button("↻  Refresh");
        refreshButton.setStyle("-fx-background-color: " + GREEN_MID + "; -fx-text-fill: white;"
                + "-fx-font-weight: bold; -fx-padding: 10 18; -fx-background-radius: 10;"
                + "-fx-border-color: " + GOLD_LIGHT + "; -fx-border-radius: 10; -fx-cursor: hand;");
        refreshButton.setOnAction(event -> fetchFarmers());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, titleBox, spacer, refreshButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(22, 28, 22, 28));
        header.setStyle("-fx-background-color: linear-gradient(to right, #c4e6d5, #e3f3ea, #f5e6c4);"
                + "-fx-background-radius: 18; -fx-border-color: " + GOLD_LIGHT
                + "; -fx-border-width: 1.4; -fx-border-radius: 18;");
        header.setEffect(new DropShadow(14, 0, 4, Color.rgb(16, 56, 40, 0.09)));

        searchField = new TextField();
        searchField.setPromptText("Search by farmer name, UID, email, phone or address...");
        searchField.setPrefHeight(44);
        searchField.setStyle("-fx-background-color: white; -fx-border-color: " + GOLD_LIGHT
                + "; -fx-border-radius: 11; -fx-background-radius: 11; -fx-padding: 7 13;"
                + "-fx-font-size: 13px;");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterFarmers(newValue));

        countLabel = new Label("Farmers: 0");
        countLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK
                + "; -fx-background-color: #e5f4eb; -fx-padding: 10 14; -fx-background-radius: 20;");
        HBox toolbar = new HBox(14, searchField, countLabel);
        toolbar.setPadding(new Insets(12, 14, 12, 14));
        toolbar.setStyle("-fx-background-color: #fcfdfb; -fx-background-radius: 14;"
                + "-fx-border-color: " + GOLD_LIGHT + "; -fx-border-radius: 14;");
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        table = new TableView<>(farmers);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No farmer accounts found."));
        table.setFixedCellSize(52);
        table.setPrefHeight(600);
        table.setMinHeight(420);
        table.setMaxHeight(Double.MAX_VALUE);

        TableColumn<Farmer, String> uidColumn = new TableColumn<>("Farmer ID");
        uidColumn.setCellValueFactory(new PropertyValueFactory<>("uid"));
        TableColumn<Farmer, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Farmer, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<Farmer, String> phoneColumn = new TableColumn<>("Phone");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        TableColumn<Farmer, String> addressColumn = new TableColumn<>("Farm Address");
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        stylePaletteColumn(uidColumn, true);
        stylePaletteColumn(nameColumn, false);
        stylePaletteColumn(emailColumn, false);
        stylePaletteColumn(phoneColumn, false);
        stylePaletteColumn(addressColumn, false);
        table.getColumns().addAll(uidColumn, nameColumn, emailColumn, phoneColumn, addressColumn);
        table.setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-background-color: transparent;"
                + "-fx-border-color: transparent; -fx-table-cell-border-color: transparent;");
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox tableCard = new VBox(12, table);
        tableCard.setPadding(new Insets(16));
        tableCard.setStyle("-fx-background-color: #fcfdfb; -fx-background-radius: 18;"
                + "-fx-border-color: " + GOLD_LIGHT + "; -fx-border-width: 1.4; -fx-border-radius: 18;");
        DropShadow shadow = new DropShadow(12, 0, 4, Color.rgb(16, 56, 40, 0.08));
        tableCard.setEffect(shadow);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        page.getChildren().addAll(header, toolbar, tableCard);
        fetchFarmers();
        return page;
    }

    private <T> void stylePaletteColumn(TableColumn<Farmer, T> column, boolean accentText) {
        column.setCellFactory(tableColumn -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }

                int rowIndex = getTableRow() == null ? getIndex() : getTableRow().getIndex();
                boolean selected = getTableRow() != null && getTableRow().isSelected();
                String[] palette = ROW_PALETTES[Math.max(0, rowIndex) % ROW_PALETTES.length];
                setText(String.valueOf(item));
                setAlignment(Pos.CENTER);
                setStyle("-fx-font-family: " + FONT_FAMILY + "; -fx-font-size: 13.5px;"
                        + " -fx-font-weight: bold; -fx-text-fill: "
                        + (accentText ? palette[1] : GREEN_DARK) + "; -fx-background-color: "
                        + (selected ? palette[2] : palette[0])
                        + "; -fx-border-color: transparent transparent #e8dec5 transparent;"
                        + " -fx-border-width: 0 0 1 0; -fx-padding: 8 12;");
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                if (!isEmpty() && getItem() != null) {
                    updateItem(getItem(), false);
                }
            }
        });
    }

    private void fetchFarmers() {
        statusLabel.setText("Loading farmer accounts from Firestore...");
        Task<List<Farmer>> task = new Task<>() {
            @Override
            protected List<Farmer> call() {
                JSONArray documents = firestoreService.fetchUsers();
                if (documents == null) {
                    throw new IllegalStateException("Could not read the users collection.");
                }

                List<Farmer> loaded = new ArrayList<>();
                for (int i = 0; i < documents.length(); i++) {
                    JSONObject document = documents.optJSONObject(i);
                    JSONObject fields = document == null ? null : document.optJSONObject("fields");
                    if (fields == null || !"farmer".equalsIgnoreCase(
                            FirestoreProductService.getStr(fields, "role").trim())) {
                        continue;
                    }

                    String docId = FirestoreProductService.extractDocId(
                            document.optString("name", ""), "");
                    String uid = firstNonBlank(
                            FirestoreProductService.getStr(fields, "uid"),
                            FirestoreProductService.getStr(fields, "farmerUid"),
                            docId
                    );
                    String email = FirestoreProductService.getStr(fields, "email");
                    String name = firstNonBlank(
                            FirestoreProductService.getStr(fields, "name"),
                            email.contains("@") ? email.substring(0, email.indexOf('@')) : "",
                            uid
                    );
                    String phone = firstNonBlank(FirestoreProductService.getStr(fields, "phone"), "-");
                    String address = firstNonBlank(
                            FirestoreProductService.getStr(fields, "address"),
                            FirestoreProductService.getStr(fields, "farmAddress"),
                            "-"
                    );
                    loaded.add(new Farmer(uid, name, emptyFallback(email), phone, address));
                }
                return loaded;
            }
        };

        task.setOnSucceeded(event -> {
            farmers.setAll(task.getValue());
            statusLabel.setText("Loaded " + farmers.size() + " farmer accounts from Firestore.");
            filterFarmers(searchField.getText());
        });
        task.setOnFailed(event -> {
            Throwable error = task.getException();
            statusLabel.setText("Failed to load farmers: "
                    + (error == null || error.getMessage() == null ? "Firestore request failed." : error.getMessage()));
        });

        Thread worker = new Thread(task, "admin-farmers-fetch");
        worker.setDaemon(true);
        worker.start();
    }

    private void filterFarmers(String keyword) {
        if (table == null) return;
        String query = keyword == null ? "" : keyword.trim().toLowerCase();
        if (query.isEmpty()) {
            table.setItems(farmers);
        } else {
            ObservableList<Farmer> filtered = FXCollections.observableArrayList();
            for (Farmer farmer : farmers) {
                if (farmer.uid.toLowerCase().contains(query)
                        || farmer.name.toLowerCase().contains(query)
                        || farmer.email.toLowerCase().contains(query)
                        || farmer.phone.toLowerCase().contains(query)
                        || farmer.address.toLowerCase().contains(query)) {
                    filtered.add(farmer);
                }
            }
            table.setItems(filtered);
        }
        countLabel.setText("Farmers: " + farmers.size());
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) return value.trim();
        }
        return "";
    }

    private static String emptyFallback(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    public static class Farmer {
        private final String uid;
        private final String name;
        private final String email;
        private final String phone;
        private final String address;

        Farmer(String uid, String name, String email, String phone, String address) {
            this.uid = uid;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.address = address;
        }

        public String getUid() { return uid; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getAddress() { return address; }
    }
}
