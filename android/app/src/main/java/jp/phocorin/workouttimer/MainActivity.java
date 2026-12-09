package jp.phocorin.workouttimer;

import android.app.Activity;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.view.WindowInsets;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView webView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        webView = new WebView(this);
        webView.setBackgroundColor(0xff17182d);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(false);
        webView.getSettings().setBlockNetworkLoads(true);
        webView.setWebViewClient(new WebViewClient());
        setContentView(webView);
        // Keep the controls clear of system bars on edge-to-edge Android versions.
        webView.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets.consumeSystemWindowInsets();
        });
        webView.requestApplyInsets();
        try (InputStream input = getAssets().open("index.html")) {
            java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) bytes.write(buffer, 0, count);
            webView.loadDataWithBaseURL("https://appassets.androidplatform.net/",
                    bytes.toString(StandardCharsets.UTF_8.name()), "text/html", "UTF-8", null);
        } catch (java.io.IOException error) {
            throw new IllegalStateException("ゲーム画面を読み込めませんでした", error);
        }
    }

    @Override
    public void onBackPressed() {
        // Home -> exit app; runner -> ask to end (in-page dialog); other tabs -> back to home.
        webView.evaluateJavascript("(function(){var h=document.getElementById('home');var r=document.getElementById('runner');"
                + "if(!h.classList.contains('hidden'))return 'exit';"
                + "if(!r.classList.contains('hidden')){exitRun();return 'run';}"
                + "show('home');return 'ok';})()", new ValueCallback<String>() {
            @Override public void onReceiveValue(String value) {
                if (value != null && value.contains("exit")) finish();
            }
        });
    }
}
