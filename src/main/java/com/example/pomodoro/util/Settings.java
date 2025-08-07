package com.example.pomodoro.util;

/**
 * A utility class to hold global user-configurable settings for Pomodoro sessions.
 * This includes the focus session duration and break session duration.
 */
public class Settings {
    private static int focusDuration = 25;
    private static int breakDuration = 5;

    /**
     * Retrieves the current focus session duration.
     *
     * @return The duration in minutes for a focus session.
     */
    public static int getFocusDuration() {
        return focusDuration;
    }

    /**
     * Sets the duration of a focus session.
     *
     * @param minutes Duration in minutes to set for a focus session.
     */
    public static void setFocusDuration(int minutes) {
        focusDuration = minutes;
    }

    /**
     * Retrieves the current break session duration.
     *
     * @return The duration in minutes for a break session.
     */
    public static int getBreakDuration() {
        return breakDuration;
    }

    /**
     * Sets the duration of a break session.
     *
     * @param minutes Duration in minutes to set for a break session.
     */
    public static void setBreakDuration(int minutes) {
        breakDuration = minutes;
    }
}
