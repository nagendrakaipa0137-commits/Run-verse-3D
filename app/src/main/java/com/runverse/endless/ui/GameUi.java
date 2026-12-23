package com.runverse.endless.ui;

import android.content.Context;
import android.graphics.Paint;
import android.widget.FrameLayout;

/** All screens drawn over the 3D view: splash, home, in-run display, pause and game over. */
public final class GameUi extends FrameLayout {
    public interface Actions {
        void play();
        void pause();
        void resume();
        void restart();
        void home();
        void toggleSound();
        void toggleMusic();
        void toggleVibration();
        void changeWorld(int step);
    }

    private static final int INK = 0xFF25285B, BLUE = 0xFF2F6BFF, GREEN = 0xFF2EC46B, ORANGE = 0xFFFF7A1A, YELLOW = 0xFFFFC928,
            WHITE = 0xFFFFFFFF, GREY = 0xFF8790AE, ROW = 0xFFEAF1FF, DIM = 0xA61A1F59;

    private final Context context;
    private final Actions actions;
    private final Stage splash, home, hud, pause, over;
    private final GameButton[] settings = new GameButton[6];
    private Label best, worldName, score, distance, multiplier, message, title, finalScore, finalDistance, finalCoins, finalBest;
    private PowerBar powers;
    private CoinBadge homeCoins, runCoins;

    public GameUi(Context context, Actions actions) {
        super(context);
        this.context = context;
        this.actions = actions;
        splash = screen(0xFF3BA7F5);
        home = screen(0);
        hud = screen(0);
        pause = screen(DIM);
        over = screen(DIM);
        buildSplash();
        buildHome();
        buildHud();
        buildPause();
        buildOver();
        show(splash);
    }

    private Stage screen(int backdrop) {
        Stage s = new Stage(context, false);
        s.setBackgroundColor(backdrop);
        // Overlays block touches so swipes cannot reach the game behind them.
        if (backdrop != 0) s.setClickable(true);
        addView(s, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        return s;
    }

    /** Keeps controls clear of notches and system bars. */
    public void setSafeArea(int left, int top, int right, int bottom) {
        for (Stage s : new Stage[] {splash, home, hud, pause, over}) s.setPadding(left, top, right, bottom);
    }

    private Label label(String text, float ratio, int color) { return new Label(context, text, ratio, color); }
    private GameButton button(String text, float ratio, int color, Runnable action) { return new GameButton(context, text, ratio, color, action); }

    private void logo(Stage s, float anchorY, float y) {
        s.put(label("RUNVERSE", 0.86f, WHITE).outlined(), 0.5f, anchorY, 0, y, 980, 190);
        s.put(label("3D", 0.72f, WHITE).on(ORANGE), 0.5f, anchorY, 0, y - 130, 200, 96).setRotation(-3);
    }

    private void buildSplash() {
        logo(splash, 0.5f, 160);
        splash.put(label("The Endless Adventure", 0.7f, WHITE), 0.5f, 0.5f, 0, -80, 860, 80);
        splash.put(label("Run Forever. Beat Your Record. Explore New Worlds!", 0.62f, WHITE), 0.5f, 0.5f, 0, -160, 1000, 60);
        splash.put(label("Loading…", 0.7f, WHITE), 0.5f, 0, 0, 200, 500, 60);
    }

    private void buildHome() {
        logo(home, 1, -270);
        homeCoins = home.put(new CoinBadge(context), 1, 1, -170, -80, 280, 92);
        best = home.put(label("", 0.42f, WHITE).on(0xCC262A5C), 0.5f, 1, 0, -500, 640, 84);
        worldName = home.put(label("", 0.44f, WHITE).on(0xCC262A5C), 0.5f, 0, 0, 610, 540, 110);
        home.put(button("<", 0.6f, ORANGE, () -> actions.changeWorld(-1)), 0.5f, 0, -350, 610, 124, 124).setContentDescription("Previous world");
        home.put(button(">", 0.6f, ORANGE, () -> actions.changeWorld(1)), 0.5f, 0, 350, 610, 124, 124).setContentDescription("Next world");
        home.put(button("PLAY", 0.58f, GREEN, actions::play), 0.5f, 0, 0, 430, 640, 190);
        addSettings(home, 0, 0, 220);
    }

    private void buildHud() {
        score = hud.put(label("0", 0.85f, WHITE).outlined(), 0.5f, 1, 0, -100, 460, 130);
        distance = hud.put(label("0 m", 0.75f, WHITE).outlined(), 0.5f, 1, 0, -190, 400, 62);
        multiplier = hud.put(label("x1", 0.75f, YELLOW).outlined(), 0.5f, 1, 0, -250, 200, 62);
        runCoins = hud.put(new CoinBadge(context), 0, 1, 170, -95, 280, 92);
        hud.put(button("", 1, BLUE, actions::pause), 1, 1, -100, -100, 124, 124);
        powers = hud.put(new PowerBar(context), 0, 1, 92, -490, 124, 670);
        message = hud.put(label("", 0.62f, WHITE).outlined(), 0.5f, 0.66f, 0, 0, 1000, 210);
    }

    private void buildPause() {
        Stage card = card(pause, 860, 1040);
        card.put(label("PAUSED", 0.8f, INK), 0.5f, 0.5f, 0, 410, 700, 120);
        card.put(button("RESUME", 0.48f, GREEN, actions::resume), 0.5f, 0.5f, 0, 235, 640, 160);
        card.put(button("RESTART", 0.48f, ORANGE, actions::restart), 0.5f, 0.5f, 0, 45, 640, 160);
        card.put(button("HOME", 0.48f, BLUE, actions::home), 0.5f, 0.5f, 0, -145, 640, 160);
        addSettings(card, 3, 0.5f, -370);
    }

    private void buildOver() {
        Stage card = card(over, 880, 1240);
        title = card.put(label("", 0.8f, INK), 0.5f, 0.5f, 0, 520, 780, 110);
        card.put(label("SCORE", 0.8f, GREY), 0.5f, 0.5f, 0, 425, 400, 50);
        finalScore = card.put(label("", 0.85f, ORANGE), 0.5f, 0.5f, 0, 315, 780, 160);
        finalDistance = row(card, 160, "Distance");
        finalCoins = row(card, 45, "Coins collected");
        finalBest = row(card, -70, "Highest score");
        card.put(button("PLAY AGAIN", 0.44f, GREEN, actions::restart), 0.5f, 0.5f, 0, -270, 680, 180);
        card.put(button("HOME", 0.46f, BLUE, actions::home), 0.5f, 0.5f, 0, -475, 680, 150);
    }

    private Stage card(Stage parent, float w, float h) {
        parent.put(label("", 1, WHITE).on(WHITE), 0.5f, 0.5f, 0, 0, w, h);
        return parent.put(new Stage(context, true), 0.5f, 0.5f, 0, 0, w, h);
    }

    private Label row(Stage card, float y, String name) {
        card.put(label("", 1, INK).on(ROW), 0.5f, 0.5f, 0, y, 760, 100);
        card.put(label(name, 0.6f, INK).align(Paint.Align.LEFT), 0.5f, 0.5f, -150, y, 420, 72);
        return card.put(label("", 0.64f, INK).align(Paint.Align.RIGHT), 0.5f, 0.5f, 200, y, 330, 72);
    }

    private void addSettings(Stage s, int offset, float anchorY, float y) {
        Runnable[] toggles = {actions::toggleSound, actions::toggleMusic, actions::toggleVibration};
        for (int i = 0; i < 3; i++) settings[offset + i] = s.put(button(" ", 0.6f, BLUE, toggles[i]), 0.5f, anchorY, (i - 1) * 262, y, 242, 130);
    }

    // ---------------------------------------------------------------- called by the activity

    public void showHome() { show(home); }
    public void showRun() { show(hud); }
    public void showPause() { show(pause); }
    public void showOver() { show(over); }

    private void show(Stage wanted) {
        for (Stage s : new Stage[] {splash, home, hud, pause, over}) {
            // The score stays visible behind the pause card.
            boolean visible = s == wanted || (s == hud && wanted == pause);
            if (visible && s == wanted && s.getVisibility() != VISIBLE && s != hud) {
                s.setAlpha(0);
                s.animate().alpha(1).setDuration(170);
            }
            s.setVisibility(visible ? VISIBLE : GONE);
        }
        if (wanted != hud) message("", 0);
    }

    public void setProgress(int coins, int bestScore, double bestDistance) {
        homeCoins.setCoins(coins);
        best.setText(bestScore > 0 ? String.format("BEST  %,d   •   %,d m", bestScore, (int) bestDistance) : "Swipe to move, jump and slide");
    }

    public void setWorld(String name) { worldName.setText(name); }

    public void setSettings(boolean sound, boolean music, boolean vibration) {
        String[] names = {"SOUND", "MUSIC", "VIBRATE"};
        boolean[] on = {sound, music, vibration};
        for (int i = 0; i < settings.length; i++) {
            settings[i].setText(names[i % 3] + "\n" + (on[i % 3] ? "ON" : "OFF"));
            settings[i].setFace(on[i % 3] ? BLUE : GREY);
        }
    }

    public void setHud(int points, int metres, int coins, int scoreMultiplier) {
        score.setText(String.format("%,d", points));
        distance.setText(String.format("%,d m", metres));
        multiplier.setText("x" + scoreMultiplier);
        runCoins.setCoins(coins);
    }

    public void setPowers(float[] remaining) { powers.set(remaining); }

    public void setResults(int points, double metres, int coins, int bestScore, boolean record) {
        title.setText(record ? "NEW RECORD!" : "GAME OVER");
        title.setColor(record ? GREEN : INK);
        finalScore.setText(String.format("%,d", points));
        finalDistance.setText(String.format("%,d m", (int) metres));
        finalCoins.setText(String.format("%,d", coins));
        finalBest.setText(String.format("%,d", bestScore));
    }

    private final Runnable clearMessage = () -> message.setText("");

    public void message(String text, long millis) {
        removeCallbacks(clearMessage);
        message.animate().cancel();
        message.setText(text);
        if (text.isEmpty()) return;
        message.setScaleX(0.7f);
        message.setScaleY(0.7f);
        message.animate().scaleX(1).scaleY(1).setDuration(180);
        postDelayed(clearMessage, millis);
    }
}
