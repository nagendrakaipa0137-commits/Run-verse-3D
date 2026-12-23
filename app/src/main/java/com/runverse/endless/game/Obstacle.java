package com.runverse.endless.game;

/** One obstacle on the track. */
public final class Obstacle {
    static final float MOVING_SPEED = 7f;

    public final ObstacleType type;
    public final int lane, world;
    /** Distance along the track of the front face. */
    public final double z;
    /** How far past z a moving obstacle may wait, so it never overlaps the next row. */
    final float maxLead;
    float lastFront = Float.MAX_VALUE;

    Obstacle(ObstacleType type, int lane, int world, double z, float maxLead) {
        this.type = type;
        this.lane = lane;
        this.world = world;
        this.z = z;
        this.maxLead = maxLead;
    }

    /** Where the front face is now. Moving obstacles reach z exactly as the player does. */
    public double frontAt(double distance, float playerSpeed) {
        if (!type.moving()) return z;
        return z + Math.min(maxLead, (z - distance) * MOVING_SPEED / playerSpeed);
    }
}
