package com.spaceshooter.ui;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Swing-based input handler. Replaces the stty/terminal InputHandler.
 * Attaches a KeyListener to the game panel — works on Windows, macOS, Linux
 * with no raw-mode hacks required.
 *
 * Maps arrow keys → WASD equivalents so the rest of Game.java needs no changes.
 */
public class SwingInputHandler {

    private volatile char lastKey = 0;

    public SwingInputHandler(JComponent target) {
        target.setFocusable(true);
        target.requestFocusInWindow();
        target.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:  case KeyEvent.VK_A: lastKey = 'a'; break;
                    case KeyEvent.VK_RIGHT: case KeyEvent.VK_D: lastKey = 'd'; break;
                    case KeyEvent.VK_UP:    case KeyEvent.VK_W: lastKey = 'w'; break;
                    case KeyEvent.VK_DOWN:  case KeyEvent.VK_S: lastKey = 's'; break;
                    case KeyEvent.VK_SPACE:                     lastKey = ' '; break;
                    case KeyEvent.VK_P:                         lastKey = 'p'; break;
                    case KeyEvent.VK_Q:
                    case KeyEvent.VK_ESCAPE:                    lastKey = 'q'; break;
                    case KeyEvent.VK_ENTER:                     lastKey = '\n'; break;
                    default: break;
                }
            }
        });
    }

    /** Consume and return the last key pressed, then clear it. */
    public char pollKey() {
        char k = lastKey;
        lastKey = 0;
        return k;
    }

    public void stop() { /* nothing to clean up */ }
}
