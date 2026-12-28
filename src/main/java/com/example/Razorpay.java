package com.example;

import com.example.Controller.AuthController;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.json.JSONArray;
import org.json.JSONObject;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

public class Razorpay {

    // private static final String DEFAULT_KEY_ID = "rzp_test_UEn0byK9Af6Fak";
    // private static final String DEFAULT_KEY_SECRET = "c16shkIM3u1tYN9tvNbAZYAE";
    // private static final String PAYMENT_LINKS_URL = "https://api.razorpay.com/v1/payment_links";

    private static final String DEFAULT_KEY_ID = "rzp_test_UH2lCE4pShseF3";
    private static final String DEFAULT_KEY_SECRET = "A2JkhVxf72zlnTtpzmR9pG1h";
    private static final String PAYMENT_LINKS_URL = "https://api.razorpay.com/v1/payment_links";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public record PaymentLinkResult(String id, String shortUrl, String status) {}

    private static String resolveKeyId() {
        String env = System.getenv("RAZORPAY_KEY_ID");
        if (env != null && !env.isBlank()) return env.trim();
        String prop = System.getProperty("razorpay.key.id");
        return (prop == null || prop.isBlank()) ? DEFAULT_KEY_ID : prop.trim();
    }

    private static String resolveKeySecret() {
        String env = System.getenv("RAZORPAY_KEY_SECRET");
        if (env != null && !env.isBlank()) return env.trim();
        String prop = System.getProperty("razorpay.key.secret");
        return (prop == null || prop.isBlank()) ? DEFAULT_KEY_SECRET : prop.trim();
    }

    private static String resolveCustomerContact() {
        String env = System.getenv("RAZORPAY_CUSTOMER_CONTACT");
        if (env != null && !env.isBlank()) return env.trim();
        String prop = System.getProperty("razorpay.customer.contact");
        return (prop == null || prop.isBlank()) ? "" : prop.trim();
    }

    private static String basicAuthHeader() {
        String credentials = resolveKeyId() + ":" + resolveKeySecret();
        return "Basic " + Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    public Parent getView() {

        Label titleLabel = new Label("Razorpay Payment");
        titleLabel.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;"
        );

        Label amountLabel = new Label("Enter Amount (₹)");

        TextField amountField = new TextField();
        amountField.setPromptText("Enter amount");
        amountField.setMaxWidth(320);
        amountField.setStyle(
                "-fx-padding: 12px;" +
                "-fx-font-size: 15px;"
        );

        Button payButton = new Button("Pay Now");
        payButton.setStyle(
                "-fx-background-color: #2563EB;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12px 40px;" +
                "-fx-background-radius: 8px;" +
                "-fx-cursor: hand;"
        );

        payButton.setOnAction(event -> {
            String amountText = amountField.getText();
            if (amountText == null || amountText.trim().isEmpty()) {
                showError("Please enter amount");
                return;
            }

            final double amount;
            try {
                amount = Double.parseDouble(amountText.trim());
            } catch (NumberFormatException e) {
                showError("Amount must be a number");
                return;
            }

            if (amount <= 0) {
                showError("Please enter valid amount");
                return;
            }

            payButton.setDisable(true);
            payButton.setText("Creating Link...");

            Task<PaymentLinkResult> task = new Task<>() {
                @Override
                protected PaymentLinkResult call() throws Exception {
                    PaymentLinkResult result = createPaymentLinkDetails(amount, null, "My Dairy Farm Payment");
                    openInBrowser(result.shortUrl());
                    return result;
                }
            };

            task.setOnSucceeded(ev -> {
                payButton.setDisable(false);
                payButton.setText("Pay Now");
                PaymentLinkResult res = task.getValue();
                if (res != null) {
                    showInfo(
                            "Payment Link Ready",
                            "Link ID: " + res.id() + "\nURL: " + res.shortUrl()
                    );
                }
            });

            task.setOnFailed(ev -> {
                payButton.setDisable(false);
                payButton.setText("Pay Now");
                Throwable ex = task.getException();
                showError(ex != null && ex.getMessage() != null
                        ? ex.getMessage()
                        : "Unable to start payment");
            });

            Thread worker = new Thread(task);
            worker.setDaemon(true);
            worker.start();
        });

        VBox root = new VBox(
                20,
                titleLabel,
                amountLabel,
                amountField,
                payButton
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #F5F7FB;");

        return root;
    }

    public static String startPaymentLink(
            double amount,
            String orderId,
            String description
    ) throws Exception {
        PaymentLinkResult result = createPaymentLinkDetails(amount, orderId, description);
        openInBrowser(result.shortUrl());
        return result.shortUrl();
    }

    public static PaymentLinkResult startPaymentLinkWithResult(
            double amount,
            String orderId,
            String description
    ) throws Exception {
        PaymentLinkResult result = createPaymentLinkDetails(amount, orderId, description);
        openInBrowser(result.shortUrl());
        return result;
    }

    public static String createPaymentLink(
            double amount,
            String orderId,
            String description
    ) throws Exception {
        return createPaymentLinkDetails(amount, orderId, description).shortUrl();
    }

    public static PaymentLinkResult createPaymentLinkDetails(
            double amount,
            String orderId,
            String description
    ) throws Exception {

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }

        long amountInPaise = Math.round(amount * 100);
        if (amountInPaise < 100) {
            throw new IllegalArgumentException("Amount must be at least ₹1.00.");
        }

        String finalDescription = (description == null || description.isBlank())
                ? (orderId == null || orderId.isBlank()
                        ? "My Dairy Farm Payment"
                        : "My Dairy Farm - Order " + orderId)
                : description.trim();

        JSONObject requestBody = new JSONObject();
        requestBody.put("amount", amountInPaise);
        requestBody.put("currency", "INR");
        requestBody.put("description", finalDescription);
        requestBody.put("accept_partial", false);
        requestBody.put("reminder_enable", true);
        requestBody.put("expire_by", Instant.now().plusSeconds(3600).getEpochSecond());

        String uniqueReferenceId = buildUniqueReferenceId(orderId);
        requestBody.put("reference_id", uniqueReferenceId);

        JSONObject notes = new JSONObject();
        if (orderId != null && !orderId.isBlank() && !"N/A".equalsIgnoreCase(orderId)) {
            notes.put("order_id", orderId.trim());
        }
        notes.put("payment_link_ref", uniqueReferenceId);

        String uid = AuthController.Session.getUid();
        if (uid != null && !uid.isBlank()) {
            notes.put("customer_uid", uid.trim());
        }
        requestBody.put("notes", notes);

        String sessionName = AuthController.Session.getName();
        String sessionEmail = AuthController.Session.getEmail();
        String contact = resolveCustomerContact();
        JSONObject customer = new JSONObject();
        if (sessionName != null && !sessionName.isBlank()) {
            customer.put("name", sessionName.trim());
        }
        if (sessionEmail != null && sessionEmail.contains("@")) {
            customer.put("email", sessionEmail.trim());
        }
        if (!contact.isBlank()) {
            customer.put("contact", contact);
        }
        if (!customer.isEmpty()) {
            requestBody.put("customer", customer);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(PAYMENT_LINKS_URL))
                .timeout(Duration.ofSeconds(25))
                .header("Authorization", basicAuthHeader())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        HttpResponse<String> response =
                HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Razorpay Response : " + response.body());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Razorpay Error (" + response.statusCode() + "): " + response.body());
        }

        JSONObject responseJson = new JSONObject(response.body());
        String shortUrl = responseJson.optString("short_url", "");
        if (shortUrl.isBlank()) {
            throw new RuntimeException("Razorpay did not return short_url: " + response.body());
        }

        String id = responseJson.optString("id", "plink_" + System.currentTimeMillis());
        String status = responseJson.optString("status", "created");
        return new PaymentLinkResult(id, shortUrl, status);
    }

    private static String buildUniqueReferenceId(String orderId) {
        String shortUuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String timePart = Long.toString(System.currentTimeMillis(), 36);
        String base = (orderId != null && !orderId.isBlank() && !"N/A".equalsIgnoreCase(orderId))
                ? orderId.trim().replaceAll("[^A-Za-z0-9_-]", "")
                : "MDF";
        if (base.isBlank()) base = "MDF";

        String suffix = "-" + timePart + "-" + shortUuid;
        int maxBaseLen = Math.max(4, 40 - suffix.length());
        if (base.length() > maxBaseLen) {
            base = base.substring(0, maxBaseLen);
        }
        return base + suffix;
    }

    public static String fetchPaymentLinkStatus(String paymentLinkId) throws Exception {
        if (paymentLinkId == null || paymentLinkId.isBlank()) {
            throw new IllegalArgumentException("Payment link ID is required.");
        }
        String encodedId = URLEncoder.encode(paymentLinkId.trim(), StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(PAYMENT_LINKS_URL + "/" + encodedId))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", basicAuthHeader())
                .GET()
                .build();

        HttpResponse<String> response =
                HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new RuntimeException("Razorpay status check failed (" + response.statusCode() + "): " + response.body());
        }

        JSONObject json = new JSONObject(response.body());
        return json.optString("status", "unknown");
    }

    public static boolean isPaymentLinkPaid(String paymentLinkId) throws Exception {
        if (paymentLinkId == null || paymentLinkId.isBlank()) return false;
        String encodedId = URLEncoder.encode(paymentLinkId.trim(), StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(PAYMENT_LINKS_URL + "/" + encodedId))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", basicAuthHeader())
                .GET()
                .build();

        HttpResponse<String> response =
                HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            return false;
        }

        JSONObject json = new JSONObject(response.body());
        if ("paid".equalsIgnoreCase(json.optString("status", ""))) {
            return true;
        }

        JSONArray payments = json.optJSONArray("payments");
        if (payments == null) return false;

        for (int i = 0; i < payments.length(); i++) {
            JSONObject p = payments.optJSONObject(i);
            if (p == null) continue;
            String st = p.optString("status", "").toLowerCase();
            if ("captured".equals(st) || "authorized".equals(st) || "paid".equals(st)) {
                return true;
            }
        }
        return false;
    }

    private static void openInBrowser(String url) {
        try {
            if (url != null && !url.isBlank() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            }
        } catch (Exception e) {
            System.out.println("Could not auto-open browser for URL: " + url + " (" + e.getMessage() + ")");
        }
    }

    private static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Payment Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}