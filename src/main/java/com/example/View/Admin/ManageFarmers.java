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
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ManageFarmers {

    private static final String GREEN_DARK = "#103828";
    private static final String GREEN_MID = "#197a57";

    private final ObservableList<Farmer> farmers = FXCollections.observableArrayList();
    private final FirestoreProductService firestoreService = new FirestoreProductService();

    private TableView<Farmer> table;
    private TextField searchField;
    private Label countLabel;
    private Label statusLabel;

    public VBox getContent() {
        VBox page = new VBox(18);
        page.setPadding(new Insets(28, 32, 34, 32));
        page.setStyle("-fx-background-color: #f7faf8; -fx-font-family: 'Poppins', 'Segoe UI', 'Arial', sans-serif;");

        Label heading = new Label("Manage Farmers");
        heading.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK + ";");

        statusLabel = new Label("Loading farmer accounts from Firestore...");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_MID + ";");

        VBox titleBox = new VBox(5, heading, statusLabel);
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(event -> fetchFarmers());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, titleBox, spacer, refreshButton);
        header.setAlignment(Pos.CENTER_LEFT);

        searchField = new TextField();
        searchField.setPromptText("Search by farmer name, UID, email, phone or address...");
        searchField.textProperty().addListener((observable, oldValue, newValue) -> filterFarmers(newValue));

        countLabel = new Label("Farmers: 0");
        countLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + GREEN_DARK + ";");
        HBox toolbar = new HBox(14, searchField, countLabel);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        table = new TableView<>(farmers);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No farmer accounts found."));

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
        table.getColumns().addAll(uidColumn, nameColumn, emailColumn, phoneColumn, addressColumn);
        table.setStyle("-fx-background-color: white; -fx-border-color: #eadcb9; -fx-border-radius: 10;");
        VBox.setVgrow(table, Priority.ALWAYS);

        page.getChildren().addAll(header, toolbar, table);
        fetchFarmers();
        return page;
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
