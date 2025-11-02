package se223.contra;

// Import JUnit 5 tags
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import se223.contra.model.characters.Player;
import se223.contra.model.effects.Bullet;
import se223.contra.model.effects.SpreadBullet;

import java.util.ArrayList;

/**
 * Unit tests for Player shooting actions.
 */
public class PlayerShootingTest {

    private Player player;
    private ArrayList<Bullet> bullets;
    private ArrayList<SpreadBullet> spreadBullets;
    private long now;

    // FIX: Ensure player is instantiated here, reliably.
    @BeforeEach
    public void setUp() {
        // Create a new player and set to STANDING for all tests
        player = new Player(100, 100, 3);
        player.setCurrentState(Player.PlayerState.STANDING);

        // Initialize lists to hold the bullets
        bullets = new ArrayList<>();
        spreadBullets = new ArrayList<>();

        // Get a consistent "current time"
        now = System.nanoTime();
    }

    @Test
    @DisplayName("Player setShooting(true) works")
    public void testSetShooting() {
        assertFalse(player.isShooting(), "Player should not be shooting initially.");
        player.setShooting(true);
        assertTrue(player.isShooting(), "Player should be shooting after setShooting(true).");
    }

    @Test
    @DisplayName("Player fires a single bullet (no spread)")
    public void testShootSingleBullet() {
        // We are testing the default, non-spread shot.
        player.shoot(bullets, spreadBullets, now);

        // Check 1: Was one bullet added to the correct list?
        assertEquals(1, bullets.size(), "Bullet list should contain 1 bullet.");

        // Check 2: Was the other list left empty?
        assertEquals(0, spreadBullets.size(), "SpreadBullet list should be empty.");

        // Check 3: Was the bullet owned by the PLAYER?
        assertEquals(Bullet.Owner.PLAYER, bullets.get(0).getOwner(), "Bullet owner should be PLAYER.");
    }

    @Test
    @DisplayName("Player fires a spread-shot")
    public void testShootSpreadShot() {
        player.toggleSpreadShot(); // Turn spread ON
        player.shoot(bullets, spreadBullets, now);

        // Check 1: Was one bullet added to the correct list?
        assertEquals(3, spreadBullets.size(), "SpreadBullet list should contain 3 pellets.");

        // Check 2: Was the other list left empty?
        assertEquals(0, bullets.size(), "Bullet list should be empty.");

        // Check 3: Were the pellets owned by the PLAYER?
        assertEquals(SpreadBullet.Owner.PLAYER, spreadBullets.get(0).getOwner(), "Pellet owner should be PLAYER.");
    }

    @Test
    @DisplayName("Player shooting observes cooldown")
    public void testShootingCooldown() {
        // Fire one shot
        player.shoot(bullets, spreadBullets, now);
        assertEquals(1, bullets.size(), "Should have 1 bullet after first shot.");

        // Try to fire again immediately (1 nanosecond later)
        player.shoot(bullets, spreadBullets, now + 1);

        // Check 1: No new bullet should be fired
        assertEquals(1, bullets.size(), "Bullet count should still be 1 due to cooldown.");

        // Simulate time passing (SHOT_COOLDOWN is 250,000,000 ns)
        long timeAfterCooldown = now + 300_000_000;
        player.shoot(bullets, spreadBullets, timeAfterCooldown);

        // Check 2: A new bullet should be fired now
        assertEquals(2, bullets.size(), "Bullet count should be 2 after cooldown expires.");
    }
}
