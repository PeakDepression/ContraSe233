package se223.contra.model.utilities;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;

/**
 * Manages an animation sequence from a sprite sheet.
 * Supports both grid-based and manually-defined frames.
 */
public class SpriteAnimation {

    private Image spriteSheet;
    private Rectangle2D[] frames;
    private int frameCount;
    private int currentFrame = 0;
    private long lastFrameTime = 0;
    private long frameDuration; // in nanoseconds

    // --- GRID DIMENSIONS (for Player) ---
    public static final int FRAME_WIDTH = 64;
    public static final int FRAME_HEIGHT = 64;

    /**
     * CONSTRUCTOR 1: For grid-based sprites (like the Player)
     */
    public SpriteAnimation(Image spriteSheet, int row, int startCol, int frameCount, int fps) {
        this.spriteSheet = spriteSheet;
        this.frameCount = frameCount;
        this.frames = new Rectangle2D[frameCount];
        this.frameDuration = (long) (1_000_000_000.0 / fps);

        for (int i = 0; i < frameCount; i++) {
            int x = (startCol + i) * FRAME_WIDTH;
            int y = row * FRAME_HEIGHT;
            frames[i] = new Rectangle2D(x, y, FRAME_WIDTH, FRAME_HEIGHT);
        }
    }

    /**
     * --- THIS IS THE CONSTRUCTOR WE NEED FOR THE MINION ---
     * CONSTRUCTOR 2: For manually-defined sprites
     */
    public SpriteAnimation(Image spriteSheet, Rectangle2D[] frames, int fps) {
        this.spriteSheet = spriteSheet;
        this.frames = frames;
        this.frameCount = frames.length;
        this.frameDuration = (long) (1_000_000_000.0 / fps);
    }
    // --- END OF NEW ---

    /**
     * Updates the animation frame (the "tick").
     */
    public void update(long now) {
        // Only update if there's more than one frame
        if (frameCount > 1) {
            if (now - lastFrameTime > frameDuration) {
                currentFrame = (currentFrame + 1) % frameCount;
                lastFrameTime = now;
            }
        }
    }

    /**
     * Gets the current frame to draw.
     */
    public Rectangle2D getCurrentFrame() {
        return frames[currentFrame];
    }

    public Image getSpriteSheet() {
        return spriteSheet;
    }
}