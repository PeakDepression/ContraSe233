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

public class FinalBossMinion extends Minion {

    private final Image sprite = AssetManager.finalBossSprite; // Using boss sprite
    private final Rectangle2D frame;

    // --- TWEAK THIS to change the minion's size ---
    private static final double SCALE = 0.02; // Make it smaller

    // --- NEW: Homing Logic ---
    private double velX = 0;
    private double velY = 0;
    private static final double FLY_SPEED = 0.8; // How fast it homes
    private static final double DAMPING = 0.95;  // How quickly it turns (closer to 1 = slower turn)
    // --- End Homing Logic ---


    public FinalBossMinion(double startX, double startY, double direction) {
        super(startX, startY);
        this.frame = new Rectangle2D(0, 0, sprite.getWidth(), sprite.getHeight());
        this.isAlive = true;
        this.scoreValue = 500; // NEW: Set score to 500
        // Initial velocity is now 0, it will be controlled by homing
        this.velX = 0;
        this.velY = 0;
    }

    @Override
    public void update(long now, Level level, Player player, ArrayList<Bullet> bullets) {
        if (!isAlive) return;

        // --- NEW: Homing Logic (like FlyingMinion) ---
        double dx = (player.getX() + Player.COLLISION_WIDTH / 2.0) - (this.x);
        double dy = (player.getY() + Player.FEET_OFFSET_Y / 2.0) - (this.y);

        double mag = Math.sqrt(dx * dx + dy * dy);

        double targetVelX = 0;
        double targetVelY = 0;

        if (mag > 1) { // Avoid divide by zero
            targetVelX = (dx / mag) * FLY_SPEED;
            targetVelY = (dy / mag) * FLY_SPEED;
        }

        // Apply damping to create smooth turns
        velX = velX * DAMPING + targetVelX * (1 - DAMPING);
        velY = velY * DAMPING + targetVelY * (1 - DAMPING);

        x += velX;
        y += velY;
        // --- End Homing Logic ---

        // Check for player collision
        if (this.getBounds().intersects(player.getBounds())) {
            player.takeHit(now);
            // NEW: Add score on crash
            if (isAlive) { // Check isAlive to only score once
                isAlive = false; // Minion dies on impact
                ScoreBoard.add(this.scoreValue);
                GameLogger.info("FinalBossMinion hit player! Score added: " + this.scoreValue);
            }
        }

        // Despawn when off-screen (removed, homing minions should not despawn easily)
    }

    @Override
    public void takeHit() {
        // NEW: Add score on hit
        if (isAlive) { // Check isAlive to only score once
            isAlive = false;
            ScoreBoard.add(this.scoreValue);
            GameLogger.info("FinalBossMinion was hit! Score added: " + this.scoreValue);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!isAlive) return;

        double w = frame.getWidth() * SCALE;
        double h = frame.getHeight() * SCALE;
        double drawX = x - w / 2.0;
        double drawY = y - h / 2.0;

        gc.drawImage(sprite, drawX, drawY, w, h);
    }

    @Override
    public Rectangle2D getBounds() {
        double w = frame.getWidth() * SCALE;
        double h = frame.getHeight() * SCALE;
        return new Rectangle2D(x - w / 2.0, y - h / 2.0, w, h);
    }

    // This class doesn't shoot
    @Override
    public void shoot(ArrayList<Bullet> bulletList, long now, Player player) {
        // FinalBossMinion does not shoot
    }
}

