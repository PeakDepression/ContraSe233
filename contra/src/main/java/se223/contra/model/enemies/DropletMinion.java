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

public class DropletMinion extends Minion {

    private final Image sprite = AssetManager.finalMinionSprite;
    private final Rectangle2D frame;
    private int health = 3; // Make them a bit tougher

    // --- TWEAK THIS to change the droplet's size ---
    private static final double SCALE = 0.15; // 50% of original size

    public DropletMinion(double startX, double startY) {
        super(startX, startY);
        this.frame = new Rectangle2D(0, 0, sprite.getWidth(), sprite.getHeight());
        this.isAlive = true;
        this.scoreValue = 500; // NEW: Set score to 500
    }

    @Override
    public void update(long now, Level level, Player player, ArrayList<Bullet> bullets) {
        // It just hangs there, menacingly.
        // No gravity, no movement.
    }

    @Override
    public void takeHit() {
        if (!isAlive) return;
        health--;
        if (health <= 0) {
            // NEW: Add score on death
            if (isAlive) { // Check isAlive to only score once
                isAlive = false;
                ScoreBoard.add(this.scoreValue);
                GameLogger.info("DropletMinion destroyed! Score added: " + this.scoreValue);
            }
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!isAlive) return;

        // MODIFIED: Use SCALE
        double w = frame.getWidth() * SCALE;
        double h = frame.getHeight() * SCALE;
        double drawX = x - w / 2.0;
        double drawY = y - h / 2.0;

        gc.drawImage(sprite, drawX, drawY, w, h);
    }

    @Override
    public Rectangle2D getBounds() {
        // MODIFIED: Use SCALE
        double w = frame.getWidth() * SCALE;
        double h = frame.getHeight() * SCALE;
        return new Rectangle2D(x - w / 2.0, y - h / 2.0, w, h);
    }

    // This class doesn't shoot
    @Override
    public void shoot(ArrayList<Bullet> bulletList, long now, Player player) {
        // DropletMinion does not shoot
    }
}

