package com.runverse.endless.render;

import android.annotation.SuppressLint;
import android.content.Context;
import android.opengl.EGL14;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLDisplay;

/** The 3D surface. Turns swipes into game actions. */
public final class GameView extends GLSurfaceView {
    private static final float SWIPE_DP = 24;
    public final GameEngine engine;
    private final float threshold;
    private float startX, startY;
    private boolean tracking;

    public GameView(Context context, GameEngine.Listener listener) {
        super(context);
        engine = new GameEngine(listener);
        threshold = SWIPE_DP * getResources().getDisplayMetrics().density;
        setEGLContextClientVersion(2);
        setEGLConfigChooser(GameView::chooseConfig);
        setPreserveEGLContextOnPause(true);
        setRenderer(engine);
    }

    /** One action per swipe, fired as soon as the finger has moved far enough. */
    @SuppressLint("ClickableViewAccessibility")
    @Override public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                startX = e.getX();
                startY = e.getY();
                tracking = true;
                break;
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                float dx = e.getX() - startX, dy = e.getY() - startY;
                if (tracking && Math.hypot(dx, dy) >= threshold) {
                    tracking = false;
                    if (Math.abs(dx) > Math.abs(dy)) engine.input(dx > 0 ? GameEngine.RIGHT : GameEngine.LEFT);
                    else engine.input(dy > 0 ? GameEngine.DOWN : GameEngine.UP);
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                tracking = false;
                break;
        }
        return true;
    }

    /** Prefers smooth edges (4x antialiasing) and falls back to simpler surfaces on older phones. */
    private static EGLConfig chooseConfig(EGL10 egl, EGLDisplay display) {
        int[][] options = {{8, 24, 4}, {8, 16, 4}, {8, 24, 0}, {8, 16, 0}, {5, 16, 0}};
        for (int[] o : options) {
            int[] spec = {EGL10.EGL_RED_SIZE, o[0], EGL10.EGL_GREEN_SIZE, o[0], EGL10.EGL_BLUE_SIZE, o[0], EGL10.EGL_DEPTH_SIZE, o[1],
                    EGL10.EGL_SAMPLE_BUFFERS, o[2] > 0 ? 1 : 0, EGL10.EGL_SAMPLES, o[2],
                    EGL10.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT, EGL10.EGL_NONE};
            EGLConfig[] found = new EGLConfig[1];
            int[] count = new int[1];
            if (egl.eglChooseConfig(display, spec, found, 1, count) && count[0] > 0) return found[0];
        }
        throw new IllegalStateException("This phone does not support OpenGL ES 2.0");
    }
}
