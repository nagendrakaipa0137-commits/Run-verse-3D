package com.runverse.endless.render;

import com.runverse.endless.game.ObstacleType;
import com.runverse.endless.game.PowerUp;
import com.runverse.endless.game.WorldMap;
import java.util.Random;

/** Original Wonder City art, generated from code. */
final class Art {
    static final float SEGMENT_LENGTH = WorldMap.BLOCK;
    static final int SEGMENT_VARIANTS = 5;
    static final float WEATHER_HEIGHT = 9f;

    static final int WHITE = hex(0xFFFFFF), DARK = hex(0x2B2D42), RED = hex(0xFF4D5E), YELLOW = hex(0xFFC928),
            ORANGE = hex(0xFF8A2A), TEAL = hex(0x1FC8B4), GLASS = hex(0x7FD8FF), METAL = hex(0x8D99AE), SHADE = hex(0x474C63);
    private static final int[] WALLS = {hex(0xFF9E7A), hex(0xFFD16B), hex(0x7FD6C2), hex(0x8FB8FF), hex(0xF79AC0), hex(0xC3A6FF), hex(0xFFF0D6)};

    /** One set of scenery, obstacles and drifting weather per world. */
    interface WorldArt {
        Mesh segment(int variant);
        Mesh obstacle(ObstacleType type);
        /** Snowflakes, leaves or sand for one block of road, or null. */
        Mesh weather();
    }

    private static final WorldArt CITY = new WorldArt() {
        @Override public Mesh segment(int variant) { return citySegment(variant); }
        @Override public Mesh obstacle(ObstacleType type) { return cityObstacle(type); }
        @Override public Mesh weather() { return null; }
    };

    final Mesh[][] segments = new Mesh[WorldMap.COUNT][SEGMENT_VARIANTS];
    final Mesh[][] obstacles = new Mesh[WorldMap.COUNT][ObstacleType.values().length];
    final Mesh[] weather = new Mesh[WorldMap.COUNT], gateways = new Mesh[WorldMap.COUNT];
    final Mesh[] powers = new Mesh[PowerUp.values().length], rings = new Mesh[PowerUp.values().length];
    final Mesh cloud, coin, spark, dust, shadow;
    final Mesh torso, head, upperArm, forearm, thigh, shin;

    Art() {
        WorldArt[] worlds = {CITY, new JungleArt(), new DesertArt(), new SnowArt()};
        for (int w = 0; w < worlds.length; w++) {
            for (int i = 0; i < SEGMENT_VARIANTS; i++) segments[w][i] = worlds[w].segment(i);
            for (ObstacleType type : ObstacleType.values()) obstacles[w][type.ordinal()] = worlds[w].obstacle(type);
            weather[w] = worlds[w].weather();
            gateways[w] = gateway(w);
        }
        for (PowerUp p : PowerUp.values()) {
            powers[p.ordinal()] = PowerArt.model(p);
            rings[p.ordinal()] = PowerArt.ring(p);
        }
        cloud = new MeshBuilder()
                .blob(0, 0, 0, 12, 5, 5, WHITE, 1).blob(-5, -0.6f, 0, 8, 3.5f, 4, WHITE, 1)
                .blob(5.5f, -0.5f, 0, 9, 3.8f, 4, WHITE, 1).blob(1.5f, 2, 0, 7, 4.5f, 4, WHITE, 1).build();
        coin = new MeshBuilder()
                .turn(90, 0, 0).cylinder(0, 0, 0, 0.34f, 0.34f, 0.09f, hex(0xFFB300), 18)
                .turn(90, 0, 0).cylinder(0, 0, 0, 0.26f, 0.26f, 0.12f, 0x80FFE066, 18)
                .box(0, 0, 0, 0.09f, 0.28f, 0.15f, hex(0xFF9F1C)).build();
        spark = new MeshBuilder().blob(0, 0, 0, 1, 1, 1, glow(0xFFE27A), 1, 8, 4).build();
        dust = new MeshBuilder().blob(0, 0, 0, 1, 1, 1, hex(0xF3EBDD), 1, 8, 4).build();
        shadow = new MeshBuilder().ground(0, 0, 0, 1, 1, WHITE).build();

        // Max, the runner. Each limb hangs from a pivot at the origin.
        int skin = hex(0xFFC79A), hoodie = hex(0xFF7A1A), shorts = hex(0x33508F), strap = hex(0x149E8E);
        torso = new MeshBuilder()
                .blob(0, 0.02f, 0, 0.4f, 0.24f, 0.28f, shorts, 0.5f)
                .blob(0, 0.27f, 0, 0.46f, 0.46f, 0.32f, hoodie, 0.55f, 18, 12)
                .blob(0, 0.47f, -0.03f, 0.34f, 0.14f, 0.32f, hex(0xE85F00), 0.8f)
                .box(0, 0.28f, 0.158f, 0.05f, 0.3f, 0.02f, WHITE)
                // Backpack with a lightning bolt: the view players see most.
                .blob(0, 0.28f, -0.23f, 0.36f, 0.4f, 0.2f, TEAL, 0.4f)
                .blob(0, 0.18f, -0.33f, 0.26f, 0.17f, 0.08f, strap, 0.4f)
                .turn(0, 0, -25).box(-0.02f, 0.38f, -0.335f, 0.05f, 0.12f, 0.02f, YELLOW)
                .turn(0, 0, -25).box(0.02f, 0.31f, -0.335f, 0.05f, 0.12f, 0.02f, YELLOW)
                .box(-0.14f, 0.32f, 0.15f, 0.06f, 0.34f, 0.04f, strap)
                .box(0.14f, 0.32f, 0.15f, 0.06f, 0.34f, 0.04f, strap).build();
        MeshBuilder h = new MeshBuilder()
                .blob(0, 0.27f, 0, 0.52f, 0.5f, 0.48f, skin, 0.8f, 18, 12)
                .blob(0, 0.31f, -0.06f, 0.56f, 0.4f, 0.44f, hex(0x6B3E26), 0.8f, 18, 12)
                .blob(0, 0.45f, -0.01f, 0.57f, 0.28f, 0.53f, hex(0x2F6BFF), 0.75f, 18, 12)
                .blob(0, 0.4f, 0.3f, 0.42f, 0.05f, 0.32f, hex(0x1E4FD1), 0.7f)
                .blob(0, 0.6f, 0, 0.07f, 0.07f, 0.07f, YELLOW, 1)
                .blob(0, 0.2f, 0.25f, 0.07f, 0.06f, 0.07f, hex(0xF7AE7C), 1)
                .blob(0, 0.11f, 0.215f, 0.16f, 0.045f, 0.05f, hex(0x9B2C3B), 1)
                .blob(0, 0.122f, 0.23f, 0.12f, 0.025f, 0.04f, WHITE, 1);
        for (int side = -1; side <= 1; side += 2) {
            h.blob(side * 0.11f, 0.27f, 0.218f, 0.12f, 0.15f, 0.06f, WHITE, 1)
                    .blob(side * 0.1f, 0.265f, 0.245f, 0.065f, 0.09f, 0.03f, DARK, 1)
                    .blob(side * 0.09f, 0.29f, 0.26f, 0.022f, 0.022f, 0.022f, glow(0xFFFFFF), 1, 6, 4)
                    .blob(side * 0.265f, 0.24f, 0, 0.08f, 0.13f, 0.1f, skin, 1)
                    .blob(side * 0.18f, 0.17f, 0.2f, 0.08f, 0.05f, 0.03f, hex(0xFF9D86), 1);
        }
        head = h.build();
        upperArm = new MeshBuilder().blob(0, -0.1f, 0, 0.16f, 0.27f, 0.17f, hoodie, 0.75f).build();
        forearm = new MeshBuilder().blob(0, -0.08f, 0, 0.13f, 0.23f, 0.14f, hoodie, 0.75f)
                .blob(0, -0.21f, 0, 0.14f, 0.14f, 0.15f, skin, 0.9f).build();
        thigh = new MeshBuilder().blob(0, -0.13f, 0, 0.19f, 0.34f, 0.21f, shorts, 0.7f).build();
        shin = new MeshBuilder().blob(0, -0.09f, 0, 0.12f, 0.26f, 0.13f, skin, 0.8f)
                .blob(0, -0.17f, 0, 0.14f, 0.1f, 0.15f, WHITE, 0.7f)
                .blob(0, -0.24f, 0.05f, 0.17f, 0.13f, 0.3f, WHITE, 0.6f)
                .blob(0, -0.29f, 0.05f, 0.18f, 0.05f, 0.32f, TEAL, 0.5f).build();
    }

    // ---------------------------------------------------------------- city

    private static Mesh citySegment(int variant) {
        Random random = new Random(100 + variant * 7919L);
        MeshBuilder m = new MeshBuilder();
        // Split along z so the curved-world bend stays smooth.
        int slices = 6;
        float step = SEGMENT_LENGTH / slices;
        for (int i = 0; i < slices; i++) {
            float z = (i + 0.5f) * step;
            m.ground(0, 0, z, 7, step, hex(0x5B6178));
            for (int side = -1; side <= 1; side += 2) {
                m.ground(side * 1.1f, 0.015f, z, 0.12f, step * 0.55f, hex(0xF4F6FF));
                m.ground(side * 3.3f, 0.015f, z, 0.1f, step, YELLOW);
                m.box(side * 3.65f, 0.1f, z, 0.3f, 0.2f, step, i % 2 == 0 ? WHITE : RED);
                m.ground(side * 5.6f, 0.18f, z, 3.6f, step, i % 2 == 0 ? hex(0xE9DDCB) : hex(0xDFD0BA));
            }
        }
        float[][] plots = {{8, 8, 8}, {6, 10, 8}, {8, 6, 10}, {10, 8, 6}, {6, 9, 9}};
        for (int side = -1; side <= 1; side += 2) {
            float z = 0;
            for (float depth : plots[random.nextInt(plots.length)]) {
                building(m, random, side, z, depth);
                z += depth;
            }
            tree(m, side * 4.7f, 4 + random.nextFloat() * 3, random);
            tree(m, side * 4.7f, 17 + random.nextFloat() * 3, random);
            lamp(m, side, 12);
            if (random.nextBoolean()) {
                bench(m, side, 9.5f);
            } else {
                m.blob(side * 4.4f, 0.55f, 9.5f, 0.45f, 0.8f, 0.45f, RED, 0.6f).blob(side * 4.4f, 0.98f, 9.5f, 0.36f, 0.3f, 0.36f, YELLOW, 1);
            }
        }
        return m.build();
    }

    private static void building(MeshBuilder m, Random random, int side, float z, float depth) {
        float height = 7 + random.nextInt(5) * 2.4f, face = side * 7.4f, zc = z + depth / 2;
        int wall = WALLS[random.nextInt(WALLS.length)], trim = mix(wall, WHITE, 0.65f);
        m.box(face + side * 4, height / 2, zc, 8, height, depth - 0.15f, wall);
        m.box(face + side * 3.9f, height + 0.15f, zc, 8.4f, 0.3f, depth + 0.05f, trim);
        if (random.nextBoolean()) {
            m.cylinder(face + side * 2.5f, height + 1.3f, zc, 0.8f, 0.8f, 1.6f, hex(0xB5835A), 12);
            m.cylinder(face + side * 2.5f, height + 2.5f, zc, 0.95f, 0.05f, 0.9f, RED, 12);
        } else {
            m.blob(face + side * 2.5f, height + 0.8f, zc, 2, 1, 2, METAL, 0.2f);
        }
        // Shop front with a striped awning.
        m.box(face - side * 0.02f, 1.35f, zc, 0.1f, 2.1f, depth - 1.4f, hex(0x3D5A80));
        m.box(face - side * 0.05f, 1.45f, zc, 0.1f, 1.6f, depth - 1.9f, GLASS);
        int awning = mix(WALLS[random.nextInt(5)], RED, 0.35f), stripes = Math.round(depth - 1);
        float width = (depth - 1.2f) / stripes;
        for (int i = 0; i < stripes; i++)
            m.turn(0, 0, side * 22).box(face - side * 0.5f, 2.7f, z + 0.6f + (i + 0.5f) * width, 1.15f, 0.1f, width, i % 2 == 0 ? WHITE : awning);
        int columns = (int) ((depth - 0.8f) / 1.7f);
        for (float y = 4.1f; y < height - 0.9f; y += 2) {
            for (int c = 0; c < columns; c++) {
                float wz = zc + (c - (columns - 1) * 0.5f) * 1.7f;
                m.pane(face - side * 0.04f, y, wz, 1.15f, 1.35f, -side, trim);
                m.pane(face - side * 0.09f, y, wz, 0.9f, 1.1f, -side, random.nextInt(6) == 0 ? hex(0xFFF1A8) : GLASS);
            }
        }
    }

    private static void tree(MeshBuilder m, float x, float z, Random random) {
        int[] leaves = {hex(0x58C77A), hex(0x36B37E), hex(0xFFA6C9)};
        int leaf = leaves[random.nextInt(3)];
        float s = 0.85f + random.nextFloat() * 0.35f;
        m.box(x, 0.2f, z, 1.1f, 0.12f, 1.1f, hex(0xB08968));
        m.cylinder(x, 0.18f + 0.9f * s, z, 0.16f, 0.1f, 1.8f * s, hex(0x8B5E3C), 8);
        m.blob(x, 0.18f + 2.3f * s, z, 1.9f * s, 1.6f * s, 1.9f * s, leaf, 0.9f, 10, 6);
        m.blob(x + 0.2f * s, 0.18f + 3.05f * s, z + 0.1f, 1.35f * s, 1.2f * s, 1.35f * s, mix(leaf, WHITE, 0.22f), 0.9f, 10, 6);
    }

    private static void lamp(MeshBuilder m, int side, float z) {
        m.cylinder(side * 4.1f, 2.2f, z, 0.09f, 0.06f, 4.2f, DARK, 8);
        m.box(side * 3.8f, 4.3f, z, 0.9f, 0.08f, 0.08f, DARK);
        m.blob(side * 3.45f, 4.2f, z, 0.5f, 0.28f, 0.5f, glow(0xFFF3B0), 0.8f, 10, 6);
    }

    private static void bench(MeshBuilder m, int side, float z) {
        m.box(side * 6.2f, 0.65f, z, 0.6f, 0.1f, 1.8f, ORANGE).box(side * 6.5f, 1, z, 0.1f, 0.5f, 1.8f, ORANGE);
        m.box(side * 6.2f, 0.4f, z - 0.7f, 0.5f, 0.45f, 0.1f, DARK).box(side * 6.2f, 0.4f, z + 0.7f, 0.5f, 0.45f, 0.1f, DARK);
    }

    /** Glowing arch over the road where a new world begins. */
    private static Mesh gateway(int world) {
        int stone = hex(new int[] {0xFFFFFF, 0x7A8F6A, 0xE0AE68, 0xCFE6FF}[world]);
        int light = glow(new int[] {0xFFC928, 0x7CFF8A, 0xFFB03A, 0x6FE3FF}[world]);
        MeshBuilder m = new MeshBuilder();
        for (int side = -1; side <= 1; side += 2) {
            m.blob(side * 4.7f, 0.4f, 0, 1.5f, 1, 1.5f, stone, 0.3f);
            m.blob(side * 4.7f, 2, 0, 1, 3.4f, 1, stone, 0.3f);
            m.blob(side * 4.12f, 2, 0, 0.16f, 3.2f, 0.5f, light, 0.6f, 8, 6);
        }
        for (int i = 0; i <= 12; i++) {
            double a = Math.PI * i / 12;
            float c = (float) Math.cos(a), s = (float) Math.sin(a), tilt = (float) Math.toDegrees(a);
            m.turn(0, 0, tilt).blob(c * 4.7f, 3.6f + s * 4.7f, 0, 1.05f, 1.35f, 1.05f, stone, 0.35f);
            m.turn(0, 0, tilt).blob(c * 4.12f, 3.6f + s * 4.12f, 0, 0.16f, 1.1f, 0.5f, light, 0.6f, 8, 6);
        }
        return m.build();
    }

    /** Road, lane marks and wide ground, split along z so the curved-world bend stays smooth. */
    static void land(MeshBuilder m, int roadA, int roadB, int edge, int sideA, int sideB) {
        int slices = 6;
        float step = SEGMENT_LENGTH / slices;
        for (int i = 0; i < slices; i++) {
            float z = (i + 0.5f) * step;
            m.ground(0, 0, z, 7.2f, step, i % 2 == 0 ? roadA : roadB);
            for (int side = -1; side <= 1; side += 2) {
                m.ground(side * 22, 0.04f, z, 37.2f, step, i % 2 == 0 ? sideA : sideB);
                m.ground(side * 3.5f, 0.05f, z, 0.35f, step, edge);
            }
        }
    }

    /** Small glowing specks spread through one block of road. */
    static Mesh specks(int count, float w, float h, float d, int... colors) {
        Random random = new Random(count);
        MeshBuilder m = new MeshBuilder();
        for (int i = 0; i < count; i++) {
            float s = 0.6f + random.nextFloat() * 0.8f;
            m.turn(random.nextInt(90), random.nextInt(360), random.nextInt(90))
                    .blob(random.nextFloat() * 14 - 7, random.nextFloat() * WEATHER_HEIGHT, random.nextFloat() * SEGMENT_LENGTH, w * s, h * s, d * s, colors[i % colors.length], 1, 5, 3);
        }
        return m.build();
    }

    // ---------------------------------------------------------------- obstacles (front face at z = 0)

    private static Mesh cityObstacle(ObstacleType type) {
        MeshBuilder m = new MeshBuilder();
        switch (type) {
            case BARRIER: barrier(m); break;
            case GATE: gate(m); break;
            case BUS: bus(m, type.length); break;
            case CAR: car(m, type.length, hex(0x3F8CFF), WHITE, false); break;
            case MOVING_CAR: car(m, type.length, YELLOW, DARK, true); break;
            default: return null;
        }
        return m.build();
    }

    private static void barrier(MeshBuilder m) {
        m.ground(0, 0.02f, 0.25f, 2.1f, 0.9f, SHADE);
        for (int i = 0; i < 6; i++) m.box(-0.79f + i * 0.316f, 0.66f, 0.25f, 0.317f, 0.42f, 0.16f, i % 2 == 0 ? RED : WHITE);
        m.box(0, 0.26f, 0.25f, 1.8f, 0.14f, 0.1f, WHITE);
        for (int side = -1; side <= 1; side += 2) {
            m.box(side * 0.75f, 0.42f, 0.25f, 0.12f, 0.84f, 0.12f, DARK).box(side * 0.75f, 0.05f, 0.25f, 0.2f, 0.1f, 0.5f, DARK);
            m.blob(side * 0.75f, 0.93f, 0.25f, 0.2f, 0.2f, 0.2f, glow(0xFFB020), 1);
        }
    }

    private static void gate(MeshBuilder m) {
        m.ground(0, 0.02f, 0.2f, 2.2f, 0.8f, SHADE);
        for (int side = -1; side <= 1; side += 2)
            m.box(side * 0.98f, 1.5f, 0.2f, 0.12f, 3, 0.16f, DARK).box(side * 0.98f, 0.08f, 0.2f, 0.24f, 0.16f, 0.4f, METAL);
        m.blob(0, 1.68f, 0.2f, 2, 1.22f, 0.3f, hex(0x6C4DF6), 0.2f).blob(0, 2.75f, 0.2f, 2.1f, 0.7f, 0.26f, YELLOW, 0.2f);
        // Down arrows: "slide under".
        for (int i = -1; i <= 1; i++)
            for (int leg = -1; leg <= 1; leg += 2)
                m.turn(0, 0, leg * -40).box(i * 0.58f + leg * 0.11f, 1.68f, 0.03f, 0.12f, 0.42f, 0.06f, glow(0xFFFFFF));
    }

    private static void car(MeshBuilder m, float length, int body, int accent, boolean taxi) {
        float mid = length / 2;
        m.ground(0, 0.02f, mid, 2, length + 0.4f, SHADE);
        m.blob(0, 0.62f, mid, 1.75f, 0.75f, length, body, 0.3f);
        m.blob(0, 1.1f, mid + 0.2f, 1.45f, 0.85f, 2.1f, hex(0x33415C), 0.35f);
        m.blob(0, 1.42f, mid + 0.2f, 1.4f, 0.18f, 1.8f, body, 0.3f);
        m.box(0, 0.36f, 0.04f, 1.5f, 0.18f, 0.12f, accent);
        for (int side = -1; side <= 1; side += 2) {
            m.blob(side * 0.6f, 0.68f, 0.06f, 0.34f, 0.26f, 0.14f, glow(0xFFF6C8), 0.8f);
            wheel(m, side * 0.8f, 0.32f, 0.75f);
            wheel(m, side * 0.8f, 0.32f, length - 0.75f);
            if (taxi) for (int i = 0; i < 8; i++) m.box(side * 0.875f, 0.68f, 0.6f + i * 0.36f, 0.02f, 0.14f, 0.18f, DARK);
        }
        if (taxi) m.blob(0, 1.62f, mid + 0.2f, 0.7f, 0.24f, 0.3f, glow(0xFFFFFF), 0.3f);
    }

    private static void bus(MeshBuilder m, float length) {
        float mid = length / 2;
        m.ground(0, 0.02f, mid, 2.15f, length + 0.4f, SHADE);
        m.blob(0, 1.6f, mid, 1.9f, 2.75f, length, RED, 0.16f);
        m.box(0, 1.02f, mid, 1.93f, 0.16f, length - 0.5f, WHITE);
        m.blob(0, 1.95f, 0.02f, 1.6f, 1, 0.14f, GLASS, 0.2f).blob(0, 2.68f, 0.02f, 1.2f, 0.28f, 0.14f, glow(0xFFD84D), 0.2f);
        m.box(0, 0.5f, 0.02f, 1.7f, 0.25f, 0.16f, DARK);
        for (int side = -1; side <= 1; side += 2) {
            m.blob(side * 0.68f, 0.85f, 0, 0.34f, 0.28f, 0.14f, glow(0xFFF6C8), 0.9f);
            for (int i = 0; i < 5; i++) m.box(side * 0.95f, 2, 1.2f + i * 1.4f, 0.04f, 0.85f, 1.15f, GLASS);
            wheel(m, side * 0.82f, 0.42f, 1.5f);
            wheel(m, side * 0.82f, 0.42f, length - 1.5f);
        }
    }

    private static void wheel(MeshBuilder m, float x, float radius, float z) {
        m.turn(0, 0, 90).cylinder(x, radius, z, radius, radius, 0.26f, hex(0x22243A), 14);
        m.turn(0, 0, 90).cylinder(x, radius, z, radius * 0.55f, radius * 0.55f, 0.29f, hex(0xDDE3F0), 10);
    }

    // ---------------------------------------------------------------- colours

    static int hex(int rgb) { return 0xFF000000 | rgb; }
    static int glow(int rgb) { return rgb & 0xFFFFFF; }

    static int mix(int a, int b, float t) {
        int result = 0xFF;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int x = a >> shift & 255, y = b >> shift & 255;
            result = result << 8 | Math.round(x + (y - x) * t);
        }
        return result;
    }
}
