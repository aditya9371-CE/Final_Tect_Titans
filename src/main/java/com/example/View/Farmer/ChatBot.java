package com.example.View.Farmer;

import com.example.Controller.GroqChatService;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Set;

/** Floating AI assistant. Place it on top of any layout inside a StackPane. */
public class ChatBot extends VBox {

    
private static final String LOGO_URL = "/assete/aboutusimages/chatbot.jpg";

    private static final String GREEN = "#114e3e";
    private static final String GOLD = "#e3cb98";
    private static final Pattern OPEN_TAG = Pattern.compile("\\[\\[open:(.+?)]]");
    private static final Set<String> PAGES = Set.of(
            "Dashboard", "Profile", "Milk Guide", "Milk Production", "My Product",
            "Add product", "My order", "Earning", "About Us"
    );

    private final Consumer<String> openPage;
    private final Supplier<String> farmData;
    private final GroqChatService chatService = new GroqChatService();

    private final VBox messages = new VBox(10);
    private final ScrollPane scroll = new ScrollPane(messages);
    private final TextField input = new TextField();
    private final Button send = new Button("Send");
    private final VBox window;

    public ChatBot(Consumer<String> openPage, Supplier<String> farmData) {
        super(12);
        this.openPage = openPage;
        this.farmData = farmData;

        window = buildWindow();
        window.setVisible(false);
        window.setManaged(false);

        Button bubble = new Button("💬");
        bubble.setMinSize(62, 62);
        bubble.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-font-size: 25px;" +
                "-fx-background-radius: 31; -fx-border-radius: 31; -fx-border-color: " + GOLD + ";" +
                "-fx-border-width: 2; -fx-cursor: hand;");
        bubble.setTooltip(new Tooltip("Ask Dairy Assistant"));
        FarmerLanguage.apply(bubble.getTooltip());
        bubble.setOnAction(e -> toggle());
       applyLogo(bubble, 66);
          if (bubble.getGraphic() != null) {
          bubble.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-cursor: hand;");
       }
        getChildren().addAll(window, bubble);
        setAlignment(Pos.BOTTOM_RIGHT);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // don't block the page behind
        setPickOnBounds(false);

        addMessage("Namaste! 🐄 I'm your dairy assistant. Ask me about your farm, milk products, or say \"open earnings\".", false);
    }

    /** Shows the image from LOGO_URL; the emoji stays if it can't be loaded. */
    private void applyLogo(Labeled target, double size) {
        if (LOGO_URL.isBlank()) return;
        try {
            javafx.scene.image.Image image = new javafx.scene.image.Image(LOGO_URL.trim());
            if (image.isError()) return;

            javafx.scene.image.ImageView view = new javafx.scene.image.ImageView(image);
            view.setFitWidth(size);
            view.setFitHeight(size);
            view.setSmooth(true);
            view.setClip(new javafx.scene.shape.Circle(size / 2, size / 2, size / 2));
            target.setGraphic(view);
            target.setText(target.getText().replace("💬", "").replace("🤖", "").trim());
        } catch (IllegalArgumentException ex) {
            System.out.println("Chatbot logo not loaded: " + ex.getMessage());
        }
    }

    private VBox buildWindow() {
        Label title = new Label("🤖  Dairy Assistant");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        applyLogo(title, 30);
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Button close = new Button("✕");
        close.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-cursor: hand;");
        close.setOnAction(e -> toggle());
        HBox header = new HBox(title, gap, close);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 14, 12, 16));
        header.setStyle("-fx-background-color: " + GREEN + "; -fx-background-radius: 16 16 0 0;");

        messages.setPadding(new Insets(12));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background: #f4f8f5; -fx-background-color: #f4f8f5;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        messages.heightProperty().addListener((o, a, b) -> scroll.setVvalue(1));

        FlowPane chips = new FlowPane(6, 6);
        chips.setPadding(new Insets(8, 10, 0, 10));
        for (String q : new String[]{"Farm summary", "How to make paneer?", "Add product", "My orders"}) {
            Button chip = new Button(q);
            chip.setStyle("-fx-background-color: #eef5f0; -fx-background-radius: 14; -fx-border-color: " + GOLD +
                    "; -fx-border-radius: 14; -fx-font-size: 12px; -fx-cursor: hand;");
            chip.setOnAction(e -> ask(q));
            chips.getChildren().add(chip);
        }

        input.setPromptText("Type your question...");
        input.setPrefHeight(36);
        HBox.setHgrow(input, Priority.ALWAYS);
        input.setOnAction(e -> ask(input.getText()));
        send.setPrefHeight(36);
        send.setStyle("-fx-background-color: " + GREEN + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        send.setOnAction(e -> ask(input.getText()));
        HBox inputRow = new HBox(8, input, send);
        inputRow.setPadding(new Insets(10));

        VBox box = new VBox(header, scroll, chips, inputRow);
        box.setPrefSize(360, 500);
        box.setMaxSize(360, 500);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-border-radius: 16;" +
                "-fx-border-color: " + GOLD + "; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 20, 0, 0, 6);");
        box.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) toggle();
        });
        FarmerLanguage.apply(box);
        return box;
    }

    private void toggle() {
        boolean show = !window.isVisible();
        window.setVisible(show);
        window.setManaged(show);
        if (show) {
            ScaleTransition pop = new ScaleTransition(Duration.millis(160), window);
            pop.setFromX(0.85);
            pop.setFromY(0.85);
            pop.setToX(1);
            pop.setToY(1);
            pop.play();
            input.requestFocus();
        }
    }

    private Label addMessage(String text, boolean fromUser) {
        Label msg = new Label(text);
        msg.setWrapText(true);
        msg.setMaxWidth(265);
        msg.setMinHeight(Region.USE_PREF_SIZE);
        msg.setPadding(new Insets(9, 12, 9, 12));
        msg.setStyle("-fx-font-size: 13px; -fx-background-radius: 14;" + (fromUser
                ? "-fx-background-color: " + GREEN + "; -fx-text-fill: white;"
                : "-fx-background-color: white; -fx-text-fill: #24312a;"));
        HBox row = new HBox(msg);
        row.setAlignment(fromUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        messages.getChildren().add(row);
        return msg;
    }

    private void ask(String raw) {
        String question = raw == null ? "" : raw.trim();
        if (question.isEmpty() || send.isDisabled()) return;

        input.clear();
        addMessage(question, true);
        Label reply = addMessage("Typing...", false);
        send.setDisable(true);

        Thread worker = new Thread(() -> {
            String answer;
            try {
                answer = chatService.ask(question, farmData.get(), responseLanguage());
            } catch (Exception ex) {
                FarmerLanguage.logError("Farmer assistant request failed", ex);
                answer = "The farmer assistant is unavailable. Check the Groq configuration and try again.";
            }
            String result = answer;
            Platform.runLater(() -> {
                Matcher m = OPEN_TAG.matcher(result);
                String page = m.find() ? m.group(1).trim() : null;
                reply.setText(plainText(OPEN_TAG.matcher(result).replaceAll("")));
                if (page != null && PAGES.contains(page)) {
                    openPage.accept(page);
                }
                send.setDisable(false);
            });
        });
        worker.setDaemon(true);
        worker.start();
    }

    private static String responseLanguage() {
        return switch (FarmerLanguage.getLanguage()) {
            case MARATHI -> "Marathi";
            case HINDI -> "Hindi";
            default -> "the language used by the farmer";
        };
    }

    private static String plainText(String raw) {
        StringBuilder result = new StringBuilder();
        boolean previousWasSpace = true;
        for (int offset = 0; offset < raw.length();) {
            int codePoint = raw.codePointAt(offset);
            offset += Character.charCount(codePoint);
            int type = Character.getType(codePoint);
            boolean isLetterMark = type == Character.NON_SPACING_MARK
                    || type == Character.COMBINING_SPACING_MARK
                    || type == Character.ENCLOSING_MARK;
            if (Character.isLetterOrDigit(codePoint) || isLetterMark) {
                result.appendCodePoint(codePoint);
                previousWasSpace = false;
            } else if (Character.isWhitespace(codePoint) && !previousWasSpace) {
                result.append(' ');
                previousWasSpace = true;
            }
        }
        return result.toString().trim();
    }
}