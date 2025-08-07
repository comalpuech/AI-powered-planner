package com.example.pomodoro.controller;

import com.example.pomodoro.Pomodoro;
import com.example.pomodoro.util.Database;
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

import static com.example.pomodoro.util.Database.initialiseTables;

/**
 * Controller class responsible for handling user login actions and navigation
 * between login and signup views.
 */
public class LogInController {

    /** Input field for user email. */
    @FXML
    private TextField emailField;

    /** Reference to the HomeController to refresh UI upon login. */
    private HomeController homeController;

    /** Input field for user password. */
    @FXML
    private PasswordField passwordField;

    /** Button to trigger the signup view. */
    @FXML
    private Button signupButton;

    /** Button to login **/
    @FXML
    private Button loginButton;

    /** Label for displaying login feedback messages. */
    @FXML
    private Label loginMessageLabel;

    /**
     * Initializes the controller by connecting to the database.
     * Automatically invoked by the JavaFX framework after the FXML is loaded.
     */
    @FXML
    private void initialize() {
        // Always initialize database connection
        Database.Connect();
        loginButton.disableProperty().bind(
                emailField.textProperty().isEmpty()
                        .or(passwordField.textProperty().isEmpty())
        );
        // Attaches listeners to TextFields to remove the highlight styling when focus is lost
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

    @FXML
    private void onSignupButtonHover(javafx.scene.input.MouseEvent event) {
        signupButton.setStyle("-fx-background-color: #012690;");
    }

    @FXML
    private void onSignupButtonExit(javafx.scene.input.MouseEvent event) {
        signupButton.setStyle("-fx-background-color:#1C274D"); // Reset to default style
    }

    @FXML
    private void onLoginButtonHover(javafx.scene.input.MouseEvent event) {
        loginButton.setStyle("-fx-background-color: #D80032;");
    }

    @FXML
    private void onLoginButtonExit(javafx.scene.input.MouseEvent event) {
        loginButton.setStyle("-fx-background-color:#FD3042"); // Reset to default style
    }

    /**
     * Handles the login button click event.
     * Validates user credentials, sets the session, updates UI, and closes the login window if successful.
     *
     * @param event the action event triggered by clicking the login button
     */
    @FXML
    private void onLoginButtonClick(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            loginMessageLabel.setText("Please fill in both fields.");
            return;
        }

        if (!UserDAO.validateEmail(email)) {
            loginMessageLabel.setText("Please enter a valid email address.");
            return;
        }

        UserDAO.signInResult result = UserDAO.signIn(email, password);

        if (result.getUser() != null) {
            Session.setCurrentUser(result.getUser());
            loginMessageLabel.setText("Login successful! Welcome " + result.getUser().getEmail());
            initialiseTables();

            if (homeController != null) {
                homeController.refreshAfterLogin();
            }

            Stage loginStage = (Stage) emailField.getScene().getWindow();
            loginStage.close();

        } else {
            loginMessageLabel.setText(result.getMessage());
        }
    }

    /**
     * Sets the HomeController reference used to refresh the UI after successful login.
     *
     * @param homeController the home controller instance to notify after login
     */
    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
    }

    /**
     * Handles the signup button click event by loading the signup view.
     * Also passes the home controller to the new controller.
     *
     * @param event the action event triggered by clicking the signup button
     * @throws IOException if loading the FXML fails
     */
    @FXML
    private void onSignupButtonClick(ActionEvent event) throws IOException {
        Stage stage = (Stage) signupButton.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(Pomodoro.class.getResource("signup-view.fxml"));
        Scene scene = new Scene(loader.load());
        SignUpController signUpController = loader.getController();
        signUpController.setHomeController(homeController);

        stage.setTitle("Sign Up");
        stage.setScene(scene);

      //  stage.show();

    }
}
