package se223.contra.model.utilities;

import javafx.scene.image.Image;

import java.io.InputStream;

/**
 * Centralised asset loader with clearer errors + a couple of sanity checks.
 * Paths assume you've packed the PNGs in /resources under the same structure.
 */
public class AssetManager {

    public static Image stage1Background;
    public static Image stage2Background;

    public static Image playerSprites;
    public static Image bossDefenseWall;
    public static Image bossJava;
    public static Image finalBossSprite; // NEW
    public static Image finalMinionSprite; // NEW

    public static Image defaultBulletSheet; // "Effects - Projectiles.png"
    public static Image spreadBulletSheet;  // "Effects - Bullet.png"

    public static Image minionSpriteSheet;
    public static Image enemiesObstaclesSheet;
    public static Image mobSpriteSheet;
    public static Image billLanceSheet;

    // ---- resource paths (adjust here if you move things) ----
    private static final String PATH_BG_STAGE1   = "/se223/contra/stage/NES - Contra - Stages - Stage 1.png";
    private static final String PATH_BG_STAGE2   = "/se223/contra/stage/NES - Contra - Stages - Stage 2.png";
    private static final String PATH_BOSS_WALL   = "/se223/contra/Boss/NES - Contra - Enemies & Bosses - Defense Wall.png";
    public static  final String PATH_BOSS_JAVA   = "/se223/contra/Boss/NES - Contra - Enemies & Bosses - Java.png";

    // NEW PATHS (Assuming you put the files in these folders in your resources)
    private static final String PATH_BOSS_FINAL  = "/se223/contra/Boss/NES - Contra - Enemies & Bosses - Custom Boss.png";
    private static final String PATH_MINION_FINAL = "/se223/contra/enemy/NEW - Contra - Enemies & Bosses - Final Minion.png";

    private static final String PATH_PLAYER_BILL = "/se223/contra/character/NES - Contra - Playable Characters - Bill.png";
    private static final String PATH_PROJ_SHEET  = "/se223/contra/character/NES - Contra - Effects - Projectiles.png";
    private static final String PATH_BULLET_SHEET= "/se223/contra/character/NES - Contra - Effects - Bullet.png";
    // note: your repo uses "enemy" (singular). keep exactly as your resources folder uses:
    private static final String PATH_MINION      = "/se223/contra/enemy/NES - Contra - Enemies & Bosses - Minion.png";
    private static final String PATH_ENEMY_OBS   = "/se223/contra/enemy/NES - Contra - Enemies & Bosses - Enemies & Obstacles.png";
    private static final String PATH_MOB         = "/se223/contra/enemy/NES - Contra - Enemies & Bosses - Mob.png";
    private static final String PATH_BILL_LANCE  = "/se223/contra/character/NES - Contra - Playable Characters - Bill & Lance.png";


    // MODIFIED: Added "throws AssetLoadException"
    public static void loadAssets() throws AssetLoadException {
        try {
            stage1Background   = loadImageOrDie(PATH_BG_STAGE1,   "Stage 1 background");
            stage2Background   = loadImageOrDie(PATH_BG_STAGE2,   "Stage 2 background");
            bossDefenseWall    = loadImageOrDie(PATH_BOSS_WALL,   "Defense Wall (boss) sheet");
            bossJava           = loadImageOrDie(PATH_BOSS_JAVA,   "Java (boss) sheet");

            // NEWLY ADDED
            finalBossSprite    = loadImageOrDie(PATH_BOSS_FINAL,  "Final Boss sprite");
            finalMinionSprite  = loadImageOrDie(PATH_MINION_FINAL,"Final Minion (droplet) sprite");

            playerSprites      = loadImageOrDie(PATH_PLAYER_BILL, "Player (Bill) sprites");
            defaultBulletSheet = loadImageOrDie(PATH_PROJ_SHEET,  "Projectiles sheet");
            spreadBulletSheet  = loadImageOrDie(PATH_BULLET_SHEET,"Single bullet sheet");
            minionSpriteSheet  = loadImageOrDie(PATH_MINION,      "Minion sprite sheet");
            mobSpriteSheet     = loadImageOrDie(PATH_MOB,         "Mob Sprite Sheet");
            enemiesObstaclesSheet = loadImageOrDie(PATH_ENEMY_OBS, "Enemies & Obstacles sheet");
            billLanceSheet     = loadImageOrDie(PATH_BILL_LANCE, "Bill & Lance sheet");


            System.out.println("[ASSETS] All images loaded successfully.");

        } catch (Exception e) {
            // MODIFIED: Wrap the generic exception in our new custom exception
            System.err.println("[ASSETS] Fatal error loading images: " + e.getMessage());
            e.printStackTrace();
            // This will be caught by the Launcher
            throw new AssetLoadException("A fatal error occurred while loading game assets.", e);
        }
    }

    // MODIFIED: Added "throws AssetLoadException"
    private static Image loadImageOrDie(String path, String label) throws AssetLoadException {
        InputStream is = AssetManager.class.getResourceAsStream(path);
        if (is == null) {
            // MODIFIED: Throw our custom exception
            throw new AssetLoadException(label + " not found on classpath at: " + path +
                    "\nCheck: resource exists, path spelling, and that it's included in the JAR.");
        }
        Image img = new Image(is);
        if (img.isError() || img.getWidth() <= 0 || img.getHeight() <= 0) {
            // MODIFIED: Throw our custom exception
            throw new AssetLoadException(label + " failed to load (path: " + path + ")");
        }
        return img;
    }
}