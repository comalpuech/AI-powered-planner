package com.example.pomodoro.dao;

import com.example.pomodoro.model.SessionRecord;
import com.example.pomodoro.model.User;
import com.example.pomodoro.util.Database;
import com.example.pomodoro.util.Session;

import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Persistent, on-demand stats from the database for session records relating to current user
 */

public class SessionRecordDAO {

    public static Connection connection = Database.Connect();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * Gets the number of focus sessions recorded  for the current user
     * @return int of total focus sessions
     */
    public static int getFocusSessionCountForCurrentUser() {
        return getSessionCount("FOCUS");
    }

    /**
     * Gets the number of break sessions for the current user
     * @return int of total break sessions
     */
    public static int getBreakSessionCountForCurrentUser() {
        return getSessionCount("BREAK");
    }

    /**
     * Gets the total focus time for the current user
     * @return double of total focus time (minutes)
     */
    public static double getTotalFocusTimeForCurrentUser() {
        return getTotalTime("FOCUS");
    }

    /**
     * Gets the total break time for the current user
     * @return double of total break time (minutes)
     */
    public static double getTotalBreakTimeForCurrentUser() {
        return getTotalTime("BREAK");
    }

    /**
     * Helper method to count the number of sessions of the given type
     * @param sessionType Break or Focus session type
     * @return int of number of sessions for current user
     */
    private static int getSessionCount(String sessionType) {
        String query = "SELECT COUNT(*) FROM session_records WHERE user_id = ? AND session_type = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, Session.getCurrentUser().getId());
            stmt.setString(2, sessionType);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Helper method to sum the durations of sessions of a given type
     * @param sessionType Break or Focus session type
     * @return double of total time in minutes
     */
    private static double getTotalTime(String sessionType) {
        String query = "SELECT SUM(duration_minutes) FROM session_records WHERE user_id = ? AND session_type = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, Session.getCurrentUser().getId());
            stmt.setString(2, sessionType);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Gets the summed durations per day for the session type (focus or break)
     * @param isFocus either focus or break (!focus)
     * @return map of date strings to total duration in minutes
     */
    public static Map<String, Integer> getDailyDurations(boolean isFocus) {
        String query = "SELECT DATE(startTime) AS session_date, SUM(durationMinutes) " +
                "FROM sessions WHERE userID = ? AND isFocus = ? " +
                "GROUP BY session_date ORDER BY session_date ASC";

        Map<String, Integer> dailyDurations = new LinkedHashMap<>();
        try (Connection conn = Database.Connect();
             PreparedStatement stmt = conn != null ? conn.prepareStatement(query) : null) {

            if (stmt == null) return dailyDurations;

            stmt.setInt(1, Session.getCurrentUser().getId());
            stmt.setInt(2, isFocus ? 1 : 0);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String date = rs.getString("session_date");
                int total = rs.getInt(2);
                dailyDurations.put(date, total);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dailyDurations;
    }

    /**
     * Inserts a new session record into the database
     * @param session the focus or break session that has been completed
     */
    public void insertSession(SessionRecord session) {
        String sql = "INSERT INTO sessions (userID, startTime, durationMinutes, isFocus) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)){

            pstmt.setInt(1, session.getUserID());
            pstmt.setString(2, session.getStartTime().format(FORMATTER));
            pstmt.setLong(3, session.getDuration().toMinutes());
            pstmt.setInt(4, session.isFocus() ? 1 : 0);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads all sessions from the database for the specified user
     *
     * @param userID The ID of the user whose sessions will be loaded
     * @return A list of SessionRecord instances
     */
    public List<SessionRecord> loadSessionsByUserID(int userID) {
        List<SessionRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM sessions WHERE userID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, userID); // Filter by user
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                LocalDateTime startTime = LocalDateTime.parse(rs.getString("startTime"), FORMATTER);
                Duration duration = Duration.ofMinutes(rs.getInt("durationMinutes"));
                boolean isFocus = rs.getInt("isFocus") == 1;

                records.add(new SessionRecord(userID, startTime, duration, isFocus));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }
}

