package com.runverse.endless.render;

import static com.runverse.endless.render.Art.*;

import com.runverse.endless.game.ObstacleType;
import java.util.Random;

/** Mystery Jungle: tall trees, ferns, ruins and wooden bridges over a river. */
final class JungleArt implements Art.WorldArt {
    private static final int BARK = hex(0x8A5A3A), BARK_DARK = hex(0x6B432B), CUT = hex(0xE8BE86), LEAF = hex(0x2FA35A), LEAF_LIGHT = hex(0x6CCB5F),
            LEAF_DARK = hex(0x1F7A4D), STONE = hex(0x8C9A86), STONE_DARK = hex(0x6E7D6B), MOSS = hex(0x7DBB4B), WATER = hex(0x35B9D6), FOAM = hex(0xC9F4FF);
    private static final int[] FLOWERS = {hex(0xFF5FA2), hex(0xFFC928), hex(0xB47BFF), hex(0xFF7A45)};

    @Override public Mesh segment(int variant) {
        Random random = new Random(300 + variant);
        MeshBuilder m = new MeshBuilder();
        boolean bridge = variant == 4;
        if (bridge) {
            river(m);
        } else {
            land(m, hex(0xB98A5C), hex(0xB08254), hex(0x8D6A45), hex(0x57A84F), hex(0x4F9E49));
            for (int i = 0; i < 6; i++)
                for (int side = -1; side <= 1; side += 2)
                    m.blob(side * 1.1f, 0.01f, 2 + i * 4, 0.3f, 0.07f, 1.3f, hex(0xE9D9B0), 0.6f, 8, 4);
        }
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 4; i++) {
                float z = bridge ? (i < 2 ? 1.5f + i * 2 : 18 + i * 1.6f) : 1.5f + i * 6 + random.nextFloat() * 3;
                tree(m, side * (6.6f + random.nextFloat() * 2.4f), z, 0.9f + random.nextFloat() * 0.35f, random);
                if (!bridge) tree(m, side * (12 + random.nextFloat() * 4), z + 2, 1.3f, random);
            }
            for (int i = 0; i < 5; i++) {
                float z = bridge ? (i < 3 ? i * 1.6f + 0.6f : 20 + (i - 3) * 2) : 1 + i * 4.8f + random.nextFloat() * 2;
                if (random.nextInt(3) == 0) flower(m, side * (4.3f + random.nextFloat()), z, FLOWERS[random.nextInt(FLOWERS.length)]);
                else fern(m, side * (4.4f + random.nextFloat() * 0.9f), z);
            }
        }
        if (variant == 1) ruin(m, -5.6f, 12);
        if (variant == 3) ruin(m, 5.6f, 9);
        if (variant == 2) {
            // A mossy branch with vines across the path.
            m.turn(0, 0, 90).cylinder(0, 8.6f, 12, 0.4f, 0.3f, 14, BARK, 10);
            for (int i = 0; i < 7; i++) {
                float x = -4.5f + i * 1.5f, length = 0.9f + random.nextFloat() * 1.4f;
                m.cylinder(x, 8.4f - length / 2, 12, 0.05f, 0.07f, length, LEAF_DARK, 5).blob(x, 8.4f - length, 12, 0.4f, 0.4f, 0.4f, LEAF_LIGHT, 1, 8, 5);
            }
        }
        return m.build();
    }

    private static void river(MeshBuilder m) {
        for (int i = 0; i < 6; i++) {
            float z = i * 4 + 2;
            boolean bank = i == 0 || i == 5;
            for (int side = -1; side <= 1; side += 2) {
                m.ground(side * 22, bank ? 0.04f : -0.9f, z, 37.2f, 4, bank ? hex(0x57A84F) : WATER);
                if (!bank) for (int k = 0; k < 3; k++) m.ground(side * (6 + k * 4 + i % 2 * 2), -0.88f, z + k, 1.6f, 0.16f, FOAM);
            }
        }
        for (int i = 0; i < 24; i++) m.box(0, -0.1f, i + 0.5f, 7.2f, 0.2f, 0.94f, i % 2 == 0 ? hex(0xB07A48) : hex(0xA36E3E));
        m.ground(0, -0.3f, 12, 7.2f, 24, BARK_DARK);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 7; i++) m.cylinder(side * 3.55f, 0.35f, i * 4, 0.13f, 0.11f, 1.9f, BARK_DARK, 8);
            m.box(side * 3.55f, 1.1f, 12, 0.1f, 0.12f, 24, hex(0xE5C48B)).box(side * 3.55f, 0.6f, 12, 0.08f, 0.1f, 24, hex(0xE5C48B));
            for (int i = 0; i < 6; i++) m.ground(side * 1.1f, 0.012f, 2 + i * 4, 0.14f, 1.6f, hex(0xF2DFB6));
        }
    }

    private static void tree(MeshBuilder m, float x, float z, float s, Random random) {
        float h = (6 + random.nextFloat() * 3) * s;
        m.cylinder(x, h / 2, z, 0.5f * s, 0.28f * s, h, BARK, 8);
        m.cylinder(x, 0.3f, z, 0.85f * s, 0.45f * s, 0.7f, BARK_DARK, 8);
        m.blob(x, h, z, 4.4f * s, 2.3f * s, 4.4f * s, random.nextBoolean() ? LEAF : LEAF_DARK, 0.9f, 10, 6);
        m.blob(x + 0.4f, h + 1.3f * s, z, 3.1f * s, 1.9f * s, 3.1f * s, LEAF_LIGHT, 0.9f, 10, 6);
    }

    private static void fern(MeshBuilder m, float x, float z) {
        for (int i = 0; i < 6; i++) {
            double a = Math.PI * i / 3;
            m.turn(-35, i * 60, 0).blob(x + (float) Math.sin(a) * 0.4f, 0.4f, z + (float) Math.cos(a) * 0.4f, 0.26f, 0.07f, 1, i % 2 == 0 ? LEAF_LIGHT : LEAF, 1, 6, 4);
        }
    }

    private static void flower(MeshBuilder m, float x, float z, int color) {
        m.cylinder(x, 0.4f, z, 0.05f, 0.04f, 0.8f, LEAF_DARK, 5);
        for (int i = 0; i < 5; i++) {
            double a = 2 * Math.PI * i / 5;
            m.blob(x + (float) Math.sin(a) * 0.2f, 0.85f + (float) Math.cos(a) * 0.2f, z, 0.26f, 0.26f, 0.12f, color, 1, 6, 4);
        }
        m.blob(x, 0.85f, z, 0.2f, 0.2f, 0.2f, YELLOW, 1, 6, 4);
    }

    /** A carved stone face, half swallowed by the jungle. */
    private static void ruin(MeshBuilder m, float x, float z) {
        m.blob(x, 1.1f, z, 1.9f, 2.4f, 1.7f, STONE, 0.25f).blob(x, 2.4f, z, 2.2f, 0.4f, 2, STONE_DARK, 0.2f).blob(x, 2.65f, z, 1.7f, 0.35f, 1.5f, MOSS, 0.6f);
        for (int side = -1; side <= 1; side += 2) m.blob(x + side * 0.42f, 1.45f, z - 0.85f, 0.42f, 0.34f, 0.14f, glow(0x8CFFB0), 0.7f, 8, 5);
        m.box(x, 0.7f, z - 0.86f, 1, 0.18f, 0.1f, STONE_DARK);
    }

    @Override public Mesh obstacle(ObstacleType type) {
        MeshBuilder m = new MeshBuilder();
        int shade = hex(0x7E5C3B);
        float length = type.length;
        switch (type) {
            case BARRIER: // fallen log
                m.ground(0, 0.02f, 0.25f, 2.1f, 1, shade);
                m.turn(0, 0, 90).cylinder(0, 0.48f, 0.27f, 0.4f, 0.4f, 1.85f, BARK, 12);
                for (int side = -1; side <= 1; side += 2) m.turn(0, 0, 90).cylinder(side * 0.93f, 0.48f, 0.27f, 0.32f, 0.32f, 0.04f, CUT, 12);
                m.blob(-0.3f, 0.86f, 0.25f, 0.9f, 0.14f, 0.5f, MOSS, 0.8f).blob(0.5f, 0.62f, -0.12f, 0.24f, 0.16f, 0.2f, FLOWERS[0], 1, 8, 5);
                return m.build();
            case GATE: // leafy branch at head height
                m.ground(0, 0.02f, 0.2f, 2.2f, 0.9f, shade);
                for (int side = -1; side <= 1; side += 2) m.cylinder(side * 0.98f, 1.55f, 0.2f, 0.14f, 0.11f, 3.1f, BARK, 8);
                for (int i = 0; i < 5; i++) m.blob(-0.8f + i * 0.4f, 1.55f + i % 2 * 0.1f, 0.2f, 0.62f, 0.95f, 0.5f, i % 2 == 0 ? LEAF : LEAF_LIGHT, 0.9f, 8, 6);
                m.turn(0, 0, 90).cylinder(0, 2.15f, 0.2f, 0.16f, 0.16f, 2.2f, BARK_DARK, 8);
                m.blob(0, 2.65f, 0.2f, 2.3f, 0.9f, 0.7f, LEAF_DARK, 0.8f);
                for (int i = -1; i <= 1; i++) m.blob(i * 0.6f, 1.7f, -0.12f, 0.24f, 0.24f, 0.12f, FLOWERS[i + 1], 1, 8, 5);
                return m.build();
            case CAR: // mossy boulders
                m.ground(0, 0.02f, length / 2, 2, length + 0.3f, shade);
                m.blob(0, 0.68f, 1, 1.7f, 1.55f, 2, STONE, 0.6f).blob(0.05f, 0.62f, 2.75f, 1.6f, 1.4f, 2.1f, STONE_DARK, 0.6f);
                m.blob(0, 1.38f, 1.1f, 1.2f, 0.25f, 1.3f, MOSS, 0.8f).blob(0, 1.24f, 2.8f, 1.1f, 0.25f, 1.3f, LEAF_LIGHT, 0.8f);
                return m.build();
            case BUS: // long temple wall
                m.ground(0, 0.02f, length / 2, 2.1f, length + 0.4f, shade);
                for (int row = 0; row < 3; row++)
                    for (int i = 0; i < 4; i++)
                        m.blob(0, 0.48f + row * 0.92f, 1 + i * 2, 1.88f - row * 0.05f, 0.94f, 1.98f, (row + i) % 2 == 0 ? STONE : STONE_DARK, 0.18f);
                m.blob(0, 2.88f, 4, 1.7f, 0.25f, 7.6f, MOSS, 0.5f);
                for (int side = -1; side <= 1; side += 2) m.blob(side * 0.42f, 1.75f, 0, 0.44f, 0.4f, 0.16f, glow(0x8CFFB0), 0.7f);
                m.box(0, 1, 0, 1.1f, 0.22f, 0.12f, hex(0x4E5B4C));
                return m.build();
            case ROLLER: // log
                m.turn(0, 0, 90).cylinder(0, 0, 0, 0.8f, 0.8f, 1.66f, BARK, 16);
                for (int i = 0; i < 4; i++) {
                    double a = Math.PI * i / 2;
                    m.blob(0, (float) Math.cos(a) * 0.78f, (float) Math.sin(a) * 0.78f, 1.4f, 0.16f, 0.16f, i % 2 == 0 ? BARK_DARK : MOSS, 0.6f, 6, 4);
                }
                for (int side = -1; side <= 1; side += 2)
                    m.turn(0, 0, 90).cylinder(side * 0.84f, 0, 0, 0.66f, 0.66f, 0.04f, CUT, 16).turn(0, 0, 90).cylinder(side * 0.86f, 0.05f, 0, 0.36f, 0.36f, 0.04f, hex(0xC9955C), 12);
                return m.build();
            default:
                return null;
        }
    }

    @Override public Mesh weather() { return specks(34, 0.12f, 0.03f, 0.18f, glow(0xB9F27A), glow(0xFFE27A), glow(0x7FDB6A)); }
}
