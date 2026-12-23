package com.runverse.endless.game;

import static com.runverse.endless.game.GameConfig.*;

/** Lane, jump and slide movement. */
public final class PlayerMotor {
    private int lane, previousLane;
    private float x, y, velocityY, slideTimer, jumpBuffer;
    private boolean grounded, slideOnLanding, jumpBoost;

    public PlayerMotor() { reset(); }

    public int lane() { return lane; }
    public float x() { return x; }
    public float y() { return y; }
    public float velocityY() { return velocityY; }
    public boolean grounded() { return grounded; }
    public boolean sliding() { return slideTimer > 0f; }
    public boolean changingLane() { return Math.abs(x - laneX(lane)) > 0.001f; }
    public float height() { return sliding() ? SLIDE_HEIGHT : STAND_HEIGHT; }

    public void reset() {
        lane = previousLane = 1;
        x = y = velocityY = slideTimer = jumpBuffer = 0f;
        grounded = true;
        slideOnLanding = jumpBoost = false;
    }

    void setJumpBoost(boolean on) { jumpBoost = on; }

    public boolean moveLane(int direction) {
        int target = lane + direction;
        if (target < 0 || target > 2) return false;
        previousLane = lane;
        lane = target;
        return true;
    }

    /** Returns true if the jump starts now. In the air it is remembered briefly instead. */
    public boolean jump() {
        if (!grounded) { jumpBuffer = INPUT_BUFFER_TIME; return false; }
        grounded = false;
        velocityY = JUMP_VELOCITY * (jumpBoost ? BOOSTED_JUMP : 1f);
        slideTimer = jumpBuffer = 0f;
        slideOnLanding = false;
        return true;
    }

    /** On the ground: slide. In the air: drop fast and slide on landing. */
    public void slide() {
        jumpBuffer = 0f;
        if (grounded) { slideTimer = SLIDE_TIME; return; }
        velocityY = FAST_FALL_VELOCITY;
        slideOnLanding = true;
    }

    /** Return to the lane the player came from after clipping the side of an obstacle. */
    public void bounceBack() {
        int from = previousLane;
        previousLane = lane;
        lane = from;
    }

    public boolean tick(float dt) { return tick(dt, LANE_CHANGE_TIME); }

    /** Advances one step. Returns true when a buffered jump fired. */
    public boolean tick(float dt, float laneChangeTime) {
        float target = laneX(lane);
        float step = LANE_WIDTH / laneChangeTime * dt;
        x = Math.abs(target - x) <= step ? target : x + Math.signum(target - x) * step;

        if (slideTimer > 0f) slideTimer = Math.max(0f, slideTimer - dt);
        if (jumpBuffer > 0f) jumpBuffer -= dt;
        if (grounded) return false;

        // Exact integration of constant acceleration, so jump height does not depend on frame rate.
        y += velocityY * dt - 0.5f * GRAVITY * dt * dt;
        velocityY -= GRAVITY * dt;
        if (y > 0f || velocityY > 0f) return false;

        y = velocityY = 0f;
        grounded = true;
        if (slideOnLanding) { slideOnLanding = false; slideTimer = SLIDE_TIME; }
        return jumpBuffer > 0f && jump();
    }
}
