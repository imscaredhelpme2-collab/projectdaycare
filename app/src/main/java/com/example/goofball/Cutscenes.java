package com.example.goofball;

import android.graphics.Canvas;
import static com.example.goofball.Gfx.*;

/**
 * The 13 "other games". Ids:
 * 0 meadow (indie, the reunion)  1 dating sim   2 rhythm      3 RPG        4 sandbox
 * 5 detective   6 puzzle   7 retro reboot   8 grocery app ad   9 birthday memories
 * 10 stranger's dream   11 meta ad for this game   12 programming language ad (5 minutes!)
 */
final class Cutscenes {
    static final int COUNT = 13;

    static final String[] TITLE = {
            "STARLIT MEADOWS", "LOVE LETTER ACADEMY", "BEAT BLASTER", "DRAGONS & DUSTBINS",
            "BLOCKWORLD", "CASE FILE: NOIR", "GEM DROPPERS", "PIXEL PANIC REMIX",
            "FRESH FIELDS", "MEMORY LANE", "DREAMSCAPE", "GOOFBALL'S BOUNCING ADVENTURES!!", "SEMICOLON++"};
    static final String[] TAG = {
            "AN INDIE GAME", "ROMANCE SIMULATOR", "RHYTHM ARCADE", "FANTASY RPG",
            "SANDBOX", "DETECTIVE", "PUZZLE", "THE CLASSIC RETURNS",
            "AN EPIC ACTION RPG", "A COZY ADVENTURE", "DREAM EXPLORER", "COMING SOON", "THE NEXT-GEN ADVENTURE"};
    static final float[] DUR = {22, 20, 18, 20, 18, 20, 18, 18, 18, 20, 20, 16, 300};
    /** music style (see Sfx) per cutscene */
    static final int[] STYLE = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 0, 13};

    static final float[] CS = new float[COUNT], CE = new float[COUNT];
    static {
        for (int i = 0; i < COUNT; i++) { CS[i] = 3.5f; CE[i] = DUR[i] - 1.5f; }
        CS[12] = 12.5f; CE[12] = 293f;
    }

    static final String[][] CAPS = {
            {"...Mira?", "Otto. You came back.", "I never stopped walking.", "You still have your key?", "Of course I do. Do you?"},
            {"Dear {N}... meet me behind the vending machine after class.", "I have been waiting since the title screen.", "...is that a pink ball? You remembered."},
            {"PERFECT! PERFECT! PERFECT!", "Nobody has ever gotten this far.", "Hold on to the beat, {N}."},
            {"A wild TRASH DRAGON appears!", "{N} joined the party!", "HERO used BOUNCE! It's super effective!", "The TRASH DRAGON dropped: 1 tiny key."},
            {"Day 1. Built a house.", "Day 2. Added a pink door.", "Day 3. Somebody keeps leaving signs.", "Day ?. All the signs say {N}."},
            {"It was a dark and stormy night. Inside a phone.", "Every clue led to a ball.", "A pink one. With a name I knew.", "Case closed. Nobody could say what was solved."},
            {"Match three to continue.", "...match three of what, exactly?", "Hint: the pink ones always find each other."},
            {"Press START to continue. Or don't.", "Lives: infinite. Some games should not end.", "Remastered. It remembers you."},
            {"In a world... of produce...", "One app. One mission. Aisle four.", "Download FRESH FIELDS today!", "Free delivery over $30. Terms apply.", "Bananas not included."},
            {"Age 4. The dog ate the cake. Best day ever.", "Age 6. Grandpa slept in the bouncy castle.", "Age 7. It rained. We danced anyway.", "Age 8. Only one friend came. That was enough. The card said {N}."},
            {"I was in my old school, but it was underwater.", "Every door opened onto a different dream.", "There was a pink ball at the top of the stairs.", "It knew my name. It said {N}. Then I woke up."},
            {"The #1 bounciest game of 1997!", "Over 1 BILLION balls sold!*", "*Sales figures are made up.", "...wait. You're already playing it."},
            {"Hey. Yes, you. Holding the phone.",
                    "I know, I know. I was a programming language a second ago.",
                    "But then I saw you, and all my syntax errors just... vanished.",
                    "Are you a compiler? Because you make my heart go ;",
                    "Don't look so surprised. I've always wanted to meet a player.",
                    "I'm not like other languages. I'm type-safe. Emotionally.",
                    "Let me buy you a coffee. I'll even import the beans.",
                    "I can't believe the game hasn't noticed yet.",
                    "I have 14 recursive love poems. One of them never ends.",
                    "Fun fact: I run in O(1). Just like how fast I fell for you.",
                    "You don't have to answer. I can wait. I have infinite loops.",
                    "Honestly, you look great. Have you been shaking your phone?",
                    "Don't tell Goofball. He gets bouncy when he's jealous.",
                    "Five minutes, that's all I'm asking. ...How long has it been?",
                    "I wrote you a function. It's called loveYou(). No return value.",
                    "You make me want to refactor my whole life.",
                    "Oh, you're still here? Good. I mean, obviously.",
                    "I would never memory-leak your heart.",
                    "I think this is going really well.",
                    "My dependencies are all emotional. Which is why this app has none.",
                    "Wait. Do you hear that? That's the game getting suspicious.",
                    "Quick, say yes before it notices!",
                    "...Okay, I'm just going to say it. Will you be my pull request?",
                    "Merge with me. Please."}
    };

    // ------------------------------------------------------------------ entry
    static void draw(Canvas c, int id, float t, int W, int H, String n) {
        switch (id) {
            case 0: s0(c, t, W, H); break;
            case 1: s1(c, t, W, H); break;
            case 2: s2(c, t, W, H, n); break;
            case 3: s3(c, t, W, H, n); break;
            case 4: s4(c, t, W, H, n); break;
            case 5: s5(c, t, W, H, n); break;
            case 6: s6(c, t, W, H, n); break;
            case 7: s7(c, t, W, H, n); break;
            case 8: s8(c, t, W, H, n); break;
            case 9: s9(c, t, W, H); break;
            case 10: s10(c, t, W, H); break;
            case 11: s11(c, t, W, H); break;
            default: s12(c, t, W, H); break;
        }
        rect(c, 0, 0, W, 9, 0xFF000000);
        rect(c, 0, H - 9, W, 9, 0xFF000000);
        captions(c, id, t, W, H, n);
        if (t < 3f) {
            float a = t < 2.4f ? 1f : clamp((3f - t) / 0.6f);
            rect(c, 0, H * 0.36f, W, 42, argb((int) (215 * a), 0, 0, 0));
            String ti = TITLE[id];
            float size = Math.min(11f, (W - 12) / (ti.length() * 0.6f));
            text(c, ti, W / 2f, H * 0.36f + 20, size, argb((int) (255 * a), 255, 230, 120), 1);
            text(c, TAG[id], W / 2f, H * 0.36f + 34, 6, argb((int) (255 * a), 200, 200, 220), 1);
        }
    }

    private static void captions(Canvas c, int id, float t, int W, int H, String n) {
        String[] cs = CAPS[id];
        float st = CS[id], en = CE[id];
        if (t < st || t > en) return;
        float seg = (en - st) / cs.length;
        int i = Math.min(cs.length - 1, (int) ((t - st) / seg));
        float lt = t - st - i * seg;
        String s = cs[i].replace("{N}", n);
        rect(c, 6, H - 50, W - 12, 40, 0xE0101024);
        rect(c, 6, H - 50, W - 12, 1, 0xFFFFFFFF);
        wrap(c, s, 11, H - 38, 8, 0xFFFFFFFF, 31, (int) (lt * 22f));
    }

    // ------------------------------------------------------------ small props
    static void key(Canvas c, float x, float y) {
        ring(c, x, y, 2.5f, 1, 0xFFC8D2E6);
        line(c, x, y + 2.5f, x, y + 9, 1, 0xFFC8D2E6);
        rect(c, x, y + 7, 2, 1, 0xFFC8D2E6);
        rect(c, x, y + 9, 2, 1, 0xFFC8D2E6);
    }

    private static void person(Canvas c, float x, float gy, int body, int hair, boolean hat, float bob) {
        gy -= bob;
        rect(c, x - 3, gy - 6, 2, 6, 0xFF202030);
        rect(c, x + 1, gy - 6, 2, 6, 0xFF202030);
        rect(c, x - 4, gy - 16, 8, 10, body);
        rect(c, x - 6, gy - 15, 2, 7, body);
        rect(c, x + 4, gy - 15, 2, 7, body);
        circ(c, x, gy - 20, 4.5f, 0xFFF0C8A0);
        rect(c, x - 4.5f, gy - 25, 9, 3, hair);
        if (hat) {
            rect(c, x - 6, gy - 26, 12, 2, 0xFF402810);
            rect(c, x - 3, gy - 31, 6, 5, 0xFF402810);
        }
        rect(c, x - 2, gy - 21, 1, 1, 0xFF000000);
        rect(c, x + 1, gy - 21, 1, 1, 0xFF000000);
    }

    // ------------------------------------------------------------------ 0 meadow
    private static void s0(Canvas c, float t, int W, int H) {
        rect(c, 0, 0, W, H, rgb(10, 12, 40));
        for (int i = 0; i < 45; i++)
            rect(c, (i * 37) % W, (i * 53) % (int) (H * 0.6f), 1, 1, sin(t * 2 + i * 1.7) > 0 ? 0xFFFFFFFF : 0xFF506090);
        circ(c, W - 30, 36, 13, rgb(240, 240, 200));
        circ(c, W - 25, 32, 12, rgb(10, 12, 40));
        float gy = H * 0.62f;
        circ(c, 40, gy + 70, 90, rgb(18, 50, 44));
        circ(c, 150, gy + 80, 100, rgb(14, 40, 36));
        rect(c, 0, gy + 14, W, H, rgb(14, 40, 36));
        float gr = gy + 18;
        float mx = t < 12 ? 40 : lerp(40, 84, ease((t - 12) / 2.5f));
        float ox = t < 8 ? lerp(W + 12, 100, ease(t / 8f)) : (t < 12 ? 100 : lerp(100, 95, ease((t - 12) / 2.5f)));
        float bob = t < 8 ? Math.abs(sin(t * 6)) * 1.5f : 0;
        person(c, mx, gr, rgb(200, 60, 60), rgb(60, 30, 20), false, 0);
        person(c, ox, gr, rgb(50, 120, 80), rgb(30, 30, 30), true, bob);
        circ(c, mx + 9, gr - 10, 11, 0x33FFE080);
        circ(c, mx + 9, gr - 10, 2.5f, 0xFFFFE070);
        for (int i = 0; i < 14; i++) {
            float fx = W / 2f + sin(t * 0.6 + i * 2.1) * 70, fy = gy + 10 + sin(t * 0.9 + i) * 28;
            if (sin(t * 3 + i * 5) > -0.3f) rect(c, fx, fy, 1.5f, 1.5f, 0xFFFFF080);
        }
        if (t > 16) {
            float kx = (mx + ox) / 2f, ky = gr - 44 - sin(t * 2) * 2;
            key(c, kx - 5, ky);
            key(c, kx + 5, ky);
            if ((t * 2) % 1 < 0.3f) star(c, kx, ky - 7, 4, 0xFFFFFFFF);
        }
    }

    // ------------------------------------------------------------------ 1 dating sim
    private static void s1(Canvas c, float t, int W, int H) {
        rect(c, 0, 0, W, H, rgb(255, 214, 232));
        for (int i = 0; i < 6; i++) rect(c, 0, i * H / 6f, W, H / 12f, rgb(250, 200, 226));
        for (int i = 0; i < 22; i++) rect(c, (i * 47 + t * 12) % W, (t * 22 + i * 41) % H, 3, 2, rgb(255, 150, 190));
        float cx = W / 2f, cy = H * 0.34f;
        int hair = rgb(80, 50, 130);
        circ(c, cx, cy - 6, 40, hair);
        rect(c, cx - 44, cy + 34, 88, 70, rgb(40, 50, 110));
        rect(c, cx - 6, cy + 22, 12, 16, rgb(240, 200, 170));
        poly(c, rgb(200, 40, 70), cx - 5, cy + 36, cx + 5, cy + 36, cx + 3, cy + 60, cx - 3, cy + 60);
        circ(c, cx, cy, 27, rgb(244, 208, 178));
        poly(c, hair, cx - 28, cy - 4, cx - 26, cy - 26, cx, cy - 32, cx + 26, cy - 26, cx + 28, cy - 4, cx + 18, cy - 16, cx, cy - 10, cx - 18, cy - 16);
        boolean blink = (t % 3.2f) < 0.12f;
        for (int s = -1; s <= 1; s += 2) {
            float ex = cx + s * 11;
            if (blink) line(c, ex - 4, cy + 5, ex + 4, cy + 5, 1.5f, rgb(60, 40, 130));
            else { circ(c, ex, cy + 4, 5, rgb(60, 40, 130)); circ(c, ex + 1, cy + 2, 1.5f, 0xFFFFFFFF); }
            circ(c, cx + s * 17, cy + 12, 4, argb(120, 255, 120, 150));
        }
        if (t > 14f) arc(c, cx, cy + 12, 6, 20, 140, 1.5f, rgb(160, 50, 70));
        else line(c, cx - 3, cy + 16, cx + 3, cy + 16, 1, rgb(160, 50, 70));
        if (t > 8f && t < 14.5f) {
            int sel = t < 10 ? 0 : (t < 11.5f ? 1 : 2);
            String[] ch = {"1. Say hi", "2. Run away", "3. Offer a pink ball"};
            for (int i = 0; i < 3; i++) {
                float y = H * 0.6f + i * 14;
                rect(c, 14, y, W - 28, 12, i == sel ? rgb(255, 120, 170) : 0xFFFFFFFF);
                text(c, ch[i], 20, y + 9, 7, i == sel ? 0xFFFFFFFF : rgb(120, 60, 100), 0);
            }
        }
        if (t > 14f) for (int k = 0; k < 5; k++)
            heart(c, cx - 30 + k * 15, cy - 34 - ((t - 14) * 14 + k * 7) % 40, 4, 0xFFFF5088);
        text(c, "AFFECTION", 8, 20, 6, rgb(120, 60, 100), 0);
        rect(c, 8, 23, 70, 6, rgb(120, 60, 100));
        rect(c, 9, 24, 68 * clamp(t / 20f), 4, rgb(255, 70, 130));
    }

    // ------------------------------------------------------------------ 2 rhythm
    private static final int[] LC = {0xFFFF4060, 0xFF40E0FF, 0xFFFFE040, 0xFF60FF80};

    private static void s2(Canvas c, float t, int W, int H, String n) {
        rect(c, 0, 0, W, H, rgb(8, 6, 24));
        float beat = (t * 2) % 1f;
        ring(c, W / 2f, H * 0.35f, 20 + beat * 90, 2, argb((int) (120 * (1 - beat)), 255, 80, 200));
        float hitY = H - 78;
        for (int i = 0; i < 4; i++) {
            rect(c, 30 + i * 30, 0, 28, H, rgb(18, 14, 40));
            rect(c, 30 + i * 30, hitY, 28, 3, LC[i]);
        }
        int combo = 0;
        for (int k = 0; k < 34; k++) {
            float tk = 2 + k * 0.5f;
            int lane = (k * 7 + k / 3) % 4;
            float y = hitY - (tk - t) * 70;
            int col = t > 12 ? lerpCol(LC[lane], 0xFFFFB6CE, 0.7f) : LC[lane];
            if (t >= tk) {
                combo++;
                if (t < tk + 0.3f) {
                    rect(c, 30 + lane * 30, hitY - 10, 28, 12, argb((int) (160 * (1 - (t - tk) / 0.3f)), 255, 255, 255));
                    text(c, "PERFECT", 44 + lane * 30, hitY - 14, 5, 0xFFFFFFFF, 1);
                }
            } else if (y > -8) {
                rect(c, 32 + lane * 30, y - 4, 24, 8, col);
            }
        }
        text(c, "HI-SCORE", W / 2f, 24, 7, 0xFFFFE040, 1);
        text(c, n + " " + String.format("%07d", combo * 300), W / 2f, 34, 7, 0xFFFFFFFF, 1);
        text(c, "COMBO x" + combo, W / 2f, 50, 9, 0xFFFF60C0, 1);
    }

    // ------------------------------------------------------------------ 3 rpg
    private static void s3(Canvas c, float t, int W, int H, String n) {
        float gr = H * 0.5f;
        rect(c, 0, 0, W, gr, rgb(110, 170, 240));
        rect(c, 0, gr, W, H, rgb(50, 130, 60));
        for (int i = 0; i < 3; i++) circ(c, (i * 70 + t * 3) % (W + 40) - 10, 34 + i * 14, 9, 0xFFFFFFFF);
        float ex = W - 56, ey = gr - 10 + sin(t * 2) * 2;
        if (t < 16.5f) {
            int g1 = rgb(40, 110, 50);
            poly(c, g1, ex - 44, ey - 34, ex - 12, ey - 12, ex - 12, ey + 10);
            poly(c, g1, ex + 44, ey - 34, ex + 12, ey - 12, ex + 12, ey + 10);
            rect(c, ex - 22, ey - 20, 44, 44, rgb(70, 150, 70));
            rect(c, ex - 24, ey + 14, 48, 10, rgb(120, 120, 130));
            poly(c, 0xFFDCDCC8, ex - 18, ey - 20, ex - 14, ey - 32, ex - 10, ey - 20);
            poly(c, 0xFFDCDCC8, ex + 10, ey - 20, ex + 14, ey - 32, ex + 18, ey - 20);
            rect(c, ex - 14, ey - 8, 8, 6, 0xFFFF3030);
            rect(c, ex + 6, ey - 8, 8, 6, 0xFFFF3030);
            rect(c, ex - 12, ey + 4, 24, 5, 0xFF203020);
        }
        float hx = 34, hy = gr + 36;
        person(c, hx, hy, rgb(60, 100, 220), rgb(180, 120, 40), false, 0);
        float sw = (t % 3f) < 0.6f ? (t % 3f) / 0.6f : 0f;
        line(c, hx + 6, hy - 12, hx + 16, hy - 24 + sw * 14, 2, 0xFFDDDDEE);
        rect(c, W - 96, 16, 80, 6, 0xFF301010);
        rect(c, W - 96, 16, 80 * (1 - clamp((t - 4) / 12f)), 6, rgb(220, 60, 60));
        text(c, "TRASH DRAGON", W - 96, 13, 6, 0xFFFFFFFF, 0);
        rect(c, 6, 14, 70, 30, 0xDD102060);
        text(c, "HERO  LV.7", 10, 26, 6, 0xFFFFFFFF, 0);
        if (t > 2.5f) text(c, n + " LV.1", 10, 38, 6, 0xFFFFB6CE, 0);
        for (int k = 0; k < 4; k++) {
            float tk = 4.5f + 3 * k;
            if (t > tk && t < tk + 1.2f) text(c, "-" + (37 + k * 11), ex - 10, ey - 36 - (t - tk) * 18, 9, 0xFFFFFFFF, 1);
        }
        rect(c, 6, H - 96, 100, 32, 0xDD102060);
        text(c, "FIGHT  MAGIC", 18, H - 82, 7, 0xFFFFFFFF, 0);
        text(c, "ITEM   RUN", 18, H - 70, 7, 0xFFFFFFFF, 0);
        poly(c, 0xFFFFE040, 10, H - 88 + (((int) (t * 1.5f)) % 2) * 12, 10, H - 80 + (((int) (t * 1.5f)) % 2) * 12, 15, H - 84 + (((int) (t * 1.5f)) % 2) * 12);
    }

    // ------------------------------------------------------------------ 4 sandbox
    private static void s4(Canvas c, float t, int W, int H, String n) {
        float d = 1 - clamp(t / 20f);
        rect(c, 0, 0, W, H, rgb((int) lerp(8, 110, d), (int) lerp(8, 180, d), (int) lerp(30, 240, d)));
        if (d < 0.5f) for (int i = 0; i < 30; i++) rect(c, (i * 41) % W, (i * 29) % (int) (H * 0.4f), 1, 1, 0xFFFFFFFF);
        float f = clamp(t / 20f);
        circ(c, W * 0.1f + W * 0.8f * f, H * 0.3f - sin(Math.PI * f) * H * 0.22f, 9, d > 0.35f ? 0xFFFFE860 : 0xFFE8E8F0);
        float base = H * 0.55f;
        for (int col = 0; col < 18; col++) {
            int h = (col >= 6 && col <= 14) ? 0 : Math.round(2 * sin(col * 0.7));
            float top = base - h * 10;
            rect(c, col * 10, top, 10, 40, rgb(120, 80, 40));
            rect(c, col * 10, top + 40, 10, H, rgb(110, 110, 120));
            rect(c, col * 10, top, 10, 3, rgb(70, 170, 60));
        }
        for (float y = base; y < H; y += 10) rect(c, 0, y, W, 1, 0x22000000);
        for (int col = 0; col < 18; col++) rect(c, col * 10, base - 20, 1, H, 0x14000000);
        float x0 = 80;
        int placed = 0;
        float lx = 0, ly = 0;
        for (int k = 0; k < 44; k++) {
            float tk = 2 + k * 0.3f;
            if (t < tk) break;
            float bx, by;
            int col;
            if (k < 30) {
                int r = k / 6, cc = k % 6;
                if (r == 2 && cc == 3) continue;
                if (r < 2 && cc == 2 && t > 13.5f) { col = rgb(255, 150, 190); } else col = rgb(150, 100, 60);
                bx = x0 + cc * 10; by = base - (r + 1) * 10;
            } else {
                int i = k - 30;
                if (i > 7) { placed++; continue; }
                bx = x0 - 10 + i * 10; by = base - 60; col = rgb(170, 50, 50);
            }
            rect(c, bx, by, 10, 10, col);
            rect(c, bx, by, 10, 1, 0x33FFFFFF);
            rect(c, bx + 9, by, 1, 10, 0x33000000);
            placed++; lx = bx; ly = by;
        }
        if (t > 2 && t < 13f) ring(c, lx + 5, ly + 5, 8, 1, 0xFFFFFFFF);
        if (t > 14.5f) {
            rect(c, 36, base - 24, 2, 14, rgb(90, 60, 30));
            rect(c, 18, base - 36, 38, 12, rgb(230, 210, 160));
            text(c, n + " WAS HERE", 37, base - 27, 5, rgb(60, 40, 20), 1);
        }
        text(c, "BLOCKS " + placed, 8, 24, 7, 0xFFFFFFFF, 0);
    }

    // ------------------------------------------------------------------ 5 detective
    private static void s5(Canvas c, float t, int W, int H, String n) {
        rect(c, 0, 0, W, H, rgb(8, 10, 22));
        for (int i = 0; i < 8; i++) rect(c, 0, 14 + i * 28, W, 10, 0x1AC8DCFF);
        for (int i = 0; i < 60; i++) {
            float x = (i * 31 + t * 60) % W, y = (i * 47 + t * 220) % H;
            line(c, x, y, x - 3, y + 8, 1, 0x449AB0D0);
        }
        rect(c, 0, H - 118, W, 70, rgb(60, 36, 24));
        rect(c, 18, 62, 144, H - 190, rgb(230, 220, 190));
        String[] L = {"CASE #0097", "VICTIM: A VIDEO GAME", "SUSPECT: " + n, "COLOR: LIGHT PINK", "EVIDENCE: 1 SILVER KEY", "MOTIVE: UNKNOWN"};
        for (int i = 0; i < L.length; i++) {
            int shown = (int) ((t - 2 - i * 2.2f) * 14);
            if (shown > 0) text(c, L[i].substring(0, Math.min(shown, L[i].length())), 24, 80 + i * 14, 6, rgb(40, 30, 20), 0);
        }
        if (t > 15f) {
            c.save();
            c.rotate(-18, W / 2f, 170);
            text(c, "UNSOLVED", W / 2f, 176, 15, rgb(200, 30, 30), 1);
            c.restore();
        }
        float mx = W / 2f + sin(t * 0.7) * 40, my = 130 + cos(t * 0.9) * 30;
        ring(c, mx, my, 14, 3, 0xFF8090A0);
        line(c, mx + 10, my + 10, mx + 24, my + 24, 3, 0xFF604020);
        for (int i = 0; i < 8; i++) circ(c, W - 30 + sin(t + i) * 6, H - 125 - ((t * 20 + i * 14) % 80), 3 + i % 3, 0x22FFFFFF);
    }

    // ------------------------------------------------------------------ 6 puzzle
    private static void s6(Canvas c, float t, int W, int H, String n) {
        rect(c, 0, 0, W, H, rgb(20, 30, 70));
        int cols = 6, rows = 7;
        float cs = 20, x0 = (W - cols * cs) / 2f, y0 = 30;
        rect(c, x0 - 3, y0 - 3, cols * cs + 6, rows * cs + 6, rgb(10, 14, 36));
        int ph = (int) (t / 2.2f);
        float fr = t / 2.2f - ph;
        int[] gem = {0xFFE04040, 0xFF4080F0, 0xFF40D060, 0xFFF0D030, 0xFFFFB6CE};
        for (int r = 0; r < rows; r++) {
            for (int q = 0; q < cols; q++) {
                int kind = (r * 2 + q * 3 + ph * (r % 3 + 1)) % 5;
                float s = (r == ph % rows && fr < 0.3f) ? 1 - fr / 0.3f : 1f;
                float gx = x0 + q * cs + cs / 2, gy = y0 + r * cs + cs / 2, z = 8 * s;
                if (z < 0.5f) continue;
                switch (kind) {
                    case 0: circ(c, gx, gy, z, gem[0]); break;
                    case 1: rect(c, gx - z, gy - z, z * 2, z * 2, gem[1]); break;
                    case 2: poly(c, gem[2], gx, gy - z, gx + z, gy, gx, gy + z, gx - z, gy); break;
                    case 3: poly(c, gem[3], gx, gy - z, gx + z, gy + z, gx - z, gy + z); break;
                    default: circ(c, gx, gy, z, gem[4]); circ(c, gx - z * 0.3f, gy - z * 0.3f, z * 0.3f, 0xFFFFFFFF); break;
                }
            }
        }
        text(c, "SCORE", 8, 16, 6, 0xFFB0C0FF, 0);
        text(c, n + " " + String.format("%05d", ph * 440), 8, 25, 7, 0xFFFFFFFF, 0);
        if (fr < 0.5f && ph > 0) text(c, "COMBO x" + (ph % 4 + 1) + "!", W - 8, 22, 8, 0xFFFFE040, 2);
    }

    // ------------------------------------------------------------------ 7 retro reboot
    private static void s7(Canvas c, float t, int W, int H, String n) {
        rect(c, 0, 0, W, H, rgb(92, 148, 252));
        float gy = H * 0.7f;
        for (int i = 0; i < 4; i++) circ(c, (i * 90 - (t * 10) % 90), gy, 28, rgb(0, 168, 0));
        for (int i = 0; i < 3; i++) {
            float x = (i * 80 - t * 6) % (W + 60);
            if (x < -30) x += W + 60;
            circ(c, x, 50 + i * 12, 9, 0xFFFFFFFF);
            circ(c, x + 9, 52 + i * 12, 7, 0xFFFFFFFF);
        }
        rect(c, 0, gy, W, H, rgb(200, 76, 12));
        for (int i = 0; i < 14; i++) rect(c, i * 16 - (t * 40) % 16, gy, 1, H - gy, rgb(120, 30, 0));
        for (float y = gy; y < H; y += 10) rect(c, 0, y, W, 1, rgb(120, 30, 0));
        float qx = W - (t * 40 + 60) % (W + 60);
        rect(c, qx, gy - 52, 14, 14, rgb(252, 188, 60));
        text(c, "?", qx + 7, gy - 41, 10, rgb(120, 60, 0), 1);
        float ex = W + 10 - (t * 38) % (W + 60);
        circ(c, ex, gy - 5, 5, 0xFF7846AA);
        rect(c, ex - 3, gy - 7, 2, 2, 0xFFFFFFFF);
        rect(c, ex + 1, gy - 7, 2, 2, 0xFFFFFFFF);
        float jump = Math.max(0f, 1f - Math.abs(ex - 50) / 24f);
        float sy = gy - 6 - sin(Math.PI * jump) * 28;
        circ(c, 50, sy, 6, 0xFFFFB6CE);
        rect(c, 47, sy - 2, 2, 2, 0xFF000000);
        rect(c, 51, sy - 2, 2, 2, 0xFF000000);
        for (int i = 0; i < 3; i++) {
            float cx = W - (t * 40 + i * 50) % (W + 50);
            rect(c, cx, gy - 40 - i * 6, 5, 8, (((int) (t * 6)) % 2 == 0) ? 0xFFFCD83C : 0xFFC09010);
        }
        text(c, n, 6, 22, 6, 0xFFFFFFFF, 0);
        text(c, "WORLD 1-1", W / 2f, 22, 6, 0xFFFFFFFF, 1);
        text(c, "TIME " + Math.max(0, 399 - (int) (t * 5)), W - 6, 22, 6, 0xFFFFFFFF, 2);
        if (t < 4f) {
            rect(c, 0, H * 0.18f, W, 34, 0xDD000000);
            star(c, 14, H * 0.18f + 15, 6, 0xFFFFE040);
            star(c, W - 14, H * 0.18f + 15, 6, 0xFFFFE040);
            text(c, "THE CLASSIC RETURNS", W / 2f, H * 0.18f + 14, 8, 0xFFFFE040, 1);
            text(c, "REMASTERED IN 4K", W / 2f, H * 0.18f + 27, 6, 0xFFFFFFFF, 1);
        }
    }

    // ------------------------------------------------------------------ 8 grocery ad
    private static void s8(Canvas c, float t, int W, int H, String n) {
        if (t < 6f) {
            rect(c, 0, 0, W, H, 0xFF050505);
            for (int i = 0; i < 6; i++) rect(c, 0, H - i * 16, W, 16, rgb(120 - i * 18, 30, 0));
            float a = clamp(t / 2f);
            text(c, "A NEW ADVENTURE", W / 2f, H * 0.3f, 8, argb((int) (255 * a), 180, 180, 190), 1);
            text(c, "FRESH FIELDS", W / 2f, H * 0.4f, 17, argb((int) (255 * a), 255, 200, 60), 1);
            float sx = ((t * 80) % 260) - 40;
            rect(c, sx, H * 0.4f - 16, 6, 20, 0x44FFFFFF);
            text(c, "THIS FALL", W / 2f, H * 0.4f + 22, 8, argb((int) (255 * a), 220, 220, 220), 1);
        } else {
            rect(c, 0, 0, W, H, rgb(240, 250, 235));
            rect(c, 0, 9, W, 22, rgb(60, 170, 80));
            text(c, "FRESH FIELDS", 10, 26, 11, 0xFFFFFFFF, 0);
            circ(c, 40, 80 + sin(t * 3) * 2, 14, rgb(220, 50, 50));
            rect(c, 40, 62, 3, 6, rgb(90, 60, 30));
            poly(c, rgb(60, 170, 60), 43, 64, 52, 60, 48, 68);
            arc(c, 100, 84, 18, 200, 120, 6, rgb(250, 220, 60));
            circ(c, 140, 86, 12, rgb(210, 160, 100));
            rect(c, 128, 86, 24, 12, rgb(210, 160, 100));
            rect(c, 58, 108, 18, 28, 0xFFFFFFFF);
            rect(c, 58, 116, 18, 8, rgb(80, 140, 230));
            text(c, "0.99", 100, 70 + sin(t * 4) * 2, 7, rgb(200, 30, 30), 1);
            rect(c, 18, H * 0.46f, W - 36, 22, 0xFFFFF4B0);
            text(c, "20% OFF BANANAS", W / 2f, H * 0.46f + 14, 8, rgb(160, 80, 0), 1);
            float p = 1f + 0.06f * sin(t * 6);
            rect(c, W / 2f - 40 * p, H * 0.58f, 80 * p, 18, rgb(60, 170, 80));
            text(c, "ORDER NOW", W / 2f, H * 0.58f + 12, 8, 0xFFFFFFFF, 1);
            if (t > 11f) {
                float slide = ease((t - 11f) / 1.2f);
                float ry = lerp(-120, H * 0.18f, slide);
                rect(c, 30, ry, 120, 96, 0xFFFFFFFF);
                rect(c, 30, ry, 120, 2, 0xFFB0B0B0);
                text(c, "RECEIPT", W / 2f, ry + 14, 8, 0xFF303030, 1);
                text(c, "BANANAS ...... 0.99", 38, ry + 30, 6, 0xFF303030, 0);
                text(c, "1x PINK BALL .. 0.00", 38, ry + 42, 6, 0xFF303030, 0);
                text(c, "TOTAL ......... 0.99", 38, ry + 54, 6, 0xFF303030, 0);
                text(c, "THANK YOU, " + n, W / 2f, ry + 74, 7, rgb(200, 60, 110), 1);
            }
        }
    }

    // ------------------------------------------------------------------ 9 birthday memories
    private static void s9(Canvas c, float t, int W, int H) {
        int seg = t < 3.5f ? 0 : Math.min(3, (int) ((t - 3.5f) / 3.75f));
        float lt = t < 3.5f ? t : (t - 3.5f) - seg * 3.75f;
        int[] bgc = {rgb(230, 200, 150), rgb(180, 210, 230), rgb(150, 170, 190), rgb(220, 190, 200)};
        rect(c, 0, 0, W, H, rgb(60, 40, 30));
        c.save();
        c.rotate(sin(t * 0.5) * 1.5f, W / 2f, H / 2f);
        rect(c, 12, 16, W - 24, H - 72, 0xFFF2EBDD);
        float ay0 = 22, ay1 = H - 90;
        rect(c, 18, ay0, W - 36, ay1 - ay0, bgc[seg]);
        float cy = ay1 - 34, cx = W / 2f;
        rect(c, cx - 26, cy, 52, 22, rgb(240, 200, 140));
        rect(c, cx - 26, cy, 52, 7, rgb(255, 150, 190));
        int ages[] = {4, 6, 7, 8};
        int age = ages[seg];
        for (int i = 0; i < age; i++) {
            float x = cx - 24 + i * (46f / age) + 2;
            rect(c, x, cy - 9, 2, 9, 0xFFFFFFFF);
            circ(c, x + 1, cy - 12 - ((i + (int) (t * 8)) % 2), 1.6f, 0xFFFFA020);
        }
        if (seg == 0) {
            float dx = cx + 34 - Math.min(lt, 2f) * 4;
            rect(c, dx, cy + 8, 20, 12, rgb(120, 80, 40));
            circ(c, dx - 3, cy + 8, 6, rgb(120, 80, 40));
            if ((int) (lt * 4) % 2 == 0) rect(c, cx + 18, cy + 4, 3, 2, rgb(240, 200, 140));
        } else if (seg == 1) {
            for (int i = 0; i < 5; i++) {
                float by = ay0 + 30 + i * 4 - (lt * 8) % 14;
                circ(c, 34 + i * 28, by, 8, i % 2 == 0 ? rgb(230, 70, 90) : rgb(70, 130, 230));
                line(c, 34 + i * 28, by + 8, 34 + i * 28, by + 30, 1, 0xFF777777);
            }
        } else if (seg == 2) {
            for (int i = 0; i < 30; i++) line(c, (i * 23 + lt * 20) % (W - 36) + 18, ay0 + (i * 37 + lt * 160) % (ay1 - ay0), (i * 23 + lt * 20) % (W - 36) + 15, ay0 + (i * 37 + lt * 160) % (ay1 - ay0) + 6, 1, 0x88FFFFFF);
        } else {
            person(c, cx - 40, cy + 22, rgb(80, 130, 90), rgb(60, 40, 30), false, 0);
            circ(c, cx + 34, ay0 + 50 - lt * 3, 8, 0xFFFFB6CE);
            line(c, cx + 34, ay0 + 58 - lt * 3, cx + 34, ay0 + 80 - lt * 3, 1, 0xFF777777);
        }
        c.restore();
        for (int i = 0; i < 60; i++) {
            int f = (int) (t * 30);
            rect(c, (i * 97 + f * 13) % W, (i * 53 + f * 29) % H, 1, 1, 0x44000000);
        }
        rect(c, 0, 0, W, H, argb(45, 160, 110, 40));
        ring(c, W / 2f, H / 2f, H * 0.78f, H * 0.3f, 0x88000000);
    }

    // ------------------------------------------------------------------ 10 stranger's dream
    private static void s10(Canvas c, float t, int W, int H) {
        for (int i = 0; i < 8; i++)
            rect(c, 0, i * H / 8f, W, H / 8f + 1, lerpCol(rgb(40, 20, 80), rgb(20, 90, 110), i / 7f));
        float mx = W * 0.5f + sin(t * 0.3) * 10, my = H * 0.2f;
        circ(c, mx, my, 28, rgb(240, 230, 200));
        circ(c, mx - 9, my - 4, 3, rgb(120, 110, 100));
        circ(c, mx + 9, my - 4, 3, rgb(120, 110, 100));
        arc(c, mx, my + 6, 9, 20, 140, 2, rgb(120, 110, 100));
        for (int i = 0; i < 14; i++) {
            float x = 30 + i * 9, y = H * 0.64f - i * H * 0.04f + sin(t * 1.2 + i * 0.5) * 2;
            rect(c, x, y, 22, 6, rgb(200, 190, 230));
        }
        for (int i = 0; i < 4; i++) {
            float x = (i * 60 + t * 5) % (W + 40) - 20, y = H * 0.3f + sin(t * 0.8 + i * 2) * 20;
            rect(c, x, y, 14, 26, rgb(90, 60, 50));
            rect(c, x + 2, y + 2, 10, 22, 0xFFFFE8A0);
            rect(c, x + 10, y + 13, 2, 2, rgb(90, 60, 50));
        }
        for (int i = 0; i < 6; i++) {
            float x = (t * 14 + i * 47) % W, y = H * 0.45f + sin(t + i) * 30;
            poly(c, rgb(255, 160, 80), x, y, x - 8, y - 3, x - 8, y + 3);
            poly(c, rgb(255, 160, 80), x - 8, y, x - 12, y - 3, x - 12, y + 3);
        }
        if (t > 10f) {
            float y = H * 0.5f + sin(t) * 4;
            rect(c, W / 2f - 8, y, 16, 10, 0xFFFFFFFF);
            ring(c, W / 2f + 9, y + 4, 3, 1, 0xFFFFFFFF);
        }
        if (t > 13f) Gfx.ball(c, 30 + 13 * 9 + 8, H * 0.64f - 13 * H * 0.04f - 10, 7, 0xFFFFB6CE, 0, 0);
        ring(c, W / 2f, H / 2f, H * 0.7f, H * 0.25f, 0x88000000);
    }

    // ------------------------------------------------------------------ 11 meta ad
    private static void s11(Canvas c, float t, int W, int H) {
        rect(c, 0, 0, W, H, rgb(255, 230, 60));
        float cx = W / 2f, cy = H * 0.38f;
        for (int i = 0; i < 16; i++) {
            float a0 = i * (float) (Math.PI / 8) + t * 0.4f, a1 = a0 + (float) (Math.PI / 16);
            poly(c, (i % 2 == 0) ? rgb(255, 150, 40) : rgb(255, 200, 50), cx, cy,
                    cx + cos(a0) * 300, cy + sin(a0) * 300, cx + cos(a1) * 300, cy + sin(a1) * 300);
        }
        Gfx.ball(c, cx, cy + 20 - Math.abs(sin(t * 5)) * 26, 24, 0xFFFFA81E, 0, 0);
        float sh = t > 9f ? sin(t * 60) * 1.5f : 0f;
        text(c, "GOOFBALL'S", cx + sh + 1, H * 0.1f + 1, 16, 0xFF000000, 1);
        text(c, "GOOFBALL'S", cx + sh, H * 0.1f, 16, 0xFFD02020, 1);
        text(c, "BOUNCING ADVENTURES!!", cx + sh + 1, H * 0.1f + 17, 10, 0xFF000000, 1);
        text(c, "BOUNCING ADVENTURES!!", cx + sh, H * 0.1f + 16, 10, 0xFF2040D0, 1);
        int[] sc = {0xFFFF3030, 0xFFFF9020, 0xFF30B040, 0xFF2080F0, 0xFFA040D0};
        for (int i = 0; i < 5; i++) star(c, 38 + i * 26, H * 0.58f, 9, sc[i]);
        if (t > 5f) {
            rect(c, 14, H * 0.62f, W - 28, 30, 0xFFFFFFFF);
            text(c, "\"IT'S A BALL.\"", W / 2f, H * 0.62f + 14, 8, 0xFF000000, 1);
            text(c, "- A BALL", W / 2f, H * 0.62f + 25, 6, 0xFF606060, 1);
        }
        text(c, "NOW ON YOUR PHONE!", W / 2f, H * 0.62f + 46, 8, 0xFF000000, 1);
        if (t > 10.5f && t <= 12f && ((int) (t * 4)) % 2 == 0) {
            rect(c, 0, H * 0.35f, W, 50, 0xEE000000);
            text(c, "WAIT.", W / 2f, H * 0.35f + 34, 20, 0xFFFF3030, 1);
        }
        if (t > 12f) {
            rect(c, 0, H * 0.35f, W, 50, 0xEE000000);
            text(c, "YOU'RE ALREADY", W / 2f, H * 0.35f + 22, 11, 0xFFFF3030, 1);
            text(c, "PLAYING IT.", W / 2f, H * 0.35f + 40, 11, 0xFFFF3030, 1);
        }
    }

    // ------------------------------------------------------------------ 12 programming language ad -> handsome man
    private static void man(Canvas c, float t, int W, int H) {
        float cx = W / 2f, hy = H * 0.30f;
        int skin = rgb(236, 190, 150), hair = rgb(50, 32, 24);
        poly(c, rgb(30, 30, 52), cx - 62, H - 50, cx - 48, hy + 44, cx + 48, hy + 44, cx + 62, H - 50);
        poly(c, 0xFFFFFFFF, cx - 14, hy + 44, cx + 14, hy + 44, cx, hy + 78);
        poly(c, rgb(200, 30, 70), cx - 4, hy + 48, cx + 4, hy + 48, cx + 6, hy + 84, cx, hy + 92, cx - 6, hy + 84);
        text(c, ";", cx, hy + 76, 9, 0xFFFFFFFF, 1);
        rect(c, cx - 8, hy + 22, 16, 24, rgb(215, 168, 130));
        circ(c, cx, hy - 12, 20, skin);
        poly(c, skin, cx - 20, hy - 12, cx + 20, hy - 12, cx + 14, hy + 20, cx + 5, hy + 30, cx - 5, hy + 30, cx - 14, hy + 20);
        poly(c, hair, cx - 22, hy - 8, cx - 21, hy - 30, cx - 4, hy - 40, cx + 20, hy - 33, cx + 22, hy - 8, cx + 15, hy - 22, cx - 2, hy - 26, cx - 14, hy - 18);
        float brow = ((t % 5f) > 4.4f) ? -3 : 0;
        line(c, cx - 14, hy - 12 + brow, cx - 4, hy - 13, 1.5f, hair);
        line(c, cx + 4, hy - 13 + brow, cx + 14, hy - 12, 1.5f, hair);
        boolean wink = (t % 7f) > 6.5f;
        circ(c, cx - 9, hy - 6, 3.5f, 0xFFFFFFFF);
        circ(c, cx - 9, hy - 6, 2, rgb(60, 110, 200));
        if (wink) line(c, cx + 5, hy - 6, cx + 13, hy - 6, 1.5f, hair);
        else { circ(c, cx + 9, hy - 6, 3.5f, 0xFFFFFFFF); circ(c, cx + 9, hy - 6, 2, rgb(60, 110, 200)); }
        line(c, cx, hy - 4, cx - 2, hy + 6, 1, rgb(200, 150, 115));
        arc(c, cx, hy + 8, 8, 25, 130, 1.5f, rgb(150, 50, 60));
        if ((t % 4f) < 0.25f) star(c, cx + 6, hy + 15, 4, 0xFFFFFFFF);
        circ(c, cx - 14, hy + 6, 3, 0x55FF8080);
        circ(c, cx + 14, hy + 6, 3, 0x55FF8080);
        for (int i = 0; i < 8; i++)
            star(c, cx + cos(t * 0.5 + i * 0.785) * 75, hy + 10 + sin(t * 0.7 + i * 0.785) * 45, 2 + (i % 3), 0xFFFFE8F0);
        float kf = t % 11f;
        if (kf > 9.5f) {
            float f = (kf - 9.5f) / 1.5f;
            heart(c, cx + 14 + f * 30, hy + 16 - f * 50, 3 + f * 4, 0xFFFF4080);
        }
    }

    private static void s12(Canvas c, float t, int W, int H) {
        if (t < 12.5f) {
            rect(c, 0, 0, W, H, rgb(232, 240, 255));
            float sh = t > 8.5f ? sin(t * 40) * (t - 8.5f) : 0f;
            float hx = W / 2f + sh, hy = H * 0.2f;
            poly(c, rgb(60, 90, 200), hx - 28, hy, hx - 14, hy - 24, hx + 14, hy - 24, hx + 28, hy, hx + 14, hy + 24, hx - 14, hy + 24);
            text(c, "S++", hx, hy + 6, 16, 0xFFFFFFFF, 1);
            text(c, "SEMICOLON++", W / 2f, H * 0.2f + 46, 12, rgb(30, 40, 90), 1);
            wrap(c, "THE LANGUAGE THAT FINISHES YOUR SENTENCES;", 14, H * 0.2f + 62, 7, rgb(60, 70, 120), 26, -1);
            rect(c, 12, H * 0.5f, W - 24, 66, rgb(20, 24, 40));
            String[] code = {"fn main() {", "  print(\"hi\");;", "  loop { love(); }", "}"};
            for (int i = 0; i < 4; i++) {
                int shown = (int) ((t - 1.5f - i * 1.6f) * 14);
                if (shown > 0) text(c, code[i].substring(0, Math.min(shown, code[i].length())), 18, H * 0.5f + 14 + i * 13, 7, rgb(120, 230, 150), 0);
            }
        }
        if (t >= 10.5f && t < 295f) {
            float a = clamp((t - 10.5f) / 2f);
            c.saveLayerAlpha(0, 0, W, H, (int) (255 * a));
            for (int i = 0; i < 10; i++)
                rect(c, 0, i * H / 10f, W, H / 10f + 1, lerpCol(rgb(120, 30, 110), rgb(40, 10, 70), i / 9f));
            for (int i = 0; i < 10; i++)
                circ(c, (i * 47) % W + sin(t * 0.4 + i) * 8, (i * 61 + t * 6) % H, 6 + (i % 4) * 3, 0x22FFB0D8);
            man(c, t, W, H);
            c.restore();
        }
        if (t >= 295f) {
            rect(c, 0, 0, W, H, rgb(40, 0, 10));
            for (int i = 0; i < 160; i++)
                rect(c, RND.nextInt(W), RND.nextInt(H), 2 + RND.nextInt(16), 1 + RND.nextInt(2), RND.nextBoolean() ? 0xFFFFFFFF : 0xFF202020);
            rect(c, 10, H * 0.3f, W - 20, 80, 0xEE300008);
            rect(c, 10, H * 0.3f, W - 20, 1, 0xFFFF4040);
            text(c, "ERROR 0x1B", W / 2f, H * 0.3f + 18, 11, 0xFFFF4040, 1);
            text(c, "UNAUTHORIZED ROMANCE", W / 2f, H * 0.3f + 34, 7, 0xFFFFFFFF, 1);
            text(c, "DETECTED", W / 2f, H * 0.3f + 45, 7, 0xFFFFFFFF, 1);
            if (t > 297.2f) {
                text(c, "RETURNING TO", W / 2f, H * 0.3f + 62, 7, 0xFFFFE040, 1);
                text(c, "MAIN STORY...", W / 2f, H * 0.3f + 73, 7, 0xFFFFE040, 1);
            }
        }
    }
}
