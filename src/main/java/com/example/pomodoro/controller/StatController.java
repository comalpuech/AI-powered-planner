package com.example.pomodoro.controller;

import com.example.pomodoro.model.SessionRecord;
import com.example.pomodoro.util.SessionTracker;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import java.util.Map;

import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;

import com.example.pomodoro.model.SessionRecord.SessionStat;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;


/**
 * Controller responsible for displaying session-related statistics
 * Displays both a pie chart for Today and an area chart for Week / Monthly views
 */
public class StatController {

    // Buttons for time range filtering
    @FXML private Button todayButton;
    @FXML private Button weekButton;
    @FXML private Button monthButton;

    // Chart container and components
    @FXML private StackPane chartContainer;
    @FXML private AreaChart<String, Number> areaChart;
    @FXML private CategoryAxis areaChartXAxis;
    @FXML private NumberAxis areaChartYAxis;

    // Pie chart component
    @FXML private PieChart pieChart;

    // Summary table and columns
    @FXML private TableView<SessionRecord.SessionStat> summaryTable;
    @FXML private TableColumn<SessionRecord.SessionStat, String> focusTimeColumn;
    @FXML private TableColumn<SessionRecord.SessionStat, Integer> breakTimeColumn;
    @FXML private TableColumn<SessionRecord.SessionStat, Integer> sessionsColumn;
    @FXML private TableColumn<SessionRecord.SessionStat, Integer> totalTimeColumn;

    private SessionTracker sessionTracker;
    private LocalDate previousStart = null;
    private LocalDate previousEnd = null;
    private String currentTimeFrame = "TODAY";

    /**
     * Called when 'Today' button is clicked
     * Filters sessions to only today and shows a pie chart
     */
    @FXML
    private void filterToday() {
        LocalDate today = LocalDate.now();
        currentTimeFrame = "TODAY";
        loadStatsForRange(today, today);
        setActiveButton(todayButton);
    }

    /**
     * Filters sessions to only the last 7 days and shows an area chart
     */
    @FXML
    private void filterWeek() {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);
        currentTimeFrame= "WEEK";
        loadStatsForRange(weekStart, today);
        setActiveButton(weekButton);
    }

    /**
     * Filters sessions to only the last 30 days and shows an area chart
     */
    @FXML
    private void filterMonth() {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.minusDays(29);
        currentTimeFrame = "MONTH";
        loadStatsForRange(monthStart, today);
        setActiveButton(monthButton);
    }

    /**
     * Initializes the controller after the FXML is loaded.
     */
    @FXML
    public void initialize() {
        summaryTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Disable animations for better performance
        areaChart.setCreateSymbols(true);
        areaChart.setAnimated(false);
        areaChartXAxis.setAnimated(false);
        areaChartYAxis.setAnimated(false);

        // Configure pie chart
        pieChart.setAnimated(false);
        pieChart.setClockwise(true);

        // Make the table read-only
        summaryTable.setSelectionModel(null);

        // Add table interactivity
        addTableInteractivity();

    }

    /**
     * Injects a session tracker of session history for current user
     */
    public void setSessionTracker(SessionTracker tracker) {
        this.sessionTracker = tracker;
        filterToday(); // Default to today view
    }

    /**
     * Sets the active button styling
     * @param active the button styled
     */
    private void setActiveButton(Button active) {
        // Remove active class from all buttons
        todayButton.getStyleClass().remove("stats-timeframe-button-selected");
        weekButton.getStyleClass().remove("stats-timeframe-button-selected");
        monthButton.getStyleClass().remove("stats-timeframe-button-selected");

        // Add active class to selected button
        if (!active.getStyleClass().contains("stats-timeframe-button-selected")) {
            active.getStyleClass().add(("stats-timeframe-button-selected"));
        }
    }

    /**
     * Switches between pie chart and area chart based on timeframe
     */
    private void switchChartView() {
        if ("TODAY".equals(currentTimeFrame)) {
            // Show pie chart, hide area chart
            areaChart.setVisible(false);
            areaChart.setManaged(false);
            pieChart.setVisible(true);
            pieChart.setManaged(true);
        } else {
            // Show area chart, hide pie chart
            pieChart.setVisible(false);
            pieChart.setManaged(false);
            areaChart.setVisible(true);
            areaChart.setManaged(true);
        }
    }

    /**
     * Loads today's data into pie chart (Focus vs Break comparison)
     */
    private void loadTodayPieChart(Map<String, SessionRecord.SessionStat> dailyStats) {
        pieChart.getData().clear();

        if (chartContainer != null) {
            // Remove all empty state messages from the chart container
            chartContainer.getChildren().removeIf(node ->
                    node.getStyleClass().contains("empty-chart-message") ||
                            node.getStyleClass().contains("area-chart-empty") ||
                            node.getStyleClass().contains("pie-chart-empty"));
        }


        // Get today's stats (should only be one entry)
        int focusMinutes = 0;
        int breakMinutes = 0;

        for (SessionStat stat : dailyStats.values()) {
            focusMinutes = stat.getFocusMinutesRaw();
            breakMinutes = stat.getBreakMinutesRaw();
            break; // Only one day for today view
        }

        // Only show pie chart if there's data
        if (focusMinutes > 0 || breakMinutes > 0) {
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

            if (focusMinutes > 0) {
                pieChartData.add(new PieChart.Data("Focus Time (" + formatDuration(focusMinutes) + ")", focusMinutes));
            }

            if (breakMinutes > 0) {
                pieChartData.add(new PieChart.Data("Break Time (" + formatDuration(breakMinutes) + ")", breakMinutes));
            }

            pieChart.setData(pieChartData);

            // Add interactivity after chart is rendered
            Platform.runLater(() -> addPieChartInteractivity());

        } else {


            // Create empty state message
            Label emptyMessage = new Label(getEmptyChartMessage());
            emptyMessage.getStyleClass().addAll("empty-chart-message");
            emptyMessage.setStyle(
                    "-fx-font-size: 16px; " +
                            "-fx-text-fill: #7f8c8d; " +
                            "-fx-font-style: italic; " +
                            "-fx-text-alignment: center; " +
                            "-fx-background-color: rgba(255,255,255,0.95); " +
                            "-fx-padding: 20px; " +
                            "-fx-background-radius: 8px; " +
                            "-fx-border-color: #ecf0f1; " +
                            "-fx-border-radius: 8px; " +
                            "-fx-border-width: 1px; " +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0, 0, 2); " +
                            "-fx-max-width: 350px; " +
                            "-fx-pref-width: 350px;"
            );

            // Use the chart container (StackPane) for better positioning
            if (chartContainer != null) {
                chartContainer.getChildren().add(emptyMessage);
                // Center the message in the container
                StackPane.setAlignment(emptyMessage, javafx.geometry.Pos.CENTER);
            }
        }
    }

    /**
     * Adds hover effects and tooltips to pie chart slices
     */
    private void addPieChartInteractivity() {
        for (PieChart.Data data : pieChart.getData()) {
            Node node = data.getNode();
            if (node != null) {
                // Calculate percentage
                double total = pieChart.getData().stream()
                        .mapToDouble(PieChart.Data::getPieValue)
                        .sum();
                double percentage = (data.getPieValue() / total) * 100;

                // Create detailed tooltip
                String tooltipText = String.format("%s\n%s (%.1f%%)",
                        data.getName(),
                        formatDuration((int) data.getPieValue()),
                        percentage);

                Tooltip tooltip = new Tooltip(tooltipText);
                tooltip.setShowDelay(Duration.millis(100));
                Tooltip.install(node, tooltip);

                // Store original style
                final String originalStyle = node.getStyle();

                // Add hover effects
                node.setOnMouseEntered(event -> {
                    node.setStyle(originalStyle + "; -fx-scale-x: 1.1; -fx-scale-y: 1.1; " +
                            "-fx-opacity: 1;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0, 0, 3);");
                });

                node.setOnMouseExited(event -> {
                    node.setOpacity(0.6);
                    node.setStyle(originalStyle);
                });
            }
        }
    }

    /**
     * Populates the area chart with two series: focus time and break time per day.
     * @param dailyStats a map of date strings to session statistics (focus + break durations)
     */
    private void loadAreaChart(Map<String, SessionRecord.SessionStat> dailyStats) {
        areaChart.getData().clear();

        // Check if there's any meaningful data
        boolean hasData = dailyStats.values().stream()
                .anyMatch(stat -> stat.getFocusMinutesRaw() > 0 || stat.getBreakMinutesRaw() > 0);

        if (!hasData || dailyStats.isEmpty()) {
            // Show empty state message
            showAreaChartEmptyState();
            return;
        }

        // Force symbols to be visible
        areaChart.setCreateSymbols(true);

        // Define a formatter for dates
        DateTimeFormatter displayFormat = DateTimeFormatter.ofPattern("d MMMM"); // e.g., 25 April

        // Create the first series for focus time
        XYChart.Series<String, Number> focusSeries = new XYChart.Series<>();
        focusSeries.setName("Focus Time");

        // Create the second series for break time
        XYChart.Series<String, Number> breakSeries = new XYChart.Series<>();
        breakSeries.setName("Break Time");

        List<String> dateList = new ArrayList<>(dailyStats.keySet());

        // Loop through each date and get corresponding session stats
        for (String rawDate : dateList) {
            LocalDate parsedDate = LocalDate.parse(rawDate); // "2025-04-25"
            String displayDate = parsedDate.format(displayFormat); // "25 April"

            SessionRecord.SessionStat stat = dailyStats.get(rawDate);
            focusSeries.getData().add(new XYChart.Data<>(displayDate, stat.getFocusMinutesRaw()));
            breakSeries.getData().add(new XYChart.Data<>(displayDate, stat.getBreakMinutesRaw()));
        }

        // Some label formatting
        areaChartXAxis.setTickLabelRotation(45);
        areaChartXAxis.setTickLabelsVisible(true);
        areaChartXAxis.setTickMarkVisible(true);

        areaChartXAxis.setAutoRanging(true); // Allow spacing based on data

        areaChart.getData().addAll(focusSeries, breakSeries);

        // Apply styling first
        applySeriesStyles(focusSeries, "focus-series");
        applySeriesStyles(breakSeries, "break-series");

        // Add interactivity with multiple retries
        Timeline addInteractivity = new Timeline(
                new KeyFrame(Duration.millis(100), e -> {
                    addAreaChartInteractivity(focusSeries, "Focus");
                    addAreaChartInteractivity(breakSeries, "Break");

                    // Also add hover to the area fill
                    addAreaFillInteractivity();
                })
        );

        addInteractivity.setCycleCount(3); // Retry 3 times
        addInteractivity.play();
    }

    /**
     * Shows an empty state message for the area chart when there's no data
     */
    private void showAreaChartEmptyState() {
        // Create a single series with placeholder data to show the empty message
        XYChart.Series<String, Number> emptySeries = new XYChart.Series<>();
        emptySeries.setName("No Data Available");

        // Add a single invisible data point to render the chart
        emptySeries.getData().add(new XYChart.Data<>("", 0));

        areaChart.getData().add(emptySeries);

        // Hide the legend and axis for empty state
        areaChart.setLegendVisible(false);
        areaChartXAxis.setTickLabelsVisible(false);
        areaChartYAxis.setTickLabelsVisible(false);

        // Add a custom message overlay
        Platform.runLater(() -> {
            // Remove any existing empty message
            areaChart.lookupAll(".empty-chart-message").forEach(node ->
                    ((Pane)node.getParent()).getChildren().remove(node));

            // Create empty state message
            Label emptyMessage = new Label(getEmptyChartMessage());
            emptyMessage.getStyleClass().add("empty-chart-message");
            emptyMessage.setStyle(
                    "-fx-font-size: 16px; " +
                            "-fx-text-fill: #7f8c8d; " +
                            "-fx-font-style: italic; " +
                            "-fx-text-alignment: center; " +
                            "-fx-background-color: rgba(255,255,255,0.95); " +
                            "-fx-padding: 20px; " +
                            "-fx-background-radius: 8px; " +
                            "-fx-border-color: #ecf0f1; " +
                            "-fx-border-radius: 8px; " +
                            "-fx-border-width: 1px; " +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0, 0, 2); " +
                            "-fx-max-width: 350px; " +
                            "-fx-pref-width: 350px;"
            );

            // Use the chart container (StackPane) for better positioning
            if (chartContainer != null) {
                chartContainer.getChildren().add(emptyMessage);
                // Center the message in the container
                StackPane.setAlignment(emptyMessage, javafx.geometry.Pos.CENTER);
            }
        });
    }

    /**
     * Gets appropriate empty message based on current timeframe
     */
    private String getEmptyChartMessage() {
        switch (currentTimeFrame) {
            case "TODAY":
                return "No sessions recorded today.\nStart a pomodoro timer to see your progress!";
            case "WEEK":
                return "No sessions recorded this week.\nYour weekly progress will appear here.";
            case "MONTH":
                return "No sessions recorded this month.\nYour monthly statistics will appear here.";
            default:
                return "No session data available.\nStart using the timer to track your progress!";
        }
    }

    /**
     * Adds hover effects and tooltips to area chart data points
     */
    private void addAreaChartInteractivity(XYChart.Series<String, Number> series, String seriesName) {
        for (XYChart.Data<String, Number> data : series.getData()) {
            Node node = data.getNode();
            if (node != null) {

                // Ensure the symbol is visible
                node.setVisible(true);
                node.setManaged(true);

                // Create tooltip with detailed information
                String tooltipText = String.format("%s Time on %s: %s",
                        seriesName,
                        data.getXValue(),
                        formatDuration(data.getYValue().intValue()));

                Tooltip tooltip = new Tooltip(tooltipText);
                tooltip.setShowDelay(Duration.millis(100));
                tooltip.setHideDelay(Duration.millis(100));
                Tooltip.install(node, tooltip);

                // Store original style and properties
                final String originalStyle = node.getStyle();
                final double originalScaleX = node.getScaleX();
                final double originalScaleY = node.getScaleY();

                // Add hover effects with proper cleanup
                node.setOnMouseEntered(event -> {

                    // Remove any existing hover class first
                    node.getStyleClass().remove("chart-symbol-hover");

                    // Apply hover effects
                    node.setScaleX(3);
                    node.setScaleY(3);
                    node.setStyle(originalStyle + "; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 3);");
                    node.getStyleClass().add("chart-symbol-hover");
                    node.toFront(); // Bring to front
                });

                node.setOnMouseExited(event -> {

                    // Reset all properties to original values
                    node.setScaleX(originalScaleX);
                    node.setScaleY(originalScaleY);
                    node.setStyle(originalStyle);
                    node.getStyleClass().remove("chart-symbol-hover");

                    // Force a refresh to ensure changes are applied
                    Platform.runLater(() -> {
                        node.applyCss();
                    });
                });
            }
        }
    }

    /**
     * Adds hover effects to the area chart fill areas
     */
    private void addAreaFillInteractivity() {
        // Add hover effects to the chart area fills
        for (Node node : areaChart.lookupAll(".chart-series-area-fill")) {
            // Store the original style
            final String originalStyle = node.getStyle();
            final String originalOpacity = node.getOpacity() + "";

            node.setOnMouseEntered(event -> {
                node.setStyle("-fx-opacity: 0.7;");
            });

            node.setOnMouseExited(event -> {
                node.setOpacity(0.3);
                node.setStyle(originalStyle); // Reset to original style
            });
        }

        // Also add interactivity to chart lines
        for (Node node : areaChart.lookupAll(".chart-series-area-line")) {
            // Store the original style and stroke width
            final String originalStyle = node.getStyle();

            node.setOnMouseEntered(event -> {
                // Only add stroke width if not already present
                String currentStyle = node.getStyle();
                if (!currentStyle.contains("-fx-stroke-width")) {
                    node.setStyle(originalStyle + "; -fx-stroke-width: 5px;");
                } else {
                    // Replace existing stroke width
                    String newStyle = currentStyle.replaceAll("-fx-stroke-width:\\s*\\d+px", "-fx-stroke-width: 5px");
                    node.setStyle(newStyle);
                }
            });

            node.setOnMouseExited(event -> {
                // Reset to original style completely
                node.setStyle(originalStyle);
                // Force a style refresh
                Platform.runLater(() -> {
                    node.applyCss();
                    node.autosize();
                });
            });
        }
    }

    /**
     * Applies styling to the area chart series
     * @param series the data points / lines of the chart
     * @param styleClass the applied styles
     */
    private void applySeriesStyles(XYChart.Series<String, Number> series, String styleClass) {
        Timeline retryStyling = new Timeline(
                new KeyFrame(Duration.millis(50), e -> {
                    Node seriesNode = series.getNode();

                    if (seriesNode != null) {
                        if (!seriesNode.getStyleClass().contains(styleClass)) {
                            seriesNode.getStyleClass().add(styleClass);
                        }

                        Node line = seriesNode.lookup(".chart-series-line");
                        if (line != null && !line.getStyleClass().contains(styleClass + "-line")) {
                            line.getStyleClass().add(styleClass + "-line");
                        }
                    }
                })
        );
        retryStyling.setCycleCount(10);
        retryStyling.play();
    }

    /**
     * Load and update the summary table and appropriate chart
     * @param start the first date to include (inclusive)
     * @param end the last date to include (inclusive)
     */
    private void loadStatsForRange(LocalDate start, LocalDate end) {
        // Only update if range changed
        if (start.equals(previousStart) && end.equals(previousEnd)) {
            return; // Same range — do nothing
        }
        // Cache new range
        previousStart = start;
        previousEnd = end;

        Map<String, SessionStat> filteredStats = sessionTracker.getDailySessionStats(start, end);
        updateSummaryTable(start, end);

        // Switch chart view
        switchChartView();

        // Load appropriate chart based on timeframe
        if ("TODAY".equals(currentTimeFrame)) {
            loadTodayPieChart(filteredStats);
        } else {
            loadAreaChart(filteredStats);
        }
    }

    /**
     * Update the summary table with total stats
     * @param start the first date to include
     * @param end the last date to include
     */
    private void updateSummaryTable(LocalDate start, LocalDate end) {
        int focusMinutes = sessionTracker.getFocusTimeBetween(start, end).toMinutesPart() +
                sessionTracker.getFocusTimeBetween(start, end).toHoursPart() * 60;
        int breakMinutes = sessionTracker.getBreakTimeBetween(start, end).toMinutesPart() +
                sessionTracker.getBreakTimeBetween(start, end).toHoursPart() * 60;
        int sessionCount = sessionTracker.getSessionCountBetween(start, end);
        int totalMinutes = focusMinutes + breakMinutes;

        ObservableList<SessionStat> summary = FXCollections.observableArrayList();
        summary.add(new SessionStat(
                formatDuration(focusMinutes),
                formatDuration(breakMinutes),
                sessionCount,
                formatDuration(totalMinutes)
        ));

        focusTimeColumn.setCellValueFactory(new PropertyValueFactory<>("focusTime"));
        breakTimeColumn.setCellValueFactory(new PropertyValueFactory<>("breakTime"));
        sessionsColumn.setCellValueFactory(new PropertyValueFactory<>("sessionCount"));
        totalTimeColumn.setCellValueFactory(new PropertyValueFactory<>("totalTime"));

        summaryTable.setItems(summary);
        summaryTable.setFixedCellSize(45);
        summaryTable.prefHeightProperty().bind(summaryTable.fixedCellSizeProperty().multiply(1).add(28)); // 1 row + header

        summaryTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(SessionStat item, boolean empty) {
                super.updateItem(item, empty);
                setVisible(!empty && item != null);
                setPrefHeight(empty || item == null ? 0 : 40);
            }
        });
        summaryTable.setPlaceholder(new Label("")); // Clear default placeholder
    }

    /**
     * Adds hover effects to table rows
     */
    private void addTableInteractivity() {
        summaryTable.setRowFactory(tv -> {
            TableRow<SessionStat> row = new TableRow<SessionStat>() {
                @Override
                protected void updateItem(SessionStat item, boolean empty) {
                    super.updateItem(item, empty);
                    setVisible(!empty && item != null);
                    setPrefHeight(empty || item == null ? 0 : 40);
                }
            };

            // Add hover effect to table rows
            row.setOnMouseEntered(event -> {
                if (!row.isEmpty()) {
                    row.setStyle("-fx-background-color: #f0f8ff; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 2, 0, 0, 1);");
                }
            });

            row.setOnMouseExited(event -> {
                row.setStyle("");
            });

            return row;
        });
    }

    /**
     * Formats minutes into "Xh Ym" format.
     */
    private String formatDuration(int totalMinutes) {
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        return String.format("%dh %02dm", hours, minutes);
    }

}