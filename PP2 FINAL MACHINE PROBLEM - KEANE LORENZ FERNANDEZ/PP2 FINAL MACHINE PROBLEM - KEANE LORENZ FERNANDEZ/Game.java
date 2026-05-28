package com.spaceshooter.core;

import com.spaceshooter.entities.*;
import com.spaceshooter.managers.*;
import com.spaceshooter.ui.*;
import com.spaceshooter.util.Constants;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Central game class: orchestrates all subsystems (entities, managers, UI).
 * Demonstrates composition over inheritance at the system level.
 */
public class Game {
    // Core systems
    private final GameLoop gameLoop;
    private final Renderer renderer;
    private final InputHandler inputHandler;
    private final ScoreManager scoreManager;
    private final LevelManager levelManager;
    private final CollisionManager collisionManager;

    // Entity lists
    private Player player;
    private final List<Enemy> enemies;
    private final List<Bullet> bullets;
    private final List<PowerUp> powerUps;
    private BossEnemy boss;

    // Game state
    private GameState state;
    private final List<String> eventLog;
    private int levelTransitionTimer;

    public enum GameState {
        MENU, PLAYING, PAUSED, LEVEL_COMPLETE, GAME_OVER
    }

    public Game() {
        this.gameLoop       = new GameLoop();
        this.renderer       = new Renderer();
        this.inputHandler   = new InputHandler();
        this.scoreManager   = new ScoreManager();
        this.levelManager   = new LevelManager();
        this.collisionManager = new CollisionManager();
        this.enemies        = new ArrayList<>();
        this.bullets        = new ArrayList<>();
        this.powerUps       = new ArrayList<>();
        this.eventLog       = new ArrayList<>();
        this.state          = GameState.MENU;
        this.boss           = null;
    }

    public void start() {
        while (gameLoop.isRunning()) {
            gameLoop.tick();
            switch (state) {
                case MENU:         handleMenu();         break;
                case PLAYING:      handlePlaying();      break;
                case PAUSED:       handlePaused();       break;
                case LEVEL_COMPLETE: handleLevelComplete(); break;
                case GAME_OVER:    handleGameOver();     break;
            }
        }
        inputHandler.stop();
    }

    // ── State handlers ──────────────────────────────────────────────────────────

    private void handleMenu() {
        renderer.renderStartMenu(scoreManager.getHighScores());
        waitForInput();
        char key = inputHandler.pollKey();
        if (key == '\n' || key == '\r' || key == ' ' || key == 's') {
            startNewGame();
        } else if (key == 'q') {
            gameLoop.stop();
        }
    }

    private void waitForInput() {
        try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private void handlePlaying() {
        processInput();
        update();
        checkWinCondition();
        renderer.render(player, enemies, bullets, powerUps, scoreManager, levelManager, eventLog, boss);
        pruneDeadEntities();
        trimEventLog();
    }

    private void handlePaused() {
        renderer.renderPauseScreen();
        waitForInput();
        char key = inputHandler.pollKey();
        if (key == 'p') state = GameState.PLAYING;
        if (key == 'q') gameLoop.stop();
    }

    private void handleLevelComplete() {
        renderer.renderLevelComplete(levelManager.getCurrentLevel());
        levelTransitionTimer++;
        if (levelTransitionTimer > 30) {  // ~2 seconds at 15fps
            levelTransitionTimer = 0;
            levelManager.nextLevel();
            enemies.clear();
            bullets.clear();
            powerUps.clear();
            boss = null;
            state = GameState.PLAYING;
        }
        char key = inputHandler.pollKey();
        if (key == 'q') gameLoop.stop();
    }

    private void handleGameOver() {
        boolean newHigh = scoreManager.isNewHighScore();
        if (newHigh) scoreManager.saveHighScore();
        renderer.renderGameOver(scoreManager.getCurrentScore(), newHigh, scoreManager.getHighScores());
        waitForInput();
        char key = inputHandler.pollKey();
        if (key == '\n' || key == '\r' || key == ' ' || key == 's') {
            startNewGame();
        } else if (key == 'q') {
            gameLoop.stop();
        }
    }

    // ── Game setup ──────────────────────────────────────────────────────────────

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

    // ── Input ───────────────────────────────────────────────────────────────────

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
            case 'q': gameLoop.stop(); break;
        }
    }

    // ── Update ──────────────────────────────────────────────────────────────────

    private void update() {
        player.update();
        scoreManager.update();
        levelManager.update();

        // Spawn enemies
        Enemy newEnemy = levelManager.trySpawnEnemy(Constants.BOARD_WIDTH);
        if (newEnemy != null) enemies.add(newEnemy);

        // Spawn boss
        BossEnemy newBoss = levelManager.trySpawnBoss(Constants.BOARD_WIDTH);
        if (newBoss != null) {
            boss = newBoss;
            enemies.add(boss);
            eventLog.add("*** BOSS INCOMING! ***");
        }

        // Update enemies and collect their bullets
        for (Enemy e : enemies) {
            if (!e.isAlive()) continue;
            e.update();
            if (e.canShoot()) {
                if (e instanceof BossEnemy) {
                    List<Bullet> spread = ((BossEnemy) e).spreadShoot();
                    bullets.addAll(spread);
                } else {
                    Bullet eb = e.shoot();
                    if (eb != null) bullets.add(eb);
                }
            }
        }

        // Update bullets
        for (Bullet b : bullets) {
            if (b.isAlive()) b.update();
            if (b.getY() < 1 || b.getY() >= Constants.BOARD_HEIGHT - 1) b.setAlive(false);
        }

        // Update power-ups
        for (PowerUp pu : powerUps) {
            if (pu.isAlive()) pu.update();
        }

        // Collisions
        int scoreEarned = collisionManager.processCollisions(
                player, enemies, bullets, powerUps, eventLog);

        // Apply collected power-ups
        applyCollectedPowerUps();

        scoreManager.addScore(scoreEarned);

        // Check player dead
        if (!player.isAlive() || player.getLives() <= 0) {
            state = GameState.GAME_OVER;
        }
    }

    private void applyCollectedPowerUps() {
        for (PowerUp pu : powerUps) {
            if (!pu.isCollected()) continue; // not collected yet
            switch (pu.getType()) {
                case SHIELD:      player.activateShield(Constants.SHIELD_DURATION);        break;
                case RAPID_FIRE:  player.activateRapidFire(Constants.RAPID_FIRE_DURATION); break;
                case HEALTH:      player.addLife();                                         break;
                case SCORE_BOOST: scoreManager.activateDoubleScore(200);                   break;
            }
            scoreManager.addScore(Constants.SCORE_POWERUP_COLLECT);
        }
    }

    private void checkWinCondition() {
        long liveEnemies = enemies.stream().filter(Enemy::isAlive).count();

        if (levelManager.isBossDefeated((int) liveEnemies)) {
            state = GameState.LEVEL_COMPLETE;
            eventLog.add("BOSS DEFEATED! Level complete!");
        } else if (levelManager.isWaveComplete((int) liveEnemies)) {
            state = GameState.LEVEL_COMPLETE;
            eventLog.add("Wave cleared! Proceeding...");
            // Chance to drop power-up
            if (levelManager.shouldSpawnPowerUp()) {
                int px = 5 + (int)(Math.random() * (Constants.BOARD_WIDTH - 10));
                powerUps.add(levelManager.spawnPowerUp(px, 2));
            }
        }
    }

    private void pruneDeadEntities() {
        enemies.removeIf(e -> !e.isAlive());
        bullets.removeIf(b -> !b.isAlive());
        powerUps.removeIf(p -> !p.isAlive());
        if (boss != null && !boss.isAlive()) boss = null;
    }

    private void trimEventLog() {
        while (eventLog.size() > 10) eventLog.remove(0);
    }
}
