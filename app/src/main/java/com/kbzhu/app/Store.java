package com.kbzhu.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

final class Store {
    static final String[] MEALS = {"Завтрак", "Обед", "Ужин", "Перекус"};
    static final String[] ICONS = {"🍳", "🍲", "🍝", "🍎"};
    static final int C_P = 0xFF4DA3FF, C_F = 0xFFFFB84D, C_C = 0xFF32D74B;
    private static List<String[]> builtin;

    static SharedPreferences p(Context c) { return c.getSharedPreferences("kbzhu", Context.MODE_PRIVATE); }

    static void put(JSONObject o, String k, Object v) { try { o.put(k, v); } catch (Exception ignored) { } }

    static JSONObject db(Context c) {
        try { String s = p(c).getString("db", null); if (s != null) return new JSONObject(s); } catch (Exception ignored) { }
        return new JSONObject();
    }

    static void save(Context c, JSONObject d) { p(c).edit().putString("db", d.toString()).apply(); }

    static JSONObject obj(JSONObject d, String k) {
        JSONObject o = d.optJSONObject(k);
        if (o == null) { o = new JSONObject(); put(d, k, o); }
        return o;
    }

    static JSONArray arr(JSONObject d, String k) {
        JSONArray a = d.optJSONArray(k);
        if (a == null) { a = new JSONArray(); put(d, k, a); }
        return a;
    }

    static String key(Calendar c) {
        return String.format(Locale.US, "%04d%02d%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    static JSONArray day(JSONObject d, String key) { return arr(obj(d, "log"), key); }

    static double[] totals(JSONArray a) {
        double[] t = new double[4];
        for (int i = 0; i < a.length(); i++) {
            JSONObject e = a.optJSONObject(i);
            if (e == null) continue;
            t[0] += e.optDouble("k"); t[1] += e.optDouble("b"); t[2] += e.optDouble("j"); t[3] += e.optDouble("u");
        }
        return t;
    }

    static double[] goals(Context c) {
        SharedPreferences s = p(c);
        return new double[]{s.getInt("gk", 2200), s.getInt("gb", 130), s.getInt("gj", 70), s.getInt("gu", 250)};
    }

    static int mealNow() {
        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return h < 11 ? 0 : h < 16 ? 1 : h < 21 ? 2 : 3;
    }

    static String fmt(double v) { return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.US, "%.1f", v); }

    static void add(Context c, String key, int meal, String name, double g, double k, double b, double j, double u) {
        JSONObject d = db(c);
        JSONObject e = new JSONObject();
        put(e, "m", meal); put(e, "n", name); put(e, "g", g);
        put(e, "k", k); put(e, "b", b); put(e, "j", j); put(e, "u", u);
        day(d, key).put(e);
        String r = p(c).getString("recent", "");
        StringBuilder sb = new StringBuilder(name);
        int n = 1;
        for (String x : r.split("\\|")) { if (x.isEmpty() || x.equals(name) || n >= 14) continue; sb.append('|').append(x); n++; }
        p(c).edit().putString("recent", sb.toString()).apply();
        save(c, d);
    }

    static List<String[]> foods(Context c) {
        if (builtin == null) {
            builtin = new ArrayList<>();
            try {
                BufferedReader r = new BufferedReader(new InputStreamReader(c.getAssets().open("foods.txt"), "UTF-8"));
                String ln;
                while ((ln = r.readLine()) != null) { String[] x = ln.split(";"); if (x.length == 5) builtin.add(x); }
                r.close();
            } catch (Exception ignored) { }
        }
        List<String[]> all = new ArrayList<>(builtin);
        JSONArray cu = arr(db(c), "custom");
        for (int i = 0; i < cu.length(); i++) {
            JSONObject o = cu.optJSONObject(i);
            if (o != null) all.add(0, new String[]{o.optString("n"), fmt(o.optDouble("k")), fmt(o.optDouble("b")), fmt(o.optDouble("j")), fmt(o.optDouble("u"))});
        }
        return all;
    }

    static void addCustom(Context c, String n, double k, double b, double j, double u) {
        JSONObject d = db(c), o = new JSONObject();
        put(o, "n", n); put(o, "k", k); put(o, "b", b); put(o, "j", j); put(o, "u", u);
        arr(d, "custom").put(o);
        save(c, d);
    }

    // ---- сон ----
    static JSONObject sleep(Context c, String key) { return obj(db(c), "sleep").optJSONObject(key); }

    static int sleepMin(JSONObject s) {
        if (s == null) return 0;
        try {
            String[] a = s.optString("bed").split(":"), b = s.optString("wake").split(":");
            int bed = Integer.parseInt(a[0]) * 60 + Integer.parseInt(a[1]), wake = Integer.parseInt(b[0]) * 60 + Integer.parseInt(b[1]);
            int d = wake - bed;
            return d <= 0 ? d + 1440 : d;
        } catch (Exception e) { return 0; }
    }

    static void saveSleep(Context c, String key, String bed, String wake, int q) {
        JSONObject d = db(c), s = new JSONObject();
        put(s, "bed", bed); put(s, "wake", wake); put(s, "q", q);
        put(obj(d, "sleep"), key, s);
        save(c, d);
    }

    static String dur(int m) { return m <= 0 ? "—" : (m / 60) + "ч " + String.format(Locale.US, "%02d", m % 60) + "м"; }

    // ---- цели по формуле Миффлина — Сан Жеора ----
    static void calc(Context c) {
        SharedPreferences s = p(c);
        boolean male = s.getBoolean("male", true);
        int age = s.getInt("age", 25), h = s.getInt("height", 175), act = s.getInt("act", 1), aim = s.getInt("aim", 1);
        float w = s.getFloat("weight", 70f);
        double bmr = 10 * w + 6.25 * h - 5 * age + (male ? 5 : -161);
        double tdee = bmr * new double[]{1.2, 1.375, 1.55, 1.725, 1.9}[Math.max(0, Math.min(4, act))];
        double k = aim == 0 ? tdee * 0.85 : aim == 2 ? tdee * 1.1 : tdee;
        double pr = w * (aim == 0 ? 2.0 : 1.8), fat = w * 0.9, carb = Math.max(50, (k - pr * 4 - fat * 9) / 4);
        s.edit().putInt("gk", (int) Math.round(k)).putInt("gb", (int) Math.round(pr)).putInt("gj", (int) Math.round(fat)).putInt("gu", (int) Math.round(carb)).apply();
    }
}
