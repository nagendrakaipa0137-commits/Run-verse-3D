package com.runverse.endless.render;

import android.opengl.GLES20;
import android.opengl.Matrix;

/** Draws meshes. World axes: x right, y up, z forward along the road. */
final class Renderer3D {
    final Palette palette = new Palette();
    final Art art = new Art();
    private final float[] projection = new float[16], view = new float[16], viewProjection = new float[16], scratch = new float[16];
    private final float[] camera = new float[3], right = new float[3], up = new float[3], forward = new float[3];
    private Shader toon, shadow, sky;
    private int toonModel, toonFog, shadowModel, skyQuad;
    private final float[] sun = new float[3];
    private float bendX, tanX, tanY;

    /** GL thread, whenever Android gives us a new GL context. */
    void contextCreated() {
        Mesh.contextCreated();
        toon = new Shader(Shader.TOON_VERTEX, Shader.TOON_FRAGMENT);
        shadow = new Shader(Shader.SHADOW_VERTEX, Shader.SHADOW_FRAGMENT);
        sky = new Shader(Shader.SKY_VERTEX, Shader.SKY_FRAGMENT);
        toonModel = toon.uniform("uModel");
        toonFog = toon.uniform("uFog");
        shadowModel = shadow.uniform("uModel");
        int[] id = new int[1];
        GLES20.glGenBuffers(1, id, 0);
        skyQuad = id[0];
        java.nio.ByteBuffer quad = java.nio.ByteBuffer.allocateDirect(48).order(java.nio.ByteOrder.nativeOrder());
        for (float f : new float[] {-1, -1, 0, 1, -1, 0, -1, 1, 0, 1, 1, 0}) quad.putFloat(f);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, skyQuad);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, 48, quad.position(0), GLES20.GL_STATIC_DRAW);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        // The view matrix mirrors the left-handed world, which reverses triangle order.
        GLES20.glFrontFace(GLES20.GL_CW);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
    }

    void setCamera(float x, float y, float z, float tx, float ty, float tz, float fovDegrees, float aspect) {
        camera[0] = x; camera[1] = y; camera[2] = z;
        forward[0] = tx - x; forward[1] = ty - y; forward[2] = tz - z;
        normalise(forward);
        // right = worldUp x forward, up = forward x right
        right[0] = forward[2]; right[1] = 0; right[2] = -forward[0];
        normalise(right);
        up[0] = forward[1] * right[2] - forward[2] * right[1];
        up[1] = forward[2] * right[0] - forward[0] * right[2];
        up[2] = forward[0] * right[1] - forward[1] * right[0];
        for (int i = 0; i < 3; i++) {
            view[i * 4] = right[i];
            view[i * 4 + 1] = up[i];
            view[i * 4 + 2] = -forward[i];
            view[i * 4 + 3] = 0;
        }
        view[12] = -dot(right, camera);
        view[13] = -dot(up, camera);
        view[14] = dot(forward, camera);
        view[15] = 1;
        tanY = (float) Math.tan(Math.toRadians(fovDegrees) / 2);
        tanX = tanY * aspect;
        Matrix.perspectiveM(projection, 0, fovDegrees, aspect, 0.3f, 400f);
        Matrix.multiplyMM(viewProjection, 0, projection, 0, view, 0);
    }

    void setBend(float sideways) { bendX = sideways; }

    /** Where the light comes from. */
    void setSun(float x, float y, float z) {
        sun[0] = x; sun[1] = y; sun[2] = z;
        normalise(sun);
    }

    void begin() {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glUseProgram(sky.program);
        GLES20.glDepthMask(false);
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        GLES20.glUniform3f(sky.uniform("uRight"), right[0] * tanX, right[1] * tanX, right[2] * tanX);
        GLES20.glUniform3f(sky.uniform("uUp"), up[0] * tanY, up[1] * tanY, up[2] * tanY);
        GLES20.glUniform3fv(sky.uniform("uForward"), 1, forward, 0);
        GLES20.glUniform3fv(sky.uniform("uHorizon"), 1, palette.horizon, 0);
        GLES20.glUniform3fv(sky.uniform("uZenith"), 1, palette.zenith, 0);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, skyQuad);
        GLES20.glEnableVertexAttribArray(Shader.POSITION);
        GLES20.glVertexAttribPointer(Shader.POSITION, 3, GLES20.GL_FLOAT, false, 12, 0);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        GLES20.glDepthMask(true);
        GLES20.glEnable(GLES20.GL_CULL_FACE);

        GLES20.glEnableVertexAttribArray(Shader.NORMAL);
        GLES20.glEnableVertexAttribArray(Shader.COLOR);
        useWorld(toon);
        GLES20.glUniform3fv(toon.uniform("uHorizon"), 1, palette.horizon, 0);
        GLES20.glUniform3fv(toon.uniform("uSun"), 1, sun, 0);
        GLES20.glUniform3fv(toon.uniform("uSunColor"), 1, palette.sun, 0);
        GLES20.glUniform3fv(toon.uniform("uShade"), 1, palette.shade, 0);
        setFog(1f);
    }

    private void useWorld(Shader shader) {
        GLES20.glUseProgram(shader.program);
        GLES20.glUniformMatrix4fv(shader.uniform("uViewProjection"), 1, false, viewProjection, 0);
        GLES20.glUniform3fv(shader.uniform("uCamera"), 1, camera, 0);
        GLES20.glUniform2f(shader.uniform("uBend"), bendX, -0.0009f);
    }

    void setFog(float amount) { GLES20.glUniform1f(toonFog, amount); }

    void draw(Mesh mesh, float[] model) {
        GLES20.glUniformMatrix4fv(toonModel, 1, false, model, 0);
        mesh.draw();
    }

    void draw(Mesh mesh, float x, float y, float z, float turnY, float scale) {
        Matrix.setIdentityM(scratch, 0);
        Matrix.translateM(scratch, 0, x, y, z);
        if (turnY != 0) Matrix.rotateM(scratch, 0, turnY, 0, 1, 0);
        if (scale != 1) Matrix.scaleM(scratch, 0, scale, scale, scale);
        draw(mesh, scratch);
    }

    /** Draws a ball or log turned about its own axle. */
    void drawRolling(Mesh mesh, float x, float y, float z, float degrees) {
        Matrix.setIdentityM(scratch, 0);
        Matrix.translateM(scratch, 0, x, y, z);
        Matrix.rotateM(scratch, 0, degrees, 1, 0, 0);
        draw(mesh, scratch);
    }

    /** Draw last: soft contact shadow under the runner. */
    void drawShadow(float x, float z, float size) {
        useWorld(shadow);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glDepthMask(false);
        Matrix.setIdentityM(scratch, 0);
        Matrix.translateM(scratch, 0, x, 0.04f, z);
        Matrix.scaleM(scratch, 0, size, 1, size);
        GLES20.glUniformMatrix4fv(shadowModel, 1, false, scratch, 0);
        art.shadow.draw();
        GLES20.glDepthMask(true);
        GLES20.glDisable(GLES20.GL_BLEND);
    }

    private static float dot(float[] a, float[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }

    private static void normalise(float[] v) {
        float length = (float) Math.sqrt(dot(v, v));
        for (int i = 0; i < 3; i++) v[i] /= length;
    }
}
