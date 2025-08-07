package com.example.pomodoro.util;

import com.example.pomodoro.dao.SessionRecordDAO;
import com.example.pomodoro.model.SessionRecord;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Tracks and records completed Pomodoro sessions.
 * Used for analytics and reporting in the stats section.
 */
public class SessionTracker {
    private SessionRecordDAO dao;
    private List<SessionRecord> sessions;

    /**
     * Constructs a new SessionTracker for a specific user.
     *
     * @param dao    The DAO used for retrieving and saving session records.
     * @param userID The user ID for whom to track sessions.
     */
    public SessionTracker(SessionRecordDAO dao, int userID) {
        this.dao = dao;
        this.sessions = dao.loadSessionsByUserID(userID);
    }

    /**
     * Records a completed session to the database and internal list.
     *
     * @param userID    ID of the user who completed the session.
     * @param startTime The start time of the session.
     * @param duration  The duration of the session.
     * @param isFocus   True if it's a focus session, false if break.
     */
    public void logSession(int userID, LocalDateTime startTime, Duration duration, boolean isFocus) {
        SessionRecord record = new SessionRecord(userID, startTime, duration, isFocus);
        dao.insertSession(record);
        sessions.add(record);
    }

    /**
     * Retrieves all recorded sessions.
     *
     * @return A list of all SessionRecord objects.
     */
    public List<SessionRecord> getAllSessions() {
        return new ArrayList<>(sessions); // return a copy
    }

    /**
     * Converts a Duration into a human-readable string (e.g., "1h 25m").
     *
     * @param duration Duration to format.
     * @return A formatted string.
     */
    private String formatDuration(Duration duration) {
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        return String.format("%dh %02dm", hours, minutes);
    }

    /**
     * Gets the total focus time logged for today.
     *
     * @return Total focus duration for today.
     */
    public Duration getFocusTimeToday() {
        LocalDate today = LocalDate.now();
        return getFocusTimeBetween(today, today);
    }

    /**
     * Gets the total focus time over the last 7 days, including today.
     *
     * @return 7-day total focus duration.
     */
    public Duration getFocusTimeLast7Days() {
        LocalDate today = LocalDate.now();
        return getFocusTimeBetween(today.minusDays(6), today);
    }

    /**
     * Gets the total focus time over the last 30 days, including today.
     *
     * @return 30-day total focus duration.
     */
    public Duration getFocusTimeLast30Days() {
        LocalDate today = LocalDate.now();
        return getFocusTimeBetween(today.minusDays(29), today);
    }

    /**
     * Gets the total accumulated focus time since tracking began.
     *
     * @return Total focus duration.
     */
    public Duration getFocusTimeAllTime() {
        return sessions.stream()
                .filter(SessionRecord::isFocus)
                .map(SessionRecord::getDuration)
                .reduce(Duration.ZERO, Duration::plus);
    }

    /**
     * Gets the number of focus sessions completed today.
     *
     * @return Number of today's focus sessions.
     */
    public long getFocusSessionCountToday() {
        LocalDate today = LocalDate.now();
        return countSessionsBetween(today, today, true);
    }

    /**
     * Gets the number of break sessions completed today.
     *
     * @return Number of today's break sessions.
     */
    public long getBreakSessionCountToday() {
        LocalDate today = LocalDate.now();
        return countSessionsBetween(today, today, false);
    }

    /**
     * Calculates total focus time between two dates (inclusive).
     *
     * @param startdate Start date.
     * @param endDate   End date.
     * @return Duration of focus time.
     */
    public Duration getFocusTimeBetween(LocalDate startdate, LocalDate endDate) {
        return sessions.stream()
                .filter(SessionRecord::isFocus)
                .filter(s -> !s.getStartTime().toLocalDate().isBefore(startdate) &&
                        !s.getStartTime().toLocalDate().isAfter(endDate))
                .map(SessionRecord::getDuration)
                .reduce(Duration.ZERO, Duration::plus);
    }

    /**
     * Calculates total break time between two dates (inclusive).
     *
     * @param startDate Start date.
     * @param endDate   End date.
     * @return Duration of break time.
     */
    public Duration getBreakTimeBetween(LocalDate startDate, LocalDate endDate) {
        return sessions.stream()
                .filter(s -> !s.isFocus())
                .filter(s -> !s.getStartTime().toLocalDate().isBefore(startDate) &&
                        !s.getStartTime().toLocalDate().isAfter(endDate))
                .map(SessionRecord::getDuration)
                .reduce(Duration.ZERO, Duration::plus);
    }

    /**
     * Counts the number of sessions (focus or break) between two dates (inclusive).
     *
     * @param startDate Start date.
     * @param endDate   End date.
     * @param isFocus   True for focus sessions, false for break.
     * @return Count of sessions.
     */
    public long countSessionsBetween(LocalDate startDate, LocalDate endDate, boolean isFocus) {
        return sessions.stream()
                .filter(s -> s.isFocus() == isFocus)
                .filter(s -> !s.getStartTime().toLocalDate().isBefore(startDate) &&
                        !s.getStartTime().toLocalDate().isAfter(endDate))
                .count();
    }

    /**
     * Aggregates daily session statistics for focus and break times.
     *
     * @return A map where keys are date strings and values are SessionStat objects.
     */
    public Map<String, SessionRecord.SessionStat> getDailySessionStats() {
        Map<String, SessionRecord.SessionStat> dailyStats = new TreeMap<>();
        for (SessionRecord record : sessions) {
            String date = record.getStartTime().toLocalDate().toString();
            SessionRecord.SessionStat stat = dailyStats.getOrDefault(date, new SessionRecord.SessionStat(date, 0, 0));
            int minutes = (int) record.getDuration().toMinutes();

            if (record.isFocus()) {
                stat = new SessionRecord.SessionStat(date, stat.getFocusMinutesRaw() + minutes, stat.getBreakMinutesRaw());
            } else {
                stat = new SessionRecord.SessionStat(date, stat.getFocusMinutesRaw(), stat.getBreakMinutesRaw() + minutes);
            }

            dailyStats.put(date, stat);
        }
        return dailyStats;
    }

    /**
     * Filters daily session statistics between two given dates.
     *
     * @param start Start date (inclusive).
     * @param end   End date (inclusive).
     * @return A filtered map of session statistics.
     */
    public Map<String, SessionRecord.SessionStat> getDailySessionStats(LocalDate start, LocalDate end) {
        return getDailySessionStats().entrySet().stream()
                .filter(e -> {
                    LocalDate date = LocalDate.parse(e.getKey());
                    return (date.isEqual(start) || date.isAfter(start)) &&
                            (date.isEqual(end) || date.isBefore(end));
                })
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (e1, e2) -> e1, TreeMap::new));
    }

    /**
     * Gets the total number of sessions (focus or break) between two dates.
     *
     * @param start Start date (inclusive).
     * @param end   End date (inclusive).
     * @return Total session count.
     */
    public int getSessionCountBetween(LocalDate start, LocalDate end) {
        return (int) sessions.stream()
                .filter(s -> {
                    LocalDate date = s.getStartTime().toLocalDate();
                    return (date.isEqual(start) || date.isAfter(start)) &&
                            (date.isEqual(end) || date.isBefore(end));
                }).count();
    }
}
