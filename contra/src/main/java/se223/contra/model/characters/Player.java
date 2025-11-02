package se223.contra.model.characters;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import se223.contra.model.effects.Bullet;
import se223.contra.model.effects.SpreadBullet;
import se223.contra.model.stage.Level;
import se223.contra.model.utilities.GameLogger;
import se223.contra.model.utilities.SpriteAnimation;

import java.util.ArrayList;

public class Player {

    private double x, y;
    private double velX, velY;
    private int lives;
    private PlayerState currentState;
    private Direction facingDirection;

    private boolean isShooting = false;
    private boolean spreadShotEnabled = false;
    private AimState aimState = AimState.STRAIGHT;
    private PlayerAnimation animation;

    private boolean lookingDown = false;
    private boolean droppingThrough = false;
    private long dropTimer = 0;

    private long lastShotTime = 0;
    private static final long SHOT_COOLDOWN = 250_000_000;
    private static final long DROP_THROUGH_DURATION = 200_000_000;
    private static final double SPREAD_DEG = 12.0;

    // MODIFIED: Made public static so GameController can read it
    public static final int STARTING_LIVES = 3;
    private static final double MOVE_SPEED = 1.0;
    private static final double JUMP_STRENGTH = -6.0;
    private static final double GRAVITY = 0.25;

    public static final int COLLISION_WIDTH = 24;
    public static final int FEET_OFFSET_Y = 48;
    public static final int HEAD_OFFSET_Y = 16;

    private static final double BULLET_SPEED = 3.0;
    private boolean spreadMode = false;            // toggled by K
    private static final double SPREAD_SPEED = 3.0; // pellet speed (same units as normal bullets)
    private static final double SPREAD_ANGLE_DEG = 15.0; // angle for left/right pellets


    // small epsilon to stop rounding/edge traps
    private static final double EPS = 0.001;

    // === NEW: invincibility / death support ===
    private boolean godMode = false;                 // NEW: toggleable invincibility
    private long invincibleUntilNs = 0L;             // NEW: timed i-frames end time
    private static final long STAGE_START_IFRAMES_NS = 2_000_000_000L; // NEW: default 2s

    // === NEW: Dash Feature ===
    private long dashStartTime = 0;
    private static final long DASH_DURATION_NS = 150_000_000L; // 0.35 second dash
    private static final double DASH_SPEED = 3; // Faster than normal move speed

    // rotate helper used for spread pellet velocities
    private static double[] rotate(double vx, double vy, double deg) {
        double rad = Math.toRadians(deg);
        double cos = Math.cos(rad), sin = Math.sin(rad);
        return new double[] { vx * cos - vy * sin, vx * sin + vy * cos };
    }

    // NEW: Added DASHING state
    public enum PlayerState { STANDING, RUNNING, JUMPING, FALLING, PRONE, DASHING }
    public enum Direction { LEFT, RIGHT }
    public enum AimState { STRAIGHT, UP, DOWN }

    /**
     * Original constructor. Defaults to STARTING_LIVES.
     */
    public Player(double startX, double startY) {
        this(startX, startY, STARTING_LIVES); // Calls the new constructor
    }

    /**
     * NEW: Constructor that accepts a specific number of lives.
     * This allows lives to persist between levels.
     */
    public Player(double startX, double startY, int startLives) {
        this.x = startX;
        this.y = startY;
        this.lives = startLives; // Use the provided lives
        this.currentState = PlayerState.FALLING;
        this.facingDirection = Direction.RIGHT;
        this.velX = 0;
        this.velY = 0;
        this.animation = new PlayerAnimation();
    }


    // --- Helper: gate-aware solidity ---
    private boolean isSolid(int tileVal, Level level, boolean feetCheck) {
        if (tileVal == 1) return true;                    // solid
        if (tileVal == 2) return feetCheck;               // one-way (only when landing)
        if (tileVal == 3) return !level.isGateOpen();     // gate (solid until opened)
        return false;
    }

    // ==================== UPDATE ====================
    public void update(long now, Level level) {
        // --- NEW: Dash logic ---
        if (currentState == PlayerState.DASHING) {
            if (now - dashStartTime > DASH_DURATION_NS) {
                // Dash is over
                currentState = PlayerState.STANDING;
                velX = 0;
            } else {
                // While dashing, apply velocity but skip all gravity and collisions
                x += velX;
                // We must still call updateAnimationState to play the spin
                updateAnimationState();
                animation.update(now);
                return; // Skip the rest of the update logic
            }
        }
        // --- END NEW ---

        int[][] map = level.getCollisionMap();
        int TILE = level.getTileSize();
        int rows = map.length, cols = map[0].length;

        // gravity
        velY += GRAVITY;
        double nextY = y + velY;

        if (droppingThrough && now - dropTimer > DROP_THROUGH_DURATION)
            droppingThrough = false;

        // ------- vertical collision (robust & gate-aware) -------
        // feet/head sampling columns
        int colLeft   = Math.max(0, Math.min((int)Math.floor(x / TILE), cols - 1));
        int colRight  = Math.max(0, Math.min((int)Math.floor((x + COLLISION_WIDTH - EPS) / TILE), cols - 1));
        int colMiddle = Math.max(0, Math.min((int)Math.floor((x + COLLISION_WIDTH * 0.5) / TILE), cols - 1));

        if (velY >= 0) { // falling / descending
            int footRowNext = (int)Math.floor((nextY + FEET_OFFSET_Y) / TILE);
            if (footRowNext >= rows) {
                // clamp to bottom of world
                y = rows * TILE - FEET_OFFSET_Y;
                velY = 0;
                currentState = PlayerState.STANDING;
            } else {
                boolean landed = false;
                int[] colsToCheck = { colLeft, colMiddle, colRight };
                double bottomPrev = y + FEET_OFFSET_Y;

                for (int c : colsToCheck) {
                    int tile = map[footRowNext][c];
                    if (tile == 0) continue;

                    double tileTop = footRowNext * TILE;

                    // one-way only catches if coming from above (use previous bottom)
                    boolean collideFeetAware = isSolid(tile, level, true) && !(tile == 2 && droppingThrough);
                    boolean collide =
                            (tile == 1) ||                          // solid
                                    (tile == 3 && !level.isGateOpen()) ||   // closed gate
                                    (tile == 2 && bottomPrev <= tileTop + EPS && !droppingThrough); // one-way

                    if (collideFeetAware && collide) {
                        y = tileTop - FEET_OFFSET_Y;
                        velY = 0;
                        landed = true;
                        break;
                    }
                }

                if (landed) {
                    if (currentState == PlayerState.FALLING || currentState == PlayerState.JUMPING)
                        currentState = PlayerState.STANDING;
                } else {
                    y = nextY;
                    if (currentState != PlayerState.JUMPING)
                        currentState = PlayerState.FALLING;
                }
            }
        } else { // rising / jumping
            int headRowNext = (int)Math.floor((nextY + HEAD_OFFSET_Y) / TILE);
            if (headRowNext < 0) {
                y = -HEAD_OFFSET_Y;
                velY = 0;
            } else {
                int tile = map[headRowNext][colMiddle];
                // ceilings collide only with solid or closed gate (ignore one-way)
                if (tile == 1 || (tile == 3 && !level.isGateOpen())) {
                    y = (headRowNext + 1) * TILE - HEAD_OFFSET_Y;
                    velY = 0;
                } else {
                    y = nextY;
                }
            }
        }

        // ------- horizontal collision (gate-aware) -------
        double nextX = x + velX;
        int midRow = Math.max(0, Math.min((int)Math.floor((y + (FEET_OFFSET_Y + HEAD_OFFSET_Y) * 0.5) / TILE), rows - 1));

        if (velX > 0) {
            int rightColNext = Math.min((int)Math.floor((nextX + COLLISION_WIDTH - EPS) / TILE), cols - 1);
            int tile = map[midRow][rightColNext];
            if (isSolid(tile, level, false)) {
                x = rightColNext * TILE - COLLISION_WIDTH - EPS;
                velX = 0;
            } else {
                x = nextX;
            }
        } else if (velX < 0) {
            int leftColNext = Math.max((int)Math.floor(nextX / TILE), 0);
            int tile = map[midRow][leftColNext];
            if (isSolid(tile, level, false)) {
                x = (leftColNext + 1) * TILE + EPS;
                velX = 0;
            } else {
                x = nextX;
            }
        }

        // ------- anti-hover snap after walking off an edge -------
        if (velY >= 0) {
            int footRowBelow = (int)Math.floor((y + FEET_OFFSET_Y + 1) / TILE);
            if (footRowBelow < rows) {
                int cL = Math.max(0, Math.min((int)Math.floor(x / TILE), cols - 1));
                int cM = Math.max(0, Math.min((int)Math.floor((x + COLLISION_WIDTH * 0.5) / TILE), cols - 1));
                int cR = Math.max(0, Math.min((int)Math.floor((x + COLLISION_WIDTH - EPS) / TILE), cols - 1));
                int[] colsToCheck = { cL, cM, cR };

                boolean groundUnderFeet = false;
                for (int c : colsToCheck) {
                    int t = map[footRowBelow][c];
                    if (t == 1 || (t == 3 && !level.isGateOpen())) { groundUnderFeet = true; break; }
                    if (t == 2) {
                        double tileTop = footRowBelow * TILE;
                        double bottom = y + FEET_OFFSET_Y;
                        if (bottom <= tileTop + EPS) { groundUnderFeet = true; break; }
                    }
                }
                if (!groundUnderFeet && currentState != PlayerState.JUMPING) {
                    currentState = PlayerState.FALLING;
                }
            }
        }

        // animations
        updateAnimationState();
        animation.update(now);
    }

    // ==================== DROP THROUGH ====================
    public void dropDown(long now) {
        // NEW: Cannot drop down while dashing
        if (currentState != PlayerState.PRONE && currentState != PlayerState.DASHING && lookingDown) {
            GameLogger.debug("Player dropping down"); // NEW: Log action
            droppingThrough = true;
            dropTimer = now;
            currentState = PlayerState.FALLING;
        }
    }

    // ==================== MOVEMENT ====================
    public void moveLeft() {
        // NEW: Cannot move while dashing
        if (currentState != PlayerState.PRONE && currentState != PlayerState.DASHING) {
            GameLogger.trace("Player move left"); // NEW: Log movement
            velX = -MOVE_SPEED;
            facingDirection = Direction.LEFT;
            if (currentState == PlayerState.STANDING) currentState = PlayerState.RUNNING;
        }
    }

    public void moveRight() {
        // NEW: Cannot move while dashing
        if (currentState != PlayerState.PRONE && currentState != PlayerState.DASHING) {
            GameLogger.trace("Player move right"); // NEW: Log movement
            velX = MOVE_SPEED;
            facingDirection = Direction.RIGHT;
            if (currentState == PlayerState.STANDING) currentState = PlayerState.RUNNING;
        }
    }

    public void stopMove() {
        if (currentState == PlayerState.PRONE || currentState == PlayerState.DASHING) { // NEW: Check for dash
            velX = 0;
            return;
        }
        if (currentState == PlayerState.STANDING || currentState == PlayerState.RUNNING) {
            velX = 0;
            currentState = PlayerState.STANDING;
        } else {
            velX *= 0.8;
            if (Math.abs(velX) < 0.05) velX = 0;
        }
    }

    public void jump() {
        // NEW: Cannot jump while dashing
        if (currentState != PlayerState.PRONE &&
                currentState != PlayerState.JUMPING &&
                currentState != PlayerState.FALLING &&
                currentState != PlayerState.DASHING) {
            GameLogger.debug("Player jumped"); // NEW: Log action
            velY = JUMP_STRENGTH;
            currentState = PlayerState.JUMPING;
        }
    }

    // ==================== NEW: DASH ====================
    public void dash(long now) {
        // Can only dash if on the ground (STANDING, RUNNING, or PRONE)
        if (currentState == PlayerState.STANDING ||
                currentState == PlayerState.RUNNING ||
                currentState == PlayerState.PRONE) {

            GameLogger.debug("Player dashed!");
            currentState = PlayerState.DASHING;
            dashStartTime = now;

            // Set velocity based on facing direction
            velX = (facingDirection == Direction.RIGHT) ? DASH_SPEED : -DASH_SPEED;
            velY = 0; // No vertical movement
        }
    }

    // ==================== PRONE ====================
    public void prone() {
        // NEW: Cannot go prone while dashing
        if (currentState != PlayerState.JUMPING && currentState != PlayerState.FALLING && currentState != PlayerState.DASHING) {
            GameLogger.debug("Player prone"); // NEW: Log action
            currentState = PlayerState.PRONE;
            velX = 0;
        }
    }

    public void standUp() {
        if (currentState == PlayerState.PRONE) {
            GameLogger.debug("Player stood up"); // NEW: Log action
            currentState = PlayerState.STANDING;
        }
    }

    // ==================== AIM ====================
    public void lookUp(boolean pressed) {
        if (pressed) {
            aimState = AimState.UP;
            lookingDown = false; // <<< THIS IS THE FIX
        }
        else if (aimState == AimState.UP) aimState = AimState.STRAIGHT;
    }

    public void lookDown(boolean pressed) {
        lookingDown = pressed;
        if (pressed) aimState = AimState.DOWN;
        else if (aimState == AimState.DOWN) aimState = AimState.STRAIGHT;
    }

    // ==================== SHOOT ====================
    /**
     * Updated shoot method: accepts both normal bullet list and spreadBullet list.
     * If spreadShotEnabled is true, it emits SpreadBullet pellets into spreadList.
     * If spreadList is null (safe), falls back to creating normal Bullet objects.
     */
    public void shoot(ArrayList<Bullet> bulletList, ArrayList<SpreadBullet> spreadList, long now) {
        if (now - lastShotTime < SHOT_COOLDOWN) return;
        lastShotTime = now;

        double bulletX = (facingDirection == Direction.RIGHT) ? x + 60 : x + 4;
        double bulletY = y + 28;
        double vX = 0, vY = 0;

        if (currentState == PlayerState.PRONE) {
            vX = (facingDirection == Direction.RIGHT) ? BULLET_SPEED : -BULLET_SPEED;
            bulletY = y + 40;
        } else if (currentState == PlayerState.JUMPING || currentState == PlayerState.FALLING) {
            if (aimState == AimState.UP) { vY = -BULLET_SPEED; bulletY -= 8; }
            else if (aimState == AimState.DOWN) { vY = BULLET_SPEED; bulletY += 10; }
            else { vX = (facingDirection == Direction.RIGHT) ? BULLET_SPEED : -BULLET_SPEED; }
        } else {
            // NEW: Prevent shooting while dashing
            if (currentState == PlayerState.DASHING) return;

            if (aimState == AimState.UP) { vX = (facingDirection == Direction.RIGHT) ? BULLET_SPEED : -BULLET_SPEED; vY = -BULLET_SPEED; bulletY -= 8; }
            else if (aimState == AimState.DOWN) { vX = (facingDirection == Direction.RIGHT) ? BULLET_SPEED : -BULLET_SPEED; vY = BULLET_SPEED; bulletY += 10; }
            else { vX = (facingDirection == Direction.RIGHT) ? BULLET_SPEED : -BULLET_SPEED; }
        }

        if (!spreadShotEnabled) {
            // simple single Bullet
            GameLogger.trace("Player shot bullet"); // NEW: Log shot
            bulletList.add(new Bullet(bulletX, bulletY, vX, vY, Bullet.Owner.PLAYER));
        } else {
            // prefer spreadList if provided, otherwise fallback to Bullet
            if (spreadList != null) {
                GameLogger.trace("Player shot spread-bullet"); // NEW: Log shot
                // central pellet
                spreadList.add(new SpreadBullet(bulletX, bulletY, vX, vY, SpreadBullet.Owner.PLAYER, false));

                // left/right pellets rotated by ±SPREAD_DEG
                double[] left = rotate(vX, vY, +SPREAD_DEG);
                double[] right = rotate(vX, vY, -SPREAD_DEG);

                spreadList.add(new SpreadBullet(bulletX, bulletY, left[0], left[1], SpreadBullet.Owner.PLAYER, false));
                spreadList.add(new SpreadBullet(bulletX, bulletY, right[0], right[1], SpreadBullet.Owner.PLAYER, false));
            } else {
                // no spread list available: spawn normal Bullets with rotated velocities
                GameLogger.trace("Player shot spread (fallback)"); // NEW: Log shot
                bulletList.add(new Bullet(bulletX, bulletY, vX, vY, Bullet.Owner.PLAYER));
                double[] left = rotate(vX, vY, +SPREAD_DEG);
                double[] right = rotate(vX, vY, -SPREAD_DEG);
                bulletList.add(new Bullet(bulletX, bulletY, left[0], left[1], Bullet.Owner.PLAYER));
                bulletList.add(new Bullet(bulletX, bulletY, right[0], right[1], Bullet.Owner.PLAYER));
            }
        }
    }

    // ==================== ANIMATION ====================
    private void updateAnimationState() {
        String facing = (facingDirection == Direction.RIGHT) ? "_right" : "_left";
        String action;

        // NEW: Handle DASHING animation
        if (currentState == PlayerState.DASHING) action = "jump";
        else if (currentState == PlayerState.PRONE) action = "prone";
        else if (currentState == PlayerState.JUMPING || currentState == PlayerState.FALLING) action = "jump";
        else if (isShooting) {
            String aim = switch (aimState) { case UP -> "_up"; case DOWN -> "_down"; default -> ""; };
            action = (currentState == PlayerState.RUNNING)
                    ? (aim.isEmpty() ? "run_shoot" : "run_shoot" + aim)
                    : (aim.isEmpty() ? "stand_shoot" : "stand_shoot" + aim);
        } else {
            String aim = switch (aimState) { case UP -> "_up"; case DOWN -> "_down"; default -> ""; };
            action = (currentState == PlayerState.RUNNING)
                    ? (aim.isEmpty() ? "run" : "stand_shoot" + aim)
                    : (aim.isEmpty() ? "stand" : "stand_shoot" + aim);
        }
        animation.play(action + facing);
    }

    // ==================== RENDER ====================
    public void render(GraphicsContext gc) {
        // (Optional) Flicker while invincible – keep simple: draw as normal.
        SpriteAnimation anim = animation.getActiveAnimation();
        Rectangle2D frame = anim.getCurrentFrame();
        double w = frame.getWidth(), h = frame.getHeight();
        if (facingDirection == Direction.LEFT)
            gc.drawImage(anim.getSpriteSheet(), frame.getMinX(), frame.getMinY(), w, h, x + w, y, -w, h);
        else
            gc.drawImage(anim.getSpriteSheet(), frame.getMinX(), frame.getMinY(), w, h, x, y, w, h);
    }

    // ==================== NEW: INVINCIBILITY / DEATH API ====================
    public void grantIFrames(long durationNs, long now) { invincibleUntilNs = Math.max(invincibleUntilNs, now + durationNs); } // NEW

    // NEW: Modified to include dashing
    public boolean isInvincible(long now) {
        return godMode || now < invincibleUntilNs || currentState == PlayerState.DASHING;
    }

    public void setGodMode(boolean on) { godMode = on; } // NEW
    public boolean isGodMode() { return godMode; } // NEW

    public void takeHit(long now) { // NEW
        if (isInvincible(now)) return;
        lives--;
        GameLogger.warning("Player hit! Lives left: " + lives); // This log is already perfect
        if (lives > 0) {
            // brief i-frames on hit so you don't get melted
            grantIFrames(900_000_000L, now); // 0.9s
        }
    }

    @Deprecated
    public void takeHit() { // keep compatibility if anything still calls it
        takeHit(System.nanoTime());
    }

    public boolean isDead() { return lives <= 0; } // NEW
    public Rectangle2D getBounds() { return new Rectangle2D(x, y, COLLISION_WIDTH, FEET_OFFSET_Y); } // NEW

    public void resetForRespawn(double spawnX, double spawnY, long now) { // NEW (if you choose to respawn)
        this.x = spawnX;
        this.y = spawnY;
        this.velX = 0;
        this.velY = 0;
        this.currentState = PlayerState.FALLING;
        grantIFrames(STAGE_START_IFRAMES_NS, now);
    }

    public void toggleSpreadShot() {
        spreadShotEnabled = !spreadShotEnabled;
        GameLogger.info("Spread-shot " + (spreadShotEnabled ? "ENABLED" : "disabled")); // This log is perfect
    }

    // ==================== GETTERS / SETTERS ====================

    /**
     * NEW: Helper method for unit testing.
     * Allows tests to manually set the player's state.
     */
    public void setCurrentState(PlayerState newState) {
        this.currentState = newState;
    }

    public void setShooting(boolean s) { isShooting = s; }
    public void setVelX(double v) { velX = v; }
    public void setVelY(double v) { velY = v; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }

    public boolean isShooting() { return isShooting; }
    public boolean isLookingDown() { return lookingDown; }
    public boolean isDroppingThrough() { return droppingThrough; }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getVelX() { return velX; }
    public double getVelY() { return velY; }
    public int getLives() { return lives; }

    // NEW: Allow GameController to set lives
    public void setLives(int newLives) {
        this.lives = newLives;
    }
    // --- END NEW ---

    public PlayerState getCurrentState() { return currentState; }
    public Direction getFacingDirection() { return facingDirection; }
    public AimState getAimState() { return aimState; }
    public PlayerAnimation getAnimation() { return animation; }

    public void dropReset() { droppingThrough = false; }
}

