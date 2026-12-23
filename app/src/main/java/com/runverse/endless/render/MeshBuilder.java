package com.runverse.endless.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import java.util.Arrays;

/** Combines coloured primitives into one mesh, so a whole model costs one draw call. Colours are 0xAARRGGBB; alpha 0 glows. */
final class MeshBuilder {
    private float[] position = new float[3 * 1024], normal = new float[3 * 1024];
    private int[] color = new int[1024], index = new int[4096];
    private int vertexCount, indexCount;
    /** Placement of the next primitives: a rotation matrix (by rows) and an offset. */
    private final float[] r = {1, 0, 0, 0, 1, 0, 0, 0, 1};
    private float ox, oy, oz;

    /** Rotates the next primitive only. Degrees, applied in the order z, x, y. */
    MeshBuilder turn(float x, float y, float z) {
        double a = Math.toRadians(x), b = Math.toRadians(y), c = Math.toRadians(z);
        float sx = (float) Math.sin(a), cx = (float) Math.cos(a), sy = (float) Math.sin(b), cy = (float) Math.cos(b);
        float sz = (float) Math.sin(c), cz = (float) Math.cos(c);
        r[0] = cy * cz + sy * sx * sz; r[1] = sy * sx * cz - cy * sz; r[2] = sy * cx;
        r[3] = cx * sz; r[4] = cx * cz; r[5] = -sx;
        r[6] = cy * sx * sz - sy * cz; r[7] = sy * sz + cy * sx * cz; r[8] = cy * cx;
        return this;
    }

    private void at(float x, float y, float z) { ox = x; oy = y; oz = z; }

    private MeshBuilder done() {
        Arrays.fill(r, 0f);
        r[0] = r[4] = r[8] = 1f;
        ox = oy = oz = 0f;
        return this;
    }

    MeshBuilder blob(float x, float y, float z, float w, float h, float d, int col, float roundness) {
        return blob(x, y, z, w, h, d, col, roundness, 12, 8);
    }

    /** Rounded shape. roundness 1 = ellipsoid, 0.2 = box with soft edges. */
    MeshBuilder blob(float x, float y, float z, float w, float h, float d, int col, float roundness, int around, int rings) {
        at(x, y, z);
        float rx = w / 2, ry = h / 2, rz = d / 2, inverse = 2f - roundness;
        int first = vertexCount;
        for (int i = 0; i <= rings; i++) {
            double v = Math.PI * (i / (double) rings - 0.5);
            float cv = (float) Math.cos(v), sv = (float) Math.sin(v);
            for (int j = 0; j <= around; j++) {
                double u = 2 * Math.PI * j / around;
                float cu = (float) Math.cos(u), su = (float) Math.sin(u);
                vertex(rx * pow(cv, roundness) * pow(cu, roundness), ry * pow(sv, roundness), rz * pow(cv, roundness) * pow(su, roundness),
                        pow(cv, inverse) * pow(cu, inverse) / rx, pow(sv, inverse) / ry, pow(cv, inverse) * pow(su, inverse) / rz, col);
            }
        }
        for (int i = 0; i < rings; i++) {
            for (int j = 0; j < around; j++) {
                int a = first + i * (around + 1) + j, b = a + around + 1;
                triangle(a, b, b + 1);
                triangle(a, b + 1, a + 1);
            }
        }
        return done();
    }

    MeshBuilder box(float x, float y, float z, float w, float h, float d, int col) {
        at(x, y, z);
        float[] half = {w / 2, h / 2, d / 2};
        for (int axis = 0; axis < 3; axis++) {
            for (int sign = -1; sign <= 1; sign += 2) {
                int first = vertexCount;
                for (int corner = 0; corner < 4; corner++) {
                    float[] p = new float[3], n = new float[3];
                    n[axis] = sign;
                    p[axis] = sign * half[axis];
                    p[(axis + 1) % 3] = (corner == 1 || corner == 2 ? 1 : -1) * half[(axis + 1) % 3];
                    p[(axis + 2) % 3] = (corner >= 2 ? 1 : -1) * half[(axis + 2) % 3];
                    vertex(p[0], p[1], p[2], n[0], n[1], n[2], col);
                }
                triangle(first, first + 1, first + 2);
                triangle(first, first + 2, first + 3);
            }
        }
        return done();
    }

    /** Upright cylinder or cone, unless turned. */
    MeshBuilder cylinder(float x, float y, float z, float bottom, float top, float height, int col, int sides) {
        at(x, y, z);
        float slope = (bottom - top) / height, half = height / 2;
        int first = vertexCount;
        for (int i = 0; i <= sides; i++) {
            float c = (float) Math.cos(2 * Math.PI * i / sides), s = (float) Math.sin(2 * Math.PI * i / sides);
            vertex(c * bottom, -half, s * bottom, c, slope, s, col);
            vertex(c * top, half, s * top, c, slope, s, col);
        }
        for (int i = 0; i < sides; i++) {
            int a = first + i * 2;
            triangle(a, a + 1, a + 3);
            triangle(a, a + 3, a + 2);
        }
        cap(half, 1, top, sides, col);
        cap(-half, -1, bottom, sides, col);
        return done();
    }

    private void cap(float y, int up, float radius, int sides, int col) {
        int first = vertexCount;
        vertex(0, y, 0, 0, up, 0, col);
        for (int i = 0; i <= sides; i++) {
            double a = 2 * Math.PI * i / sides;
            vertex((float) Math.cos(a) * radius, y, (float) Math.sin(a) * radius, 0, up, 0, col);
        }
        for (int i = 1; i <= sides; i++) triangle(first, first + i, first + i + 1);
    }

    /** Flat rectangle facing up. */
    MeshBuilder ground(float x, float y, float z, float width, float length, int col) {
        float w = width / 2, l = length / 2;
        int first = vertexCount;
        vertex(x - w, y, z - l, 0, 1, 0, col);
        vertex(x - w, y, z + l, 0, 1, 0, col);
        vertex(x + w, y, z + l, 0, 1, 0, col);
        vertex(x + w, y, z - l, 0, 1, 0, col);
        triangle(first, first + 1, first + 2);
        triangle(first, first + 2, first + 3);
        return this;
    }

    /** Flat rectangle facing left or right, for windows. */
    MeshBuilder pane(float x, float y, float z, float width, float height, int facing, int col) {
        float w = width / 2, h = height / 2;
        int first = vertexCount;
        vertex(x, y - h, z - w, facing, 0, 0, col);
        vertex(x, y + h, z - w, facing, 0, 0, col);
        vertex(x, y + h, z + w, facing, 0, 0, col);
        vertex(x, y - h, z + w, facing, 0, 0, col);
        triangle(first, first + 1, first + 2);
        triangle(first, first + 2, first + 3);
        return this;
    }

    Mesh build() {
        if (vertexCount > 65535) throw new IllegalStateException("Mesh too large: " + vertexCount);
        ByteBuffer v = ByteBuffer.allocateDirect(vertexCount * Mesh.STRIDE).order(ByteOrder.nativeOrder());
        for (int i = 0; i < vertexCount; i++) {
            for (int k = 0; k < 3; k++) v.putFloat(position[i * 3 + k]);
            for (int k = 0; k < 3; k++) v.put((byte) Math.round(normal[i * 3 + k] * 127));
            v.put((byte) 0);
            int c = color[i];
            v.put((byte) (c >> 16)).put((byte) (c >> 8)).put((byte) c).put((byte) (c >>> 24));
        }
        ShortBuffer s = ByteBuffer.allocateDirect(indexCount * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
        for (int i = 0; i < indexCount; i++) s.put((short) index[i]);
        return new Mesh(v, s);
    }

    private void vertex(float x, float y, float z, float nx, float ny, float nz, int col) {
        if (vertexCount == color.length) {
            position = Arrays.copyOf(position, position.length * 2);
            normal = Arrays.copyOf(normal, normal.length * 2);
            color = Arrays.copyOf(color, color.length * 2);
        }
        int i = vertexCount * 3;
        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        nx /= length; ny /= length; nz /= length;
        position[i] = ox + r[0] * x + r[1] * y + r[2] * z;
        position[i + 1] = oy + r[3] * x + r[4] * y + r[5] * z;
        position[i + 2] = oz + r[6] * x + r[7] * y + r[8] * z;
        normal[i] = r[0] * nx + r[1] * ny + r[2] * nz;
        normal[i + 1] = r[3] * nx + r[4] * ny + r[5] * nz;
        normal[i + 2] = r[6] * nx + r[7] * ny + r[8] * nz;
        color[vertexCount++] = col;
    }

    /** Adds a triangle, flipping it if needed so it faces the way its normals point. */
    private void triangle(int a, int b, int c) {
        if (indexCount + 3 > index.length) index = Arrays.copyOf(index, index.length * 2);
        float ux = position[b * 3] - position[a * 3], uy = position[b * 3 + 1] - position[a * 3 + 1], uz = position[b * 3 + 2] - position[a * 3 + 2];
        float vx = position[c * 3] - position[a * 3], vy = position[c * 3 + 1] - position[a * 3 + 1], vz = position[c * 3 + 2] - position[a * 3 + 2];
        float fx = uy * vz - uz * vy, fy = uz * vx - ux * vz, fz = ux * vy - uy * vx;
        if (fx * fx + fy * fy + fz * fz < 1e-14f) return;
        float facing = 0;
        for (int i : new int[] {a, b, c}) facing += fx * normal[i * 3] + fy * normal[i * 3 + 1] + fz * normal[i * 3 + 2];
        index[indexCount++] = a;
        index[indexCount++] = facing < 0 ? c : b;
        index[indexCount++] = facing < 0 ? b : c;
    }

    private static float pow(float value, float exponent) {
        float a = Math.abs(value);
        return a < 0.00001f ? 0f : Math.signum(value) * (float) Math.pow(a, exponent);
    }
}
