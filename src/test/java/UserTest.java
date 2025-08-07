import com.example.pomodoro.dao.UserDAO;
import com.example.pomodoro.model.User;

import com.example.pomodoro.util.Database;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    public void testUserCreation() {
        Connection conn = Database.Connect();

        try {
            conn.createStatement().executeUpdate("DELETE FROM users WHERE email='test@example.com'");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        UserDAO.register("test@example.com", "Test User", "password123");

        UserDAO.signInResult testlogin = UserDAO.signIn("test@example.com", "password123");

        User user = testlogin.getUser();

        assertEquals("test@example.com", user.getEmail());
        assertEquals("password123", user.getPassword());
        assertEquals("Test User", user.getName());
    }

    @Test
    public void testSetName() {
        User user = new User(1, "test@example.com", "password123", "Old Name");
        user.setName("New Name");

        assertEquals("New Name", user.getName());
    }

    @Test
    public void testValidateEmail_ValidEmail() {
        assertTrue(UserDAO.validateEmail("test@example.com"));
    }

    @Test
    public void testValidateEmail_InvalidEmail() {
        assertFalse(UserDAO.validateEmail("invalid-email"));
    }

    @Test
    public void testSignIn_InvalidCredentials() {
        UserDAO.signInResult result = UserDAO.signIn("nonexistent@example.com", "wrongpass");
        assertNull(result.getUser());
        assertEquals("Login failed - invalid credentials", result.getMessage());
    }

    @Test
    public void testSignIn_EmptyFields() {
        UserDAO.signInResult result = UserDAO.signIn("", "");
        assertNull(result.getUser());
        assertEquals("E-Mail and password cannot be empty", result.getMessage());
    }

    @Test
    public void testRegister_EmptyFields() {
        UserDAO.signInResult result = UserDAO.register("", "Name", "");
        assertNull(result.getUser());
        assertEquals("E-Mail and password cannot be empty", result.getMessage());
    }
}
