package com.runverse.endless.render;

import static com.runverse.endless.render.Art.*;

import com.runverse.endless.game.PowerUp;

/** Models for the power-ups, about 0.9 m across and centred on the origin. */
final class PowerArt {
    private static final int GREEN = hex(0x2EC46B), BLUE = hex(0x2F6BFF), GOLD = hex(0xFFC928), ORANGE = hex(0xFF7A1A), RED = hex(0xFF3B4E), PALE = hex(0xEAF1FF);

    private PowerArt() { }

    static Mesh model(PowerUp type) {
        MeshBuilder m = new MeshBuilder();
        switch (type) {
            case MAGNET:
                for (int i = 0; i <= 8; i++) {
                    double a = Math.PI + Math.PI * i / 8;
                    m.turn(0, 0, (float) Math.toDegrees(a)).blob((float) Math.cos(a) * 0.3f, -0.05f + (float) Math.sin(a) * 0.3f, 0, 0.24f, 0.2f, 0.24f, RED, 0.4f, 8, 6);
                }
                for (int side = -1; side <= 1; side += 2)
                    m.blob(side * 0.3f, 0.08f, 0, 0.24f, 0.28f, 0.24f, RED, 0.25f).blob(side * 0.3f, 0.32f, 0, 0.25f, 0.22f, 0.25f, PALE, 0.25f);
                break;
            case SHIELD:
                m.blob(0, 0.12f, 0, 0.84f, 0.62f, 0.2f, GOLD, 0.45f).turn(0, 0, 45).blob(0, -0.14f, 0, 0.56f, 0.56f, 0.2f, GOLD, 0.35f);
                m.blob(0, 0.13f, 0, 0.68f, 0.48f, 0.27f, BLUE, 0.45f).turn(0, 0, 45).blob(0, -0.12f, 0, 0.44f, 0.44f, 0.27f, BLUE, 0.35f);
                m.box(0, 0.04f, 0, 0.12f, 0.46f, 0.31f, PALE).box(0, 0.1f, 0, 0.4f, 0.12f, 0.31f, PALE);
                break;
            case ROCKET:
                m.blob(0, 0, 0, 0.4f, 0.8f, 0.4f, PALE, 0.8f).cylinder(0, 0.4f, 0, 0.17f, 0.01f, 0.3f, RED, 12);
                m.cylinder(0, -0.38f, 0, 0.17f, 0.12f, 0.12f, hex(0x4A5170), 12).blob(0, 0.12f, 0.17f, 0.2f, 0.2f, 0.12f, hex(0x3BA7F5), 1).blob(0, 0.12f, -0.17f, 0.2f, 0.2f, 0.12f, hex(0x3BA7F5), 1);
                for (int side = -1; side <= 1; side += 2) m.turn(0, 0, side * 24).box(side * 0.24f, -0.24f, 0, 0.12f, 0.36f, 0.08f, ORANGE);
                m.turn(180, 0, 0).cylinder(0, -0.56f, 0, 0.11f, 0.01f, 0.28f, glow(0xFFD23F), 10);
                break;
            case DOUBLE_COINS:
                for (int i = 0; i < 2; i++) {
                    float x = i == 0 ? -0.16f : 0.16f, y = i == 0 ? -0.1f : 0.12f, z = i == 0 ? -0.09f : 0.09f;
                    m.turn(90, 0, 0).cylinder(x, y, z, 0.34f, 0.34f, 0.1f, hex(0xFFB300), 18).turn(90, 0, 0).cylinder(x, y, z, 0.26f, 0.26f, 0.13f, 0x80FFE066, 18);
                    m.box(x, y, z, 0.09f, 0.28f, 0.16f, hex(0xFF9F1C));
                }
                break;
            case JUMP_BOOST:
                for (int i = 0; i < 2; i++)
                    for (int side = -1; side <= 1; side += 2)
                        m.turn(0, 0, side * 45).blob(side * 0.17f, 0.2f - i * 0.36f, 0, 0.17f, 0.56f, 0.2f, i == 0 ? GREEN : hex(0x8BEFA9), 0.35f);
                break;
        }
        return m.build();
    }

    /** Glowing ring on the ground, so power-ups stand out from far away. */
    static Mesh ring(PowerUp type) {
        int[] colors = {0xFF6B7A, 0x6FA0FF, 0xFFA04D, 0xFFE066, 0x7DF0A2};
        MeshBuilder m = new MeshBuilder();
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * i / 8;
            m.turn(0, (float) Math.toDegrees(a), 0).blob((float) Math.cos(a) * 0.72f, 0.05f, -(float) Math.sin(a) * 0.72f, 0.1f, 0.08f, 0.24f, glow(colors[type.ordinal()]), 0.8f, 6, 4);
        }
        return m.build();
    }
}
