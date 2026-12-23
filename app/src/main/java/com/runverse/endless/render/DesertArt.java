package com.runverse.endless.render;

import static com.runverse.endless.render.Art.*;

import com.runverse.endless.game.ObstacleType;
import java.util.Random;

/** Golden Desert: dunes, pyramids, palms, cacti and ancient ruins. */
final class DesertArt implements Art.WorldArt {
    private static final int SAND = hex(0xF5CF8A), SAND_LIGHT = hex(0xFBE0A8), SAND_DARK = hex(0xE3B36A), RUIN = hex(0xE6B878), RUIN_DARK = hex(0xC8955A),
            CACTUS = hex(0x4FAE6A), CACTUS_DARK = hex(0x3C8F57), PALM = hex(0x4DB85F), TRUNK = hex(0xB07B4A), BLUE = hex(0x2C7FB8), GOLD = hex(0xFFC93C), ROSE = hex(0xFF6F91);

    @Override public Mesh segment(int variant) {
        Random random = new Random(500 + variant);
        MeshBuilder m = new MeshBuilder();
        land(m, hex(0xDDA766), hex(0xD69E5D), hex(0xC58A4C), SAND, hex(0xF2C97F));
        for (int i = 0; i < 6; i++)
            for (int side = -1; side <= 1; side += 2) m.box(side * 1.1f, 0.01f, 2 + i * 4, 0.24f, 0.05f, 1.5f, hex(0xFBE7BF));
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 3; i++) {
                float w = 9 + random.nextFloat() * 6;
                m.blob(side * (11 + i % 2 * 6 + random.nextFloat() * 2), 0, 3 + i * 8, w, 3.4f + random.nextFloat() * 3, 12, i % 2 == 0 ? SAND_LIGHT : SAND_DARK, 1, 12, 8);
            }
            for (int i = 0; i < 3; i++) {
                float x = side * (4.9f + random.nextFloat() * 1.3f), z = 2.5f + i * 8 + random.nextFloat() * 3;
                switch (random.nextInt(4)) {
                    case 0: palm(m, x, z, random); break;
                    case 1: column(m, x, z, random.nextBoolean()); break;
                    default: cactus(m, x, z, 0.85f + random.nextFloat() * 0.4f); break;
                }
            }
            m.blob(side * 4.4f, 0.12f, 6 + random.nextFloat() * 12, 0.7f, 0.5f, 0.6f, RUIN_DARK, 0.7f, 8, 5);
        }
        if (variant == 1 || variant == 3) pyramid(m, variant == 1 ? -27 : 27);
        if (variant == 2) {
            // Two guardians beside the road.
            for (int side = -1; side <= 1; side += 2) {
                float x = side * 5.6f;
                m.blob(x, 0.5f, 12, 2, 1, 2, RUIN_DARK, 0.2f).blob(x, 2.2f, 12, 1.4f, 2.6f, 1.3f, RUIN, 0.3f).blob(x, 4.1f, 12, 1.2f, 1.3f, 1.2f, RUIN, 0.5f);
                m.blob(x, 4.3f, 12.15f, 1.7f, 1.4f, 0.9f, BLUE, 0.4f).box(x, 3.3f, 11.4f, 0.3f, 0.7f, 0.2f, GOLD).blob(x, 5.05f, 11.7f, 0.25f, 0.4f, 0.25f, GOLD, 1, 8, 5);
                for (int eye = -1; eye <= 1; eye += 2) m.blob(x + eye * 0.25f, 4.2f, 11.42f, 0.2f, 0.14f, 0.1f, glow(0x7DF9FF), 1, 8, 5);
            }
        }
        return m.build();
    }

    private static void cactus(MeshBuilder m, float x, float z, float s) {
        m.blob(x, 1.2f * s, z, 0.62f * s, 2.6f * s, 0.62f * s, CACTUS, 0.7f, 10, 8);
        for (int side = -1; side <= 1; side += 2) {
            float y = (side < 0 ? 1.1f : 1.45f) * s;
            m.turn(0, 0, 90).blob(x + side * 0.45f * s, y, z, 0.34f * s, 0.7f * s, 0.34f * s, CACTUS_DARK, 0.8f, 8, 6);
            m.blob(x + side * 0.72f * s, y + 0.35f * s, z, 0.36f * s, 0.95f * s, 0.36f * s, CACTUS, 0.8f, 8, 6);
        }
        m.blob(x, 2.52f * s, z, 0.34f * s, 0.22f * s, 0.34f * s, ROSE, 1, 8, 5);
    }

    private static void palm(MeshBuilder m, float x, float z, Random random) {
        float h = 4.6f + random.nextFloat();
        for (int i = 0; i < 5; i++) m.cylinder(x + i * i * 0.03f, (i + 0.5f) * h / 5, z, 0.24f - i * 0.02f, 0.28f - i * 0.02f, h / 5 + 0.05f, i % 2 == 0 ? TRUNK : hex(0x9C6A3E), 8);
        float top = x + 0.5f;
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4;
            m.turn(22, i * 45, 0).blob(top + (float) Math.sin(a) * 1.1f, h - 0.25f, z + (float) Math.cos(a) * 1.1f, 0.55f, 0.1f, 2.6f, i % 2 == 0 ? PALM : hex(0x3C9C50), 1, 6, 4);
        }
        m.blob(top, h - 0.2f, z, 0.5f, 0.4f, 0.5f, hex(0x8B5E34), 1, 8, 5);
    }

    private static void column(MeshBuilder m, float x, float z, boolean broken) {
        float h = broken ? 1.9f : 4;
        m.box(x, 0.2f, z, 1.3f, 0.4f, 1.3f, RUIN_DARK).cylinder(x, 0.4f + h / 2, z, 0.45f, 0.4f, h, RUIN, 12);
        m.cylinder(x, 0.9f, z, 0.5f, 0.5f, 0.18f, BLUE, 12);
        if (broken) m.turn(0, 35, 90).cylinder(x + 0.3f, 0.45f, z + 1.6f, 0.4f, 0.4f, 1.5f, RUIN, 12);
        else m.box(x, h + 0.6f, z, 1.3f, 0.4f, 1.3f, RUIN_DARK).cylinder(x, h + 0.2f, z, 0.5f, 0.5f, 0.18f, GOLD, 12);
    }

    private static void pyramid(MeshBuilder m, float x) {
        for (int i = 0; i < 9; i++) m.box(x, 0.8f + i * 1.6f, 12, 20 - i * 2.2f, 1.6f, 20 - i * 2.2f, i % 2 == 0 ? RUIN : hex(0xDDAC6B));
        m.box(x, 15, 12, 1.4f, 1.4f, 1.4f, GOLD);
    }

    @Override public Mesh obstacle(ObstacleType type) {
        MeshBuilder m = new MeshBuilder();
        int shade = hex(0xB88048);
        float length = type.length;
        switch (type) {
            case BARRIER: // low broken wall
                m.ground(0, 0.02f, 0.25f, 2.1f, 0.9f, shade);
                for (int i = 0; i < 4; i++) m.blob(-0.71f + i * 0.473f, 0.24f, 0.25f, 0.47f, 0.48f, 0.46f, i % 2 == 0 ? BLUE : GOLD, 0.25f);
                for (int i = 0; i < 3; i++) m.blob(-0.6f + i * 0.6f, 0.68f - i % 2 * 0.04f, 0.25f, 0.6f, 0.42f, 0.44f, i % 2 == 0 ? RUIN : RUIN_DARK, 0.25f);
                return m.build();
            case GATE: // temple lintel
                m.ground(0, 0.02f, 0.2f, 2.2f, 0.9f, shade);
                for (int side = -1; side <= 1; side += 2) m.box(side * 0.96f, 1.5f, 0.2f, 0.2f, 3, 0.36f, RUIN_DARK);
                m.blob(0, 1.62f, 0.2f, 1.96f, 1.12f, 0.42f, BLUE, 0.18f).blob(0, 2.65f, 0.2f, 2.3f, 0.9f, 0.5f, RUIN, 0.2f);
                m.blob(0, 1.65f, -0.02f, 0.62f, 0.62f, 0.12f, glow(0xFFD84D), 1).blob(0, 1.65f, -0.07f, 0.26f, 0.26f, 0.1f, hex(0x1B3A57), 1);
                for (int side = -1; side <= 1; side += 2) m.turn(0, 0, side * 14).blob(side * 0.6f, 1.72f, -0.02f, 0.5f, 0.16f, 0.1f, GOLD, 0.8f, 8, 5);
                return m.build();
            case CAR: // golden sarcophagus
                m.ground(0, 0.02f, length / 2, 2, length + 0.3f, shade);
                m.blob(0, 0.45f, length / 2, 1.7f, 0.88f, length, RUIN_DARK, 0.2f).blob(0, 1.08f, length / 2, 1.45f, 0.75f, length - 0.3f, GOLD, 0.4f);
                for (int i = 0; i < 4; i++) m.blob(0, 1.1f, 1.45f + i * 0.6f, 1.5f, 0.78f, 0.2f, BLUE, 0.4f);
                m.blob(0, 1.1f, 0.25f, 0.95f, 0.75f, 0.4f, hex(0xFFE08A), 0.7f);
                for (int side = -1; side <= 1; side += 2) m.blob(side * 0.2f, 1.18f, 0.05f, 0.18f, 0.1f, 0.08f, hex(0x1B3A57), 1, 8, 5);
                return m.build();
            case BUS: // ruined temple block
                m.ground(0, 0.02f, length / 2, 2.1f, length + 0.4f, shade);
                m.blob(0, 1.3f, length / 2, 1.85f, 2.55f, length, RUIN, 0.14f).box(0, 2.72f, length / 2, 1.9f, 0.4f, length, RUIN_DARK);
                m.box(0, 0.35f, length / 2, 1.9f, 0.18f, length + 0.04f, BLUE);
                for (int side = -1; side <= 1; side += 2)
                    for (int i = 0; i < 5; i++) m.cylinder(side * 0.86f, 1.45f, 0.8f + i * 1.6f, 0.17f, 0.15f, 2.1f, hex(0xF6D29A), 8);
                m.box(0, 1.15f, 0, 0.8f, 1.5f, 0.08f, hex(0x7A4E2B)).blob(0, 2.3f, 0, 0.8f, 0.4f, 0.14f, GOLD, 0.8f);
                return m.build();
            case ROLLER: // carved stone ball
                m.blob(0, 0, 0, 1.6f, 1.6f, 1.6f, RUIN, 1, 16, 12);
                m.turn(0, 0, 90).cylinder(0, 0, 0, 0.815f, 0.815f, 0.24f, BLUE, 18);
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI * i / 3;
                    m.blob(0, (float) Math.cos(a) * 0.8f, (float) Math.sin(a) * 0.8f, 0.2f, 0.2f, 0.2f, GOLD, 1, 8, 5);
                }
                return m.build();
            default:
                return null;
        }
    }

    @Override public Mesh weather() { return specks(26, 0.07f, 0.04f, 0.3f, glow(0xFFE9B8), glow(0xFFD98F)); }
}
