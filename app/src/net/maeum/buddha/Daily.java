package net.maeum.buddha;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Process;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Calendar;

/**
 * Once-a-day notification with today's saying (the same one the widget shows).
 * Settings live in prefs "noti": on (default true), min (minutes after midnight, default 8:00), last (day notified).
 * APIs newer than the API 16 compile jar are called by reflection.
 */
public class Daily extends BroadcastReceiver {
    static final String FIRE = "net.maeum.buddha.NOTIFY";
    static final String CHANNEL = "daily";
    static final String PERM = "android.permission.POST_NOTIFICATIONS";
    static final int NOTE_ID = 1, DEFAULT_MIN = 8 * 60;
    static final int IMMUTABLE = 0x04000000;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("noti", Context.MODE_PRIVATE); }
    static boolean on(Context c) { return prefs(c).getBoolean("on", true); }
    static int minute(Context c) { return prefs(c).getInt("min", DEFAULT_MIN); }

    static void setOn(Context c, boolean v) { prefs(c).edit().putBoolean("on", v).commit(); schedule(c); }
    static void setMinute(Context c, int m) {
        if (m < 0 || m >= 24 * 60) return;
        prefs(c).edit().putInt("min", m).commit(); schedule(c);
    }

    /** True when a notification can actually be shown (permission on Android 13+, and not blocked in system settings). */
    static boolean allowed(Context c) {
        if (Build.VERSION.SDK_INT >= 33
                && c.checkPermission(PERM, Process.myPid(), Process.myUid()) != PackageManager.PERMISSION_GRANTED) return false;
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            return (Boolean) NotificationManager.class.getMethod("areNotificationsEnabled").invoke(nm);
        } catch (Exception e) { return true; }
    }

    @Override public void onReceive(Context c, Intent i) {
        String a = i.getAction();
        if (FIRE.equals(a)) {
            long d = Quotes.today();
            if (on(c) && prefs(c).getLong("last", -1) != d) {
                show(c);
                prefs(c).edit().putLong("last", d).commit();
            }
            schedule(c);
        } else if (Intent.ACTION_BOOT_COMPLETED.equals(a) || "android.intent.action.MY_PACKAGE_REPLACED".equals(a)
                || Intent.ACTION_TIME_CHANGED.equals(a) || "android.intent.action.TIMEZONE_CHANGED".equals(a)) {
            schedule(c);
            Widget.refreshAll(c); // also restores the widget's midnight change after a restart
        }
    }

    static PendingIntent fire(Context c) {
        Intent t = new Intent(c, Daily.class).setAction(FIRE);
        return PendingIntent.getBroadcast(c, 10, t, PendingIntent.FLAG_UPDATE_CURRENT | IMMUTABLE);
    }

    /** Next time the notification is due: today at the chosen minute if not yet shown and still ahead, else tomorrow. */
    static long next(long now, int min, boolean shownToday) {
        Calendar k = Calendar.getInstance();
        k.setTimeInMillis(now);
        k.set(Calendar.HOUR_OF_DAY, min / 60);
        k.set(Calendar.MINUTE, min % 60);
        k.set(Calendar.SECOND, 0);
        k.set(Calendar.MILLISECOND, 0);
        if (shownToday || k.getTimeInMillis() <= now + 30000L) k.add(Calendar.DAY_OF_MONTH, 1);
        return k.getTimeInMillis();
    }

    static void schedule(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = fire(c);
        am.cancel(pi);
        if (!on(c)) return;
        long now = System.currentTimeMillis();
        long at = next(now, minute(c), prefs(c).getLong("last", -1) == Quotes.today());
        try { // a 10-minute window keeps it close to the chosen time without the exact-alarm permission
            Method m = AlarmManager.class.getMethod("setWindow", int.class, long.class, long.class, PendingIntent.class);
            m.invoke(am, AlarmManager.RTC_WAKEUP, at, 10 * 60 * 1000L, pi);
        } catch (Exception e) {
            am.set(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }

    static void show(Context c) {
        if (!allowed(c)) return;
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            Notification.Builder b;
            if (Build.VERSION.SDK_INT >= 26) {
                Class<?> chc = Class.forName("android.app.NotificationChannel");
                Object ch = chc.getConstructor(String.class, CharSequence.class, int.class).newInstance(CHANNEL, L.NOTI_CHANNEL, 3);
                NotificationManager.class.getMethod("createNotificationChannel", chc).invoke(nm, ch);
                b = Notification.Builder.class.getConstructor(Context.class, String.class).newInstance(c, CHANNEL);
            } else {
                b = new Notification.Builder(c);
            }
            int idx = Quotes.todayIndex(c);
            Quotes.Q q = Quotes.all(c).get(idx);
            String src = (q.buddha() ? L.BUDDHA_PREFIX : "") + q.source;
            Bitmap small = null;
            try { InputStream in = c.getAssets().open("ic_notify.png"); small = BitmapFactory.decodeStream(in); in.close(); } catch (Exception e) {}
            if (small != null) {
                Class<?> ic = Class.forName("android.graphics.drawable.Icon");
                Object icon = ic.getMethod("createWithBitmap", Bitmap.class).invoke(null, small);
                Notification.Builder.class.getMethod("setSmallIcon", ic).invoke(b, icon);
            } else {
                b.setSmallIcon(c.getApplicationInfo().icon);
            }
            try { b.setLargeIcon(BitmapFactory.decodeResource(c.getResources(), c.getApplicationInfo().icon)); } catch (Exception e) {}
            try { Notification.Builder.class.getMethod("setColor", int.class).invoke(b, 0xffb07a3f); } catch (Exception e) {}
            Intent open = new Intent(c, Main.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            open.putExtra("q", idx);
            b.setContentTitle(L.NOTI_TITLE)
             .setContentText(q.text)
             .setSubText(src)
             .setStyle(new Notification.BigTextStyle().bigText(q.text))
             .setContentIntent(PendingIntent.getActivity(c, 11, open, PendingIntent.FLAG_UPDATE_CURRENT | IMMUTABLE))
             .setAutoCancel(true);
            nm.notify(NOTE_ID, b.build());
        } catch (Exception e) {}
    }
}
