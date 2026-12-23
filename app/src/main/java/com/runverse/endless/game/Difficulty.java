package com.runverse.endless.game;

/** Maps running time to speed and obstacle density. Stages: 0 easy, 1 medium, 2 hard, 3 extreme. */
public final class Difficulty {
    private Difficulty() { }

    public static int stageAt(float time) {
        return time < 30f ? 0 : time < 60f ? 1 : time < 120f ? 2 : 3;
    }

    /** Forward speed. Always rising, but levels off at 26 m/s so endless runs stay playable. */
    public static float speedAt(float time) {
        if (time < 30f) return lerp(10f, 13f, Math.max(0f, time) / 30f);
        if (time < 60f) return lerp(13f, 16f, (time - 30f) / 30f);
        if (time < 120f) return lerp(16f, 20f, (time - 60f) / 60f);
        return 26f - 6f * (float) Math.exp(-(time - 120f) / 180f);
    }

    /** Clear running time between obstacle rows. Never less than a full jump plus reaction time. */
    public static float rowGapSeconds(float time) {
        if (time < 30f) return lerp(1.7f, 1.45f, Math.max(0f, time) / 30f);
        if (time < 60f) return lerp(1.45f, 1.25f, (time - 30f) / 30f);
        if (time < 120f) return lerp(1.25f, 1.05f, (time - 60f) / 60f);
        return lerp(1.05f, 0.92f, Math.min(1f, (time - 120f) / 180f));
    }

    public static int multiplierAt(float time) { return 1 + stageAt(time); }

    private static float lerp(float a, float b, float t) { return a + (b - a) * t; }
}
