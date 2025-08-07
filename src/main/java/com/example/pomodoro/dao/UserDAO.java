package com.example.pomodoro.dao;

import com.example.pomodoro.model.User;

import java.sql.*;
import com.example.pomodoro.util.Database;

public class UserDAO {
    public static Connection connection = Database.Connect();

    /**
     *
     * @param email Accepts a string to be checked
     * @return Returns a boolean value regarding whether the e-mail is valid or not
     */
    public static boolean validateEmail(String email) {
        String regexchecker = "(?:[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)\\])"; //Regex taken from https://emailregex.com/

        return email.matches(regexchecker);
    }

    /**
     * Simple class used to pass the User object and a String message back when signing in
     */
    public static class signInResult {
        private final User user;
        private final String message;

        public signInResult(User user, String message) {
            this.user = user;
            this.message = message;
        }
        public User getUser() {return user;}
        public String getMessage() {return message;}
    }

    /**
     * @param email Username to log in with
     * @param password Password to log in with
     * @return signInResult containing a user object and the status of the user's sign-in attempt
     */
    public static signInResult signIn(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            return new signInResult(null, "E-Mail and password cannot be empty");
        }

        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String name = rs.getString("name"); // get Name from database

                return new signInResult(new User(rs.getInt("id"), email, password, name), "Login successful for " + email);
            } else {
                return new signInResult(null, "Login failed - invalid credentials");
            }
        } catch (SQLException e) {
            return new signInResult(null, "Error during login");
        }
    }


    /**
     *
     * @param email Username to attempt to register with
     * @param name Optional parameter allowing the user to register their name
     * @param password Password to attempt to register with
     * @return signInResult containing a user object and the status of the user's registration attempt
     */
    public static signInResult register(String email, String name, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            return new signInResult(null,"E-Mail and password cannot be empty");
        }

        String sql = "INSERT INTO users(email, name, password) VALUES(?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, name);
            pstmt.setString(3, password);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                rs.next();
                return new signInResult(new User(rs.getInt(1), email, password, name), "Registration successful for " + email);
            } else {
                return new signInResult(null, "Registration failed");
            }
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                return new signInResult(null, "E-Mail already exists");
            } else {
                return new signInResult(null, "Error during registration");
            }
        }
    }
}
