package se223.contra.view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment; // NEW import

import se223.contra.controller.ScoreBoard;
import se223.contra.model.characters.Player;
import se223.contra.model.enemies.Minion;
import se223.contra.model.enemies.DefenseWallBoss;
import se223.contra.model.enemies.FinalBoss; // NEW import
import se223.contra.model.effects.Bullet;
import se223.contra.model.effects.SpreadBullet;
import se223.contra.model.effects.Explosion;
import se223.contra.model.effects.BulletExplosion; // NEW: Import this
import se223.contra.model.utilities.AssetManager;

import java.util.ArrayList;
import java.util.List;

public class GamePane extends Canvas {

    private final GraphicsContext gc;

    public static final int WIDTH = 768;
    public static final int HEIGHT = 720;

    public static final int RENDER_WIDTH = 256;
    public static final int RENDER_HEIGHT = 240;

    private static final Font HUD_FONT = Font.font("Consolas", FontWeight.BOLD, 8);
    // NEW: Font for countdown
    private static final Font COUNTDOWN_FONT = Font.font("Consolas", FontWeight.BOLD, 18);


    // NEW: background image supplied by the current Level
    private Image background;

    public GamePane() {
        super(WIDTH, HEIGHT);
        this.gc = this.getGraphicsContext2D();
        gc.scale(3.0, 3.0); // only affects gameplay, not menus (we reset later)
    }

    // NEW: allow controller to set the background for the current level
    public void setBackground(Image img) {
        this.background = img;
    }

    // === Core gameplay render ===
    // NEW: Signature updated to accept playerLives
    public void render(Player player,
                       ArrayList<Bullet> bullets,
                       ArrayList<Minion> minions,
                       List<SpreadBullet> spreadBullets,
                       List<Explosion> explosions,
                       List<BulletExplosion> bulletExplosions, // NEW: Add this parameter
                       String stageLabel,
                       DefenseWallBoss legacyBoss, // Renamed for clarity
                       FinalBoss finalBoss,        // NEW
                       double bgSx,
                       double bgSy,
                       long now,
                       int playerLives,            // NEW: Added player lives
                       String countdownText) {     // NEW

        gc.clearRect(0, 0, RENDER_WIDTH, RENDER_HEIGHT);

        // CHANGED: use the Level-provided background (fallback = Stage1 to be safe)
        Image bg = (background != null) ? background : AssetManager.stage1Background;

        gc.drawImage(
                bg,
                bgSx, bgSy, RENDER_WIDTH, RENDER_HEIGHT,
                0, 0, RENDER_WIDTH, RENDER_HEIGHT
        );

        // enemies + boss
        // The minions list now contains the FinalBoss, so it gets rendered here.
        for (Minion m : minions) {
            m.render(gc);
        }

        // Render legacy boss (if it exists)
        if (legacyBoss != null) {
            legacyBoss.render(gc, now);
        }

        // bullets & explosions
        for (SpreadBullet sb : spreadBullets) sb.render(gc);
        for (Bullet b : bullets) b.render(gc);
        for (Explosion ex : explosions) ex.render(gc, now);
        // NEW: Render the new bullet explosions
        for (BulletExplosion bex : bulletExplosions) bex.render(gc, now);

        // player & HUD
        player.render(gc);
        // NEW: Pass player lives to HUD
        drawHud(stageLabel, countdownText, playerLives);
    }

    // === Start Screen ===
    public void renderStartScreen() {
        gc.save();
        gc.setTransform(1, 0, 0, 1, 0, 0); // reset scale

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 48));
        gc.setTextAlign(TextAlignment.CENTER); // Center text
        gc.fillText("CONTRA: WALL ASSAULT", WIDTH / 2.0, 280);
        gc.setFont(Font.font("Consolas", 28));
        gc.fillText("Press ENTER to Start", WIDTH / 2.0, 420);

        gc.restore();
    }

    // === Post Level Screen ===
    public void renderPostLevelScreen() {
        gc.save();
        gc.setTransform(1, 0, 0, 1, 0, 0);

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 42));
        gc.setTextAlign(TextAlignment.CENTER); // Center text
        gc.fillText("LEVEL COMPLETE!", WIDTH / 2.0, 280);
        gc.setFont(Font.font("Consolas", 26));
        gc.fillText("Press BACKSPACE to Restart Level", WIDTH / 2.0, 380);
        gc.fillText("Press ENTER to Next Level", WIDTH / 2.0, 420);

        gc.restore();
    }

    /**
     * NEW: Renamed from renderEndScreen to renderWinScreen
     * This is the "Mission Complete" screen.
     */
    public void renderWinScreen(int score) {
        gc.save();
        gc.setTransform(1, 0, 0, 1, 0, 0);

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 44));
        gc.setTextAlign(TextAlignment.CENTER); // Center text
        gc.fillText("MISSION COMPLETE!", WIDTH / 2.0, 260);
        gc.setFont(Font.font("Consolas", 28));
        gc.fillText("Final Score: " + score, WIDTH / 2.0, 340);
        gc.fillText("Press ENTER to Restart Game", WIDTH / 2.0, 420);

        gc.restore();
    }

    /**
     * NEW: This is the "Game Over" screen.
     */
    public void renderDeathScreen(int score) {
        gc.save();
        gc.setTransform(1, 0, 0, 1, 0, 0);

        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, WIDTH, HEIGHT);
        gc.setFill(Color.RED); // "GAME OVER" is in red
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 48));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("GAME OVER", WIDTH / 2.0, 260);

        gc.setFont(Font.font("Consolas", 28));
        gc.setFill(Color.WHITE);
        gc.fillText("Final Score: " + score, WIDTH / 2.0, 340);
        gc.fillText("Press ENTER to Restart Game", WIDTH / 2.0, 420);

        gc.restore();
    }


    /**
     * NEW: Renders a black rectangle with variable transparency for fading out.
     * @param alpha The opacity (0.0 = transparent, 1.0 = opaque)
     */
    public void renderFade(double alpha) {
        // This is still scaled by 3.0
        gc.setFill(Color.rgb(0, 0, 0, alpha));
        gc.fillRect(0, 0, RENDER_WIDTH, RENDER_HEIGHT);
    }

    // NEW: Updated to accept playerLives
    private void drawHud(String stageLabel, String countdownText, int playerLives) {
        // Set alignment for HUD text
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(HUD_FONT);
        String scoreText = "SCORE " + ScoreBoard.get();
        String livesText = "LIVES " + playerLives; // NEW: Lives text

        // left: score with shadow
        gc.setFill(Color.BLACK); gc.fillText(scoreText, 7, 11);
        gc.setFill(Color.WHITE); gc.fillText(scoreText, 6, 10);

        // NEW: left: lives with shadow (below score)
        gc.setFill(Color.BLACK); gc.fillText(livesText, 7, 21);
        gc.setFill(Color.WHITE); gc.fillText(livesText, 6, 20);


        // right: stage label with shadow
        double textWidth = stageLabel.length() * 4.7;
        double x = RENDER_WIDTH - 6 - textWidth;
        double y = 10;
        gc.setFill(Color.BLACK); gc.fillText(stageLabel, x + 1, y + 1);
        gc.setFill(Color.LIGHTGRAY); gc.fillText(stageLabel, x, y);

        // --- NEW: Render Countdown Text ---
        if (countdownText != null && !countdownText.isEmpty()) {
            gc.setFont(COUNTDOWN_FONT);
            gc.setTextAlign(TextAlignment.CENTER); // Center it
            gc.setFill(Color.RED);
            gc.fillText(countdownText, RENDER_WIDTH / 2.0, RENDER_HEIGHT / 2.0 - 50);
        }
        // --- END NEW ---
    }
}

