package se223.contra.model.effects;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import se223.contra.model.utilities.AssetManager;

/**
 * A new explosion class specifically for player/enemy bullets.
 * This uses the "Projectiles.png" sheet (AssetManager.defaultBulletSheet).
 * The old "Explosion" class is used for boss deaths and larger effects.
 */
public class BulletExplosion {

    // 🔹 Point this at your Projectiles sprite sheet in AssetManager.
    private static final Image SHEET = AssetManager.enemiesObstaclesSheet;

    // 🔹 === PLACEHOLDER FRAMES ===
    //    These are placeholder coordinates from the sheet.
    //    You can change these later to get the exact explosion you want.
    //    This example sequence just uses the small circular bullet for 4 frames.
    private static final Rectangle2D[] FRAMES = new Rectangle2D[] {
            new Rectangle2D(429, 259, 32, 32),
            new Rectangle2D(463, 259, 32, 32),
            new Rectangle2D(496, 259, 32, 32),
    };

    // How long each frame stays on screen.
    private static final long FRAME_DUR_NS = 60_000_000L; // 60 ms per frame (faster)

    private final double cx;
    private final double cy;
    private final long startNs;

    private boolean alive = true;

    public BulletExplosion(double centreX, double centreY, long startNs) {
        this.cx = centreX;
        this.cy = centreY;
        this.startNs = startNs;
    }

    /** True while any animation frame is still active. */
    public boolean isAlive(long now) {
        return alive && frameIndex(now) < FRAMES.length;
    }

    /** Render current frame; also marks dead once animation finishes. */
    public void render(GraphicsContext gc, long now) {
        int idx = frameIndex(now);
        if (idx >= FRAMES.length) {
            alive = false;
            return;
        }

        Rectangle2D f = FRAMES[idx];

        // Draw centred on (cx, cy).
        double w = f.getWidth();
        double h = f.getHeight();
        double dx = cx - w / 2.0;
        double dy = cy - h / 2.0;

        gc.drawImage(
                SHEET,
                f.getMinX(), f.getMinY(), f.getWidth(), f.getHeight(),
                dx, dy, w, h
        );
    }

    private int frameIndex(long now) {
        long elapsed = now - startNs;
        if (elapsed < 0) elapsed = 0;
        return (int)(elapsed / FRAME_DUR_NS);
    }
}