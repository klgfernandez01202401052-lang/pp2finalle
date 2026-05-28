package com.spaceshooter.entities;

import com.spaceshooter.util.Constants;

/**
 * Power-up that falls from the top and grants the player a bonus.
 * Demonstrates inheritance and encapsulation.
 */
public class PowerUp extends GameObject {
    public enum Type {
        SHIELD('S'),
        RAPID_FIRE('R'),
        HEALTH('H'),
        SCORE_BOOST('$');

        private final char symbol;
        Type(char symbol) { this.symbol = symbol; }
        public char getSymbol() { return symbol; }
    }

    private final Type type;
    private int moveCounter;
    private boolean collected;
    private static final int FALL_SPEED = 12;

    public PowerUp(int x, int y, Type type) {
        super(x, y, type.getSymbol());
        this.type = type;
        this.moveCounter = 0;
        this.collected = false;
    }

    @Override
    public void update() {
        moveCounter++;
        if (moveCounter >= FALL_SPEED) {
            y++;
            moveCounter = 0;
        }
        if (y >= Constants.BOARD_HEIGHT - 1) alive = false;
    }

    public Type getType() { return type; }
    public boolean isCollected() { return collected; }
    public void collect() { this.collected = true; this.alive = false; }

    public String getLabel() {
        switch (type) {
            case SHIELD:      return "SHIELD";
            case RAPID_FIRE:  return "RAPID FIRE";
            case HEALTH:      return "+LIFE";
            case SCORE_BOOST: return "x2 SCORE";
            default:          return "BONUS";
        }
    }
}
