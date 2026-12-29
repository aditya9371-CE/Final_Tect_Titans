package com.example.View.Farmer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class AboutUs {
    private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
    private static final String FOREST = "#103828";
    private static final String GOLD = "#e3cb98";
    private static final String MUTED = "#53695c";

    private static final String PROJECT_LOGO_PATH = "/assete/logo.jpeg";

    public Parent getContent() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(30, 34, 36, 34));
        content.setMaxWidth(1180);
        content.setStyle("-fx-background-color: transparent; -fx-font-family: " + FONT_FAMILY + ";");

        VBox hero = new VBox(10);
        hero.setPadding(new Insets(30, 34, 30, 34));
        hero.setStyle(
                "-fx-background-color: linear-gradient(to right, #104d37, #197a57, #279c71);" +
                "-fx-background-radius: 22;" +
                "-fx-border-color: " + GOLD + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 22;"
        );
        hero.setEffect(cardShadow());

        Label eyebrow = new Label("MY DAIRY FARM  •  FARMER PORTAL");
        eyebrow.setStyle("-fx-text-fill: #f9eccd; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label title = new Label("About Us");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold;");
        Label introduction = new Label(
                "A dairy farm management application for keeping products, orders, production, and earnings together."
        );
        introduction.setWrapText(true);
        introduction.setStyle("-fx-text-fill: #e6f4eb; -fx-font-size: 14px; -fx-font-weight: bold;");
        hero.getChildren().addAll(eyebrow, title, introduction);

        VBox peopleSection = new VBox(14);
        peopleSection.getChildren().addAll(
                sectionHeading("Mentors & Instructors"),
                mutedText("People who have supported our technical learning and project work.")
        );
        HBox people = new HBox(20,
                profileCard(
                        "Shashi Sir",
                        "Mentor",
                        "His guidance, encouragement, and practical insights helped us improve our programming knowledge and problem-solving skills.",
                        "/assete/aboutusimages/shashisir .jpeg",
                        "Shashi Sir"
                ),
                profileCard(
                        "Sachin Sir",
                        "Instructor",
                        "His teaching and continued support helped us understand programming concepts and apply technical skills to real-world projects.",
                        "/assete/aboutusimages/sachinsir.jpeg",
                        "Sachin Sir"
                )
        );
        HBox.setHgrow(people.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(people.getChildren().get(1), Priority.ALWAYS);
        peopleSection.getChildren().add(people);

        VBox institutionSection = new VBox(14);
        institutionSection.getChildren().addAll(
                sectionHeading("Core2web — Institute"),
                mutedText("A technology training institute focused on technical knowledge and practical programming skills.")
        );
        institutionSection.getChildren().addAll(
                institutionCard(),
                projectTeamCard()
        );

        VBox appInfo = new VBox(14);
        appInfo.setPadding(new Insets(24));
        appInfo.setStyle(cardStyle("#ffffff"));
        appInfo.setEffect(cardShadow());
        appInfo.getChildren().addAll(
                sectionHeading("Application Information"),
                bodyText("My Dairy Farm is a dairy farm management application designed to simplify and digitize everyday dairy business operations."),
                featureLine("Product Management: Manage dairy products, prices, and stock."),
                featureLine("Order Management: Track and manage farmer orders."),
                featureLine("Production Management: Maintain manufacturing and production records."),
                featureLine("Earnings Management: Monitor income and payment details."),
                featureLine("Stock Management: Keep track of product availability."),
                sectionHeading("Our Mission"),
                bodyText("To make dairy farm management easier, faster, and more organized through technology. We aim to reduce manual work, improve operational efficiency, and provide farmers with a simple digital platform."),
                sectionHeading("Our Vision"),
                bodyText("To contribute to the digital transformation of the dairy industry with smart, reliable, and user-friendly solutions that help farmers manage their businesses efficiently.")
        );

        content.getChildren().addAll(hero, peopleSection, institutionSection, appInfo);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        BorderPane page = new BorderPane(scrollPane);
        page.setStyle("-fx-background-color: linear-gradient(to bottom right, #dcebe2, #e7f0ea, #eee6d5);");
        return page;
    }

    private VBox profileCard(
            String name,
            String role,
            String description,
            String resourcePath,
            String accessibleName
    ) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(20));
        card.setStyle(cardStyle("#ffffff"));
        card.setEffect(cardShadow());

        StackPane photo = imageFrame(resourcePath, accessibleName, 190, 210, false);
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-text-fill: " + FOREST + "; -fx-font-size: 19px; -fx-font-weight: bold;");
        card.getChildren().add(photo);
        card.getChildren().add(nameLabel);
        if (role != null && !role.isBlank()) {
            Label roleLabel = new Label(role);
            roleLabel.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            card.getChildren().add(roleLabel);
        }
        Label descriptionLabel = bodyText(description);
        descriptionLabel.setAlignment(Pos.TOP_CENTER);
        card.getChildren().add(descriptionLabel);
        return card;
    }

    private VBox institutionCard() {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(20));
        card.setStyle(cardStyle("#ffffff"));
        card.setEffect(cardShadow());

        HBox row = new HBox(22);
        row.setAlignment(Pos.CENTER_LEFT);
        StackPane logo = imageFrame(
                "/assete/aboutusimages/core2web.jpeg", "Core2web Institute", 160, 150, true
        );
        VBox text = new VBox(7);
        Label name = new Label("Core2web");
        name.setStyle("-fx-text-fill: " + FOREST + "; -fx-font-size: 21px; -fx-font-weight: bold;");
        Label role = new Label("Institute");
        role.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label description = bodyText(
                "Core2web builds practical programming and technical skills through hands-on, industry-oriented learning."
        );
        text.getChildren().addAll(name, role, description);
        row.getChildren().addAll(logo, text);
        card.getChildren().addAll(
                row,
                featureLine("Industry-oriented technical training"),
                featureLine("Hands-on programming and practical learning"),
                featureLine("Software development and problem-solving"),
                featureLine("Real-world project development"),
                featureLine("Career-oriented technical skill development")
        );
        return card;
    }

    private VBox projectTeamCard() {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(20));
        card.setStyle(cardStyle("#ffffff"));
        card.setEffect(cardShadow());

        double logoWidth = 160;
        double logoHeight = 150;
        double gap = 22;

        StackPane projectLogo = imageFrame(PROJECT_LOGO_PATH, "My Dairy Farm Logo", logoWidth, logoHeight, true);

        Label projectName = new Label("My Dairy Farm");
        projectName.setStyle("-fx-text-fill: " + FOREST + "; -fx-font-size: 22px; -fx-font-weight: bold;");

        HBox topRow = new HBox(gap, projectLogo, projectName);
        topRow.setAlignment(Pos.CENTER_LEFT);

        List<String> members = List.of(
                "Onkar dnyandev karche",
                "Aditya vinod bansode",
                "Tushar gajanan awachar",
                "Aditya kumar jadhav"
        );

        VBox namesList = new VBox(8);
        for (String member : members) {
            Label memberLabel = new Label("•  " + member);
            memberLabel.setStyle("-fx-text-fill: " + FOREST + "; -fx-font-size: 15px; -fx-font-weight: bold;");
            namesList.getChildren().add(memberLabel);
        }

        // Indent members past the logo width so they sit underneath the project name
        HBox namesRow = new HBox(gap);
        namesRow.setAlignment(Pos.TOP_LEFT);
        StackPane spacer = new StackPane();
        spacer.setPrefWidth(logoWidth);
        spacer.setMinWidth(logoWidth);
        spacer.setMaxWidth(logoWidth);
        namesRow.getChildren().addAll(spacer, namesList);

        card.getChildren().addAll(topRow, namesRow);
        return card;
    }

    private StackPane imageFrame(
            String resourcePath,
            String accessibleName,
            double width,
            double height,
            boolean logo
    ) {
        StackPane frame = new StackPane();
        frame.setAlignment(Pos.CENTER);
        frame.setPrefSize(width, height);
        frame.setMinSize(width, height);
        frame.setMaxSize(width, height);
        frame.setStyle(
                "-fx-background-color: " + (logo ? "#17231c" : "#e8f1eb") + ";" +
                "-fx-background-radius: 16;"
        );

        Image image = loadImageWithFallback(resourcePath);
        if (image == null || image.isError()) {
            System.err.println("About Us image not found or failed: " + resourcePath);
            frame.getChildren().add(fallbackLabel(accessibleName));
            return frame;
        }

        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(width - 10);
        imageView.setFitHeight(height - 10);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setAccessibleText(accessibleName);
        Rectangle clip = new Rectangle(width - 10, height - 10);
        clip.setArcWidth(14);
        clip.setArcHeight(14);
        imageView.setClip(clip);
        frame.getChildren().add(imageView);
        return frame;
    }

    private Image loadImageWithFallback(String resourcePath) {
        URL imageUrl = getClass().getResource(resourcePath);
        if (imageUrl != null) {
            Image img = new Image(imageUrl.toExternalForm());
            if (!img.isError()) return img;
        }

        String rel = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        Path[] diskCandidates = {
                Paths.get(rel),
                Paths.get("src/main/resources", rel),
                Paths.get("resources", rel),
                Paths.get("target/classes", rel)
        };
        for (Path p : diskCandidates) {
            if (Files.exists(p)) {
                Image img = new Image(p.toUri().toString());
                if (!img.isError()) return img;
            }
        }
        return null;
    }

    private Label fallbackLabel(String text) {
        Label fallback = new Label(text);
        fallback.setWrapText(true);
        fallback.setAlignment(Pos.CENTER);
        fallback.setPadding(new Insets(12));
        fallback.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        return fallback;
    }

    private Label sectionHeading(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: " + FOREST + "; -fx-font-size: 21px; -fx-font-weight: bold;");
        return label;
    }

    private Label mutedText(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 13px;");
        return label;
    }

    private Label bodyText(String text) {
        Label label = mutedText(text);
        label.setStyle("-fx-text-fill: " + FOREST + "; -fx-font-size: 14px;");
        return label;
    }

    private Label featureLine(String text) {
        Label label = new Label("✓   " + text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        return label;
    }

    private String cardStyle(String background) {
        return "-fx-background-color: " + background + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: " + GOLD + ";" +
                "-fx-border-width: 1.3;" +
                "-fx-border-radius: 18;";
    }

    private DropShadow cardShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(16, 56, 40, 0.11));
        return shadow;
    }
}