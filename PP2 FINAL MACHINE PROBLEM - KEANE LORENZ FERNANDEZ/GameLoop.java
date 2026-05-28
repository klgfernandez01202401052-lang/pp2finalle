
package com.spaceshooter.core;

import com.spaceshooter.util.Constants;

/**
 * Controls the game loop timing to achieve a consistent frame rate.
 * Uses sleep-based frame timing.
 */
public class GameLoop {
    private long lastFrameTime;
    private boolean running;

    public GameLoop() {
        this.running = true;
        this.lastFrameTime = System.currentTimeMillis();
    }

    /**
     * Called at the start of each frame — waits for the remainder of the frame.
     */
    public void tick() {
        long now = System.currentTimeMillis();
        long elapsed = now - lastFrameTime;
        long sleepTime = Constants.FRAME_MILLIS - elapsed;
        if (sleepTime > 0) {
            try {
                Thread.sleep(sleepTime);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        lastFrameTime = System.currentTimeMillis();
    }

    public boolean isRunning() { return running; }
    public void stop() { running = false; }
}
