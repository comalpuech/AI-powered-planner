package com.example.pomodoro.controller;

import com.calendarfx.model.Entry;
import com.calendarfx.model.Interval;
import com.example.pomodoro.Pomodoro;
import com.example.pomodoro.model.Event;
import com.example.pomodoro.model.Task;
import com.example.pomodoro.model.TimerManager;
import com.example.pomodoro.model.User;
import com.example.pomodoro.util.Database;
import com.example.pomodoro.util.QuoteManager;
import com.example.pomodoro.util.Session;
import com.example.pomodoro.util.Settings;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.calendarfx.view.DayView;
import javafx.util.Duration;

import java.time.LocalDate;
import java.io.IOException;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller class for the Home view of the Pomodoro application.
 * Manages navigation between different views, session handling, login behavior, and UI updates.
 */
public class HomeController {

    @FXML
    private Button calendarButton;
    @FXML
    private Button statsButton;
    @FXML
    private Button timerButton;
    @FXML
    private Button taskButton;
    @FXML
    private BorderPane mainPane;
    @FXML
    private HBox loginPane;
    @FXML
    private VBox rightPane;

    // Persistent Timer Elements
    @FXML
    private HBox persistentTimerBar;
    @FXML
    private Button persistentPauseButton;
    @FXML
    private ImageView persistentPauseIcon;
    @FXML
    private Label persistentSessionLabel;
    @FXML
    private ProgressBar persistentProgressBar;
    @FXML
    private Label persistentTimerLabel;
    @FXML
    private ImageView persistentSessionIcon;

    // Profile Menu Elements

    @FXML
    private Label userNameLabel;
    @FXML
    private MenuButton profileMenuButton;
    @FXML
    private MenuItem welcomeMenuItem;
    @FXML
    private MenuItem separatorMenuItem;
    @FXML
    private MenuItem profileMenuItem;
    @FXML
    private MenuItem logoutMenuItem;
    @FXML
    private Label profileMenuLabel;


    private final Map<Button, String> buttonViewMap = new HashMap<>();
    private TimerController timerController;
    private TimerManager timerManager;
    private Timeline persistentTimerRefresher;

    // Images for persistent timer
    private Image persistentPauseImg, persistentPlayImg, persistentWorkImg, persistentBreakImg;

    /**
     * Sets the center pane of the BorderPane to the specified FXML view.
     * If the timer view is loaded, updates quotes based on user login state.
     *
     * @param fxml The path to the FXML file to load.
     */
    @FXML
    void setCenter(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(Pomodoro.class.getResource(fxml));
            Node node = loader.load();
            mainPane.setCenter(node);

            if (fxml.equals("timer-view.fxml")) {
                timerController = loader.getController();

                // Refresh the timer display to ensure correct button states
                timerController.refreshTimerDisplay();

                // Show welcome message with user's name if logged in, or general welcome if not
                if (Session.getCurrentUser() != null) {
                    // Show personalized welcome message on timer view (acting as home screen)
                    String userName = Session.getCurrentUser().getName();
                    String capitalizedName = capitliseFirstLetter(userName);
                    // You can customize this welcome message
                    timerController.updateMotivationalLoginQuote();
                } else {
                    timerController.updateWelcomeQuote();
                }

                // Hide persistent timer on timer view (it's the home screen)
                updatePersistentTimerVisibility(false);

                // Update login pane to show welcome message on timer view - AFTER hiding persistent timer
                javafx.application.Platform.runLater(() -> {
                    updateLoginPane(true);
                });
            } else {
                // Show persistent timer on all other views
                updatePersistentTimerVisibility(true);

                // Update login pane without welcome message on other views - AFTER showing persistent timer
                javafx.application.Platform.runLater(() -> {
                    updateLoginPane(false);
                });
            }

            // Inject tracker if it's the stats view
            if(fxml.equals("stat-view.fxml")) {
                StatController statController = loader.getController();
                statController.setSessionTracker(TimerManager.getInstance().getSessionTracker());
            }

            // Highlight active button
            try {
                highlightSideBarButton(fxml);
            } catch (Exception e) {
                e.printStackTrace();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * Updates the visibility of the persistent timer bar.
     * Shows on all views except the timer view (home screen).
     *
     * @param visible Whether the persistent timer should be visible
     */
    private void updatePersistentTimerVisibility(boolean visible) {
        if (persistentTimerBar != null) {
            persistentTimerBar.setVisible(visible);
        }
    }

    /**
     * Loads images for the persistent timer controls
     */
    private void loadPersistentTimerImages() {
        try {
            persistentPauseImg = new Image(getClass().getResourceAsStream("/img/pause-duotone.png"));
            persistentPlayImg = new Image(getClass().getResourceAsStream("/img/play-duotone.png"));
            persistentWorkImg = new Image(getClass().getResourceAsStream("/img/notebook-duotone.png"));
            persistentBreakImg = new Image(getClass().getResourceAsStream("/img/coffee-duotone.png"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Sets up the persistent timer refresher to update every second
     */
    private void setupPersistentTimerRefresher() {
        persistentTimerRefresher = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            updatePersistentTimerDisplay();
        }));
        persistentTimerRefresher.setCycleCount(Timeline.INDEFINITE);
        persistentTimerRefresher.play();

        // Set up session switch listener to update persistent timer when sessions change
        if (timerManager != null) {
            timerManager.setSessionSwitchListener(isFocus -> {
                // Update persistent timer display when session switches
                updatePersistentTimerDisplay();
            });
        }
    }

    /**
     * Updates the persistent timer display with current timer state
     */
    private void updatePersistentTimerDisplay() {
        if (timerManager == null) {
            return;
        }

        // Update timer label with null check
        if (persistentTimerLabel != null) {
            String minuteStr = String.format("%02d", timerManager.getMinutes());
            String secondStr = String.format("%02d", timerManager.getSeconds());
            javafx.application.Platform.runLater(() -> {
                persistentTimerLabel.setText(minuteStr + ":" + secondStr);
            });
        }

        // Update session label and icon with null checks
        if (persistentSessionLabel != null) {
            boolean isWork = timerManager.isWorkSession();
            javafx.application.Platform.runLater(() -> {
                persistentSessionLabel.setText(isWork ? "FOCUS" : "BREAK");
            });
        }

        if (persistentSessionIcon != null && persistentWorkImg != null && persistentBreakImg != null) {
            boolean isWork = timerManager.isWorkSession();
            javafx.application.Platform.runLater(() -> {
                persistentSessionIcon.setImage(isWork ? persistentWorkImg : persistentBreakImg);
            });
        }

        // Update play/pause button with null checks
        if (persistentPauseIcon != null && persistentPauseImg != null && persistentPlayImg != null) {
            javafx.application.Platform.runLater(() -> {
                persistentPauseIcon.setImage(timerManager.isRunning() ? persistentPauseImg : persistentPlayImg);
            });
        }

        // Update progress bar
        updateProgressBar();
    }

    /**
     * Updates the progress bar based on current timer state
     */
    private void updateProgressBar() {
        if (persistentProgressBar == null || timerManager == null) {
            return;
        }

        try {
            int totalDuration = timerManager.isWorkSession() ?
                    Settings.getFocusDuration() : Settings.getBreakDuration();
            int currentMinutes = timerManager.getMinutes();
            int currentSeconds = timerManager.getSeconds();

            double totalSeconds = totalDuration * 60.0;
            double remainingSeconds = currentMinutes * 60.0 + currentSeconds;
            double calculatedProgress = (totalSeconds - remainingSeconds) / totalSeconds;

            // Ensure progress is between 0 and 1
            final double finalProgress = Math.max(0.0, Math.min(1.0, calculatedProgress));

            // Force update on JavaFX Application Thread
            javafx.application.Platform.runLater(() -> {
                persistentProgressBar.setProgress(finalProgress);
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Toggles the timer when the persistent timer button is clicked
     */
    @FXML
    private void toggleTimer() {
        if (timerManager == null) return;

        if (timerManager.isRunning()) {
            timerManager.pauseTimer();
        } else {
            timerManager.startTimer();
        }
        updatePersistentTimerDisplay();
    }

    /**
     * Checks if a user is authenticated before accessing a protected page.
     * If not, opens the login popup and saves the target page to redirect post-login.
     *
     * @param targetFxml The FXML file to open after successful login.
     * @return true if the user is authenticated; false otherwise.
     */
    private boolean checkAuthenticated(String targetFxml) {
        if (Session.getCurrentUser() == null) {
            try {
                Session.setPendingPage(targetFxml);
                mainPane.setDisable(true);
                FXMLLoader loader = new FXMLLoader(Pomodoro.class.getResource("login-view.fxml"));
                Scene scene = new Scene(loader.load());
                LogInController loginController = loader.getController();
                loginController.setHomeController(this);
                Stage loginStage = new Stage();
                loginStage.setTitle("Login Required");
                loginStage.setScene(scene);
                loginStage.initOwner(mainPane.getScene().getWindow());
                loginStage.setOnCloseRequest(event -> {
                    mainPane.setDisable(false);
                    Session.clearPendingPage();
                });
                loginStage.showAndWait();
                if (Session.getCurrentUser() != null) {
                    String pendingPage = Session.getPendingPage();
                    if (pendingPage != null) {
                        setCenter(pendingPage);
                        Session.clearPendingPage();
                    }
                }
                mainPane.setDisable(false);
            } catch (IOException e) {
                return false;
            }
        }
        return true;
    }

    /**
     * Highlights the active sidebar button that is associated with the current view,
     * and swaps the icon from default to active
     */
    private void highlightSideBarButton(String fxmlPath) {
        for (Map.Entry<Button, String> entry : buttonViewMap.entrySet()) {
            Button button = entry.getKey();
            String view = entry.getValue();

            boolean isActive = fxmlPath.equals(view);

            // Update CSS class
            button.getStyleClass().remove("active");
            if (isActive && !button.getStyleClass().contains("active")) {
                button.getStyleClass().add("active");
            }
            // Swap icon
            ImageView icon = (ImageView) button.getGraphic();
            if (icon != null) {
                // Get base icon name from view ID
                String iconName = view.replace("-view.fxml", "");
                String iconState = isActive ? "active" : "default";
                // Apply the new icon
                Image newIcon = new Image(getClass().getResource("/img/" + iconName + "-" + iconState + ".png").toExternalForm());
                ImageView iconView = new ImageView(newIcon);
                iconView.setFitWidth(45);
                iconView.setFitHeight(45);
                button.setGraphic(iconView);
            }
        }
    }

    /**
     * Opens the signup window and disables the main pane while it is open.
     *
     * @throws IOException if the FXML cannot be loaded.
     */
    @FXML
    private void Signup() throws IOException {
        FXMLLoader loader = new FXMLLoader(Pomodoro.class.getResource("signup-view.fxml"));
        Scene scene = new Scene(loader.load());
        SignUpController signUpController = loader.getController();
        signUpController.setHomeController(this);
        Stage signupStage = new Stage();
        signupStage.setTitle("Signup");
        signupStage.setScene(scene);
        signupStage.initOwner(mainPane.getScene().getWindow());
        signupStage.setOnCloseRequest(event -> {
            mainPane.setDisable(false);
            Session.clearPendingPage();
        });
        signupStage.showAndWait();
        mainPane.setDisable(false);
    }

    /**
     * Refreshes the view and UI elements after a user logs in.
     * Triggers quote generation for better performance.
     */
    public void refreshAfterLogin() {
        // Start generating quotes in the program's background
        QuoteManager.getInstance().generateQuotesAsync();

        updateUserProfileArea();
        updateRightPane();
        setCenter("timer-view.fxml");
    }

    /**
     * Capitalises the first letter of user's name, and remainder as lowercase
     */
    public String capitliseFirstLetter(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        return name.substring(0,1).toUpperCase() + name.substring(1).toLowerCase();
    }

    /**
     * Placeholder method to toggle dark mode UI theme.
     */
    @FXML
    private void toggleDarkMode() {
        System.out.println("Dark mode toggled!");
    }

    /**
     * Displays the task view if the user is logged in.
     */
    @FXML
    private void showTaskFocus() {
        if (!checkAuthenticated("task-view.fxml")) return;
        setCenter("task-view.fxml");
    }

    /**
     * Displays the timer view. This is the default view and is always accessible.
     */
    @FXML
    private void showTimer() {
        setCenter("timer-view.fxml");
    }

    /**
     * Displays the statistics view if the user is logged in.
     */
    @FXML
    private void showStats() {
        if (!checkAuthenticated("stat-view.fxml")) return;
        setCenter("stat-view.fxml");
    }

    /**
     * Displays the calendar view if the user is logged in.
     */
    @FXML
    private void showCalendar() {
        if (!checkAuthenticated("calendar-view.fxml")) return;
        setCenter("calendar-view.fxml");
    }

    /**
     * Displays the profile view if the user is logged in.
     *
     * @param actionEvent The event triggering this action.
     */
    @FXML
    public void showProfile(ActionEvent actionEvent) {
        if (!checkAuthenticated("profile-view.fxml")) return;
        setCenter("profile-view.fxml");
    }

    /**
     * Alternative showProfile method for dropdown button
     */
    @FXML
    public void showProfile() {
        showProfile(null);
    }

    /**
     * Initializes the controller by setting up the database, right pane, and default view.
     */
    @FXML
    private void initialize() {
        Database.initialiseTables();

        // Initialize timer manager
        timerManager = TimerManager.getInstance();

        // Load persistent timer images
        loadPersistentTimerImages();

        // Set up persistent timer refresher
        setupPersistentTimerRefresher();

        updateUserProfileArea();
        updateRightPane();
        setCenter("timer-view.fxml");

        // Setting the timer sidebar button to active and changing its icon
        timerButton.getStyleClass().add("active");
        Image timerIcon = new Image(getClass().getResource("/img/timer-active.png").toExternalForm());
        ImageView iconView = new ImageView(timerIcon);
        iconView.setFitWidth(45);
        iconView.setFitHeight(45);
        timerButton.setGraphic(iconView);

        // Associate buttons with their FXML view identifiers (removed profile button)
        buttonViewMap.put(timerButton, "timer-view.fxml");
        buttonViewMap.put(taskButton, "task-view.fxml");
        buttonViewMap.put(calendarButton, "calendar-view.fxml");
        buttonViewMap.put(statsButton, "stat-view.fxml");

        // Initialize persistent timer display only if elements are available
        if (persistentTimerLabel != null) {
            updatePersistentTimerDisplay();
        }

        // Set initial progress bar value and test it
        if (persistentProgressBar != null) {
            persistentProgressBar.setProgress(0.0);

            // Force some styling to make sure the progress bar is visible
            persistentProgressBar.setStyle(
                    "-fx-accent: #FD3042; " +
                            "-fx-background-color: #E8E8E8; " +
                            "-fx-border-color: #D0D0D0; " +
                            "-fx-border-width: 1px; " +
                            "-fx-border-radius: 4px; " +
                            "-fx-background-radius: 4px; " +
                            "-fx-pref-height: 10px; " +
                            "-fx-min-height: 10px; " +
                            "-fx-max-height: 10px;"
            );

            // Test the progress bar with a small value to see if it's working
            javafx.application.Platform.runLater(() -> {
                persistentProgressBar.setProgress(0.1);
            });
        } else {
            System.out.println("Progress bar is null - not initialized");
        }

    }

    /**
     * Logs the user out by clearing the session and resetting the UI.
     */
    @FXML
    private void handleLogout() {
        Session.clear();

        // Clear quote cache on logout
        QuoteManager.getInstance().clearQuotes();

        updateUserProfileArea();
        updateRightPane();
        setCenter("timer-view.fxml");
    }

    /**
     * Opens the login window and disables the main pane while it is open.
     *
     * @throws IOException if the FXML cannot be loaded.
     */
    @FXML
    private void Login() throws IOException {
        FXMLLoader loader = new FXMLLoader(Pomodoro.class.getResource("login-view.fxml"));
        Scene scene = new Scene(loader.load());
        LogInController loginController = loader.getController();
        loginController.setHomeController(this);
        Stage loginStage = new Stage();
        loginStage.setTitle("Login");
        loginStage.setScene(scene);
        loginStage.initOwner(mainPane.getScene().getWindow());
        loginStage.setOnCloseRequest(event -> {
            mainPane.setDisable(false);
            Session.clearPendingPage();
        });
        loginStage.showAndWait();
        mainPane.setDisable(false);
    }

    /**
     * Updates the user profile area UI based on login status
     * Shows login/signup buttons or profile dropdown
     */
    private void updateUserProfileArea() {

        updateLoginPane();

        if (Session.getCurrentUser() != null) {
            // User is logged in - show profile MenuButton
            showProfileMenuButton();
        } else {
            // User is not logged in - hide profile MenuButton
            hideProfileMenuButton();
        }
    }

    /**
     * Shows the profile MenuButton and updates user info
     */
    private void showProfileMenuButton() {

        if (profileMenuButton != null) {
            profileMenuButton.setVisible(true);
            profileMenuButton.setManaged(true);

            // Update user name in the MenuButton
            if (Session.getCurrentUser() != null) {
                String rawName = Session.getCurrentUser().getName();
                String capitalisedName = capitliseFirstLetter(rawName);

                if (profileMenuLabel != null) {
                    // Check if name is too long (more than 6 characters)
                    if (capitalisedName.length() > 6) {
                        // Hide the label for long names
                        profileMenuLabel.setText("Account");
                    } else {
                        // Show the label for short names
                        profileMenuLabel.setVisible(true);
                        profileMenuLabel.setManaged(true);
                        profileMenuLabel.setText(capitalisedName);
                    }
                } else {
                    System.out.println("profileMenuLabel is null!");
                }

                // Update the welcome message in the dropdown menu
                if (welcomeMenuItem != null) {
                    String welcomeText = "Hi, " + capitalisedName + "!";
                    welcomeMenuItem.setText(welcomeText);

                    // Force refresh the menu items
                    javafx.application.Platform.runLater(() -> {
                        if (profileMenuButton.getItems().contains(welcomeMenuItem)) {
                            System.out.println("Welcome menu item is in the items list");
                        } else {
                            System.out.println("WARNING: Welcome menu item is NOT in the items list!");
                        }
                    });
                } else {
                    System.out.println("welcomeMenuItem is null!");
                }
            }
        } else {
            System.out.println("profileMenuButton is null!");
        }
    }

    /**
     * Hides the profile MenuButton
     */
    private void hideProfileMenuButton() {
        if (profileMenuButton != null) {
            profileMenuButton.setVisible(false);
            profileMenuButton.setManaged(false);
        }
    }

    /**
     * Updates the login pane UI
     * Shows welcome message and logout button if logged in, otherwise a login prompt.
     * Note: Welcome message is now only shown on the timer view (home screen).
     */
    private void updateLoginPane() {
        updateLoginPane(false); // Default to not showing welcome message
    }

    /**
     * Updates the login pane UI with option to show welcome message
     * @param showWelcomeMessage whether to show the welcome message (only for timer view)
     */
    private void updateLoginPane(boolean showWelcomeMessage) {

        // Clear any dynamically added login/signup buttons
        loginPane.getChildren().removeIf(node ->
                node instanceof Button &&
                        (((Button) node).getText().equals("Login") || ((Button) node).getText().equals("Sign Up"))
        );

        if (Session.getCurrentUser() != null) {
            // User is logged in - no welcome message in header anymore, it's in the dropdown

            // Remove any existing welcome labels from header
            loginPane.getChildren().removeIf(node ->
                    node instanceof Label && ((Label) node).getStyleClass().contains("welcome-label"));

            // Create a region for spacing
            Region loginRegion = new Region();
            loginRegion.getStyleClass().add("logout-region");

            // Only add region if it doesn't exist
            if (loginPane.getChildren().stream().noneMatch(node -> node instanceof Region)) {
                loginPane.getChildren().add(loginRegion);
            }
        }
        else {
            // User is not logged in - show login/signup buttons with proper sizing
            Button loginButton = new Button("Login");
            loginButton.getStyleClass().add("home-login-button");
            loginButton.setPrefWidth(150.0);
            loginButton.setPrefHeight(45.0);
            loginButton.setOnAction(event -> {
                try {
                    Login();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            Button signupButton = new Button("Sign Up");
            signupButton.getStyleClass().add("home-signup-button");
            signupButton.setPrefWidth(150.0);
            signupButton.setPrefHeight(45.0);
            signupButton.setOnAction(event -> {
                try {
                    Signup();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            // Find the spacer (Region) and add buttons after it
            int spacerIndex = -1;
            for (int i = 0; i < loginPane.getChildren().size(); i++) {
                if (loginPane.getChildren().get(i) instanceof Region) {
                    spacerIndex = i;
                    break;
                }
            }

            if (spacerIndex >= 0) {
                // Add buttons after the spacer
                loginPane.getChildren().add(spacerIndex + 1, loginButton);
                loginPane.getChildren().add(spacerIndex + 2, signupButton);
            } else {
                // Fallback: add buttons at the end
                loginPane.getChildren().addAll(loginButton, signupButton);
            }
        }
    }

    /**
     * Updates the right pane UI based on the user's login status.
     * Shows calendar view if logged in.
     */
    private void updateRightPane() {
        rightPane.getChildren().clear();

        if (Session.getCurrentUser() != null) {

            // Setup DayView
            DayView dayView = new DayView();
            dayView.setDate(LocalDate.now());

            dayView.setVisibleHours(10);

            dayView.setMinHeight(100);
            dayView.setMaxHeight(Double.MAX_VALUE);
            dayView.setPrefHeight(400); // Controls initial height but will scale

            User currentUser = Session.getCurrentUser();
            List<Task> tasks = currentUser.getTasks();

            for (Task task : tasks) {
                List<Event> events = task.getEvents();

                for (Event event : events) {
                    Entry<?> entry = dayView.createEntryAt(ZonedDateTime.now());
                    entry.setInterval(new Interval(event.getDate(), event.getStartTime(), event.getDate(), event.getEndTime()));
                    entry.setTitle(event.getEventName());
                }

                Entry<?> entry = dayView.createEntryAt(ZonedDateTime.now());
                entry.setInterval(new Interval(task.getDueDate(), LocalTime.of(12, 0, 0), task.getDueDate(), LocalTime.of(13, 0, 0)));
                entry.setTitle(task.getTaskName());
                entry.setLocation(task.getDescription());
            }

            VBox.setVgrow(dayView, Priority.ALWAYS);

            // Add elements to rightPane
            rightPane.getChildren().addAll(dayView);
        }
    }
}