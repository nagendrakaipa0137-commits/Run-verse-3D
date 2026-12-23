package com.runverse.endless.render;

/** Sky and light colours for each world, blended while the runner crosses into the next one. */
final class Palette {
    /** Rows: horizon and fog, high sky, sunlight, shade. */
    private static final float[][][] WORLDS = {
            {{0.79f, 0.94f, 1f}, {0.23f, 0.66f, 0.96f}, {1.08f, 1.04f, 0.96f}, {0.56f, 0.56f, 0.76f}},
            {{0.77f, 0.93f, 0.72f}, {0.18f, 0.62f, 0.62f}, {1.08f, 1.07f, 0.88f}, {0.46f, 0.60f, 0.60f}},
            {{1f, 0.86f, 0.64f}, {0.33f, 0.64f, 0.92f}, {1.12f, 1.02f, 0.86f}, {0.70f, 0.55f, 0.62f}},
            {{0.86f, 0.93f, 1f}, {0.38f, 0.52f, 0.86f}, {1.02f, 1.03f, 1.06f}, {0.60f, 0.69f, 0.90f}},
    };

    final float[] horizon = new float[3], zenith = new float[3], sun = new float[3], shade = new float[3];

    void blend(int from, int to, float amount) {
        float[][] out = {horizon, zenith, sun, shade};
        for (int i = 0; i < 4; i++)
            for (int c = 0; c < 3; c++) out[i][c] = WORLDS[from][i][c] + (WORLDS[to][i][c] - WORLDS[from][i][c]) * amount;
    }
}
