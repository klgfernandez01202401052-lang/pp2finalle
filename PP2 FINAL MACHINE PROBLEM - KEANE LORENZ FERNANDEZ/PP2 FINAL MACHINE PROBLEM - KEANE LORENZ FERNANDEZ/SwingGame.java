package com.spaceshooter.core;

import com.spaceshooter.entities.*;
import com.spaceshooter.managers.*;
import com.spaceshooter.ui.*;
import com.spaceshooter.util.Constants;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Swing version of the Game class.
 *
 * Key changes from the original:
 *  - GameLoop.tick() / Thread.sleep → javax.swing.Timer on the EDT
 *  - Renderer (ANSI console)       → SwingRenderer (JPanel)
 *  - InputHandler (stty raw)       → SwingInputHandler (KeyListener)
 *  - All rendering calls go through SwingRenderer.updateGameState()
 *    or SwingRenderer.showOverlay() instead of System.out.print()
 *
 * Everything else (CollisionManager, LevelManager, ScoreManager, all
 * entity classes) is kept 100% unchanged.
 */
public class SwingGame {

    // ── Swing UI ────────────────────────────────────────────────────────────────
    private final JFrame          frame;
    private final SwingRenderer   renderer;
    private final SwingInputHandler inputHandler;
    private       Timer           gameTimer;

    // ── Managers (unchanged from original) ────────────────────────────────────
    private final ScoreManager     scoreManager;
    private final LevelManager     levelManager;
    private final CollisionManager collisionManager;

    // ── Entities ────────────────────────────────────────────────────────────────
    private Player         player;
    private final List<Enemy>   enemies   = new ArrayList<>();
    private final List<Bullet>  bullets   = new ArrayList<>();
    private final List<PowerUp> powerUps  = new ArrayList<>();
    private BossEnemy      boss;

    // ── State ───────────────────────────────────────────────────────────────────
    public enum GameState { MENU, PLAYING, PAUSED, LEVEL_COMPLETE, GAME_OVER }
    private GameState state = GameState.MENU;

    private final List<String> eventLog = new ArrayList<>();
    private int levelTransitionTimer = 0;

    // ── Constructor ──────────────────────────────────────────────────────────────
    public SwingGame() {
        scoreManager     = new ScoreManager();
        levelManager     = new LevelManager();
        collisionManager = new CollisionManager();

        // Build window
        renderer = new SwingRenderer();
        frame    = new JFrame("Space Shooter");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(renderer);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // Input must be attached after the panel is visible
        inputHandler = new SwingInputHandler(renderer);
    }

    // ── Entry point ──────────────────────────────────────────────────────────────
    public void start() {
        // Show menu overlay immediately
        renderer.showOverlay(
            "SPACE SHOOTER",
            highScoreSummary() + "\n\nENTER or SPACE to start\nQ to quit",
            new Color(220, 200, 60));

        // Game loop driven by a Swing Timer (fires on the EDT → thread-safe)
        gameTimer = new Timer((int) Constants.FRAME_MILLIS, e -> tick());
        gameTimer.start();
    }

    // ── Main tick ────────────────────────────────────────────────────────────────
    private void tick() {
        switch (state) {
            case MENU:           handleMenu();          break;
            case PLAYING:        handlePlaying();       break;
            case PAUSED:         handlePaused();        break;
            case LEVEL_COMPLETE: handleLevelComplete(); break;
            case GAME_OVER:      handleGameOver();      break;
        }
    }

    // ── State handlers ──────────────────────────────────────────────────────────
    private void handleMenu() {
        char key = inputHandler.pollKey();
        if (key == '\n' || key == ' ') {
            startNewGame();
        } else if (key == 'q') {
            quit();
        }
        // Overlay already shown; nothing to redraw unless key pressed
    }

    private void handlePlaying() {
        processInput();
        update();
        checkWinCondition();
        pruneDeadEntities();
        trimEventLog();
        renderer.updateGameState(player, enemies, bullets, powerUps,
                scoreManager, levelManager, eventLog, boss);
    }

    private void handlePaused() {
        char key = inputHandler.pollKey();
        if (key == 'p') {
            state = GameState.PLAYING;
        } else if (key == 'q') {
            quit();
        }
        renderer.showOverlay("PAUSED", "P to resume   Q to quit", new Color(80, 200, 255));
    }

    private void handleLevelComplete() {
        levelTransitionTimer++;

        boolean bossWarning = ((levelManager.getCurrentLevel() + 1) % Constants.BOSS_EVERY_N_LEVELS == 0);
        String sub = "Level " + levelManager.getCurrentLevel() + " complete!\n"
                + (bossWarning ? "⚠  BOSS LEVEL NEXT  ⚠\n" : "")
                + "\nGet ready…";
        renderer.showOverlay("WAVE CLEAR", sub, new Color(80, 220, 100));

        char key = inputHandler.pollKey();
        if (key == 'q') { quit(); return; }

        if (levelTransitionTimer > 45) {   // ~3 s at 15 fps
            levelTransitionTimer = 0;
            levelManager.nextLevel();
            enemies.clear();
            bullets.clear();
            powerUps.clear();
            boss = null;
            state = GameState.PLAYING;
        }
    }

    private void handleGameOver() {
        boolean newHigh = scoreManager.isNewHighScore();
        if (newHigh) scoreManager.saveHighScore();

        String sub = "Score: " + scoreManager.getCurrentScore()
                + (newHigh ? "\n\u2605 NEW HIGH SCORE! \u2605" : "")
                + "\n" + highScoreSummary()
                + "\n\nENTER to play again   Q to quit";
        renderer.showOverlay("GAME OVER", sub, new Color(220, 60, 60));

        char key = inputHandler.pollKey();
        if (key == '\n' || key == ' ') {
            startNewGame();
        } else if (key == 'q') {
            quit();
        }
    }

    // ── New game ─────────────────────────────────────────────────────────────────
    private void startNewGame() {
        scoreManager.reset();
        enemies.clear();
        bullets.clear();
        powerUps.clear();
        eventLog.clear();
        boss = null;
        player = new Player(Constants.BOARD_WIDTH / 2, Constants.BOARD_HEIGHT - 3);
        state = GameState.PLAYING;
        eventLog.add("Level 1 — Good luck!");
    }

    // ── Input ────────────────────────────────────────────────────────────────────
    private void processInput() {
        char key = inputHandler.pollKey();
        switch (key) {
            case 'a': player.moveLeft();  break;
            case 'd': player.moveRight(); break;
            case 'w': player.moveUp();    break;
            case 's': player.moveDown();  break;
            case ' ':
                Bullet pb = player.shoot();
                if (pb != null) bullets.add(pb);
                break;
            case 'p': state = GameState.PAUSED; break;
            case 'q': quit(); break;
        }
    }

    // ── Update ───────────────────────────────────────────────────────────────────
    private void update() {
        player.update();
        scoreManager.update();
        levelManager.update();

        Enemy newEnemy = levelManager.trySpawnEnemy(Constants.BOARD_WIDTH);
        if (newEnemy != null) enemies.add(newEnemy);

        BossEnemy newBoss = levelManager.trySpawnBoss(Constants.BOARD_WIDTH);
        if (newBoss != null) {
            boss = newBoss;
            enemies.add(boss);
            eventLog.add("*** BOSS INCOMING! ***");
        }

        for (Enemy e : enemies) {
            if (!e.isAlive()) continue;
            e.update();
            if (e.canShoot()) {
                if (e instanceof BossEnemy) {
                    bullets.addAll(((BossEnemy) e).spreadShoot());
                } else {
                    Bullet eb = e.shoot();
                    if (eb != null) bullets.add(eb);
                }
            }
        }

        for (Bullet b : bullets) {
            if (b.isAlive()) b.update();
            if (b.getY() < 1 || b.getY() >= Constants.BOARD_HEIGHT - 1) b.setAlive(false);
        }

        for (PowerUp pu : powerUps) {
            if (pu.isAlive()) pu.update();
        }

        int scoreEarned = collisionManager.processCollisions(
                player, enemies, bullets, powerUps, eventLog);
        applyCollectedPowerUps();
        scoreManager.addScore(scoreEarned);

        if (!player.isAlive() || player.getLives() <= 0) {
            state = GameState.GAME_OVER;
        }
    }

    private void applyCollectedPowerUps() {
        for (PowerUp pu : powerUps) {
            if (!pu.isCollected()) continue;
            switch (pu.getType()) {
                case SHIELD:      player.activateShield(Constants.SHIELD_DURATION);        break;
                case RAPID_FIRE:  player.activateRapidFire(Constants.RAPID_FIRE_DURATION); break;
                case HEALTH:      player.addLife();                                         break;
                case SCORE_BOOST: scoreManager.activateDoubleScore(200);                   break;
            }
            scoreManager.addScore(Constants.SCORE_POWERUP_COLLECT);
        }
    }

    // ── Win condition ────────────────────────────────────────────────────────────
    private void checkWinCondition() {
        long live = enemies.stream().filter(Enemy::isAlive).count();
        if (levelManager.isBossDefeated((int) live)) {
            state = GameState.LEVEL_COMPLETE;
            eventLog.add("BOSS DEFEATED! Level complete!");
        } else if (levelManager.isWaveComplete((int) live)) {
            state = GameState.LEVEL_COMPLETE;
            eventLog.add("Wave cleared! Proceeding…");
            if (levelManager.shouldSpawnPowerUp()) {
                int px = 5 + (int)(Math.random() * (Constants.BOARD_WIDTH - 10));
                powerUps.add(levelManager.spawnPowerUp(px, 2));
            }
        }
    }

    // ── Housekeeping ─────────────────────────────────────────────────────────────
    private void pruneDeadEntities() {
        enemies.removeIf(e -> !e.isAlive());
        bullets.removeIf(b -> !b.isAlive());
        powerUps.removeIf(p -> !p.isAlive());
        if (boss != null && !boss.isAlive()) boss = null;
    }

    private void trimEventLog() {
        while (eventLog.size() > 10) eventLog.remove(0);
    }

    private String highScoreSummary() {
        List<Integer> hs = scoreManager.getHighScores();
        if (hs.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("High scores: ");
        for (int i = 0; i < Math.min(3, hs.size()); i++) {
            if (i > 0) sb.append("  ");
            sb.append("#").append(i + 1).append(" ").append(hs.get(i));
        }
        return sb.toString();
    }

    private void quit() {
        gameTimer.stop();
        frame.dispose();
        System.exit(0);
    }
}
