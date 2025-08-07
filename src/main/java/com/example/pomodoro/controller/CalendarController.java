package com.example.pomodoro.controller;

import com.calendarfx.model.Entry;
import com.calendarfx.model.Interval;
import com.calendarfx.view.CalendarView;
import com.example.pomodoro.model.Event;
import com.example.pomodoro.model.Task;
import com.example.pomodoro.model.User;
import com.example.pomodoro.util.Database;
import com.example.pomodoro.util.Session;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import java.net.URL;
import java.sql.*;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller class for the calendar view in the Pomodoro application.
 * It initializes the CalendarFX component and synchronizes it with the user's tasks and events.
 */
public class CalendarController implements Initializable {

    /** The CalendarFX view used to display tasks and events. */
    @FXML
    private CalendarView calendarView;

    /** Shared database connection. */
    public static Connection connection = Database.Connect();

    /**
     * Initializes the calendar view.
     * Configures the view settings and populates it with user-related task and event entries.
     *
     * @param location  The location used to resolve relative paths for the root object.
     * @param resources The resources used to localize the root object.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Show week view by default
        calendarView.showWeekPage();
        calendarView.setShowAddCalendarButton(false);
        syncCalendarWithEvents();
    }

    /**
     * Synchronizes the calendar with the events and tasks associated with the currently logged-in user.
     * Each event is added as an entry to the calendar. Tasks are also shown as standalone entries
     * using a default time block.
     */
    public void syncCalendarWithEvents() {
        try {
            User currentUser = Session.getCurrentUser();
            if (currentUser == null) {
                System.err.println("No current user found for calendar sync");
                return;
            }

            List<Task> tasks = currentUser.getTasks();
            if (tasks == null) {
                System.err.println("No tasks found for user");
                return;
            }

            for (Task task : tasks) {
                try {
                    addTaskToCalendar(task);
                } catch (Exception e) {
                    System.err.println("Error adding task to calendar: " + task.getTaskName());
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            System.err.println("Error synchronizing calendar: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addTaskToCalendar(Task task) {
        List<Event> events = task.getEvents();

        if (events != null) {
            for (Event event : events) {
                Entry<?> entry = calendarView.createEntryAt(ZonedDateTime.now());
                entry.setInterval(new Interval(event.getDate(), event.getStartTime(),
                        event.getDate(), event.getEndTime()));
                entry.setTitle(event.getEventName());
            }
        }

        // Add task as standalone entry
        Entry<?> entry = calendarView.createEntryAt(ZonedDateTime.now());
        entry.setInterval(new Interval(task.getDueDate(), LocalTime.of(12, 0, 0),
                task.getDueDate(), LocalTime.of(13, 0, 0)));
        entry.setTitle(task.getTaskName());
        entry.setLocation(task.getDescription());
    }
}
