module com.example.pomodoro {
    requires com.calendarfx.view;
    requires MaterialFX;
    requires java.sql;
    requires javafx.media;
    requires com.google.gson;

    opens com.example.pomodoro to javafx.fxml;
    exports com.example.pomodoro;

    exports com.example.pomodoro.controller;
    opens com.example.pomodoro.controller to javafx.fxml;

    exports com.example.pomodoro.util;
    opens com.example.pomodoro.util to javafx.fxml;

    exports com.example.pomodoro.model;
    opens com.example.pomodoro.model to javafx.fxml;

    exports com.example.pomodoro.dao;
    opens com.example.pomodoro.dao to javafx.fxml;

    opens com.example.pomodoro.ai to com.google.gson;
    exports com.example.pomodoro.ai;
}
