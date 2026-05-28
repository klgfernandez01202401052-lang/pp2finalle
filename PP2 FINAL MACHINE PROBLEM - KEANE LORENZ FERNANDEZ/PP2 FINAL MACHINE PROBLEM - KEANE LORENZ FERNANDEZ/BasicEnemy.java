package com.spaceshooter.entities;

import com.spaceshooter.util.Constants;

/**
 * Standard enemy: moves downward steadily, shoots occasionally.
 */
public class BasicEnemy extends Enemy {
    private static final int DRIFT_CHANCE = 4; // 1 in N chance to drift sideways

    public BasicEnemy(int x, int y) {
        super(x, y, 'V', 1, 8, 40, 100);
    }

    public BasicEnemy(int x, int y, int speedBonus) {
        super(x, y, 'V', 1, Math.max(2, 8 - speedBonus), Math.max(20, 40 - speedBonus * 5), 100);
    }

    @Override
    protected void move() {
        // Drift sideways occasionally, otherwise move down
        if (random.nextInt(DRIFT_CHANCE) == 0) {
            if (movingRight && x < Constants.BOARD_WIDTH - 2) x++;
            else if (!movingRight && x > 1) x--;
            else movingRight = !movingRight;
        } else {
            y++;
        }
        if (y >= Constants.BOARD_HEIGHT - 1) alive = false;
    }

    @Override
    public Bullet shoot() {
        if (!canShoot()) return null;
        shootCooldown = shootCooldownMax + random.nextInt(20);
        return new Bullet(x, y + 1, 1, Bullet.BulletType.ENEMY);
    }
}
