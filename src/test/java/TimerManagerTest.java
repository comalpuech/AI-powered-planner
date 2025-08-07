import com.example.pomodoro.model.TimerManager;



import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimerManagerTest {

    private TimerManager timerManager;

    @BeforeEach
    void setUp() {
        timerManager = TimerManager.getInstance();
        timerManager.resetTimer(25); // reset to a clean state
    }

    @Test
    void testInitialState() {
        assertFalse(timerManager.isRunning(), "Timer should not be running initially.");
        assertEquals(25, timerManager.getMinutes(), "Timer should start at 25 minutes.");
        assertEquals(0, timerManager.getSeconds(), "Timer seconds should start at 0.");
        assertTrue(timerManager.isWorkSession(), "Should start as a work session.");
    }

    @Test
    void testResetTimer() {
        timerManager.resetTimer(30);
        assertEquals(30, timerManager.getMinutes(), "Timer should reset to 30 minutes.");
        assertEquals(0, timerManager.getSeconds(), "Seconds should reset to 0.");
        assertFalse(timerManager.isRunning(), "Timer should be paused after reset.");
    }

    @Test
    void testIsRunningManually() {

        timerManager.pauseTimer();
        assertFalse(timerManager.isRunning(), "Timer should be paused after manual pause.");


        timerManager.resetTimer(20);
        assertFalse(timerManager.isRunning(), "Timer should stay paused after reset.");
    }



    @Test
    void testSingletonBehavior() {
        TimerManager anotherInstance = TimerManager.getInstance();
        assertSame(timerManager, anotherInstance, "TimerManager should be singleton.");
    }


}
