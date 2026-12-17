package net.maeum.buddha;

import android.app.Activity;
import android.content.Intent;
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
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        load(i);
    }

    void load(Intent i) {
        int today = Quotes.todayIndex(this);
        int q = i != null ? i.getIntExtra("q", today) : today;
        web.loadUrl("file:///android_asset/index.html#t=" + today + "&q=" + q + "&d=" + Quotes.today());
    }

    /** app:widget/N puts saying N on the widget for today; app:share/N shares it as text. */
    boolean handle(String url) {
        if (url == null || !url.startsWith("app:")) return false;
        try {
            String[] p = url.substring(4).split("/");
            if ("exit".equals(p[0])) { finish(); return true; }
            int n = Integer.parseInt(p[1]);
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
