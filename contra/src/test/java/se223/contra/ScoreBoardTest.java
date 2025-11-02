package se223.contra;

// Import JUnit 5 tags
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import se223.contra.controller.ScoreBoard;

/**
 * Unit tests for the static ScoreBoard class.
 * Ensures scoring is correctly added and reset between tests.
 */
public class ScoreBoardTest {

    // This method runs before each @Test to ensure a clean state
    @BeforeEach
    public void setUp() {
        // Reset the score to 0 before every test
        // This is crucial for static classes.
        ScoreBoard.reset();
    }

    @Test
    @DisplayName("ScoreBoard starts at zero")
    public void testInitialScore() {
        assertEquals(0, ScoreBoard.getScore(), "ScoreBoard should initialize to 0.");
    }

    @Test
    @DisplayName("ScoreBoard adds points correctly")
    public void testAddScore() {
        // Add 100 points
        ScoreBoard.add(100);
        assertEquals(100, ScoreBoard.getScore(), "Score should be 100 after adding 100 (Minion kill).");

        // Add 500 more points
        ScoreBoard.add(500);
        assertEquals(600, ScoreBoard.getScore(), "Score should be 600 after adding 500 more (Turret kill).");
    }

    @Test
    @DisplayName("ScoreBoard resets to zero")
    public void testResetScore() {
        // Add some points
        ScoreBoard.add(1000);
        assertEquals(1000, ScoreBoard.getScore(), "Score should be 1000 before reset.");

        // Reset
        ScoreBoard.reset();

        // Check if score is 0
        assertEquals(0, ScoreBoard.getScore(), "Score should be 0 after reset.");
    }

    @Test
    @DisplayName("ScoreBoard handles complex additions")
    public void testComplexAdditions() {
        // Boss 1 Turret (500)
        ScoreBoard.add(500);
        // Minion (100)
        ScoreBoard.add(100);
        // Boss 2/3 Core (1000)
        ScoreBoard.add(1000);

        assertEquals(1600, ScoreBoard.getScore(), "Total score should be 1600.");
    }
}
