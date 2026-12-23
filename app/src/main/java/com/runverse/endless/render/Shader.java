package com.runverse.endless.render;

import android.opengl.GLES20;

/** A compiled GL program. */
final class Shader {
    static final int POSITION = 0, NORMAL = 1, COLOR = 2;
    final int program;

    Shader(String vertex, String fragment) {
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, compile(GLES20.GL_VERTEX_SHADER, vertex));
        GLES20.glAttachShader(program, compile(GLES20.GL_FRAGMENT_SHADER, fragment));
        GLES20.glBindAttribLocation(program, POSITION, "aPosition");
        GLES20.glBindAttribLocation(program, NORMAL, "aNormal");
        GLES20.glBindAttribLocation(program, COLOR, "aColor");
        GLES20.glLinkProgram(program);
        int[] ok = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, ok, 0);
        if (ok[0] == 0) throw new IllegalStateException("Shader link failed: " + GLES20.glGetProgramInfoLog(program));
    }

    int uniform(String name) { return GLES20.glGetUniformLocation(program, name); }

    private static int compile(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] ok = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) throw new IllegalStateException("Shader compile failed: " + GLES20.glGetShaderInfoLog(shader));
        return shader;
    }

    /** Bends the world with distance, so the road curves away over the horizon. */
    private static final String BEND =
            "uniform mat4 uViewProjection; uniform mat4 uModel; uniform vec3 uCamera; uniform vec2 uBend;\n"
            + "vec4 bend(vec3 p) { float d = p.z - uCamera.z; p.xy += d * d * uBend; return uViewProjection * vec4(p, 1.0); }\n";

    /** Soft toon light from vertex colours plus distance fog. No textures, so it stays cheap on low-end phones. */
    static final String TOON_VERTEX = BEND
            + "attribute vec3 aPosition; attribute vec3 aNormal; attribute vec4 aColor;\n"
            + "uniform float uFog;\n"
            + "varying vec4 vColor; varying vec3 vNormal; varying vec3 vView; varying float vFog;\n"
            + "void main() {\n"
            + "  vec3 p = (uModel * vec4(aPosition, 1.0)).xyz;\n"
            + "  vNormal = normalize(mat3(uModel[0].xyz, uModel[1].xyz, uModel[2].xyz) * aNormal);\n"
            + "  vView = normalize(uCamera - p);\n"
            + "  vFog = clamp((abs(p.z - uCamera.z) - 70.0) / 90.0, 0.0, 1.0) * uFog;\n"
            + "  vColor = aColor;\n"
            + "  gl_Position = bend(p);\n"
            + "}";
    static final String TOON_FRAGMENT = "precision mediump float;\n"
            + "uniform vec3 uHorizon; uniform vec3 uSun; uniform vec3 uSunColor; uniform vec3 uShade;\n"
            + "varying vec4 vColor; varying vec3 vNormal; varying vec3 vView; varying float vFog;\n"
            + "void main() {\n"
            + "  vec3 n = normalize(vNormal);\n"
            + "  vec3 light = mix(uShade, uSunColor, smoothstep(0.3, 0.75, dot(n, uSun) * 0.5 + 0.5));\n"
            + "  float edge = 1.0 - clamp(dot(n, normalize(vView)), 0.0, 1.0);\n"
            + "  float rim = edge * edge * edge * edge * 0.18 * clamp(n.y + 0.6, 0.0, 1.0);\n"
            + "  vec3 c = mix(vColor.rgb, vColor.rgb * light + rim, vColor.a);\n"
            + "  gl_FragColor = vec4(mix(c, uHorizon, vFog), 1.0);\n"
            + "}";

    static final String SHADOW_VERTEX = BEND
            + "attribute vec3 aPosition; varying vec2 vUv;\n"
            + "void main() { vUv = aPosition.xz * 2.0; gl_Position = bend((uModel * vec4(aPosition, 1.0)).xyz); }";
    static final String SHADOW_FRAGMENT = "precision mediump float; varying vec2 vUv;\n"
            + "void main() { gl_FragColor = vec4(0.05, 0.04, 0.15, 0.5 * (1.0 - smoothstep(0.2, 1.0, length(vUv)))); }";

    static final String SKY_VERTEX = "attribute vec3 aPosition; uniform vec3 uRight; uniform vec3 uUp; uniform vec3 uForward; varying vec3 vDirection;\n"
            + "void main() { vDirection = uForward + uRight * aPosition.x + uUp * aPosition.y; gl_Position = vec4(aPosition.xy, 0.9999, 1.0); }";
    static final String SKY_FRAGMENT = "precision mediump float; uniform vec3 uHorizon; uniform vec3 uZenith; varying vec3 vDirection;\n"
            + "void main() { gl_FragColor = vec4(mix(uHorizon, uZenith, smoothstep(-0.05, 0.45, normalize(vDirection).y)), 1.0); }";
}
