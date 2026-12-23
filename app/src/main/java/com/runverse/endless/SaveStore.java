package com.runverse.endless;

import android.content.Context;
import android.content.SharedPreferences;

/** Offline progress and settings. */
final class SaveStore {
    private final SharedPreferences prefs;
    int coins, bestScore;
    double bestDistance;
    boolean sound, music, vibration;
    int startWorld;

    SaveStore(Context context) {
        prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE);
        coins = prefs.getInt("coins", 0);
        bestScore = prefs.getInt("bestScore", 0);
        bestDistance = prefs.getFloat("bestDistance", 0);
        startWorld = prefs.getInt("startWorld", 0);
        sound = prefs.getBoolean("sound", true);
        music = prefs.getBoolean("music", true);
        vibration = prefs.getBoolean("vibration", true);
    }

    /** Records a finished run and returns true for a new high score. */
    boolean addRun(int score, double distance, int collected) {
        boolean record = score > bestScore;
        coins += collected;
        bestScore = Math.max(bestScore, score);
        bestDistance = Math.max(bestDistance, distance);
        save();
        return record;
    }

    void save() {
        prefs.edit().putInt("startWorld", startWorld).putInt("coins", coins).putInt("bestScore", bestScore).putFloat("bestDistance", (float) bestDistance)
                .putBoolean("sound", sound).putBoolean("music", music).putBoolean("vibration", vibration).apply();
    }
}
