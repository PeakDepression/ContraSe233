package se223.contra.model.enemies;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import se223.contra.model.effects.Bullet;
import se223.contra.model.effects.SpreadBullet;
import se223.contra.model.effects.Explosion;
import se223.contra.model.stage.BossWallStage;
import se223.contra.model.utilities.AssetManager;
import se223.contra.model.utilities.SpriteAnimation;
import se223.contra.controller.ScoreBoard; // NEW
import se223.contra.model.utilities.GameLogger; // NEW

import java.util.ArrayList;
import java.util.List;

public class DefenseWallBoss {

    private static final Image SHEET = AssetManager.bossDefenseWall;

    private static final Rectangle2D WALL_BASE    = new Rectangle2D(0,   0,   112, 160);
    private static final Rectangle2D CORE_BROKEN  = new Rectangle2D(113, 96,  110,  64);

    // --- core break animation state (do NOT tweak your timings/coords) ---
    private boolean coreBreakAnimActive = false;
    private int coreBreakPhase = 0;                         // 0..4 (how many quadrants revealed)
    private long coreBreakStartNs = 0L;
    private static final long CORE_BREAK_PHASE_NS = 120_000_000L; // ~0.12s per quadrant

    private static final Rectangle2D[] TURRET_ALIVE_FR = new Rectangle2D[] {
            new Rectangle2D(113, 63, 24, 10),
    };

    private static final Rectangle2D[] TURRET_ALIVE_BK = new Rectangle2D[] {
            new Rectangle2D(137, 63, 24, 10)
    };

    private static final Rectangle2D TURRET_BROKEN_FR = new Rectangle2D(113, 85, 24, 10);
    private static final Rectangle2D TURRET_BROKEN_BK = new Rectangle2D(137, 85, 24, 10);

    private static final double ORIGIN_X = 144;
    private static final double ORIGIN_Y = 40;
    private static final double CORE_X = ORIGIN_X + 8;
    private static final double CORE_Y = ORIGIN_Y + 113;
    private static final double REAR_TURRET_X = ORIGIN_X + 24;
    private static final double REAR_TURRET_Y = ORIGIN_Y + 80;
    private static final double FRONT_TURRET_X = ORIGIN_X + 0;
    private static final double FRONT_TURRET_Y = ORIGIN_Y + 80;

    private final SpriteAnimation rearTurretAnim  = new SpriteAnimation(SHEET, TURRET_ALIVE_BK, 6);
    private final SpriteAnimation frontTurretAnim = new SpriteAnimation(SHEET, TURRET_ALIVE_FR, 6);
    private boolean rearTurretAlive  = true;
    private boolean frontTurretAlive = true;
    private int rearTurretHp  = 10;
    private int frontTurretHp = 10;

    // NEW: Scoring flags
    private boolean rearTurretScored = false;
    private boolean frontTurretScored = false;
    private boolean coreScored = false;

    private enum CoreState { CLOSED, OPEN, BROKEN }
    private CoreState coreState = CoreState.CLOSED;
    private int coreHp = 20;
    private boolean defeated = false;

    private long lastShotNsRear  = 0L;
    private long lastShotNsFront = 0L;
    private static final long SHOT_COOLDOWN_NS = 1_200_000_000L;

    private final BossWallStage parentStage;

    // --- delayed explosions after core break (staggered pops) ---
    private static final long CORE_EXP_STEP_NS = 90_000_000L; // ~0.09s between pops
    private static final class ScheduledExplosion {
        final double x, y; final long atNs;
        ScheduledExplosion(double x, double y, long atNs) { this.x = x; this.y = y; this.atNs = atNs; }
    }
    private final List<ScheduledExplosion> pendingExplosions = new ArrayList<>();

    public DefenseWallBoss(BossWallStage stage) {
        this.parentStage = stage;
    }

    public void update(long now,
                       ArrayList<SpreadBullet> enemyBullets,
                       ArrayList<Bullet> playerBullets,
                       ArrayList<Explosion> explosions) {

        if (rearTurretAlive)  rearTurretAnim.update(now);
        if (frontTurretAlive) frontTurretAnim.update(now);

        // advance core-break phased reveal every frame (NOT inside bullet loop)
        if (coreState == CoreState.BROKEN && coreBreakAnimActive) {
            long elapsed = now - coreBreakStartNs;
            int phase = (int) (elapsed / CORE_BREAK_PHASE_NS) + 1; // 1..4
            if (phase > 4) {
                phase = 4;
                coreBreakAnimActive = false;
            }
            coreBreakPhase = phase;
        }

        // emit any due delayed explosions
        if (!pendingExplosions.isEmpty()) {
            for (int i = pendingExplosions.size() - 1; i >= 0; i--) {
                ScheduledExplosion s = pendingExplosions.get(i);
                if (now >= s.atNs) {
                    explosions.add(explosionAt(s.x, s.y, now));
                    pendingExplosions.remove(i);
                }
            }
        }

        if (!rearTurretAlive && !frontTurretAlive && coreState == CoreState.CLOSED) {
            coreState = CoreState.OPEN;
        }

        if (rearTurretAlive && now - lastShotNsRear > SHOT_COOLDOWN_NS) {
            fireArc(enemyBullets, REAR_TURRET_X + 8, REAR_TURRET_Y + 10);
            lastShotNsRear = now;
        }
        if (frontTurretAlive && now - lastShotNsFront > SHOT_COOLDOWN_NS) {
            fireArc(enemyBullets, FRONT_TURRET_X + 8, FRONT_TURRET_Y + 10);
            lastShotNsFront = now;
        }

        // === Spread-bullet collisions (e.g. player-fired pellets passed in as first param) ===
        if (enemyBullets != null) {
            for (int i = enemyBullets.size() - 1; i >= 0; i--) {
                SpreadBullet s = enemyBullets.get(i);
                if (!s.isActive()) {
                    enemyBullets.remove(i);
                    continue;
                }

                // only consider player-owned spread pellets here
                if (s.getOwner() != SpreadBullet.Owner.PLAYER) continue;

                boolean consumed = false;

                if (rearTurretAlive && s.getBounds().intersects(getRearTurretBounds())) {
                    // use pellet damage; round up to ensure at least 1 hp per pellet if damage < 1
                    int dmg = (int) Math.ceil(s.getDamage());
                    rearTurretHp -= dmg;
                    s.explode();
                    enemyBullets.remove(i);
                    explosions.add(explosionAt(REAR_TURRET_X + 8, REAR_TURRET_Y + 8, now));
                    if (rearTurretHp <= 0) {
                        rearTurretAlive = false;
                        // NEW: Add score
                        if (!rearTurretScored) {
                            ScoreBoard.add(500);
                            GameLogger.info("Rear turret destroyed! Score added: 500");
                            rearTurretScored = true;
                        }
                    }
                    consumed = true;
                }

                if (!consumed && frontTurretAlive && s.getBounds().intersects(getFrontTurretBounds())) {
                    int dmg = (int) Math.ceil(s.getDamage());
                    frontTurretHp -= dmg;
                    s.explode();
                    enemyBullets.remove(i);
                    explosions.add(explosionAt(FRONT_TURRET_X + 8, FRONT_TURRET_Y + 8, now));
                    if (frontTurretHp <= 0) {
                        frontTurretAlive = false;
                        // NEW: Add score
                        if (!frontTurretScored) {
                            ScoreBoard.add(500);
                            GameLogger.info("Front turret destroyed! Score added: 500");
                            frontTurretScored = true;
                        }
                    }
                    consumed = true;
                }

                if (!consumed && coreState == CoreState.OPEN && s.getBounds().intersects(getCoreBounds())) {
                    int dmg = (int) Math.ceil(s.getDamage());
                    coreHp -= dmg;
                    s.explode();
                    enemyBullets.remove(i);
                    explosions.add(explosionAt(CORE_X + 16, CORE_Y + 16, now));
                    if (coreHp <= 0) {
                        coreState = CoreState.BROKEN;
                        defeated = true;

                        // NEW: Add score
                        if (!coreScored) {
                            ScoreBoard.add(1000);
                            GameLogger.info("DefenseWall core destroyed! Score added: 1000");
                            coreScored = true;
                        }

                        // start phased "broken core emerges" animation
                        coreBreakAnimActive = true;
                        coreBreakPhase = 0;
                        coreBreakStartNs = now;

                        // schedule 4 explosions in a square (staggered)
                        final double cx = CORE_X + 16;
                        final double cy = CORE_Y + 16;
                        final double off = 10;
                        long t0 = now;
                        pendingExplosions.add(new ScheduledExplosion(cx - off, cy - off, t0 + 0 * CORE_EXP_STEP_NS)); // TL
                        pendingExplosions.add(new ScheduledExplosion(cx + off, cy - off, t0 + 1 * CORE_EXP_STEP_NS)); // TR
                        pendingExplosions.add(new ScheduledExplosion(cx - off, cy + off, t0 + 2 * CORE_EXP_STEP_NS)); // BL
                        pendingExplosions.add(new ScheduledExplosion(cx + off, cy + off, t0 + 3 * CORE_EXP_STEP_NS)); // BR

                        if (parentStage != null) parentStage.setGateOpen(true);
                    }
                }
            }
        }

        // Player bullet collisions
        if (playerBullets != null) {
            for (int i = playerBullets.size() - 1; i >= 0; i--) {
                Bullet b = playerBullets.get(i);
                if (b.getOwner() != Bullet.Owner.PLAYER) continue;

                boolean consumed = false;

                if (rearTurretAlive && b.getBounds().intersects(getRearTurretBounds())) {
                    rearTurretHp--;
                    playerBullets.remove(i);
                    explosions.add(explosionAt(REAR_TURRET_X + 8, REAR_TURRET_Y + 8, System.nanoTime()));
                    if (rearTurretHp <= 0) {
                        rearTurretAlive = false;
                        // NEW: Add score
                        if (!rearTurretScored) {
                            ScoreBoard.add(500);
                            GameLogger.info("Rear turret destroyed! Score added: 500");
                            rearTurretScored = true;
                        }
                    }
                    consumed = true;
                }
                if (!consumed && frontTurretAlive && b.getBounds().intersects(getFrontTurretBounds())) {
                    frontTurretHp--;
                    playerBullets.remove(i);
                    explosions.add(explosionAt(FRONT_TURRET_X + 8, FRONT_TURRET_Y + 8, System.nanoTime()));
                    if (frontTurretHp <= 0) {
                        frontTurretAlive = false;
                        // NEW: Add score
                        if (!frontTurretScored) {
                            ScoreBoard.add(500);
                            GameLogger.info("Front turret destroyed! Score added: 500");
                            frontTurretScored = true;
                        }
                    }
                    consumed = true;
                }
                if (!consumed && coreState == CoreState.OPEN && b.getBounds().intersects(getCoreBounds())) {
                    coreHp--;
                    playerBullets.remove(i);
                    explosions.add(explosionAt(CORE_X + 16, CORE_Y + 16, System.nanoTime()));
                    if (coreHp <= 0) {
                        coreState = CoreState.BROKEN;
                        defeated = true;

                        // NEW: Add score
                        if (!coreScored) {
                            ScoreBoard.add(1000);
                            GameLogger.info("DefenseWall core destroyed! Score added: 1000");
                            coreScored = true;
                        }

                        // start phased "broken core emerges" animation
                        coreBreakAnimActive = true;
                        coreBreakPhase = 0;
                        coreBreakStartNs = now;

                        // schedule 4 explosions in a square (staggered)
                        final double cx = CORE_X + 16;
                        final double cy = CORE_Y + 16;
                        final double off = 10;
                        long t0 = now;
                        pendingExplosions.add(new ScheduledExplosion(cx - off, cy - off, t0 + 0 * CORE_EXP_STEP_NS)); // TL
                        pendingExplosions.add(new ScheduledExplosion(cx + off, cy - off, t0 + 1 * CORE_EXP_STEP_NS)); // TR
                        pendingExplosions.add(new ScheduledExplosion(cx - off, cy + off, t0 + 2 * CORE_EXP_STEP_NS)); // BL
                        pendingExplosions.add(new ScheduledExplosion(cx + off, cy + off, t0 + 3 * CORE_EXP_STEP_NS)); // BR

                        if (parentStage != null) parentStage.setGateOpen(true);
                    }
                }
            }
        }
    }


    private void fireArc(ArrayList<SpreadBullet> out, double sx, double sy) {
        double vx = -1.4;
        double vy = -0.6;
        out.add(new SpreadBullet(sx - 6, sy - 12, vx, vy, SpreadBullet.Owner.ENEMY, true));
    }

    public void render(GraphicsContext gc, long now) {
        // wall
        gc.drawImage(SHEET,
                WALL_BASE.getMinX(), WALL_BASE.getMinY(), WALL_BASE.getWidth(), WALL_BASE.getHeight(),
                ORIGIN_X, ORIGIN_Y, WALL_BASE.getWidth(), WALL_BASE.getHeight());

        // turrets
        drawRearTurret(gc, rearTurretAlive, rearTurretAnim, REAR_TURRET_X, REAR_TURRET_Y);
        drawFrontTurret(gc, frontTurretAlive, frontTurretAnim, FRONT_TURRET_X, FRONT_TURRET_Y);

        // core (phased reveal once broken)
        if (coreState == CoreState.BROKEN) {
            drawCoreBrokenPhased(gc, coreBreakPhase);
        }
    }

    // FRONT turret drawer
    private void drawFrontTurret(GraphicsContext gc, boolean alive, SpriteAnimation anim, double x, double y) {
        Rectangle2D f = alive ? anim.getCurrentFrame() : TURRET_BROKEN_FR;
        gc.drawImage(SHEET, f.getMinX(), f.getMinY(), f.getWidth(), f.getHeight(),
                x, y, f.getWidth(), f.getHeight());
    }

    // REAR turret drawer
    private void drawRearTurret(GraphicsContext gc, boolean alive, SpriteAnimation anim, double x, double y) {
        Rectangle2D f = alive ? anim.getCurrentFrame() : TURRET_BROKEN_BK;
        gc.drawImage(SHEET, f.getMinX(), f.getMinY(), f.getWidth(), f.getHeight(),
                x, y, f.getWidth(), f.getHeight());
    }

    // === Bounds & Helpers ===
    public Rectangle2D getRearTurretBounds()  { return new Rectangle2D(REAR_TURRET_X,  REAR_TURRET_Y,  16, 16); }
    public Rectangle2D getFrontTurretBounds() { return new Rectangle2D(FRONT_TURRET_X, FRONT_TURRET_Y, 16, 16); }
    public Rectangle2D getCoreBounds()        { return new Rectangle2D(CORE_X + 6, CORE_Y + 6, 20, 20); }

    public boolean isDefeated() { return defeated; }

    private Explosion explosionAt(double cx, double cy, long now) {
        return new Explosion(cx, cy, now);
    }

    // Draws the broken core in 4 quadrants, revealed per phase.
    private void drawCoreBrokenPhased(GraphicsContext gc, int phase) {
        Rectangle2D src = CORE_BROKEN;

        final double dx = CORE_X - 6;
        final double dy = CORE_Y - 17;

        final double sw = src.getWidth();
        final double sh = src.getHeight();
        final double shw = Math.floor(sw / 2.0); // 55
        final double shh = Math.floor(sh / 2.0); // 32

        java.util.function.BiConsumer<Integer, Integer> blitQuad = (qx, qy) -> {
            double sx = src.getMinX() + qx * shw;
            double sy = src.getMinY() + qy * shh;
            double dw = shw, dh = shh;
            double tx = dx + qx * shw;
            double ty = dy + qy * shh;
            gc.drawImage(SHEET, sx, sy, dw, dh, tx, ty, dw, dh);
        };

        if (phase >= 1) blitQuad.accept(0, 0); // TL
        if (phase >= 2) blitQuad.accept(1, 0); // TR
        if (phase >= 3) blitQuad.accept(0, 1); // BL
        if (phase >= 4) blitQuad.accept(1, 1); // BR
    }
}