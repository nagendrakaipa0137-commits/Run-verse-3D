package com.runverse.endless.render;

import android.opengl.GLES20;
import java.nio.ByteBuffer;
import java.nio.ShortBuffer;

/** Vertex data for one model. Kept in memory so it can be uploaded again if Android drops the GL context. */
final class Mesh {
    static final int STRIDE = 20;
    private final ByteBuffer vertices;
    private final ShortBuffer indices;
    private final int indexCount;
    private int vertexBuffer, indexBuffer, generation = -1;
    private static int contextGeneration;

    Mesh(ByteBuffer vertices, ShortBuffer indices) {
        this.vertices = vertices;
        this.indices = indices;
        indexCount = indices.capacity();
    }

    static void contextCreated() { contextGeneration++; }

    void draw() {
        if (generation != contextGeneration) upload();
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vertexBuffer);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, indexBuffer);
        GLES20.glVertexAttribPointer(Shader.POSITION, 3, GLES20.GL_FLOAT, false, STRIDE, 0);
        GLES20.glVertexAttribPointer(Shader.NORMAL, 3, GLES20.GL_BYTE, true, STRIDE, 12);
        GLES20.glVertexAttribPointer(Shader.COLOR, 4, GLES20.GL_UNSIGNED_BYTE, true, STRIDE, 16);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, 0);
    }

    private void upload() {
        int[] ids = new int[2];
        GLES20.glGenBuffers(2, ids, 0);
        vertexBuffer = ids[0];
        indexBuffer = ids[1];
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vertexBuffer);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, vertices.capacity(), vertices.position(0), GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, indexBuffer);
        GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, indexCount * 2, indices.position(0), GLES20.GL_STATIC_DRAW);
        generation = contextGeneration;
    }
}
