package com.runverse.endless.render;

import static com.runverse.endless.render.Art.*;

import com.runverse.endless.game.ObstacleType;
import java.util.Random;

/** Frozen Mountain: an ice track between snowy pines, cabins and peaks. */
final class SnowArt implements Art.WorldArt {
    private static final int SNOW = hex(0xF7FBFF), SNOW_BLUE = hex(0xDCEBFB), ICE = hex(0x9FDCF7), ICE_DEEP = hex(0x5FB6E6), ROCK = hex(0x7688AB),
            PINE = hex(0x2F8F7A), PINE_DARK = hex(0x23705F), WOOD = hex(0x9A6242), WOOD_DARK = hex(0x7A4A31), RED = hex(0xF2465A), CARROT = hex(0xFF8A2A), COAL = hex(0x2B2D42);

    @Override public Mesh segment(int variant) {
        Random random = new Random(700 + variant);
        MeshBuilder m = new MeshBuilder();
        land(m, hex(0xB9E3F7), hex(0xAEDCF4), hex(0x7CC4EC), SNOW, hex(0xEDF5FD));
        for (int i = 0; i < 6; i++) {
            for (int side = -1; side <= 1; side += 2) m.ground(side * 1.1f, 0.015f, 2 + i * 4, 0.16f, 1.8f, hex(0x4E9FD6));
            // Glints in the ice.
            m.turn(0, 35, 0).box(random.nextFloat() * 5 - 2.5f, 0.004f, i * 4 + random.nextFloat() * 3, 0.07f, 0.02f, 1.3f, SNOW);
        }
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 5; i++) m.blob(side * (4.3f + random.nextFloat() * 0.5f), 0.05f, 2.4f + i * 4.8f, 1.6f, 0.8f + random.nextFloat() * 0.5f, 5, i % 2 == 0 ? SNOW : SNOW_BLUE, 1, 10, 6);
            boolean cabin = variant == (side < 0 ? 1 : 3);
            if (cabin) cabin(m, side * 7.6f, 12, side);
            for (int i = 0; i < 4; i++) {
                float z = 1.5f + i * 6 + random.nextFloat() * 3;
                if (!cabin || Math.abs(z - 12) > 5.5f) pine(m, side * (6 + random.nextFloat() * 1.8f), z, 0.85f + random.nextFloat() * 0.4f);
                pine(m, side * (11.5f + random.nextFloat() * 4), z + 2, 1.5f);
            }
        }
        if (variant == 0) snowman(m, 5, 13);
        if (variant == 2) snowman(m, -5, 8);
        float peak = variant % 2 == 0 ? -32 : 32;
        m.cylinder(peak, 11, 12, 17, 1, 26, ROCK, 7).cylinder(peak, 19.3f, 12, 6.7f, 0.1f, 10, SNOW, 7);
        return m.build();
    }

    private static void pine(MeshBuilder m, float x, float z, float s) {
        m.cylinder(x, 0.5f * s, z, 0.24f * s, 0.2f * s, s, WOOD_DARK, 7);
        for (int i = 0; i < 3; i++) {
            float y = (1.5f + i * 1.25f) * s, r = (1.65f - i * 0.4f) * s;
            m.cylinder(x, y, z, r, r * 0.25f, 1.6f * s, i % 2 == 0 ? PINE : PINE_DARK, 9);
            m.cylinder(x, y + 0.42f * s, z, r * 0.66f, r * 0.2f, 0.85f * s, SNOW, 9);
        }
    }

    private static void snowman(MeshBuilder m, float x, float z) {
        m.blob(x, 0.75f, z, 1.4f, 1.3f, 1.4f, SNOW, 1).blob(x, 1.75f, z, 1.05f, 1, 1.05f, SNOW, 1).blob(x, 2.5f, z, 0.75f, 0.72f, 0.75f, SNOW, 1);
        m.turn(0, 0, 0).blob(x, 2.14f, z, 0.85f, 0.2f, 0.85f, RED, 0.8f).turn(-90, 0, 0).cylinder(x, 2.5f, z - 0.5f, 0.09f, 0.01f, 0.4f, CARROT, 8);
        for (int side = -1; side <= 1; side += 2) m.blob(x + side * 0.15f, 2.62f, z - 0.33f, 0.1f, 0.1f, 0.08f, COAL, 1, 6, 4).turn(0, 0, side * -60).cylinder(x + side * 0.8f, 1.95f, z, 0.05f, 0.04f, 0.9f, WOOD_DARK, 5);
        m.cylinder(x, 2.86f, z, 0.5f, 0.5f, 0.07f, COAL, 12).cylinder(x, 3.1f, z, 0.32f, 0.34f, 0.5f, COAL, 12);
    }

    private static void cabin(MeshBuilder m, float x, float z, int side) {
        for (int i = 0; i < 6; i++) m.blob(x, 0.35f + i * 0.5f, z, 4.4f, 0.54f, 6, i % 2 == 0 ? WOOD : WOOD_DARK, 0.25f);
        for (int s = -1; s <= 1; s += 2) m.turn(0, 0, s * -38).box(x + s * 1.35f, 4.1f, z, 3.7f, 0.4f, 6.8f, SNOW);
        m.box(x + side * 0.8f, 5.3f, z + 1.5f, 0.7f, 1.6f, 0.7f, ROCK).box(x + side * 0.8f, 6.15f, z + 1.5f, 0.9f, 0.2f, 0.9f, SNOW);
        float face = x - side * 2.24f;
        m.box(face, 1.1f, z, 0.08f, 1.9f, 1, RED);
        for (int s = -1; s <= 1; s += 2) m.box(face, 1.7f, z + s * 1.8f, 0.08f, 1, 1, glow(0xFFE08A));
    }

    @Override public Mesh obstacle(ObstacleType type) {
        MeshBuilder m = new MeshBuilder();
        int shade = hex(0x86C3E6);
        float length = type.length;
        switch (type) {
            case BARRIER: // ice blocks with snow on top
                m.ground(0, 0.02f, 0.25f, 2.1f, 0.9f, shade);
                for (int i = 0; i < 3; i++) m.blob(-0.62f + i * 0.62f, 0.4f, 0.25f, 0.62f, 0.76f, 0.46f, i == 1 ? ICE_DEEP : hex(0x3E93CF), 0.2f);
                m.blob(0, 0.82f, 0.25f, 1.95f, 0.2f, 0.52f, SNOW, 0.6f);
                return m.build();
            case GATE: // wooden sign hung with icicles
                m.ground(0, 0.02f, 0.2f, 2.2f, 0.9f, shade);
                for (int side = -1; side <= 1; side += 2) m.cylinder(side * 0.98f, 1.55f, 0.2f, 0.12f, 0.12f, 3.1f, WOOD_DARK, 8);
                m.blob(0, 2.1f, 0.2f, 2.1f, 0.95f, 0.3f, RED, 0.18f).blob(0, 2.72f, 0.2f, 2.35f, 0.45f, 0.6f, SNOW, 0.6f);
                for (int i = 0; i < 7; i++) m.turn(180, 0, 0).cylinder(-0.78f + i * 0.26f, 1.38f + i % 2 * 0.06f, 0.2f, 0.11f, 0.01f, 0.6f - i % 2 * 0.1f, hex(0x3FA9E0), 7);
                for (int i = -1; i <= 1; i++)
                    for (int leg = -1; leg <= 1; leg += 2) m.turn(0, 0, leg * -40).box(i * 0.58f + leg * 0.11f, 2.1f, 0.03f, 0.12f, 0.42f, 0.06f, glow(0xFFFFFF));
                return m.build();
            case CAR: // sled loaded with presents
                m.ground(0, 0.02f, length / 2, 2, length + 0.3f, shade);
                for (int side = -1; side <= 1; side += 2) m.box(side * 0.68f, 0.12f, length / 2, 0.12f, 0.12f, length, YELLOW).blob(side * 0.68f, 0.28f, 0.1f, 0.14f, 0.44f, 0.2f, YELLOW, 0.8f);
                m.blob(0, 0.42f, length / 2, 1.6f, 0.4f, length - 0.2f, RED, 0.25f);
                int[] gifts = {hex(0x8A5CF6), hex(0x2EC46B), hex(0x2F6BFF)};
                for (int i = 0; i < 3; i++) {
                    float z = 0.75f + i * 1.15f, h = 0.85f - i % 2 * 0.12f;
                    m.blob(0, 0.6f + h / 2, z, 1.3f, h, 1, gifts[i], 0.14f).box(0, 0.6f + h / 2, z, 0.2f, h + 0.02f, 1.03f, YELLOW).blob(0, 0.66f + h, z, 0.5f, 0.2f, 0.24f, YELLOW, 1, 8, 5);
                }
                return m.build();
            case BUS: // glacier wall
                m.ground(0, 0.02f, length / 2, 2.1f, length + 0.4f, shade);
                for (int i = 0; i < 4; i++) {
                    m.blob(0, 1.35f, 1 + i * 2, 1.88f, 2.7f, 2.04f, i % 2 == 0 ? ICE_DEEP : hex(0x4AA3DA), 0.2f);
                    m.blob(0, 2.78f, 1 + i * 2, 1.95f, 0.42f, 2.2f, SNOW, 0.6f);
                }
                m.turn(0, 0, 25).box(-0.35f, 1.6f, -0.02f, 0.12f, 1.1f, 0.05f, ICE).turn(0, 0, 25).box(0.1f, 1.1f, -0.02f, 0.08f, 0.7f, 0.05f, ICE);
                return m.build();
            case ROLLER: // giant snowball
                m.blob(0, 0, 0, 1.6f, 1.6f, 1.6f, SNOW, 1, 16, 12);
                Random random = new Random(4);
                for (int i = 0; i < 9; i++) {
                    double a = i * 2.4, y = 1 - 2 * (i + 0.5) / 9, r = Math.sqrt(1 - y * y);
                    float s = 0.25f + random.nextFloat() * 0.25f;
                    m.blob((float) (Math.cos(a) * r) * 0.72f, (float) y * 0.72f, (float) (Math.sin(a) * r) * 0.72f, s, s, s, i % 3 == 0 ? WOOD : hex(0xA9CDEE), 1, 8, 5);
                }
                return m.build();
            default:
                return null;
        }
    }

    @Override public Mesh weather() { return specks(60, 0.09f, 0.09f, 0.09f, glow(0xFFFFFF)); }
}
