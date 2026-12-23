package com.runverse.endless;

import android.app.Activity;
import android.content.Context;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.window.OnBackInvokedDispatcher;
import com.runverse.endless.audio.Sounds;
import com.runverse.endless.game.GameSession;
import com.runverse.endless.game.PowerUp;
import com.runverse.endless.render.GameEngine;
import com.runverse.endless.render.GameEngine.State;
import com.runverse.endless.render.GameView;
import com.runverse.endless.ui.GameUi;

/** Connects the 3D game, the screens, sound and saved progress. */
public final class MainActivity extends Activity implements GameEngine.Listener, GameUi.Actions {
    private static final String[] WORLD_NAMES = {"WONDER CITY", "MYSTERY JUNGLE", "GOLDEN DESERT", "FROZEN MOUNTAIN"};
    /** In PowerUp order. */
    private static final String[] POWER_NAMES = {"COIN MAGNET!", "SHIELD!", "ROCKET!", "DOUBLE COINS!", "SUPER JUMP!"};

    private final Handler main = new Handler(Looper.getMainLooper());
    private GameView game;
    private GameUi ui;
    private Sounds sounds;
    private SaveStore save;
    private State state = State.LOADING;
    private boolean newRecord;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        save = new SaveStore(this);
        sounds = new Sounds(this);
        sounds.setEnabled(save.sound, save.music);
        game = new GameView(this, this);
        if (BuildConfig.DEBUG) game.engine.autopilot = getIntent().getBooleanExtra("autopilot", false);
        if (BuildConfig.DEBUG) game.engine.startPower = getIntent().getIntExtra("power", -1);
        ui = new GameUi(this, this);
        game.engine.input(GameEngine.START_WORLD + save.startWorld);
        FrameLayout root = new FrameLayout(this);
        root.addView(game);
        root.addView(ui);
        setContentView(root);
        useFullScreen(root);
        refresh();
        if (Build.VERSION.SDK_INT >= 33)
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::back);
    }

    @Override protected void onResume() {
        super.onResume();
        game.onResume();
        sounds.setForeground(true);
    }

    @Override protected void onPause() {
        // Calls, notifications and app switching pause the run instead of ending it.
        game.engine.input(GameEngine.PAUSE);
        sounds.setForeground(false);
        game.onPause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        main.removeCallbacksAndMessages(null);
        sounds.release();
        super.onDestroy();
    }

    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() { back(); }

    private void back() {
        switch (state) {
            case RUNNING:
            case COUNTDOWN: pause(); break;
            case PAUSED: resume(); break;
            case GAME_OVER: home(); break;
            case HOME:
            case LOADING: finish(); break;
            default: break;
        }
    }

    // ---------------------------------------------------------------- buttons

    @Override public void play() { press(GameEngine.PLAY); }
    @Override public void pause() { press(GameEngine.PAUSE); }
    @Override public void resume() { press(GameEngine.RESUME); }
    @Override public void restart() { press(GameEngine.RESTART); }
    @Override public void home() { press(GameEngine.HOME); }
    @Override public void toggleSound() { save.sound = !save.sound; settingsChanged(); }
    @Override public void toggleMusic() { save.music = !save.music; settingsChanged(); }
    @Override public void toggleVibration() { save.vibration = !save.vibration; settingsChanged(); vibrate(40); }

    @Override public void changeWorld(int step) {
        save.startWorld = Math.floorMod(save.startWorld + step, WORLD_NAMES.length);
        save.save();
        refresh();
        press(GameEngine.START_WORLD + save.startWorld);
    }

    private void press(int action) { sounds.play(Sounds.CLICK); game.engine.input(action); }

    private void settingsChanged() {
        save.save();
        sounds.setEnabled(save.sound, save.music);
        sounds.play(Sounds.CLICK);
        refresh();
    }

    private void refresh() {
        ui.setProgress(save.coins, save.bestScore, save.bestDistance);
        ui.setWorld(WORLD_NAMES[save.startWorld]);
        ui.setSettings(save.sound, save.music, save.vibration);
    }

    // ---------------------------------------------------------------- game events, from the GL thread

    @Override public void onState(State next) {
        main.post(() -> {
            State previous = state;
            state = next;
            boolean awake = next == State.RUNNING || next == State.COUNTDOWN || next == State.CRASHING;
            if (awake) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            switch (next) {
                case HOME:
                    refresh();
                    ui.showHome();
                    break;
                case RUNNING:
                    ui.showRun();
                    ui.message(previous == State.COUNTDOWN ? "GO!" : "RUN!", 800);
                    break;
                case COUNTDOWN:
                    ui.showRun();
                    break;
                case PAUSED:
                    ui.showPause();
                    break;
                case GAME_OVER:
                    ui.showOver();
                    if (newRecord) sounds.play(Sounds.RECORD);
                    break;
                default:
                    break;
            }
        });
    }

    @Override public void onHud(int score, int metres, int coins, int multiplier) {
        main.post(() -> ui.setHud(score, metres, coins, multiplier));
    }

    @Override public void onCountdown(int number) {
        if (number <= 0) return;
        sounds.play(Sounds.CLICK);
        main.post(() -> ui.message(String.valueOf(number), 600));
    }

    @Override public void onEvents(int events, float speed) {
        int[] flags = {GameSession.COIN, GameSession.JUMPED, GameSession.SLID, GameSession.MOVED, GameSession.BUMPED, GameSession.CRASHED, GameSession.SMASHED};
        int[] effects = {Sounds.COIN, Sounds.JUMP, Sounds.SLIDE, Sounds.MOVE, Sounds.BUMP, Sounds.CRASH, Sounds.SMASH};
        for (int i = 0; i < flags.length; i++) if ((events & flags[i]) != 0) sounds.play(effects[i]);
        sounds.setSpeed(speed);
        if ((events & GameSession.SHIELD_BROKEN) != 0) main.post(() -> { vibrate(80); ui.message("SHIELD SAVED YOU!", 1000); });
        if ((events & GameSession.BUMPED) != 0) main.post(() -> { vibrate(60); ui.message("CAREFUL!", 800); });
    }

    @Override public void onWorld(int world, boolean announce) {
        sounds.setWorld(world);
        if (announce) main.post(() -> ui.message(WORLD_NAMES[world], 1600));
    }

    @Override public void onPowers(float[] remaining) { main.post(() -> ui.setPowers(remaining)); }

    @Override public void onPowerUp(PowerUp type) {
        sounds.play(type == PowerUp.ROCKET ? Sounds.ROCKET : Sounds.POWER_UP);
        main.post(() -> ui.message(POWER_NAMES[type.ordinal()], 900));
    }

    @Override public void onCrash(int score, double distance, int coins) {
        main.post(() -> {
            vibrate(180);
            // Saved now rather than on the results screen, in case the app is closed during the fall.
            newRecord = save.addRun(score, distance, coins);
            ui.setResults(score, distance, coins, save.bestScore, newRecord);
        });
    }

    // ---------------------------------------------------------------- device

    @SuppressWarnings("deprecation")
    private void vibrate(long millis) {
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (!save.vibration || vibrator == null || !vibrator.hasVibrator()) return;
        if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE));
        else vibrator.vibrate(millis);
    }

    @SuppressWarnings("deprecation")
    private void useFullScreen(View root) {
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams p = getWindow().getAttributes();
            p.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= 30 ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(p);
        }
        hideBars();
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                Insets i = insets.getInsets(WindowInsets.Type.displayCutout() | WindowInsets.Type.systemBars());
                ui.setSafeArea(i.left, i.top, i.right, i.bottom);
            } else if (Build.VERSION.SDK_INT >= 28 && insets.getDisplayCutout() != null) {
                DisplayCutout c = insets.getDisplayCutout();
                ui.setSafeArea(c.getSafeInsetLeft(), c.getSafeInsetTop(), c.getSafeInsetRight(), c.getSafeInsetBottom());
            }
            return insets;
        });
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) hideBars();
        else game.engine.input(GameEngine.PAUSE);
    }

    @SuppressWarnings("deprecation")
    private void hideBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getDecorView().getWindowInsetsController();
            if (c == null) return;
            c.hide(WindowInsets.Type.systemBars());
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }
}
