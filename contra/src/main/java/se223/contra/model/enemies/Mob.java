package se223.contra.model.enemies;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import se223.contra.model.characters.Player;
import se223.contra.model.effects.Bullet;
import se223.contra.model.stage.Level;
import se223.contra.model.utilities.AssetManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Mob extends Minion {

    // Horizontal movement
    private double velX;
    private static final double WALK_SPEED = 0.6;

    // Firing (horizontal only, with pause)
    private static final long MOB_SHOT_COOLDOWN = 1_200_000_000L; // ~1.2s
    private static final long SHOOT_PAUSE       =   350_000_000L; // 0.35s
    private long shootPauseUntil = 0;

    // Animation timing
    private long lastFrameTime = 0;
    private static final long FRAME_INTERVAL = 180_000_000L;

    // Local sheet & frames for this Mob
    private final Map<String, Rectangle2D> frames = new HashMap<>();
    private final Image sheet;

    // Ordered animation tracks (so you can have any number of frames)
    private final ArrayList<String> standOrder = new ArrayList<>();
    private final ArrayList<String> walkOrder  = new ArrayList<>();
    private int standIdx = 0;
    private int walkIdx  = 0;

    public Mob(double startX, double startY, Player.Direction startDir) {
        super(startX, startY);
        this.x = startX;
        this.y = startY;
        this.facingDirection = startDir;
        this.velX = (startDir == Player.Direction.RIGHT) ? WALK_SPEED : -WALK_SPEED;

        this.sheet = AssetManager.mobSpriteSheet;

        // ---- Adjust these to your actual sprite sheet layout ----
        // Standing (idle) – add as many as you like
        frames.put("stand0", new Rectangle2D(102,  0, 25, 32));
        frames.put("stand1", new Rectangle2D(128,  0, 25, 32));
        standOrder.add("stand0");
        standOrder.add("stand1");

        // Walking – add as many as you like
        frames.put("walk0",  new Rectangle2D(0,  0, 16, 32));
        frames.put("walk1",  new Rectangle2D(17,  0, 16, 32));
        frames.put("walk2",  new Rectangle2D(34,  0, 16, 32));
        frames.put("walk3",  new Rectangle2D(51,  0, 16, 32));
        frames.put("walk4",  new Rectangle2D(68,  0, 16, 32));
        walkOrder.add("walk0");
        walkOrder.add("walk1");
        walkOrder.add("walk2");
        walkOrder.add("walk3");
        walkOrder.add("walk4");

        // “shoot” can re-use a neutral/standing pose if you’ve no bespoke frame
        frames.put("shoot",  new Rectangle2D(128,  0, 16, 32));
        // ---------------------------------------------------------

        // Start in a standing frame
        this.currentFrameKey = standOrder.isEmpty() ? "shoot" : standOrder.get(0);
    }

    @Override
    public void update(long now, Level level, Player player, ArrayList<Bullet> bullets) {
        if (!isAlive) return;

        final int TILE = level.getTileSize();
        final int[][] map = level.getCollisionMap();

        // === Gravity + vertical collisions (1 solid, 2 platform treated as floor for enemies) ===
        velY += 0.5;
        double nextY = y + velY;
        if (velY >= 0) {
            int footRow = (int) ((nextY + FEET_OFFSET_Y) / TILE);
            int midCol  = (int) ((x + COLLISION_WIDTH / 2.0) / TILE);
            midCol = Math.max(0, Math.min(midCol, map[0].length - 1));

            if (footRow >= map.length) {
                y = (map.length * TILE) - FEET_OFFSET_Y;
                velY = 0;
            } else if (isFloor(map[footRow][midCol])) {
                y = (footRow * TILE) - FEET_OFFSET_Y;
                velY = 0;
            } else {
                y = nextY;
            }
        } else {
            y = nextY;
        }

        final boolean paused = now < shootPauseUntil;

        // === Horizontal walking when not paused ===
        if (!paused) {
            double nextX = x + velX;
            int cols = map[0].length;

            // row used for wall checks (roughly centre of body)
            int midRow = clamp((int) ((y + (FEET_OFFSET_Y / 2.0)) / TILE), 0, map.length - 1);

            if (velX > 0) {
                int rightCol = clamp((int) ((nextX + COLLISION_WIDTH) / TILE), 0, cols - 1);
                boolean hitsWall = (map[midRow][rightCol] == 1); // 1 = wall
                // ledge check: tile below the front foot
                int belowRow = clamp((int) ((y + FEET_OFFSET_Y + 1) / TILE), 0, map.length - 1);
                boolean ledge = (belowRow + 0 < map.length) && !isFloor(map[belowRow][rightCol]);
                if (hitsWall || ledge) {
                    velX = -WALK_SPEED;
                    facingDirection = Player.Direction.LEFT;
                } else {
                    x = nextX;
                }
            } else { // moving left
                int leftCol = clamp((int) (nextX / TILE), 0, cols - 1);
                boolean hitsWall = (map[midRow][leftCol] == 1);
                int belowRow = clamp((int) ((y + FEET_OFFSET_Y + 1) / TILE), 0, map.length - 1);
                boolean ledge = (belowRow + 0 < map.length) && !isFloor(map[belowRow][leftCol]);
                if (hitsWall || ledge) {
                    velX = WALK_SPEED;
                    facingDirection = Player.Direction.RIGHT;
                } else {
                    x = nextX;
                }
            }
        }

        // === World bounds clamp (don’t leave the level) ===
        final int worldWidth = map[0].length * TILE;
        final double leftBound  = 0.0;
        final double rightBound = worldWidth - COLLISION_WIDTH - 1;
        if (x < leftBound) {
            x = leftBound;
            velX = 0;
            facingDirection = Player.Direction.RIGHT; // look back into the level
        } else if (x > rightBound) {
            x = rightBound;
            velX = 0;
            facingDirection = Player.Direction.LEFT;
        }

        // === Animation selection (cycles through however many frames you defined) ===
        if (paused || Math.abs(velX) < 1e-6) {
            if (!standOrder.isEmpty() && now - lastFrameTime > FRAME_INTERVAL) {
                lastFrameTime = now;
                standIdx = (standIdx + 1) % standOrder.size();
                currentFrameKey = standOrder.get(standIdx);
            } else if (!standOrder.isEmpty()) {
                // keep current, or ensure a valid one
                if (!frames.containsKey(currentFrameKey)) currentFrameKey = standOrder.get(0);
            }
        } else {
            if (!walkOrder.isEmpty() && now - lastFrameTime > FRAME_INTERVAL) {
                lastFrameTime = now;
                walkIdx = (walkIdx + 1) % walkOrder.size();
                currentFrameKey = walkOrder.get(walkIdx);
            } else if (!walkOrder.isEmpty()) {
                if (!frames.containsKey(currentFrameKey)) currentFrameKey = walkOrder.get(0);
            }
        }

        // === Try to fire (horizontal only) ===
        tryShoot(bullets, now);
    }

    private boolean isFloor(int tile) {
        // 1 = solid; 2 = one-way/platform (enemies can stand on it)
        return tile == 1 || tile == 2;
    }

    private int clamp(int v, int lo, int hi) {
        return (v < lo) ? lo : (Math.max(v, lo) > hi ? hi : v);
    }

    private void tryShoot(ArrayList<Bullet> bulletList, long now) {
        if (now - lastShotTime < MOB_SHOT_COOLDOWN) return;
        lastShotTime = now;

        // Fire straight horizontally in facing direction
        double vX = (facingDirection == Player.Direction.RIGHT) ? BULLET_SPEED : -BULLET_SPEED;
        double vY = 0.0;

        double muzzleX = (facingDirection == Player.Direction.RIGHT) ? (x + COLLISION_WIDTH) : x;
        double muzzleY = y + FEET_OFFSET_Y * 0.4;

        bulletList.add(new Bullet(muzzleX, muzzleY, vX, vY, Bullet.Owner.ENEMY));

        // Enter a short pause so the mob visibly “stands” when shooting
        shootPauseUntil = now + SHOOT_PAUSE;

        // Force a standing frame immediately (use first in the stand track if present)
        if (!standOrder.isEmpty()) {
            standIdx = 0;
            currentFrameKey = standOrder.get(standIdx);
        } else {
            currentFrameKey = "shoot"; // fallback
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!isAlive) return;

        Rectangle2D f = frames.getOrDefault(currentFrameKey,
                frames.get(!standOrder.isEmpty() ? standOrder.get(0) : "shoot"));
        double w = f.getWidth(), h = f.getHeight();
        double drawX = x - (w - COLLISION_WIDTH) / 2.0;
        double drawY = y + (FEET_OFFSET_Y - h);

        if (facingDirection == Player.Direction.LEFT) {
            gc.drawImage(sheet, f.getMinX(), f.getMinY(), w, h, drawX + w, drawY, -w, h);
        } else {
            gc.drawImage(sheet, f.getMinX(), f.getMinY(), w, h, drawX, drawY, w, h);
        }
    }
}
