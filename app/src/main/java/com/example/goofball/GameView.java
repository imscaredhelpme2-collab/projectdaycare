package com.example.goofball;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Random;
import static com.example.goofball.Gfx.*;

/**
 * Everything is rendered into a tiny 180px-wide bitmap and scaled up with no
 * filtering for the chunky 90s look. Glitches are applied while blitting.
 */
public class GameView extends View {
    interface Host { void askName(); void dismissName(); }

    static final int VW = 180;
    static final int TITLE = 0, NAME = 1, STORY = 2, FIGHT = 3, CUT = 4, BED = 5, SHATTER = 6, END = 7, SLEEP = 8;
    /** fully watched glitch cutscenes needed to break the bedtime screen */
    static final int NEEDED = 6;
    static final int GOOF = 0xFFFFA81E, PINK = 0xFFFFB6CE, LIL = 0xFF7846AA;
    static final float R = 11f;

    // ---------------------------------------------------------------- the script
    static final int TX = 0, FI = 1, CU = 2, EN = 3;

    static final class Beat {
        final int type, a, bg;
        final String s;
        Beat(int type, int a, int bg, String s) { this.type = type; this.a = a; this.bg = bg; this.s = s; }
    }

    static Beat tx(String s, int bg) { return new Beat(TX, 0, bg, s); }
    static Beat fi(int n, int bg, String s) { return new Beat(FI, n, bg, s); }
    static Beat cu(int id) { return new Beat(CU, id, 0, ""); }

    static final Beat[] S = {
            tx("Meet GOOFBALL! He is a ball. A very bouncy ball.", 0),
            tx("He lives in Cheese Town, where the clouds taste like lemonade.", 0),
            fi(1, 0, "A LIL BALL blocks the road to breakfast! Shake to bounce Goofball into it!"),
            tx("Goofball slipped on a banana peel and landed in a bathtub. SPLASH!", 1),
            tx("Everybody clapped. Nobody knows why.", 1),
            fi(2, 1, "Two LIL BALLS want his rubber duck!"),
            tx("A light pink ball rolls up. \"Hi Goofball! I'm {N}!\"", 1),       // PINK_BEAT = 6
            tx("Goofball and {N} became best friends. That is how it works.", 1),
            cu(0),
            tx("Goofball bounced to the Pickle Factory. Nothing weird happened. At all.", 2),
            fi(2, 2, "LIL BALLS are guarding the pickles!"),
            tx("Goofball found a tiny silver key under a couch. He shrugged.", 2),
            cu(1),
            tx("Goofball tried to order a pizza and accidentally ordered a pirate ship.", 3),
            fi(3, 3, "Three LIL BALL pirates want their ship back!"),
            cu(8),
            tx("The pirate ship was full of friendly crabs. They sang. Badly.", 3),
            cu(2),
            tx("{N} taught Goofball to moonwalk. It was mostly falling.", 3),
            fi(3, 3, "The LIL BALLS challenge you to a dance-off!"),
            cu(3),
            tx("In space, nobody can hear you boing. Goofball boinged anyway.", 4),
            cu(9),
            fi(4, 4, "LIL BALLS float in from the Moon!"),
            tx("The Moon was made of cheese. Goofball felt right at home.", 4),
            cu(4),
            tx("Goofball heard a lullaby made entirely of static.", 4),
            cu(10),
            fi(4, 5, "Sleepy LIL BALLS block the library!"),
            tx("A silver key glinted in the dust. Goofball put it in his pocket. Again.", 5),
            cu(5),
            tx("Goofball tried to take a nap. The nap tried to take Goofball.", 5),
            cu(11),
            fi(5, 5, "...The LIL BALLS look sad this time."),
            cu(6),
            tx("Something was wrong with the world. It kept turning into other worlds.", 6),
            cu(12),
            tx("Goofball decided not to think about it.", 6),
            cu(7),
            fi(99, 6, "THE BIG LIL BALL! It wants Goofball to stop looking."),
            new Beat(EN, 0, 6, "")
    };
    static final int PINK_BEAT = 6;

    static final int[][] BG = {
            {rgb(140, 200, 255), rgb(255, 214, 80)},   // 0 Cheese Town
            {rgb(170, 230, 240), rgb(110, 180, 205)},  // 1 bathroom
            {rgb(170, 200, 130), rgb(80, 140, 60)},    // 2 pickle factory
            {rgb(90, 160, 230), rgb(60, 100, 170)},    // 3 the pirate ship
            {rgb(15, 15, 50), rgb(90, 90, 110)},       // 4 space
            {rgb(70, 50, 90), rgb(40, 30, 60)},        // 5 dusty library
            {rgb(40, 14, 52), rgb(70, 24, 84)}         // 6 glitch
    };

    static final String[] END_LINES = {
            "The glitches stopped. The world went quiet, like a game holding its breath.",
            "Goofball's game was never finished. It was shelved in 1997, one level short.",
            "Every cutscene was a piece of some other forgotten game, left lying around.",
            "And {N} walked through every one of them, looking for Goofball.",
            "The meadow? That was them, long ago. Goofball as Mira, {N} as Otto. Two matching keys.",
            "\"Found you,\" said {N}. \"Took you long enough,\" said Goofball.",
            "Shake the phone one last time to save the game."
    };

    static final class Lil { float cx, cy, ax, ay, w, ph, t, x, y, r, cd, flash; int hp, max; }
    static final class Part { float x, y, vx, vy, life; int col; }

    // ---------------------------------------------------------------- state
    final Host host;
    final Sfx sfx = new Sfx();
    final SharedPreferences sp;
    final Random rnd = new Random();
    final Paint blit = new Paint(), tint = new Paint();
    final Rect src = new Rect(), dst = new Rect();
    Bitmap bmp;
    Canvas vc;
    int VH = 320;

    int state = TITLE, prev = TITLE, beat, cuts, cracks, endIdx, cutId, cutOrd, bg;
    boolean broken, finished, shatterShown, shatSfx, pinkOn;
    String name = "", line = "";
    float stT, time, reveal, doneT, cutT, clearT, staticT, spike, gBase, gPeak, gEff, offT, bedChk, dtLast, snoreT;
    float gx, gy, gvx, gvy, px, py;
    final int[] offs = new int[24];
    final boolean[] pk = new boolean[24];
    final ArrayList<Lil> lils = new ArrayList<>();
    final ArrayList<Part> parts = new ArrayList<>();
    long lastNs = System.nanoTime(), lastTap;
    final Runnable resetRun = new Runnable() { @Override public void run() { if (state == SLEEP) resetStory(); } };

    public GameView(Context ctx, Host host) {
        super(ctx);
        this.host = host;
        sp = ctx.getSharedPreferences("goofball", Context.MODE_PRIVATE);
        name = sp.getString("name", "");
        beat = sp.getInt("beat", 0);
        cuts = sp.getInt("cuts", 0);
        cracks = sp.getInt("cracks", 0);
        broken = sp.getBoolean("broken", false);
        finished = sp.getBoolean("finished", false);
        blit.setFilterBitmap(false);
        blit.setAntiAlias(false);
        state = finished ? SLEEP : TITLE;
        gx = VW / 2f; gy = 120;
    }

    // ---------------------------------------------------------------- lifecycle
    void onHostResume() {
        sfx.start();
        lastNs = System.nanoTime();
        invalidate();
    }

    void onHostPause() {
        sfx.stop();
        save();
    }

    void save() {
        sp.edit().putString("name", name).putInt("beat", beat).putInt("cuts", cuts)
                .putInt("cracks", cracks).putBoolean("broken", broken).putBoolean("finished", finished).apply();
    }

    void resetStory() {
        beat = 0; cuts = 0; finished = false; endIdx = 0; pinkOn = false;
        save();
        state = TITLE; stT = 0;
        sfx.chime();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        if (w <= 0 || h <= 0) return;
        VH = Math.max(260, Math.round(VW * (float) h / w));
        bmp = Bitmap.createBitmap(VW, VH, Bitmap.Config.ARGB_8888);
        vc = new Canvas(bmp);
        gx = VW / 2f; gy = VH * 0.5f;
    }

    // ---------------------------------------------------------------- input
    void nameEntered(String s) {
        if (state != NAME) return;
        name = s;
        beat = 0; cuts = 0;
        save();
        sfx.chime();
        startBeat();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int a = e.getActionMasked();
        if (a == MotionEvent.ACTION_DOWN) {
            long now = System.currentTimeMillis();
            if (state == CUT && now - lastTap < 350) { skipCut(); lastTap = 0; } else lastTap = now;
            if (state == SLEEP) postDelayed(resetRun, 3500);   // hidden: hold 3.5s on the sleep screen = new game
        } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
            removeCallbacks(resetRun);
        }
        return true;
    }

    void onShake(float ix, float iy, float s) {
        switch (state) {
            case TITLE:
                kick(ix, iy);
                if (stT > 0.6f) {
                    if (name.isEmpty()) { state = NAME; stT = 0; host.askName(); }
                    else startBeat();
                }
                break;
            case STORY:
                kick(ix, iy);
                revealStep(s);
                break;
            case FIGHT:
                kick(ix, iy);
                break;
            case END:
                kick(ix * 0.4f, iy * 0.4f);
                revealStep(s);
                break;
            case BED: case SLEEP:
                sfx.snore();
                snoreT = 1.3f;
                break;
            default:
                break;
        }
    }

    void kick(float ix, float iy) {
        gvx += ix * 14f;
        gvy += iy * 14f - 130f;
        sfx.boing();
    }

    void revealStep(float s) {
        if (reveal < 1f) {
            reveal = Math.min(1f, reveal + 0.15f + s * 0.6f);
            if (reveal >= 1f) doneT = stT;
            sfx.blip();
        } else if (stT - doneT > 0.6f) {
            if (state == STORY) nextBeat();
            else if (state == END) {
                if (endIdx < END_LINES.length - 1) {
                    endIdx++;
                    line = fmt(END_LINES[endIdx]);
                    reveal = 0;
                } else {
                    finished = true;
                    save();
                    sfx.chime();
                    state = SLEEP; stT = 0;
                }
            }
        }
    }

    String fmt(String s) { return s.replace("{N}", name); }

    // ---------------------------------------------------------------- flow
    int ordinalOf(int idx) {
        int n = 0;
        for (int i = 0; i < idx; i++) if (S[i].type == CU) n++;
        return n;
    }

    void nextBeat() {
        beat++;
        save();
        startBeat();
    }

    void startBeat() {
        if (beat >= S.length) beat = S.length - 1;
        Beat b = S[beat];
        stT = 0; reveal = 0; doneT = 0; clearT = 0;
        pinkOn = beat >= PINK_BEAT;
        if (pinkOn && beat != PINK_BEAT && px <= 0) { px = gx - 26; py = VH * 0.8f - 9; }
        parts.clear();
        switch (b.type) {
            case TX:
                state = STORY; line = fmt(b.s); bg = b.bg;
                sfx.setStyle(0);
                if (beat == PINK_BEAT) { px = VW + 20; py = VH * 0.8f - 9; }
                break;
            case FI:
                state = FIGHT; line = b.s; bg = b.bg;
                spawn(b.a);
                sfx.setStyle(0);
                break;
            case CU:
                state = CUT; cutId = b.a; cutT = 0;
                cutOrd = ordinalOf(beat);
                cuts = Math.max(cuts, cutOrd + 1);
                sfx.setStyle(Cutscenes.STYLE[cutId]);
                staticT = 0.4f;
                break;
            default:
                state = END; endIdx = 0; line = fmt(END_LINES[0]); bg = 6;
                sfx.setStyle(14);
                break;
        }
    }

    void spawn(int n) {
        lils.clear();
        if (n == 99) {
            Lil l = new Lil();
            l.cx = VW / 2f; l.cy = VH * 0.3f; l.ax = 40; l.ay = 10; l.w = 1.2f; l.r = 24; l.hp = l.max = 10;
            lils.add(l);
            return;
        }
        for (int i = 0; i < n; i++) {
            Lil l = new Lil();
            l.cx = 30 + rnd.nextInt(VW - 60);
            l.cy = 50 + rnd.nextInt((int) (VH * 0.35f));
            l.ax = 18 + rnd.nextInt(14); l.ay = 8 + rnd.nextInt(8);
            l.w = 0.8f + rnd.nextFloat(); l.ph = rnd.nextFloat() * 6f;
            l.r = 10; l.hp = l.max = 3;
            lils.add(l);
        }
    }

    void skipCut() {
        if (!broken) cracks = Math.max(0, cracks - 1);   // skipping heals the crack
        sfx.blip();
        endCut();
    }

    void endCut() {
        beat++;
        save();
        startBeat();
        staticT = 0.4f;
    }

    void finishCut() {
        if (!broken) {
            cracks = Math.min(NEEDED, cracks + 1);
            if (cracks >= NEEDED) broken = true;
        }
        sfx.crack();
        endCut();
    }

    boolean hasProgress() { return !name.isEmpty() && beat > 0; }

    // ---------------------------------------------------------------- bedtime
    void checkBed() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean night = h >= 22 || h < 6;
        if (!night) {
            shatterShown = false;
            if (state == BED) wake();
            return;
        }
        if (state == BED || state == SHATTER) return;
        if (state == NAME) host.dismissName();
        if (!broken) {
            prev = state; state = BED; stT = 0;
        } else if (!shatterShown) {
            shatterShown = true; prev = state; state = SHATTER; stT = 0; shatSfx = false;
        }
    }

    void wake() {
        int p = prev;
        stT = 0;
        if (p == TITLE || p == NAME) { state = TITLE; return; }
        if (p == SLEEP) { state = SLEEP; stT = 2; return; }
        if (p == END) { state = END; return; }
        startBeat();
    }

    // ---------------------------------------------------------------- update
    void update(float dt) {
        dtLast = dt;
        time += dt;
        stT += dt;
        if (snoreT > 0) snoreT -= dt;
        if (staticT > 0) staticT -= dt;
        bedChk -= dt;
        if (bedChk <= 0) { bedChk = 0.5f; checkBed(); }

        switch (state) {
            case TITLE: case NAME:
                stepBall(dt);
                break;
            case STORY:
                stepBall(dt); stepPink(dt);
                break;
            case FIGHT:
                stepBall(dt); stepPink(dt); stepLils(dt);
                break;
            case CUT:
                cutT += dt;
                if (cutT >= Cutscenes.DUR[cutId]) finishCut();
                break;
            case END:
                stepBall(dt);
                break;
            case SHATTER:
                if (stT > 1.6f && !shatSfx) { shatSfx = true; sfx.shatter(); }
                if (stT > 4.2f && stT < 4.3f) sfx.whisper();
                if (stT > 9.5f) wake();
                break;
            default:
                break;
        }

        for (int i = parts.size() - 1; i >= 0; i--) {
            Part q = parts.get(i);
            q.life -= dt; q.vy += 300 * dt; q.x += q.vx * dt; q.y += q.vy * dt;
            if (q.life <= 0) parts.remove(i);
        }

        // glitch intensity
        gBase = 0;
        if (state == CUT) { gPeak = Math.min(1f, 0.02f + 0.085f * cutOrd); gBase = gPeak * 0.1f; }
        else if (state == STORY || state == FIGHT) gPeak = Math.min(0.5f, cuts * 0.035f);
        else if (state == END) { gPeak = 0.5f * (1f - endIdx / 6f); gBase = gPeak * 0.3f; }
        else gPeak = 0;
        if (spike > 0) spike -= dt;
        else if (gPeak > 0 && rnd.nextFloat() < dt * (0.25f + gPeak)) spike = 0.12f + 0.25f * gPeak;
        gEff = gBase + (spike > 0 ? 0.25f + 0.6f * gPeak : 0f);
        if (state == CUT && cutId == 12 && cutT > 295f) gEff = 1f;
        sfx.setGlitch(gEff);
        sfx.setVolume(state == BED || state == SLEEP ? 0.35f : 1f);
        if (state == BED) sfx.setStyle(11);
        else if (state == SLEEP || state == SHATTER) sfx.setStyle(15);
        else if (state == TITLE || state == NAME) sfx.setStyle(0);
    }

    void stepBall(float dt) {
        gvy += 430 * dt;
        gvx *= (1f - 0.25f * dt);
        float sp2 = (float) Math.hypot(gvx, gvy);
        if (sp2 > 520) { gvx *= 520 / sp2; gvy *= 520 / sp2; }
        gx += gvx * dt; gy += gvy * dt;
        float fl = VH * 0.8f - R;
        if (gx < R) { gx = R; if (Math.abs(gvx) > 90) sfx.blip(); gvx = -gvx * 0.9f; }
        if (gx > VW - R) { gx = VW - R; if (Math.abs(gvx) > 90) sfx.blip(); gvx = -gvx * 0.9f; }
        if (gy < R + 14) { gy = R + 14; gvy = -gvy * 0.8f; }
        if (gy > fl) {
            gy = fl;
            if (gvy > 80) { gvy = -gvy * 0.82f; if (gvy < -100) sfx.blip(); } else gvy = 0;
            gvx *= (1f - 4f * dt);
        }
    }

    void stepPink(float dt) {
        if (!pinkOn) return;
        float tx2 = gx > VW / 2f ? gx - 28 : gx + 28;
        tx2 = Math.max(10, Math.min(VW - 10, tx2));
        px += (tx2 - px) * Math.min(1f, 2.5f * dt);
        float pf = VH * 0.8f - 9;
        pvyStep(dt, pf);
    }

    float pvy;
    void pvyStep(float dt, float pf) {
        pvy += 430 * dt;
        py += pvy * dt;
        if (py > pf) { py = pf; pvy = 0; if (rnd.nextFloat() < dt * 1.2f) pvy = -200; }
    }

    void burst(float x, float y, int n, int col) {
        for (int i = 0; i < n; i++) {
            Part q = new Part();
            q.x = x; q.y = y; q.col = col;
            double a = rnd.nextDouble() * Math.PI * 2;
            float sp2 = 40 + rnd.nextFloat() * 120;
            q.vx = (float) Math.cos(a) * sp2; q.vy = (float) Math.sin(a) * sp2 - 40; q.life = 0.5f + rnd.nextFloat() * 0.5f;
            parts.add(q);
        }
    }

    void stepLils(float dt) {
        for (int i = lils.size() - 1; i >= 0; i--) {
            Lil l = lils.get(i);
            l.t += dt; l.cd -= dt; l.flash -= dt;
            l.x = l.cx + sin(l.t * l.w + l.ph) * l.ax;
            l.y = l.cy + cos(l.t * l.w * 0.8f + l.ph) * l.ay;
            float dx = gx - l.x, dy = gy - l.y, d = (float) Math.hypot(dx, dy);
            if (d < R + l.r && d > 0.01f) {
                float nx = dx / d, ny = dy / d, sp2 = (float) Math.hypot(gvx, gvy);
                if (sp2 > 110 && l.cd <= 0) {
                    l.hp--; l.cd = 0.4f; l.flash = 0.2f;
                    sfx.hit();
                    burst((gx + l.x) / 2f, (gy + l.y) / 2f, 6, 0xFFFFE04A);
                    float dot = gvx * nx + gvy * ny;
                    if (dot < 0) { gvx -= 1.8f * dot * nx; gvy -= 1.8f * dot * ny; }
                    if (l.hp <= 0) {
                        sfx.pop();
                        burst(l.x, l.y, l.r > 15 ? 40 : 16, LIL);
                        lils.remove(i);
                        continue;
                    }
                }
                gx = l.x + nx * (R + l.r + 0.5f);
                gy = l.y + ny * (R + l.r + 0.5f);
            }
        }
        if (lils.isEmpty()) {
            clearT += dt;
            if (clearT > 1f) nextBeat();
        }
    }

    // ---------------------------------------------------------------- drawing
    @Override
    protected void onDraw(Canvas canvas) {
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - lastNs) / 1e9f);
        lastNs = now;
        if (vc == null) return;
        update(dt);
        render(vc);
        blitOut(canvas);
        postInvalidateOnAnimation();
    }

    void blitOut(Canvas canvas) {
        int W = getWidth(), Hh = getHeight();
        canvas.drawColor(0xFF000000);
        float sx = W / (float) VW, sy = Hh / (float) VH;
        if (gEff < 0.02f) {
            dst.set(0, 0, W, Hh);
            canvas.drawBitmap(bmp, null, dst, blit);
            return;
        }
        offT -= dtLast;
        int n = offs.length;
        if (offT <= 0) {
            offT = 0.07f;
            int amp = (int) (4 + gEff * 26);
            for (int i = 0; i < n; i++) {
                boolean hit = rnd.nextFloat() < Math.min(0.9f, gEff * 0.45f);
                offs[i] = hit ? rnd.nextInt(2 * amp + 1) - amp : 0;
                pk[i] = hit && rnd.nextFloat() < 0.5f;
            }
        }
        for (int i = 0; i < n; i++) {
            int y0 = i * VH / n, y1 = (i + 1) * VH / n;
            src.set(0, y0, VW, y1);
            int o = Math.round(offs[i] * sx);
            dst.set(o, Math.round(y0 * sy), W + o, Math.round(y1 * sy));
            canvas.drawBitmap(bmp, src, dst, blit);
            if (pk[i]) {
                tint.setColor(argb(70, 255, 150, 190));
                canvas.drawRect(0, dst.top, W, dst.bottom, tint);
            }
        }
        tint.setColor(argb((int) (Math.min(1f, gEff) * 40), 255, 170, 200));
        canvas.drawRect(0, 0, W, Hh, tint);
    }

    void render(Canvas c) {
        c.drawColor(0xFF000000);
        switch (state) {
            case TITLE: case NAME: rTitle(c); break;
            case STORY:
                rBg(c, bg); rChars(c); textBox(c, line, reveal);
                if (reveal < 1f && stT > 2.5f && ((int) (time * 3)) % 2 == 0) {
                    text(c, "~ SHAKE ~", VW / 2f + 1, 17, 8, 0xFF000000, 1);
                    text(c, "~ SHAKE ~", VW / 2f, 16, 8, 0xFFFFFFFF, 1);
                }
                break;
            case FIGHT: rBg(c, bg); rLils(c); rChars(c); rFightHud(c); break;
            case CUT:
                Cutscenes.draw(c, cutId, cutT, VW, VH, name);
                if (cutT < 9f) text(c, "double-tap = skip", VW / 2f, VH - 2, 5, 0x77FFFFFF, 1);
                break;
            case BED: rBed(c, cracks); break;
            case SHATTER: rShatter(c); break;
            case END: rEnd(c); break;
            default: rSleep(c); break;
        }
        for (Part q : parts) rect(c, q.x, q.y, 2, 2, q.col);
        if (staticT > 0) {
            for (int i = 0; i < 120; i++)
                rect(c, rnd.nextInt(VW), rnd.nextInt(VH), 2 + rnd.nextInt(20), 1 + rnd.nextInt(2), rnd.nextBoolean() ? 0xFFFFFFFF : 0xFF303030);
        }
    }

    void rBg(Canvas c, int i) {
        int[] b = BG[i];
        float g0 = VH * 0.8f;
        rect(c, 0, 0, VW, g0, b[0]);
        rect(c, 0, g0, VW, VH - g0, b[1]);
        rect(c, 0, g0, VW, 2, 0x33000000);
        if (i == 4 || i == 6) {
            for (int k = 0; k < 40; k++)
                rect(c, (k * 43) % VW, (k * 31) % (int) g0, 1, 1, sin(time * 2 + k) > 0 ? 0xFFFFFFFF : 0xFF7080B0);
        } else {
            for (int k = 0; k < 4; k++) {
                float x = ((k * 57 + time * (5 + k * 2)) % (VW + 50)) - 25, y = 24 + k * 26;
                circ(c, x, y, 9, 0xCCFFFFFF);
                circ(c, x + 10, y + 3, 7, 0xCCFFFFFF);
                circ(c, x - 9, y + 3, 6, 0xCCFFFFFF);
            }
        }
        if (i == 2) for (int k = 0; k < 6; k++) rect(c, k * 32 + 10, g0 - 14, 8, 14, rgb(60, 130, 40));
        if (i == 1) for (int k = 0; k < 8; k++) ring(c, (k * 29) % VW, g0 - ((time * 14 + k * 23) % g0), 3 + k % 3, 1, 0x88FFFFFF);
        if (i == 3) for (int k = 0; k < 10; k++) rect(c, k * 20 + ((time * 10) % 20), g0 + 8 + (k % 3) * 8, 10, 1, 0x66FFFFFF);
    }

    void rChars(Canvas c) {
        float look = Math.max(-1f, Math.min(1f, gvx / 200f));
        if (pinkOn) ball(c, px, py, 9, PINK, 0, look * 0.5f);
        float sp2 = (float) Math.hypot(gvx, gvy);
        ball(c, gx, gy, R, GOOF, sp2 > 260 ? 3 : 0, look);
    }

    void rLils(Canvas c) {
        for (Lil l : lils) {
            float look = Math.max(-1f, Math.min(1f, (gx - l.x) / 60f));
            int col = l.flash > 0 ? 0xFFFFFFFF : lerpCol(LIL, 0xFFFF5050, 0.5f * (1f - l.hp / (float) l.max));
            ball(c, l.x, l.y, l.r, col, 1, look);
            rect(c, l.x - l.r, l.y - l.r - 5, l.r * 2, 2, 0xFF301030);
            rect(c, l.x - l.r, l.y - l.r - 5, l.r * 2 * l.hp / l.max, 2, 0xFFFF6090);
        }
    }

    void rFightHud(Canvas c) {
        text(c, "LIL BALLS: " + lils.size(), 6, 12, 7, 0xFFFFFFFF, 0);
        if (stT < 4.5f) {
            rect(c, 4, 18, VW - 8, 34, 0xDD1A1030);
            wrap(c, line, 8, 29, 7, 0xFFFFFFFF, 33, -1);
        }
    }

    void textBox(Canvas c, String s, float rv) {
        float y = VH - 62;
        rect(c, 5, y, VW - 10, 56, 0xE61A1030);
        rect(c, 5, y, VW - 10, 1, 0xFFFFD84A);
        rect(c, 5, y + 55, VW - 10, 1, 0xFFFFD84A);
        wrap(c, s, 10, y + 12, 8, 0xFFFFFFFF, 31, (int) (rv * s.length()));
        if (rv >= 1f && ((int) (time * 2)) % 2 == 0) poly(c, 0xFFFFD84A, VW - 16, y + 44, VW - 8, y + 44, VW - 12, y + 50);
    }

    void rTitle(Canvas c) {
        rBg(c, 0);
        String[] ls = {"GOOFBALL'S", "BOUNCING", "ADVENTURES!"};
        int[] cs = {0xFFFFE04A, 0xFFFF7A3C, 0xFF3AB8FF};
        float[] sz = {16, 20, 14.5f};
        float[] yy = {34, 58, 80};
        for (int i = 0; i < 3; i++) {
            float cw = sz[i] * 0.6f;
            for (int j = 0; j < ls[i].length(); j++) {
                float x = VW / 2f + (j - (ls[i].length() - 1) / 2f) * cw;
                float y = yy[i] + sin(time * 4 + j * 0.6f + i) * 3;
                String ch = String.valueOf(ls[i].charAt(j));
                text(c, ch, x + 1, y + 1, sz[i], 0xFF000000, 1);
                text(c, ch, x, y, sz[i], cs[i], 1);
            }
        }
        ball(c, gx, gy, R, GOOF, 0, 0);
        if (((int) (time * 2)) % 2 == 0) {
            String s = hasProgress() ? "SHAKE TO CONTINUE!" : "SHAKE TO START!";
            text(c, s, VW / 2f + 1, VH * 0.72f + 1, 9, 0xFF000000, 1);
            text(c, s, VW / 2f, VH * 0.72f, 9, 0xFFFFFFFF, 1);
        }
        text(c, "(c) 1997 BOUNCE-O-SOFT", VW / 2f, VH - 6, 6, 0xFFFFFFFF, 1);
    }

    void stars(Canvas c) {
        for (int k = 0; k < 40; k++)
            rect(c, (k * 43) % VW, (k * 31) % (int) (VH * 0.7f), 1, 1, sin(time * 2 + k) > 0 ? 0xFFFFFFFF : 0xFF5060A0);
    }

    void crackAt(Canvas c, int i) {
        Random r = new Random(i * 131 + 7);
        float x = VW * 0.5f, y = VH * 0.4f;
        float a = (float) (i * Math.PI * 2 / NEEDED + r.nextFloat() * 0.5f);
        for (int s = 0; s < 9; s++) {
            float a2 = a + (r.nextFloat() - 0.5f) * 0.7f, l = 12 + r.nextFloat() * 14;
            float nx = x + cos(a2) * l, ny = y + sin(a2) * l;
            line(c, x, y, nx, ny, 1, 0xDDFFFFFF);
            line(c, x + 1, y + 1, nx + 1, ny + 1, 1, 0x66000000);
            x = nx; y = ny;
            if (x < 0 || x > VW || y < 0 || y > VH) break;
        }
    }

    void rBed(Canvas c, int cn) {
        rect(c, 0, 0, VW, VH, rgb(12, 14, 44));
        stars(c);
        circ(c, VW - 34, 34, 13, rgb(240, 236, 200));
        circ(c, VW - 29, 30, 12, rgb(12, 14, 44));
        Calendar cal = Calendar.getInstance();
        text(c, String.format("%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)), 12, 26, 10, 0xFF8090C0, 0);
        float cx = VW / 2f, cy = VH * 0.55f + sin(time * 1.5f) * 2;
        poly(c, 0xFFD03040, cx - 15, cy - 14, cx + 15, cy - 16, cx + 30, cy - 6);
        ball(c, cx, cy, 24, GOOF, 2, 0);
        for (int k = 0; k < 3; k++) {
            float f = (time * 0.5f + k / 3f) % 1f;
            text(c, "z", cx + 22 + f * 20, cy - 18 - f * 34, 8 + k * 2, argb((int) (255 * (1 - f)), 200, 210, 255), 0);
        }
        text(c, "IT'S BEDTIME", VW / 2f, VH * 0.18f + 30, 12, 0xFFFFE04A, 1);
        text(c, "AND EVEN BOUNCING BALLS", VW / 2f, VH * 0.18f + 44, 7, 0xFFFFFFFF, 1);
        text(c, "MUST SLEEP!", VW / 2f, VH * 0.18f + 54, 7, 0xFFFFFFFF, 1);
        text(c, "COME BACK AT 6:00 AM", VW / 2f, VH * 0.86f, 7, 0xFF8090C0, 1);
        for (int i = 0; i < cn; i++) crackAt(c, i);
        if (snoreT > 0) text(c, "zzz...", VW / 2f, VH * 0.72f, 11, argb((int) (255 * clamp(snoreT)), 200, 210, 255), 1);
    }

    void rShatter(Canvas c) {
        if (stT < 2.2f) {
            rBed(c, NEEDED);
            if (stT > 1.6f && ((int) (stT * 20)) % 2 == 0) rect(c, 0, 0, VW, VH, 0x55FFFFFF);
            return;
        }
        float f = stT - 2.2f;
        rect(c, 0, 0, VW, VH, rgb(10, 10, 30));
        stars(c);
        ball(c, VW / 2f, VH * 0.45f, 28, GOOF, 3, 0);
        Random r = new Random(5);
        for (int i = 0; i < 26; i++) {
            float sx = r.nextFloat() * VW, sy = r.nextFloat() * VH * 0.8f, sz = 8 + r.nextFloat() * 14;
            float fy = sy + f * f * 90 * (0.6f + r.nextFloat());
            int al = (int) (Math.max(0f, 1f - f / 2.2f) * 170);
            if (al > 0) poly(c, argb(al, 170, 210, 255), sx, fy, sx + sz, fy + sz * 0.4f, sx + sz * 0.3f, fy + sz);
        }
        if (stT > 4.2f) {
            String s = "...you weren't supposed to see those.";
            wrap(c, s, 14, VH * 0.75f, 8, 0xFFFFD8E8, 25, (int) ((stT - 4.2f) * 14));
        }
    }

    void rEnd(Canvas c) {
        rBg(c, 6);
        float fl = VH * 0.8f, bob = Math.abs(sin(time * 2)) * 5;
        ball(c, VW / 2f - 16, fl - R - bob, R, GOOF, endIdx >= 5 ? 0 : 3, 0.5f);
        ball(c, VW / 2f + 16, fl - 9 - bob * 0.8f, 9, PINK, 0, -0.5f);
        if (endIdx == 4 || endIdx == 5) {
            Cutscenes.key(c, VW / 2f - 8, VH * 0.4f + sin(time * 2) * 2);
            Cutscenes.key(c, VW / 2f + 8, VH * 0.4f + sin(time * 2) * 2);
        }
        if (endIdx >= 5) for (int k = 0; k < 4; k++)
            heart(c, VW / 2f + sin(time + k * 2) * 30, VH * 0.5f - ((time * 12 + k * 20) % 60), 4, 0xFFFF7090);
        textBox(c, line, reveal);
        if (endIdx == END_LINES.length - 1 && reveal >= 1f && ((int) (time * 3)) % 2 == 0) {
            text(c, "~ SHAKE ~", VW / 2f, 24, 11, 0xFFFFFFFF, 1);
        }
    }

    void rSleep(Canvas c) {
        rect(c, 0, 0, VW, VH, rgb(8, 10, 32));
        stars(c);
        rect(c, 0, VH * 0.72f, VW, VH, rgb(16, 18, 50));
        float y = VH * 0.72f - 11;
        ball(c, VW / 2f - 13, y, 11, GOOF, 2, 0);
        ball(c, VW / 2f + 13, y + 2, 9, PINK, 2, 0);
        for (int k = 0; k < 3; k++) {
            float f = (time * 0.4f + k / 3f) % 1f;
            text(c, "z", VW / 2f + 8 + f * 18, y - 16 - f * 34, 8 + k * 2, argb((int) (255 * (1 - f)), 200, 210, 255), 0);
        }
        text(c, "GAME SAVED.", VW / 2f, VH * 0.3f, 10, 0xFFFFE04A, 1);
        text(c, "Goodnight, " + name + ".", VW / 2f, VH * 0.3f + 16, 8, 0xFFFFFFFF, 1);
        if (snoreT > 0) text(c, "zzz...", VW / 2f, VH * 0.55f, 11, argb((int) (255 * clamp(snoreT)), 200, 210, 255), 1);
        if (stT < 1.2f) rect(c, 0, 0, VW, VH, argb((int) (255 * (1 - stT / 1.2f)), 255, 255, 255));
    }
}
