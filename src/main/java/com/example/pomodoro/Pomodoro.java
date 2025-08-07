package com.example.pomodoro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

/**
 * Entry point for the Pomodoro Study Planner JavaFX application.
 * Initializes the primary stage and loads the main home view.
 */
public class Pomodoro extends Application {

    /** Default application window width in pixels. */
    private static final int WIDTH = 1200;

    /** Default application window height in pixels. */
    private static final int HEIGHT = 800;

    /**
     * JavaFX lifecycle method that starts the UI application.
     *
     * @param stage The primary stage for this application.
     * @throws IOException If the FXML file cannot be loaded.
     */
    @Override
    public void start(Stage stage) throws IOException {
        Locale.setDefault(Locale.ENGLISH);
        FXMLLoader fxmlLoader = new FXMLLoader(Pomodoro.class.getResource("home-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), WIDTH, HEIGHT);
        stage.setTitle("Pomodoro Study Planner");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Main method that launches the JavaFX application.
     *
     * @param args Command-line arguments.
     */
    public static void main(String[] args) {
        launch();
    }
}
