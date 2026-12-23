package com.runverse.endless.game;

import java.util.ArrayList;
import java.util.List;

/** One complete run: movement, track, collisions, power-ups and score. No Android code, so it can be unit tested. */
public final class GameSession {
    public static final int JUMPED = 1, SLID = 2, MOVED = 4, LANDED = 8, COIN = 16, BUMPED = 32, CRASHED = 64, NEW_WORLD = 128,
            POWERED_UP = 256, SMASHED = 512, SHIELD_BROKEN = 1024;

    public final WorldMap worlds;
    public final PlayerMotor player = new PlayerMotor();
    public final List<Obstacle> obstacles = new ArrayList<>();
    public final List<Coin> coins = new ArrayList<>();
    public final List<Pickup> pickups = new ArrayList<>();
    /** Coins picked up and obstacles destroyed in the last step, for effects. */
    public final List<Coin> collected = new ArrayList<>();
    public final List<Obstacle> smashed = new ArrayList<>();

    private final TrackGenerator track;
    /** Time left for each power-up. The shield has no timer: any value above zero means it is ready. */
    private final float[] powers = new float[PowerUp.values().length];
    private double distance, points;
    private int coinCount, world, events;
    private float time, stumble, bumpGrace, boost, safe;
    private Obstacle bumped;
    private PowerUp lastPower;
    private boolean over;

    public GameSession(long seed, int firstWorld) {
        worlds = new WorldMap(firstWorld, seed);
        world = firstWorld;
        track = new TrackGenerator(seed, worlds);
        spawn();
    }

    public double distance() { return distance; }
    public int score() { return (int) Math.min(Integer.MAX_VALUE, points); }
    public int coinCount() { return coinCount; }
    public float time() { return time; }
    public int world() { return world; }
    /** Current speed, including the rocket. */
    public float speed() { return Difficulty.speedAt(time) * (1f + GameConfig.ROCKET_BOOST * boost); }
    /** Rocket power from 0 to 1. */
    public float boost() { return boost; }
    public int multiplier() { return Difficulty.multiplierAt(time); }
    public PowerUp lastPower() { return lastPower; }
    public boolean has(PowerUp power) { return powers[power.ordinal()] > 0f; }

    /** Share of time left, from 0 to 1. */
    public float remaining(PowerUp power) {
        return power == PowerUp.SHIELD ? (has(power) ? 1f : 0f) : powers[power.ordinal()] / power.seconds;
    }

    public void move(int direction) { if (!over && player.moveLane(direction)) events |= MOVED; }
    public void jump() { if (!over && player.jump()) events |= JUMPED; }
    public void slide() { if (!over) { player.slide(); events |= SLID; } }

    /** Advances the run and returns what happened as a combination of the event flags. */
    public int tick(float dt) {
        collected.clear();
        smashed.clear();
        if (over) return 0;
        time += dt;
        tickPowers(dt);
        float speed = speed(), moved = speed * dt;
        if (stumble > 0f) stumble -= dt;

        boolean airborne = !player.grounded();
        boolean bufferedJump = player.tick(dt, world == WorldMap.SNOW ? GameConfig.ICE_LANE_CHANGE_TIME : GameConfig.LANE_CHANGE_TIME);
        if (airborne && (player.grounded() || bufferedJump)) events |= LANDED;
        if (bufferedJump) events |= JUMPED;

        distance += moved;
        points += moved * multiplier();
        spawn();
        collectPickups(moved);
        collectCoins(moved, dt);
        checkObstacles(speed, dt);

        if (worlds.worldAt(distance) != world) { world = worlds.worldAt(distance); events |= NEW_WORLD; }
        int result = events;
        events = 0;
        return result;
    }

    private void spawn() {
        track.generate(distance + GameConfig.VIEW_DISTANCE - 15, distance, time, obstacles, coins, pickups);
    }

    // ---------------------------------------------------------------- power-ups

    private void tickPowers(float dt) {
        if (safe > 0f) safe -= dt;
        for (PowerUp p : PowerUp.values()) {
            int i = p.ordinal();
            if (p == PowerUp.SHIELD || powers[i] <= 0f) continue;
            powers[i] = Math.max(0f, powers[i] - dt);
            if (p == PowerUp.ROCKET && powers[i] == 0f) safe = GameConfig.SAFE_TIME;
        }
        // The rocket builds up and fades quickly rather than jumping to full speed.
        float target = has(PowerUp.ROCKET) ? 1f : 0f;
        boost = boost < target ? Math.min(target, boost + dt * 3f) : Math.max(target, boost - dt * 2.5f);
        player.setJumpBoost(has(PowerUp.JUMP_BOOST));
    }

    public void give(PowerUp power) {
        powers[power.ordinal()] = power == PowerUp.SHIELD ? 1f : power.seconds;
        lastPower = power;
        events |= POWERED_UP;
    }

    private void collectPickups(float moved) {
        for (int i = pickups.size() - 1; i >= 0; i--) {
            Pickup p = pickups.get(i);
            float ahead = (float) (p.z - distance);
            boolean taken = CollisionRules.touches(player, p.lane, Pickup.HEIGHT, ahead, moved);
            if (taken) give(p.type);
            if (taken || ahead < -GameConfig.DESPAWN_BEHIND) pickups.remove(i);
        }
    }

    private void collectCoins(float moved, float dt) {
        boolean magnet = has(PowerUp.MAGNET);
        int value = has(PowerUp.DOUBLE_COINS) ? 2 : 1;
        for (int i = coins.size() - 1; i >= 0; i--) {
            Coin coin = coins.get(i);
            float ahead = (float) (coin.z - distance);
            // A coin that has started to fly always arrives, even if the magnet runs out.
            if (coin.pull > 0f || (magnet && ahead < GameConfig.MAGNET_RANGE && ahead > -1f)) coin.pull += dt / GameConfig.MAGNET_PULL_TIME;
            if (coin.pull >= 1f || CollisionRules.touches(player, coin.lane, coin.y, ahead, moved)) {
                coin.pull = Math.min(1f, coin.pull);
                coinCount += value;
                points += value * GameConfig.COIN_SCORE * multiplier();
                events |= COIN;
                collected.add(coin);
                coins.remove(i);
            } else if (ahead < -GameConfig.DESPAWN_BEHIND) {
                coins.remove(i);
            }
        }
    }

    // ---------------------------------------------------------------- obstacles

    private void checkObstacles(float speed, float dt) {
        if (bumpGrace > 0f) bumpGrace -= dt; else bumped = null;
        for (int i = obstacles.size() - 1; i >= 0; i--) {
            Obstacle o = obstacles.get(i);
            float front = (float) (o.frontAt(distance, speed) - distance);
            if (front < -GameConfig.DESPAWN_BEHIND) { obstacles.remove(i); continue; }
            float closed = o.lastFront == Float.MAX_VALUE ? 0f : Math.max(0f, o.lastFront - front);
            o.lastFront = front;
            if (over || o == bumped) continue;
            CollisionRules.Hit hit = CollisionRules.check(player, o.type, o.lane, front, closed);
            if (hit == CollisionRules.Hit.NONE) continue;

            if (has(PowerUp.ROCKET) || safe > 0f) {
                smash(i, o);
                points += GameConfig.SMASH_SCORE * multiplier();
            } else if (hit == CollisionRules.Hit.SIDE_BUMP && stumble <= 0f) {
                stumble = GameConfig.STUMBLE_TIME;
                bumped = o;
                bumpGrace = GameConfig.BUMP_GRACE_TIME;
                player.bounceBack();
                events |= BUMPED;
            } else if (has(PowerUp.SHIELD)) {
                powers[PowerUp.SHIELD.ordinal()] = 0f;
                safe = GameConfig.SAFE_TIME;
                smash(i, o);
                events |= SHIELD_BROKEN;
            } else {
                // A crash, or a second side bump too soon after the first.
                over = true;
                events |= CRASHED;
            }
        }
    }

    private void smash(int index, Obstacle o) {
        obstacles.remove(index);
        smashed.add(o);
        events |= SMASHED;
    }
}
