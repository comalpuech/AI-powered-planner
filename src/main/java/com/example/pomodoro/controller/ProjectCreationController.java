package com.example.pomodoro.controller;

import com.example.pomodoro.dao.ProjectDAO;
import com.example.pomodoro.model.Project;
import com.example.pomodoro.util.Session;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class ProjectCreationController {

    @FXML private TextField projectTitleField;
    @FXML private TextArea projectDescriptionField;
    @FXML private Label selectedColorLabel;
    @FXML private Label validationMessage;
    @FXML private Button createProjectButton;

    // Color circles from FXML
    @FXML private Circle color1;
    @FXML private Circle color2;
    @FXML private Circle color3;
    @FXML private Circle color4;
    @FXML private Circle color5;
    @FXML private Circle color6;
    @FXML private Circle color7;
    @FXML private Circle color8;

    private String selectedColor = "#FF6B6B"; // Default to first color
    private Circle selectedCircle = null;


    @FXML
    public void initialize() {

        // Apply styling
        if (projectTitleField != null) {
            projectTitleField.setStyle("-fx-background-color: lightyellow;");
        }

        if (selectedColorLabel != null) {
            selectedColorLabel.setText("DEBUG: Label is working!");
            selectedColorLabel.setStyle("-fx-background-color: lightgreen;");
        }

        if (createProjectButton != null) {
            createProjectButton.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        }

        // Set default selected color and circle
        selectedColor = "#FF6B6B";
        if (color1 != null) {
            selectedCircle = color1;
            updateColorSelection(color1);
        }

        updateSelectedColorDisplay();

        // Clear validation message
        if (validationMessage != null) {
            validationMessage.setText("");
            validationMessage.setVisible(false);
        }

        // Enable create button when title is provided
        if (createProjectButton != null && projectTitleField != null) {
            createProjectButton.disableProperty().bind(
                    projectTitleField.textProperty().isEmpty()
            );
        }
    }

    /**
     * Handles color selection from circles
     */
    @FXML
    private void selectColor(MouseEvent event) {
        System.out.println("Color selection clicked");
        Circle clickedCircle = (Circle) event.getSource();
        selectedColor = (String) clickedCircle.getUserData();
        selectedCircle = clickedCircle;
        updateColorSelection(clickedCircle);
        updateSelectedColorDisplay();
    }

    /**
     * Updates the visual selection of color circles
     */
    private void updateColorSelection(Circle selectedCircle) {
        // Reset all circles
        Circle[] circles = {color1, color2, color3, color4, color5, color6, color7, color8};
        for (Circle circle : circles) {
            if (circle != null) {
                circle.setStrokeWidth(0);
            }
        }

        // Highlight selected circle
        if (selectedCircle != null) {
            selectedCircle.setStroke(Color.web("#333333"));
            selectedCircle.setStrokeWidth(3);
        }
    }

    /**
     * Updates the selected color label
     */
    private void updateSelectedColorDisplay() {
        if (selectedColorLabel != null) {
            selectedColorLabel.setText("Selected: " + selectedColor);
        }
    }

    /**
     * Creates a new project and updates the setup modal
     */
    @FXML
    private void createProject(ActionEvent event) {

        if (projectTitleField == null || projectDescriptionField == null) {
            System.err.println("Form fields are null!");
            return;
        }

        String title = projectTitleField.getText().trim();
        String description = projectDescriptionField.getText().trim();
        int userID = Session.getCurrentUser().getId();

        // Validation
        if (title.isEmpty()) {
            showValidationError("Please enter a project title");
            return;
        }

        if (title.length() > 100) {
            showValidationError("Project title must be less than 100 characters");
            return;
        }

        if (selectedColor == null) {
            showValidationError("Please select a color");
            return;
        }

        System.out.println("Creating project: " + title + " with color: " + selectedColor);

        // Create new project
        Project newProject = new Project(
                userID,
                title,
                description.isEmpty() ? "No description provided" : description,
                selectedColor
        );

        // Store project in database using DAO
        ProjectDAO.ProjectResult result = ProjectDAO.storeProject(newProject);

        if (result.isSuccess()) {
            System.out.println("Project created successfully!");
            closeModal();
        } else {
            System.err.println("Failed to create project: " + result.getMessage());
            showValidationError(result.getMessage());
        }
    }

    /**
     * Shows validation error message
     */
    private void showValidationError(String message) {
        if (validationMessage != null) {
            validationMessage.setText(message);
            validationMessage.setVisible(true);
        }
        System.err.println("Validation error: " + message);
    }

    @FXML
    private void handleCancel() {
        System.out.println("Cancel clicked");
        closeModal();
    }

    private void closeModal() {
        if (projectTitleField != null) {
            Stage stage = (Stage) projectTitleField.getScene().getWindow();
            if (stage != null) {
                stage.close();
            }
        }
    }
}