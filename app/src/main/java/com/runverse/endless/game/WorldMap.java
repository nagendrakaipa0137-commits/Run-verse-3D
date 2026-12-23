package com.runverse.endless.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Which world each stretch of track belongs to. The first four follow the plan, then they repeat in random order forever. */
public final class WorldMap {
    public static final int CITY = 0, JUNGLE = 1, DESERT = 2, SNOW = 3, COUNT = 4;
    /** Worlds change on whole scenery blocks of this length. */
    public static final float BLOCK = 24f;

    private static final float[] CHANGE_TIMES = {30, 60, 120, 180};
    private static final float LATER_WORLD_SECONDS = 45, STEP = 0.05f;

    private final Random random;
    private final List<Integer> worlds = new ArrayList<>();
    private final List<Double> starts = new ArrayList<>();
    private double distance;
    private float time;

    public WorldMap(int firstWorld, long seed) {
        random = new Random(seed);
        worlds.add(firstWorld);
        starts.add(Double.NEGATIVE_INFINITY);
    }

    public int worldAt(double z) {
        extend(z);
        int i = starts.size() - 1;
        while (starts.get(i) > z) i--;
        return worlds.get(i);
    }

    /** Where the first world change after z happens. */
    public double changeAfter(double z) {
        extend(z);
        int i = starts.size() - 1;
        while (i > 0 && starts.get(i - 1) > z) i--;
        return starts.get(i);
    }

    private void extend(double z) {
        while (starts.get(starts.size() - 1) <= z) {
            int changes = starts.size() - 1, previous = worlds.get(changes);
            float target = changes < CHANGE_TIMES.length ? CHANGE_TIMES[changes]
                    : CHANGE_TIMES[CHANGE_TIMES.length - 1] + (changes - CHANGE_TIMES.length + 1) * LATER_WORLD_SECONDS;
            // Speed depends only on running time, so the distance of a future moment is known exactly.
            for (; time < target; time += STEP) distance += Difficulty.speedAt(time) * STEP;
            starts.add(Math.ceil(distance / BLOCK) * BLOCK);
            worlds.add((previous + (changes < COUNT - 1 ? 1 : 1 + random.nextInt(COUNT - 1))) % COUNT);
        }
    }
}
