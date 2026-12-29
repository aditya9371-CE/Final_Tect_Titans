package com.example.View;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;

import java.net.URL;

public class SplashScreen extends Application {

    private static final String BACKGROUND_VIDEO = "/videos/splashscreenvideo.mp4";

    private MediaPlayer mediaPlayer;
    private boolean finished;

    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane();
        if (!loadBackgroundVideo(root, stage)) {
            openNextPage(stage);
            return;
        }

        stage.setTitle("My Dairy Farm");
        stage.setScene(new Scene(root));
        stage.setFullScreen(true);
        stage.setOnCloseRequest(e -> stopBackgroundVideo());
        stage.show();
    }

    private boolean loadBackgroundVideo(StackPane root, Stage stage) {
        URL videoUrl = getClass().getResource(BACKGROUND_VIDEO);
        if (videoUrl == null) {
            System.err.println("Splash video not found: " + BACKGROUND_VIDEO);
            return false;
        }

        try {
            Media media = new Media(videoUrl.toExternalForm());
            MediaPlayer player = new MediaPlayer(media);
            mediaPlayer = player;

            MediaView videoView = new MediaView(player);
            videoView.setPreserveRatio(false);
            videoView.fitWidthProperty().bind(root.widthProperty());
            videoView.fitHeightProperty().bind(root.heightProperty());
            root.getChildren().add(videoView);

            player.setOnReady(() -> fitVideoToScreen(videoView, media, root));
            root.widthProperty().addListener((observable, oldWidth, newWidth) ->
                    fitVideoToScreen(videoView, media, root));
            root.heightProperty().addListener((observable, oldHeight, newHeight) ->
                    fitVideoToScreen(videoView, media, root));

            player.setOnEndOfMedia(() -> openNextPage(stage));
            player.setOnError(() -> {
                System.err.println("Splash video playback failed: " + player.getError());
                openNextPage(stage);
            });
            player.play();
            return true;
        } catch (RuntimeException ex) {
            System.err.println("Splash video could not be played: " + ex.getMessage());
            stopBackgroundVideo();
            return false;
        }
    }

    private void fitVideoToScreen(MediaView videoView, Media media, StackPane root) {
        double videoWidth = media.getWidth();
        double videoHeight = media.getHeight();
        double screenWidth = root.getWidth();
        double screenHeight = root.getHeight();
        if (videoWidth <= 0 || videoHeight <= 0 || screenWidth <= 0 || screenHeight <= 0) {
            return;
        }

        double screenRatio = screenWidth / screenHeight;
        double videoRatio = videoWidth / videoHeight;
        Rectangle2D viewport;
        if (videoRatio > screenRatio) {
            double croppedWidth = videoHeight * screenRatio;
            viewport = new Rectangle2D((videoWidth - croppedWidth) / 2, 0, croppedWidth, videoHeight);
        } else {
            double croppedHeight = videoWidth / screenRatio;
            viewport = new Rectangle2D(0, (videoHeight - croppedHeight) / 2, videoWidth, croppedHeight);
        }
        videoView.setViewport(viewport);
    }

    private void stopBackgroundVideo() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }

    private void openNextPage(Stage stage) {
        if (finished) {
            return;
        }
        finished = true;
        stopBackgroundVideo();
        try {
            new HomePage().start(stage);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
