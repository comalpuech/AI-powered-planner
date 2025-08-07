package com.example.pomodoro.dao;

import com.example.pomodoro.model.Project;
import com.example.pomodoro.util.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Project operations
 */
public class ProjectDAO {

    /**
     * Stores a new project in the database
     */
    public static ProjectResult storeProject(Project project) {
        String sql = "INSERT INTO projects (userID, title, description, colour) VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.Connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            System.out.println("Storing project for userID: " + project.getUserID()); // Debug log

            stmt.setInt(1, project.getUserID());
            stmt.setString(2, project.getTitle());
            stmt.setString(3, project.getDescription());
            stmt.setString(4, project.getColour());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                // Get the generated ID
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    project.setProjectID(generatedKeys.getInt(1));
                }
                return new ProjectResult(true, "Project created successfully", project);
            } else {
                return new ProjectResult(false, "Failed to create project", null);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return new ProjectResult(false, "Database error: " + e.getMessage(), null);
        }
    }

    /**
     * Updates an existing project
     */
    public static ProjectResult updateProject(Project project) {
        String sql = "UPDATE projects SET title = ?, description = ?, colour = ? WHERE id = ?";

        try (Connection conn = Database.Connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, project.getTitle());
            stmt.setString(2, project.getDescription());
            stmt.setString(3, project.getColour());
            stmt.setInt(4, project.getProjectID());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                return new ProjectResult(true, "Project updated successfully", project);
            } else {
                return new ProjectResult(false, "No project found with that ID", null);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return new ProjectResult(false, "Database error: " + e.getMessage(), null);
        }
    }

    /**
     * Deletes a project by ID
     */
    public static boolean deleteProject(int projectId) {
        String sql = "DELETE FROM projects WHERE id = ?";

        try (Connection conn = Database.Connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, projectId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Gets all projects for a specific user
     */
    public static List<Project> getProjectsByUserId(int userId) {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM projects WHERE userID = ? ORDER BY createdAt";

        System.out.println("Getting projects for userID: " + userId); // Debug log

        try (Connection conn = Database.Connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Project project = new Project(
                        rs.getInt("id"),
                        rs.getInt("userID"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("colour")
                );
                projects.add(project);
                System.out.println("Found project: " + project.getTitle() + " for userID: " + project.getUserID());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("Total projects found: " + projects.size());
        return projects;
    }

    /**
     * Gets a project by ID
     */
    public static Project getProjectById(int projectId) {
        String sql = "SELECT * FROM projects WHERE id = ?";

        try (Connection conn = Database.Connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Project(
                        rs.getInt("id"),
                        rs.getInt("userID"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("colour")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Result class for project operations
     */
    public static class ProjectResult {
        private final boolean success;
        private final String message;
        private final Project project;

        public ProjectResult(boolean success, String message, Project project) {
            this.success = success;
            this.message = message;
            this.project = project;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Project getProject() { return project; }
    }
}