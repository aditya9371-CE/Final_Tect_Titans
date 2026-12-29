package com.example.View.Farmer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.net.URL;

public class AboutUs {
        private static final String FONT_FAMILY = "'Poppins', 'Segoe UI', 'Arial', sans-serif";
        private static final String FOREST = "#103828";
        private static final String GOLD = "#e3cb98";
        private static final String MUTED = "#53695c";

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
                                                "-fx-border-radius: 22;");
                hero.setEffect(cardShadow());

                Label eyebrow = new Label("MY DAIRY FARM  •  FARMER PORTAL");
                eyebrow.setStyle("-fx-text-fill: #f9eccd; -fx-font-size: 12px; -fx-font-weight: bold;");
                Label title = new Label("About Us");
                title.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold;");
                Label introduction = new Label(
                                "A dairy farm management application for keeping products, orders, production, and earnings together.");
                introduction.setWrapText(true);
                introduction.setStyle("-fx-text-fill: #e6f4eb; -fx-font-size: 14px; -fx-font-weight: bold;");
                hero.getChildren().addAll(eyebrow, title, introduction);

                VBox peopleSection = new VBox(14);
                peopleSection.getChildren().addAll(
                                sectionHeading("Mentors & Instructors"),
                                mutedText("People who have supported our technical learning and project work."));
                HBox people = new HBox(20,
                                profileCard(
                                                "Shashi Sir",
                                                "Mentor",
                                                "His guidance, encouragement, and practical insights helped us improve our programming knowledge and problem-solving skills.",
                                                "/assete/aboutusimages/shashisir .jpeg",
                                                "Shashi Sir"),
                                profileCard(
                                                "Sachin Sir",
                                                "Instructor",
                                                "His teaching and continued support helped us understand programming concepts and apply technical skills to real-world projects.",
                                                "/assete/aboutusimages/sachinsir.jpeg",
                                                "Sachin Sir"));
                HBox.setHgrow(people.getChildren().get(0), Priority.ALWAYS);
                HBox.setHgrow(people.getChildren().get(1), Priority.ALWAYS);
                peopleSection.getChildren().add(people);

                VBox institutionSection = new VBox(14);
                institutionSection.getChildren().addAll(
                                sectionHeading("Core2Web — Institute"),
                                mutedText("A technology training institute focused on technical knowledge and practical programming skills."));
                HBox teamMembers = new HBox(16,
                                teamMemberCard("Aditya Bansode", "AB", "#197a57", "#e3f5ec"),
                                teamMemberCard("Onkar Karche", "OK", "#1d6fa5", "#e5f0fa"),
                                teamMemberCard("Tushar Auchar", "TA", "#8a5a08", "#fff5dc"));
                for (javafx.scene.Node member : teamMembers.getChildren()) {
                        HBox.setHgrow(member, Priority.ALWAYS);
                }

                VBox teamSection = new VBox(14,
                                sectionHeading("Project Team"),
                                mutedText("Meet the team members behind My Dairy Farm."));
                teamSection.getChildren().add(teamMembers);

                institutionSection.getChildren().addAll(institutionCard(), teamSection);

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
                                bodyText("To contribute to the digital transformation of the dairy industry with smart, reliable, and user-friendly solutions that help farmers manage their businesses efficiently."));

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
                        String accessibleName) {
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
                                "/assete/aboutusimages/core2web.jpeg", "Core2Web Institute", 160, 150, true);
                VBox text = new VBox(7);
                Label name = new Label("Core2Web");
                name.setStyle("-fx-text-fill: " + FOREST + "; -fx-font-size: 21px; -fx-font-weight: bold;");
                Label role = new Label("Institute");
                role.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 13px; -fx-font-weight: bold;");
                Label description = bodyText(
                                "Core2Web builds practical programming and technical skills through hands-on, industry-oriented learning.");
                text.getChildren().addAll(name, role, description);
                row.getChildren().addAll(logo, text);
                card.getChildren().addAll(
                                row,
                                featureLine("Industry-oriented technical training"),
                                featureLine("Hands-on programming and practical learning"),
                                featureLine("Software development and problem-solving"),
                                featureLine("Real-world project development"),
                                featureLine("Career-oriented technical skill development"));
                return card;
        }

        private VBox teamMemberCard(String name, String initials, String accent, String avatarBackground) {
                Circle avatar = new Circle(34, Color.web(avatarBackground));
                Label initialsLabel = new Label(initials);
                initialsLabel.setStyle("-fx-text-fill: " + accent + "; -fx-font-size: 17px; -fx-font-weight: bold;");
                StackPane avatarBadge = new StackPane(avatar, initialsLabel);

                Label nameLabel = new Label(name);
                nameLabel.setWrapText(true);
                nameLabel.setAlignment(Pos.CENTER);
                nameLabel.setStyle("-fx-text-fill: " + FOREST + "; -fx-font-size: 16px; -fx-font-weight: bold;");
                Label roleLabel = new Label("Project Team Member");
                roleLabel.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;");

                VBox card = new VBox(10, avatarBadge, nameLabel, roleLabel);
                card.setAlignment(Pos.CENTER);
                card.setPadding(new Insets(20, 16, 20, 16));
                card.setMaxWidth(Double.MAX_VALUE);
                card.setStyle(cardStyle("#ffffff"));
                card.setEffect(cardShadow());
                return card;
        }

        private StackPane imageFrame(
                        String resourcePath,
                        String accessibleName,
                        double width,
                        double height,
                        boolean logo) {
                StackPane frame = new StackPane();
                frame.setAlignment(Pos.CENTER);
                frame.setPrefSize(width, height);
                frame.setMinSize(width, height);
                frame.setMaxSize(width, height);
                frame.setStyle(
                                "-fx-background-color: " + (logo ? "#17231c" : "#e8f1eb") + ";" +
                                                "-fx-background-radius: 16;");

                URL imageUrl = getClass().getResource(resourcePath);
                if (imageUrl == null) {
                        System.err.println("About Us image not found: " + resourcePath);
                        frame.getChildren().add(fallbackLabel(accessibleName));
                        return frame;
                }

                Image image = new Image(imageUrl.toExternalForm());
                if (image.isError()) {
                        System.err.println(
                                        "Could not load About Us image " + resourcePath + ": " + image.getException());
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
