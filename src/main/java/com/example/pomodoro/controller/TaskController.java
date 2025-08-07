package com.example.pomodoro.controller;

import com.example.pomodoro.model.Event;
import com.example.pomodoro.model.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import com.example.pomodoro.util.Session;

import java.time.LocalDate;

import static com.example.pomodoro.ai.ollamaQuery.*;
import static com.example.pomodoro.model.Task.storeTask;

/**
 * Controller responsible for handling task creation, validation, and AI-assisted breakdown in the Pomodoro application.
 * Provides support for both manual and smart task submission using AI.
 */
public class TaskController {

    /** Text field for entering the task description. */
    @FXML private TextField descriptionField;

    /** Date picker for selecting the task deadline. */
    @FXML private DatePicker deadlineField;

    /** Combo box for selecting the task priority. */
    @FXML private ComboBox<String> priorityField;

    /** Text field for specifying the estimated duration of the task. */
    @FXML private TextField durationField;

    /** Combo box for selecting the task complexity. */
    @FXML private ComboBox<String> complexityField;

    /** Button to validate and submit the task. */
    @FXML private Button validateButton;

    /** Checkbox indicating whether the task should be divided into study sessions. */
    @FXML private CheckBox divideCheckbox;

    /**
     * Initializes the form and adds listeners to validate fields in real-time.
     * Called automatically after FXML is loaded.
     */
    @FXML
    private void initialize() {
        descriptionField.textProperty().addListener((observable, oldValue, newValue) -> validateForm());
        deadlineField.valueProperty().addListener((observable, oldValue, newValue) -> validateForm());
        priorityField.valueProperty().addListener((observable, oldValue, newValue) -> validateForm());
        durationField.textProperty().addListener((observable, oldValue, newValue) -> validateForm());
        complexityField.valueProperty().addListener((observable, oldValue, newValue) -> validateForm());
    }

    /**
     * Validates whether all form fields are filled out correctly and enables or disables the submit button accordingly.
     */
    private void validateForm() {
        boolean isValid = !descriptionField.getText().isEmpty()
                && deadlineField.getValue() != null
                && priorityField.getValue() != null
                && !durationField.getText().isEmpty()
                && complexityField.getValue() != null;
        validateButton.setDisable(!isValid);
    }

    /**
     * Handles basic task submission without subtask breakdown.
     * Uses AI to analyze and structure task metadata.
     */
    @FXML
    private void handleValidation() {
        try {
            String description = descriptionField.getText();
            String deadline = (deadlineField.getValue() != null) ? deadlineField.getValue().toString() : "";
            String priority = (priorityField.getValue() != null) ? priorityField.getValue() : "";
            String duration = durationField.getText();
            String complexity = (complexityField.getValue() != null) ? complexityField.getValue() : "";

            String result = description + "," + deadline + "," + priority + "," + duration + "," + complexity;
            String aiPrompt = OllamaPrompt(result);
            String aiResponse = query(aiPrompt);

            if (aiResponse != null && !aiResponse.isEmpty()) {
                int userId = Session.getCurrentUser().getId();
                String[] parsedAi = aiResponse.split(",");
                System.out.println(storeTask(new Task(userId, parsedAi[0], priority, complexity, LocalDate.parse(deadline), description)));
            } else {
                System.err.println("AI response was empty or null.");
            }

            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles AI-enhanced task submission, optionally dividing the task into subtasks if checkbox is selected.
     * Communicates user intent to divide using prompt metadata.
     */
    @FXML
    private void handleValidationbis() {
        try {
            String description = descriptionField.getText();
            String deadline = (deadlineField.getValue() != null) ? deadlineField.getValue().toString() : "";
            String priority = (priorityField.getValue() != null) ? priorityField.getValue() : "";
            String duration = durationField.getText();
            String complexity = (complexityField.getValue() != null) ? complexityField.getValue() : "";
            Boolean divideCheck = divideCheckbox.isSelected();

            String result = description + "," + duration + "," + "divide into sub-task is " + divideCheck;
            String aiPrompt = newPrompt(result);
            String aiResponse = query(aiPrompt);
            System.out.println(aiResponse);

            if (aiResponse != null && !aiResponse.isEmpty()) {
                int userId = Session.getCurrentUser().getId();
                String[] parsedAI = aiResponse.split(";");
                System.out.println(storeTask(new Task(userId, parsedAI[0], priority, complexity, LocalDate.parse(deadline), description)));

                Event.addEvent(parsedAI, divideCheck, Integer.parseInt(duration));
            } else {
                System.err.println("AI response was empty or null.");
            }

            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Clears all input fields and resets the divide checkbox.
     */
    private void clearFields() {
        descriptionField.clear();
        deadlineField.setValue(null);
        priorityField.setValue(null);
        durationField.clear();
        complexityField.setValue(null);
        divideCheckbox.setSelected(false);
    }
}
