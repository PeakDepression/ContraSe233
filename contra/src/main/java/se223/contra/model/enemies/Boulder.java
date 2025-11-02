package se223.contra.model.enemies;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import se223.contra.model.characters.Player;
import se223.contra.model.effects.Bullet;
import se223.contra.model.stage.Level;
import se223.contra.model.utilities.AssetManager;

import java.util.ArrayList;

public class Boulder extends Minion {

    private final Image sprite = AssetManager.finalBossSprite; // Using boss sprite as requested
    private final Rectangle2D frame;
    private double velX;
    private double rotation = 0;
    private static final double ROLL_SPEED = -1;
    private static final double GRAVITY = 0.5;
    private static final double SCALE = 0.03; // Make it smaller than the boss

    public Boulder(double startX, double startY) {
        super(startX, startY);
        this.frame = new Rectangle2D(0, 0, sprite.getWidth(), sprite.getHeight());
        this.velX = ROLL_SPEED; // Always starts rolling right
        this.velY = 0;
        this.isAlive = true;
    }

    @Override
    public void update(long now, Level level, Player player, ArrayList<Bullet> bullets) {
        if (!isAlive) return;

        // --- Basic Physics (copied from Mob/Minion) ---
        final int TILE_SIZE = level.getTileSize();
        final int[][] map = level.getCollisionMap();

        velY += GRAVITY;
        double nextY = y + velY;
        double w = frame.getWidth() * SCALE;
        double h = frame.getHeight() * SCALE;

        int footRow = (int) ((nextY + h / 2.0) / TILE_SIZE);
        int midCol = (int) (x / TILE_SIZE);
        midCol = Math.max(0, Math.min(midCol, map[0].length - 1));

        if (footRow >= map.length) {
            isAlive = false; // Fell off world
            return;
        }

        if (footRow < 0) {
            y = nextY; // Still in the air
        } else {
            int tile = map[footRow][midCol];
            if (tile == 1 || tile == 2) { // Solid or Platform
                y = (footRow * TILE_SIZE) - h / 2.0;
                velY = 0;
            } else {
                y = nextY;
            }
        }

        // --- Horizontal Movement ---
        rotation = (rotation - 8) % 360; // Roll
        x += velX;

        // Check for player collision (one-hit kill)
        if (this.getBounds().intersects(player.getBounds())) {
            player.takeHit(now);
            isAlive = false; // Boulder breaks on impact
        }

        // Despawn off-screen
        if (x > level.getCollisionMap()[0].length * TILE_SIZE + 50 || x < -50) {
            isAlive = false;
        }
    }

    @Override
    public void takeHit() {
        // Boulders are indestructible
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!isAlive) return;

        double w = frame.getWidth() * SCALE;
        double h = frame.getHeight() * SCALE;

        gc.save();
        gc.translate(x, y); // Move origin to center
        gc.rotate(rotation);
        gc.drawImage(sprite, -w / 2.0, -h / 2.0, w, h); // Draw centered
        gc.restore();
    }

    @Override
    public Rectangle2D getBounds() {
        // Tweak: Made the hitbox 80% of the visual size to be more forgiving
        double w = frame.getWidth() * SCALE * 0.1;
        double h = frame.getHeight() * SCALE * 0.1;
        return new Rectangle2D(x - w / 2.0, y - h / 2.0, w, h);
    }
}

