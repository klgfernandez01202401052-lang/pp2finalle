package com.spaceshooter.entities;

/**
 * Represents a bullet projectile in the game.
 * Direction: -1 = upward (player), +1 = downward (enemy).
 */
public class Bullet extends GameObject {
    private final int direction; // -1 up, +1 down
    private final BulletType type;
    private int speed;
    private int moveCounter;

    public enum BulletType {
        PLAYER,
        ENEMY,
        ENEMY_FAST,
        BOSS
    }

    public Bullet(int x, int y, int direction, BulletType type) {
        super(x, y, direction == -1 ? '|' : 'v');
        this.direction = direction;
        this.type = type;
        this.speed = 1;
        this.moveCounter = 0;
        if (type == BulletType.ENEMY_FAST || type == BulletType.BOSS) {
            this.speed = 2;
            this.symbol = direction == -1 ? '!' : '*';
        }
    }

    @Override
    public void update() {
        moveCounter++;
        if (moveCounter >= speed) {
            y += direction;
            moveCounter = 0;
        }
    }

    public int getDirection() { return direction; }
    public BulletType getBulletType() { return type; }

    @Override
    public char getSymbol() {
        return symbol;
    }
}
