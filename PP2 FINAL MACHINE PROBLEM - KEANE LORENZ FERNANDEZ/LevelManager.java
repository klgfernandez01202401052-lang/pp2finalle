package com.spaceshooter.managers;

import com.spaceshooter.entities.*;
import com.spaceshooter.util.Constants;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Manages level progression, wave spawning, and difficulty scaling.
 */
public class LevelManager {
    private int currentLevel;
    private int waveEnemiesRemaining;
    private int spawnTimer;
    private int spawnInterval;
    private boolean bossLevel;
    private boolean bossSpawned;
    private Random random;

    public LevelManager() {
        this.currentLevel = 1;
        this.random = new Random();
        initLevel();
    }

    private void initLevel() {
        bossLevel = (currentLevel % Constants.BOSS_EVERY_N_LEVELS == 0);
        bossSpawned = false;
        waveEnemiesRemaining = bossLevel ? 0 : Constants.ENEMIES_PER_WAVE + (currentLevel - 1) * 2;
        spawnInterval = Math.max(8, 30 - currentLevel * 2);
        spawnTimer = 0;
    }

    public void nextLevel() {
        currentLevel++;
        initLevel();
    }

    public void update() {
        spawnTimer++;
    }

    /**
     * Returns a new enemy to spawn, or null if not time yet.
     */
    public Enemy trySpawnEnemy(int boardWidth) {
        if (bossLevel || waveEnemiesRemaining <= 0) return null;
        if (spawnTimer < spawnInterval) return null;

        spawnTimer = 0;
        waveEnemiesRemaining--;

        int x = 1 + random.nextInt(boardWidth - 2);
        int y = 1;
        int speedBonus = currentLevel - 1;

        return spawnEnemy(x, y, speedBonus);
    }

    private Enemy spawnEnemy(int x, int y, int speedBonus) {
        // Weight enemy types by level
        int roll = random.nextInt(10);
        if (currentLevel >= 5 && roll < 3) {
            return new TankEnemy(x, y, speedBonus);
        } else if (currentLevel >= 2 && roll < 6) {
            return new FastEnemy(x, y, speedBonus);
        } else {
            return new BasicEnemy(x, y, speedBonus);
        }
    }

    /**
     * Returns the boss for this level, or null if not a boss level or already spawned.
     */
    public BossEnemy trySpawnBoss(int boardWidth) {
        if (!bossLevel || bossSpawned) return null;
        bossSpawned = true;
        return new BossEnemy(boardWidth / 2, 2, currentLevel);
    }

    /**
     * Check if the current wave is complete.
     */
    public boolean isWaveComplete(int activeEnemies) {
        if (bossLevel) return false; // Boss level ends when boss is dead
        return waveEnemiesRemaining <= 0 && activeEnemies == 0;
    }

    public boolean isBossDefeated(int activeEnemies) {
        return bossLevel && bossSpawned && activeEnemies == 0;
    }

    public boolean shouldSpawnPowerUp() {
        return random.nextInt(100) < 15 + currentLevel; // Higher chance on higher levels
    }

    public PowerUp spawnPowerUp(int x, int y) {
        PowerUp.Type[] types = PowerUp.Type.values();
        PowerUp.Type type = types[random.nextInt(types.length)];
        return new PowerUp(x, y, type);
    }

    public int getCurrentLevel() { return currentLevel; }
    public boolean isBossLevel() { return bossLevel; }
    public int getWaveEnemiesRemaining() { return waveEnemiesRemaining; }
}
