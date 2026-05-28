package com.spaceshooter.util;

/**
 * Central location for all game constants.
 * Promotes maintainability and clean code.
 */
public final class Constants {
    private Constants() {} // Prevent instantiation

    // Board dimensions
    public static final int BOARD_WIDTH  = 50;
    public static final int BOARD_HEIGHT = 25;

    // Player settings
    public static final int PLAYER_START_LIVES     = 3;
    public static final int PLAYER_MAX_LIVES        = 5;
    public static final int PLAYER_SHOOT_COOLDOWN   = 8;
    public static final int PLAYER_INVINCIBLE_FRAMES = 40;

    // Power-up durations (frames)
    public static final int SHIELD_DURATION     = 200;
    public static final int RAPID_FIRE_DURATION = 150;

    // Level settings
    public static final int BOSS_EVERY_N_LEVELS = 3;
    public static final int ENEMIES_PER_WAVE    = 6;

    // Game loop
    public static final int TARGET_FPS     = 15;
    public static final long FRAME_MILLIS  = 1000L / TARGET_FPS;

    // High score
    public static final int HIGH_SCORE_ENTRIES = 5;

    // Score bonuses
    public static final int SCORE_POWERUP_COLLECT = 50;
}
