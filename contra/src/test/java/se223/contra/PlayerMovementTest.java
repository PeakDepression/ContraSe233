package se223.contra;

// Import JUnit 5 tags
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import se223.contra.model.characters.Player;

/**
 * Unit tests for Player movement actions (move, stop, jump).
 * NOTE: This test class does not use JavaFX or a Level. It only tests
 * the immediate state changes (velocity and player state enum).
 */
public class PlayerMovementTest {

    private Player player;

    // This method runs before each @Test
    // FIX: Ensure player is instantiated here, reliably.
    @BeforeEach
    public void setUp() {
        // Create a new player at a standard position (100, 100) with 3 lives
        // We set the initial state to STANDING for predictable tests
        player = new Player(100, 100, 3);
        player.setCurrentState(Player.PlayerState.STANDING);
    }

    @Test
    @DisplayName("Player moves left")
    public void testMoveLeft() {
        player.moveLeft();

        // Check 1: Is velocity set correctly?
        // We expect velX to be negative (MOVE_SPEED is 1.0)
        assertEquals(-1.0, player.getVelX(), "Player velX should be -1.0 when moving left.");

        // Check 2: Is the facing direction correct?
        assertEquals(Player.Direction.LEFT, player.getFacingDirection(), "Player should be facing LEFT.");

        // Check 3: Did the state change from STANDING to RUNNING?
        assertEquals(Player.PlayerState.RUNNING, player.getCurrentState(), "Player state should be RUNNING.");
    }

    @Test
    @DisplayName("Player moves right")
    public void testMoveRight() {
        player.moveRight();

        // Check 1: Is velocity set correctly?
        assertEquals(1.0, player.getVelX(), "Player velX should be 1.0 when moving right.");

        // Check 2: Is the facing direction correct?
        assertEquals(Player.Direction.RIGHT, player.getFacingDirection(), "Player should be facing RIGHT.");

        // Check 3: Did the state change from STANDING to RUNNING?
        assertEquals(Player.PlayerState.RUNNING, player.getCurrentState(), "Player state should be RUNNING.");
    }

    @Test
    @DisplayName("Player stops moving from RUNNING")
    public void testStopMove() {
        // First, make the player run
        player.moveRight();
        assertEquals(Player.PlayerState.RUNNING, player.getCurrentState(), "Player should be RUNNING initially.");

        // Now, stop the player
        player.stopMove();

        // Check 1: Is velocity zero?
        assertEquals(0.0, player.getVelX(), "Player velX should be 0.0 when stopped.");

        // Check 2: Did the state change back to STANDING?
        assertEquals(Player.PlayerState.STANDING, player.getCurrentState(), "Player state should be STANDING.");
    }

    @Test
    @DisplayName("Player jumps from STANDING")
    public void testJump() {
        player.jump();

        // Check 1: Is vertical velocity set to JUMP_STRENGTH (-6.0)?
        assertEquals(-6.0, player.getVelY(), "Player velY should be JUMP_STRENGTH (-6.0).");

        // Check 2: Did the state change to JUMPING?
        assertEquals(Player.PlayerState.JUMPING, player.getCurrentState(), "Player state should be JUMPING.");
    }

    @Test
    @DisplayName("Player cannot jump while JUMPING")
    public void testNoDoubleJump() {
        // First jump
        player.jump();
        double firstJumpVel = player.getVelY();
        assertEquals(Player.PlayerState.JUMPING, player.getCurrentState(), "Player should be JUMPING.");

        // Try to jump again immediately
        player.jump();

        // Check 1: Velocity should not have been reset (no double jump)
        assertEquals(firstJumpVel, player.getVelY(), "Player velY should not change on a double-jump attempt.");
    }

    @Test
    @DisplayName("Player cannot jump while FALLING")
    public void testNoJumpWhileFalling() {
        // Manually set player to FALLING
        player.setCurrentState(Player.PlayerState.FALLING);
        player.setVelY(2.0); // Set some positive (downward) velocity

        // Try to jump
        player.jump();

        // Check 1: Velocity should not have changed
        assertEquals(2.0, player.getVelY(), "Player velY should not change when trying to jump while falling.");

        // Check 2: State should still be FALLING
        assertEquals(Player.PlayerState.FALLING, player.getCurrentState(), "Player state should remain FALLING.");
    }
}
