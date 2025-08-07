package com.example.pomodoro.util;

import com.example.pomodoro.model.User;

/**
 * Utility class that manages the current user's session within the Pomodoro application.
 * Stores session-related state such as the currently logged-in user and any pending navigation request.
 */
public class Session {

    /** The currently logged-in user. */
    private static User currentUser;

    /** The FXML view to redirect to after login, if applicable. */
    private static String pendingPage = null;

    /**
     * Sets the current user for the session.
     *
     * @param user The {@link User} to associate with the session.
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /**
     * Retrieves the currently logged-in user.
     *
     * @return The {@link User} object or null if no user is logged in.
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Clears the current session.
     * Resets both the logged-in user and any pending page redirection.
     */
    public static void clear() {
        currentUser = null;
        pendingPage = null;
    }

    /**
     * Sets the page (FXML file) the user intended to visit before being prompted to log in.
     *
     * @param page The FXML path of the pending page.
     */
    public static void setPendingPage(String page) {
        pendingPage = page;
    }

    /**
     * Gets the pending page that was stored before login.
     *
     * @return The FXML path of the pending page, or null if none is stored.
     */
    public static String getPendingPage() {
        return pendingPage;
    }

    /**
     * Clears the stored pending page path.
     */
    public static void clearPendingPage() {
        pendingPage = null;
    }

    public static boolean imageCache = false;
}



