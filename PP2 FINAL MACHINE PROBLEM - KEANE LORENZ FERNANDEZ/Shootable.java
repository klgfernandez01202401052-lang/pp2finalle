package com.spaceshooter.entities;

import java.util.List;

/**
 * Interface for entities that can shoot bullets.
 * Demonstrates interface-based polymorphism.
 */
public interface Shootable {
    Bullet shoot();
    boolean canShoot();
}
