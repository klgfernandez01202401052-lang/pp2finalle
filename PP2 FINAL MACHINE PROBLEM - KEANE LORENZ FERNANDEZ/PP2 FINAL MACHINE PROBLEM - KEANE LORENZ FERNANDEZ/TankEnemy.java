package com.spaceshooter.entities;

import com.spaceshooter.util.Constants;

/**
 * Tank enemy: slow but has high health and fires spread shots.
 * Demonstrates polymorphism through different behavior.
 */
public class TankEnemy extends Enemy {
    private int spreadTimer;

    public TankEnemy(int x, int y) {
        super(x, y, '#', 3, 15, 50, 300);
        this.spreadTimer = 0;
    }

    public TankEnemy(int x, int y, int speedBonus) {
        super(x, y, '#', 3 + speedBonus / 2, Math.max(6, 15 - speedBonus), Math.max(25, 50 - speedBonus * 3), 300);
        this.spreadTimer = 0;
    }

    @Override
    protected void move() {
        // Move side to side, descend slowly
        if (movingRight) {
            if (x < Constants.BOARD_WIDTH - 2) x++;
            else movingRight = false;
        } else {
            if (x > 1) x--;
            else movingRight = true;
        }
        spreadTimer++;
        if (spreadTimer >= speed * 3) {
            y++;
            spreadTimer = 0;
        }
        if (y >= Constants.BOARD_HEIGHT - 1) alive = false;
    }

    @Override
    public Bullet shoot() {
        if (!canShoot()) return null;
        shootCooldown = shootCooldownMax + random.nextInt(20);
        // Tank fires a straight shot
        return new Bullet(x, y + 1, 1, Bullet.BulletType.ENEMY);
    }

    @Override
    public char getSymbol() {
        // Show health as character
        return health > 2 ? '#' : (health == 2 ? 'H' : 'h');
    }
}
