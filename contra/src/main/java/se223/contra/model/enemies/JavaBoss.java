package se223.contra.model.enemies;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import se223.contra.model.characters.Player;
import se223.contra.model.effects.Bullet;
import se223.contra.model.effects.Explosion; // NEW: Import Explosion
import se223.contra.model.stage.BossJavaStage;
import se223.contra.model.stage.Level;
import se223.contra.model.utilities.AssetManager;
import se223.contra.controller.ScoreBoard; // NEW: Import ScoreBoard
import se223.contra.model.utilities.GameLogger; // NEW: Import GameLogger

import java.util.ArrayList;
import java.util.Random;

/**
 * Java boss:
 * - Stays put.
 * - Semi-random mouth open/close.
 * - Sometimes spawns 0–2 FlyingMinions while open.
 * - Anchored top-right so frame sizes don’t clip.
 */
public class JavaBoss extends Minion {

    // NEW: Boss states for death animation
    private enum BossState { ALIVE, DYING, DEAD }
    private BossState currentState = BossState.ALIVE;

    private final Image sheet = AssetManager.bossJava;

    private final Rectangle2D frameClosed = new Rectangle2D(0,   0, 112,  96);
    private final Rectangle2D frameOpen   = new Rectangle2D(113, 0, 112, 113);
    private final Rectangle2D frameKilled = new Rectangle2D(226, 0,  80,  40);

    private boolean mouthOpen = false;
    private long lastMouthToggle = 0L;
    private long mouthStateDurationNs = 600_000_000L;

    private static final long SPAWN_COOLDOWN = 1_200_000_000L;
    private long lastSpawn = 0L;
    private final Random rng = new Random();

    private int health = 20;

    // top-right anchor
    private final double baseTop;
    private final double baseRight;

    // mouth offset (relative to top-right)
    private static final double MOUTH_OFFSET_FROM_RIGHT = 88;
    private static final double MOUTH_OFFSET_FROM_TOP   = 46;

    // --- NEW: For death sequence ---
    private long deathEffectStartTime = 0;
    // Shorter duration than FinalBoss
    private static final long DEATH_EFFECT_DURATION_NS = 1_500_000_000L; // 1.5 seconds
    private long lastExplosionTime = 0;
    private static final long EXPLOSION_INTERVAL_NS = 100_000_000L; // 0.1s (faster)
    private static final double SHAKE_AMOUNT = 2.0; // 2 pixels

    public JavaBoss(double x, double y) {
        super(x, y);
        double w0 = frameClosed.getWidth();
        double h0 = frameClosed.getHeight();
        this.baseRight = x + (w0 + COLLISION_WIDTH) / 2.0;
        this.baseTop   = y + (FEET_OFFSET_Y - h0);
        this.scoreValue = 1000; // NEW: Set score to 1000
    }

    /**
     * NEW: This is the "real" update method for the boss, called by GameController.
     * It includes the explosions list.
     */
    public void update(long now, Level level, Player player, ArrayList<Bullet> bullets, ArrayList<Explosion> explosions) {
        if (currentState == BossState.DEAD) {
            isAlive = false;
            return;
        }

        if (currentState == BossState.ALIVE) {
            // toggle mouth
            if (now - lastMouthToggle > mouthStateDurationNs) {
                mouthOpen = !mouthOpen;
                lastMouthToggle = now;
                mouthStateDurationNs = (400 + rng.nextInt(800)) * 1_000_000L;
            }

            // spawn logic
            if (mouthOpen && now - lastSpawn > SPAWN_COOLDOWN) {
                lastSpawn = now;
                // 40% chance nothing spawns
                if (rng.nextDouble() < 0.4) return;

                int count = rng.nextBoolean() ? 1 : 2; // sometimes 1, sometimes 2
                for (int i = 0; i < count; i++) {
                    double spawnX = baseRight - MOUTH_OFFSET_FROM_RIGHT;
                    double spawnY = baseTop + MOUTH_OFFSET_FROM_TOP;

                    // choose purely horizontal or vertical direction first
                    double initVX = 0, initVY = 0;
                    if (rng.nextBoolean()) {
                        initVX = rng.nextBoolean() ? 0.8 : -0.8; // horizontal
                    } else {
                        initVY = rng.nextBoolean() ? 0.8 : -0.8; // vertical
                    }

                    FlyingMinion fm = new FlyingMinion(spawnX, spawnY, initVX, initVY);
                    if (level instanceof BossJavaStage arena) arena.spawnEnemy(fm);
                }
            }
        } else if (currentState == BossState.DYING) {
            // In DYING state, just shake and explode
            long elapsed = now - deathEffectStartTime;

            // Check if it's time to spawn a new explosion
            if (now - lastExplosionTime > EXPLOSION_INTERVAL_NS) {
                lastExplosionTime = now;
                // Spawn at a random location
                double w = frameClosed.getWidth(); // Use a fixed width
                double h = frameClosed.getHeight();
                double ex = (baseRight - w) + (rng.nextDouble() * w);
                double ey = baseTop + (rng.nextDouble() * h);
                explosions.add(new Explosion(ex, ey, now));
            }

            if (elapsed > DEATH_EFFECT_DURATION_NS) {
                // Effect finished
                currentState = BossState.DEAD;
                isAlive = false; // Stay dead
            }
        }
    }


    /**
     * This is the original Minion update. We leave it empty
     * because the boss is updated by the new method above.
     */
    @Override
    public void update(long now, Level level, Player player, ArrayList<Bullet> bullets) {
        // DO NOTHING. Logic is in the other update() method.
    }

    @Override
    public void render(GraphicsContext gc) {
        Rectangle2D f;
        double shakeX = 0;
        double shakeY = 0;

        switch (currentState) {
            case DYING:
                f = mouthOpen ? frameOpen : frameClosed; // Show last frame
                // Apply shake
                shakeX = (rng.nextDouble() - 0.5) * SHAKE_AMOUNT;
                shakeY = (rng.nextDouble() - 0.5) * SHAKE_AMOUNT;
                break;
            case DEAD:
                f = frameKilled;
                break;
            case ALIVE:
            default:
                f = mouthOpen ? frameOpen : frameClosed;
                break;
        }

        double w = f.getWidth(), h = f.getHeight();
        double drawX = baseRight - w;
        double drawY = baseTop;

        gc.drawImage(sheet, f.getMinX(), f.getMinY(), w, h, drawX + shakeX, drawY + shakeY, w, h);
    }

    @Override
    public void takeHit() {
        if (currentState != BossState.ALIVE) return; // Can't hit if dying or dead
        health--;
        if (health <= 0) {
            // NEW: Add score on death
            if (isAlive) { // Check isAlive to only score once
                isAlive = false; // Mark as "dead" for completion checks
                currentState = BossState.DYING; // Start death sequence
                deathEffectStartTime = System.nanoTime();
                mouthOpen = false;
                ScoreBoard.add(this.scoreValue);
                GameLogger.info("JavaBoss was defeated! Score added: " + this.scoreValue);
            }
        }
    }

    // This class doesn't shoot, its minions do
    @Override
    public void shoot(ArrayList<Bullet> bulletList, long now, Player player) {
        // JavaBoss does not shoot
    }
}