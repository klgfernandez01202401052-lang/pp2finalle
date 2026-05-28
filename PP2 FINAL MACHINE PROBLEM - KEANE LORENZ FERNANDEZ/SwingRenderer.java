package com.spaceshooter.ui;

import com.spaceshooter.entities.*;
import com.spaceshooter.managers.LevelManager;
import com.spaceshooter.managers.ScoreManager;
import com.spaceshooter.util.Constants;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

/**
 * Swing-based renderer. Replaces the ANSI console Renderer.
 * Uses a JPanel with paintComponent for flicker-free double-buffered drawing.
 * Each logical game cell maps to CELL px on screen.
 */
public class SwingRenderer extends JPanel {

    // ── Layout ──────────────────────────────────────────────────────────────────
    public static final int CELL       = 18;   // pixels per grid cell
    public static final int HUD_HEIGHT = 48;   // top HUD strip
    public static final int LOG_HEIGHT = 52;   // bottom event-log strip

    public static final int PANEL_W = Constants.BOARD_WIDTH  * CELL;
    public static final int PANEL_H = Constants.BOARD_HEIGHT * CELL + HUD_HEIGHT + LOG_HEIGHT;

    // ── Palette ─────────────────────────────────────────────────────────────────
    private static final Color BG          = new Color(5,   5,  20);
    private static final Color BORDER_COL  = new Color(40, 60, 120);
    private static final Color STAR_COL    = new Color(180, 180, 230, 120);

    private static final Color COL_PLAYER  = new Color( 80, 220, 100);
    private static final Color COL_SHIELD  = new Color( 80, 200, 255);
    private static final Color COL_BASIC   = new Color(220,  80,  80);
    private static final Color COL_FAST    = new Color(255, 160,  40);
    private static final Color COL_TANK    = new Color(180,  60, 220);
    private static final Color COL_BOSS1   = new Color(255,  60,  60);
    private static final Color COL_BOSS2   = new Color(255, 120,  20);
    private static final Color COL_BOSS3   = new Color(255,  20, 200);
    private static final Color COL_PBULLET = new Color(120, 255, 120);
    private static final Color COL_EBULLET = new Color(255,  80,  40);
    private static final Color COL_FBULLET = new Color(255, 200,  20);
    private static final Color COL_BBULLET = new Color(255,  20,  20);
    private static final Color COL_PU_SH   = new Color( 60, 180, 255);
    private static final Color COL_PU_RF   = new Color(255, 220,  40);
    private static final Color COL_PU_HP   = new Color( 60, 220,  80);
    private static final Color COL_PU_SC   = new Color(255, 210,  60);
    private static final Color COL_HUD_TXT = new Color(220, 220, 255);
    private static final Color COL_LIFE    = new Color(240,  60,  80);
    private static final Color COL_LOG     = new Color(120, 210, 255);
    private static final Color COL_BOSS_HP_FG = new Color(255, 60, 60);
    private static final Color COL_BOSS_HP_BG = new Color(60,  20, 20);

    // ── Fonts ───────────────────────────────────────────────────────────────────
    private static final Font FONT_HUD   = new Font("Monospaced", Font.BOLD,  13);
    private static final Font FONT_LOG   = new Font("Monospaced", Font.PLAIN, 12);
    private static final Font FONT_BIG   = new Font("Monospaced", Font.BOLD,  28);
    private static final Font FONT_SUB   = new Font("Monospaced", Font.PLAIN, 16);
    private static final Font FONT_CELL  = new Font("Monospaced", Font.BOLD,  14);

    // ── Stars (static background) ────────────────────────────────────────────────
    private static final int STAR_COUNT = 80;
    private final int[] starX = new int[STAR_COUNT];
    private final int[] starY = new int[STAR_COUNT];
    private final int[] starR = new int[STAR_COUNT];

    // ── Game state snapshot (set each frame before repaint) ──────────────────────
    private volatile Player         player;
    private volatile List<Enemy>    enemies;
    private volatile List<Bullet>   bullets;
    private volatile List<PowerUp>  powerUps;
    private volatile ScoreManager   scoreManager;
    private volatile LevelManager   levelManager;
    private volatile List<String>   eventLog;
    private volatile BossEnemy      boss;
    private volatile String         overlayTitle;
    private volatile String         overlaySubtitle;
    private volatile Color          overlayColor;

    // ── Constructor ──────────────────────────────────────────────────────────────
    public SwingRenderer() {
        setPreferredSize(new Dimension(PANEL_W, PANEL_H));
        setBackground(BG);
        setDoubleBuffered(true);   // Swing already does this; explicit for clarity
        setFocusable(true);

        java.util.Random rnd = new java.util.Random(42);
        int boardPixH = Constants.BOARD_HEIGHT * CELL;
        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = rnd.nextInt(PANEL_W);
            starY[i] = HUD_HEIGHT + rnd.nextInt(boardPixH);
            starR[i] = rnd.nextBoolean() ? 1 : 2;
        }
    }

    // ── Public update API ────────────────────────────────────────────────────────
    public void updateGameState(Player player, List<Enemy> enemies, List<Bullet> bullets,
                                List<PowerUp> powerUps, ScoreManager scoreManager,
                                LevelManager levelManager, List<String> eventLog, BossEnemy boss) {
        this.player       = player;
        this.enemies      = enemies;
        this.bullets      = bullets;
        this.powerUps     = powerUps;
        this.scoreManager = scoreManager;
        this.levelManager = levelManager;
        this.eventLog     = eventLog;
        this.boss         = boss;
        this.overlayTitle = null;
        repaint();
    }

    public void showOverlay(String title, String subtitle, Color color) {
        this.overlayTitle    = title;
        this.overlaySubtitle = subtitle;
        this.overlayColor    = color;
        repaint();
    }

    // ── Paint ────────────────────────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,   RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Background
        g2.setColor(BG);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Stars
        g2.setColor(STAR_COL);
        for (int i = 0; i < STAR_COUNT; i++) {
            g2.fillOval(starX[i], starY[i], starR[i], starR[i]);
        }

        // Board border
        int boardTop  = HUD_HEIGHT;
        int boardW    = Constants.BOARD_WIDTH  * CELL;
        int boardH    = Constants.BOARD_HEIGHT * CELL;
        g2.setColor(BORDER_COL);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(0, boardTop, boardW - 1, boardH - 1);

        // HUD
        drawHUD(g2);

        if (overlayTitle != null) {
            drawOverlay(g2, boardTop, boardW, boardH);
        } else {
            drawEntities(g2, boardTop);
            drawBossBar(g2, boardTop, boardW);
            drawEventLog(g2, boardTop + boardH);
        }
    }

    // ── HUD ─────────────────────────────────────────────────────────────────────
    private void drawHUD(Graphics2D g2) {
        if (scoreManager == null) return;
        g2.setFont(FONT_HUD);

        // Title
        g2.setColor(new Color(180, 180, 80));
        g2.drawString("SPACE SHOOTER", 8, 18);

        // Score
        g2.setColor(COL_HUD_TXT);
        String score = "Score: " + scoreManager.getCurrentScore();
        if (scoreManager.getMultiplier() > 1)
            score += "  x" + scoreManager.getMultiplier();
        g2.drawString(score, 160, 18);

        // Level
        if (levelManager != null) {
            g2.setColor(new Color(80, 200, 255));
            g2.drawString("Level: " + levelManager.getCurrentLevel(), 340, 18);
        }

        // Lives
        if (player != null) {
            g2.setColor(COL_LIFE);
            StringBuilder lives = new StringBuilder();
            for (int i = 0; i < player.getLives(); i++) lives.append("\u2665 ");
            g2.drawString(lives.toString(), 8, 38);

            // Power-up indicators
            int px = 80;
            if (player.isShielded()) {
                g2.setColor(COL_SHIELD);
                g2.drawString("[SHIELD]", px, 38); px += 80;
            }
            if (player.isRapidFire()) {
                g2.setColor(COL_PU_RF);
                g2.drawString("[RAPID]", px, 38);
            }
        }

        // Controls hint
        g2.setColor(new Color(100, 100, 140));
        g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
        g2.drawString("A/D or \u2190\u2192: Move   SPACE: Shoot   P: Pause   Q: Quit", 8, HUD_HEIGHT - 4);
    }

    // ── Entities ────────────────────────────────────────────────────────────────
    private void drawEntities(Graphics2D g2, int boardTop) {
        if (powerUps != null)
            for (PowerUp pu : powerUps) if (pu.isAlive()) drawPowerUp(g2, boardTop, pu);
        if (bullets != null)
            for (Bullet b  : bullets)   if (b.isAlive())  drawBullet(g2, boardTop, b);
        if (enemies != null)
            for (Enemy e   : enemies)   if (e.isAlive())  drawEnemy(g2, boardTop, e);
        if (player != null && player.isAlive())
            drawPlayer(g2, boardTop);
    }

    // ── Player ──────────────────────────────────────────────────────────────────
    private void drawPlayer(Graphics2D g2, int boardTop) {
        int px = player.getX() * CELL;
        int py = boardTop + player.getY() * CELL;

        // Blink when invincible
        if (player.isInvincible() && !player.isShielded()) {
            if ((System.currentTimeMillis() / 80) % 2 == 0) return;
        }

        Color baseColor = player.isShielded() ? COL_SHIELD : COL_PLAYER;

        // Shield glow
        if (player.isShielded()) {
            g2.setColor(new Color(80, 200, 255, 50));
            g2.fillOval(px - 4, py - 4, CELL + 8, CELL + 8);
            g2.setColor(new Color(80, 200, 255, 120));
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(px - 3, py - 3, CELL + 6, CELL + 6);
        }

        // Ship body: upward-pointing triangle
        int[] xs = { px + CELL/2, px + 2, px + CELL - 2 };
        int[] ys = { py + 2,      py + CELL - 2, py + CELL - 2 };
        g2.setColor(baseColor);
        g2.fillPolygon(xs, ys, 3);

        // Engine glow
        g2.setColor(new Color(100, 200, 255, 160));
        g2.fillRect(px + CELL/2 - 3, py + CELL - 2, 6, 4);
    }

    // ── Enemies ─────────────────────────────────────────────────────────────────
    private void drawEnemy(Graphics2D g2, int boardTop, Enemy enemy) {
        int ex = enemy.getX() * CELL;
        int ey = boardTop + enemy.getY() * CELL;

        if (enemy instanceof BossEnemy) {
            drawBossEnemy(g2, ex, ey, (BossEnemy) enemy);
        } else if (enemy instanceof TankEnemy) {
            drawTankEnemy(g2, ex, ey, enemy);
        } else if (enemy instanceof FastEnemy) {
            drawFastEnemy(g2, ex, ey);
        } else {
            drawBasicEnemy(g2, ex, ey);
        }
    }

    private void drawBasicEnemy(Graphics2D g2, int ex, int ey) {
        // Downward-pointing triangle
        int[] xs = { ex + CELL/2, ex + 2,      ex + CELL - 2 };
        int[] ys = { ey + CELL - 2, ey + 2,    ey + 2 };
        g2.setColor(COL_BASIC);
        g2.fillPolygon(xs, ys, 3);
        g2.setColor(COL_BASIC.brighter());
        g2.drawPolygon(xs, ys, 3);
    }

    private void drawFastEnemy(Graphics2D g2, int ex, int ey) {
        // Sideways diamond (fast/agile look)
        int[] xs = { ex + CELL/2, ex + CELL - 2, ex + CELL/2, ex + 2 };
        int[] ys = { ey + 2,      ey + CELL/2,   ey + CELL - 2, ey + CELL/2 };
        g2.setColor(COL_FAST);
        g2.fillPolygon(xs, ys, 4);
        g2.setColor(COL_FAST.brighter());
        g2.drawPolygon(xs, ys, 4);
    }

    private void drawTankEnemy(Graphics2D g2, int ex, int ey, Enemy enemy) {
        // Heavy square
        int health = enemy.getHealth();
        Color c = health > 2 ? COL_TANK : health == 2 ? new Color(200, 100, 200) : new Color(160, 60, 160);
        g2.setColor(c);
        g2.fillRoundRect(ex + 2, ey + 2, CELL - 4, CELL - 4, 4, 4);
        g2.setColor(c.brighter());
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(ex + 2, ey + 2, CELL - 4, CELL - 4, 4, 4);
        // Health pips
        for (int i = 0; i < health && i < 3; i++) {
            g2.setColor(new Color(255, 220, 255));
            g2.fillRect(ex + 4 + i * 4, ey + CELL - 6, 3, 3);
        }
    }

    private void drawBossEnemy(Graphics2D g2, int ex, int ey, BossEnemy boss) {
        int phase = boss.getPhase();
        Color c = phase == 1 ? COL_BOSS1 : phase == 2 ? COL_BOSS2 : COL_BOSS3;
        int pad = 2;
        // Outer glow
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 60));
        g2.fillRoundRect(ex - 4, ey - 4, CELL + 8, CELL + 8, 8, 8);
        // Body
        g2.setColor(c);
        g2.fillRoundRect(ex + pad, ey + pad, CELL - pad*2, CELL - pad*2, 6, 6);
        g2.setColor(c.brighter());
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(ex + pad, ey + pad, CELL - pad*2, CELL - pad*2, 6, 6);
        // Phase indicator dot
        g2.setColor(Color.WHITE);
        g2.fillOval(ex + CELL/2 - 3, ey + CELL/2 - 3, 6, 6);
    }

    // ── Bullets ─────────────────────────────────────────────────────────────────
    private void drawBullet(Graphics2D g2, int boardTop, Bullet b) {
        int bx = b.getX() * CELL + CELL/2 - 2;
        int by = boardTop + b.getY() * CELL;
        Color c;
        int h;
        switch (b.getBulletType()) {
            case PLAYER:     c = COL_PBULLET; h = 8;  break;
            case ENEMY_FAST: c = COL_FBULLET; h = 7;  break;
            case BOSS:       c = COL_BBULLET; h = 10; break;
            default:         c = COL_EBULLET; h = 7;  break;
        }
        // Glow
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 80));
        g2.fillRoundRect(bx - 2, by - 1, 8, h + 2, 4, 4);
        g2.setColor(c);
        g2.fillRoundRect(bx, by, 4, h, 3, 3);
    }

    // ── Power-ups ────────────────────────────────────────────────────────────────
    private void drawPowerUp(Graphics2D g2, int boardTop, PowerUp pu) {
        int px = pu.getX() * CELL + 2;
        int py = boardTop + pu.getY() * CELL + 2;
        int sz = CELL - 4;

        Color c;
        String label;
        switch (pu.getType()) {
            case SHIELD:      c = COL_PU_SH; label = "S"; break;
            case RAPID_FIRE:  c = COL_PU_RF; label = "R"; break;
            case HEALTH:      c = COL_PU_HP; label = "+"; break;
            default:          c = COL_PU_SC; label = "$"; break;
        }

        // Pulsing border
        long t = System.currentTimeMillis();
        float alpha = 0.5f + 0.5f * (float) Math.sin(t / 200.0);
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int)(alpha * 180)));
        g2.fillRoundRect(px - 2, py - 2, sz + 4, sz + 4, 6, 6);

        g2.setColor(new Color(30, 30, 50));
        g2.fillRoundRect(px, py, sz, sz, 4, 4);
        g2.setColor(c);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(px, py, sz, sz, 4, 4);

        g2.setFont(FONT_CELL);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(c);
        g2.drawString(label, px + (sz - fm.stringWidth(label)) / 2, py + sz - 3);
    }

    // ── Boss health bar ──────────────────────────────────────────────────────────
    private void drawBossBar(Graphics2D g2, int boardTop, int boardW) {
        if (boss == null || !boss.isAlive()) return;
        int barX = 10, barY = boardTop + 6, barW = boardW - 20, barH = 10;
        float pct = (float) boss.getHealth() / boss.getMaxHealth();

        g2.setColor(COL_BOSS_HP_BG);
        g2.fillRoundRect(barX, barY, barW, barH, 4, 4);

        Color barColor = pct > 0.66f ? COL_BOSS1 : pct > 0.33f ? COL_BOSS2 : COL_BOSS3;
        g2.setColor(barColor);
        g2.fillRoundRect(barX, barY, (int)(barW * pct), barH, 4, 4);

        g2.setColor(new Color(255, 255, 255, 80));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(barX, barY, barW, barH, 4, 4);

        g2.setFont(new Font("Monospaced", Font.BOLD, 10));
        g2.setColor(Color.WHITE);
        String txt = "BOSS  " + boss.getHealth() + " / " + boss.getMaxHealth() + "  [Phase " + boss.getPhase() + "]";
        g2.drawString(txt, barX + 4, barY + barH - 1);
    }

    // ── Event log ────────────────────────────────────────────────────────────────
    private void drawEventLog(Graphics2D g2, int logTop) {
        if (eventLog == null || eventLog.isEmpty()) return;
        g2.setFont(FONT_LOG);
        g2.setColor(COL_LOG);
        int lineH = 16;
        int start = Math.max(0, eventLog.size() - 3);
        for (int i = start; i < eventLog.size(); i++) {
            g2.drawString(eventLog.get(i), 8, logTop + 4 + (i - start + 1) * lineH);
        }
    }

    // ── Overlay (menu / game over / pause / level complete) ──────────────────────
    private void drawOverlay(Graphics2D g2, int boardTop, int boardW, int boardH) {
        // Dim the background
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRect(0, boardTop, boardW, boardH);

        // Title
        g2.setFont(FONT_BIG);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(overlayColor != null ? overlayColor : Color.WHITE);
        int tx = (boardW - fm.stringWidth(overlayTitle)) / 2;
        g2.drawString(overlayTitle, tx, boardTop + boardH / 2 - 20);

        // Subtitle
        if (overlaySubtitle != null) {
            g2.setFont(FONT_SUB);
            fm = g2.getFontMetrics();
            g2.setColor(new Color(180, 180, 220));
            String[] lines = overlaySubtitle.split("\n");
            for (int i = 0; i < lines.length; i++) {
                int lx = (boardW - fm.stringWidth(lines[i])) / 2;
                g2.drawString(lines[i], lx, boardTop + boardH / 2 + 18 + i * 22);
            }
        }
    }
}
