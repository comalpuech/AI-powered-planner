package com.example.pomodoro.model;

import com.example.pomodoro.util.Session;
import com.example.pomodoro.util.SessionTracker;
import com.example.pomodoro.util.Settings;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.util.function.Consumer;

/**
 * Singleton class that manages the Pomodoro timer logic.
 * Handles time counting, session state (work/break), and provides control methods for the timer.
 * This manager is UI-independent and keeps running even when views are switched.
 */
public class TimerManager {

    /** Singleton instance of TimerManager. */
    private static TimerManager instance;

    /** The JavaFX Timeline used for countdown scheduling. */
    private Timeline timeline;

    /** Flag indicating whether the timer is currently running. */
    private boolean isRunning = false;

    /** Minutes remaining in the current countdown. */
    private int minutes = 25;

    /** Seconds remaining in the current countdown. */
    private int seconds = 0;

    /** Flag indicating if the current session is a work session. */
    private boolean isWorkSession = true;

    /** Handles logging and analytics */
    private SessionTracker sessionTracker;

    /** Returns the session tracker */
    public SessionTracker getSessionTracker() {
        return sessionTracker;
    }

    /** Time the current session started */
    private LocalDateTime sessionStartTime;


    /** Listener to update UI on session change */
    private Consumer<Boolean> onSessionSwitch;

    /**
     * Private constructor to enforce singleton pattern.
     * Initializes the countdown logic.
     */
    private TimerManager() {
        setupTimer();
    }

    /**
     * Retrieves the singleton instance of the TimerManager.
     *
     * @return The single TimerManager instance.
     */
    public static TimerManager getInstance() {
        if (instance == null) {
            instance = new TimerManager();
        }
        return instance;
    }

    /**
     * Sets up the countdown timer with 1-second ticks.
     * Decrements seconds and minutes and stops when time is up.
     */
    private void setupTimer() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (seconds == 0) {
                if (minutes == 0) {
                    stopTimer();

                    return;
                }
                minutes--;
                seconds = 59;
            } else {
                seconds--;
            }
            // UI update hook could go here
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    /**
     * Injects a session tracker that logs completed sessions
     */
    public void setSessionTracker(SessionTracker sessionTracker) {
        this.sessionTracker = sessionTracker;
    }

    /**
     * Sets a listener for when session changes between focus and break
     */
    public void setSessionSwitchListener(Consumer<Boolean> listener) {
        this.onSessionSwitch = listener;
    }

    /**
     * Starts the timer countdown.
     */
    public void startTimer() {
        isRunning = true;
        timeline.play();
        if (sessionStartTime == null) {
            sessionStartTime = LocalDateTime.now(); // captures when session starts
        }
    }

    /**
     * Pauses the timer countdown.
     */
    public void pauseTimer() {
        isRunning = false;
        timeline.pause();
    }

    /**
     * Checks whether the timer is currently running.
     *
     * @return true if running, false otherwise.
     */
    public boolean isRunning() {
        return isRunning;
    }

    /**
     * Checks if the current session is a work session.
     *
     * @return true if it is a work session; false if it's a break.
     */
    public boolean isWorkSession() {
        return isWorkSession;
    }

    /**
     * Gets the current number of minutes remaining.
     *
     * @return Minutes left in the countdown.
     */
    public int getMinutes() {
        return minutes;
    }

    /**
     * Gets the current number of seconds remaining.
     *
     * @return Seconds left in the countdown.
     */
    public int getSeconds() {
        return seconds;
    }

    /**
     * Resets the timer to a specified number of minutes and stops it.
     *
     * @param newMinutes The number of minutes to reset to.
     */
    public void resetTimer(int newMinutes) {
        pauseTimer();
        minutes = newMinutes;
        seconds = 0;
    }

    /**
     * Stops the timer by pausing it. Called when time runs out.
     */
    private void stopTimer() {

        pauseTimer();   // Stop the countdown

        // Log the completed session
        if (sessionStartTime != null && sessionTracker != null && Session.getCurrentUser() != null) {
            java.time.Duration duration = java.time.Duration.between(sessionStartTime, LocalDateTime.now());
            int userId = Session.getCurrentUser().getId();
            sessionTracker.logSession(userId, sessionStartTime, duration, isWorkSession);
        }

        // Reset start time for the next session
        sessionStartTime = null;

        // Toggle session type
        isWorkSession = !isWorkSession;

        // Notify UI to change label + image
        if (onSessionSwitch != null) {
            onSessionSwitch.accept(isWorkSession());
        }

        // Reset and start next session
        if (isWorkSession) {
            resetTimer(Settings.getFocusDuration());

        } else {
            resetTimer(Settings.getBreakDuration());
        }

        // Automatically start break timer
        if (!isWorkSession) startTimer();
    }
}
