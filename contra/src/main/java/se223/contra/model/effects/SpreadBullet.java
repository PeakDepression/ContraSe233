package se223.contra.model.effects;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import se223.contra.model.utilities.AssetManager;
import se223.contra.model.utilities.SpriteAnimation;

/**
 * SpreadBullet – projectile used for player's spread-shot (shotgun style).
 * Includes damage, collision bounds, and explosion behaviour.
 */
public class SpreadBullet {

    public enum Owner { PLAYER, ENEMY }

    private double x, y, vx, vy;
    private final Owner owner;
    private boolean active = true;
    private final boolean gravityEnabled;
    private static final double GRAVITY = 0.06;
    private static final double DAMAGE = 1.0; // same as normal bullet (tweak if needed)

    // Sprite
    private static final Image SHEET = AssetManager.spreadBulletSheet;

    private static final Rectangle2D[] FRAMES = new Rectangle2D[] {
            new Rectangle2D(18, 4, 8, 8)
    };

    private final SpriteAnimation anim;

    public SpreadBullet(double x, double y, double vx, double vy, Owner owner, boolean gravity) {
        this.x = x; this.y = y;
        this.vx = vx; this.vy = vy;
        this.owner = owner;
        this.gravityEnabled = gravity;
        this.anim = new SpriteAnimation(SHEET, FRAMES, 18);
    }

    public void update(long now) {
        if (!active) return;
        if (gravityEnabled) vy += GRAVITY;
        x += vx;
        y += vy;
        anim.update(now);
    }

    public void render(GraphicsContext gc) {
        if (!active) return;
        Rectangle2D f = anim.getCurrentFrame();
        gc.drawImage(anim.getSpriteSheet(),
                f.getMinX(), f.getMinY(), f.getWidth(), f.getHeight(),
                Math.round(x), Math.round(y), f.getWidth(), f.getHeight());
    }

    // ---- Explosion behaviour ----
    /** Mark the pellet inactive; the controller will spawn the Explosion visual and handle scoring. */
    public void explode() {
        active = false;
    }

    public Rectangle2D getBounds() {
        return new Rectangle2D(x, y, 8, 8);
    }

    public boolean isActive() { return active; }
    public void deactivate() { active = false; }
    public double getDamage() { return DAMAGE; }
    public double getX() { return x; }
    public double getY() { return y; }
    public Owner getOwner() { return owner; }
}