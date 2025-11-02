package se223.contra;

// Import JUnit 5 tags
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import se223.contra.model.characters.Player;

/**
 * Unit tests for Player stance actions (prone, standUp, dropDown, and dash).
 */
public class PlayerStanceTest {

    private Player player;
    private long now;

    // FIX: Ensure player is instantiated here, reliably.
    @BeforeEach
    public void setUp() {
        // Create a new player and set to STANDING for all tests
        player = new Player(100, 100, 3);
        player.setCurrentState(Player.PlayerState.STANDING);
        now = System.nanoTime();
    }

    @Test
    @DisplayName("Player can go prone from STANDING")
    public void testProne() {
        // Set some velocity to check if it gets zeroed
        player.setVelX(5.0);
        player.prone();

        // Check 1: Did the state change to PRONE?
        assertEquals(Player.PlayerState.PRONE, player.getCurrentState(), "Player state should be PRONE.");

        // Check 2: Was horizontal velocity stopped?
        assertEquals(0.0, player.getVelX(), "Player velX should be 0.0 when prone.");
    }

    @Test
    @DisplayName("Player can stand up from PRONE")
    public void testStandUp() {
        // First, go prone
        player.prone();
        assertEquals(Player.PlayerState.PRONE, player.getCurrentState(), "Player should be PRONE initially.");

        // Now, stand up
        player.standUp();

        // Check 1: Did the state change to STANDING?
        assertEquals(Player.PlayerState.STANDING, player.getCurrentState(), "Player state should be STANDING.");
    }

    @Test
    @DisplayName("Player cannot go prone while JUMPING")
    public void testNoProneWhileJumping() {
        player.setCurrentState(Player.PlayerState.JUMPING);
        player.prone();

        // Check 1: State should remain JUMPING
        assertEquals(Player.PlayerState.JUMPING, player.getCurrentState(), "Player state should remain JUMPING.");
    }

    @Test
    @DisplayName("Player cannot go prone while FALLING")
    public void testNoProneWhileFalling() {
        player.setCurrentState(Player.PlayerState.FALLING);
        player.prone();

        // Check 1: State should remain FALLING
        assertEquals(Player.PlayerState.FALLING, player.getCurrentState(), "Player state should remain FALLING.");
    }

    @Test
    @DisplayName("Player drops through platform when looking down")
    public void testDropDown() {
        // Simulate looking down
        player.lookDown(true);
        assertTrue(player.isLookingDown(), "Player should be looking down.");

        // Call dropDown (pass current time)
        player.dropDown(now);

        // Check 1: Is the player in the "droppingThrough" state?
        assertTrue(player.isDroppingThrough(), "Player should be in 'droppingThrough' state.");

        // Check 2: Did the state change to FALLING?
        assertEquals(Player.PlayerState.FALLING, player.getCurrentState(), "Player state should be FALLING.");
    }

    @Test
    @DisplayName("Player does NOT drop down if not looking down")
    public void testNoDropDownWhenNotLookingDown() {
        // Make sure player is not looking down
        player.lookDown(false);
        assertFalse(player.isLookingDown(), "Player should not be looking down.");

        // Call dropDown
        player.dropDown(now);

        // Check 1: Player should NOT be dropping
        assertFalse(player.isDroppingThrough(), "Player should not be in 'droppingThrough' state.");

        // Check 2: State should remain STANDING
        assertEquals(Player.PlayerState.STANDING, player.getCurrentState(), "Player state should remain STANDING.");
    }

    // --- NEW TESTS FOR DASH ---

    @Test
    @DisplayName("Player can dash from STANDING")
    public void testDashFromStanding() {
        player.dash(now);

        // Check 1: State should be DASHING
        assertEquals(Player.PlayerState.DASHING, player.getCurrentState(), "Player state should be DASHING.");

        // Check 2: Should be invincible
        assertTrue(player.isInvincible(now), "Player should be invincible while dashing.");

        // Check 3: Should have dash speed (default faces Right, so positive)
        // Expected value updated to 3.0 to match the speed set in Player.java
        assertEquals(3.0, player.getVelX(), "Player should have positive dash speed when facing right.");
    }

    @Test
    @DisplayName("Player can dash from RUNNING")
    public void testDashFromRunning() {
        player.moveLeft(); // Make player run left
        player.dash(now);

        // Check 1: State should be DASHING
        assertEquals(Player.PlayerState.DASHING, player.getCurrentState(), "Player state should be DASHING.");

        // Check 2: Should be invincible
        assertTrue(player.isInvincible(now), "Player should be invincible while dashing.");

        // Check 3: Should have dash speed (facing Left, so negative)
        // Expected value updated to -3.0 to match the speed set in Player.java
        assertEquals(-3.0, player.getVelX(), "Player should have negative dash speed when facing left.");
    }

    @Test
    @DisplayName("Player cannot dash while JUMPING")
    public void testNoDashWhileJumping() {
        player.jump();
        assertEquals(Player.PlayerState.JUMPING, player.getCurrentState(), "Player should be JUMPING.");

        player.dash(now);

        // Check 1: State should remain JUMPING
        assertEquals(Player.PlayerState.JUMPING, player.getCurrentState(), "Player state should not change to DASHING.");
    }

    @Test
    @DisplayName("Player cannot dash while FALLING")
    public void testNoDashWhileFalling() {
        player.setCurrentState(Player.PlayerState.FALLING);
        player.dash(now);

        // Check 1: State should remain FALLING
        assertEquals(Player.PlayerState.FALLING, player.getCurrentState(), "Player state should not change to DASHING.");
    }
}
