package com.example.pomodoro.controller;

import com.example.pomodoro.dao.ProjectDAO;
import com.example.pomodoro.model.Project;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the project setup modal that appears after user signup.
 * Handles displaying project slots progressively and allowing project editing.
 */
public class ProjectSetupController {

    // Project Setup Modal Elements
    @FXML private VBox projectSlot1, projectSlot2, projectSlot3;
    @FXML private Label projectTitle1, projectTitle2, projectTitle3;
    @FXML private Label projectDesc1, projectDesc2, projectDesc3;
    @FXML private Rectangle projectColor1, projectColor2, projectColor3;
    @FXML private Label projectCountLabel;
    @FXML private Button continueButton;

    private HomeController homeController;
    private int userID;
    private List<Project> createdProjects = new ArrayList<>();
    private Stage setupStage;
    private Stage currentCreationModal = null;

    /**
     * Sets the user ID for project creation
     */
    public void setUserID(int userID) {
        this.userID = userID;
        loadExistingProjects();
    }

    /**
     * Sets the home controller reference
     */
    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
    }

    /**
     * Initializes the project setup modal
     */
    @FXML
    private void initialize() {
        Platform.runLater(() -> {
            setupProjectSlots();
            updateProjectCount();
            updateContinueButton(); // Add this line
        });
    }

    /**
     * Loads any existing projects for the user
     */
    private void loadExistingProjects() {
        if (userID > 0) {
            createdProjects = ProjectDAO.getProjectsByUserId(userID);
            Platform.runLater(() -> {
                displayExistingProjects();
                updateProjectCount();
                updateSlotVisibility();
                updateContinueButton(); // Add this line
            });
        }
    }

    /**
     * Displays existing projects in the slots
     */
    private void displayExistingProjects() {
        for (int i = 0; i < createdProjects.size() && i < 3; i++) {
            updateProjectSlot(i + 1, createdProjects.get(i));
        }
    }

    /**
     * Sets up all project slots with proper event handlers and styling
     */
    private void setupProjectSlots() {
        setupSingleProjectSlot(projectSlot1, 1);
        setupSingleProjectSlot(projectSlot2, 2);
        setupSingleProjectSlot(projectSlot3, 3);

        // Initially show only the first slot
        updateSlotVisibility();
    }

    /**
     * Updates slot visibility based on current project count
     * Shows next available slot progressively
     */
    private void updateSlotVisibility() {
        int projectCount = createdProjects.size();

        // Show slots progressively - always show one more than created projects (up to 3)
        projectSlot1.setVisible(true);
        projectSlot1.setManaged(true);

        projectSlot2.setVisible(projectCount >= 1);
        projectSlot2.setManaged(projectCount >= 1);

        projectSlot3.setVisible(projectCount >= 2);
        projectSlot3.setManaged(projectCount >= 2);
    }

    /**
     * Sets up a single project slot with hover effects and click handlers
     */
    private void setupSingleProjectSlot(VBox slot, int slotNumber) {
        if (slot == null) {
            System.err.println("Project slot " + slotNumber + " is null!");
            return;
        }

        slot.setUserData(slotNumber);
        updateSlotClickHandler(slot, slotNumber);

        // Add hover effects
        slot.setOnMouseEntered(e -> {
            String currentStyle = slot.getStyle();
            if (isSlotEmpty(slotNumber)) {
                // Hover effect for empty slots
                if (currentStyle != null && currentStyle.contains("#f8f9fa")) {
                    slot.setStyle(currentStyle.replace("#f8f9fa", "#e8f4fd"));
                }
            } else {
                // Hover effect for filled slots
                if (currentStyle != null && currentStyle.contains("#f0f8ff")) {
                    slot.setStyle(currentStyle.replace("#f0f8ff", "#e6f3ff"));
                }
            }
            slot.setCursor(Cursor.HAND);
        });

        slot.setOnMouseExited(e -> {
            String currentStyle = slot.getStyle();
            if (isSlotEmpty(slotNumber)) {
                // Reset hover for empty slots
                if (currentStyle != null && currentStyle.contains("#e8f4fd")) {
                    slot.setStyle(currentStyle.replace("#e8f4fd", "#f8f9fa"));
                }
            } else {
                // Reset hover for filled slots
                if (currentStyle != null && currentStyle.contains("#e6f3ff")) {
                    slot.setStyle(currentStyle.replace("#e6f3ff", "#f0f8ff"));
                }
            }
            slot.setCursor(Cursor.DEFAULT);
        });
    }

    /**
     * Updates the click handler for a slot based on availability
     */
    private void updateSlotClickHandler(VBox slot, int slotNumber) {
        if (slot == null) return;

        if (isSlotAvailable(slotNumber)) {
            slot.setOnMouseClicked(this::handleSlotClick);
            slot.setCursor(Cursor.HAND);
        } else {
            slot.setOnMouseClicked(null);
            slot.setCursor(Cursor.DEFAULT);
        }
    }

    /**
     * Checks if a slot is available for interaction (create or edit)
     */
    private boolean isSlotAvailable(int slotNumber) {
        return slotNumber <= Math.min(createdProjects.size() + 1, 3);
    }

    /**
     * Checks if a slot is empty (available for creation)
     */
    private boolean isSlotEmpty(int slotNumber) {
        return slotNumber > createdProjects.size();
    }

    /**
     * Gets the project for a given slot number
     */
    private Project getProjectForSlot(int slotNumber) {
        int index = slotNumber - 1;
        if (index >= 0 && index < createdProjects.size()) {
            return createdProjects.get(index);
        }
        return null;
    }

    /**
     * Handles click on any project slot - either create new or edit existing
     */
    @FXML
    private void handleSlotClick(MouseEvent event) {
        // Prevents multiple modals from being created
        if (currentCreationModal != null && currentCreationModal.isShowing()) {
            currentCreationModal.toFront();
            currentCreationModal.requestFocus();
            return;
        }

        VBox clickedSlot = (VBox) event.getSource();
        Object userDataObj = clickedSlot.getUserData();

        int slotNumber;
        if (userDataObj instanceof String) {
            try {
                slotNumber = Integer.parseInt((String) userDataObj);
            } catch (NumberFormatException e) {
                System.err.println("Invalid slot number: " + userDataObj);
                return;
            }
        } else if (userDataObj instanceof Integer) {
            slotNumber = (Integer) userDataObj;
        } else {
            System.err.println("Invalid userData type: " + userDataObj);
            return;
        }

        if (!isSlotAvailable(slotNumber)) {
            System.out.println("Slot " + slotNumber + " is not available");
            return;
        }

        Project existingProject = getProjectForSlot(slotNumber);

        if (existingProject != null) {
            // Edit existing project
            System.out.println("Editing project: " + existingProject.getTitle());
            openProjectEditModal(slotNumber, existingProject);
        } else {
            // Create new project
            System.out.println("Creating new project for slot: " + slotNumber);
            openProjectCreationModal(slotNumber);
        }
    }

    /**
     * Opens the project creation modal for a new project
     */
    private void openProjectCreationModal(int slotNumber) {
        createProjectModal(slotNumber, null, false);
    }

    /**
     * Opens the project edit modal for an existing project
     */
    private void openProjectEditModal(int slotNumber, Project existingProject) {
        createProjectModal(slotNumber, existingProject, true);
    }

    /**
     * Creates the project modal (either for creation or editing)
     */
    private void createProjectModal(int slotNumber, Project existingProject, boolean isEditing) {
        // Create modal stage
        Stage modalStage = new Stage();
        currentCreationModal = modalStage;

        Stage setupStage = (Stage) projectSlot1.getScene().getWindow();
        modalStage.initOwner(setupStage);
        modalStage.initModality(Modality.APPLICATION_MODAL);
        modalStage.setTitle(isEditing ? "Edit Project" : "Create Project - Slot " + slotNumber);

        // Clear the reference when modal closes and refresh
        modalStage.setOnHidden(e -> {
            System.out.println("Modal hidden, clearing reference and refreshing...");
            currentCreationModal = null;
            // Use Platform.runLater to ensure UI updates happen on JavaFX thread
            Platform.runLater(() -> {
                refreshAfterProjectAction();
            });
        });

        // Create form elements programmatically
        VBox mainContainer = new VBox(20);
        mainContainer.setStyle("-fx-background-color: white; -fx-padding: 30;");
        mainContainer.setAlignment(javafx.geometry.Pos.CENTER);

        // Header
        Label headerLabel = new Label(isEditing ? "Edit Project" : "Create New Project");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1c274c;");

        // Project Title
        Label titleLabel = new Label("Project Title");
        titleLabel.setStyle("-fx-font-weight: bold;");
        TextField titleField = new TextField();
        titleField.setPromptText("Enter project title");
        titleField.setStyle("-fx-font-size: 14px; -fx-padding: 8;");
        titleField.setPrefWidth(300);

        // Pre-fill if editing
        if (isEditing && existingProject != null) {
            titleField.setText(existingProject.getTitle());
        }

        // Project Description
        Label descLabel = new Label("Description (Optional)");
        descLabel.setStyle("-fx-font-weight: bold;");
        TextArea descArea = new TextArea();
        descArea.setPromptText("Enter description");
        descArea.setPrefRowCount(3);
        descArea.setMaxHeight(80);
        descArea.setPrefWidth(300);

        // Pre-fill if editing
        if (isEditing && existingProject != null) {
            descArea.setText(existingProject.getDescription());
        }

        // Color Selection
        Label colorLabel = new Label("Choose a Color");
        colorLabel.setStyle("-fx-font-weight: bold;");

        HBox colorBox = new HBox(10);
        colorBox.setAlignment(javafx.geometry.Pos.CENTER);

        String[] colors = {"#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4", "#FECA57", "#FF9FF3", "#A8E6CF", "#DDA0DD"};
        Circle[] colorCircles = new Circle[colors.length];
        final String[] selectedColor = {isEditing && existingProject != null ? existingProject.getColour() : colors[0]};

        for (int i = 0; i < colors.length; i++) {
            Circle circle = new Circle(15);
            circle.setFill(javafx.scene.paint.Color.web(colors[i]));
            circle.setStroke(javafx.scene.paint.Color.web("#333"));

            // Set initial selection
            boolean isSelected = colors[i].equals(selectedColor[0]);
            circle.setStrokeWidth(isSelected ? 3 : 0);

            circle.setCursor(javafx.scene.Cursor.HAND);

            final String color = colors[i];
            circle.setOnMouseClicked(e -> {
                // Reset all circles
                for (Circle c : colorCircles) {
                    if (c != null) c.setStrokeWidth(0);
                }
                // Highlight selected
                circle.setStrokeWidth(3);
                selectedColor[0] = color;
            });

            colorCircles[i] = circle;
            colorBox.getChildren().add(circle);
        }

        // Validation Message
        Label validationLabel = new Label();
        validationLabel.setStyle("-fx-text-fill: red;");
        validationLabel.setVisible(false);

        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #333; -fx-padding: 8 16;");
        cancelBtn.setPrefWidth(100);
        cancelBtn.setOnAction(e -> modalStage.close());

        // Delete button (only for editing)
        Button deleteBtn = null;
        if (isEditing) {
            deleteBtn = new Button("Delete");
            deleteBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-padding: 8 16;");
            deleteBtn.setPrefWidth(100);
            deleteBtn.setOnAction(e -> {
                // Confirm deletion
                Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                confirmAlert.setTitle("Delete Project");
                confirmAlert.setHeaderText("Are you sure?");
                confirmAlert.setContentText("This will permanently delete the project and all associated data.");

                if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                    if (ProjectDAO.deleteProject(existingProject.getProjectID())) {
                        System.out.println("Project deleted successfully!");
                        // Force immediate refresh before closing modal
                        Platform.runLater(() -> {
                            refreshAfterProjectAction();
                        });
                        modalStage.close();
                    } else {
                        validationLabel.setText("Failed to delete project");
                        validationLabel.setVisible(true);
                    }
                }
            });
        }

        Button actionBtn = new Button(isEditing ? "Update Project" : "Create Project");
        actionBtn.setStyle("-fx-background-color: #1c274c; -fx-text-fill: white; -fx-padding: 8 16;");
        actionBtn.setPrefWidth(isEditing ? 130 : 130);

        // Enable/disable action button based on title field
        actionBtn.disableProperty().bind(titleField.textProperty().isEmpty());

        actionBtn.setOnAction(e -> {
            String title = titleField.getText().trim();
            String description = descArea.getText().trim();

            if (title.isEmpty()) {
                validationLabel.setText("Please enter a project title");
                validationLabel.setVisible(true);
                return;
            }

            if (title.length() > 100) {
                validationLabel.setText("Project title must be less than 100 characters");
                validationLabel.setVisible(true);
                return;
            }

            if (isEditing && existingProject != null) {
                // Update existing project
                existingProject.setTitle(title);
                existingProject.setDescription(description.isEmpty() ? "No description provided" : description);
                existingProject.setColour(selectedColor[0]);

                ProjectDAO.ProjectResult result = ProjectDAO.updateProject(existingProject);

                if (result.isSuccess()) {
                    System.out.println("Project updated successfully!");
                    // Force immediate refresh before closing modal
                    Platform.runLater(() -> {
                        refreshAfterProjectAction();
                    });
                    modalStage.close();
                } else {
                    System.err.println("Failed to update project: " + result.getMessage());
                    validationLabel.setText(result.getMessage());
                    validationLabel.setVisible(true);
                }
            } else {
                // Create new project
                Project newProject = new Project(
                        userID,
                        title,
                        description.isEmpty() ? "No description provided" : description,
                        selectedColor[0]
                );

                ProjectDAO.ProjectResult result = ProjectDAO.storeProject(newProject);

                if (result.isSuccess()) {
                    System.out.println("Project created successfully!");
                    modalStage.close();
                } else {
                    System.err.println("Failed to create project: " + result.getMessage());
                    validationLabel.setText(result.getMessage());
                    validationLabel.setVisible(true);
                }
            }
        });

        // Add buttons to container
        if (isEditing && deleteBtn != null) {
            buttonBox.getChildren().addAll(deleteBtn, cancelBtn, actionBtn);
        } else {
            buttonBox.getChildren().addAll(cancelBtn, actionBtn);
        }

        // Add all elements to main container
        mainContainer.getChildren().addAll(
                headerLabel,
                new VBox(5, titleLabel, titleField),
                new VBox(5, descLabel, descArea),
                new VBox(8, colorLabel, colorBox),
                validationLabel,
                buttonBox
        );

        // Create scene and show
        Scene scene = new Scene(mainContainer, 400, isEditing ? 550 : 500);
        modalStage.setScene(scene);
        modalStage.setResizable(false);
        modalStage.centerOnScreen();
        modalStage.showAndWait();
    }

    /**
     * Refreshes the setup modal after a project is created, updated, or deleted
     */
    private void refreshAfterProjectAction() {
        System.out.println("refreshAfterProjectAction called - current thread: " + Thread.currentThread().getName());

        // Reload projects from database
        createdProjects = ProjectDAO.getProjectsByUserId(userID);

        // Update the display
        if (Platform.isFxApplicationThread()) {
            System.out.println("Already on FX thread, updating UI directly");
            updateUIAfterRefresh();
        } else {
            System.out.println("Not on FX thread, using Platform.runLater");
            Platform.runLater(this::updateUIAfterRefresh);
        }
    }

    /**
     * Updates the UI components after refresh
     */
    private void updateUIAfterRefresh() {
        System.out.println("updateUIAfterRefresh called");
        clearAllSlots();
        displayExistingProjects();
        updateProjectCount();
        updateSlotVisibility();
        updateAllSlotHandlers();
        updateContinueButton();
        System.out.println("UI update completed");
    }

    /**
     * Clears all project slots to default state
     */
    private void clearAllSlots() {
        resetProjectSlot(1, projectTitle1, projectDesc1, projectColor1, projectSlot1);
        resetProjectSlot(2, projectTitle2, projectDesc2, projectColor2, projectSlot2);
        resetProjectSlot(3, projectTitle3, projectDesc3, projectColor3, projectSlot3);
    }

    /**
     * Resets a project slot to its default empty state
     */
    private void resetProjectSlot(int slotNumber, Label titleLabel, Label descLabel, Rectangle colorRect, VBox slot) {
        if (titleLabel != null && descLabel != null && colorRect != null && slot != null) {
            titleLabel.setText("Add Project");
            descLabel.setText("Click to create");
            colorRect.setFill(Color.web("#cccccc"));

            // Reset slot styling
            slot.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 15; -fx-border-color: #e0e0e0; -fx-border-radius: 15; -fx-border-width: 2; -fx-padding: 30;");
        }
    }

    /**
     * Updates a project slot with project information
     */
    private void updateProjectSlot(int slotNumber, Project project) {
        System.out.println("updateProjectSlot called for slot " + slotNumber + " with project: " + project.getTitle());

        Label titleLabel = null;
        Label descLabel = null;
        Rectangle colorRect = null;
        VBox slot = null;

        // Get the appropriate UI elements for the slot
        switch (slotNumber) {
            case 1:
                titleLabel = projectTitle1;
                descLabel = projectDesc1;
                colorRect = projectColor1;
                slot = projectSlot1;
                break;
            case 2:
                titleLabel = projectTitle2;
                descLabel = projectDesc2;
                colorRect = projectColor2;
                slot = projectSlot2;
                break;
            case 3:
                titleLabel = projectTitle3;
                descLabel = projectDesc3;
                colorRect = projectColor3;
                slot = projectSlot3;
                break;
        }

        // Update the slot with project data
        if (titleLabel != null && descLabel != null && colorRect != null && slot != null) {
            System.out.println("Updating UI elements for slot " + slotNumber);

            titleLabel.setText(project.getTitle());

            String description = project.getDescription();
            if (description.length() > 30) {
                description = description.substring(0, 30) + "...";
            }
            descLabel.setText(description);

            try {
                colorRect.setFill(Color.web(project.getColour()));
            } catch (Exception e) {
                System.err.println("Error setting color: " + project.getColour());
                colorRect.setFill(Color.web("#cccccc"));
            }

            // Update slot styling to show it's filled
            slot.setStyle("-fx-background-color: #f0f8ff; -fx-background-radius: 15; -fx-border-color: #e0e0e0; -fx-border-radius: 15; -fx-border-width: 2; -fx-padding: 30;");

            System.out.println("Slot " + slotNumber + " updated successfully");
        } else {
            System.err.println("Some UI elements are null for slot " + slotNumber);
            System.err.println("titleLabel: " + titleLabel + ", descLabel: " + descLabel + ", colorRect: " + colorRect + ", slot: " + slot);
        }
    }

    /**
     * Updates click handlers for all slots based on current state
     */
    private void updateAllSlotHandlers() {
        updateSlotClickHandler(projectSlot1, 1);
        updateSlotClickHandler(projectSlot2, 2);
        updateSlotClickHandler(projectSlot3, 3);
    }

    /**
     * Updates the project count label
     */
    private void updateProjectCount() {
        if (projectCountLabel != null) {
            projectCountLabel.setText(createdProjects.size() + " of 3");
        }
    }

    /**
     * Updates the continue button state based on project count
     */
    private void updateContinueButton() {
        if (continueButton != null) {
            boolean shouldDisable = createdProjects.size() == 0;
            System.out.println("updateContinueButton: project count = " + createdProjects.size() + ", disabling = " + shouldDisable);
            continueButton.setDisable(shouldDisable);
        } else {
            System.err.println("continueButton is null!");
        }
    }

    /**
     * Skips project setup and continues to the main application
     */
    @FXML
    private void skipProjectSetup() {
        continueToApp();
    }

    /**
     * Continues to the main application
     */
    @FXML
    private void continueToApp() {
        if (homeController != null) {
            homeController.refreshAfterLogin();
        }

        // Close this stage
        Stage stage = (Stage) projectCountLabel.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }

    /**
     * Gets the list of created projects
     */
    public List<Project> getCreatedProjects() {
        return new ArrayList<>(createdProjects);
    }

    public void setSetupStage(Stage stage) {
        this.setupStage = stage;
    }
}