package com.runverse.endless.game;

/** All gameplay tuning in one place. Units are metres and seconds. */
public final class GameConfig {
    public static final float LANE_WIDTH = 2.2f;
    public static final float LANE_CHANGE_TIME = 0.16f;
    /** Frozen Mountain is slippery: changing lane takes longer. */
    public static final float ICE_LANE_CHANGE_TIME = 0.24f;

    public static final float JUMP_AIR_TIME = 0.66f;
    public static final float JUMP_HEIGHT = 2f;
    public static final float GRAVITY = 8f * JUMP_HEIGHT / (JUMP_AIR_TIME * JUMP_AIR_TIME);
    public static final float JUMP_VELOCITY = 4f * JUMP_HEIGHT / JUMP_AIR_TIME;
    public static final float FAST_FALL_VELOCITY = -22f;
    public static final float SLIDE_TIME = 0.65f;
    public static final float INPUT_BUFFER_TIME = 0.15f;

    public static final float STAND_HEIGHT = 1.7f;
    public static final float SLIDE_HEIGHT = 0.75f;
    public static final float PLAYER_HALF_WIDTH = 0.32f;
    public static final float PLAYER_HALF_DEPTH = 0.3f;

    /** A second side bump inside this window ends the run. */
    public static final float STUMBLE_TIME = 4f;
    public static final float BUMP_GRACE_TIME = 0.3f;

    public static final float FIRST_ROW_DISTANCE = 45f;
    public static final float VIEW_DISTANCE = 170f;
    public static final float DESPAWN_BEHIND = 16f;
    public static final int COIN_SCORE = 10;
    public static final int SMASH_SCORE = 25;

    /** Launch speed with the jump booster: about 3.6 m high. */
    public static final float BOOSTED_JUMP = 1.35f;
    public static final float MAGNET_RANGE = 13f;
    public static final float MAGNET_PULL_TIME = 0.3f;
    /** Extra speed at full rocket power, as a share of normal speed. */
    public static final float ROCKET_BOOST = 0.8f;
    /** Safe time after a rocket ends or a shield breaks. */
    public static final float SAFE_TIME = 1f;
    public static final float FIRST_PICKUP_TIME = 7f, MIN_PICKUP_GAP = 8f, MAX_PICKUP_GAP = 13f;

    private GameConfig() { }

    public static float laneX(int lane) { return (lane - 1) * LANE_WIDTH; }
}
