package com.runverse.endless.render;

import java.util.Random;

/** Small reusable particles for coins, landings and crashes. */
final class Effects {
    private static final class Bit { float x, y, z, vx, vy, vz, life, maxLife, size; boolean spark; }

    private final Bit[] bits = new Bit[110];
    private final Random random = new Random();
    private int next;

    Effects() { for (int i = 0; i < bits.length; i++) bits[i] = new Bit(); }

    void clear() { for (Bit b : bits) b.life = 0; }
    void coin(float x, float y) { emit(true, x, y, 0.3f, 5, 3, 0.35f, 0.13f); }
    void puff(float x, float y, int count, float force) { emit(false, x, y, 0.2f, count, force, 0.45f, 0.24f); }

    void flame(float x, float y) { emit(true, x, y, -0.45f, 2, 1.2f, 0.3f, 0.26f); }
    void burst(float x, float y, float z) { emit(false, x, y, z, 10, 6, 0.6f, 0.42f); emit(true, x, y, z, 8, 7, 0.5f, 0.2f); }

    private void emit(boolean spark, float x, float y, float z, int count, float force, float life, float size) {
        for (int i = 0; i < count; i++) {
            Bit b = bits[next = (next + 1) % bits.length];
            b.spark = spark;
            b.x = x; b.y = y; b.z = z;
            b.vx = (random.nextFloat() * 2 - 1) * force;
            b.vy = random.nextFloat() * force + (spark ? 1.5f : 0);
            b.vz = (random.nextFloat() * 2 - 1) * force;
            b.life = b.maxLife = life;
            b.size = size;
        }
    }

    void tick(float dt, float worldSpeed) {
        for (Bit b : bits) {
            if (b.life <= 0) continue;
            b.life -= dt;
            if (b.spark) b.vy -= 8 * dt;
            b.x += b.vx * dt;
            b.y += b.vy * dt;
            b.z += (b.vz - worldSpeed * (b.spark ? 0.4f : 1)) * dt;
        }
    }

    void draw(Renderer3D r) {
        for (Bit b : bits) if (b.life > 0) r.draw(b.spark ? r.art.spark : r.art.dust, b.x, b.y, b.z, 0, b.size * b.life / b.maxLife);
    }
}
