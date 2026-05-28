package com.spaceshooter.managers;

import com.spaceshooter.entities.*;
import java.util.List;

/**
 * Detects and resolves collisions between game entities.
 * Demonstrates the Single Responsibility Principle.
 */
public class CollisionManager {

    /**
     * Process all collisions for a given frame.
     * @return total score earned from kills this frame
     */
    public int processCollisions(
            Player player,
            List<Enemy> enemies,
            List<Bullet> bullets,
            List<PowerUp> powerUps,
            List<String> eventLog) {

        int scoreEarned = 0;

        for (Bullet bullet : bullets) {
            if (!bullet.isAlive()) continue;

            // Player bullets vs enemies
            if (bullet.getDirection() == -1) {
                for (Enemy enemy : enemies) {
                    if (!enemy.isAlive()) continue;
                    if (bullet.collidesWith(enemy)) {
                        bullet.setAlive(false);
                        boolean killed = enemy.takeDamage(1);
                        if (killed) {
                            scoreEarned += enemy.getScoreValue();
                            eventLog.add("Enemy destroyed! +" + enemy.getScoreValue());
                        }
                        break;
                    }
                }
            }

            // Enemy bullets vs player
            if (bullet.getDirection() == 1 && bullet.isAlive()) {
                if (bullet.collidesWith(player)) {
                    bullet.setAlive(false);
                    boolean dead = player.hit();
                    if (!dead) {
                        eventLog.add(player.isShielded() ? "Shield absorbed hit!" : "Player hit!");
                    }
                }
            }
        }

        // Enemies reaching player row (direct collision)
        for (Enemy enemy : enemies) {
            if (!enemy.isAlive()) continue;
            if (enemy.getY() >= player.getY() && Math.abs(enemy.getX() - player.getX()) <= 1) {
                enemy.setAlive(false);
                boolean dead = player.hit();
                eventLog.add("Collision! Enemy destroyed!");
                scoreEarned += 50;
            }
        }

        // Player collects power-ups
        for (PowerUp pu : powerUps) {
            if (!pu.isAlive()) continue;
            if (pu.collidesWith(player)) {
                pu.collect();
                eventLog.add("Power-up: " + pu.getLabel() + "!");
            }
        }

        return scoreEarned;
    }
}
