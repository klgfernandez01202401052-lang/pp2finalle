package com.spaceshooter.entities;

import com.spaceshooter.util.Constants;

/**
 * Fast enemy: moves quickly in a zigzag pattern.
 * Demonstrates polymorphism through different movement behavior.
 */
public class FastEnemy extends Enemy {
    private int zigzagCounter;
    private int zigzagDir;

    public FastEnemy(int x, int y) {
        super(x, y, '>', 1, 3, 60, 150);
        this.zigzagCounter = 0;
        this.zigzagDir = random.nextBoolean() ? 1 : -1;
    }

    public FastEnemy(int x, int y, int speedBonus) {
        super(x, y, '>', 1, Math.max(1, 3 - speedBonus / 2), Math.max(30, 60 - speedBonus * 5), 150);
        this.zigzagCounter = 0;
        this.zigzagDir = random.nextBoolean() ? 1 : -1;
    }

    @Override
    protected void move() {
        // Zigzag horizontally while descending
        y++;
        zigzagCounter++;
        if (zigzagCounter % 2 == 0) {
            int newX = x + zigzagDir;
            if (newX < 1 || newX >= Constants.BOARD_WIDTH - 1) {
                zigzagDir = -zigzagDir;
                newX = x + zigzagDir;
            }
            x = newX;
        }
        if (zigzagCounter >= 6) {
            zigzagDir = -zigzagDir;
            zigzagCounter = 0;
        }
        if (y >= Constants.BOARD_HEIGHT - 1) alive = false;
    }

    @Override
    public Bullet shoot() {
        if (!canShoot()) return null;
        shootCooldown = shootCooldownMax + random.nextInt(30);
        return new Bullet(x, y + 1, 1, Bullet.BulletType.ENEMY_FAST);
    }
}
