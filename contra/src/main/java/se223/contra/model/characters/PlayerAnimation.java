package se223.contra.model.characters;

import javafx.scene.image.Image;
import se223.contra.model.utilities.AssetManager;
import se223.contra.model.utilities.GameLogger;
import se223.contra.model.utilities.SpriteAnimation;
import java.util.HashMap;
import java.util.Map;

/**
 * Holds all animations for the Player, including directional aiming.
 */
public class PlayerAnimation {

    private Map<String, SpriteAnimation> animations;
    private String currentAnimation;

    public PlayerAnimation() {
        animations = new HashMap<>();
        Image playerSheet = AssetManager.playerSprites;

        int runFps = 6;
        int jumpFps = 6;

        // --- ROW 0 (Right-facing) ---
        animations.put("run_right", new SpriteAnimation(playerSheet, 0, 0, 6, runFps));
        animations.put("stand_right", new SpriteAnimation(playerSheet, 0, 8, 1, 1));
        animations.put("run_shoot_right", new SpriteAnimation(playerSheet, 0, 6, 6, runFps));
        animations.put("stand_shoot_right", new SpriteAnimation(playerSheet, 0, 8, 1, 1));
        animations.put("prone_right", new SpriteAnimation(playerSheet, 0, 14, 2, 1));

        // --- ROW 1 (Left-facing) ---
        animations.put("run_left", new SpriteAnimation(playerSheet, 0, 0, 6, runFps));
        animations.put("stand_left", new SpriteAnimation(playerSheet, 0, 8, 1, 1));
        animations.put("run_shoot_left", new SpriteAnimation(playerSheet, 0, 6, 6, runFps));
        animations.put("stand_shoot_left", new SpriteAnimation(playerSheet, 0, 8, 1, 1));
        animations.put("prone_left", new SpriteAnimation(playerSheet, 0, 14, 2, 1));

        // --- ROW 2 (Right-facing UP/DOWN) ---
        animations.put("stand_shoot_up_right", new SpriteAnimation(playerSheet, 1, 0, 1, 1));
        animations.put("run_shoot_up_right", new SpriteAnimation(playerSheet, 1, 0, 6, runFps));
        animations.put("stand_shoot_down_right", new SpriteAnimation(playerSheet, 1, 8, 1, 1));
        animations.put("run_shoot_down_right", new SpriteAnimation(playerSheet, 1, 6, 6, runFps));
        animations.put("jump_right", new SpriteAnimation(playerSheet, 1, 12, 4, 8));

        // --- ROW 3 (Left-facing UP/DOWN) ---
        animations.put("stand_shoot_up_left", new SpriteAnimation(playerSheet, 1, 0, 1, 1));
        animations.put("run_shoot_up_left", new SpriteAnimation(playerSheet, 1, 0, 6, runFps));
        animations.put("stand_shoot_down_left", new SpriteAnimation(playerSheet, 1, 8, 1, 1));
        animations.put("run_shoot_down_left", new SpriteAnimation(playerSheet, 1, 6, 6, runFps));
        animations.put("jump_left", new SpriteAnimation(playerSheet, 1, 12, 4, 8));

        currentAnimation = "stand_right";
    }

    public void play(String key) {
        if (!currentAnimation.equals(key)) {
            currentAnimation = key;
        }
    }

    public void update(long now) {
        // --- THIS SAFETY CHECK PREVENTS CRASHES ---
        if (animations.containsKey(currentAnimation)) {
            animations.get(currentAnimation).update(now);
        } else {
            // This will log the error instead of crashing
            GameLogger.warning("Animation key not found: " + currentAnimation);
            currentAnimation = "stand_right";
            animations.get(currentAnimation).update(now);
        }
    }

    public SpriteAnimation getActiveAnimation() {
        if (animations.containsKey(currentAnimation)) {
            return animations.get(currentAnimation);
        } else {
            // Fallback to a safe animation
            return animations.get("stand_right");
        }
    }
}