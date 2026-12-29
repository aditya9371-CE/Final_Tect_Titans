package com.example.View.TransportWorkspace;

import com.example.Controller.AuthController;
import com.example.Controller.FirestoreProductService;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class TransportWalletPage {

    private final FirestoreProductService firestoreService = new FirestoreProductService();
    private final VBox entries = new VBox(10);
    private final Label balanceLabel = new Label("₹0.00");
    private final Label statusLabel = new Label("Loading wallet...");

    public ScrollPane getContent() {
        Button refresh = new Button("↻  Refresh");
        refresh.setOnAction(e -> loadWallet());

        Label title = new Label("Transport Wallet");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #123426;");
        balanceLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #047857;");
        statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #4d6357;");

        VBox balanceCard = new VBox(8,
                new Label("Available delivery earnings"), balanceLabel, statusLabel);
        balanceCard.setPadding(new Insets(22));
        balanceCard.setStyle("-fx-background-color: #ecfdf5; -fx-border-color: #34d399; -fx-border-radius: 14; -fx-background-radius: 14;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, title, spacer, refresh);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(18, header, balanceCard, new Label("Credited deliveries"), entries);
        content.setPadding(new Insets(26));
        content.setStyle("-fx-background-color: linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5);");
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        loadWallet();
        return scroll;
    }

    private void loadWallet() {
        statusLabel.setText("Loading wallet transactions...");
        entries.getChildren().setAll(new Label("Loading..."));
        String uid = AuthController.Session.getUid();
        if (uid == null || uid.isBlank()) {
            statusLabel.setText("Sign in as a transport user to view wallet transactions.");
            entries.getChildren().clear();
            return;
        }
        Task<List<WalletEntry>> task = new Task<>() {
            @Override
            protected List<WalletEntry> call() {
                JSONArray docs = firestoreService.fetchTransportEarnings();
                if (docs == null) throw new IllegalStateException("Could not load transport earnings from Firestore.");
                List<WalletEntry> result = new ArrayList<>();
                for (int i = 0; i < docs.length(); i++) {
                    JSONObject doc = docs.optJSONObject(i);
                    JSONObject fields = doc == null ? null : doc.optJSONObject("fields");
                    if (fields == null || !uid.equals(FirestoreProductService.getStr(fields, "transportUid"))) continue;
                    String status = FirestoreProductService.getStr(fields, "status");
                    if (!"CREDITED".equalsIgnoreCase(status)) continue;
                    String orderId = FirestoreProductService.getStr(fields, "orderId");
                    String date = FirestoreProductService.getStr(fields, "date");
                    double amount = FirestoreProductService.getNum(fields, "amount");
                    result.add(new WalletEntry(orderId, date, amount));
                }
                return result;
            }
        };
        task.setOnSucceeded(e -> {
            List<WalletEntry> values = task.getValue();
            double balance = values.stream().mapToDouble(WalletEntry::amount).sum();
            balanceLabel.setText("₹" + String.format("%.2f", balance));
            statusLabel.setText(values.size() + " delivered order(s) credited to your wallet.");
            entries.getChildren().clear();
            if (values.isEmpty()) {
                entries.getChildren().add(new Label("No delivery earnings yet."));
                return;
            }
            for (WalletEntry value : values) {
                Label item = new Label(value.orderId() + "   •   " + value.date() + "   •   ₹" + String.format("%.2f", value.amount()));
                item.setMaxWidth(Double.MAX_VALUE);
                item.setPadding(new Insets(14));
                item.setStyle("-fx-background-color: white; -fx-border-color: #cfe0d5; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-weight: bold; -fx-text-fill: #123426;");
                entries.getChildren().add(item);
            }
        });
        task.setOnFailed(e -> {
            statusLabel.setText("Wallet could not be loaded: " + task.getException().getMessage());
            entries.getChildren().clear();
        });
        Thread worker = new Thread(task, "transport-wallet-loader");
        worker.setDaemon(true);
        worker.start();
    }

    private record WalletEntry(String orderId, String date, double amount) {}
}
