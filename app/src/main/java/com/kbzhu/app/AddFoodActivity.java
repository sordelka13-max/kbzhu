package com.kbzhu.app;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AddFoodActivity extends Activity {
    private int meal;
    private String key;
    private EditText q;
    private LinearLayout results, mealRow;
    private List<String[]> online = new ArrayList<>();
    private String onlineMsg = "";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        meal = getIntent().getIntExtra("meal", Store.mealNow());
        key = getIntent().getStringExtra("key");
        if (key == null) key = Store.key(java.util.Calendar.getInstance());
        LinearLayout root = Ui.page(this);
        root.addView(Ui.label(this, "Добавить еду", 24, Ui.WHITE, true));
        mealRow = new LinearLayout(this);
        root.addView(mealRow, Ui.lp(this, 10));
        drawMeals();
        q = Ui.edit(this, "", false);
        q.setHint("🔍 Поиск: курица, борщ, творог…");
        root.addView(q, Ui.lp(this, 10));
        LinearLayout act = new LinearLayout(this);
        Button mine = Ui.small(this, "+ Свой продукт", Ui.SOFT, Ui.WHITE), fast = Ui.small(this, "⚡ Быстро", Ui.SOFT, Ui.WHITE);
        act.addView(mine);
        LinearLayout.LayoutParams fl = new LinearLayout.LayoutParams(-2, -2);
        fl.leftMargin = Ui.dp(this, 8);
        act.addView(fast, fl);
        root.addView(act, Ui.lp(this, 8));
        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        ScrollView sv = new ScrollView(this);
        sv.addView(results);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        mine.setOnClickListener(v -> customDialog());
        fast.setOnClickListener(v -> quickDialog());
        q.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b2, int c) { }
            public void onTextChanged(CharSequence s, int a, int b2, int c) { online.clear(); onlineMsg = ""; refresh(); }
            public void afterTextChanged(Editable s) { }
        });
        setContentView(root);
        refresh();
    }

    private void drawMeals() {
        mealRow.removeAllViews();
        for (int i = 0; i < 4; i++) {
            final int k = i;
            TextView c = Ui.chip(this, Store.ICONS[i] + " " + Store.MEALS[i], meal == i);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.rightMargin = Ui.dp(this, 4);
            c.setGravity(Gravity.CENTER);
            c.setPadding(Ui.dp(this, 2), Ui.dp(this, 8), Ui.dp(this, 2), Ui.dp(this, 8));
            c.setTextSize(11);
            mealRow.addView(c, p);
            c.setOnClickListener(v -> { meal = k; drawMeals(); });
        }
    }

    private void row(final String[] f, boolean web) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, Ui.dp(this, 9), 0, Ui.dp(this, 9));
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.addView(Ui.label(this, (web ? "🌐 " : "") + f[0], 15, Ui.WHITE, false));
        t.addView(Ui.label(this, "на 100 г:  " + f[1] + " ккал · Б " + f[2] + " · Ж " + f[3] + " · У " + f[4], 11, Ui.DIM, false));
        r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(Ui.label(this, "›", 20, Ui.ACCENT, true));
        results.addView(r);
        r.setOnClickListener(v -> portion(f));
    }

    private void refresh() {
        results.removeAllViews();
        String f = q.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<String[]> all = Store.foods(this), shown = new ArrayList<>();
        if (f.isEmpty()) {
            for (String n : Store.p(this).getString("recent", "").split("\\|")) for (String[] x : all) if (x[0].equals(n)) { shown.add(x); break; }
            if (!shown.isEmpty()) results.addView(Ui.label(this, "Недавние", 13, Ui.DIM, true), Ui.lp(this, 6));
            else results.addView(Ui.label(this, "Начните вводить название — в базе " + all.size() + " продуктов и блюд, а ещё можно искать онлайн.", 13, Ui.DIM, false), Ui.lp(this, 6));
        } else {
            for (String[] x : all) if (x[0].toLowerCase(Locale.ROOT).startsWith(f)) shown.add(x);
            for (String[] x : all) if (!x[0].toLowerCase(Locale.ROOT).startsWith(f) && x[0].toLowerCase(Locale.ROOT).contains(f)) shown.add(x);
        }
        for (int i = 0; i < Math.min(40, shown.size()); i++) row(shown.get(i), false);
        if (f.length() >= 3) {
            for (String[] x : online) row(x, true);
            Button ob = Ui.small(this, onlineMsg.isEmpty() ? "🌐 Искать онлайн (Open Food Facts)" : onlineMsg, Ui.SOFT, Ui.WHITE);
            results.addView(ob, Ui.lp(this, 12));
            ob.setOnClickListener(v -> searchOnline(f));
        }
    }

    private void searchOnline(final String f) {
        onlineMsg = "Ищу…";
        refresh();
        new Thread(() -> {
            List<String[]> out = new ArrayList<>();
            String msg = "";
            try {
                HttpURLConnection h = (HttpURLConnection) new URL("https://world.openfoodfacts.org/cgi/search.pl?search_simple=1&action=process&json=1&page_size=25&fields=product_name,brands,nutriments&search_terms=" + URLEncoder.encode(f, "UTF-8")).openConnection();
                h.setRequestProperty("User-Agent", "KbzhuApp/1.0 (Android)");
                h.setConnectTimeout(9000);
                h.setReadTimeout(9000);
                InputStream in = h.getInputStream();
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
                JSONArray ps = new JSONObject(o.toString("UTF-8")).optJSONArray("products");
                for (int i = 0; ps != null && i < ps.length(); i++) {
                    JSONObject p = ps.getJSONObject(i), nu = p.optJSONObject("nutriments");
                    String name = p.optString("product_name").trim();
                    if (name.isEmpty() || nu == null) continue;
                    double k = nu.optDouble("energy-kcal_100g", -1);
                    if (k < 0) k = nu.optDouble("energy_100g", -1) / 4.184;
                    if (k < 0) continue;
                    String br = p.optString("brands").split(",")[0].trim();
                    out.add(new String[]{br.isEmpty() ? name : name + " (" + br + ")", Store.fmt(Math.round(k)), Store.fmt(Math.round(nu.optDouble("proteins_100g") * 10) / 10.0),
                            Store.fmt(Math.round(nu.optDouble("fat_100g") * 10) / 10.0), Store.fmt(Math.round(nu.optDouble("carbohydrates_100g") * 10) / 10.0)});
                }
                if (out.isEmpty()) msg = "Ничего не найдено. Искать снова";
            } catch (Exception e) { msg = "Нет связи. Повторить"; }
            final String fm = msg;
            runOnUiThread(() -> { online = out; onlineMsg = fm; refresh(); });
        }).start();
    }

    private void portion(final String[] f) {
        final double k = Double.parseDouble(f[1]), pr = Double.parseDouble(f[2]), fa = Double.parseDouble(f[3]), ca = Double.parseDouble(f[4]);
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, f[0], 18, Ui.WHITE, true));
        final EditText g = Ui.edit(this, "100", true);
        l.addView(g, Ui.lp(this, 12));
        LinearLayout chips = new LinearLayout(this);
        for (final int v : new int[]{50, 100, 150, 200, 300}) {
            TextView c = Ui.chip(this, String.valueOf(v), false);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
            p.rightMargin = Ui.dp(this, 6);
            chips.addView(c, p);
            c.setOnClickListener(x -> g.setText(String.valueOf(v)));
        }
        l.addView(chips, Ui.lp(this, 10));
        final TextView pv = Ui.label(this, "", 15, Ui.ACCENT, true);
        l.addView(pv, Ui.lp(this, 14));
        Button ok = Ui.button(this, "Добавить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(this, 14));
        final Dialog d = Ui.dialog(this, l);
        final Runnable upd = () -> {
            double w = 0;
            try { w = Double.parseDouble(g.getText().toString().replace(',', '.')); } catch (Exception ignored) { }
            pv.setText(Math.round(k * w / 100) + " ккал · Б " + Store.fmt(Math.round(pr * w / 10) / 10.0) + " · Ж " + Store.fmt(Math.round(fa * w / 10) / 10.0) + " · У " + Store.fmt(Math.round(ca * w / 10) / 10.0));
        };
        g.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { upd.run(); }
            public void afterTextChanged(Editable s) { }
        });
        upd.run();
        ok.setOnClickListener(v -> {
            double w;
            try { w = Double.parseDouble(g.getText().toString().replace(',', '.')); } catch (Exception e) { return; }
            if (w <= 0) return;
            Store.add(this, key, meal, f[0], w, k * w / 100, pr * w / 100, fa * w / 100, ca * w / 100);
            d.dismiss();
            Toast.makeText(this, "✓ Добавлено в «" + Store.MEALS[meal] + "»", Toast.LENGTH_SHORT).show();
            CalWidget.update(this);
        });
    }

    private EditText num(LinearLayout l, String label) {
        l.addView(Ui.label(this, label, 12, Ui.DIM, false), Ui.lp(this, 8));
        EditText e = Ui.edit(this, "", true);
        l.addView(e, Ui.lp(this, 2));
        return e;
    }

    private double val(EditText e) { try { return Double.parseDouble(e.getText().toString().replace(',', '.')); } catch (Exception x) { return 0; } }

    private void customDialog() {
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, "Свой продукт (на 100 г)", 18, Ui.WHITE, true));
        final EditText n = Ui.edit(this, q.getText().toString(), false);
        l.addView(n, Ui.lp(this, 10));
        final EditText k = num(l, "Калории, ккал"), b = num(l, "Белки, г"), j = num(l, "Жиры, г"), u = num(l, "Углеводы, г");
        Button ok = Ui.button(this, "Сохранить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(this, 14));
        ScrollView sv = new ScrollView(this);
        sv.addView(l);
        final Dialog d = Ui.dialog(this, sv);
        ok.setOnClickListener(v -> {
            String name = n.getText().toString().trim();
            if (name.isEmpty()) return;
            Store.addCustom(this, name, val(k), val(b), val(j), val(u));
            d.dismiss();
            q.setText(name);
        });
    }

    private void quickDialog() {
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, "Быстрая запись (на всю порцию)", 18, Ui.WHITE, true));
        final EditText n = Ui.edit(this, "Быстрая запись", false);
        l.addView(n, Ui.lp(this, 10));
        final EditText k = num(l, "Калории, ккал"), b = num(l, "Белки, г (необязательно)"), j = num(l, "Жиры, г (необязательно)"), u = num(l, "Углеводы, г (необязательно)");
        Button ok = Ui.button(this, "Добавить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(this, 14));
        ScrollView sv = new ScrollView(this);
        sv.addView(l);
        final Dialog d = Ui.dialog(this, sv);
        ok.setOnClickListener(v -> {
            if (val(k) <= 0) return;
            Store.add(this, key, meal, n.getText().toString().trim().isEmpty() ? "Быстрая запись" : n.getText().toString().trim(), 0, val(k), val(b), val(j), val(u));
            d.dismiss();
            Toast.makeText(this, "✓ Добавлено", Toast.LENGTH_SHORT).show();
            CalWidget.update(this);
        });
    }
}
