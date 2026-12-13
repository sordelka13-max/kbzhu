package com.kbzhu.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class RingView extends View {
    private float frac, shown;
    private String big = "", small = "";
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public RingView(Context c) { super(c); }

    void set(float f, String b, String s) {
        frac = Math.max(0f, Math.min(1f, f)); big = b; small = s;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(900);
        a.setInterpolator(new DecelerateInterpolator());
        a.addUpdateListener(x -> { shown = frac * (float) x.getAnimatedValue(); invalidate(); });
        a.start();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), st = w * 0.12f;
        RectF r = new RectF(st / 2, st / 2, w - st / 2, w - st / 2);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(st);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(Ui.SOFT);
        c.drawArc(r, 0, 360, false, p);
        p.setColor(Ui.ACCENT);
        if (shown > 0) c.drawArc(r, -90, 360f * Math.max(shown, 0.03f), false, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setColor(Ui.WHITE);
        p.setTextSize(w * 0.3f);
        c.drawText(big, w / 2, w / 2 + w * 0.05f, p);
        p.setTypeface(Typeface.DEFAULT);
        p.setColor(Ui.DIM);
        p.setTextSize(w * 0.12f);
        c.drawText(small, w / 2, w / 2 + w * 0.22f, p);
    }
}
