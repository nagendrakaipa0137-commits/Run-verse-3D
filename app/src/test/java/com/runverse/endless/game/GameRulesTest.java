package com.runverse.endless.game;

import static org.junit.Assert.*;

import com.runverse.endless.game.CollisionRules.Hit;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class GameRulesTest {
    @Test public void jumpIsTheSameAtEveryFrameRate() {
        for (int fps : new int[] {20, 30, 60, 120}) {
            PlayerMotor p = new PlayerMotor();
            float peak = 0, air = 0;
            p.jump();
            while (!p.grounded()) { p.tick(1f / fps); peak = Math.max(peak, p.y()); air += 1f / fps; }
            assertEquals(2f, peak, 0.08f);
            assertEquals(0.66f, air, 1f / fps + 0.001f);
        }
    }

    @Test public void playerStaysOnTheRoad() {
        PlayerMotor p = new PlayerMotor();
        assertTrue(p.moveLane(-1));
        assertFalse(p.moveLane(-1));
    }

    @Test public void swipeDownInTheAirSlidesOnLanding() {
        PlayerMotor p = new PlayerMotor();
        p.jump(); p.tick(0.1f); p.slide();
        for (int i = 0; i < 12; i++) p.tick(1f / 60);
        assertTrue(p.grounded() && p.sliding());
    }

    @Test public void collisions() {
        PlayerMotor p = new PlayerMotor();
        assertEquals(Hit.CRASH, CollisionRules.check(p, ObstacleType.BARRIER, 1, 0.1f, 0.4f));
        assertEquals(Hit.NONE, CollisionRules.check(p, ObstacleType.BARRIER, 0, 0.1f, 0.4f));
        assertEquals(Hit.CRASH, CollisionRules.check(p, ObstacleType.GATE, 1, 0.1f, 0.4f));
        assertEquals("slow frames cannot skip obstacles", Hit.CRASH, CollisionRules.check(p, ObstacleType.BARRIER, 1, -3f, 4f));
        p.slide();
        assertEquals(Hit.NONE, CollisionRules.check(p, ObstacleType.GATE, 1, 0.1f, 0.4f));
    }

    @Test public void steeringIntoABusIsABump() {
        PlayerMotor p = new PlayerMotor();
        p.moveLane(1);
        Hit hit = Hit.NONE;
        for (int i = 0; i < 12 && hit == Hit.NONE; i++) { p.tick(1f / 60); hit = CollisionRules.check(p, ObstacleType.BUS, 2, -3f, 0.2f); }
        assertEquals(Hit.SIDE_BUMP, hit);
        p.bounceBack();
        assertEquals(1, p.lane());
    }

    @Test public void speedRisesAndIsCapped() {
        for (float t = 0; t < 7200; t += 0.5f) assertTrue(Difficulty.speedAt(t + 0.5f) >= Difficulty.speedAt(t) - 0.0001f);
        assertTrue(Difficulty.speedAt(7200) <= 26f);
    }

    @Test public void everyRowLeavesAWayThrough() {
        for (int seed = 0; seed < 300; seed++) {
            TrackGenerator g = new TrackGenerator(seed, new WorldMap(seed % 4, seed));
            List<Obstacle> all = new ArrayList<>();
            for (double d = 0; d < 6000; d += 100) g.generate(d + 155, d, (float) (d / 18), all, new ArrayList<>(), new ArrayList<>());
            for (int i = 0, j; i < all.size(); i = j) {
                int solid = 0;
                double end = 0;
                for (j = i; j < all.size() && all.get(j).z == all.get(i).z; j++) {
                    Obstacle o = all.get(j);
                    if (o.type.solid) solid++;
                    end = Math.max(end, o.z + o.type.length + (o.type.moving() ? o.maxLead : 0));
                }
                assertTrue(solid < 3);
                if (j < all.size()) assertTrue("rows overlap", all.get(j).z >= end);
            }
        }
    }

    @Test public void worldsFollowThePlanThenNeverRepeatBackToBack() {
        WorldMap map = new WorldMap(WorldMap.CITY, 3);
        float[] seconds = {30, 60, 120, 180, 225};
        double at = 0, metres = 0;
        float time = 0;
        for (int change = 0; change < 60; change++) {
            double next = map.changeAfter(at);
            if (change < seconds.length) {
                for (; time < seconds[change]; time += 0.01f) metres += Difficulty.speedAt(time) * 0.01;
                assertEquals(metres, next, 26);
            }
            if (change < 3) assertEquals(change + 1, map.worldAt(next));
            assertNotEquals(map.worldAt(next - 1), map.worldAt(next));
            at = next;
        }
    }

    @Test public void scenerySwitchesOnWholeBlocks() {
        WorldMap map = new WorldMap(2, 9);
        for (double z = -200; z < 50000; z = Math.floor(z / 24) * 24 + 24) assertEquals(map.worldAt(z), map.worldAt(z + 23.9));
    }

    /** With no input the run must end: collisions really are connected to the session. */
    @Test public void standingStillCrashes() {
        for (int seed = 0; seed < 50; seed++) {
            GameSession s = new GameSession(seed, seed % 4);
            int events = 0;
            for (int i = 0; i < 60 * 120 && (events & GameSession.CRASHED) == 0; i++) events = s.tick(1f / 60);
            assertTrue((events & GameSession.CRASHED) != 0);
        }
    }

    @Test public void botSurvivesAt60Fps() { for (int seed = 0; seed < 200; seed++) runBot(seed, 300, 1f / 60); }
    @Test public void botSurvivesAt25Fps() { for (int seed = 500; seed < 700; seed++) runBot(seed, 300, 1f / 25); }

    @Test public void botSurvivesAnHour() {
        GameSession s = runBot(7, 3600, 1f / 60);
        assertTrue(s.distance() > 80000);
        assertTrue(s.coinCount() > 1000);
        assertTrue("old objects are removed", s.obstacles.size() < 60 && s.coins.size() < 120);
    }

    private static GameSession runBot(int seed, float seconds, float dt) {
        GameSession s = new GameSession(seed, seed % 4);
        while (s.time() < seconds) {
            Autopilot.steer(s);
            if ((s.tick(dt) & (GameSession.CRASHED | GameSession.BUMPED | GameSession.SHIELD_BROKEN)) != 0) fail("seed " + seed + " hit something at " + s.time() + " s");
        }
        return s;
    }

}
