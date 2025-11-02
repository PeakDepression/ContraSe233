package se223.contra.controller;

/**
 * Ultra-simple static scoreboard for quick rubric points.
 * Thread-safety is trivial here; the game loop is single-threaded.
 */
public final class ScoreBoard {
    private static int score = 0;
    private ScoreBoard() {}

    public static void reset() { score = 0; }
    public static void add(int delta) { score += delta; }
    public static int get() { return score; }

    public static int getScore() {
        return score;
    }
}
