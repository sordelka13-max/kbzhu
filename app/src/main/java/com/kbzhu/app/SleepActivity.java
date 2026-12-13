package com.kbzhu.app;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.util.Calendar;
import java.util.Locale;

public class SleepActivity extends Activity {
    private String bed = "23:30", wake = "07:30";
    private int q = 4;
    private TextView durTv;
    private Button bedB, wakeB;
    private final TextView[] stars = new TextView[5];

    private void upd() {
        bedB.setText("🌙 Лёг: " + bed);
        wakeB.setText("☀ Встал: " + wake);
        JSONObject s = new JSONObject();
        Store.put(s, "bed", bed); Store.put(s, "wake", wake);
        durTv.setText("Спал: " + Store.dur(Store.sleepMin(s)));
        for (int i = 0; i < 5; i++) { stars[i].setText(i < q ? "★" : "☆"); stars[i].setTextColor(i < q ? Ui.ACCENT : Ui.DIM); }
    }

    private void pickTime(final boolean isBed) {
        String[] p = (isBed ? bed : wake).split(":");
        new TimePickerDialog(this, (v, h, m) -> {
            String t = String.format(Locale.US, "%02d:%02d", h, m);
            if (isBed) bed = t; else wake = t;
            upd();
        }, Integer.parseInt(p[0]), Integer.parseInt(p[1]), true).show();
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        String key = Store.key(Calendar.getInstance());
        JSONObject ex = Store.sleep(this, key);
        if (ex != null) { bed = ex.optString("bed", bed); wake = ex.optString("wake", wake); q = ex.optInt("q", q); }
        ScrollView sv = new ScrollView(this);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "😴 Сон и неделя", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));

        LinearLayout card = Ui.card(this);
        card.addView(Ui.label(this, "Сегодняшняя ночь", 16, Ui.WHITE, true));
        LinearLayout tr = new LinearLayout(this);
        bedB = Ui.button(this, "", Ui.SOFT, Ui.WHITE);
        wakeB = Ui.button(this, "", Ui.SOFT, Ui.WHITE);
        tr.addView(bedB, new LinearLayout.LayoutParams(0, -2, 1));
        tr.addView(wakeB, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(tr, Ui.lp(this, 10));
        durTv = Ui.label(this, "", 20, Ui.ACCENT, true);
        card.addView(durTv, Ui.lp(this, 10));
        card.addView(Ui.label(this, "Качество сна", 13, Ui.DIM, false), Ui.lp(this, 10));
        LinearLayout sr = new LinearLayout(this);
        for (int i = 0; i < 5; i++) {
            final int k = i + 1;
            stars[i] = Ui.label(this, "☆", 30, Ui.DIM, true);
            stars[i].setPadding(0, 0, Ui.dp(this, 10), 0);
            Ui.press(stars[i]);
            sr.addView(stars[i]);
            stars[i].setOnClickListener(v -> { q = k; upd(); Ui.pop(stars[k - 1]); });
        }
        card.addView(sr, Ui.lp(this, 4));
        Button save = Ui.button(this, "Сохранить", Ui.ACCENT, Color.BLACK);
        card.addView(save, Ui.lp(this, 14));
        root.addView(card, Ui.lp(this, 16));
        bedB.setOnClickListener(v -> pickTime(true));
        wakeB.setOnClickListener(v -> pickTime(false));
        save.setOnClickListener(v -> {
            Store.saveSleep(this, Store.key(Calendar.getInstance()), bed, wake, q);
            Toast.makeText(this, "Сон сохранён", Toast.LENGTH_SHORT).show();
            CalWidget.update(this);
            recreate();
        });
        upd();

        // графики за 7 дней
        double[] sl = new double[7], kc = new double[7];
        String[] lb = new String[7];
        double sleepSum = 0, kSum = 0;
        int sN = 0, kN = 0;
        org.json.JSONObject d = Store.db(this);
        for (int i = 0; i < 7; i++) {
            Calendar c = Calendar.getInstance();
            c.add(Calendar.DAY_OF_YEAR, i - 6);
            String k = Store.key(c);
            lb[i] = new String[]{"вс", "пн", "вт", "ср", "чт", "пт", "сб"}[c.get(Calendar.DAY_OF_WEEK) - 1];
            int m = Store.sleepMin(Store.sleep(this, k));
            sl[i] = Math.round(m / 6.0) / 10.0;
            kc[i] = Math.round(Store.totals(Store.day(d, k))[0]);
            if (m > 0) { sleepSum += m; sN++; }
            if (kc[i] > 0) { kSum += kc[i]; kN++; }
        }
        LinearLayout c1 = Ui.card(this);
        c1.addView(Ui.label(this, "Сон за неделю, часы", 16, Ui.WHITE, true));
        c1.addView(Ui.label(this, sN == 0 ? "Пока нет записей" : "В среднем: " + Store.dur((int) (sleepSum / sN)) + " (цель " + Store.p(this).getInt("gs", 8) + " ч)", 12, Ui.DIM, false), Ui.lp(this, 2));
        BarChart ch1 = new BarChart(this);
        c1.addView(ch1, new LinearLayout.LayoutParams(-1, Ui.dp(this, 170)));
        ch1.set(sl, lb, Store.p(this).getInt("gs", 8), Ui.ACCENT);
        root.addView(c1, Ui.lp(this, 16));

        LinearLayout c2 = Ui.card(this);
        c2.addView(Ui.label(this, "Калории за неделю", 16, Ui.WHITE, true));
        c2.addView(Ui.label(this, kN == 0 ? "Пока нет записей" : "В среднем: " + Math.round(kSum / kN) + " ккал (цель " + Math.round(Store.goals(this)[0]) + ")", 12, Ui.DIM, false), Ui.lp(this, 2));
        BarChart ch2 = new BarChart(this);
        c2.addView(ch2, new LinearLayout.LayoutParams(-1, Ui.dp(this, 170)));
        ch2.set(kc, lb, Store.goals(this)[0], Store.C_C);
        root.addView(c2, Ui.lp(this, 12));
        setContentView(sv);
    }
}
