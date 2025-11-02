package se223.contra.model.enemies;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import se223.contra.model.characters.Player;
import se223.contra.model.effects.Bullet;
import se223.contra.model.stage.Level;
import se223.contra.model.utilities.AssetManager;
import se223.contra.controller.ScoreBoard; // NEW: Import ScoreBoard
import se223.contra.model.utilities.GameLogger; // NEW: Import GameLogger

import java.util.ArrayList;

/**
 * FlyingMinion:
 * - Starts moving horizontally/vertically.
 * - Homes after ~0.2 s.
 * - Explodes on player contact or ground hit.
 */
public class FlyingMinion extends Minion {

    private double vx, vy;
    private static final double MAX_SPEED = 0.4;
    private static final double ACCEL     = 1.0;
    private static final double DRAG      = 0.985;

    private boolean explosionRequested = false;
    private double deathX, deathY;

    private static final long HOMING_DELAY_NS = 200_000_000L; // 0.2 s
    private final long spawnTimeNs = System.nanoTime();
    private boolean homingActive = false;

    private long lastFrameTime = 0;
    private static final long FRAME_INTERVAL = 120_000_000L;
    private int animIndex = 0;

    private final Image sheet = AssetManager.enemiesObstaclesSheet;

    private final Rectangle2D[] frames = {
            new Rectangle2D(277, 218, 24, 32),
            new Rectangle2D(302, 218, 24, 32),
            new Rectangle2D(327, 218, 24, 32),
            new Rectangle2D(352, 218, 24, 32)
    };

    public FlyingMinion(double x, double y, double initVX, double initVY) {
        super(x, y);
        this.vx = initVX;
        this.vy = initVY;
        this.scoreValue = 500; // NEW: Set score to 500
    }

    private void requestExplosionAtCurrentCentre() {
        deathX = x + COLLISION_WIDTH / 2.0;
        deathY = y + FEET_OFFSET_Y / 2.0;
        explosionRequested = true;
    }

    public boolean consumeExplosionRequest() {
        if (explosionRequested) {
            explosionRequested = false;
            return true;
        }
        return false;
    }

    public double getDeathX() { return deathX; }
    public double getDeathY() { return deathY; }

    // NEW: Override takeHit to add score and trigger explosion
    @Override
    public void takeHit() {
        if (isAlive) { // Only score on the killing blow
            this.isAlive = false;
            ScoreBoard.add(this.scoreValue);
            GameLogger.info("FlyingMinion was hit! Score added: " + this.scoreValue);
            // Request explosion on death-by-bullet too
            requestExplosionAtCurrentCentre();
        }
    }

    @Override
    public void update(long now, Level level, Player player, ArrayList<Bullet> bullets) {
        if (!isAlive) return;

        int TILE = level.getTileSize();
        int[][] map = level.getCollisionMap();

        if (!homingActive && now - spawnTimeNs >= HOMING_DELAY_NS) homingActive = true;

        if (homingActive) {
            double dx = (player.getX() + Player.COLLISION_WIDTH / 2.0) - (x + COLLISION_WIDTH / 2.0);
            double dy = (player.getY() + Player.FEET_OFFSET_Y / 2.0) - (y + FEET_OFFSET_Y / 2.0);
            double len = Math.hypot(dx, dy);
            if (len > 1e-6) {
                vx += ACCEL * (dx / len);
                vy += ACCEL * (dy / len);
            }
        }

        vx *= DRAG;
        vy *= DRAG;

        double sp = Math.hypot(vx, vy);
        if (sp > MAX_SPEED) {
            vx = vx / sp * MAX_SPEED;
            vy = vy / sp * MAX_SPEED;
        }

        x += vx;
        y += vy;

        // ground detection (bottom centre)
        int footRow = Math.min((int)((y + FEET_OFFSET_Y) / TILE), map.length - 1);
        int midCol  = Math.max(0, Math.min((int)((x + COLLISION_WIDTH / 2.0) / TILE), map[0].length - 1));
        if (map[footRow][midCol] == 1 || map[footRow][midCol] == 2) {
            // NEW: Add score on crash
            if (isAlive) { // Check isAlive to only score once
                ScoreBoard.add(this.scoreValue);
                GameLogger.info("FlyingMinion hit ground! Score added: " + this.scoreValue);
                requestExplosionAtCurrentCentre();
                isAlive = false;
            }
            return;
        }

        if (getBounds().intersects(player.getBounds())) {
            player.takeHit(now); // FIX: Pass 'now' to takeHit
            // NEW: Add score on crash
            if (isAlive) { // Check isAlive to only score once
                ScoreBoard.add(this.scoreValue);
                GameLogger.info("FlyingMinion hit player! Score added: " + this.scoreValue);
                requestExplosionAtCurrentCentre();
                isAlive = false;
            }
            return;
        }

        if (now - lastFrameTime > FRAME_INTERVAL) {
            lastFrameTime = now;
            animIndex = (animIndex + 1) & 3; // Bitwise AND 3 is same as % 4
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!isAlive) return;
        Rectangle2D f = frames[animIndex];
        double w = f.getWidth(), h = f.getHeight();
        double drawX = x - (w - COLLISION_WIDTH) / 2.0;
        double drawY = y + (FEET_OFFSET_Y - h) / 2.0;
        gc.drawImage(sheet, f.getMinX(), f.getMinY(), w, h, drawX, drawY, w, h);
    }

    // This class doesn't shoot, so override is empty
    @Override
    public void shoot(ArrayList<Bullet> bulletList, long now, Player player) {
        // FlyingMinion does not shoot
    }
}

