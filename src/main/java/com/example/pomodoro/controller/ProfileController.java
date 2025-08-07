package com.example.pomodoro.controller;

import com.example.pomodoro.model.User;
import com.example.pomodoro.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller for the profile view.
 * Displays the currently logged-in user's profile information (name and email).
 */
public class ProfileController {

    /**
     * Label to display the user's name.
     */
    @FXML
    private Label nameLabel;

    /**
     * Label to display the user's email address.
     */
    @FXML
    private Label emailLabel;

    /**
     * Initializes the profile view by loading the current user's data from the session.
     * Sets the name and email labels accordingly.
     */
    @FXML
    public void initialize() {
        User user = Session.getCurrentUser();
        if (user != null) {
            nameLabel.setText(user.getName());
            emailLabel.setText(user.getEmail());
        }
    }
}
