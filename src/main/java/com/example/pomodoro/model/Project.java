package com.example.pomodoro.model;

public class Project {
    private int projectID;
    private int userID;
    private String title;
    private String description;
    private String colour;

    /**
     * Constructor for creating a new project (without project ID)
     */
    public Project(int userId, String title, String description, String colour) {
        this(-1, userId, title, description, colour);
    }

    /**
     * Constructor for retrieving existing project (with project ID)
     */
    public Project(int projectId, int userId, String title, String description, String colour) {
        this.projectID = projectId;
        this.userID = userId;
        this.title = title;
        this.description = description;
        this.colour = colour;
    }

    // Getters
    public int getProjectID() { return projectID; }
    public int getUserID() { return userID; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getColour() { return colour; }

    // Setters
    public void setProjectID(int projectID) { this.projectID = projectID; }
    public void setUserID(int userID) { this.userID = userID; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setColour(String colour) { this.colour = colour; }


    @Override
    public String toString() {
        return "Project{" +
                "projectID=" + projectID +
                ", userID=" + userID +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", colour='" + colour + '\'' +
                '}';
    }

}
