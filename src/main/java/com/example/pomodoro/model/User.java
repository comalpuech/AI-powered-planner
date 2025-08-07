package com.example.pomodoro.model;

import com.example.pomodoro.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a user in the Pomodoro application.
 * Holds basic profile information and provides methods to retrieve associated tasks and statistics.
 */
public class User {
    private int id;
    private String email;
    private String password;
    private String name;

    /**
     * Constructs a User instance.
     *
     * @param id       The user's ID.
     * @param email    The user's email address.
     * @param password The user's password.
     * @param name     The user's full name.
     */
    public User(int id, String email, String password, String name) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.name = name;
    }

    /** @return The user's email address. */
    public String getEmail() { return email; }

    /** @return The user's password. */
    public String getPassword() { return password; }

    /** @return The user's full name. */
    public String getName() { return name; }

    /** @return The user's unique ID. */
    public int getId() { return id; }

    /** @param name The new name to assign to the user. */
    public void setName(String name) { this.name = name; }

    /**
     * Retrieves all tasks associated with this user from the database.
     *
     * @return A list of Task objects owned by the user.
     */
    public List<Task> getTasks() {
        List<Task> tasks = new ArrayList<>();
        Connection conn = Database.Connect();

        String sql = "SELECT * FROM task WHERE userID = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, this.getId());

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int taskID = rs.getInt("taskID");
                int userID = rs.getInt("userID");
                String taskName = rs.getString("taskName");
                String priority = rs.getString("priority");
                String complexity = rs.getString("complexity");
                LocalDate dueDate = LocalDate.parse(rs.getString("dueDate"), DateTimeFormatter.ISO_LOCAL_DATE);
                String description = rs.getString("description");

                tasks.add(new Task(taskID, userID, taskName, priority, complexity, dueDate, description));
            }
            return tasks;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Computes a map of event name counts for events that occurred within the past 7 days.
     *
     * @return A map where keys are event names and values are the number of times the event occurred.
     */
    public Map<String, Integer> getWeeklyEventStats() {
        Map<String, Integer> stats = new HashMap<>();
        LocalDate oneWeekAgo = LocalDate.now().minusDays(7);

        for (Task task : getTasks()) {
            for (Event event : task.getEvents()) {
                if (event.getDate().isAfter(oneWeekAgo)) {
                    String eventKey = event.getEventName();
                    stats.put(eventKey, stats.getOrDefault(eventKey, 0) + 1);
                }
            }
        }

        return stats;
    }

    /**
     * Computes a map of event name counts for events that occurred within the past 30 days.
     *
     * @return A map where keys are event names and values are the number of times the event occurred.
     */
    public Map<String, Integer> getMonthlyEventStats() {
        Map<String, Integer> stats = new HashMap<>();
        LocalDate oneMonthAgo = LocalDate.now().minusDays(30);

        for (Task task : getTasks()) {
            for (Event event : task.getEvents()) {
                if (event.getDate().isAfter(oneMonthAgo)) {
                    String eventKey = event.getEventName();
                    stats.put(eventKey, stats.getOrDefault(eventKey, 0) + 1);
                }
            }
        }

        return stats;
    }
}
