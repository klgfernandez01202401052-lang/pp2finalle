package com.spaceshooter.entities;

/**
 * Abstract base class for all game objects.
 * Demonstrates abstraction and encapsulation.
 */
public abstract class GameObject {
    protected int x;
    protected int y;
    protected boolean alive;
    protected char symbol;

    public GameObject(int x, int y, char symbol) {
        this.x = x;
        this.y = y;
        this.symbol = symbol;
        this.alive = true;
    }

    /**
     * Update the game object's state each frame.
     */
    public abstract void update();

    /**
     * Returns the display symbol for rendering.
     */
    public char getSymbol() {
        return symbol;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }

    /**
     * Check collision with another game object (bounding box).
     */
    public boolean collidesWith(GameObject other) {
        return this.alive && other.alive && this.x == other.x && this.y == other.y;
    }
}
