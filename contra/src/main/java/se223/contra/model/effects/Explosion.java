package se223.contra.model.effects;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import se223.contra.model.utilities.AssetManager;

/**
 * 4-frame sprite explosion (Bill & Lance sheet).
 * Draws centred on (cx, cy). Lifespan ≈ 4 * FRAME_DUR_MS.
 */
public class Explosion {

    // 🔹 Point this at your Bill & Lance sprite sheet in AssetManager (see below).
    private static final Image SHEET = AssetManager.billLanceSheet;

    // 🔹 Rough frame rects for the small circular explosion near bottom-left.
    //    Adjust these numbers later to line up perfectly with your sheet.
    private static final Rectangle2D[] FRAMES = new Rectangle2D[] {
            new Rectangle2D(  215,  878, 16, 20),
            new Rectangle2D( 231,  872, 32, 32),
            new Rectangle2D( 265,  872, 24, 32),
            new Rectangle2D( 290,  878, 16, 20),
    };

    // How long each frame stays on screen.
    private static final long FRAME_DUR_NS = 80_000_000L; // 80 ms per frame

    private final double cx;
    private final double cy;
    private final long startNs;

    private boolean alive = true;

    public Explosion(double centreX, double centreY, long startNs) {
        this.cx = centreX;
        this.cy = centreY;
        this.startNs = startNs;
    }

    /** True while any animation frame is still active. */
    public boolean isAlive(long now) {
        return alive && frameIndex(now) < FRAMES.length;
    }

    /** Backwards-compat for your cleanup code. */
    public boolean isAlive() { return alive; }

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
