package com.runverse.endless.game;

import static com.runverse.endless.game.GameConfig.*;

/** Swept box checks, so fast obstacles cannot be passed through on a slow frame. */
final class CollisionRules {
    enum Hit { NONE, SIDE_BUMP, CRASH }

    private static final float VERTICAL_FORGIVENESS = 0.15f;

    private CollisionRules() { }

    /**
     * @param front obstacle front face relative to the player, in metres ahead
     * @param moved how far the obstacle closed on the player this step
     */
    static Hit check(PlayerMotor player, ObstacleType type, int lane, float front, float moved) {
        if (front >= PLAYER_HALF_DEPTH) return Hit.NONE;
        if (front + type.length <= -PLAYER_HALF_DEPTH - moved) return Hit.NONE;
        if (Math.abs(player.x() - laneX(lane)) >= type.halfWidth + PLAYER_HALF_WIDTH) return Hit.NONE;
        if (player.y() + VERTICAL_FORGIVENESS >= type.top) return Hit.NONE;
        if (player.y() + player.height() <= type.bottom) return Hit.NONE;

        // Already level with the obstacle before this step, so the contact came from the side.
        boolean alongside = front + moved < PLAYER_HALF_DEPTH;
        return alongside && player.changingLane() ? Hit.SIDE_BUMP : Hit.CRASH;
    }

    static boolean touches(PlayerMotor player, int lane, float y, float ahead, float moved) {
        return ahead < 0.7f && ahead > -0.7f - moved
                && Math.abs(player.x() - laneX(lane)) < 0.95f
                && y > player.y() - 0.4f && y < player.y() + player.height() + 0.5f;
    }
}
