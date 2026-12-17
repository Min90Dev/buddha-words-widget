package net.maeum.buddha;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Window;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class Main extends Activity {
    WebView web;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Window w = getWindow();
        try {
            w.getClass().getMethod("setStatusBarColor", int.class).invoke(w, Color.rgb(0xf6, 0xef, 0xe3));
            w.getDecorView().setSystemUiVisibility(0x2000); // light status bar icons (API 23)
        } catch (Exception e) {}
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(0xf6, 0xef, 0xe3));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) { return handle(url); }
        });
        setContentView(web);
        load(getIntent());
        Daily.schedule(this);
        // Android 13+: ask once for the notification permission the first time the app opens.
        if (Build.VERSION.SDK_INT >= 33 && Daily.on(this) && !Daily.allowed(this) && Daily.prefs(this).getInt("asks", 0) == 0)
            askPermission();
    }

    @Override protected void onResume() {
        super.onResume();
        pushNoti(); // the user may have changed notification settings meanwhile
    }

    void askPermission() {
        int asks = Daily.prefs(this).getInt("asks", 0);
        if (Build.VERSION.SDK_INT >= 33 && asks < 2
                && checkPermission(Daily.PERM, android.os.Process.myPid(), android.os.Process.myUid()) != PackageManager.PERMISSION_GRANTED) {
            Daily.prefs(this).edit().putInt("asks", asks + 1).commit();
            try {
                Activity.class.getMethod("requestPermissions", String[].class, int.class).invoke(this, new String[]{Daily.PERM}, 7);
                return;
            } catch (Exception e) {}
        }
        // Asked twice already, or notifications are blocked in system settings: open this app's notification settings.
        try {
            Intent s = new Intent("android.settings.APP_NOTIFICATION_SETTINGS");
            s.putExtra("android.provider.extra.APP_PACKAGE", getPackageName());
            startActivity(s);
        } catch (Exception e) {
            try { startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName()))); } catch (Exception e2) {}
        }
    }

    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        Daily.schedule(this);
        pushNoti();
    }

    String notiState() {
        return "n=" + (Daily.on(this) ? 1 : 0) + "&nt=" + Daily.minute(this) + "&np=" + (Daily.allowed(this) ? 1 : 0);
    }

    void pushNoti() {
        if (web == null) return;
        web.loadUrl("javascript:window.setNoti&&setNoti(" + (Daily.on(this) ? 1 : 0) + "," + Daily.minute(this) + "," + (Daily.allowed(this) ? 1 : 0) + ")");
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        load(i);
    }

    void load(Intent i) {
        int today = Quotes.todayIndex(this);
        int q = i != null ? i.getIntExtra("q", today) : today;
        web.loadUrl("file:///android_asset/index.html#t=" + today + "&q=" + q + "&d=" + Quotes.today() + "&" + notiState());
    }

    /** app:widget/N puts saying N on the widget for today; app:share/N shares it as text. */
    boolean handle(String url) {
        if (url == null || !url.startsWith("app:")) return false;
        try {
            String[] p = url.substring(4).split("/");
            if ("exit".equals(p[0])) { finish(); return true; }
            int n = Integer.parseInt(p[1]);
            if ("noti".equals(p[0])) { // app:noti/1 turns the daily notification on, app:noti/0 off
                Daily.setOn(this, n == 1);
                if (n == 1 && !Daily.allowed(this)) askPermission();
                pushNoti();
                return true;
            }
            if ("ntime".equals(p[0])) { Daily.setMinute(this, n); pushNoti(); return true; } // minutes after midnight
            if ("nperm".equals(p[0])) { askPermission(); return true; }
            Quotes.Q q = Quotes.all(this).get(n);
            if ("widget".equals(p[0])) {
                Quotes.setToday(this, n);
                Widget.refreshAll(this);
                Toast.makeText(this, L.PINNED, Toast.LENGTH_SHORT).show();
            } else if ("share".equals(p[0])) {
                Intent s = new Intent(Intent.ACTION_SEND);
                s.setType("text/plain");
                s.putExtra(Intent.EXTRA_TEXT, q.text + "\n— " + q.source);
                startActivity(Intent.createChooser(s, L.SHARE));
            }
        } catch (Exception e) {}
        return true;
    }

    @Override public void onBackPressed() {
        web.loadUrl("javascript:window.goBack?goBack():location.href='app:exit/0'");
    }
}
