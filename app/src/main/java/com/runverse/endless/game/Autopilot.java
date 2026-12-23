package com.runverse.endless.game;

/** Plays the game by sight. Used by the unit tests and, in debug builds only, for long runs on a phone. */
public final class Autopilot {
    private Autopilot() { }

    /** Picks a lane without a solid obstacle, then jumps or slides as needed. */
    public static void steer(GameSession s) {
        double d = s.distance(), row = Double.MAX_VALUE;
        boolean inside = false;
        for (Obstacle o : s.obstacles) {
            if (o.z >= d + 0.3) row = Math.min(row, o.z);
            else if (o.z + o.type.length + 0.4 > d) inside = true;
        }
        if (row == Double.MAX_VALUE) return;
        ObstacleType[] lanes = new ObstacleType[3];
        for (Obstacle o : s.obstacles) if (o.z == row) lanes[o.lane] = o.type;
        PlayerMotor p = s.player;
        if (!inside && !p.changingLane()) {
            int best = -1;
            // Power-ups always sit in a lane that is safe for the next row.
            for (Pickup u : s.pickups) if (u.z > d && u.z < row) best = u.lane;
            if (best < 0)
                for (int l = 0; l < 3; l++)
                    if ((lanes[l] == null || !lanes[l].solid) && (best < 0 || Math.abs(l - p.lane()) < Math.abs(best - p.lane()))) best = l;
            if (best != p.lane()) s.move(Integer.signum(best - p.lane()));
        }
        float eta = (float) (row - d) / s.speed();
        if (lanes[p.lane()] == ObstacleType.BARRIER && eta < 0.28f && p.grounded()) s.jump();
        if (lanes[p.lane()] == ObstacleType.GATE && eta < 0.2f && !p.sliding()) s.slide();
    }
}
