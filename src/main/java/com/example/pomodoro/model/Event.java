package com.example.pomodoro.model;

import com.example.pomodoro.util.Database;
import com.example.pomodoro.util.Session;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Event {
    private int eventId;
    private int taskId;
    private String eventName;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    //Used for retrieving an event
    public Event(int eventId, int taskId, String eventName, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.eventId = eventId;
        this.taskId = taskId;
        this.eventName = eventName;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    //Used for creating an event
    public Event(int taskId, String eventName, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.taskId = taskId;
        this.eventName = eventName;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getEventId() { return eventId; }
    public int getTaskId() { return taskId; }
    public String getEventName() { return eventName; }
    public LocalDate getDate() { return date; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }

    public void setEventId(int eventId) { this.eventId = eventId; }
    public void setTaskId(int taskId) { this.taskId = taskId; }
    public void setEventName(String eventName) { this.eventName = eventName; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public static boolean storeEvent(Event event) {
        Connection conn = Database.Connect();

        String sql = "INSERT INTO event(taskID, eventName, date, startTime, endTime) VALUES(?,?,?,?,?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, event.getTaskId());
            pstmt.setString(2, event.getEventName());
            pstmt.setString(3, event.getDate().toString());
            pstmt.setString(4, event.getStartTime().toString());
            pstmt.setString(5, event.getEndTime().toString());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean deleteEvent() {
        Connection conn = Database.Connect();
        String sql = "DELETE FROM event WHERE eventID = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, this.getEventId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static void addEvent(String[] ai_result, boolean divideCheck, int duration) {
        Task addtask = null;
        User user = Session.getCurrentUser();
        List<Task> tasks = user.getTasks();

        for (Task task : tasks) {
            if (task.getTaskName().equals(ai_result[0])) {
                addtask = task;
                break;
            }
        }

        List<Event> events = new ArrayList<>();
        for (Task task : tasks) {
            List<Event> taskEvents = task.getEvents();
            if (taskEvents != null) {
                events.addAll(taskEvents);
            }
        }

        if (events.isEmpty()) {
            events.add(new Event(addtask.getTaskID(), ai_result[0], addtask.getDueDate(), LocalTime.of(12, 0), LocalTime.of(13, 0)));
        }

        events.sort(Comparator.comparing(Event::getDate).thenComparing(Event::getStartTime));
        fillEventList(events);
        events.sort(Comparator.comparing(Event::getDate).thenComparing(Event::getStartTime));

        if (divideCheck) {
            for (int i = 1; i < ai_result.length; i++) {
                String str = ai_result[i].trim();
                int index = 0;
                for (int j = 0; j < str.length(); j++) {
                    if (Character.isDigit(str.charAt(j))) {
                        index = j;
                        break;
                    }
                }

                String sub_task_name = str.substring(0, index).trim();
                String[] taskDuration = str.substring(index).split(" ");
                for(String strr : taskDuration){
                    System.out.println(strr);
                }
                int minutes = 0;
                if(taskDuration.length>1){
                    if(taskDuration[1].equals("hour") || taskDuration[1].equals("hours")) {
                        minutes = (int) Float.parseFloat(taskDuration[0]) * 60;
                        if (taskDuration.length > 2) {
                            minutes += Integer.parseInt(taskDuration[2]);
                        }
                    }
                    else{
                        minutes = Integer.parseInt(taskDuration[0]);
                    }
                }
                else{
                    minutes = Integer.parseInt(taskDuration[0])*60;
                }


                scheduleEvent(events, addtask, sub_task_name, minutes);
            }
        } else {
            scheduleEvent(events, addtask, ai_result[0].trim(), duration * 60);
        }
    }

    /**
     * Adds invalid time blocks to the list of events to avoid scheduling conflicts.
     *
     * @param events the list of current events to populate with constraints
     */
    public static void fillEventList(List<Event> events) {
        LocalDate begin = LocalDate.now();
        LocalDate end = LocalDate.now().plusDays(2);
        if (events.getLast().getDate().isAfter(end)) {
            end = events.getLast().getDate();
        }

        long nb_days = ChronoUnit.DAYS.between(begin, end);
        for (int i = 0; i < nb_days; i++) {
            LocalDate day = begin.plusDays(1 + i);
            events.add(new Event(1, "invalid time", day, LocalTime.of(0, 0), LocalTime.of(9, 0)));
            events.add(new Event(1, "invalid time", day, LocalTime.of(12, 0), LocalTime.of(14, 0)));
            events.add(new Event(1, "invalid time", day, LocalTime.of(22, 0), LocalTime.of(23, 59)));
        }
    }

    /**
     * Attempts to schedule an event of the specified duration after the last scheduled event,
     * avoiding invalid or conflicting time slots.
     *
     * @param events    list of existing events
     * @param task      the parent task to associate the event with
     * @param task_name the name of the event or subtask
     * @param duration  duration of the event in minutes
     */
    public static void scheduleEvent(List<Event> events, Task task, String task_name, int duration) {
        long time_left = duration;
        LocalDate day_to_check = LocalDate.now().plusDays(1);
        int i = 0;
        while(i< events.size()-1) {
            if (time_left == 0) break;

            if (events.get(i).getDate().compareTo(day_to_check) >= 0) {
                Event e1 = events.get(i);
                Event e2 = events.get(i + 1);

                if (e1.getDate().isEqual(e2.getDate())) {
                    long gap = Duration.between(e1.getEndTime(), e2.getStartTime()).toMinutes();
                    if (gap >= time_left) {
                        Event eventAdd = new Event(task.getTaskID(), task_name, e1.getDate(), e1.getEndTime(), e1.getEndTime().plusMinutes(time_left));
                        events.add(eventAdd);
                        events.sort(Comparator.comparing(Event::getDate).thenComparing(Event::getStartTime));

                        storeEvent(eventAdd);
                        return;
                    } else if (gap >= 60) {
                        Event eventAdd = new Event(task.getTaskID(), task_name, e1.getDate(), e1.getEndTime(), e1.getEndTime().plusMinutes(gap));
                        events.add(eventAdd);
                        events.sort(Comparator.comparing(Event::getDate).thenComparing(Event::getStartTime));
                        time_left -= gap;

                        storeEvent(eventAdd);
                    }
                }
            }
            i++;
        }
    }
}