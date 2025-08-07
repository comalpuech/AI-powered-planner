
import com.example.pomodoro.model.User;
import com.example.pomodoro.util.Session;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SessionTest {

    @Test
    public void testSetAndGetCurrentUser() {
        User user = new User(1, "session@example.com", "pass", "Session User");
        Session.setCurrentUser(user);

        assertNotNull(Session.getCurrentUser());
        assertEquals("session@example.com", Session.getCurrentUser().getEmail());
    }

    @Test
    public void testClearSession() {
        Session.setCurrentUser(new User(1, "clear@example.com", "pass", "Clear User"));
        Session.clear();

        assertNull(Session.getCurrentUser());
        assertNull(Session.getPendingPage());
    }

    @Test
    public void testPendingPage() {
        Session.setPendingPage("/timer");
        assertEquals("/timer", Session.getPendingPage());

        Session.clearPendingPage();
        assertNull(Session.getPendingPage());
    }
}
