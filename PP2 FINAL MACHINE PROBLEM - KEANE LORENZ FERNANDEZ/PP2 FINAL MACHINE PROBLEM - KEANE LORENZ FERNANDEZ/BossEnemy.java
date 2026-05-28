package com.spaceshooter.entities;

import com.spaceshooter.util.Constants;
import java.util.ArrayList;
import java.util.List;

/**
 * Boss enemy: large, high-health enemy with multi-phase attacks.
 * Demonstrates advanced polymorphism and complex behavior.
 */
public class BossEnemy extends Enemy {
    private int phase;
    private int phaseTimer;
    private boolean movingDown;
    private int burstCounter;
    private int burstSize;
    private boolean inBurst;
    private int burstDelay;

    public BossEnemy(int x, int y, int level) {
        super(x, y, 'B', 10 + level * 5, 5, 30, 1000 + level * 500);
        this.phase = 1;
        this.phaseTimer = 0;
        this.movingDown = false;
        this.burstCounter = 0;
        this.burstSize = 3;
        this.inBurst = false;
        this.burstDelay = 0;
    }

    @Override
    protected void move() {
        phaseTimer++;
        // Phase-based movement
        if (phase == 1) {
            // Sweep side to side at top
            if (movingRight) {
                if (x < Constants.BOARD_WIDTH - 3) x++;
                else movingRight = false;
            } else {
                if (x > 2) x--;
                else movingRight = true;
            }
        } else if (phase == 2) {
            // Dive toward player area
            if (movingDown) {
                if (y < Constants.BOARD_HEIGHT / 3) y++;
                else movingDown = false;
            } else {
                if (y > 3) y--;
                else movingDown = true;
            }
            if (movingRight) {
                if (x < Constants.BOARD_WIDTH - 3) x++;
                else movingRight = false;
            } else {
                if (x > 2) x--;
                else movingRight = true;
            }
        } else {
            // Rage phase: erratic movement
            x += random.nextInt(3) - 1;
            y += random.nextInt(3) - 1;
            x = Math.max(2, Math.min(Constants.BOARD_WIDTH - 3, x));
            y = Math.max(2, Math.min(Constants.BOARD_HEIGHT / 2, y));
        }

        // Update phase based on health
        int healthPct = (health * 100) / maxHealth;
        if (healthPct <= 33) phase = 3;
        else if (healthPct <= 66) phase = 2;
    }

    @Override
    public Bullet shoot() {
        if (!canShoot()) return null;
        shootCooldown = (phase == 3) ? 10 : (phase == 2) ? 20 : 30;
        return new Bullet(x, y + 1, 1, Bullet.BulletType.BOSS);
    }

    /**
     * Boss fires spread bullets in phase 2+
     */
    public List<Bullet> spreadShoot() {
        List<Bullet> bullets = new ArrayList<>();
        if (phase >= 2 && canShoot()) {
            shootCooldown = (phase == 3) ? 15 : 25;
            // Center bullet
            bullets.add(new Bullet(x, y + 1, 1, Bullet.BulletType.BOSS));
            // Side bullets (offset x)
            if (x > 1) bullets.add(new Bullet(x - 1, y + 1, 1, Bullet.BulletType.ENEMY));
            if (x < Constants.BOARD_WIDTH - 2) bullets.add(new Bullet(x + 1, y + 1, 1, Bullet.BulletType.ENEMY));
        }
        return bullets;
    }

    public int getPhase() { return phase; }

    @Override
    public char getSymbol() {
        switch (phase) {
            case 1: return 'B';
            case 2: return 'D';
            case 3: return '@';
            default: return 'B';
        }
    }

    public String getHealthBar() {
        int filled = (health * 10) / maxHealth;
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 10; i++) sb.append(i < filled ? '=' : ' ');
        sb.append("] ").append(health).append("/").append(maxHealth);
        return sb.toString();
    }
}
