package com.kbzhu.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private final Calendar cur = Calendar.getInstance();

    @Override
    protected void onResume() {
        super.onResume();
        Ui.init(this);
        build();
        CalWidget.update(this);
    }

    private void macro(LinearLayout parent, String name, double v, double g, int color) {
        LinearLayout r = new LinearLayout(this);
        r.addView(Ui.label(this, name, 13, Ui.WHITE, true), new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(Ui.label(this, Store.fmt(Math.round(v)) + " / " + Store.fmt(g) + " г", 12, Ui.DIM, false));
        parent.addView(r, Ui.lp(this, 8));
        parent.addView(Ui.bar(this, g <= 0 ? 0 : v / g, color), Ui.lp(this, 3));
    }

    private void build() {
        final JSONObject d = Store.db(this);
        final String key = Store.key(cur);
        final JSONArray day = Store.day(d, key);
        double[] t = Store.totals(day), g = Store.goals(this);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        int idx = 0;

        // дата
        LinearLayout hd = new LinearLayout(this);
        hd.setGravity(Gravity.CENTER_VERTICAL);
        TextView prev = Ui.label(this, "‹", 30, Ui.ACCENT, true), next = Ui.label(this, "›", 30, Ui.ACCENT, true);
        for (TextView x : new TextView[]{prev, next}) { x.setPadding(Ui.dp(this, 14), 0, Ui.dp(this, 14), 0); Ui.press(x); }
        boolean today = key.equals(Store.key(Calendar.getInstance()));
        TextView title = Ui.label(this, today ? "Сегодня" : new SimpleDateFormat("EEE, d MMM", new Locale("ru")).format(cur.getTime()), 26, Ui.WHITE, true);
        title.setGravity(Gravity.CENTER);
        hd.addView(prev);
        hd.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        hd.addView(next);
        root.addView(hd);
        prev.setOnClickListener(v -> { cur.add(Calendar.DAY_OF_YEAR, -1); build(); });
        next.setOnClickListener(v -> { cur.add(Calendar.DAY_OF_YEAR, 1); build(); });

        // калории
        LinearLayout card = Ui.card(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        RingView ring = new RingView(this);
        card.addView(ring, new LinearLayout.LayoutParams(Ui.dp(this, 120), Ui.dp(this, 120)));
        double left = g[0] - t[0];
        ring.set((float) (t[0] / Math.max(1, g[0])), left >= 0 ? String.valueOf(Math.round(left)) : "+" + Math.round(-left), left >= 0 ? "осталось" : "перебор");
        LinearLayout mx = new LinearLayout(this);
        mx.setOrientation(LinearLayout.VERTICAL);
        mx.setPadding(Ui.dp(this, 16), 0, 0, 0);
        mx.addView(Ui.label(this, Math.round(t[0]) + " ккал", 20, Ui.WHITE, true));
        mx.addView(Ui.label(this, "из " + Math.round(g[0]), 12, Ui.DIM, false));
        macro(mx, "Белки", t[1], g[1], Store.C_P);
        macro(mx, "Жиры", t[2], g[2], Store.C_F);
        macro(mx, "Углеводы", t[3], g[3], Store.C_C);
        card.addView(mx, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(card, Ui.lp(this, 14));
        Ui.fadeIn(card, idx++);

        // сон
        JSONObject sl = Store.sleep(this, key);
        LinearLayout sc = Ui.card(this);
        sc.setOrientation(LinearLayout.HORIZONTAL);
        sc.setGravity(Gravity.CENTER_VERTICAL);
        sc.addView(Ui.label(this, "😴", 26, Ui.WHITE, false));
        LinearLayout st = new LinearLayout(this);
        st.setOrientation(LinearLayout.VERTICAL);
        st.setPadding(Ui.dp(this, 12), 0, 0, 0);
        int sm = Store.sleepMin(sl);
        st.addView(Ui.label(this, sl == null ? "Сон не записан" : "Сон: " + Store.dur(sm), 15, Ui.WHITE, true));
        int q = sl == null ? 0 : sl.optInt("q");
        st.addView(Ui.label(this, sl == null ? "нажмите, чтобы записать" : sl.optString("bed") + " → " + sl.optString("wake") + "   " + "★★★★★".substring(0, q) + "☆☆☆☆☆".substring(0, 5 - q), 12, Ui.DIM, false));
        sc.addView(st, new LinearLayout.LayoutParams(0, -2, 1));
        sc.addView(Ui.label(this, "›", 22, Ui.ACCENT, true));
        root.addView(sc, Ui.lp(this, 12));
        Ui.fadeIn(sc, idx++);
        sc.setOnClickListener(v -> startActivity(new Intent(this, SleepActivity.class)));

        // приёмы пищи
        for (int m = 0; m < 4; m++) {
            final int meal = m;
            LinearLayout mc = Ui.card(this);
            LinearLayout mh = new LinearLayout(this);
            mh.setGravity(Gravity.CENTER_VERTICAL);
            double mk = 0;
            for (int i = 0; i < day.length(); i++) if (day.optJSONObject(i).optInt("m") == m) mk += day.optJSONObject(i).optDouble("k");
            mh.addView(Ui.label(this, Store.ICONS[m] + " " + Store.MEALS[m], 16, Ui.WHITE, true), new LinearLayout.LayoutParams(0, -2, 1));
            mh.addView(Ui.label(this, Math.round(mk) + " ккал", 13, Ui.DIM, false));
            TextView plus = Ui.chip(this, "＋", true);
            LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(-2, -2);
            pl.leftMargin = Ui.dp(this, 10);
            mh.addView(plus, pl);
            mc.addView(mh);
            plus.setOnClickListener(v -> startActivity(new Intent(this, AddFoodActivity.class).putExtra("meal", meal).putExtra("key", key)));
            for (int i = 0; i < day.length(); i++) {
                final int ei = i;
                final JSONObject e = day.optJSONObject(i);
                if (e.optInt("m") != m) continue;
                LinearLayout r = new LinearLayout(this);
                r.setGravity(Gravity.CENTER_VERTICAL);
                r.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 4));
                LinearLayout nm = new LinearLayout(this);
                nm.setOrientation(LinearLayout.VERTICAL);
                nm.addView(Ui.label(this, e.optString("n"), 14, Ui.WHITE, false));
                nm.addView(Ui.label(this, (e.optDouble("g") > 0 ? Store.fmt(e.optDouble("g")) + " г · " : "") + "Б " + Store.fmt(Math.round(e.optDouble("b"))) + " · Ж " + Store.fmt(Math.round(e.optDouble("j"))) + " · У " + Store.fmt(Math.round(e.optDouble("u"))), 11, Ui.DIM, false));
                r.addView(nm, new LinearLayout.LayoutParams(0, -2, 1));
                r.addView(Ui.label(this, Math.round(e.optDouble("k")) + "", 15, Ui.ACCENT, true));
                mc.addView(r);
                r.setOnLongClickListener(v -> {
                    Ui.confirm(this, "Удалить «" + e.optString("n") + "»?", "Удалить", () -> { day.remove(ei); Store.save(this, d); build(); CalWidget.update(this); });
                    return true;
                });
            }
            root.addView(mc, Ui.lp(this, 12));
            Ui.fadeIn(mc, idx++);
        }
        root.addView(Ui.label(this, "Совет: удерживайте запись, чтобы удалить её", 11, Ui.DIM, false), Ui.lp(this, 8));

        LinearLayout acts = new LinearLayout(this);
        Button wk = Ui.button(this, "😴 Сон и неделя", Ui.SOFT, Ui.WHITE), st2 = Ui.button(this, "⚙ Настройки", Ui.SOFT, Ui.WHITE);
        acts.addView(wk, new LinearLayout.LayoutParams(0, -2, 1));
        acts.addView(st2, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(acts, Ui.lp(this, 14));
        wk.setOnClickListener(v -> startActivity(new Intent(this, SleepActivity.class)));
        st2.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        setContentView(sv);
    }
}
