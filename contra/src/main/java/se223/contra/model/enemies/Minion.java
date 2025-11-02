package se223.contra.model.enemies;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import se223.contra.model.characters.Player;
import se223.contra.model.effects.Bullet;
import se223.contra.model.stage.Level; // Level must declare getTileSize() / getCollisionMap() / isGateOpen()
import se223.contra.model.utilities.AssetManager;
import se223.contra.model.utilities.GameLogger;
import se223.contra.controller.ScoreBoard; // NEW: Import ScoreBoard

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Minion {

    protected double x, y;
    protected double velY = 0;

    protected final Map<String, Rectangle2D> frames;
    protected String currentFrameKey;
    protected Player.Direction facingDirection;

    protected boolean isAlive = true;

    // NEW: Add score value for this minion type
    protected int scoreValue = 100; // Default score for basic minions

    private static final double GRAVITY = 0.5;

    public static final int COLLISION_WIDTH = 25;
    public static final int FEET_OFFSET_Y  = 50;

    protected static final double BULLET_SPEED = 3.0;
    protected long lastShotTime = 0;
    protected static final long SHOT_COOLDOWN = 2_000_000_000L;

    public Minion(double startX, double startY) {
        this.x = startX;
        this.y = startY;
        this.facingDirection = Player.Direction.RIGHT;

        frames = new HashMap<>();
        frames.put("aim_down",     new Rectangle2D(0,   0, 25, 50));
        frames.put("aim_up",       new Rectangle2D(50,  0, 19, 50));
        frames.put("aim_straight", new Rectangle2D(90,  0, 25, 50));

        currentFrameKey = "aim_straight";
    }

    public void update(long now, Level level, Player player, ArrayList<Bullet> bullets) {
        if (!isAlive) return;

        final int TILE_SIZE = level.getTileSize();
        final int[][] map = level.getCollisionMap();
        final boolean gateOpen = level.isGateOpen(); // Stage1/2 provide this

        // --- Physics (gravity + vertical collision with 1/2/3) ---
        velY += GRAVITY;
        double nextY = y + velY;

        if (velY >= 0) { // falling
            int footRow = (int) ((nextY + FEET_OFFSET_Y) / TILE_SIZE);
            int midCol  = (int) ((x + COLLISION_WIDTH / 2.0) / TILE_SIZE);

            // clamp indices
            if (midCol < 0) midCol = 0;
            if (midCol >= map[0].length) midCol = map[0].length - 1;

            if (footRow >= map.length) {
                // fell off the bottom – sit on the floor
                y = (map.length * TILE_SIZE) - FEET_OFFSET_Y;
                velY = 0;
            } else {
                int tile = map[footRow][midCol];
                double tileTop     = footRow * TILE_SIZE;
                double bottomPrev  = y + FEET_OFFSET_Y;

                boolean collide =
                        (tile == 1) ||
                                (tile == 2 && bottomPrev <= tileTop) ||
                                (tile == 3 && !gateOpen);

                if (collide) {
                    y = tileTop - FEET_OFFSET_Y;
                    velY = 0;
                } else {
                    y = nextY;
                }
            }
        } else { // rising
            int headRow = (int) ((nextY + 16 /* a small head offset */) / TILE_SIZE);
            int midCol  = (int) ((x + COLLISION_WIDTH / 2.0) / TILE_SIZE);

            if (midCol < 0) midCol = 0;
            if (midCol >= map[0].length) midCol = map[0].length - 1;

            if (headRow < 0) {
                y = -16;
                velY = 0;
            } else {
                int tile = map[headRow][midCol];
                // ceilings: collide with solid (1) or closed gate (3 && !gateOpen). Ignore one-way (2) as a ceiling.
                if (tile == 1 || (tile == 3 && !gateOpen)) {
                    y = (headRow + 1) * TILE_SIZE - 16;
                    velY = 0;
                } else {
                    y = nextY;
                }
            }
        }

        // --- AI: aim & shoot ---
        updateAim(player);
        shoot(bullets, now, player);
    }

    private void updateAim(Player player) {
        double dx = player.getX() - this.x;
        double dy = player.getY() - this.y;

        facingDirection = (dx > 0) ? Player.Direction.RIGHT : Player.Direction.LEFT;

        if (dy < -30) {
            currentFrameKey = "aim_up";
        } else if (dy > 30) {
            currentFrameKey = "aim_down";
        } else {
            currentFrameKey = "aim_straight";
        }
    }

    public void shoot(ArrayList<Bullet> bulletList, long now, Player player) {
        if (now - lastShotTime < SHOT_COOLDOWN) return;

        if (player.getCurrentState() == Player.PlayerState.JUMPING ||
                player.getCurrentState() == Player.PlayerState.FALLING) {
            return;
        }

        lastShotTime = now;
        GameLogger.debug("Minion created a bullet!");

        double playerCenterX = player.getX() + Player.COLLISION_WIDTH / 2.0;
        double playerCenterY = player.getY() + Player.FEET_OFFSET_Y / 2.0;

        double minionCenterX = this.x + COLLISION_WIDTH / 2.0;
        double minionCenterY = this.y + FEET_OFFSET_Y / 2.0;

        double dx = playerCenterX - minionCenterX;
        double dy = playerCenterY - minionCenterY;

        double mag = Math.sqrt(dx * dx + dy * dy);
        if (mag == 0) { dx = 1; dy = 0; mag = 1; }

        double vX = (dx / mag) * BULLET_SPEED;
        double vY = (dy / mag) * BULLET_SPEED;

        Bullet bullet = new Bullet(this.x + 12, this.y + 20, vX, vY, Bullet.Owner.ENEMY);
        bulletList.add(bullet);
    }

    public void render(GraphicsContext gc) {
        if (!isAlive) return;

        Rectangle2D frame = frames.getOrDefault(currentFrameKey, frames.get("aim_straight"));
        if (frame == null) {
            GameLogger.warning("Minion frames not initialised correctly; skipping render.");
            return;
        }

        double w = frame.getWidth();
        double h = frame.getHeight();

        double drawX = x - (w - COLLISION_WIDTH) / 2.0;
        double drawY = y + (FEET_OFFSET_Y - h);

        if (facingDirection == Player.Direction.LEFT) {
            gc.drawImage(AssetManager.minionSpriteSheet,
                    frame.getMinX(), frame.getMinY(), w, h,
                    drawX + w, drawY, -w, h);
        } else {
            gc.drawImage(AssetManager.minionSpriteSheet,
                    frame.getMinX(), frame.getMinY(), w, h,
                    drawX, drawY, w, h);
        }
    }

    public boolean isAlive() { return isAlive; }

    // NEW: takeHit now handles scoring
    public void takeHit() {
        if (isAlive) { // Only score on the killing blow
            this.isAlive = false;
            ScoreBoard.add(this.scoreValue);
            GameLogger.info("Minion was hit! Score added: " + this.scoreValue);
        }
    }

    public Rectangle2D getBounds() { return new Rectangle2D(x, y, COLLISION_WIDTH, FEET_OFFSET_Y); }
}
