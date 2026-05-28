package com.spaceshooter.entities;

import com.spaceshooter.util.Constants;
import java.util.Random;

/**
 * Abstract base class for all enemy types.
 * Demonstrates abstraction and polymorphism.
 */
public abstract class Enemy extends GameObject implements Shootable {
    protected int health;
    protected int maxHealth;
    protected int speed;          // frames between moves
    protected int moveCounter;
    protected int shootCooldown;
    protected int shootCooldownMax;
    protected int scoreValue;
    protected boolean movingRight;
    protected Random random;

    public Enemy(int x, int y, char symbol, int health, int speed, int shootCooldown, int score) {
        super(x, y, symbol);
        this.health = health;
        this.maxHealth = health;
        this.speed = speed;
        this.moveCounter = 0;
        this.shootCooldownMax = shootCooldown;
        this.random = new Random();
        this.shootCooldown = this.random.nextInt(shootCooldown);
        this.scoreValue = score;
        this.movingRight = random.nextBoolean();
        this.random = new Random();
    }

    @Override
    public void update() {
        moveCounter++;
        if (moveCounter >= speed) {
            move();
            moveCounter = 0;
        }
        if (shootCooldown > 0) shootCooldown--;
    }

    /**
     * Defines how this enemy moves — polymorphic behavior.
     */
    protected abstract void move();

    public boolean takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            alive = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean canShoot() {
        return shootCooldown == 0 && y < Constants.BOARD_HEIGHT - 3;
    }

    public int getScoreValue() { return scoreValue; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
}
