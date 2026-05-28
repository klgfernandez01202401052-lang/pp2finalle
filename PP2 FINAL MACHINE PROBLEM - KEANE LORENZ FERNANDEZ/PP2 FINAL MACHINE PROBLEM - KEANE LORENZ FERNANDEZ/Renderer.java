package com.spaceshooter.ui;

import com.spaceshooter.entities.*;
import com.spaceshooter.managers.ScoreManager;
import com.spaceshooter.managers.LevelManager;
import com.spaceshooter.util.Constants;

import java.util.List;

/**
 * Handles all rendering to the console using a 2D char buffer.
 * Demonstrates the Single Responsibility Principle and separation of concerns.
 */
public class Renderer {
    private final char[][] buffer;
    private final int width;
    private final int height;

    // ANSI color codes
    private static final String RESET   = "\u001B[0m";
    private static final String RED     = "\u001B[31m";
    private static final String GREEN   = "\u001B[32m";
    private static final String YELLOW  = "\u001B[33m";
    private static final String CYAN    = "\u001B[36m";
    private static final String MAGENTA = "\u001B[35m";
    private static final String WHITE   = "\u001B[37m";
    private static final String BOLD    = "\u001B[1m";
    private static final String CLEAR   = "\u001B[H\u001B[2J";

    public Renderer() {
        this.width  = Constants.BOARD_WIDTH;
        this.height = Constants.BOARD_HEIGHT;
        this.buffer = new char[height][width];
    }

    /**
     * Render the main game screen.
     */
    public void render(
            Player player,
            List<Enemy> enemies,
            List<Bullet> bullets,
            List<PowerUp> powerUps,
            ScoreManager scoreManager,
            LevelManager levelManager,
            List<String> eventLog,
            BossEnemy boss) {

        clearBuffer();

        // Draw border
        drawBorder();

        // Draw entities
        for (PowerUp pu : powerUps) {
            if (pu.isAlive()) drawAt(pu.getX(), pu.getY(), pu.getSymbol());
        }
        for (Bullet b : bullets) {
            if (b.isAlive()) drawAt(b.getX(), b.getY(), b.getSymbol());
        }
        for (Enemy e : enemies) {
            if (e.isAlive()) drawAt(e.getX(), e.getY(), e.getSymbol());
        }
        if (player.isAlive()) {
            drawAt(player.getX(), player.getY(), player.getSymbol());
        }

        // Print buffer to console
        StringBuilder sb = new StringBuilder(CLEAR);

        // HUD: top bar
        sb.append(buildHUD(player, scoreManager, levelManager));
        sb.append("\n");

        // Boss health bar
        if (boss != null && boss.isAlive()) {
            sb.append(BOLD).append(RED)
              .append("  BOSS ").append(boss.getHealthBar()).append(RESET).append("\n");
        } else {
            sb.append("\n");
        }

        // Board
        for (int row = 0; row < height; row++) {
            sb.append(colorizeRow(row, buffer[row])).append("\n");
        }

        // Event log (last 3 messages)
        sb.append(CYAN);
        int start = Math.max(0, eventLog.size() - 2);
        for (int i = start; i < eventLog.size(); i++) {
            sb.append("  ").append(eventLog.get(i)).append("\n");
        }
        sb.append(RESET);

        // Controls reminder
        sb.append(WHITE).append("  [A/D] Move  [SPACE] Shoot  [P] Pause  [Q] Quit").append(RESET).append("\n");

        System.out.print(sb);
    }

    private String buildHUD(Player player, ScoreManager scoreManager, LevelManager levelManager) {
        StringBuilder hud = new StringBuilder();
        hud.append(BOLD).append(YELLOW).append("  SPACE SHOOTER  ").append(RESET);
        hud.append(GREEN).append("Score: ").append(scoreManager.getCurrentScore());
        if (scoreManager.getMultiplier() > 1) {
            hud.append(YELLOW).append(" x").append(scoreManager.getMultiplier());
        }
        hud.append(RESET).append("  ");
        hud.append(CYAN).append("Level: ").append(levelManager.getCurrentLevel()).append(RESET).append("  ");
        hud.append(RED);
        for (int i = 0; i < player.getLives(); i++) hud.append("♥ ");
        hud.append(RESET);
        if (player.isShielded())   hud.append(CYAN).append(" [SHIELD]").append(RESET);
        if (player.isRapidFire())  hud.append(YELLOW).append(" [RAPID]").append(RESET);
        return hud.toString();
    }

    private String colorizeRow(int row, char[] chars) {
        StringBuilder sb = new StringBuilder("  ");
        for (char c : chars) {
            switch (c) {
                case '^': case 'O': sb.append(GREEN).append(BOLD).append(c).append(RESET); break;
                case 'V': case '>': sb.append(RED).append(c).append(RESET); break;
                case '#': case 'H': case 'h': sb.append(MAGENTA).append(c).append(RESET); break;
                case 'B': case 'D': case '@': sb.append(RED).append(BOLD).append(c).append(RESET); break;
                case '|': sb.append(YELLOW).append(c).append(RESET); break;
                case 'v': case '*': sb.append(RED).append(c).append(RESET); break;
                case 'S': case 'R': case 'H': sb.append(CYAN).append(c).append(RESET); break;
                case '$': sb.append(YELLOW).append(c).append(RESET); break;
                default:  sb.append(c); break;
            }
        }
        return sb.toString();
    }

    private void clearBuffer() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                buffer[y][x] = ' ';
            }
        }
    }

    private void drawBorder() {
        for (int x = 0; x < width; x++) {
            buffer[0][x] = '-';
            buffer[height - 1][x] = '-';
        }
        for (int y = 0; y < height; y++) {
            buffer[y][0] = '|';
            buffer[y][width - 1] = '|';
        }
        buffer[0][0] = '+';
        buffer[0][width - 1] = '+';
        buffer[height - 1][0] = '+';
        buffer[height - 1][width - 1] = '+';
    }

    private void drawAt(int x, int y, char c) {
        if (x > 0 && x < width - 1 && y > 0 && y < height - 1) {
            buffer[y][x] = c;
        }
    }

    // ── Static screens ─────────────────────────────────────────────────────────

    public void renderStartMenu(List<Integer> highScores) {
        StringBuilder sb = new StringBuilder(CLEAR);
        sb.append("\n\n");
        sb.append(BOLD).append(YELLOW);
        sb.append("  ╔══════════════════════════════════════════╗\n");
        sb.append("  ║          S P A C E  S H O O T E R       ║\n");
        sb.append("  ╚══════════════════════════════════════════╝\n");
        sb.append(RESET).append("\n");
        sb.append(WHITE);
        sb.append("         A console-based space adventure\n\n");
        sb.append(CYAN);
        sb.append("  Controls:\n");
        sb.append("    A / ← Arrow   Move Left\n");
        sb.append("    D / → Arrow   Move Right\n");
        sb.append("    SPACE         Shoot\n");
        sb.append("    P             Pause\n");
        sb.append("    Q             Quit\n\n");
        sb.append(YELLOW);
        sb.append("  Enemies:\n");
        sb.append(RED).append("    V  ").append(WHITE).append("BasicEnemy  (100 pts)\n");
        sb.append(RED).append("    >  ").append(WHITE).append("FastEnemy   (150 pts)\n");
        sb.append(MAGENTA).append("    #  ").append(WHITE).append("TankEnemy   (300 pts)\n");
        sb.append(RED).append(BOLD).append("    B  ").append(RESET).append(WHITE).append("Boss        (1000+ pts)\n\n");
        if (!highScores.isEmpty()) {
            sb.append(YELLOW).append("  High Scores:\n");
            for (int i = 0; i < highScores.size(); i++) {
                sb.append(WHITE).append("    #").append(i + 1).append("  ").append(highScores.get(i)).append("\n");
            }
            sb.append("\n");
        }
        sb.append(GREEN).append(BOLD);
        sb.append("  Press ENTER to start, Q to quit...\n");
        sb.append(RESET);
        System.out.print(sb);
    }

    public void renderPauseScreen() {
        System.out.println("\n" + BOLD + CYAN + "  *** PAUSED — Press P to resume ***" + RESET);
    }

    public void renderGameOver(int score, boolean newHighScore, List<Integer> highScores) {
        StringBuilder sb = new StringBuilder(CLEAR);
        sb.append("\n\n");
        sb.append(RED).append(BOLD);
        sb.append("  ╔══════════════════════════════════════════╗\n");
        sb.append("  ║               GAME  OVER                ║\n");
        sb.append("  ╚══════════════════════════════════════════╝\n");
        sb.append(RESET).append("\n");
        sb.append(WHITE).append("  Your Score: ").append(YELLOW).append(BOLD).append(score).append(RESET).append("\n");
        if (newHighScore) {
            sb.append(GREEN).append(BOLD).append("  ★ NEW HIGH SCORE! ★\n").append(RESET);
        }
        sb.append("\n");
        if (!highScores.isEmpty()) {
            sb.append(YELLOW).append("  High Scores:\n");
            for (int i = 0; i < highScores.size(); i++) {
                sb.append(WHITE).append("    #").append(i + 1).append("  ").append(highScores.get(i)).append("\n");
            }
        }
        sb.append("\n");
        sb.append(GREEN).append(BOLD).append("  Press ENTER to play again, Q to quit\n").append(RESET);
        System.out.print(sb);
    }

    public void renderLevelComplete(int level) {
        StringBuilder sb = new StringBuilder(CLEAR);
        sb.append("\n\n");
        sb.append(GREEN).append(BOLD);
        sb.append("  ╔══════════════════════════════════════════╗\n");
        sb.append("  ║           LEVEL ").append(level).append(" COMPLETE!              ║\n");
        sb.append("  ╚══════════════════════════════════════════╝\n");
        sb.append(RESET).append("\n");
        if ((level + 1) % 3 == 0) {
            sb.append(RED).append(BOLD).append("  ⚠  WARNING: BOSS LEVEL INCOMING!  ⚠\n").append(RESET);
        }
        sb.append(WHITE).append("\n  Get ready...\n").append(RESET);
        System.out.print(sb);
    }
}
