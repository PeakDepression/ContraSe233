package se223.contra.model.stage;

import javafx.scene.image.Image;
import se223.contra.model.enemies.Minion;

import java.util.ArrayList;

/**
 * Minimal, stage-friendly contract.
 * Each Level supplies: map, background window on the big sheet, spawn, enemies.
 * checkCompletion() remains simple so you can decide per-level behaviour.
 *
 * Gate tile:
 * - Tile value 3 = gate. Acts like SOLID until isGateOpen()==true.
 */
public interface Level {
    // Tile/collision
    int[][] getCollisionMap();
    int getTileSize();

    // Background window (sx, sy within the big stage sheet, width/height are handled by GamePane)
    double getBackgroundSx();
    double getBackgroundSy();

    // Player spawn
    double getPlayerSpawnX();
    double getPlayerSpawnY();

    // Enemies for this level (minions or placeholder turrets for the boss wall)
    ArrayList<Minion> getMinions();

    Image getBackground();

    /**
     * MODIFIED: Now returns a long.
     * -1 = not complete.
     * >= 0 = complete (and the value is the timestamp of the completion event)
     */
    long checkCompletion(double playerX, ArrayList<Minion> enemies);

    /** Optional label for logging/debug HUD */
    default String getName() {
        return this.getClass().getSimpleName();
    }

    // ---------- Gate controls (tile = 3) ----------
    /** When false: tile 3 behaves like a solid wall; when true: pass-through. */
    default boolean isGateOpen() { return false; }

    /** Stages may flip the switch when their condition is met. */
    default void setGateOpen(boolean open) { /* no-op by default */ }
}