package com.runverse.endless.game;

/** Obstacles and their collision sizes. The art in render/Art is built to match. */
public enum ObstacleType {
    BARRIER(0.5f, 0.95f, 0f, 0.9f, false),
    GATE(0.4f, 1f, 1.05f, 3.2f, false),
    CAR(3.8f, 0.85f, 0f, 1.5f, true),
    BUS(8f, 0.95f, 0f, 3f, true),
    MOVING_CAR(3.8f, 0.85f, 0f, 1.5f, true),
    /** Rolling log, stone or snowball, depending on the world. */
    ROLLER(1.6f, 0.85f, 0f, 1.6f, true);

    public final float length, halfWidth, bottom, top;
    /** Must be avoided by changing lane. */
    public final boolean solid;

    public boolean moving() { return this == MOVING_CAR || this == ROLLER; }

    ObstacleType(float length, float halfWidth, float bottom, float top, boolean solid) {
        this.length = length;
        this.halfWidth = halfWidth;
        this.bottom = bottom;
        this.top = top;
        this.solid = solid;
    }
}
