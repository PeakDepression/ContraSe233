package se223.contra.model.effects;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import se223.contra.model.utilities.SpriteAnimation;

/**
 * A gravity-affected projectile for the Defense Wall boss.
 * Moves in a downward arc like the orange fireball.
 */
public class GravityBullet {

    private double x, y;
    private double vx, vy;
    private final SpriteAnimation anim;
    private final long startTime;
    private boolean alive = true;

    // simple gravity constant
    private static final double GRAVITY = 0.00005;

    public GravityBullet(double x, double y, double vx, double vy, SpriteAnimation anim, long now) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.anim = anim;
        this.startTime = now;
    }

    public void update(long now) {
        vx *= 0.9995; // gentle drag
        vy += GRAVITY;
        x += vx * (now - startTime) / 1_000_000.0;
        y += vy * (now - startTime) / 1_000_000.0;
        anim.update(now);
        if (y > 400 || x > 1000 || x < -50) alive = false;
    }

    public void render(GraphicsContext gc) {
        Image sheet = anim.getSpriteSheet();
        Rectangle2D f = anim.getCurrentFrame();
        gc.drawImage(sheet, f.getMinX(), f.getMinY(), f.getWidth(), f.getHeight(),
                x, y, f.getWidth(), f.getHeight());
    }

    public boolean isAlive() { return alive; }

    public double getX() { return x; }
    public double getY() { return y; }

    public Rectangle2D getBounds() {
        return new Rectangle2D(x, y, 8, 8);
    }
}
