package com.example.goofball;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import java.util.ArrayList;
import java.util.Random;

/** Tiny drawing toolkit. Everything is drawn in code, no image files. */
final class Gfx {
    static final Paint P = new Paint();
    static final Path PATH = new Path();
    static final RectF RF = new RectF();
    static final Random RND = new Random();

    static {
        P.setAntiAlias(false);
        P.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
    }

    static float sin(double x) { return (float) Math.sin(x); }
    static float cos(double x) { return (float) Math.cos(x); }
    static float clamp(float x) { return x < 0 ? 0 : (x > 1 ? 1 : x); }
    static float lerp(float a, float b, float t) { return a + (b - a) * t; }
    static float ease(float x) { x = clamp(x); return x * x * (3 - 2 * x); }
    static int rgb(int r, int g, int b) { return Color.rgb(r, g, b); }
    static int argb(int a, int r, int g, int b) {
        return Color.argb(Math.max(0, Math.min(255, a)), r, g, b);
    }
    static int lerpCol(int a, int b, float t) {
        return Color.rgb((int) lerp(Color.red(a), Color.red(b), t),
                (int) lerp(Color.green(a), Color.green(b), t),
                (int) lerp(Color.blue(a), Color.blue(b), t));
    }

    static void rect(Canvas c, float x, float y, float w, float h, int col) {
        P.setStyle(Paint.Style.FILL); P.setColor(col);
        c.drawRect(x, y, x + w, y + h, P);
    }

    static void circ(Canvas c, float x, float y, float r, int col) {
        P.setStyle(Paint.Style.FILL); P.setColor(col);
        c.drawCircle(x, y, r, P);
    }

    static void ring(Canvas c, float x, float y, float r, float w, int col) {
        P.setStyle(Paint.Style.STROKE); P.setStrokeWidth(w); P.setColor(col);
        c.drawCircle(x, y, r, P);
        P.setStyle(Paint.Style.FILL);
    }

    static void line(Canvas c, float x1, float y1, float x2, float y2, float w, int col) {
        P.setStyle(Paint.Style.STROKE); P.setStrokeWidth(w); P.setColor(col);
        c.drawLine(x1, y1, x2, y2, P);
        P.setStyle(Paint.Style.FILL);
    }

    static void arc(Canvas c, float cx, float cy, float r, float a0, float sweep, float w, int col) {
        RF.set(cx - r, cy - r, cx + r, cy + r);
        P.setStyle(Paint.Style.STROKE); P.setStrokeWidth(w); P.setColor(col);
        c.drawArc(RF, a0, sweep, false, P);
        P.setStyle(Paint.Style.FILL);
    }

    static void poly(Canvas c, int col, float... pts) {
        PATH.reset();
        PATH.moveTo(pts[0], pts[1]);
        for (int i = 2; i + 1 < pts.length; i += 2) PATH.lineTo(pts[i], pts[i + 1]);
        PATH.close();
        P.setStyle(Paint.Style.FILL); P.setColor(col);
        c.drawPath(PATH, P);
    }

    static void star(Canvas c, float x, float y, float r, int col) {
        float[] p = new float[20];
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            float rr = (i % 2 == 0) ? r : r * 0.45f;
            p[i * 2] = x + (float) Math.cos(a) * rr;
            p[i * 2 + 1] = y + (float) Math.sin(a) * rr;
        }
        poly(c, col, p);
    }

    static void heart(Canvas c, float x, float y, float s, int col) {
        circ(c, x - s * 0.5f, y - s * 0.3f, s * 0.55f, col);
        circ(c, x + s * 0.5f, y - s * 0.3f, s * 0.55f, col);
        poly(c, col, x - s * 1.03f, y - s * 0.1f, x + s * 1.03f, y - s * 0.1f, x, y + s * 1.1f);
    }

    /** align: 0 left, 1 center, 2 right */
    static void text(Canvas c, String s, float x, float y, float size, int col, int align) {
        P.setStyle(Paint.Style.FILL);
        P.setTextSize(size);
        P.setColor(col);
        P.setTextAlign(align == 0 ? Paint.Align.LEFT : (align == 1 ? Paint.Align.CENTER : Paint.Align.RIGHT));
        c.drawText(s, x, y, P);
    }

    /** Word-wrapped text. shown = number of characters revealed so far (-1 = all). */
    static int wrap(Canvas c, String s, float x, float y, float size, int col, int maxChars, int shown) {
        String[] words = s.split(" ");
        ArrayList<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String w : words) {
            if (cur.length() > 0 && cur.length() + 1 + w.length() > maxChars) {
                lines.add(cur.toString());
                cur.setLength(0);
            }
            if (cur.length() > 0) cur.append(' ');
            cur.append(w);
        }
        lines.add(cur.toString());
        int left = shown < 0 ? Integer.MAX_VALUE : shown;
        for (int i = 0; i < lines.size() && left > 0; i++) {
            String l = lines.get(i);
            String part = l.length() <= left ? l : l.substring(0, left);
            left -= l.length() + 1;
            text(c, part, x, y + i * size * 1.35f, size, col, 0);
        }
        return lines.size();
    }

    /** A ball character. mode: 0 happy, 1 angry, 2 asleep, 3 shocked. look: -1..1 */
    static void ball(Canvas c, float x, float y, float r, int col, int mode, float look) {
        circ(c, x, y, r, col);
        circ(c, x - r * 0.42f, y - r * 0.46f, r * 0.2f, lerpCol(col, 0xFFFFFFFF, 0.55f));
        float ex = r * 0.36f, ey = y - r * 0.12f, er = r * 0.3f, w = Math.max(1f, r * 0.09f);
        if (mode == 2) {
            line(c, x - ex - er, ey, x - ex + er, ey, w, 0xFF222222);
            line(c, x + ex - er, ey, x + ex + er, ey, w, 0xFF222222);
        } else {
            circ(c, x - ex, ey, er, 0xFFFFFFFF);
            circ(c, x + ex, ey, er, 0xFFFFFFFF);
            float pr = er * (mode == 3 ? 0.3f : 0.55f), lx = look * er * 0.4f;
            circ(c, x - ex + lx, ey + er * 0.1f, pr, 0xFF111111);
            circ(c, x + ex + lx, ey + er * 0.1f, pr, 0xFF111111);
        }
        if (mode == 1) {
            line(c, x - ex - er, ey - er * 1.4f, x - ex + er, ey - er * 0.6f, w, 0xFF111111);
            line(c, x + ex + er, ey - er * 1.4f, x + ex - er, ey - er * 0.6f, w, 0xFF111111);
        }
        int dark = 0xFF331111;
        if (mode == 0) arc(c, x, y + r * 0.05f, r * 0.5f, 25, 130, w, dark);
        else if (mode == 1) arc(c, x, y + r * 0.75f, r * 0.35f, 205, 130, w, dark);
        else if (mode == 2) line(c, x - r * 0.15f, y + r * 0.4f, x + r * 0.15f, y + r * 0.4f, w, dark);
        else ring(c, x, y + r * 0.45f, r * 0.16f, w, dark);
    }
}
