package com.kbzhu.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class BarChart extends View {
    private double[] v = new double[0];
    private String[] lab = new String[0];
    private double goal;
    private int color = 0xFF5CE1FF;
    private float t = 1f;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public BarChart(Context c) { super(c); }

    void set(double[] values, String[] labels, double goalLine, int barColor) {
        v = values; lab = labels; goal = goalLine; color = barColor; t = 0f;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(800);
        a.setInterpolator(new DecelerateInterpolator());
        a.addUpdateListener(x -> { t = (float) x.getAnimatedValue(); invalidate(); });
        a.start();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), l = Ui.dp(getContext(), 6), top = Ui.dp(getContext(), 22), bot = Ui.dp(getContext(), 22);
        int n = v.length;
        if (n == 0) return;
        double max = Math.max(goal * 1.15, 1);
        for (double x : v) max = Math.max(max, x * 1.15);
        float slot = (w - 2 * l) / n, bw = slot * 0.56f, ch = h - top - bot;
        p.setTextAlign(Paint.Align.CENTER);
        for (int i = 0; i < n; i++) {
            float cx = l + slot * (i + 0.5f), bh = (float) (ch * v[i] / max) * t;
            p.setStyle(Paint.Style.FILL);
            p.setColor(Ui.SOFT);
            c.drawRoundRect(new RectF(cx - bw / 2, top, cx + bw / 2, h - bot), bw * 0.3f, bw * 0.3f, p);
            if (bh > 0) {
                p.setColor(v[i] > goal && goal > 0 && color != 0xFF4DA3FF ? 0xFFFFB84D : color);
                c.drawRoundRect(new RectF(cx - bw / 2, h - bot - bh, cx + bw / 2, h - bot), bw * 0.3f, bw * 0.3f, p);
            }
            p.setTypeface(Typeface.DEFAULT);
            p.setTextSize(Ui.dp(getContext(), 11));
            p.setColor(Ui.DIM);
            c.drawText(lab[i], cx, h - Ui.dp(getContext(), 6), p);
            if (v[i] > 0 && t > 0.9f) {
                p.setColor(Ui.WHITE);
                p.setTextSize(Ui.dp(getContext(), 10));
                c.drawText(Store.fmt(Math.round(v[i] * 10) / 10.0), cx, Math.max(top - Ui.dp(getContext(), 4), h - bot - bh - Ui.dp(getContext(), 4)), p);
            }
        }
        if (goal > 0) {
            float gy = h - bot - (float) (ch * goal / max);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Ui.dp(getContext(), 1.5f > 1 ? 2 : 1));
            p.setColor(Ui.DIM);
            p.setPathEffect(new DashPathEffect(new float[]{14, 10}, 0));
            c.drawLine(l, gy, w - l, gy, p);
            p.setPathEffect(null);
        }
    }
}
