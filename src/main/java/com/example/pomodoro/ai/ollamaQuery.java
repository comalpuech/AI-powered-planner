package com.example.pomodoro.ai;

import com.example.pomodoro.util.Database;

import java.util.concurrent.CountDownLatch;
import java.sql.*;

/**
 * Provides functionality to query the Ollama local language model for task planning and to optionally store the response in the database.
 */
public class ollamaQuery {

    /**
     * Static class holding the response from Ollama.
     */
    public static class Response {
        public static String response = null;
    }

    /**
     * Callback listener to handle asynchronous response from Ollama.
     */
    static class MyResponseListener implements ResponseListener {
        @Override
        public void onResponseReceived(OllamaResponse response, CountDownLatch latch) {
            if (response != null && response.getResponse() != null) {
                Response.response = response.getResponse().trim();
            } else {
                System.err.println("Received null response or empty response from Ollama.");
            }
            latch.countDown();
        }
    }

    /**
     * Sends a prompt to the Ollama local LLM and retrieves the result.
     *
     * @param data The prompt to send.
     * @return A formatted string response from Ollama.
     */
    public static String query(String data) {
        String apiURL = "http://127.0.0.1:11434/api/generate/";
        String model = "llama3.2";
        CountDownLatch latch = new CountDownLatch(1);
        OllamaResponseFetcher fetcher = new OllamaResponseFetcher(apiURL);
        Response.response = null;
        fetcher.fetchAsynchronousOllamaResponse(model, data, new MyResponseListener(), latch);
        try {
            latch.await();  // Block the main thread until the latch count reaches zero
        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        }
        return Response.response;
    }

    /**
     * Connection instance for SQLite database.
     */
    public static Connection connection = Database.Connect();

    /**
     * Saves the response from Ollama into the database (simplified version).
     * <br>NOTE: Prefer using Task.storeTask instead for full feature support.
     *
     * @param userID ID of the user the task belongs to.
     * @param data   A comma-separated string from Ollama: "taskName, priority, dueDate".
     * @return Status message indicating success or failure.
     */
    public static String storeData(int userID, String data) {
        String[] parsedData = data.split(",");
        String sql = "INSERT INTO task(userID,taskName,priority, dueDate) VALUES(?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userID);
            pstmt.setString(2, parsedData[0]);
            pstmt.setString(3, parsedData[1]);
            pstmt.setString(4, parsedData[2]);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                return "data was stored";
            } else {
                return "data wasn't stored";
            }
        } catch (SQLException e) {
            return "Error in data from Ollama";
        }
    }

    /**
     * Builds a prompt for Ollama to generate task data based on the Pomodoro technique.
     *
     * @param task_description Description of the task.
     * @return Prompt formatted to instruct the model to return taskName, priority, sessions, and break.
     */
    public static String OllamaPrompt(String task_description) {
        return "You are an assistant who helps organize tasks and projects into time blocks for scheduling based on the pomodoro technique. I will give you a task description and you will have to respond with the following details in a structured format:<br>" +
                "Task name: It should be a small name that summarize at best the task" +
                "Priority: The importance of the task (e.g., Low, Medium, High).<br>" +
                "Number of Sessions: How many Pomodoro-style sessions it will take to complete the task (based on 25 minute sessions).<br>" +
                "Time between sessions: You can base your answer on the fact that it's usually 5 minutes <br>" +
                "<br>" +
                "Make sure your responses are strictly data in the format requested, no spaces between the commas, with no additional information or explanations(never write hours or minutes), so that it can be directly used to plan and schedule tasks.<br>" +
                "<br>" +
                "If you don't have enough data like a near empty description and you won't receive anything else than this one message so return this string if not task description: Not enough data" +
                "Here is an example format for the response:<br>" +
                "Study software lessons,High,4,5" +
                "I will now give you the task you have to analyse:<br>" +
                "<br>" +
                task_description;
    }

    // task_desc = task description, estimated time, divide into sub task is true/false

    /**
     * New prompt format that optionally splits the task into subtasks with estimated times.
     *
     * @param task_desc Structured task description.
     * @return Prompt that instructs the model to return either a subtask breakdown or single task based on flags.
     */
    public static String newPrompt(String task_desc) {
        return "You are an assistant that organizes tasks and projects into time blocks based on the Pomodoro Technique. I will give you a task description, and you must respond using a structured format. Follow the rules below carefully: " +
                "Input format: " +
                "<task name>,<total estimated time in hours>,divide into sub-tasks is <true/false>" +
                "If divide into sub-tasks is true, then:" +
                "Break the task into sub-tasks, clearly naming each one." +
                "Assign estimated times to each sub-task so that the total matches the original time provided." +
                "Format your response as:" +
                "<task name>; <sub-task name> <time> ; <sub-task name> <time> ; ..." +
                "Use the example provided only for inspiration:" +
                "Example: English essay,4 hours,divide into sub-tasks is true. " +
                "Result : " +
                "introduction 1 hour ; argument 1 hour ; argument 1 hour ; conclusion 1 hour." +
                "If divide into sub-tasks is false, then:" +
                "Only return the task name." +
                "Important constraints:" +
                "Use only the format described above." +
                "Do not add any explanations or extra information in your response. " +
                "Ensure the total estimated time of sub-tasks equals the original task time. (if it's 10 hours then the sub-task time addition should be 10)" +
                "Sub-tasks must be separated by semicolons and appear on a single line. " +
                "Now, analyze the following task:" +
                task_desc;
    }

    /**
     * Sample manual test for running prompts against the local Ollama model.
     *
     * @param agrs Command-line arguments (unused).
     */
    public static void main(String[] agrs) {
        // String data = query(OllamaPrompt("Study my software development lessons for the final test"));
        // System.out.println(data);

        String str1 = "Study my software development lessons for the final test,4 hours,divide into sub task is false";
        String data1 = query(newPrompt(str1));
        System.out.println("prompt : " + str1);
        System.out.println("answer : \n" + data1);

        String str2 = "Research paper on nature,5 hours,divide into sub task is true";
        String data2 = query(newPrompt(str2));
        System.out.println("prompt : " + str2);
        System.out.println("answer :\n" + data2);

        //System.out.println(storeData(1,data));
    }
}
