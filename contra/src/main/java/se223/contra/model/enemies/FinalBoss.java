package se223.contra.model.enemies;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import se223.contra.model.characters.Player;
import se223.contra.model.effects.Bullet;
import se223.contra.model.effects.Explosion; // NEW: Import Explosion
import se223.contra.model.stage.Boss3Stage;
import se223.contra.model.stage.Level;
import se223.contra.model.utilities.AssetManager;
import se223.contra.model.utilities.GameLogger;
import se223.contra.controller.ScoreBoard;

import java.util.ArrayList;
import java.util.Random;

public class FinalBoss extends Minion {

    private enum BossState { IMMUNE, VULNERABLE, DYING, DEAD }

    private BossState currentState = BossState.IMMUNE;
    private final Image bossSprite = AssetManager.finalBossSprite;
    private final Rectangle2D frame;
    private final Boss3Stage parentStage;
    private final Random rng = new Random();

    // --- TWEAK THIS to change the boss's size ---
    private static final double SCALE = 0.1;

    private int health = 30;
    private double rotation = 0; // For spinning when vulnerable
    private double saturation = 0; // For death effect

    private long lastAttackTime = 0;
    private static final long ATTACK_COOLDOWN_NS = 2_500_000_000L; // 2.5 seconds

    private long deathEffectStartTime = 0;
    private static final long DEATH_EFFECT_DURATION_NS = 5_000_000_000L; // Match countdown

    // --- NEW: For death sequence ---
    private long lastExplosionTime = 0;
    private static final long EXPLOSION_INTERVAL_NS = 150_000_000L; // 0.15s
    private static final double SHAKE_AMOUNT = 3.0; // 3 pixels

    public FinalBoss(double x, double y, Boss3Stage stage) {
        super(x, y);
        this.parentStage = stage;
        this.frame = new Rectangle2D(0, 0, bossSprite.getWidth(), bossSprite.getHeight());
        this.isAlive = true;
        this.scoreValue = 1000; // Set score to 1000
    }

    /**
     * NEW: This is the "real" update method for the boss, called by GameController.
     * It includes the explosions list.
     */
    public void update(long now, Level level, Player player, ArrayList<Bullet> bullets, ArrayList<Explosion> explosions) {
        if (currentState == BossState.DEAD) {
            isAlive = false; // Ensure it stays dead
            return;
        }

        switch (currentState) {
            case IMMUNE:
                // Check if all droplets are dead
                if (parentStage.areDropletsDead()) {
                    GameLogger.info("Boss is VULNERABLE!");
                    currentState = BossState.VULNERABLE;
                } else {
                    // If not vulnerable, attack
                    tryAttack(now);
                }
                break;
            case VULNERABLE:
                rotation = (rotation + 4) % 360; // Spin
                // Check if droplets have respawned
                if (!parentStage.areDropletsDead()) {
                    GameLogger.info("Boss is IMMUNE again!");
                    currentState = BossState.IMMUNE;
                }
                break;
            case DYING:
                // This state now loops forever while the countdown runs
                long elapsed = now - deathEffectStartTime;
                saturation = Math.min(1.0, (double) elapsed / DEATH_EFFECT_DURATION_NS);

                // Check if it's time to spawn a new explosion
                if (now - lastExplosionTime > EXPLOSION_INTERVAL_NS) {
                    lastExplosionTime = now;
                    // Spawn at a random location *within* the boss's sprite
                    double w = frame.getWidth() * SCALE;
                    double h = frame.getHeight() * SCALE;
                    double ex = x + (rng.nextDouble() - 0.5) * w;
                    double ey = y + (rng.nextDouble() - 0.5) * h;
                    explosions.add(new Explosion(ex, ey, now));
                }

                // Check if countdown is *over* (this is a backup)
                if (elapsed > DEATH_EFFECT_DURATION_NS + 1000_000_000L) { // +1s grace
                    currentState = BossState.DEAD;
                    isAlive = false;
                }
                break;
            case DEAD:
                // Handled at the top
                break;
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

    private void tryAttack(long now) {
        if (now - lastAttackTime < ATTACK_COOLDOWN_NS) {
            return;
        }
        lastAttackTime = now;

        // 50/50 chance to use either attack
        if (rng.nextBoolean()) {
            GameLogger.debug("Boss spawns Boulder");
            // Spawn Boulder
            parentStage.spawnEnemy(new Boulder(x, y + 50));
        } else {
            GameLogger.debug("Boss spawns BossMinion");
            parentStage.spawnEnemy(new FinalBossMinion(x, y, (rng.nextBoolean() ? 1.0 : -1.0)));
        }
    }

    @Override
    public void takeHit() {
        if (currentState != BossState.VULNERABLE) {
            return; // Immune!
        }

        health--;
        GameLogger.info("Boss hit! Health: " + health);
        if (health <= 0 && currentState != BossState.DYING) { // Check DYING to prevent multiple calls
            GameLogger.info("Boss is DYING!");
            currentState = BossState.DYING;
            deathEffectStartTime = System.nanoTime();
            isAlive = false; // <<< Boss is officially "dead" for completion checks
            parentStage.notifyBossDead(System.nanoTime()); // <<< Start game countdown NOW
            ScoreBoard.add(this.scoreValue); // ADD SCORE HERE
            GameLogger.info("FinalBoss was defeated! Score added: " + this.scoreValue);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        // Will still render if DYING, even if isAlive is false
        if (currentState == BossState.DEAD) return;

        double w = frame.getWidth() * SCALE;
        double h = frame.getHeight() * SCALE;
        double drawX = x - w / 2.0;
        double drawY = y - h / 2.0;

        gc.save(); // Save the current state of the canvas

        if (currentState == BossState.VULNERABLE) {
            // Apply spin
            gc.translate(x, y); // Move origin to boss center
            gc.rotate(rotation);
            gc.drawImage(bossSprite, -w / 2.0, -h / 2.0, w, h); // Draw centered at new origin
        } else if (currentState == BossState.DYING) {
            // Apply saturation effect
            ColorAdjust colorAdjust = new ColorAdjust();
            colorAdjust.setSaturation(saturation);
            gc.setEffect(colorAdjust);

            // Apply shake
            double shakeX = (rng.nextDouble() - 0.5) * SHAKE_AMOUNT;
            double shakeY = (rng.nextDouble() - 0.5) * SHAKE_AMOUNT;

            gc.drawImage(bossSprite, drawX + shakeX, drawY + shakeY, w, h); // Apply shake

        } else {
            // Default (immune)
            gc.drawImage(bossSprite, drawX, drawY, w, h);
        }

        gc.restore(); // Restore to the state before transformations/effects
    }

    @Override
    public Rectangle2D getBounds() {
        double w = frame.getWidth() * SCALE * 0.8; // 80% of scaled size
        double h = frame.getHeight() * SCALE * 0.8;
        return new Rectangle2D(x - w / 2.0, y - h / 2.0, w, h);
    }

    // This class doesn't shoot, its minions do
    @Override
    public void shoot(ArrayList<Bullet> bulletList, long now, Player player) {
        // FinalBoss does not shoot
    }
}

