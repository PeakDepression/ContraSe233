package se223.contra.model.stage;

import javafx.scene.image.Image;
import se223.contra.model.enemies.Minion;
import se223.contra.model.enemies.Mob;
import se223.contra.model.characters.Player;
import se223.contra.model.utilities.AssetManager;

import java.util.ArrayList;

public class Stage2 implements Level {

    private static final int TILE_SIZE = 8;
    private static final double BACKGROUND_SX = 220;
    private static final double BACKGROUND_SY = 0;

    private static final int EXIT_MARGIN_TILES = 2; // how close to the right edge to allow exit

    private final ArrayList<Minion> minions = new ArrayList<>();

    // (Left untouched, as requested)
    private final int[][] collisionMap = {
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 0
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 1
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 2
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 3
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 4
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 5
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 6
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 7
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 8
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 9
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 10
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 11
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 12
            {2,2,0,0,0,0,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2}, // 13
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 14
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 15
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 16
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 17
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3}, // 18
            {1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,1,1,1,1,1}, // 19
            {0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0}, // 20
            {0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0}, // 21
            {0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0}, //
            {0,1,0,0,0,0,1,1,1,1,1,0,0,0,0,0,1,1,1,1,1,0,0,0,0,1,0,0,0,0,0,0}, // 23
            {0,1,0,0,0,0,1,1,1,1,0,0,0,0,0,0,1,1,1,1,0,0,0,0,0,1,0,0,0,0,0,0}, // 24
            {1,1,0,0,0,0,1,1,1,1,0,0,0,0,0,0,1,1,1,1,0,0,0,0,0,1,1,1,1,1,1,1}, // 25
            {1,1,0,0,0,0,1,1,1,1,0,0,0,0,0,0,1,1,1,1,0,0,0,0,0,1,1,1,1,1,1,1}, // 26
            {1,1,0,0,0,0,1,1,1,1,0,0,0,0,0,0,1,1,1,1,0,0,0,0,0,1,1,1,1,1,1,1}, // 27
            {1,1,0,0,0,0,1,1,1,1,0,0,0,0,0,0,1,1,1,1,0,0,0,0,0,1,1,1,1,1,1,1}, //
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}  // 29
    };

    // Gate flag for Stage 2
    private boolean gateOpen = false;

    public Stage2() {
        minions.add(new Minion(70, 90));
        minions.add(new Minion(150, 90));
        minions.add(new Mob(50, 60, Player.Direction.LEFT));
    }

    @Override public int[][] getCollisionMap() { return collisionMap; }
    @Override public int getTileSize() { return TILE_SIZE; }
    @Override public double getBackgroundSx() { return BACKGROUND_SX; }
    @Override public double getBackgroundSy() { return BACKGROUND_SY; }
    @Override public double getPlayerSpawnX() { return -10; }
    @Override public double getPlayerSpawnY() { return 90; }
    @Override public ArrayList<Minion> getMinions() { return minions; }
    @Override public Image getBackground() { return AssetManager.stage2Background; }

    @Override public boolean isGateOpen() { return gateOpen; }
    @Override public void setGateOpen(boolean open) { gateOpen = open; }

    @Override
    public long checkCompletion(double playerX, ArrayList<Minion> enemies) {
        // 1) Open the gate once all minions are dead
        boolean allDead = true;
        for (Minion m : enemies) {
            if (m != null && m.isAlive()) { allDead = false; break; }
        }
        if (allDead) setGateOpen(true);

        // 2) Stage completes when player reaches the right edge (small margin)
        final int worldWidthPx = collisionMap[0].length * TILE_SIZE;
        final int exitMarginPx = 2 * TILE_SIZE;
        if (playerX >= (worldWidthPx - exitMarginPx)) {
            return System.nanoTime(); // Complete
        }

        return -1; // MODIFIED: Not complete
    }
}

