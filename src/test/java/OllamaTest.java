import static com.example.pomodoro.ai.ollamaQuery.OllamaPrompt;
import static com.example.pomodoro.ai.ollamaQuery.*;

import com.calendarfx.model.Entry;
import com.calendarfx.model.Interval;
import com.example.pomodoro.ai.ollamaQuery;
import com.example.pomodoro.model.Event;

import org.junit.jupiter.api.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class OllamaTest {

    public static String testTask = "study AI,high,5,5";

    @Test
    public void testStoreData(){
        storeData(2,testTask);
        String sql = "SELECT taskName FROM task where userID=2";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                // Retrieve data from result set
                String taskName = rs.getString("taskName");
                assertEquals("study AI",taskName);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching taskName: " + e.getMessage());
        }

        sql = "DELETE FROM task WHERE userID=2";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.execute();
        } catch (SQLException e) {
            System.err.println("Error deleting task: " + e.getMessage());
        }
    }

    @Test
    public void testOllamaQuery(){
        String data = query(OllamaPrompt("Study my software development lessons for the final test"));
//        System.out.println(data);
        String[] splittedData = new String[0];
        try{
            splittedData = data.split(",");
        } catch (Exception e) {
            System.err.println("Error in data: " + e.getMessage());
        }
        try {
            Integer.parseInt(splittedData[2]);
        }catch (NumberFormatException e){
            System.err.println("Error element is not int: " + e.getMessage());
        }
        try{
            Integer.parseInt(splittedData[3]);
        }catch (NumberFormatException e) {
            System.err.println("Error element is not int2: " + e.getMessage());
        }
    }

    @Test
    public void testOllamaQueryEmpty(){
        String data = query(OllamaPrompt("s"));
        assertEquals(data,"Not enough data");
    }
}