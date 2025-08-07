package com.example.pomodoro.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class for managing the SQLite database connection and schema initialization.
 */
public class Database {

    /**
     * Establishes a connection to the SQLite database.
     * This method prints a confirmation message if successful.
     *
     * @return A {@link Connection} object if the connection is successful; {@code null} otherwise.
     */
    public static Connection Connect() {
        Connection conn;
        String url = "jdbc:sqlite:pomodoro.db";

        try {
            conn = DriverManager.getConnection(url);
            System.out.println("Connection to SQLite established!");
            return conn;
        } catch (SQLException e) {
            System.err.println("Error connecting to SQLite database: " + e.getMessage());
            return null;
        }
    }

    /**
     * Initializes the application's database schema by creating required tables if they do not already exist.
     * This includes:
     * <ul>
     *     <li><b>users</b> – stores user credentials and names.</li>
     *     <li><b>projects</b> – stores projects associated with users.</li>
     *     <li><b>task</b> – stores tasks associated with users.</li>
     *     <li><b>event</b> – stores calendar events linked to tasks.</li>
     *     <li><b>sessions</b> – stores Pomodoro sessions (focus or break) per user.</li>
     * </ul>
     */
    public static void initialiseTables() {
        Connection conn = Connect();

        String url = "jdbc:sqlite:pomodoro.db";

        try {
            conn = DriverManager.getConnection(url);
            System.out.println("Connection to SQLite established!");

            String userTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "email TEXT UNIQUE NOT NULL," +
                    "name TEXT NOT NULL," +
                    "password TEXT NOT NULL)";

            String projectTable = "CREATE TABLE IF NOT EXISTS projects (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "userID INTEGER NOT NULL," +
                    "title TEXT NOT NULL," +
                    "description TEXT," +
                    "colour TEXT NOT NULL," +
                    "createdAt DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (userID) REFERENCES users(id))";

            String taskTable = "CREATE TABLE IF NOT EXISTS task (" +
                    "taskID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "userID INTEGER NOT NULL," +
                    "taskName TEXT NOT NULL," +
                    "priority TEXT NOT NULL," +
                    "complexity TEXT NOT NULL," +
                    "dueDate TEXT NOT NULL," +
                    "description TEXT NOT NULL," +
                    "FOREIGN KEY (userID) REFERENCES users(id))";

            String eventTable = "CREATE TABLE IF NOT EXISTS event (" +
                    "eventID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "taskID INTEGER NOT NULL," +
                    "eventName TEXT NOT NULL," +
                    "date TEXT NOT NULL," +
                    "startTime TEXT NOT NULL," +
                    "endTime TEXT NOT NULL," +
                    "FOREIGN KEY(taskID) REFERENCES task(taskID))";

            String sessionTable = "CREATE TABLE IF NOT EXISTS sessions (" +
                    "sessionID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "userID INTEGER NOT NULL," +
                    "startTime TEXT NOT NULL," +
                    "durationMinutes INTEGER NOT NULL," +
                    "isFocus INTEGER NOT NULL," +
                    "FOREIGN KEY (userID) REFERENCES users(id))";

            Statement stmt = conn.createStatement();

            stmt.addBatch(userTable);
            stmt.addBatch(projectTable);
            stmt.addBatch(taskTable);
            stmt.addBatch(eventTable);
            stmt.addBatch(sessionTable);
            stmt.executeBatch();

            stmt.close();
            conn.close();

        } catch (SQLException e) {
            System.err.println("Error connecting to SQLite database: " + e.getMessage());
        }
    }
}
