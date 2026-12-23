package com.runverse.endless.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Random;

/** Original sound effects and music, synthesised at startup so no audio files are needed. */
public final class Sounds {
    public static final int COIN = 0, JUMP = 1, SLIDE = 2, MOVE = 3, BUMP = 4, CRASH = 5, CLICK = 6, RECORD = 7, POWER_UP = 8, SMASH = 9, ROCKET = 10;

    private static final int RATE = 22050;
    private static final float[] LENGTHS = {0.22f, 0.24f, 0.35f, 0.1f, 0.2f, 0.6f, 0.07f, 0.9f, 0.45f, 0.4f, 0.9f};
    private static final float MUSIC_VOLUME = 0.5f;

    private final int[] ids = new int[LENGTHS.length];
    private final SoundPool pool;
    private final Random noise = new Random(7);
    private final AudioTrack[] music = new AudioTrack[Tunes.COUNT];
    private final float[] volume = new float[Tunes.COUNT];
    private final Handler fader = new Handler(Looper.getMainLooper());
    private int world;
    private boolean soundOn, musicOn, foreground, released;
    private long lastCoin;
    private int coinStreak, musicRate = RATE;

    public Sounds(Context context) {
        pool = new SoundPool.Builder().setMaxStreams(6).setAudioAttributes(attributes(AudioAttributes.CONTENT_TYPE_SONIFICATION)).build();
        File folder = context.getApplicationContext().getCacheDir();
        new Thread(() -> prepare(folder), "Sounds").start();
    }

    private void prepare(File folder) {
        try {
            for (int i = 0; i < ids.length; i++) {
                short[] samples = new short[(int) (LENGTHS[i] * RATE)];
                for (int s = 0; s < samples.length; s++) samples[s] = pcm(effect(i, s / (float) RATE));
                File file = new File(folder, "effect" + i + ".wav");
                writeWav(file, samples);
                synchronized (this) {
                    if (released) return;
                    ids[i] = pool.load(file.getPath(), 1);
                }
            }
            for (int i = 0; i < Tunes.COUNT; i++) {
                short[] tune = Tunes.compose(i, RATE);
                AudioTrack track = new AudioTrack.Builder()
                        .setAudioAttributes(attributes(AudioAttributes.CONTENT_TYPE_MUSIC))
                        .setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE).setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                        .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(tune.length * 2).build();
                track.write(tune, 0, tune.length);
                track.setLoopPoints(0, tune.length, -1);
                track.setVolume(0);
                synchronized (this) {
                    if (released) { track.release(); return; }
                    music[i] = track;
                    refreshMusic();
                }
            }
        } catch (IOException | RuntimeException e) {
            // The game is fully playable without sound.
            Log.w("Runverse", "Sound is unavailable", e);
        }
    }

    public synchronized void setEnabled(boolean sound, boolean musicEnabled) { soundOn = sound; musicOn = musicEnabled; refreshMusic(); }
    public synchronized void setForeground(boolean value) { foreground = value; refreshMusic(); }

    /** The music speeds up slightly with the run. */
    public synchronized void setSpeed(float speed) {
        int rate = Math.round(RATE * (1 + 0.18f * Math.max(0, Math.min(1, (speed - 10) / 16))));
        if (Math.abs(rate - musicRate) < 40) return;
        musicRate = rate;
        for (AudioTrack track : music) if (track != null) track.setPlaybackRate(rate);
    }

    /** Fades from the current tune to the one for this world. */
    public synchronized void setWorld(int next) { world = next; refreshMusic(); }

    private void refreshMusic() {
        fader.removeCallbacksAndMessages(null);
        if (!released) fader.post(this::fade);
    }

    private synchronized void fade() {
        boolean on = musicOn && foreground && !released, changing = false;
        for (int i = 0; i < music.length; i++) {
            AudioTrack track = music[i];
            if (track == null) continue;
            float target = i == world ? MUSIC_VOLUME : 0;
            if (volume[i] != target) {
                volume[i] = target > volume[i] ? Math.min(target, volume[i] + 0.02f) : Math.max(target, volume[i] - 0.02f);
                track.setVolume(volume[i]);
                changing = true;
            }
            boolean playing = track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING;
            if (on && volume[i] > 0 && !playing) { track.play(); track.setPlaybackRate(musicRate); }
            else if (playing && (!on || volume[i] == 0)) track.pause();
        }
        if (on && changing) fader.postDelayed(this::fade, 50);
    }

    public synchronized void play(int sound) {
        if (!soundOn || released || ids[sound] == 0) return;
        float rate = 1;
        if (sound == COIN) {
            // Coins picked up in a row climb in pitch.
            long now = SystemClock.uptimeMillis();
            coinStreak = now - lastCoin < 500 ? Math.min(coinStreak + 1, 8) : 0;
            lastCoin = now;
            rate += coinStreak * 0.045f;
        }
        pool.play(ids[sound], 1, 1, sound == CRASH || sound == RECORD ? 2 : 1, 0, rate);
    }

    public synchronized void release() {
        released = true;
        pool.release();
        fader.removeCallbacksAndMessages(null);
        for (int i = 0; i < music.length; i++) {
            if (music[i] != null) music[i].release();
            music[i] = null;
        }
    }

    private static AudioAttributes attributes(int content) {
        return new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(content).build();
    }

    // ---------------------------------------------------------------- synthesis

    private float effect(int sound, float t) {
        float length = LENGTHS[sound];
        switch (sound) {
            case COIN: return tone(t < 0.06f ? 988 : 1319, t) * exp(-t * 14) * fade(t, length) * 0.35f;
            case JUMP: return sin(320 * t + 900 * t * t) * fade(t, length) * 0.35f;
            case SLIDE: return noise() * fade(t, length) * 0.16f;
            case MOVE: return noise() * fade(t, length) * 0.1f;
            case BUMP: return sin(110 * t) * exp(-t * 18) * 0.8f;
            case CRASH: return (noise() * 0.4f + sin(150 * t - 90 * t * t) * 0.6f) * exp(-t * 7) * 0.8f;
            case CLICK: return tone(700, t) * fade(t, length) * 0.3f;
            case POWER_UP: return tone(pitch(new int[] {67, 72, 76, 79, 84}[Math.min(4, (int) (t / 0.055f))]), t) * exp(-Math.max(0, t - 0.22f) * 10) * fade(t, length) * 0.32f;
            case SMASH: return (noise() * 0.5f + sin(120 * t - 100 * t * t) * 0.5f) * exp(-t * 11) * 0.65f;
            case ROCKET: return (noise() * 0.35f + sin(90 * t + 160 * t * t) * 0.3f) * Math.min(1, t * 8) * fade(t, length) * 0.6f;
            default: return tone(pitch(new int[] {72, 76, 79, 84}[Math.min(3, (int) (t / 0.13f))]), t) * exp(-Math.max(0, t - 0.39f) * 6) * fade(t, length) * 0.3f;
        }
    }

    private static void writeWav(File file, short[] samples) throws IOException {
        int bytes = samples.length * 2;
        ByteBuffer b = ByteBuffer.allocate(44 + bytes).order(ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes()).putInt(36 + bytes).put("WAVEfmt ".getBytes()).putInt(16).putShort((short) 1).putShort((short) 1)
                .putInt(RATE).putInt(RATE * 2).putShort((short) 2).putShort((short) 16).put("data".getBytes()).putInt(bytes);
        for (short s : samples) b.putShort(s);
        try (FileOutputStream out = new FileOutputStream(file)) { out.write(b.array()); }
    }

    static short pcm(float v) { return (short) (Math.max(-1, Math.min(1, v)) * 32767); }
    static float sin(float cycles) { return (float) Math.sin(2 * Math.PI * cycles); }
    static float exp(float v) { return (float) Math.exp(v); }
    static float tone(float hz, float t) { return sin(hz * t) + 0.3f * sin(2 * hz * t) + 0.12f * sin(3 * hz * t); }
    static float pitch(int midi) { return 440 * (float) Math.pow(2, (midi - 69) / 12.0); }
    private static float fade(float t, float length) { return Math.min(1, t * 80) * (1 - t / length); }
    private float noise() { return noise.nextFloat() * 2 - 1; }
}
