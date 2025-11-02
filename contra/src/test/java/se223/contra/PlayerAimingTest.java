package se223.contra;

// Import JUnit 5 tags
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import se223.contra.model.characters.Player;

/**
 * Unit tests for Player aiming actions (lookUp, lookDown).
 */
public class PlayerAimingTest {

    private Player player;

    @BeforeEach
    public void setUp() {
        // Create a new player and set to STANDING for all tests
        player = new Player(100, 100, 3);
        player.setCurrentState(Player.PlayerState.STANDING);
    }

    @Test
    @DisplayName("Player looks up")
    public void testLookUp() {
        player.lookUp(true);

        // Check 1: Is AimState correct?
        assertEquals(Player.AimState.UP, player.getAimState(), "Player AimState should be UP.");

        // Check 2: isLookingDown() should be false
        assertFalse(player.isLookingDown(), "isLookingDown() should be false when looking up.");
    }

    @Test
    @DisplayName("Player stops looking up")
    public void testStopLookingUp() {
        // First, look up
        player.lookUp(true);
        assertEquals(Player.AimState.UP, player.getAimState(), "Player should be UP initially.");

        // Now, stop looking up
        player.lookUp(false);

        // Check 1: AimState should return to STRAIGHT
        assertEquals(Player.AimState.STRAIGHT, player.getAimState(), "Player AimState should return to STRAIGHT.");
    }

    @Test
    @DisplayName("Player looks down")
    public void testLookDown() {
        player.lookDown(true);

        // Check 1: Is AimState correct?
        assertEquals(Player.AimState.DOWN, player.getAimState(), "Player AimState should be DOWN.");

        // Check 2: isLookingDown() should be true
        assertTrue(player.isLookingDown(), "isLookingDown() should be true.");
    }

    @Test
    @DisplayName("Player stops looking down")
    public void testStopLookingDown() {
        // First, look down
        player.lookDown(true);
        assertEquals(Player.AimState.DOWN, player.getAimState(), "Player should be DOWN initially.");

        // Now, stop looking down
        player.lookDown(false);

        // Check 1: AimState should return to STRAIGHT
        assertEquals(Player.AimState.STRAIGHT, player.getAimState(), "Player AimState should return to STRAIGHT.");

        // Check 2: isLookingDown() should be false
        assertFalse(player.isLookingDown(), "isLookingDown() should be false.");
    }

    @Test
    @DisplayName("Looking up overrides looking down")
    public void testLookUpOverridesLookDown() {
        // First, look down
        player.lookDown(true);
        assertEquals(Player.AimState.DOWN, player.getAimState(), "Player should be DOWN initially.");

        // Now, look up
        player.lookUp(true);

        // Check 1: AimState should now be UP
        assertEquals(Player.AimState.UP, player.getAimState(), "Player AimState should be UP.");

        // Check 2: isLookingDown() should be false
        assertFalse(player.isLookingDown(), "isLookingDown() should be false, even though lookDown(false) was not called.");
    }

    @Test
    @DisplayName("Looking down overrides looking up")
    public void testLookDownOverridesLookUp() {
        // First, look up
        player.lookUp(true);
        assertEquals(Player.AimState.UP, player.getAimState(), "Player should be UP initially.");

        // Now, look down
        player.lookDown(true);

        // Check 1: AimState should now be DOWN
        assertEquals(Player.AimState.DOWN, player.getAimState(), "Player AimState should be DOWN.");
    }
}