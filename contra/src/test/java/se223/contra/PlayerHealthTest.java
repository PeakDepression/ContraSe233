package se223.contra;

// Import JUnit 5 tags
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import se223.contra.model.characters.Player;

/**
 * Unit tests for Player health, lives, and invincibility.
 */
public class PlayerHealthTest {

    private Player player;
    private long now;
    private static final int START_LIVES = 3;

    @BeforeEach
    public void setUp() {
        // Create a new player
        player = new Player(100, 100, START_LIVES);
        now = System.nanoTime();
    }

    @Test
    @DisplayName("Player starts with correct number of lives")
    public void testStartingLives() {
        assertEquals(START_LIVES, player.getLives(), "Player should start with " + START_LIVES + " lives.");
        assertFalse(player.isDead(), "Player should not be dead at the start.");
    }

    @Test
    @DisplayName("Player takes a hit and loses one life")
    public void testTakeHit() {
        player.takeHit(now);

        assertEquals(START_LIVES - 1, player.getLives(), "Player should have " + (START_LIVES - 1) + " lives after one hit.");
        assertFalse(player.isDead(), "Player should not be dead after one hit.");
    }

    @Test
    @DisplayName("Player dies after losing all lives")
    public void testPlayerDies() {
        // MODIFIED: Define a time step larger than the i-frame duration (900,000,000 ns)
        long timeBetweenHits = 1_000_000_000L; // 1 second

        // Hit the player 3 times, simulating time passing between each hit
        player.takeHit(now); // Lives = 2
        player.takeHit(now + timeBetweenHits); // Lives = 1
        player.takeHit(now + 2 * timeBetweenHits); // Lives = 0

        assertEquals(0, player.getLives(), "Player should have 0 lives.");
        assertTrue(player.isDead(), "Player should be dead after 3 hits.");
    }

    @Test
    @DisplayName("Player is invincible after taking a hit")
    public void testHitInvincibility() {
        // First hit
        player.takeHit(now);
        assertEquals(START_LIVES - 1, player.getLives(), "Player should have " + (START_LIVES - 1) + " lives.");

        // Second hit, immediately after (should be blocked by i-frames)
        player.takeHit(now + 1);

        // Check 1: Lives should NOT decrease
        assertEquals(START_LIVES - 1, player.getLives(), "Player should not lose a second life due to i-frames.");
    }

    @Test
    @DisplayName("Player is not invincible after i-frames expire")
    public void testInvincibilityExpires() {
        // First hit
        player.takeHit(now);
        assertEquals(START_LIVES - 1, player.getLives(), "Player should have " + (START_LIVES - 1) + " lives.");

        // Simulate time passing (900,000,000 ns i-frames)
        long timeAfterIFrames = now + 1_000_000_000;

        // Second hit, after i-frames expire
        player.takeHit(timeAfterIFrames);

        // Check 1: Lives should decrease again
        assertEquals(START_LIVES - 2, player.getLives(), "Player should lose a second life after i-frames expire.");
    }

    @Test
    @DisplayName("God mode prevents all damage")
    public void testGodMode() {
        player.setGodMode(true);
        assertTrue(player.isGodMode(), "God mode should be enabled.");

        // Hit the player 10 times
        for (int i = 0; i < 10; i++) {
            player.takeHit(now + i);
        }

        // Check 1: Lives should still be at the start
        assertEquals(START_LIVES, player.getLives(), "Player lives should not decrease in god mode.");

        // Check 2: Player should not be dead
        assertFalse(player.isDead(), "Player should not be dead in god mode.");
    }

    @Test
    @DisplayName("Player can take damage again after god mode is disabled")
    public void testGodModeToggle() {
        // Turn on god mode
        player.setGodMode(true);
        player.takeHit(now);
        assertEquals(START_LIVES, player.getLives(), "Player should not take damage in god mode.");

        // Turn off god mode
        player.setGodMode(false);
        assertFalse(player.isGodMode(), "God mode should be disabled.");

        // Hit player again
        player.takeHit(now + 1000);

        // Check: Lives should now decrease
        assertEquals(START_LIVES - 1, player.getLives(), "Player should take damage once god mode is off.");
    }
}