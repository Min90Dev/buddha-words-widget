package net.maeum.buddha;

import java.util.Random;

/** Pure daily-pick logic (no Android types), so it can be tested on a desktop JVM. */
public final class Pick {
    private Pick() {}

    /** Local calendar day number (days since 1970-01-01 in the given offset). */
    public static long day(long nowMillis, int offsetMillis) {
        long t = nowMillis + offsetMillis;
        return fdiv(t, 86400000L);
    }

    /** Millis (UTC) of the next local midnight after now. */
    public static long nextMidnight(long nowMillis, int offsetMillis) {
        return (day(nowMillis, offsetMillis) + 1) * 86400000L - offsetMillis;
    }

    /**
     * Index of the saying for a given day. Each run of n days walks through a fresh shuffle
     * of all n sayings, so nothing repeats until every saying has been shown once.
     */
    public static int forDay(long day, int n) {
        if (n <= 0) return 0;
        long cycle = fdiv(day, n);
        int pos = (int) (day - cycle * n);
        int[] p = perm(n, cycle);
        return p[pos];
    }

    /** Floor division (Math.floorDiv needs Android 7, so it is spelled out). */
    static long fdiv(long a, long b) {
        long q = a / b;
        if ((a % b != 0) && ((a < 0) != (b < 0))) q--;
        return q;
    }

    static int[] perm(int n, long cycle) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i;
        Random r = new Random(cycle * 1000003L + 20261216L);
        for (int i = n - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            int t = a[i]; a[i] = a[j]; a[j] = t;
        }
        return a;
    }

    /**
     * Picks the largest text size whose lines fit the widget, given its size in dp
     * (0 = unknown). Returns {size in sp x 10, max lines}.
     */
    public static int[] fit(int len, int wDp, int hDp, float em) {
        return fit(len, wDp, hDp, em, false);
    }

    /** big: the widget sits on the lock screen or was made tall, so larger type is allowed. */
    public static int[] fit(int len, int wDp, int hDp, float em, boolean big) {
        if (wDp <= 0) wDp = 260;
        if (hDp <= 0) hDp = big ? 160 : 80;
        float textW = wDp - 14 - 6 - 38 - 4;     // paddings and the refresh button
        float textH = hDp - 12 - 15;             // paddings and the source line
        float[] sizes = big ? new float[]{24f, 22f, 20f, 18f, 17f, 16f, 15f, 14f, 13f, 12f, 11f}
                            : new float[]{16f, 15f, 14f, 13f, 12f, 11f};
        int lines = 1;
        for (float sz : sizes) {
            int perLine = Math.max(1, (int) (textW / (sz * em)));
            lines = Math.max(1, (int) (textH / (sz * 1.28f)));
            int need = (len + perLine - 1) / perLine;
            if (need <= lines) return new int[]{(int) (sz * 10), lines};
        }
        return new int[]{110, lines};
    }
}
