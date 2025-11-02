package se223.contra.model.effects;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import se223.contra.model.utilities.AssetManager;

/**
 * This is the default bullet.
 * It uses the messy "Projectiles.png" sheet (Col 2).
 */
public class Bullet {

    // --- 1. NEW ENUM ---
    public enum Owner {
        PLAYER,
        ENEMY
    }
    // --- END NEW ---

    private double x, y;
    private double velX, velY;
    private static final double BULLET_SPEED = 3.0;

    private Owner owner; // <-- 2. ADD OWNER FIELD
    private Rectangle2D bounds;

    private static final Rectangle2D FRAME = new Rectangle2D(10, 4, 10, 10);

    /**
     * Constructor now takes X and Y velocity AND an owner.
     */
    public Bullet(double x, double y, double velX, double velY, Owner owner) { // <-- 3. ADD OWNER
        this.x = x;
        this.y = y;
        this.owner = owner; // <-- 4. SET OWNER
        this.bounds = new Rectangle2D(x - FRAME.getWidth() / 2, y - FRAME.getHeight() / 2, FRAME.getWidth(), FRAME.getHeight());

        // Normalize the speed vector
        double magnitude = Math.sqrt(velX * velX + velY * velY);
        if (magnitude > 0) {
            this.velX = (velX / magnitude) * BULLET_SPEED;
            this.velY = (velY / magnitude) * BULLET_SPEED;
        } else {
            this.velX = velX;
            this.velY = velY;
        }
    }

    /**
     * Updates the bullet's position.
     */
    public void update(long now) {
        x += velX;
        y += velY;
        this.bounds = new Rectangle2D(x - FRAME.getWidth() / 2, y - FRAME.getHeight() / 2, FRAME.getWidth(), FRAME.getHeight());
    }

    /**
     * Draws the correct bullet sprite, centered.
     */
    public void render(GraphicsContext gc) {
        Image sheet = AssetManager.defaultBulletSheet;

        double w = FRAME.getWidth();
        double h = FRAME.getHeight();

        double drawX = bounds.getMinX();
        double drawY = bounds.getMinY();

        gc.drawImage(sheet, FRAME.getMinX(), FRAME.getMinY(), w, h, drawX, drawY, w, h);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public Rectangle2D getBounds() { return bounds; }

    // --- 5. NEW GETTER ---
    public Owner getOwner() {
        return owner;
    }
}