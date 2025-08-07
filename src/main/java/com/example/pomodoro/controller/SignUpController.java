package com.example.pomodoro.controller;

import com.example.pomodoro.Pomodoro;
import com.example.pomodoro.util.Session;
import com.example.pomodoro.dao.UserDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the sign-up view.
 * Handles user registration and navigation to the login view.
 */
public class SignUpController {

    /**
     * Text field for user email input.
     */
    @FXML
    private TextField emailField;

    /**
     * Text field for username input.
     */
    @FXML
    private TextField nameField;

    /**
     * Password field for user password input.
     */
    @FXML
    private PasswordField passwordField;

    /**
     * Label to show feedback or error messages during sign-up.
     */
    @FXML
    private Label signupMessageLabel;

    /** Button to trigger the signup view. */
    @FXML
    private Button signupButton;

    /**
     * Button to redirect users back to the login screen.
     */
    @FXML
    private Button loginButton;

    /**
     * Reference to HomeController to allow updating UI after successful sign-up.
     */
    private HomeController homeController;

    /**
     * Sets the HomeController for later use (e.g., refreshing after successful registration).
     *
     * @param homeController The home controller instance.
     */
    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
    }

    /**
     * Initializes the controller. Currently unused but kept for FXML lifecycle compliance.
     */
    @FXML
    private void initialize() {
        signupButton.disableProperty().bind(
                emailField.textProperty().isEmpty()
                .or(passwordField.textProperty().isEmpty())
                        .or(nameField.textProperty().isEmpty()));
        // Attaches listeners to TextFields to remove the highlight styling when focus is lost
        addFocusReset(nameField);
        addFocusReset(emailField);
        addFocusReset(passwordField);
    }

    /**
     * Mouse click handler for all TextFields
     * Highlights the selected TextField with a set border colour and background
     *
     * @param event The action event triggered by the button click.
     */
    @FXML
    private void onTextFieldClicked (javafx.scene.input.MouseEvent event) {
        Object source = event.getSource();
        if (source instanceof TextField clickedField) {

            // Apply highlighted style to the selected text field
            clickedField.setStyle("-fx-border-color: #1c274c; -fx-border-radius: 5px; -fx-background-color: #F3F3F3;");
        }
    }

    @FXML
    private void onSignupButtonHover(javafx.scene.input.MouseEvent event) {
        signupButton.setStyle("-fx-background-color: #D80032;");
    }

    @FXML
    private void onSignupButtonExit(javafx.scene.input.MouseEvent event) {
        signupButton.setStyle("-fx-background-color:#FD3042"); // Reset to default style
    }

    @FXML
    private void onLoginButtonHover(javafx.scene.input.MouseEvent event) {
        loginButton.setStyle("-fx-background-color: #012690;");
    }

    @FXML
    private void onLoginButtonExit(javafx.scene.input.MouseEvent event) {
        loginButton.setStyle("-fx-background-color:#1C274D"); // Reset to default style
    }

    /**
     * Adds a listener to remove custom styles when a TextField loses focus
     *
     * @param field The TextField to attach the listener to
     */
    private void addFocusReset (TextField field) {
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            // If focus is lost, clear the custom style
            if (!newVal) {
                field.setStyle("");
            }
        });
    }

    /**
     * Handles user registration when the register button is clicked.
     * Validates input, registers the user, opens project setup, and logs them in upon success.
     * @param event The action event triggered by the button click
     */
    @FXML
    private void onRegisterButtonClick(ActionEvent event) throws IOException {
        String email = emailField.getText().trim();
        String name = nameField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || name.isEmpty() || password.isEmpty()) {
            signupMessageLabel.setText("Please fill in all fields.");
            return;
        }

        if (!UserDAO.validateEmail(email)) {
            signupMessageLabel.setText("Please enter a valid email address.");
            return;
        }

        UserDAO.signInResult registerResult = UserDAO.register(email, name, password);

        if (registerResult.getUser() != null) {
            Session.setCurrentUser(registerResult.getUser());

            int userId = registerResult.getUser().getId();

            // Disable the signup form while project setup is open
            signupButton.getScene().getRoot().setDisable(true);

            // Open the project setup modal
            FXMLLoader loader = new FXMLLoader(Pomodoro.class.getResource("project-setup-view.fxml"));
            Scene scene = new Scene(loader.load());
            ProjectSetupController projectSetupController = loader.getController();

            // Pass the HomeController reference
            projectSetupController.setHomeController(homeController);

            Stage projectSetupStage = new Stage();
            projectSetupStage.setTitle("Set Up Your Projects");
            projectSetupStage.setScene(scene);

            // Pass the user ID
            projectSetupController.setUserID(userId);
            // Set the signup window as the owner
            projectSetupStage.initOwner(signupButton.getScene().getWindow());

            projectSetupStage.setOnCloseRequest(closeEvent -> {
                // Re-enable the signup form when project setup closes
                signupButton.getScene().getRoot().setDisable(false);
            });

            // Show and wait for project setup to complete
            projectSetupStage.showAndWait();

            // Refresh the UI and view elements after a users logs in
            if (homeController != null) {
                homeController.refreshAfterLogin();
            }

            // Close the signup window
            Stage signupStage = (Stage) signupButton.getScene().getWindow();
            signupStage.close();
        } else {
            signupMessageLabel.setText(registerResult.getMessage());
        }
    }

    /**
     * Redirects the user to the login screen when the login button is clicked.
     *
     * @param event The action event triggered by the button click.
     * @throws IOException if the login view FXML cannot be loaded.
     */
    @FXML
    private void onLoginRedirectClick(ActionEvent event) throws IOException {
        Stage stage = (Stage) loginButton.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(Pomodoro.class.getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setScene(scene);
    }

}
