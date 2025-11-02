package se223.contra.model.stage;

import javafx.scene.image.Image;
import se223.contra.model.enemies.DropletMinion;
import se223.contra.model.enemies.FinalBoss;
import se223.contra.model.enemies.Minion;
import se223.contra.model.utilities.AssetManager;
import se223.contra.model.utilities.GameLogger;

import java.util.ArrayList;
import java.util.Iterator;

public class Boss3Stage implements Level {

    private static final int TILE_SIZE = 8;
    private static final double BG_SX = 2537; // Stage 2 Background
    private static final double BG_SY = -10;

    // A simple map with a floor
    private final int[][] collisionMap = {
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 0
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 1
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 2
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 3
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 4
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 5
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 6
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 7
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 8
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 9
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 10
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 11
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 12
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 13
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 14
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 15
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 16
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 17
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 18
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 19
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 20
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 21
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 22
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 23
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, // 24
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, // 25
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, // 26
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, // 27
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, // 28
            {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}  // 29
    };

    private final ArrayList<Minion> minions = new ArrayList<>();
    private final FinalBoss boss;
    private final ArrayList<DropletMinion> droplets = new ArrayList<>();

    private static final long DROPLET_RESPAWN_TIME_NS = 10_000_000_000L; // 10 seconds
    private long lastDropletSpawn = 0;

    private long bossDefeatedTime = 0;
    private static final long END_GAME_COUNTDOWN_NS = 5_000_000_000L; // 5 seconds

    public Boss3Stage() {
        // Add the boss
        this.boss = new FinalBoss(215, 105, this);
        minions.add(boss);

        // Add the initial droplets
        respawnDroplets();
    }

    // NEW: Allow GameController to get the boss
    public FinalBoss getBoss() {
        return boss;
    }

    @Override public int[][] getCollisionMap() { return collisionMap; }
    @Override public int getTileSize() { return TILE_SIZE; }
    @Override public double getBackgroundSx() { return BG_SX; }
    @Override public double getBackgroundSy() { return BG_SY; }
    @Override public double getPlayerSpawnX() { return 30; } // Left side
    @Override public double getPlayerSpawnY() { return 50; } // On the floor
    @Override public ArrayList<Minion> getMinions() { return minions; }
    @Override public Image getBackground() { return AssetManager.stage2Background; }

    /**
     * Called by GameController when boss is dead to start the end-game timer.
     * @param now Current timestamp
     */
    public void notifyBossDead(long now) {
        if (bossDefeatedTime == 0) { // Only set once
            GameLogger.info("Boss defeated! Starting end-game countdown...");
            this.bossDefeatedTime = now;
        }
    }

    /**
     * Gets the countdown text to display.
     * @param now Current timestamp
     * @return Formatted string or empty string
     */
    public String getCountdownText(long now) {
        if (bossDefeatedTime == 0) {
            return ""; // Boss not dead yet
        }
        long elapsed = now - bossDefeatedTime;
        long remainingNs = END_GAME_COUNTDOWN_NS - elapsed;
        if (remainingNs <= 0) {
            return ""; // Countdown finished
        }
        // Convert remaining nanoseconds to seconds, rounded up
        int remainingSeconds = (int) Math.ceil(remainingNs / 1_000_000_000.0);
        return "Detonation in: " + remainingSeconds;
    }

    @Override
    public long checkCompletion(double playerX, ArrayList<Minion> enemies) {
        // Check if boss is dead and countdown has finished
        if (bossDefeatedTime > 0) {
            long elapsed = System.nanoTime() - bossDefeatedTime;
            if (elapsed >= END_GAME_COUNTDOWN_NS) {
                return END_GAME_COUNTDOWN_NS; // Return a non-zero value to signal completion
            }
        }
        return -1; // Not complete
    }

    /**
     * Checks if all droplets are dead. If they are, starts the respawn timer.
     * @return true if all droplets are dead, false otherwise.
     */
    public boolean areDropletsDead() {
        // Remove any dead droplets from the list first
        droplets.removeIf(droplet -> !droplet.isAlive());

        if (droplets.isEmpty()) {
            if (lastDropletSpawn == 0) {
                // This is the first time they've all been killed
                GameLogger.info("All droplets destroyed! Boss is vulnerable.");
                lastDropletSpawn = System.nanoTime();
            } else if (System.nanoTime() - lastDropletSpawn > DROPLET_RESPAWN_TIME_NS) {
                // Timer is up, respawn them
                GameLogger.info("Respawning droplets!");
                respawnDroplets();
                return false; // They just respawned, so not dead
            }
            return true; // They are dead, and timer is running
        }
        return false; // Still droplets alive
    }

    /**
     * Adds a new enemy (like a Boulder or BossMinion) to the stage.
     * @param m The minion to add.
     */
    public void spawnEnemy(Minion m) {
        if (m != null) {
            minions.add(m);
        }
    }

    /**
     * (Re)spawns the droplets that make the boss vulnerable.
     */
    private void respawnDroplets() {
        // Clear any remaining (should be none, but good practice)
        droplets.clear();

        // Reset spawn timer
        lastDropletSpawn = 0;

        // Create new droplets and add them to both lists
        DropletMinion d1 = new DropletMinion(80, 52);
        DropletMinion d2 = new DropletMinion(128, 52);
        DropletMinion d3 = new DropletMinion(176, 52);

        droplets.add(d1);
        droplets.add(d2);
        droplets.add(d3);

        minions.add(d1);
        minions.add(d2);
        minions.add(d3);
    }

    @Override
    public boolean isGateOpen() { return false; } // No gate here

    @Override
    public void setGateOpen(boolean open) {} // No gate here
}
