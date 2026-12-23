package com.runverse.endless.game;

/** A power-up waiting on the track. */
public final class Pickup {
    public static final float HEIGHT = 0.95f;
    public final PowerUp type;
    public final int lane;
    public final double z;

    Pickup(PowerUp type, int lane, double z) {
        this.type = type;
        this.lane = lane;
        this.z = z;
    }
}
