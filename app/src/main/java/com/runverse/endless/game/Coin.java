package com.runverse.endless.game;

/** One coin on the track. */
public final class Coin {
    public final int lane;
    public final float y;
    public final double z;
    /** 0 = resting, 1 = pulled all the way to the player by the magnet. */
    float pull;

    Coin(int lane, float y, double z) {
        this.lane = lane;
        this.y = y;
        this.z = z;
    }

    public float x(PlayerMotor player) { return mix(GameConfig.laneX(lane), player.x()); }
    public float height(PlayerMotor player) { return mix(y, player.y() + 0.9f); }
    public float ahead(double distance) { return mix((float) (z - distance), 0f); }

    private float mix(float from, float to) { return from + (to - from) * pull * pull; }
}
