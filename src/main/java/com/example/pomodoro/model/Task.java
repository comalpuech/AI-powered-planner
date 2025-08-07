package com.example.pomodoro.model;

import com.example.pomodoro.util.Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user's task with associated metadata and persistence methods.
 */
public class Task {
    private int taskID;
    private int userID;
    private String taskName;
    private String priority;
    private String complexity;
    private LocalDate dueDate;
    private String description;

    /**
     * Constructs a Task instance for retrieving an existing task from the database.
     *
     * @param taskID      Unique ID of the task.
     * @param userID      ID of the user who owns the task.
     * @param taskName    Name/title of the task.
     * @param priority    Priority level (e.g., Low, Medium, High).
     * @param complexity  Complexity of the task.
     * @param dueDate     Due date of the task.
     * @param description Description or notes related to the task.
     */
    public Task(int taskID, int userID, String taskName, String priority, String complexity, LocalDate dueDate, String description) {
        this.taskID = taskID;
        this.userID = userID;
        this.taskName = taskName;
        this.priority = priority;
        this.complexity = complexity;
        this.dueDate = dueDate;
        this.description = description;
    }

    /**
     * Constructs a Task instance for creating a new task to be stored.
     *
     * @param userID      ID of the user who owns the task.
     * @param taskName    Name/title of the task.
     * @param priority    Priority level (e.g., Low, Medium, High).
     * @param complexity  Complexity of the task.
     * @param dueDate     Due date of the task.
     * @param description Description or notes related to the task.
     */
    public Task(int userID, String taskName, String priority, String complexity, LocalDate dueDate, String description) {
        this.userID = userID;
        this.taskName = taskName;
        this.priority = priority;
        this.complexity = complexity;
        this.dueDate = dueDate;
        this.description = description;
    }

    // Getters

    /** @return Unique ID of the task. */
    public int getTaskID() { return taskID; }

    /** @return ID of the user who owns the task. */
    public int getUserID() { return userID; }

    /** @return Name/title of the task. */
    public String getTaskName() { return taskName; }

    /** @return Priority level of the task. */
    public String getPriority() { return priority; }

    /** @return Complexity level of the task. */
    public String getComplexity() { return complexity; }

    /** @return Due date of the task. */
    public LocalDate getDueDate() { return dueDate; }

    /** @return Description or additional notes for the task. */
    public String getDescription() { return description; }

    // Setters

    /** @param taskID Unique ID to set for the task. */
    public void setTaskID(int taskID) { this.taskID = taskID; }

    /** @param userID User ID to set. */
    public void setUserID(int userID) { this.userID = userID; }

    /** @param taskName Name/title to set for the task. */
    public void setTaskName(String taskName) { this.taskName = taskName; }

    /** @param priority Priority level to set. */
    public void setPriority(String priority) { this.priority = priority; }

    /** @param complexity Complexity level to set. */
    public void setComplexity (String complexity) { this.complexity = complexity; }

    /** @param dueDate Due date to set. */
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    /** @param description Description or notes to set for the task. */
    public void setDescription(String description) { this.description = description; }

    /**
     * Stores a new task in the database.
     *
     * @param task Task object to be stored.
     * @return True if the task was successfully inserted, false otherwise.
     */
    public static boolean storeTask(Task task) {
        Connection conn = Database.Connect();

        String sql = "INSERT INTO task(userID, taskName, priority, complexity, dueDate, description) VALUES(?,?,?,?,?,?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, task.getUserID());
            pstmt.setString(2, task.getTaskName());
            pstmt.setString(3, task.getPriority());
            pstmt.setString(4, task.getComplexity());
            pstmt.setString(5, task.getDueDate().toString());
            pstmt.setString(6, task.getDescription());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Deletes the current task from the database.
     *
     * @return True if the task was successfully deleted, false otherwise.
     */
    public boolean deleteTask() {
        Connection conn = Database.Connect();
        String sql = "DELETE FROM task WHERE taskID = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, this.getTaskID());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves a list of events associated with this task from the database.
     *
     * @return A list of Event objects related to this task.
     */
    public List<Event> getEvents() {
        List<Event> events = new ArrayList<>();
        Connection conn = Database.Connect();

        String sql = "SELECT * FROM event WHERE taskID = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, this.getTaskID());

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int eventID = rs.getInt("eventID");
                int taskID = rs.getInt("taskID");
                String eventName = rs.getString("eventName");

                LocalDate date = LocalDate.parse(rs.getString("date"), DateTimeFormatter.ISO_LOCAL_DATE);
                LocalTime startTime = LocalTime.parse(rs.getString("startTime"), DateTimeFormatter.ISO_LOCAL_TIME);
                LocalTime endTime = LocalTime.parse(rs.getString("endTime"), DateTimeFormatter.ISO_LOCAL_TIME);

                events.add(new Event(eventID, taskID, eventName, date, startTime, endTime));
            }
            return events;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
