package com.runverse.endless.audio;

import static com.runverse.endless.audio.Sounds.*;

import java.util.Random;

/** One original eight-bar loop per world. Notes are MIDI numbers in eighth notes, 0 is a rest. */
final class Tunes {
    static final int COUNT = 4;
    private static final int[] BPM = {132, 124, 128, 116};
    private static final int[][] ROOTS = {{48, 43, 45, 41}, {45, 45, 43, 40}, {40, 41, 40, 38}, {48, 52, 45, 43}};
    private static final int[][][] CHORDS = {
            {{60, 64, 67}, {59, 62, 67}, {60, 64, 69}, {60, 65, 69}},
            {{57, 60, 64}, {57, 62, 65}, {55, 59, 62}, {56, 59, 64}},
            {{56, 59, 64}, {57, 60, 65}, {56, 59, 64}, {57, 62, 65}},
            {{60, 67, 72}, {59, 64, 71}, {60, 64, 69}, {59, 62, 67}}};
    private static final int[][] LEADS = {
            {76, 0, 79, 76, 0, 74, 72, 0, 74, 0, 79, 74, 0, 71, 74, 0, 72, 0, 76, 81, 0, 79, 76, 0, 77, 0, 76, 74, 0, 72, 69, 0,
                    76, 79, 84, 0, 83, 79, 76, 0, 74, 79, 83, 0, 79, 74, 71, 0, 72, 76, 81, 0, 79, 76, 72, 0, 77, 76, 74, 0, 72, 74, 76, 0},
            {69, 0, 72, 0, 76, 74, 72, 0, 69, 0, 74, 72, 0, 69, 67, 0, 67, 0, 71, 0, 74, 72, 71, 0, 68, 0, 71, 0, 76, 0, 0, 0,
                    81, 0, 79, 76, 0, 74, 72, 0, 77, 0, 76, 74, 0, 72, 69, 0, 71, 74, 79, 0, 74, 0, 71, 0, 68, 71, 76, 0, 71, 68, 64, 0},
            {76, 0, 77, 76, 0, 74, 72, 71, 72, 0, 0, 77, 0, 76, 74, 72, 71, 0, 72, 71, 0, 68, 71, 0, 69, 0, 74, 0, 72, 71, 69, 0,
                    76, 80, 83, 0, 84, 83, 80, 0, 81, 0, 84, 81, 77, 0, 76, 74, 76, 0, 80, 0, 77, 76, 74, 72, 74, 72, 71, 69, 68, 0, 64, 0},
            {84, 0, 0, 79, 0, 0, 88, 0, 83, 0, 0, 79, 0, 76, 0, 0, 81, 0, 0, 76, 0, 0, 84, 0, 83, 0, 79, 0, 74, 0, 0, 0,
                    84, 0, 86, 88, 0, 91, 0, 88, 83, 0, 88, 0, 86, 0, 83, 0, 81, 0, 84, 88, 0, 84, 81, 0, 79, 0, 83, 86, 0, 83, 79, 0}};

    private Tunes() { }

    static short[] compose(int world, int rate) {
        Random noise = new Random(3);
        int[] lead = LEADS[world];
        int stepSamples = rate * 30 / BPM[world];
        short[] out = new short[stepSamples * lead.length];
        for (int i = 0; i < out.length; i++) {
            int step = i / stepSamples, bar = step / 8 % 4;
            float t = i % stepSamples / (float) rate, hiss = noise.nextFloat() * 2 - 1;
            float mix = tone(pitch(ROOTS[world][bar]), t) * exp(-t * 7) * (step % 2 == 0 ? 0.24f : 0.13f);
            mix += sin(pitch(CHORDS[world][bar][step % 3]) * t) * exp(-t * 9) * 0.1f;
            if (lead[step] > 0) mix += voice(world, pitch(lead[step]), t);
            mix += drums(world, step, t, hiss);
            // Short ramps at both ends of each note prevent clicks.
            out[i] = pcm(mix * Math.min(1, Math.min(t * 400, (stepSamples - i % stepSamples) / 80f)));
        }
        return out;
    }

    private static float voice(int world, float hz, float t) {
        switch (world) {
            case 1: return (sin(hz * t) + 0.5f * sin(4 * hz * t) * exp(-t * 30)) * exp(-t * 11) * 0.2f; // marimba
            case 2: return (sin(hz * t + 0.004f * sin(6 * t)) + 0.5f * sin(2 * hz * t) + 0.35f * sin(3 * hz * t)) * exp(-t * 5) * 0.1f; // reed
            case 3: return (sin(hz * t) + 0.4f * sin(2.76f * hz * t) * exp(-t * 8)) * exp(-t * 3.5f) * 0.13f; // bell
            default: return tone(hz, t) * exp(-t * 8) * 0.13f;
        }
    }

    private static float drums(int world, int step, float t, float hiss) {
        float kick = sin(110 * t - 160 * t * t) * exp(-t * 22) * 0.4f;
        switch (world) {
            case 1: { // hand drums
                int beat = step % 8;
                if (beat == 0 || beat == 3 || beat == 6) return kick;
                return beat % 2 == 0 ? sin(210 * t - 200 * t * t) * exp(-t * 20) * 0.26f : hiss * exp(-t * 60) * 0.06f;
            }
            case 2: { // desert rhythm
                int beat = step % 8;
                if (beat == 0 || beat == 4) return kick;
                return beat == 1 || beat == 3 || beat == 6 ? (sin(320 * t) * 0.5f + hiss * 0.5f) * exp(-t * 34) * 0.24f : 0;
            }
            case 3: // sleigh bells
                return hiss * exp(-t * 32) * (step % 2 == 0 ? 0.09f : 0.04f) + (step % 8 == 0 ? kick * 0.7f : 0);
            default:
                return step % 4 == 0 ? kick : step % 4 == 2 ? hiss * exp(-t * 28) * 0.14f : 0;
        }
    }
}
