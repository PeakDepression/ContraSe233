package se223.contra.model.stage;

import javafx.scene.image.Image;
import se223.contra.model.enemies.DefenseWallBoss;
import se223.contra.model.enemies.Minion;
import se223.contra.model.utilities.AssetManager;

import java.util.ArrayList;

/**
 * Defense Wall boss stage.
 * You may place tile 3 as a vertical “gate” that becomes passable once the wall is defeated.
 */
public class BossWallStage implements Level {

    private static final int TILE_SIZE = 8;

    // (kept your map)
    private final int[][] collisionMap = {
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 0
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 1
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 2
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 3
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 4
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 5
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 6
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 7
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 8
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 9
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 10
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 11
            {2,2,2,2,2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 13
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 14
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 15
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 16
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 17
            {0,0,0,0,0,0,2,2,0,0,0,0,0,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 18
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 19
            {2,2,2,2,2,2,0,0,0,0,0,0,0,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 20
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 21
            {0,0,0,0,0,0,0,0,0,0,2,2,2,0,0,0,0,0,3,0,0,0,0,0,0,0,0,0,0,0,0,0}, // 22
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,1,1,1,1,1,1,1,1,1,1,1,1}, // 23
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,1,1,1,1,1,1,1,1,1,1,1,1}, // 24
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}, // 25
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}, // 26
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}, // 27
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}, // 28
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}  // 29
    };

    private static final double BG_SX = 3200;
    private static final double BG_SY = 0;

    private static final double PLAYER_SPAWN_X = 24;
    private static final double PLAYER_SPAWN_Y = 160;

    private final ArrayList<Minion> minions = new ArrayList<>();
    private final DefenseWallBoss boss = new DefenseWallBoss(this);

    private boolean gateOpen = false;

    public BossWallStage() {}

    @Override public int[][] getCollisionMap() { return collisionMap; }
    @Override public int getTileSize() { return TILE_SIZE; }
    @Override public double getBackgroundSx() { return BG_SX; }
    @Override public double getBackgroundSy() { return BG_SY; }
    @Override public double getPlayerSpawnX() { return PLAYER_SPAWN_X; }
    @Override public double getPlayerSpawnY() { return PLAYER_SPAWN_Y; }
    @Override public ArrayList<Minion> getMinions() { return minions; }
    @Override public Image getBackground() { return AssetManager.stage1Background; }

    @Override public boolean isGateOpen() { return gateOpen; }
    @Override public void setGateOpen(boolean open) { gateOpen = open; }

    @Override
    public long checkCompletion(double playerX, ArrayList<Minion> ignored) {
        final int worldWidthPx = collisionMap[0].length * TILE_SIZE;
        final int exitMarginPx = 2 * TILE_SIZE;
        final double exitX = worldWidthPx - exitMarginPx;

        boolean bossDead = boss != null && boss.isDefeated();
        if (bossDead) setGateOpen(true);

        // Complete only when boss is dead AND player is at the right edge
        if (bossDead && playerX >= exitX) {
            return System.nanoTime();
        }

        return -1; // MODIFIED: Not complete
    }

    public DefenseWallBoss getBoss() { return boss; }
}

