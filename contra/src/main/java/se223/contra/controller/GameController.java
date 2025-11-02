package se223.contra.controller;

import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

import se223.contra.model.characters.Player;
import se223.contra.model.enemies.*; // Import all enemies
import se223.contra.model.effects.Bullet;
import se223.contra.model.effects.SpreadBullet;
import se223.contra.model.effects.Explosion;
import se223.contra.model.effects.BulletExplosion; // NEW import

import se223.contra.model.stage.*;
import se223.contra.model.utilities.GameLogger;
import se223.contra.view.GamePane;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;

public class GameController {

    // NEW: Renamed END to GAME_OVER and added WIN
    private enum GameState { START, PLAYING, POST_LEVEL, FADE_OUT, GAME_OVER, WIN }
    private GameState gameState = GameState.START;

    private final GamePane gamePane;
    private AnimationTimer gameLoop;
    private final InputHandler inputHandler;

    private Player player;
    private final ArrayList<Bullet> bullets = new ArrayList<>();
    private final ArrayList<SpreadBullet> spreadBullets = new ArrayList<>();
    private ArrayList<Minion> enemies = new ArrayList<>();
    private final ArrayList<Explosion> explosions = new ArrayList<>();
    // NEW: List for bullet impacts
    private final ArrayList<BulletExplosion> bulletExplosions = new ArrayList<>();

    // Boss pointers (one for each type)
    private DefenseWallBoss currentBoss = null;
    private JavaBoss javaBoss = null; // NEW: Pointer for Java Boss
    private FinalBoss finalBoss = null; // NEW: Pointer for Final Boss

    // NEW: Store player lives here to persist across levels
    private int playerLives = Player.STARTING_LIVES;

    // START_ON_STAGE = 4 for testing final boss
    private static final int START_ON_STAGE = 0;
    private static final int TOTAL_STAGES = 5; // Increased to 5

    // NEW: configurable stage-start i-frames
    private static final long STAGE_START_IFRAMES_NS = 2_000_000_000L;

    // NEW: For final countdown
    private String countdownText = "";
    private long fadeOutStartTime = 0;
    private static final long FADE_OUT_DURATION_NS = 1_000_000_000L; // 1 second fade

    // NEW: To pass the current time to input handlers
    private long lastFrameTime = 0;

    private Level createLevel(int idx) {
        return switch (idx) {
            case 0 -> new Stage1();
            case 1 -> new BossWallStage();
            case 2 -> new Stage2();
            case 3 -> new BossJavaStage();
            case 4 -> new Boss3Stage(); // NEW: Added stage 4
            default -> throw new IllegalStateException("Invalid stage index: " + idx);
        };
    }

    private int currentStageIndex = START_ON_STAGE;
    private Level currentLevel;

    public GameController() {
        this.gamePane = new GamePane();
        this.inputHandler = new InputHandler(this);
        loadLevel(currentStageIndex);
        setupGameLoop();
    }

    public void attachInput(Scene scene) {
        inputHandler.attach(scene);
    }

    // === Load stage and reset entities ===
    private void loadLevel(int index) {
        if (index < 0 || index >= TOTAL_STAGES)
            throw new IllegalStateException("Invalid stage index: " + index);

        // NEW: Persist lives across levels
        // If the player object exists, get its current lives before replacing it.

        // --- BUG FIX: Only persist lives if it's NOT a new game ---
        if (player != null && gameState != GameState.START) {
            playerLives = player.getLives();
        }
        // --- END BUG FIX ---

        currentLevel = createLevel(index);
        GameLogger.info("Loading level: " + currentLevel.getClass().getSimpleName());

        gamePane.setBackground(currentLevel.getBackground());

        // NEW: Create player with the current number of lives
        player = new Player(currentLevel.getPlayerSpawnX(), currentLevel.getPlayerSpawnY(), playerLives);
        enemies = currentLevel.getMinions();

        bullets.clear();
        spreadBullets.clear();
        explosions.clear();
        bulletExplosions.clear(); // NEW: Clear new list
        player.setVelX(0);
        player.setVelY(0);
        countdownText = ""; // Clear countdown

        // NEW: grant stage-start i-frames
        player.grantIFrames(STAGE_START_IFRAMES_NS, System.nanoTime());

        // --- NEW: Handle different boss types ---
        if (currentLevel instanceof BossWallStage wallBossStage) {
            currentBoss = wallBossStage.getBoss();
        } else {
            currentBoss = null;
        }

        // NEW: Added JavaBoss handler
        if (currentLevel instanceof BossJavaStage javaStage) {
            javaBoss = javaStage.getBoss();
        } else {
            javaBoss = null;
        }

        if (currentLevel instanceof Boss3Stage boss3Stage) {
            finalBoss = boss3Stage.getBoss();
        } else {
            finalBoss = null;
        }
        // --- END NEW ---
    }

    private void nextLevel() {
        if (currentStageIndex < TOTAL_STAGES - 1) {
            currentStageIndex++;
            loadLevel(currentStageIndex);
        } else {
            // This is now the "Mission Complete" state
            // MODIFIED: Set to WIN
            gameState = GameState.WIN;
            GameLogger.info("All stages complete!");
        }
    }

    private void setupGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // NEW: Store the current time
                lastFrameTime = now;

                switch (gameState) {
                    case START -> {
                        gamePane.renderStartScreen();
                        return;
                    }
                    case POST_LEVEL -> {
                        gamePane.renderPostLevelScreen();
                        return;
                    }
                    case FADE_OUT -> {
                        // Render one last frame of the game, but with a fade
                        renderGame(now);
                        double fadeAlpha = Math.min(1.0, (double) (now - fadeOutStartTime) / FADE_OUT_DURATION_NS);
                        gamePane.renderFade(fadeAlpha);
                        if (fadeAlpha >= 1.0) {
                            // After fading, go to the end screen
                            nextLevel(); // This will set gameState to WIN
                        }
                        return;
                    }
                    // MODIFIED: Replaced END with GAME_OVER and WIN
                    case GAME_OVER -> {
                        gamePane.renderDeathScreen(ScoreBoard.getScore());
                        return;
                    }
                    case WIN -> {
                        gamePane.renderWinScreen(ScoreBoard.getScore());
                        return;
                    }
                    case PLAYING -> {
                        // This is now just the "default" state
                        renderGame(now);
                    }
                }
            }
        };
    }

    /**
     * NEW: Extracted the main game loop logic into its own method
     * so it can be called by both PLAYING and FADE_OUT states.
     */
    private void renderGame(long now) {
        // === Check level completion ===
        long completionStatus = currentLevel.checkCompletion(player.getX(), enemies);

        // --- BUG FIX: This logic is now corrected ---
        // completionStatus will be -1 (not done) or a positive value (done)
        if (completionStatus != -1) {
            // Level is complete
            GameLogger.info("Level complete: " + currentLevel.getClass().getSimpleName());

            if (currentLevel instanceof Boss3Stage) {
                // Boss 3 is complete, start the fade
                if (gameState != GameState.FADE_OUT) { // Only trigger once
                    // NEW: Add +1 life for beating the boss
                    playerLives++;
                    player.setLives(playerLives); // Update player object
                    GameLogger.info("Final Boss defeated! Lives: " + playerLives);
                    // --- END NEW ---

                    GameLogger.info("Countdown finished, starting fade out...");
                    gameState = GameState.FADE_OUT;
                    fadeOutStartTime = now;
                }
                countdownText = ""; // Clear text

            } else if (currentLevel instanceof BossWallStage || currentLevel instanceof BossJavaStage) {
                // Other bosses go to post-level screen
                // NEW: Add +1 life for beating the boss
                if (gameState != GameState.POST_LEVEL) { // Only add life once
                    playerLives++;
                    player.setLives(playerLives); // Update player object
                    GameLogger.info("Boss defeated! Lives: " + playerLives);
                }
                // --- END NEW ---

                gameState = GameState.POST_LEVEL;
                return;
            } else {
                // Regular stages just go to next level
                nextLevel();
                return;
            }
        } else if (currentLevel instanceof Boss3Stage) {
            // Boss 3 is NOT complete, but we should check for the countdown text
            // This will run while the boss is dead but the timer is still ticking
            countdownText = ((Boss3Stage) currentLevel).getCountdownText(now);
        }
        // --- END BUG FIX ---


        // === Update entities ===
        player.update(now, currentLevel);

        // Continuous movement polling fix
        if (inputHandler.isKeyPressed(KeyCode.A) && !inputHandler.isKeyPressed(KeyCode.D)) {
            player.moveLeft();
        } else if (inputHandler.isKeyPressed(KeyCode.D) && !inputHandler.isKeyPressed(KeyCode.A)) {
            player.moveRight();
        } else {
            // NEW: Don't stop move if dashing
            if (player.getCurrentState() != Player.PlayerState.DASHING) {
                player.stopMove();
            }
        }

        // Iterate over a snapshot/copy of the list.
        // This prevents a ConcurrentModificationException if the boss
        // spawns a minion (adds to 'enemies') while we are looping.
        for (Minion m : new ArrayList<>(enemies)) {
            // Skip any minions that might have been killed and removed
            // in the *same frame* by other logic (though 'isAlive' is safer)
            if (m == null) continue;

            // Don't update dead minions, but FinalBoss/JavaBoss need to update in DYING state
            if (!m.isAlive() && !(m instanceof FinalBoss) && !(m instanceof JavaBoss)) { // MODIFIED
                continue;
            }

            // --- NEW: Use special update for bosses ---
            if (m instanceof FinalBoss fb) {
                fb.update(now, currentLevel, player, bullets, explosions);
            } else if (m instanceof JavaBoss jb) { // NEW
                jb.update(now, currentLevel, player, bullets, explosions);
            } else {
                // Regular minion update
                m.update(now, currentLevel, player, bullets);
            }
            // --- END NEW ---

            if (m instanceof FlyingMinion fm && fm.consumeExplosionRequest()) {
                // This is a minion death, use the large explosion
                explosions.add(new Explosion(fm.getDeathX(), fm.getDeathY(), now));
            }
        }

        // --- FIX: Check for death from Minion/Boss contact (e.g., Boulder) ---
        if (player.isDead()) {
            // MODIFIED: Set to GAME_OVER
            gameState = GameState.GAME_OVER;
            countdownText = ""; // Clear any countdown
            return;
        }
        // --- END FIX ---

        // --- LEGACY: Update BossWall (if it exists) ---
        if (currentBoss != null) {
            currentBoss.update(now, spreadBullets, bullets, explosions);
        }
        // --- END LEGACY ---

        if (player.isShooting()) player.shoot(bullets, spreadBullets, now);

        // === Normal bullets ===
        Iterator<Bullet> it = bullets.iterator();
        while (it.hasNext()) {
            Bullet b = it.next();
            b.update(now);

            // Off-screen cleanup
            if (b.getX() < 0 || b.getX() > GamePane.RENDER_WIDTH ||
                    b.getY() < 0 || b.getY() > GamePane.RENDER_HEIGHT) {
                it.remove();
                continue;
            }

            // Player bullets → enemies
            if (b.getOwner() == Bullet.Owner.PLAYER) {
                boolean consumed = false;

                // Check all minions (including FinalBoss, Droplets, etc.)
                for (Minion m : enemies) {
                    if (m.isAlive() && b.getBounds().intersects(m.getBounds())) {
                        m.takeHit();
                        // ScoreBoard.add(1); // REMOVED: Score is now handled by the minion's takeHit()
                        // NEW: Use BulletExplosion
                        bulletExplosions.add(new BulletExplosion(
                                b.getX(), b.getY(), // Explode at bullet
                                now
                        ));
                        it.remove();
                        consumed = true;
                        break;
                    }
                }
                if (consumed) continue;

                // --- BUG FIX: REMOVED bad hit detection for DefenseWallBoss ---
                // The boss's own update() method will handle this logic.
                // --- END BUG FIX ---
            }

            // Enemy bullets → player
            if (b.getOwner() == Bullet.Owner.ENEMY) {
                if (b.getBounds().intersects(player.getBounds())) {
                    it.remove();
                    // NEW: Use BulletExplosion
                    bulletExplosions.add(new BulletExplosion(b.getX(), b.getY(), now));
                    player.takeHit(now);
                    if (player.isDead()) {
                        // MODIFIED: Set to GAME_OVER
                        gameState = GameState.GAME_OVER;
                        countdownText = ""; // Clear any countdown
                        return;
                    }
                }
            }
        }

        // === Spread bullets ===
        Iterator<SpreadBullet> sit = spreadBullets.iterator();
        while (sit.hasNext()) {
            SpreadBullet s = sit.next();
            if (!s.isActive()) {
                sit.remove();
                continue;
            }

            s.update(now);

            boolean pelletConsumed = false;

            // Hit other enemies
            for (Minion m : enemies) {
                if (m.isAlive() && s.getBounds().intersects(m.getBounds())) {
                    m.takeHit();
                    s.explode();
                    // NEW: Use BulletExplosion
                    bulletExplosions.add(new BulletExplosion(s.getX(), s.getY(), now));
                    // ScoreBoard.add(1); // REMOVED: Score is now handled by the minion's takeHit()
                    pelletConsumed = true;
                    break;
                }
            }

            if (pelletConsumed) {
                // spread pellet turned inactive in explode(); remove next iteration
                if (!s.isActive()) sit.remove();
                continue;
            }

            // --- BUG FIX: REMOVED bad hit detection for DefenseWallBoss ---
            // The boss's own update() method will handle this logic.
            // --- END BUG FIX ---


            // Simple tile collision check: sample the tile under pellet centre
            // --- BUG FIX: Added check for PLAYER owner ---
            if (s.getOwner() == SpreadBullet.Owner.PLAYER) {
                int TILE = currentLevel.getTileSize();
                int[][] map = currentLevel.getCollisionMap();
                int tileRow = (int) Math.floor((s.getY()) / TILE);
                int tileCol = (int) Math.floor((s.getX()) / TILE);
                if (tileRow >= 0 && tileRow < map.length && tileCol >= 0 && tileCol < map[0].length) {
                    int tile = map[tileRow][tileCol];
                    if (tile != 0) {
                        // hit any non-zero tile -> explode
                        s.explode();
                        // NEW: Use BulletExplosion
                        bulletExplosions.add(new BulletExplosion(s.getX(), s.getY(), now));
                    }
                }
            }
            // --- END BUG FIX ---

            // Off-screen -> explode/cleanup
            if (s.isActive() && (s.getX() < 0 || s.getX() > GamePane.RENDER_WIDTH ||
                    s.getY() < 0 || s.getY() > GamePane.RENDER_HEIGHT)) {
                s.explode();
                // NEW: Use BulletExplosion
                bulletExplosions.add(new BulletExplosion(s.getX(), s.getY(), now));
            }

            if (!s.isActive()) sit.remove();
        }

        // === Explosions ===
        explosions.removeIf(ex -> !ex.isAlive(now));
        // NEW: Clean up bullet explosions
        bulletExplosions.removeIf(ex -> !ex.isAlive(now));

        // === Render ===
        final String stageLabel = currentLevel.getClass().getSimpleName();
        // MODIFIED: Pass player.getLives() to render
        gamePane.render(
                player,
                bullets,
                enemies, // This list now contains the boss
                spreadBullets,
                explosions,
                bulletExplosions, // NEW: Pass new list
                stageLabel,
                currentBoss,  // Pass legacy boss (null for Boss3)
                finalBoss,    // Pass final boss (non-null for Boss3)
                currentLevel.getBackgroundSx(),
                currentLevel.getBackgroundSy(),
                now,
                player.getLives(), // NEW: Pass the player's lives
                countdownText // NEW: Pass countdown text
        );
    }

    public void startGameLoop() {
        gameLoop.start();
    }

    // === Input Handling ===
    public void handleKeyPressed(KeyCode code) {
        // MODIFIED: Change switch to use colons for compatibility
        switch (code) {
            case A:
                if(gameState == GameState.PLAYING) player.moveLeft();
                break;
            case D:
                if(gameState == GameState.PLAYING) player.moveRight();
                break;
            case W:
                if(gameState == GameState.PLAYING) player.lookUp(true);
                break;
            case S:
                if(gameState == GameState.PLAYING) player.lookDown(true);
                break;
            case SPACE:
                if(gameState == GameState.PLAYING) {
                    if (player.isLookingDown()) {
                        player.dropDown(System.nanoTime());
                    } else {
                        player.jump();
                    }
                }
                break;
            case CONTROL:
                if(gameState == GameState.PLAYING) player.prone();
                break;
            case J:
                if(gameState == GameState.PLAYING) player.setShooting(true);
                break;
            case K:
                if(gameState == GameState.PLAYING) player.toggleSpreadShot();
                break;

            // NEW: Dash key
            case L:
                if(gameState == GameState.PLAYING) player.dash(lastFrameTime);
                break;

            // God mode for testing
            case F1:
                if(gameState == GameState.PLAYING) {
                    player.setGodMode(!player.isGodMode());
                    GameLogger.info("God mode: " + (player.isGodMode() ? "ON" : "OFF"));
                }
                break;

            case ENTER:
                switch (gameState) {
                    case START:
                        currentStageIndex = START_ON_STAGE; // Use the test stage
                        loadLevel(currentStageIndex);
                        gameState = GameState.PLAYING;
                        // startGameLoop() is already running, just change state
                        break;
                    case POST_LEVEL:
                        if (currentStageIndex >= TOTAL_STAGES - 1) {
                            // This should now be handled by FADE_OUT
                            // MODIFIED: Set to WIN
                            gameState = GameState.WIN;
                        } else {
                            nextLevel();
                            gameState = GameState.PLAYING;
                        }
                        break;
                    case FADE_OUT:
                        // Do nothing, wait for fade to finish
                        break;
                    // --- BUG FIX: This is the fix ---
                    case GAME_OVER:
                    case WIN:
                        ScoreBoard.reset();
                        // NEW: Reset lives on new game
                        playerLives = Player.STARTING_LIVES;
                        currentStageIndex = 0;
                        // MODIFIED: DO NOT call loadLevel here.
                        // We must set the state to START and wait for the
                        // user to press ENTER again.
                        gameState = GameState.START;
                        break;
                    // --- END BUG FIX ---
                    default:
                        break; // Added to handle all cases
                }
                break; // Added break

            case BACK_SPACE:
                if (gameState == GameState.POST_LEVEL) {
                    GameLogger.info("Restarting current level...");
                    loadLevel(currentStageIndex);
                    gameState = GameState.PLAYING;
                }
                break;

            default:
                break;
        }
    }

    public void handleKeyReleased(KeyCode code) {
        // Only handle key releases if we are in the playing state
        if (gameState != GameState.PLAYING) {
            return;
        }

        switch (code) {
            case A, D -> player.stopMove();
            case W -> player.lookUp(false);
            case S -> player.lookDown(false);
            case CONTROL -> player.standUp();
            case J -> player.setShooting(false);
            default -> {}
        }
    }

    public GamePane getGamePane() {
        return gamePane;
    }
}

