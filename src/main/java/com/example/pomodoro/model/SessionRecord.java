package com.example.pomodoro.model;

import java.time.LocalDateTime;
import java.time.Duration;

/**
 * Represents a single completed Pomodoro session (either focus or break).
 */
public class SessionRecord {
    private final LocalDateTime startTime;
    private final Duration duration;
    private final boolean isFocus;
    private final int userID;

    /**
     * Constructs a SessionRecord with the given parameters.
     *
     * @param userID    The ID of the user who completed the session.
     * @param startTime The timestamp marking the start of the session.
     * @param duration  The duration of the session.
     * @param isFocus   True if it was a focus session, false if it was a break.
     */
    public SessionRecord(int userID, LocalDateTime startTime, Duration duration, boolean isFocus) {
        this.userID = userID;
        this.startTime = startTime;
        this.duration = duration;
        this.isFocus = isFocus;
    }

    /**
     * Gets the user ID associated with this session.
     *
     * @return The user ID.
     */
    public int getUserID() {
        return userID;
    }

    /**
     * Gets the start time of the session.
     *
     * @return The session start time.
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * Gets the duration of the session.
     *
     * @return The session duration.
     */
    public Duration getDuration() {
        return duration;
    }

    /**
     * Indicates whether the session was a focus session.
     *
     * @return True if focus, false if break.
     */
    public boolean isFocus() {
        return isFocus;
    }

    /**
     * Represents a summary of session durations (focus and break) for a single date.
     */
    public static class SessionStat {
        private final String date;
        private final int focusMinutesRaw;
        private final int breakMinutesRaw;
        private final String focusTime;
        private final String breakTime;
        private final int sessionCount;
        private final String totalTime;

        /**
         * Constructs a SessionStat for a summary table (e.g., total stats).
         *
         * @param focusTime    Human-readable total focus time (e.g., "1h 20m").
         * @param breakTime    Human-readable total break time.
         * @param sessionCount Total number of sessions.
         * @param totalTime    Human-readable total time (focus + break).
         */
        public SessionStat(String focusTime, String breakTime, int sessionCount, String totalTime) {
            this.date = "";
            this.focusTime = focusTime;
            this.breakTime = breakTime;
            this.sessionCount = sessionCount;
            this.totalTime = totalTime;
            this.focusMinutesRaw = 0;
            this.breakMinutesRaw = 0;
        }

        /**
         * Constructs a SessionStat for a single day, useful for plotting in an area chart.
         *
         * @param date          The date (as String) this stat refers to.
         * @param focusMinutes  Total focus time in minutes.
         * @param breakMinutes  Total break time in minutes.
         */
        public SessionStat(String date, int focusMinutes, int breakMinutes) {
            this.date = date;
            this.focusMinutesRaw = focusMinutes;
            this.breakMinutesRaw = breakMinutes;
            this.focusTime = null;
            this.breakTime = null;
            this.sessionCount = 0;
            this.totalTime = null;
        }

        /** @return The date associated with this stat. */
        public String getDate() { return date; }

        /** @return Raw focus duration in minutes. */
        public int getFocusMinutesRaw() { return focusMinutesRaw; }

        /** @return Raw break duration in minutes. */
        public int getBreakMinutesRaw() { return breakMinutesRaw; }

        /** @return Human-readable focus duration. */
        public String getFocusTime() { return focusTime; }

        /** @return Human-readable break duration. */
        public String getBreakTime() { return breakTime; }

        /** @return Total number of sessions included in this stat. */
        public int getSessionCount() { return sessionCount; }

        /** @return Human-readable total time (focus + break). */
        public String getTotalTime() { return totalTime; }
    }
}
