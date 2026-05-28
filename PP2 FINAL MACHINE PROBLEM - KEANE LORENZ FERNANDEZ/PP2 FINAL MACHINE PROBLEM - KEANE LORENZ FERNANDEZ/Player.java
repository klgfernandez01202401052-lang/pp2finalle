package com.spaceshooter.entities;

import com.spaceshooter.util.Constants;

/**
 * Represents the player-controlled spaceship.
 * Demonstrates inheritance, encapsulation, and interfaces.
 */
public class Player extends GameObject implements Movable, Shootable {
    private int lives;
    private int shootCooldown;
    private int shootCooldownMax;
    private boolean shielded;
    private int shieldTimer;
    private boolean rapidFire;
    private int rapidFireTimer;
    private int invincibleTimer; // brief invincibility after hit

    public Player(int x, int y) {
        super(x, y, '^');
        this.lives = Constants.PLAYER_START_LIVES;
        this.shootCooldownMax = Constants.PLAYER_SHOOT_COOLDOWN;
        this.shootCooldown = 0;
        this.shielded = false;
        this.shieldTimer = 0;
        this.rapidFire = false;
        this.rapidFireTimer = 0;
        this.invincibleTimer = 0;
    }

    @Override
    public void update() {
        if (shootCooldown > 0) shootCooldown--;
        if (shieldTimer > 0) {
            shieldTimer--;
            if (shieldTimer == 0) shielded = false;
        }
        if (rapidFireTimer > 0) {
            rapidFireTimer--;
            if (rapidFireTimer == 0) {
                rapidFire = false;
                shootCooldownMax = Constants.PLAYER_SHOOT_COOLDOWN;
            }
        }
        if (invincibleTimer > 0) invincibleTimer--;
    }

    @Override
    public void moveLeft() {
        if (x > 1) x--;
    }

    @Override
    public void moveRight() {
        if (x < Constants.BOARD_WIDTH - 2) x++;
    }

    @Override
    public void moveUp() {
        if (y > Constants.BOARD_HEIGHT / 2) y--;
    }

    @Override
    public void moveDown() {
        if (y < Constants.BOARD_HEIGHT - 2) y++;
    }

    @Override
    public Bullet shoot() {
        if (!canShoot()) return null;
        shootCooldown = shootCooldownMax;
        return new Bullet(x, y - 1, -1, Bullet.BulletType.PLAYER);
    }

    @Override
    public boolean canShoot() {
        return shootCooldown == 0;
    }

    public boolean hit() {
        if (invincibleTimer > 0 || shielded) {
            if (shielded) {
                shielded = false;
                shieldTimer = 0;
            }
            return false; // no damage taken
        }
        lives--;
        invincibleTimer = Constants.PLAYER_INVINCIBLE_FRAMES;
        return lives <= 0;
    }

    public void activateShield(int duration) {
        shielded = true;
        shieldTimer = duration;
    }

    public void activateRapidFire(int duration) {
        rapidFire = true;
        rapidFireTimer = duration;
        shootCooldownMax = Constants.PLAYER_SHOOT_COOLDOWN / 3;
    }

    public void addLife() {
        if (lives < Constants.PLAYER_MAX_LIVES) lives++;
    }

    public int getLives() { return lives; }
    public boolean isShielded() { return shielded; }
    public boolean isRapidFire() { return rapidFire; }
    public boolean isInvincible() { return invincibleTimer > 0; }

    @Override
    public char getSymbol() {
        if (shielded) return 'O';
        if (invincibleTimer > 0 && (invincibleTimer % 4 < 2)) return ' '; // blink
        return symbol;
    }
}
