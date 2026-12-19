package com.example.goofball;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import java.util.ArrayList;
import java.util.Random;

/**
 * All sound is synthesized live: a tiny step sequencer plus one-shot effects.
 * The "glitch" value bit-crushes, wobbles the pitch and stutters the music.
 */
final class Sfx implements Runnable {
    static final int SR = 22050;
    private static final int CHUNK = 1024;

    private static final int[][] SCALES = {
            {0, 2, 4, 5, 7, 9, 11},   // major
            {0, 2, 3, 5, 7, 8, 10},   // minor
            {0, 2, 4, 7, 9},          // pentatonic
            {0, 2, 3, 5, 7, 9, 10}    // dorian
    };

    // root midi, scale, step ms, wave (0 square 1 tri 2 sine 3 saw), drums, seed
    private static final int[][] ST = {
            {60, 0, 150, 0, 1, 11},  // 0 Goofball theme
            {57, 1, 330, 2, 0, 12},  // 1 meadow
            {65, 2, 200, 1, 0, 13},  // 2 dating sim
            {62, 3, 110, 0, 1, 14},  // 3 rhythm
            {55, 0, 170, 0, 1, 15},  // 4 rpg
            {60, 2, 260, 1, 0, 16},  // 5 sandbox
            {52, 1, 240, 3, 1, 17},  // 6 detective
            {67, 2, 130, 1, 0, 18},  // 7 puzzle
            {64, 0, 100, 0, 1, 19},  // 8 retro reboot
            {60, 0, 140, 1, 0, 20},  // 9 grocery
            {62, 2, 180, 2, 0, 21},  // 10 birthday
            {50, 1, 400, 2, 0, 22},  // 11 dream / bedtime
            {60, 0, 150, 0, 1, 11},  // 12 spare
            {57, 3, 150, 3, 0, 23},  // 13 programming ad
            {58, 1, 300, 2, 0, 24},  // 14 finale
            {0, 0, 1000, 0, 0, 0}    // 15 silence
    };

    private static final class Voice {
        float f0, f1, dur, t, vol, ph;
        int wave;
        boolean noise;
    }

    private final ArrayList<Voice> voices = new ArrayList<>();
    private final Random rnd = new Random();
    private Thread th;
    private volatile boolean run;
    private volatile int style = 0;
    private volatile float glitch = 0f, vol = 1f;

    private int curStyle = -1, step, stepPos;
    private final int[] mel = new int[32], bass = new int[8];
    private float lp, bp, fm, fb, wob;

    // ---- public api ----
    void start() {
        if (run) return;
        run = true;
        th = new Thread(this, "goofball-audio");
        th.start();
    }

    void stop() {
        run = false;
        try { if (th != null) th.join(600); } catch (InterruptedException ignored) { }
        th = null;
    }

    void setStyle(int s) { style = s; }
    void setGlitch(float g) { glitch = g; }
    void setVolume(float v) { vol = v; }

    void boing() { add(220, 520, 0.2f, 2, false, 0.45f, 0); }
    void blip() { add(900, 1100, 0.04f, 0, false, 0.18f, 0); }
    void hit() { add(200, 80, 0.12f, 0, false, 0.5f, 0); add(0, 0, 0.05f, 0, true, 0.4f, 0); }
    void pop() { add(0, 0, 0.14f, 0, true, 0.7f, 0); add(800, 200, 0.14f, 0, false, 0.3f, 0); }
    void crack() { add(0, 0, 0.09f, 0, true, 0.9f, 0); add(2200, 300, 0.1f, 0, false, 0.25f, 0); }
    void shatter() { add(0, 0, 0.9f, 0, true, 0.8f, 0); add(3000, 200, 0.5f, 0, false, 0.25f, 0); }
    void snore() { add(120, 70, 0.7f, 2, false, 0.35f, 0); }
    void whisper() { add(0, 0, 1.2f, 0, true, 0.10f, 0); }
    void chime() {
        add(880, 880, 0.18f, 2, false, 0.4f, 0);
        add(1109, 1109, 0.18f, 2, false, 0.4f, 0.12f);
        add(1319, 1319, 0.45f, 2, false, 0.4f, 0.24f);
    }

    private void add(float f0, float f1, float dur, int wave, boolean noise, float v, float delay) {
        Voice x = new Voice();
        x.f0 = f0; x.f1 = f1; x.dur = dur; x.wave = wave; x.noise = noise; x.vol = v; x.t = -delay;
        synchronized (voices) {
            if (voices.size() < 24) voices.add(x);
        }
    }

    // ---- audio thread ----
    @Override
    public void run() {
        int min = AudioTrack.getMinBufferSize(SR, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        AudioTrack track = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SR)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(Math.max(min, CHUNK * 4))
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build();
        track.play();
        short[] chunk = new short[CHUNK], prev = new short[CHUNK];
        int stutter = 0;
        while (run) {
            int s = style;
            if (s != curStyle) build(s);
            float g = glitch;
            if (stutter > 0) {
                System.arraycopy(prev, 0, chunk, 0, CHUNK);
                stutter--;
            } else {
                for (int i = 0; i < CHUNK; i++) chunk[i] = (short) (sample(g) * 30000f);
                System.arraycopy(chunk, 0, prev, 0, CHUNK);
                if (g > 0.05f && rnd.nextFloat() < g * 0.07f) stutter = 1 + rnd.nextInt(3);
            }
            track.write(chunk, 0, CHUNK);
        }
        try { track.stop(); } catch (IllegalStateException ignored) { }
        track.release();
    }

    private void build(int s) {
        curStyle = s;
        step = 0;
        stepPos = 0;
        int[] c = ST[s];
        if (c[0] == 0) return;
        Random r = new Random(c[5]);
        int[] sc = SCALES[c[1]];
        int len = sc.length, deg = 0;
        for (int i = 0; i < 32; i++) {
            if (i % 4 == 0) deg = (i % 8 == 0) ? 0 : r.nextInt(3);
            else deg += r.nextInt(5) - 2;
            deg = Math.max(0, Math.min(len * 2 - 1, deg));
            boolean rest = (i % 4 != 0) && r.nextFloat() < 0.2f;
            mel[i] = rest ? 0 : c[0] + 12 * (deg / len) + sc[deg % len];
        }
        for (int i = 0; i < 8; i++) bass[i] = c[0] - 12 + (i % 2 == 0 ? 0 : 7);
    }

    private static float freq(int midi) {
        return 440f * (float) Math.pow(2.0, (midi - 69) / 12.0);
    }

    private static float wave(int w, float ph) {
        switch (w) {
            case 0: return ph < 0.5f ? 1f : -1f;
            case 1: return ph < 0.5f ? 4f * ph - 1f : 3f - 4f * ph;
            case 2: return (float) Math.sin(ph * 6.2831853);
            default: return 2f * ph - 1f;
        }
    }

    private float sample(float g) {
        float out = 0f;
        int[] cfg = ST[curStyle];
        if (cfg[0] > 0) {
            int stepLen = SR * cfg[2] / 1000;
            if (stepPos == 0) {
                int n = mel[step % 32], b = bass[(step / 4) % 8];
                fm = n > 0 ? freq(n) : 0f;
                fb = b > 0 ? freq(b) : 0f;
            }
            wob += 1f / SR;
            float pm = 1f - g * 0.3f * (0.5f + 0.5f * (float) Math.sin(wob * 2.3f));
            float env = 1f - 0.7f * stepPos / stepLen;
            if (fm > 0) {
                lp += fm * pm / SR; lp -= (int) lp;
                out += wave(cfg[3], lp) * 0.16f * env;
            }
            if (fb > 0) {
                bp += fb * pm / SR; bp -= (int) bp;
                out += wave(1, bp) * 0.14f;
            }
            if (cfg[4] == 1 && step % 2 == 0 && stepPos < SR / 40) {
                out += (rnd.nextFloat() * 2f - 1f) * 0.10f * (1f - stepPos * 40f / SR);
            }
            if (++stepPos >= stepLen) { stepPos = 0; step++; }
        }
        synchronized (voices) {
            for (int i = voices.size() - 1; i >= 0; i--) {
                Voice v = voices.get(i);
                v.t += 1f / SR;
                if (v.t < 0) continue;
                float k = v.t / v.dur;
                if (k >= 1f) { voices.remove(i); continue; }
                float x;
                if (v.noise) {
                    x = (rnd.nextFloat() * 2f - 1f) * (1f - k) * (1f - k);
                } else {
                    float f = v.f0 + (v.f1 - v.f0) * k;
                    v.ph += f / SR; v.ph -= (int) v.ph;
                    x = wave(v.wave, v.ph) * (1f - k);
                }
                out += x * v.vol;
            }
        }
        out *= vol;
        if (g > 0.05f) {
            float q = Math.max(6f, 64f * (1f - g * 0.9f));
            out = Math.round(out * q) / q;
        }
        return Math.max(-1f, Math.min(1f, out));
    }
}
