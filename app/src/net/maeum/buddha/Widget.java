package net.maeum.buddha;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.RemoteViews;
import java.lang.reflect.Method;
import java.util.TimeZone;

public class Widget extends AppWidgetProvider {
    static final String NEXT = "net.maeum.buddha.NEXT";
    static final String TICK = "net.maeum.buddha.TICK";
    static final int IMMUTABLE = 0x04000000; // PendingIntent.FLAG_IMMUTABLE (API 23)
    static final String HOST_CATEGORY = "appWidgetCategory"; // AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY (API 17); 2 = lock screen

    static final int LAYOUT = 0x7f020000, ID_BODY = 0x7f050000, ID_TEXT = 0x7f050001, ID_SRC = 0x7f050002, ID_NEXT = 0x7f050003;

    @Override public void onReceive(Context c, Intent i) {
        String a = i.getAction();
        if (NEXT.equals(a)) {
            Quotes.setToday(c, Quotes.another(c, Quotes.todayIndex(c)));
            refreshAll(c);
        } else if (TICK.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) || "android.intent.action.TIMEZONE_CHANGED".equals(a)) {
            refreshAll(c);
        } else {
            super.onReceive(c, i);
        }
    }

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) render(c, m, id);
        schedule(c);
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle o) {
        render(c, m, id);
    }

    @Override public void onDisabled(Context c) {
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(tick(c));
    }

    public static void refreshAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, Widget.class));
        for (int id : ids) render(c, m, id);
        if (ids.length > 0) schedule(c);
    }

    static void render(Context c, AppWidgetManager m, int id) {
        int idx = Quotes.todayIndex(c);
        Quotes.Q q = Quotes.all(c).get(idx);
        int w = 0, h = 0, cat = 1;
        try { // portrait: width = MIN_WIDTH, height = MAX_HEIGHT
            Bundle o = m.getAppWidgetOptions(id);
            w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0);
            h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            cat = o.getInt(HOST_CATEGORY, 1);
        } catch (Exception e) {}
        // On the lock screen (category 2) or when resized tall, let the saying grow.
        boolean big = (cat & 2) != 0 || h >= 120;
        int[] f = Pick.fit(q.text.length(), w, h, L.EM, big);
        RemoteViews v = new RemoteViews(c.getPackageName(), LAYOUT);
        v.setTextViewText(ID_TEXT, q.text);
        v.setTextViewTextSize(ID_TEXT, TypedValue.COMPLEX_UNIT_SP, f[0] / 10f);
        v.setInt(ID_TEXT, "setMaxLines", f[1]);
        v.setTextViewText(ID_SRC, (q.buddha() ? L.BUDDHA_PREFIX : "") + q.source);
        v.setTextViewTextSize(ID_SRC, TypedValue.COMPLEX_UNIT_SP, f[0] >= 180 ? 12f : 10f);

        Intent open = new Intent(c, Main.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        open.putExtra("q", idx);
        v.setOnClickPendingIntent(ID_BODY, PendingIntent.getActivity(c, 1, open, PendingIntent.FLAG_UPDATE_CURRENT | IMMUTABLE));

        Intent next = new Intent(c, Widget.class).setAction(NEXT);
        v.setOnClickPendingIntent(ID_NEXT, PendingIntent.getBroadcast(c, 2, next, PendingIntent.FLAG_UPDATE_CURRENT | IMMUTABLE));
        m.updateAppWidget(id, v);
    }

    static PendingIntent tick(Context c) {
        Intent t = new Intent(c, Widget.class).setAction(TICK);
        return PendingIntent.getBroadcast(c, 3, t, PendingIntent.FLAG_UPDATE_CURRENT | IMMUTABLE);
    }

    /** Wake shortly after the next local midnight to show the new day's saying (no exact-alarm permission needed). */
    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        long now = System.currentTimeMillis();
        long at = Pick.nextMidnight(now, TimeZone.getDefault().getOffset(now)) + 15000L;
        PendingIntent pi = tick(c);
        try {
            Method m = AlarmManager.class.getMethod("setAndAllowWhileIdle", int.class, long.class, PendingIntent.class);
            m.invoke(am, AlarmManager.RTC_WAKEUP, at, pi);
        } catch (Exception e) {
            am.set(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }
}
