package com.kbzhu.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.widget.RemoteViews;
import org.json.JSONObject;
import java.util.Calendar;

public class CalWidget extends AppWidgetProvider {
    static final String ACTION_REFRESH = "com.kbzhu.app.REFRESH", ACTION_QUICK = "com.kbzhu.app.QUICK";
    static final int[] BTN = {R.id.w_b0, R.id.w_b1, R.id.w_b2, R.id.w_b3};

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) { update(c); }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        String a = i.getAction();
        if (ACTION_QUICK.equals(a)) {
            int k = i.getIntExtra("k", 0);
            if (k > 0) Store.add(c, Store.key(Calendar.getInstance()), Store.mealNow(), "Быстро +" + k + " ккал", 0, k, 0, 0, 0);
            update(c);
        } else if (ACTION_REFRESH.equals(a) || Intent.ACTION_BOOT_COMPLETED.equals(a) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)) update(c);
    }

    static Bitmap button(String text, boolean primary) {
        Bitmap b = Bitmap.createBitmap(220, 64, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(primary ? Ui.ACCENT : Ui.SOFT);
        cv.drawRoundRect(new RectF(0, 0, 220, 64), 32, 32, p);
        p.setColor(primary ? 0xFF000000 : Ui.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(30);
        cv.drawText(text, 110, 42, p);
        return b;
    }

    static Bitmap top(Context c) {
        JSONObject d = Store.db(c);
        String key = Store.key(Calendar.getInstance());
        double[] t = Store.totals(Store.day(d, key)), g = Store.goals(c);
        Bitmap b = Bitmap.createBitmap(880, 200, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        RectF r = new RectF(22, 22, 178, 178);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(20);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(Ui.SOFT);
        cv.drawArc(r, 0, 360, false, p);
        double left = g[0] - t[0];
        p.setColor(left < 0 ? 0xFFFF6B6B : Ui.ACCENT);
        if (t[0] > 0) cv.drawArc(r, -90, (float) (360 * Math.min(1, t[0] / Math.max(1, g[0]))), false, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setColor(Ui.WHITE);
        p.setTextSize(left >= 1000 ? 46 : 52);
        cv.drawText(left >= 0 ? String.valueOf(Math.round(left)) : "+" + Math.round(-left), 100, 108, p);
        p.setTypeface(Typeface.DEFAULT);
        p.setColor(Ui.DIM);
        p.setTextSize(26);
        cv.drawText(left >= 0 ? "осталось" : "перебор", 100, 142, p);
        String[] nm = {"Белки", "Жиры", "Углеводы"};
        int[] col = {Store.C_P, Store.C_F, Store.C_C};
        for (int i = 0; i < 3; i++) {
            float y = 24 + i * 58;
            p.setTextAlign(Paint.Align.LEFT);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setColor(Ui.WHITE);
            p.setTextSize(28);
            cv.drawText(nm[i], 230, y + 26, p);
            p.setTextAlign(Paint.Align.RIGHT);
            p.setTypeface(Typeface.DEFAULT);
            p.setColor(Ui.DIM);
            cv.drawText(Math.round(t[i + 1]) + "/" + Math.round(g[i + 1]) + " г", 640, y + 26, p);
            p.setColor(Ui.SOFT);
            cv.drawRoundRect(new RectF(230, y + 34, 640, y + 46), 6, 6, p);
            p.setColor(t[i + 1] > g[i + 1] ? 0xFFFF6B6B : col[i]);
            cv.drawRoundRect(new RectF(230, y + 34, 230 + (float) (410 * Math.min(1, t[i + 1] / Math.max(1, g[i + 1]))), y + 46), 6, 6, p);
        }
        p.setTextAlign(Paint.Align.CENTER);
        p.setStyle(Paint.Style.FILL);
        p.setTypeface(Typeface.DEFAULT);
        p.setTextSize(44);
        cv.drawText("😴", 770, 70, p);
        int sm = Store.sleepMin(Store.sleep(c, key));
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setColor(Ui.WHITE);
        p.setTextSize(sm > 0 ? 36 : 40);
        cv.drawText(sm > 0 ? Store.dur(sm) : "—", 770, 124, p);
        p.setTypeface(Typeface.DEFAULT);
        p.setColor(Ui.DIM);
        p.setTextSize(24);
        cv.drawText("сон", 770, 160, p);
        return b;
    }

    static void update(Context c) {
        try {
            Ui.load(c);
            RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.cal_widget);
            rv.setInt(R.id.w_root, "setBackgroundResource", Ui.dark ? R.drawable.bg_widget : R.drawable.bg_widget_light);
            rv.setImageViewBitmap(R.id.w_top, top(c));
            rv.setOnClickPendingIntent(R.id.w_root, PendingIntent.getActivity(c, 1, new Intent(c, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            rv.setImageViewBitmap(BTN[0], button("＋ Еда", true));
            rv.setOnClickPendingIntent(BTN[0], PendingIntent.getActivity(c, 2, new Intent(c, AddFoodActivity.class)
                    .putExtra("meal", Store.mealNow()).putExtra("key", Store.key(Calendar.getInstance())), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            int[] q = {100, 250, 500};
            for (int i = 0; i < 3; i++) {
                rv.setImageViewBitmap(BTN[i + 1], button("+" + q[i], false));
                rv.setOnClickPendingIntent(BTN[i + 1], PendingIntent.getBroadcast(c, 10 + i,
                        new Intent(c, CalWidget.class).setAction(ACTION_QUICK).putExtra("k", q[i]).setData(Uri.parse("kbzhu://quick/" + q[i])),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            }
            AppWidgetManager am = AppWidgetManager.getInstance(c);
            for (int id : am.getAppWidgetIds(new ComponentName(c, CalWidget.class))) am.updateAppWidget(id, rv);
            Calendar n = Calendar.getInstance();
            n.add(Calendar.DAY_OF_YEAR, 1);
            n.set(Calendar.HOUR_OF_DAY, 0); n.set(Calendar.MINUTE, 0); n.set(Calendar.SECOND, 10);
            AlarmManager al = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (al != null) al.setAndAllowWhileIdle(AlarmManager.RTC, n.getTimeInMillis(), PendingIntent.getBroadcast(c, 3,
                    new Intent(c, CalWidget.class).setAction(ACTION_REFRESH), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        } catch (Exception ignored) { }
    }
}
