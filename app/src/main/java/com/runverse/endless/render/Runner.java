package com.runverse.endless.render;

import android.opengl.Matrix;
import com.runverse.endless.game.GameConfig;
import com.runverse.endless.game.PlayerMotor;

/** Max: separate limbs animated from code for idle, run, jump, slide and fall. */
final class Runner {
    enum Pose { IDLE, RUN, CRASH }

    private static final float HIP_HEIGHT = 0.62f;
    private final float[] armSwing = new float[2], armSpread = new float[2], elbow = new float[2], hip = new float[2], knee = new float[2];
    private final float[] hips = new float[16], joint = new float[16];
    private float phase, slide, air, lean, crash, wave, hipY, pitch, headPitch, headYaw, headRoll, x, y;

    void reset() { phase = slide = air = lean = crash = 0; }

    void tick(PlayerMotor motor, Pose pose, float speed, float dt) {
        phase += dt * (pose == Pose.RUN ? 8 + speed * 0.42f : 2.2f);
        slide = approach(slide, motor.sliding() ? 1 : 0, dt * 9);
        air = approach(air, motor.grounded() ? 0 : 1, dt * 9);
        crash = pose == Pose.CRASH ? approach(crash, 1, dt * 3.2f) : 0;
        float side = Math.max(-1, Math.min(1, GameConfig.laneX(motor.lane()) - motor.x()));
        lean += (side - lean) * (1 - (float) Math.exp(-18 * dt));
        x = motor.x();
        y = motor.y();

        float s = (float) Math.sin(phase), c = (float) Math.cos(phase);
        wave = 0;
        if (pose == Pose.IDLE) {
            hipY = HIP_HEIGHT + s * 0.012f;
            pitch = 0;
            arm(0, 4, 9 + s * 3, 12);
            arm(1, 0, 150, 0); // a friendly wave
            wave = 15 + (float) Math.sin(phase * 4) * 22;
            leg(0, 0, 0);
            leg(1, 0, 0);
            headPitch = s * 2;
            headYaw = 0;
            headRoll = (float) Math.sin(phase * 0.5) * 5;
        } else {
            hipY = HIP_HEIGHT + Math.abs(c) * 0.07f - 0.03f;
            pitch = 10;
            for (int i = 0; i < 2; i++) {
                float swing = i == 0 ? s : -s, follow = i == 0 ? c : -c;
                arm(i, mix(swing * 55, i == 0 ? -120 : -60, air), 12 + air * 30, 85 - air * 40);
                float h = mix(swing * -48 - 8, i == 0 ? -75 : 15, air);
                float k = mix(25 + Math.max(0, follow) * 75, i == 0 ? 85 : 60, air);
                leg(i, mix(h, i == 0 ? -20 : -35, slide), mix(k, i == 0 ? 5 : 45, slide));
            }
            headPitch = -8 + slide * 40;
            headYaw = lean * 15;
            headRoll = 0;
        }
        hipY = mix(hipY, 0.2f, slide);
        pitch = mix(pitch, -62, slide);
        if (crash > 0) {
            float fall = 1 - (1 - crash) * (1 - crash);
            hipY = mix(hipY, 0.2f, fall) + (float) Math.sin(crash * Math.PI) * 0.5f;
            pitch = mix(pitch, -88, fall);
            arm(0, -150 * fall, 40, 10);
            arm(1, -150 * fall, 40, 10);
            leg(0, -30 * fall, 20);
            leg(1, -10 * fall, 35);
        }
    }

    void draw(Renderer3D r) {
        Matrix.setIdentityM(hips, 0);
        Matrix.translateM(hips, 0, x, y + hipY, -crash * 0.9f);
        turn(hips, pitch, lean * 18, -lean * 14);
        r.draw(r.art.torso, hips);
        from(hips, 0, 0.5f);
        turn(joint, headPitch, headYaw, headRoll);
        r.draw(r.art.head, joint);
        for (int i = 0; i < 2; i++) {
            int side = i == 0 ? -1 : 1;
            from(hips, side * 0.27f, 0.42f);
            turn(joint, armSwing[i], 0, side * armSpread[i]);
            r.draw(r.art.upperArm, joint);
            Matrix.translateM(joint, 0, 0, -0.21f, 0);
            turn(joint, -elbow[i], 0, i == 1 ? wave : 0);
            r.draw(r.art.forearm, joint);
            from(hips, side * 0.11f, 0);
            turn(joint, hip[i], 0, 0);
            r.draw(r.art.thigh, joint);
            Matrix.translateM(joint, 0, 0, -0.29f, 0);
            turn(joint, knee[i], 0, 0);
            r.draw(r.art.shin, joint);
        }
    }

    void drawShadow(Renderer3D r) { r.drawShadow(x, -crash * 0.9f, mix(1.15f, 0.65f, y / GameConfig.JUMP_HEIGHT)); }

    private void from(float[] parent, float px, float py) { Matrix.translateM(joint, 0, parent, 0, px, py, 0); }

    private static void turn(float[] m, float rx, float ry, float rz) {
        if (ry != 0) Matrix.rotateM(m, 0, ry, 0, 1, 0);
        if (rx != 0) Matrix.rotateM(m, 0, rx, 1, 0, 0);
        if (rz != 0) Matrix.rotateM(m, 0, rz, 0, 0, 1);
    }

    private void arm(int i, float swing, float spread, float bend) { armSwing[i] = swing; armSpread[i] = spread; elbow[i] = bend; }
    private void leg(int i, float h, float k) { hip[i] = h; knee[i] = k; }
    private static float mix(float a, float b, float t) { return a + (b - a) * t; }
    private static float approach(float value, float target, float step) { return value < target ? Math.min(target, value + step) : Math.max(target, value - step); }
}
