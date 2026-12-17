package net.maeum.buddha;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Random;
import java.util.TimeZone;

/** Sayings from assets/quotes.tsv: kind, theme, text, source, original. */
public final class Quotes {
    public static final class Q {
        public final String kind, theme, text, source, orig;
        Q(String[] p) { kind = p[0]; theme = p[1]; text = p[2]; source = p[3]; orig = p.length > 4 ? p[4] : ""; }
        public boolean buddha() { return "B".equals(kind); }
    }

    private static ArrayList<Q> all;

    public static synchronized ArrayList<Q> all(Context c) {
        if (all != null) return all;
        ArrayList<Q> list = new ArrayList<Q>();
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(c.getAssets().open("quotes.tsv"), "UTF-8"));
            String line;
            while ((line = r.readLine()) != null) {
                if (line.length() == 0) continue;
                String[] p = line.split("\t", -1);
                if (p.length >= 4) list.add(new Q(p));
            }
            r.close();
        } catch (Exception e) {
            list.add(new Q(L.FALLBACK));
        }
        all = list;
        return all;
    }

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("today", Context.MODE_PRIVATE); }

    public static long today() {
        long now = System.currentTimeMillis();
        return Pick.day(now, TimeZone.getDefault().getOffset(now));
    }

    /** Today's saying: the one chosen by hand today (↻ or "위젯에 걸기"), else the daily pick. */
    public static int todayIndex(Context c) {
        int n = all(c).size();
        long d = today();
        SharedPreferences p = prefs(c);
        if (p.getLong("day", -1) == d) {
            int i = p.getInt("idx", -1);
            if (i >= 0 && i < n) return i;
        }
        return Pick.forDay(d, n);
    }

    public static void setToday(Context c, int idx) {
        prefs(c).edit().putLong("day", today()).putInt("idx", idx).commit();
    }

    /** Another random saying, different from the current one. */
    public static int another(Context c, int current) {
        int n = all(c).size();
        if (n < 2) return 0;
        int i = new Random().nextInt(n - 1);
        return i >= current ? i + 1 : i;
    }
}
