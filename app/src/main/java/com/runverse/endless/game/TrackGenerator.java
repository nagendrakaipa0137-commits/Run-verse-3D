package com.runverse.endless.game;

import java.util.List;
import java.util.Random;

/**
 * Endless obstacle and coin layout. Every row keeps one "route" lane that is open, jumpable or
 * slidable and at most one lane away from the last row's route, so a run can always continue.
 */
public final class TrackGenerator {
    private final Random random;
    private final WorldMap worlds;
    private double nextRow = GameConfig.FIRST_ROW_DISTANCE;
    private double lastRowEnd = 12;
    private int routeLane = 1;
    private float nextPickup = GameConfig.FIRST_PICKUP_TIME;
    private PowerUp lastPickup;

    public TrackGenerator(long seed, WorldMap worlds) {
        random = new Random(seed);
        this.worlds = worlds;
    }

    /** Adds everything new up to {@code limit} to the lists. */
    public void generate(double limit, double distance, float time, List<Obstacle> obstacles, List<Coin> coins, List<Pickup> pickups) {
        while (nextRow < limit) {
            float arrival = time + (float) ((nextRow - distance) / Difficulty.speedAt(time));
            addRow(arrival, obstacles, coins, pickups);
        }
    }

    private void addRow(float time, List<Obstacle> obstacles, List<Coin> coins, List<Pickup> pickups) {
        int stage = Difficulty.stageAt(time), world = worlds.worldAt(nextRow);
        float speed = Difficulty.speedAt(time);
        float gap = Difficulty.rowGapSeconds(time) * speed;

        routeLane = Math.max(0, Math.min(2, routeLane + random.nextInt(3) - 1));
        float length = 0f;
        ObstacleType routeType = null;
        for (int lane = 0; lane < 3; lane++) {
            ObstacleType type;
            if (lane == routeLane) {
                if (!chance(0.3f + 0.1f * stage)) continue;
                type = routeType = chance(0.55f) ? ObstacleType.BARRIER : ObstacleType.GATE;
            } else {
                if (!chance(0.6f + 0.1f * stage)) continue;
                type = sideObstacle(stage, world);
            }
            obstacles.add(new Obstacle(type, lane, world, nextRow, gap * 0.45f));
            length = Math.max(length, type.length);
        }
        if (time >= nextPickup) {
            // In the clear stretch before the row, in the lane that is safe to stay in.
            lastPickup = choosePowerUp();
            pickups.add(new Pickup(lastPickup, routeLane, lastRowEnd + (nextRow - lastRowEnd) * 0.55));
            nextPickup = time + GameConfig.MIN_PICKUP_GAP + random.nextFloat() * (GameConfig.MAX_PICKUP_GAP - GameConfig.MIN_PICKUP_GAP);
        } else if (chance(0.75f)) addCoins(speed, routeType, coins);
        lastRowEnd = nextRow + length;
        nextRow = lastRowEnd + gap;
    }

    /** Weighted choice that never gives the same power-up twice in a row. */
    private PowerUp choosePowerUp() {
        int total = 0;
        for (PowerUp p : PowerUp.values()) if (p != lastPickup) total += p.chance;
        int roll = random.nextInt(total);
        for (PowerUp p : PowerUp.values()) if (p != lastPickup && (roll -= p.chance) < 0) return p;
        throw new AssertionError();
    }

    private ObstacleType sideObstacle(int stage, int world) {
        float roll = random.nextFloat();
        if (roll < 0.2f) return ObstacleType.BARRIER;
        if (roll < 0.35f) return ObstacleType.GATE;
        if (stage > 0 && roll < 0.6f) return world == WorldMap.CITY ? ObstacleType.MOVING_CAR : ObstacleType.ROLLER;
        return roll < 0.75f ? ObstacleType.CAR : ObstacleType.BUS;
    }

    private void addCoins(float speed, ObstacleType blockedBy, List<Coin> coins) {
        if (blockedBy == ObstacleType.BARRIER) {
            // Follow the jump curve, centred over the barrier.
            double centre = nextRow + blockedBy.length * 0.5;
            for (int i = -3; i <= 3; i++) {
                float t = i * 0.1f, phase = 2f * t / GameConfig.JUMP_AIR_TIME;
                float y = 0.8f + GameConfig.JUMP_HEIGHT * Math.max(0f, 1f - phase * phase);
                coins.add(new Coin(routeLane, y, centre + t * speed));
            }
            return;
        }
        // A straight trail that leads the player into the route lane and through the row.
        boolean gate = blockedBy != null;
        float spacing = speed * 0.11f;
        double end = nextRow + (gate ? 1 : 0);
        double start = Math.max(end - spacing * 6, lastRowEnd + speed * 0.3);
        for (double z = start; z <= end; z += spacing) coins.add(new Coin(routeLane, gate ? 0.5f : 0.8f, z));
    }

    private boolean chance(float probability) { return random.nextFloat() < probability; }
}
