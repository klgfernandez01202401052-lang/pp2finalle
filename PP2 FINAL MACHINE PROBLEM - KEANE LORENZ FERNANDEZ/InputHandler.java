package com.spaceshooter.ui;

import java.io.IOException;

/**
 * Handles real-time keyboard input without blocking the game loop.
 * Uses raw terminal input via system-level calls.
 */
public class InputHandler {
    private volatile char lastKey = 0;
    private volatile boolean running = true;
    private Thread inputThread;

    public InputHandler() {
        startInputThread();
    }

    private void startInputThread() {
        inputThread = new Thread(() -> {
            try {
                // Enable raw mode (Unix/Linux/Mac)
                setRawMode(true);
                while (running) {
                    int c = System.in.read();
                    if (c != -1) {
                        // Handle arrow keys (escape sequences)
                        if (c == 27) {
                            int next = System.in.read();
                            if (next == '[') {
                                int arrow = System.in.read();
                                switch (arrow) {
                                    case 'A': lastKey = 'w'; break; // up
                                    case 'B': lastKey = 's'; break; // down
                                    case 'C': lastKey = 'd'; break; // right
                                    case 'D': lastKey = 'a'; break; // left
                                }
                            } else {
                                lastKey = (char) next;
                            }
                        } else {
                            lastKey = Character.toLowerCase((char) c);
                        }
                    }
                }
            } catch (IOException e) {
                // Fall back gracefully
            } finally {
                setRawMode(false);
            }
        });
        inputThread.setDaemon(true);
        inputThread.start();
    }

    private void setRawMode(boolean enable) {
        try {
            String[] cmd;
            if (enable) {
                cmd = new String[]{"/bin/sh", "-c", "stty raw -echo </dev/tty"};
            } else {
                cmd = new String[]{"/bin/sh", "-c", "stty sane </dev/tty"};
            }
            Runtime.getRuntime().exec(cmd).waitFor();
        } catch (Exception e) {
            // Windows or restricted environment — fallback handled
        }
    }

    /**
     * Consume and return the last key pressed, then clear it.
     */
    public char pollKey() {
        char key = lastKey;
        lastKey = 0;
        return key;
    }

    /**
     * Peek at the last key without consuming it.
     */
    public char peekKey() {
        return lastKey;
    }

    public void stop() {
        running = false;
        setRawMode(false);
    }
}
