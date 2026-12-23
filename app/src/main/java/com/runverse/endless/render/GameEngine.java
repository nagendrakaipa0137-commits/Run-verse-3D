package com.runverse.endless.render;

import static com.runverse.endless.game.GameSession.*;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.util.Log;
import com.runverse.endless.BuildConfig;
import com.runverse.endless.game.Autopilot;
import com.runverse.endless.game.Coin;
import com.runverse.endless.game.GameConfig;
import com.runverse.endless.game.GameSession;
import com.runverse.endless.game.Obstacle;
import com.runverse.endless.game.ObstacleType;
import com.runverse.endless.game.Pickup;
import com.runverse.endless.game.PlayerMotor;
import com.runverse.endless.game.PowerUp;
import com.runverse.endless.game.WorldMap;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** Runs and draws the game on the GL thread. Other threads talk to it only through {@link #input}. */
public final class GameEngine implements GLSurfaceView.Renderer {
    public static final int LEFT = 0, RIGHT = 1, UP = 2, DOWN = 3, PLAY = 4, RESTART = 5, HOME = 6, PAUSE = 7, RESUME = 8;
    /** Add a world number to choose where runs start. */
    public static final int START_WORLD = 100;

    public enum State { LOADING, HOME, RUNNING, PAUSED, COUNTDOWN, CRASHING, GAME_OVER }

    /** Called on the GL thread. */
    public interface Listener {
        void onState(State state);
        void onHud(int score, int metres, int coins, int multiplier);
        void onEvents(int events, float speed);
        void onWorld(int world, boolean announce);
        /** Share of time left for each power-up, in PowerUp order. */
        void onPowers(float[] remaining);
        void onPowerUp(PowerUp type);
        void onCountdown(int number);
        void onCrash(int score, double distance, int coins);
    }

    private static final float SPLASH_TIME = 1.2f, CRASH_TIME = 1.1f, COUNT_TIME = 0.6f, MAX_STEP = 1f / 20f;

    private final Listener listener;
    private final ConcurrentLinkedQueue<Integer> inputs = new ConcurrentLinkedQueue<>();
    private final Random random = new Random();
    private final Runner runner = new Runner();
    private final Effects effects = new Effects();
    private final float[] hudPowers = new float[PowerUp.values().length];
    private final int[] street = new int[64];
    private Renderer3D renderer;
    private GameSession session;
    private State state = State.LOADING;
    private long lastFrame;
    private float aspect = 0.5f, stateTime, clock, cameraBlend, cameraX, shake;
    /** Debug builds only: the game plays itself and logs its frame rate. */
    public volatile boolean autopilot;
    /** Debug builds only: a power-up number to start each run with, or -1. */
    public volatile int startPower = -1;
    private int frames, slowFrames;
    private float frameTime;
    private int startWorld, countdown, hudScore, hudMetres, hudCoins, hudMultiplier;

    GameEngine(Listener listener) { this.listener = listener; }

    public void input(int action) { inputs.add(action); }

    @Override public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        if (renderer == null) {
            renderer = new Renderer3D();
            newSession();
        }
        renderer.contextCreated();
        lastFrame = 0;
    }

    @Override public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        aspect = width / (float) height;
    }

    @Override public void onDrawFrame(GL10 gl) {
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 1f / 60 : Math.min(MAX_STEP, (now - lastFrame) / 1e9f);
        lastFrame = now;
        if (BuildConfig.DEBUG && autopilot) logFrameRate(dt);
        for (Integer action; (action = inputs.poll()) != null; ) handle(action);
        update(dt);
        draw();
    }

    private void logFrameRate(float dt) {
        frames++;
        frameTime += dt;
        if (dt > 0.025f) slowFrames++;
        if (frameTime < 5) return;
        Log.i("Runverse", String.format("fps %.1f, slow frames %d of %d, run %.0f s, %.0f m", frames / frameTime, slowFrames, frames, session.time(), session.distance()));
        frames = slowFrames = 0;
        frameTime = 0;
    }

    // ---------------------------------------------------------------- game flow

    private void handle(int action) {
        if (action >= START_WORLD) {
            startWorld = action - START_WORLD;
            if (state == State.HOME) newSession();
            return;
        }
        boolean running = state == State.RUNNING;
        switch (action) {
            case LEFT: if (running) session.move(-1); break;
            case RIGHT: if (running) session.move(1); break;
            case UP: if (running) session.jump(); break;
            case DOWN: if (running) session.slide(); break;
            case PLAY: if (state == State.HOME) startRun(false); break;
            case RESTART: if (state == State.PAUSED || state == State.GAME_OVER) startRun(true); break;
            case HOME: if (state == State.PAUSED || state == State.GAME_OVER) goHome(); break;
            case PAUSE: if (running || state == State.COUNTDOWN) setState(State.PAUSED); break;
            case RESUME: if (state == State.PAUSED) { countdown = 0; setState(State.COUNTDOWN); } break;
        }
    }

    private void update(float dt) {
        stateTime += dt;
        switch (state) {
            case LOADING:
                if (stateTime >= SPLASH_TIME) goHome();
                break;
            case RUNNING:
                run(dt);
                break;
            case COUNTDOWN:
                int left = 3 - (int) (stateTime / COUNT_TIME);
                if (left != countdown) listener.onCountdown(countdown = left);
                if (left <= 0) setState(State.RUNNING);
                break;
            case CRASHING:
                if (stateTime >= CRASH_TIME) setState(State.GAME_OVER);
                break;
            default:
                break;
        }
        if (state == State.PAUSED || state == State.COUNTDOWN) return;

        clock += dt;
        boolean crashed = state == State.CRASHING || state == State.GAME_OVER;
        if (crashed) session.player.tick(dt); // finish the fall if the crash was in mid-air
        runner.tick(session.player, crashed ? Runner.Pose.CRASH : state == State.RUNNING ? Runner.Pose.RUN : Runner.Pose.IDLE, session.speed(), dt);
        effects.tick(dt, state == State.RUNNING ? session.speed() : 0);
        boolean behind = crashed || state == State.RUNNING;
        cameraBlend = Math.max(0, Math.min(1, cameraBlend + (behind ? dt : -dt) / 0.9f));
        cameraX += (session.player.x() - cameraX) * (1 - (float) Math.exp(-10 * dt));
        shake = Math.max(0, shake - dt * 1.2f);
    }

    private void run(float dt) {
        if (BuildConfig.DEBUG && startPower >= 0 && session.time() == 0) session.give(PowerUp.values()[startPower]);
        if (BuildConfig.DEBUG && autopilot) Autopilot.steer(session);
        int events = session.tick(dt);
        PlayerMotor player = session.player;
        for (Coin c : session.collected) effects.coin(c.x(player), c.height(player));
        double distance = session.distance();
        for (Obstacle o : session.smashed) effects.burst(GameConfig.laneX(o.lane), 1, (float) Math.max(0.5, o.z - distance));
        if ((events & SMASHED) != 0) shake = Math.max(shake, 0.35f);
        if ((events & POWERED_UP) != 0) {
            for (int i = 0; i < 3; i++) effects.coin(player.x(), 0.6f + i * 0.4f);
            listener.onPowerUp(session.lastPower());
        }
        if (session.has(PowerUp.ROCKET)) effects.flame(player.x(), player.y() + 0.65f);
        if ((events & JUMPED) != 0 && session.has(PowerUp.JUMP_BOOST)) for (int i = 0; i < 3; i++) effects.coin(player.x(), 0.2f);
        reportPowers();
        if ((events & LANDED) != 0) effects.puff(session.player.x(), 0.1f, 5, 1.6f);
        if ((events & NEW_WORLD) != 0) listener.onWorld(session.world(), true);
        if ((events & BUMPED) != 0) shake = 0.4f;
        if (events != 0) listener.onEvents(events, session.speed());
        reportHud(false);
        if ((events & CRASHED) != 0) {
            shake = 1;
            effects.puff(session.player.x(), 0.8f, 14, 4);
            listener.onCrash(session.score(), session.distance(), session.coinCount());
            setState(State.CRASHING);
        }
    }

    private void reportHud(boolean force) {
        int score = session.score(), metres = (int) session.distance(), coins = session.coinCount(), multiplier = session.multiplier();
        if (!force && score == hudScore && metres == hudMetres && coins == hudCoins && multiplier == hudMultiplier) return;
        listener.onHud(hudScore = score, hudMetres = metres, hudCoins = coins, hudMultiplier = multiplier);
    }

    private void reportPowers() {
        boolean changed = false;
        for (PowerUp p : PowerUp.values()) {
            // Rounded so the timers redraw a few times a second, not every frame.
            float left = (float) Math.ceil(session.remaining(p) * 60) / 60;
            changed |= left != hudPowers[p.ordinal()];
            hudPowers[p.ordinal()] = left;
        }
        if (changed) listener.onPowers(hudPowers.clone());
    }

    private void startRun(boolean immediately) {
        newSession();
        if (immediately) cameraBlend = 1;
        reportHud(true);
        reportPowers();
        setState(State.RUNNING);
    }

    private void goHome() {
        newSession();
        cameraBlend = 0;
        setState(State.HOME);
    }

    private void newSession() {
        session = new GameSession(random.nextLong(), startWorld);
        listener.onWorld(startWorld, false);
        runner.reset();
        effects.clear();
        cameraX = shake = 0;
        for (int i = 0; i < street.length; i++) {
            // A random order without the same block twice in a row.
            int previous = i == 0 ? 0 : street[i - 1];
            street[i] = (previous + 1 + random.nextInt(Art.SEGMENT_VARIANTS - 1)) % Art.SEGMENT_VARIANTS;
        }
    }

    private void setState(State next) {
        state = next;
        stateTime = 0;
        listener.onState(next);
    }

    // ---------------------------------------------------------------- drawing

    private void draw() {
        double distance = session.distance();
        placeCamera();
        // The road gently winds left and right.
        float winding = (float) Math.sin(distance * 0.005) * 0.0006f * Math.min(1, session.time() / 6);
        renderer.setBend(winding);
        WorldMap worlds = session.worlds;
        // Sky and light fade across from 50 m before a gateway to 20 m after it.
        double change = worlds.changeAfter(distance - 20);
        float cross = (float) Math.max(0, Math.min(1, (distance - change + 50) / 70));
        renderer.palette.blend(worlds.worldAt(change - 1), worlds.worldAt(change), cross * cross * (3 - 2 * cross));
        renderer.begin();

        // On the home screen the camera faces the runner, so the street behind is drawn too.
        float back = cameraBlend < 1 ? 130 : 20;
        long first = (long) Math.floor((distance - back) / Art.SEGMENT_LENGTH);
        long last = (long) Math.floor((distance + (cameraBlend > 0 ? GameConfig.VIEW_DISTANCE : 10)) / Art.SEGMENT_LENGTH);
        for (long i = first; i <= last; i++) {
            double z = i * Art.SEGMENT_LENGTH;
            renderer.draw(renderer.art.segments[worlds.worldAt(z)][street[(int) Math.floorMod(i, (long) street.length)]], 0, 0, (float) (z - distance), 0, 1);
        }
        double gateway = worlds.changeAfter(distance - 10);
        if (gateway < distance + GameConfig.VIEW_DISTANCE) renderer.draw(renderer.art.gateways[worlds.worldAt(gateway)], 0, 0, (float) (gateway - distance), 0, 1);

        if (state != State.HOME && state != State.LOADING) {
            float speed = session.speed();
            for (Obstacle o : session.obstacles) drawObstacle(o, distance, speed);
            for (Coin c : session.coins) {
                float ahead = c.ahead(distance);
                renderer.draw(renderer.art.coin, c.x(session.player), c.height(session.player), ahead, (clock * 200 + ahead * 12) % 360, 1);
            }
            for (Pickup u : session.pickups) {
                float x = GameConfig.laneX(u.lane), z = (float) (u.z - distance);
                renderer.draw(renderer.art.rings[u.type.ordinal()], x, 0, z, clock * 60 % 360, 1);
                renderer.draw(renderer.art.powers[u.type.ordinal()], x, Pickup.HEIGHT + 0.1f * (float) Math.sin(clock * 4), z, clock * 120 % 360, 1.15f);
            }
            if (state != State.GAME_OVER) drawActivePowers();
        }
        runner.draw(renderer);
        effects.draw(renderer);
        drawWeather(worlds, distance);
        renderer.setFog(0.25f);
        for (int i = 0; i < 8; i++)
            renderer.draw(renderer.art.cloud, -70 + i % 4 * 46, 52 + i % 3 * 11, i < 4 ? 150 : -140, 0, 1 + i % 3 * 0.35f);
        runner.drawShadow(renderer);
    }

    private void drawObstacle(Obstacle o, double distance, float speed) {
        double front = o.frontAt(distance, speed);
        Mesh mesh = renderer.art.obstacles[o.world][o.type.ordinal()];
        float x = GameConfig.laneX(o.lane), z = (float) (front - distance);
        if (o.type == ObstacleType.ROLLER) {
            float radius = o.type.length / 2;
            renderer.drawRolling(mesh, x, radius, z + radius, (float) Math.toDegrees((front - o.z) / radius) % 360);
        } else {
            renderer.draw(mesh, x, 0, z, 0, 1);
        }
    }

    /** Power-ups in use float around the runner. */
    private void drawActivePowers() {
        float x = session.player.x(), y = session.player.y();
        Mesh[] models = renderer.art.powers;
        if (session.has(PowerUp.SHIELD)) {
            for (int i = 0; i < 3; i++) {
                double a = clock * 3 + i * Math.PI * 2 / 3;
                renderer.draw(models[PowerUp.SHIELD.ordinal()], x + (float) Math.sin(a) * 0.85f, y + 0.85f, (float) Math.cos(a) * 0.85f, (float) Math.toDegrees(a) % 360, 0.36f);
            }
        }
        if (session.has(PowerUp.MAGNET)) renderer.draw(models[PowerUp.MAGNET.ordinal()], x + 0.62f, y + 1.65f, -0.1f, clock * 150 % 360, 0.5f);
        if (session.has(PowerUp.DOUBLE_COINS)) renderer.draw(models[PowerUp.DOUBLE_COINS.ordinal()], x - 0.62f, y + 1.65f, -0.1f, clock * 150 % 360, 0.5f);
        if (session.boost() > 0.1f) renderer.drawRolling(models[PowerUp.ROCKET.ordinal()], x, y + 1, -0.52f, 35);
    }

    /** Snow, leaves or blown sand in the nearest blocks. Each block belongs to a world, so weather changes at the gateway too. */
    private void drawWeather(WorldMap worlds, double distance) {
        long near = (long) Math.floor(distance / Art.SEGMENT_LENGTH);
        boolean facingBack = cameraBlend < 0.5f;
        for (long i = near - (facingBack ? 1 : 0); i <= near + (facingBack ? 0 : 1); i++) {
            int world = worlds.worldAt(i * Art.SEGMENT_LENGTH);
            Mesh mesh = renderer.art.weather[world];
            if (mesh == null) continue;
            float fall = clock * (world == WorldMap.SNOW ? 1.8f : 0.7f) % Art.WEATHER_HEIGHT;
            float drift = (float) Math.sin(clock * 0.8f) * (world == WorldMap.DESERT ? 1.6f : 0.5f);
            for (int copy = 0; copy < 2; copy++)
                renderer.draw(mesh, drift, copy * Art.WEATHER_HEIGHT - fall, (float) (i * Art.SEGMENT_LENGTH - distance), 0, 1);
        }
    }

    private void placeCamera() {
        float t = cameraBlend * cameraBlend * (3 - 2 * cameraBlend);
        // Orbit round the runner so the swing never cuts through them.
        double angle = Math.PI * t;
        float radius = mix(5.2f, 7.4f, t), wobble = shake * 0.35f;
        float x = cameraX * 0.75f + (float) Math.sin(angle) * radius + (random.nextFloat() - 0.5f) * wobble;
        float y = mix(1.35f, 4.7f, t) + (random.nextFloat() - 0.5f) * wobble;
        float z = (float) Math.cos(angle) * radius;
        // Keep all three lanes visible on both tall and wide screens.
        float fit = (float) Math.toDegrees(2 * Math.atan(0.36 / aspect));
        float rush = Math.max(0, Math.min(1, (session.speed() - 10) / 16)) * 6;
        float fov = mix(46, Math.max(48, Math.min(78, fit)) + rush + session.boost() * 9, t);
        renderer.setCamera(x, y, z, cameraX * 0.8f * t, mix(0.82f, 1.1f, t), 5 * t, fov, aspect);
        // The sun lights Max's face at home and his back during the run.
        renderer.setSun(mix(0.3f, 0.45f, t), mix(0.6f, 0.85f, t), mix(0.8f, -0.3f, t));
    }

    private static float mix(float a, float b, float t) { return a + (b - a) * t; }
}
