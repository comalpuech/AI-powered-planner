import com.example.pomodoro.dao.UserDAO;
import com.example.pomodoro.model.Event;
import com.example.pomodoro.model.Task;
import com.example.pomodoro.model.User;
import com.example.pomodoro.util.Database;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TaskEventTest {

    @Test
    @Order(1)
    public void createTaskTest() {
        Database.initialiseTables();
        UserDAO.register("tasktester@example.com", "John Tasker", "ilovetasks!");
        UserDAO.signInResult login = UserDAO.signIn("tasktester@example.com", "ilovetasks!");

        User user = login.getUser();

        if(user.getTasks().size() > 0) {
            user.getTasks().forEach(
                    task -> {
                        task.getEvents().forEach(event -> {
                            event.deleteEvent();}
                        );
                        task.deleteTask();
                    }
            );
        }

        Task testtask = new Task(user.getId(), "Test Task", "High", "Simple", LocalDate.of(2025, 6, 15), "Big task testing due on this date!");
        Task.storeTask(testtask);

        assertEquals("Test Task", user.getTasks().getFirst().getTaskName());
    }

    @Test
    @Order(2)
    public void createEventTest() {
        UserDAO.register("tasktester@example.com", "John Tasker", "ilovetasks!");
        UserDAO.signInResult login = UserDAO.signIn("tasktester@example.com", "ilovetasks!");

        User user = login.getUser();

        int taskID = user .getTasks().getFirst().getTaskID();

        Event testevent = new Event(taskID, "Test Event 1", LocalDate.of(2025, 6, 10), LocalTime.of(10, 0, 0), LocalTime.of(11, 30, 0));
        Event testevent2 = new Event(taskID, "Test Event 2", LocalDate.of(2025, 6, 11), LocalTime.of(11, 0, 0), LocalTime.of(12, 30, 0));
        Event testevent3 = new Event(taskID, "Test Event 3", LocalDate.of(2025, 6, 12), LocalTime.of(12, 0, 0), LocalTime.of(13, 30, 0));

        Event.storeEvent(testevent);
        Event.storeEvent(testevent2);
        Event.storeEvent(testevent3);

        assertEquals("Test Event 1", user.getTasks().getFirst().getEvents().get(0).getEventName());
        assertEquals(LocalDate.of(2025, 6, 11), user.getTasks().getFirst().getEvents().get(1).getDate());
        assertEquals(LocalTime.of(12, 0, 0), user.getTasks().getFirst().getEvents().get(2).getStartTime());
    }
}