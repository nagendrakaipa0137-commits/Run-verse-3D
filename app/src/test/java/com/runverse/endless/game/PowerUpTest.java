package com.runverse.endless.game;

import static org.junit.Assert.*;

import java.util.EnumSet;
import java.util.Set;
import org.junit.Test;

public class PowerUpTest {
    private static final float DT = 1f / 60;

    private static GameSession session() {
        GameSession s = new GameSession(5, WorldMap.CITY);
        s.obstacles.clear();
        s.coins.clear();
        s.pickups.clear();
        return s;
    }

    /** Runs straight at one obstacle 12 m ahead and returns everything that happened. */
    private static int hit(GameSession s, ObstacleType type) {
        s.obstacles.clear();
        Obstacle target = new Obstacle(type, 1, 0, s.distance() + 12, 0);
        s.obstacles.add(target);
        int events = 0;
        for (int i = 0; i < 90; i++) {
            events |= s.tick(DT);
            s.obstacles.removeIf(o -> o != target);
        }
        return events;
    }

    @Test public void shieldSavesExactlyOneCrash() {
        GameSession s = session();
        s.give(PowerUp.SHIELD);
        int first = hit(s, ObstacleType.BUS);
        assertTrue((first & GameSession.SHIELD_BROKEN) != 0);
        assertEquals(0, first & GameSession.CRASHED);
        assertFalse(s.has(PowerUp.SHIELD));
        assertTrue((hit(s, ObstacleType.BUS) & GameSession.CRASHED) != 0);
    }

    @Test public void rocketIsFasterAndSmashesThrough() {
        GameSession s = session();
        s.give(PowerUp.ROCKET);
        int events = hit(s, ObstacleType.BUS);
        assertTrue((events & GameSession.SMASHED) != 0);
        assertEquals(0, events & GameSession.CRASHED);
        assertEquals(1.8f * Difficulty.speedAt(s.time()), s.speed(), 0.01f);
        while (s.has(PowerUp.ROCKET)) { s.obstacles.clear(); s.tick(DT); }
        assertEquals("still safe just after the rocket ends", 0, hitSoon(s) & GameSession.CRASHED);
    }

    private static int hitSoon(GameSession s) {
        s.obstacles.clear();
        s.obstacles.add(new Obstacle(ObstacleType.BARRIER, 1, 0, s.distance() + 4, 0));
        int events = 0;
        for (int i = 0; i < 30; i++) events |= s.tick(DT);
        return events;
    }

    @Test public void magnetPullsCoinsFromOtherLanes() {
        for (boolean magnet : new boolean[] {false, true}) {
            GameSession s = session();
            if (magnet) s.give(PowerUp.MAGNET);
            for (int i = 0; i < 5; i++) s.coins.add(new Coin(i % 2 * 2, 0.8f, 10 + i));
            for (int i = 0; i < 120; i++) { s.obstacles.clear(); s.pickups.clear(); s.coins.removeIf(c -> c.z > 20); s.tick(DT); }
            assertEquals(magnet ? 5 : 0, s.coinCount());
        }
    }

    @Test public void doubleCoinsCountTwice() {
        GameSession s = session();
        s.give(PowerUp.DOUBLE_COINS);
        s.coins.add(new Coin(1, 0.8f, 5));
        for (int i = 0; i < 60; i++) { s.obstacles.clear(); s.coins.removeIf(c -> c.z > 6); s.tick(DT); }
        assertEquals(2, s.coinCount());
    }

    @Test public void jumpBoostClearsACar() {
        for (boolean boosted : new boolean[] {false, true}) {
            GameSession s = session();
            if (boosted) s.give(PowerUp.JUMP_BOOST);
            Obstacle car = new Obstacle(ObstacleType.CAR, 1, 0, 6, 0);
            int events = 0;
            boolean jumped = false;
            for (int i = 0; i < 90; i++) {
                s.obstacles.removeIf(o -> o != car);
                if (i == 0) s.obstacles.add(car);
                if (!jumped && car.z - s.distance() < 2.2) { s.jump(); jumped = true; }
                events |= s.tick(DT);
            }
            assertEquals(!boosted, (events & GameSession.CRASHED) != 0);
        }
    }

    @Test public void timersRunOut() {
        for (PowerUp p : PowerUp.values()) {
            if (p == PowerUp.SHIELD) continue;
            GameSession s = session();
            s.give(p);
            assertEquals(1f, s.remaining(p), 0.001f);
            for (float t = 0; t < p.seconds + 0.1f; t += DT) { s.obstacles.clear(); s.pickups.clear(); s.tick(DT); }
            assertFalse(s.has(p));
        }
    }

    @Test public void everyPowerUpAppearsAndIsReachable() {
        Set<PowerUp> seen = EnumSet.noneOf(PowerUp.class);
        int count = 0;
        for (int seed = 0; seed < 20; seed++) {
            GameSession s = new GameSession(seed, seed % 4);
            while (s.time() < 120) {
                Autopilot.steer(s);
                if ((s.tick(DT) & GameSession.POWERED_UP) != 0) { seen.add(s.lastPower()); count++; }
            }
        }
        assertEquals(PowerUp.values().length, seen.size());
        assertTrue("about one every ten seconds, found " + count, count > 150 && count < 280);
    }
}
