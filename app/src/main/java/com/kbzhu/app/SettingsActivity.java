package com.kbzhu.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class SettingsActivity extends Activity {
    private LinearLayout root;

    private void chips(String title, final String key, String[] names, int def) {
        root.addView(Ui.label(this, title, 13, Ui.DIM, true), Ui.lp(this, 14));
        android.widget.HorizontalScrollView hs = new android.widget.HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout r = new LinearLayout(this);
        hs.addView(r);
        int cur = Store.p(this).getInt(key, def);
        for (int i = 0; i < names.length; i++) {
            final int k = i;
            TextView c = Ui.chip(this, names[i], cur == i);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
            p.rightMargin = Ui.dp(this, 8);
            r.addView(c, p);
            c.setOnClickListener(v -> { Store.p(this).edit().putInt(key, k).apply(); recreate(); });
        }
        root.addView(hs, Ui.lp(this, 6));
    }

    private void value(String label, final String key, final boolean isFloat, double def, String unit) {
        LinearLayout r = Ui.card(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        double v = isFloat ? Store.p(this).getFloat(key, (float) def) : Store.p(this).getInt(key, (int) def);
        r.addView(Ui.label(this, label, 15, Ui.WHITE, true), new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(Ui.label(this, Store.fmt(v) + " " + unit, 15, Ui.ACCENT, true));
        root.addView(r, Ui.lp(this, 8));
        final double fv = v;
        r.setOnClickListener(x -> Ui.input(this, label, Store.fmt(fv), t -> {
            try {
                double n = Double.parseDouble(t.replace(',', '.'));
                if (isFloat) Store.p(this).edit().putFloat(key, (float) n).apply(); else Store.p(this).edit().putInt(key, (int) Math.round(n)).apply();
            } catch (Exception ignored) { }
            recreate();
        }));
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        ScrollView sv = new ScrollView(this);
        root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "⚙ Настройки", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));

        root.addView(Ui.label(this, "Профиль и расчёт цели", 18, Ui.WHITE, true), Ui.lp(this, 20));
        chips("Пол", "sex", new String[]{"Мужской", "Женский"}, Store.p(this).getBoolean("male", true) ? 0 : 1);
        value("Возраст", "age", false, 25, "лет");
        value("Рост", "height", false, 175, "см");
        value("Вес", "weight", true, 70, "кг");
        chips("Активность", "act", new String[]{"Минимальная", "Лёгкая", "Средняя", "Высокая", "Очень высокая"}, 1);
        chips("Цель", "aim", new String[]{"Похудение", "Поддержание", "Набор массы"}, 1);
        Store.p(this).edit().putBoolean("male", Store.p(this).getInt("sex", 0) == 0).apply();
        Button calc = Ui.button(this, "✨ Рассчитать КБЖУ автоматически", Ui.ACCENT, Color.BLACK);
        root.addView(calc, Ui.lp(this, 14));
        calc.setOnClickListener(v -> { Store.calc(this); recreate(); });

        root.addView(Ui.label(this, "Ваши цели на день", 18, Ui.WHITE, true), Ui.lp(this, 22));
        value("Калории", "gk", false, 2200, "ккал");
        value("Белки", "gb", false, 130, "г");
        value("Жиры", "gj", false, 70, "г");
        value("Углеводы", "gu", false, 250, "г");
        value("Сон", "gs", false, 8, "ч");

        root.addView(Ui.label(this, "Оформление приложения и виджета", 18, Ui.WHITE, true), Ui.lp(this, 22));
        LinearLayout tr = new LinearLayout(this);
        Button d = Ui.button(this, "🌙 Тёмная", Ui.dark ? Ui.ACCENT : Ui.SOFT, Ui.dark ? Color.BLACK : Ui.WHITE);
        Button l = Ui.button(this, "☀ Светлая", !Ui.dark ? Ui.ACCENT : Ui.SOFT, !Ui.dark ? Color.BLACK : Ui.WHITE);
        tr.addView(d, new LinearLayout.LayoutParams(0, -2, 1));
        tr.addView(l, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(tr, Ui.lp(this, 10));
        d.setOnClickListener(v -> { Store.p(this).edit().putBoolean("dark", true).apply(); CalWidget.update(this); recreate(); });
        l.setOnClickListener(v -> { Store.p(this).edit().putBoolean("dark", false).apply(); CalWidget.update(this); recreate(); });
        LinearLayout cr = new LinearLayout(this);
        int cur = Store.p(this).getInt("accent", 0);
        for (int i = 0; i < Ui.ACCENTS.length; i++) {
            final int k = i;
            Button c = new Button(this);
            c.setBackground(Ui.shape(this, Ui.ACCENTS[i], 14));
            c.setStateListAnimator(null);
            c.setText(i == cur ? "✓" : "");
            c.setTextColor(Color.BLACK);
            Ui.press(c);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1);
            p.rightMargin = Ui.dp(this, 4);
            cr.addView(c, p);
            c.setOnClickListener(v -> { Store.p(this).edit().putInt("accent", k).apply(); CalWidget.update(this); recreate(); });
        }
        root.addView(cr, Ui.lp(this, 10));

        Button pin = Ui.button(this, "Добавить виджет на рабочий стол (4×2)", Ui.SOFT, Ui.WHITE);
        root.addView(pin, Ui.lp(this, 22));
        pin.setOnClickListener(v -> {
            try {
                android.appwidget.AppWidgetManager am = android.appwidget.AppWidgetManager.getInstance(this);
                if (android.os.Build.VERSION.SDK_INT >= 26 && am.isRequestPinAppWidgetSupported()) {
                    am.requestPinAppWidget(new android.content.ComponentName(this, CalWidget.class), null, null);
                    return;
                }
            } catch (Exception ignored) { }
            android.widget.Toast.makeText(this, "Удерживайте пустое место на рабочем столе → Виджеты → Калории", android.widget.Toast.LENGTH_LONG).show();
        });
        setContentView(sv);
    }
}
