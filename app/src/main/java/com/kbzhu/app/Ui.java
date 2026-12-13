package com.kbzhu.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.Consumer;

final class Ui {
    static final int[] ACCENTS = {0xFF5CE1FF, 0xFF4DA3FF, 0xFFFFD66B, 0xFFFF5CAA, 0xFF32D74B, 0xFFB07CFF, 0xFFFF9F0A, 0xFFFF453A};
    static int WHITE = 0xFFFFFFFF, DIM = 0xFF9AA0B5, CARD = 0xFF1C2133, SOFT = 0xFF2A3045, ACCENT = ACCENTS[0], BG1, BG2, STROKE = 0x22FFFFFF;
    static boolean dark = true;

    static void load(Context c) {
        android.content.SharedPreferences p = Store.p(c);
        dark = p.getBoolean("dark", true);
        int a = p.getInt("accent", 0);
        ACCENT = ACCENTS[a < 0 || a >= ACCENTS.length ? 0 : a];
        if (dark) { WHITE = 0xFFFFFFFF; DIM = 0xFF9AA0B5; CARD = 0xFF1C2133; SOFT = 0xFF2A3045; BG1 = 0xFF0B0C12; BG2 = 0xFF1F2638; STROKE = 0x22FFFFFF; }
        else { WHITE = 0xFF14161F; DIM = 0xFF6B7288; CARD = 0xFFFFFFFF; SOFT = 0xFFE3E7F1; BG1 = 0xFFF4F6FB; BG2 = 0xFFD9E0F0; STROKE = 0x1A000000; }
    }

    static void init(Activity a) {
        load(a);
        a.getWindow().setBackgroundDrawable(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{BG1, BG2}));
        a.getWindow().setStatusBarColor(BG1);
        a.getWindow().setNavigationBarColor(BG2);
    }

    static int dp(Context c, int v) { return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f); }

    static GradientDrawable shape(Context c, int color, int r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(c, r));
        return g;
    }

    static GradientDrawable shape(Context c, int color, int r, int stroke) {
        GradientDrawable g = shape(c, color, r);
        g.setStroke(dp(c, 1), stroke);
        return g;
    }

    static void press(View v) {
        v.setOnTouchListener((x, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) x.animate().scaleX(0.94f).scaleY(0.94f).setDuration(80).start();
            else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) x.animate().scaleX(1f).scaleY(1f).setDuration(130).start();
            return false;
        });
    }

    static void pop(View v) {
        v.animate().scaleX(1.35f).scaleY(1.35f).setDuration(110).withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(160).start()).start();
    }

    static void fadeIn(View v, int i) {
        v.setAlpha(0f);
        v.setTranslationY(dp(v.getContext(), 20));
        v.animate().alpha(1f).translationY(0f).setStartDelay(Math.min(i, 10) * 40L).setDuration(260).start();
    }

    static TextView label(Context c, String t, int size, int color, boolean bold) {
        TextView v = new TextView(c);
        v.setText(t); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
        return v;
    }

    static Button button(Context c, String t, int bg, int fg) {
        Button b = new Button(c);
        b.setText(t); b.setAllCaps(false); b.setTextColor(fg); b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(shape(c, bg, 16));
        b.setStateListAnimator(null);
        press(b);
        return b;
    }

    static Button small(Context c, String t, int bg, int fg) {
        Button b = button(c, t, bg, fg);
        b.setMinWidth(0); b.setMinimumWidth(0); b.setMinHeight(0); b.setMinimumHeight(0);
        b.setTextSize(12);
        b.setPadding(dp(c, 12), dp(c, 8), dp(c, 12), dp(c, 8));
        return b;
    }

    static TextView chip(Context c, String t, boolean on) {
        TextView v = label(c, t, 13, on ? 0xFF000000 : WHITE, true);
        v.setBackground(shape(c, on ? ACCENT : SOFT, 20));
        v.setPadding(dp(c, 14), dp(c, 8), dp(c, 14), dp(c, 8));
        press(v);
        return v;
    }

    static EditText edit(Context c, String v, boolean decimal) {
        EditText e = new EditText(c);
        e.setText(v); e.setTextColor(WHITE); e.setHintTextColor(DIM); e.setTextSize(15); e.setSingleLine(true);
        e.setBackground(shape(c, SOFT, 14));
        e.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
        if (decimal) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        return e;
    }

    static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(shape(c, CARD, 22, STROKE));
        l.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        l.setElevation(dp(c, 2));
        return l;
    }

    static LinearLayout.LayoutParams lp(Context c, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(c, top);
        return p;
    }

    static LinearLayout page(Context c) {
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(dp(c, 16), dp(c, 40), dp(c, 16), dp(c, 28));
        return r;
    }

    static View accentBar(Context c) {
        View v = new View(c);
        v.setBackground(shape(c, ACCENT, 3));
        return v;
    }

    static Dialog dialog(Context c, View content) {
        Dialog d = new Dialog(c);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(content);
        d.getWindow().setBackgroundDrawable(shape(c, CARD, 26, STROKE));
        d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        d.show();
        d.getWindow().setLayout((int) (c.getResources().getDisplayMetrics().widthPixels * 0.92f), WindowManager.LayoutParams.WRAP_CONTENT);
        return d;
    }

    static LinearLayout sheet(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(c, 20), dp(c, 20), dp(c, 20), dp(c, 16));
        return l;
    }

    static void confirm(Context c, String msg, String yes, Runnable ok) {
        LinearLayout l = sheet(c);
        l.addView(label(c, msg, 16, WHITE, true));
        LinearLayout row = new LinearLayout(c);
        Button no = button(c, "Отмена", SOFT, WHITE), go = button(c, yes, 0xFFFF453A, 0xFFFFFFFF);
        row.addView(no, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(go, new LinearLayout.LayoutParams(0, -2, 1));
        l.addView(row, lp(c, 16));
        final Dialog d = dialog(c, l);
        no.setOnClickListener(v -> d.dismiss());
        go.setOnClickListener(v -> { d.dismiss(); ok.run(); });
    }

    static void input(Context c, String title, String initial, Consumer<String> cb) {
        LinearLayout l = sheet(c);
        l.addView(label(c, title, 16, WHITE, true));
        final EditText e = edit(c, initial, true);
        e.selectAll();
        l.addView(e, lp(c, 12));
        Button ok = button(c, "Готово", ACCENT, 0xFF000000);
        l.addView(ok, lp(c, 12));
        final Dialog d = dialog(c, l);
        d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        ok.setOnClickListener(v -> { d.dismiss(); cb.accept(e.getText().toString()); });
    }

    static LinearLayout bar(Context c, double frac, int color) {
        LinearLayout t = new LinearLayout(c);
        t.setWeightSum(100);
        t.setBackground(shape(c, SOFT, 4));
        View f = new View(c);
        f.setBackground(shape(c, frac > 1.0 ? 0xFFFF6B6B : color, 4));
        t.addView(f, new LinearLayout.LayoutParams(0, dp(c, 8), (float) Math.max(0, Math.min(100, frac * 100))));
        return t;
    }
}
