package com.example.pomodoro.controller;

import com.example.pomodoro.dao.SessionRecordDAO;
import com.example.pomodoro.model.TimerManager;
import com.example.pomodoro.util.QuoteManager;
import com.example.pomodoro.util.Session;
import com.example.pomodoro.util.SessionTracker;
import com.example.pomodoro.util.Settings;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;
import java.util.Random;
import javafx.animation.PauseTransition;
import javafx.scene.shape.Circle;

/**
 * Controller for the Pomodoro timer view.
 * Manages timer controls, session state transitions, UI updates, and motivational prompts.
 */
public class TimerController {

    /** Buttons to toggle and customise the timer. */
    @FXML
    private Button pauseButton, soundButton, timerSettingsButton;

    /** Associated images for timer controls */
    private static Image pauseImg, playImg, soundOnImg, soundOffImg, timerSettingsImg;

    /** Alarm sound to be played at end of focus session */
    private AudioClip alarmSound;

    /** Pane containing the timer settings UI. */
    @FXML
    private AnchorPane timerSettingsPane;

    @FXML
    private VBox modalContent;

    /* Animate the open and close of the timer settings modal. */
    private FadeTransition fadeIn;
    private FadeTransition fadeOut;

    /** Label displaying the current timer value. */
    @FXML
    private Label timerLabel;

    /** Image showing whether it's focus or break time. */
    @FXML
    private ImageView sessionStatusImg;

    private Image workImg;
    private Image breakImg;


    /** Image showing whether it's focus or break time. */
    @FXML
    private Label sessionStatusLabel;

    /** Label displaying a motivational or welcome quote. */
    @FXML
    private Label tipLabel;

    /** Slider to set focus duration in minutes. */
    @FXML
    private Slider focusSlider;

    /** Slider to set break duration in minutes. */
    @FXML
    private Slider breakSlider;

    /** Progress circle. */
    @FXML
    private Circle progressCircle;

    /** Timeline that updates the timer display every second. */
    private Timeline refresher;

    /** TimerManager singleton handling timer logic. */
    private TimerManager timerManager;

    /** Whether sound is currently enabled. */
    private boolean soundOn = true;

    /** Quote manager for efficient quote delivery */
    private QuoteManager quoteManager;

    /** Random generator for motivational quote selection. */
    private final Random random = new Random();

    /** Circle calculations */
    private final double CIRCLE_CIRCUMFERENCE = 2 * Math.PI * 150; // radius = 150

    /**
     * Creates an ImageView icon with a specified size
     *
     * @param image the image to display
     * @param width desired width
     * @param height desired height
     * @return configured ImageView
     */
    private ImageView createIcon(Image image, double width, double height) {
        ImageView icon = new ImageView(image);
        icon.setFitWidth(width);
        icon.setFitHeight(height);
        icon.setPreserveRatio(true);
        return icon;
    }

    /** Loads all images used in the timer UI */
     private void loadImages() {

         if (!Session.imageCache) {
             System.out.println("Loading images");
             try {
                 // Load session status images
                 workImg = new Image(getClass().getResourceAsStream("/img/notebook-duotone.png"));
                 breakImg = new Image(getClass().getResourceAsStream("/img/coffee-duotone.png"));

                 // Load time control images
                 pauseImg = new Image(getClass().getResourceAsStream("/img/pause-duotone.png"));
                 playImg = new Image(getClass().getResourceAsStream("/img/play-duotone.png"));
                 soundOnImg = new Image(getClass().getResourceAsStream("/img/volume-duotone.png"));
                 soundOffImg = new Image(getClass().getResourceAsStream("/img/volume-muted-duotone.png"));
                 timerSettingsImg = new Image(getClass().getResourceAsStream("/img/tuning-duotone.png"));
                 Session.imageCache = true;

                 setButtonImages();

             } catch (Exception e) {
                 System.err.println("Failed to load images: " + e.getMessage());
                 e.printStackTrace();

             }
         }

     }

    /**
     * Set initial controller images
     */
    private void setButtonImages() {
        if (pauseButton != null && pauseImg != null && playImg != null) {
            pauseButton.setGraphic(createIcon(timerManager.isRunning() ? pauseImg : playImg, 75, 75));
        }
        if (soundButton != null && soundOnImg != null) {
            soundButton.setGraphic(createIcon(soundOnImg, 50, 50));
        }
        if (timerSettingsButton != null && timerSettingsImg != null) {
            timerSettingsButton.setGraphic(createIcon(timerSettingsImg, 50, 50));
        }
    }

    /**
     * Loads the alarm sound, called when the app starts
     */
    public void loadAlarmSound() {
        try {
            String soundPath = getClass().getResource("/sounds/alarm.wav").toExternalForm();
            alarmSound = new AudioClip(soundPath);
        } catch (NullPointerException e) {
            System.err.println("Alarm sound not found");
        }
    }

    /** Prepares fade-in and fade-out animations for the timer modal */
    private void setupModalAnimations() {
        fadeIn = new FadeTransition(Duration.millis(200), timerSettingsPane);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        fadeOut = new FadeTransition(Duration.millis(200), timerSettingsPane);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> timerSettingsPane.setVisible(false));
    }

    /**
     * Opens the timer settings overlay panel.
     */
    @FXML
    private void openTimerSettings() {
        if (!timerSettingsPane.isVisible()) {
            timerSettingsPane.setVisible(true);
            fadeIn.playFromStart();
        }
    }

    /**
     * Closes the timer settings overlay panel.
     */
    @FXML
    private void closeTimerSettings() {
        fadeOut.playFromStart();
    }


/** Dismiss the timer modal by clicking outside */
@FXML
private void handleOverlayClick(MouseEvent event) {
    closeTimerSettings();
}

/** Consume clicks on modal content, preventing the closure of modal */
 @FXML
 private void consumeModalClick(MouseEvent event) {
     event.consume();
 }

 /** Register ESC key to close modal */
 private void closeOnEscape(Scene scene) {
     scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
         if (event.getCode() == KeyCode.ESCAPE && timerSettingsPane.isVisible()) {
             closeTimerSettings();
             event.consume();
         }
     });
 }

/**
 * Starts or pauses the timer when the toggle button is pressed.
 */
@FXML
private void toggleTimer() {
    if (timerManager.isRunning()) {
        timerManager.pauseTimer();
        if (pauseButton != null) {
            pauseButton.setGraphic(createIcon(playImg, 75, 75));
        }
    } else {
        timerManager.startTimer();
        if (pauseButton != null) {
            pauseButton.setGraphic(createIcon(pauseImg, 75, 75));
        }
    }
}

/**
 * Toggles the alarm sound on or off and updates the image accordingly.
 *
 * @param event The mouse event that triggered the toggle.
 */
@FXML
private void toggleSound(MouseEvent event) {
    soundOn = !soundOn;
    if (soundButton != null) {
        Image imageToShow = (soundOn ? soundOnImg : soundOffImg);
        soundButton.setGraphic(createIcon(
                soundOn ? soundOnImg : soundOffImg, 50, 50));
    }
}

    /**
     * Updates the progress circle based on timer progress
     */
    private void updateProgressCircle() {
        if (progressCircle != null) {
            double progress = calculateProgress();
            // Start from full circle (942.48) and reduce as time progresses
            double offset = CIRCLE_CIRCUMFERENCE * (1 - progress);
            progressCircle.setStrokeDashOffset(offset);
        }
    }

    /**
     * Calculates the current progress as a percentage (0.0 to 1.0)
     */
    private double calculateProgress() {
        int totalMinutes = timerManager.isWorkSession() ?
                Settings.getFocusDuration() :
                Settings.getBreakDuration();
        int remainingMinutes = timerManager.getMinutes();
        int remainingSeconds = timerManager.getSeconds();

        double totalSeconds = totalMinutes * 60.0;
        double remainingTotalSeconds = remainingMinutes * 60.0 + remainingSeconds;

        // Progress goes from 0 (start) to 1 (complete)
        return Math.max(0, Math.min(1, (totalSeconds - remainingTotalSeconds) / totalSeconds));
    }

    /**
     * Shows or hides the welcome/motivational quote area based on login status
     * This ensures the quote only appears on the timer view (home screen)
     */
    public void updateQuoteVisibility() {
        if (tipLabel != null) {
            // Always show quotes on timer view, but update content based on login status
            tipLabel.setVisible(true);
            tipLabel.setManaged(true);

            if (Session.getCurrentUser() != null) {
                updateMotivationalLoginQuote();

            } else {
                updateWelcomeQuote();
            }
        }
    }

    /**
     * Updates the timer UI when returning to the timer view
     * Ensures play/pause button shows correct state
     */
    public void refreshTimerDisplay() {
        // Update the play/pause button to reflect current timer state
        if (pauseButton != null && timerManager != null) {
            if (timerManager.isRunning()) {
                pauseButton.setGraphic(createIcon(pauseImg, 75, 75));
            } else {
                pauseButton.setGraphic(createIcon(playImg, 75, 75));
            }
        }

        // Update session status
        if (sessionStatusLabel != null && timerManager != null) {
            sessionStatusLabel.setText(timerManager.isWorkSession() ? "FOCUS" : "BREAK");
        }

        // Update session icon
        if (sessionStatusImg != null && timerManager != null) {
            String imagePath = timerManager.isWorkSession() ? "/img/notebook-duotone.png" : "/img/coffee-duotone.png";
            sessionStatusImg.setImage(new Image(getClass().getResource(imagePath).toExternalForm()));
        }

        // Update timer display
        updateTimerDisplay();
    }

    /**
     * Initializes the timer view and binds UI components.
     * Configures sliders, timer display, and initial quote.
     */
    @FXML
    public void initialize() {

        // Intitialize quote manager
        quoteManager = QuoteManager.getInstance();

        if (Session.getCurrentUser() != null) {
            int userID = Session.getCurrentUser().getId();
            // Set up the session tracker
            SessionRecordDAO dao = new SessionRecordDAO();
            SessionTracker tracker = new SessionTracker(dao,userID);
            timerManager = TimerManager.getInstance();
            TimerManager.getInstance().setSessionTracker(tracker);

        } else {
            timerManager = TimerManager.getInstance();
        }

        setupModalAnimations();
        // Setup ESC handler
        Platform.runLater(() -> {
            Scene scene = timerSettingsPane.getScene();
            if (scene != null) {
                closeOnEscape(scene);
            }
        });

        loadImages();
        loadAlarmSound();
        setupDurationSliders();
        setupSessionSwitchUIUpdates();
        setupRefresher();
        updateTimerDisplay();
    }

    /**
     * Sets up a repeating task to refresh the timer display every second.
     */
    private void setupRefresher() {
        refresher = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            updateTimerDisplay();
        }));
        refresher.setCycleCount(Timeline.INDEFINITE);
        refresher.play();
    }

    /**
     * Sets up the focus and break sliders for the timer settings modal
     */
    private void setupDurationSliders() {
        focusSlider.setMin(5);
        focusSlider.setMax(60);
        focusSlider.setValue(Settings.getFocusDuration());  //Assigns a dynamic focus duration value

        breakSlider.setMin(1);
        breakSlider.setMax(30);
        breakSlider.setValue(Settings.getBreakDuration()); //Assigns a dynamic break duration value

        focusSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            Settings.setFocusDuration(newVal.intValue());
            if (timerManager.isWorkSession() && !timerManager.isRunning()) {
                timerManager.resetTimer(newVal.intValue());
                updateTimerDisplay();
            }
        });

        breakSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            Settings.setBreakDuration(newVal.intValue());
                    if (!timerManager.isWorkSession() && !timerManager.isRunning()) {
                        timerManager.resetTimer(newVal.intValue());
                        updateTimerDisplay();
                    }
        });
    }

    /**
     * Conditionally plays the alarm sound if soundOn true
     */
    public void playAlarm() {
        if ( soundOn && alarmSound != null) {
            alarmSound.setCycleCount(AudioClip.INDEFINITE);
            alarmSound.play();

            // Stop alarm after 3 seconds
            PauseTransition stopAlarm = new PauseTransition(Duration.seconds(3));
            stopAlarm.setOnFinished(e -> alarmSound.stop());
            stopAlarm.play();
        }
    }

    /**
     * Creates a listener to update the label and image inside the timer
     */
    private void setupSessionSwitchUIUpdates() {
        timerManager.setSessionSwitchListener(isFocus -> {
            // Play alarm when switching sessions
            playAlarm();

            // Update label
            sessionStatusLabel.setText(isFocus ? "FOCUS" : "BREAK");

            // Change image
            String imagePath = isFocus ? "/img/notebook-duotone.png" : "/img/coffee-duotone.png";
            sessionStatusImg.setImage(new Image(getClass().getResource(imagePath).toExternalForm()));

            // If transitioning from break session to focus session, reset play img
            if (isFocus) {
                pauseButton.setGraphic(createIcon(playImg, 75, 75));
            }

        });
    }

    /**
     * Updates the visual timer label based on the current timer value.
     */
    private void updateTimerDisplay() {
        if (timerLabel != null) {
            String minuteStr = String.format("%02d", timerManager.getMinutes());
            String secondStr = String.format("%02d", timerManager.getSeconds());
            timerLabel.setText(minuteStr + ":" + secondStr);
        }

        // Animate the timer circle
        updateProgressCircle();
    }

    /**
     * Updates the tip label with a welcome quote.
     * Uses the QuoteManager utility to increase delivery speed
     */
    public void updateWelcomeQuote() {
        if (tipLabel != null) {
            String quote = quoteManager.getNextWelcomeQuote();
            tipLabel.setText(quote);
        }
    }

    /**
     * Updates the tip label with a motivational quote for logged-in users.
     * Uses the QuoteManager utility class
     */
    public void updateMotivationalLoginQuote() {
        if (tipLabel != null) {
            String quote = quoteManager.getNextMotivationalQuote();
            tipLabel.setText(quote);
        }
    }
}
