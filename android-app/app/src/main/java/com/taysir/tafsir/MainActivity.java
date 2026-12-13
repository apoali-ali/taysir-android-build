package com.taysir.tafsir;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.net.Uri;
import android.content.SharedPreferences;

public class MainActivity extends Activity {
    private WebView webView;
    private LinearLayout root;
    private SharedPreferences prefs;
    private static final String KEY_URL = "server_url";

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("taysir_settings", MODE_PRIVATE);
        showHome();

        String saved = prefs.getString(KEY_URL, "");
        if (saved.isEmpty()) {
            showServerDialog();
        } else {
            loadServer(saved);
        }
    }

    private void showHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 28, 28, 28);
        root.setBackgroundColor(Color.rgb(244, 246, 248));

        TextView title = new TextView(this);
        title.setText("التيسير في التفسير");
        title.setTextSize(25);
        title.setTextColor(Color.rgb(36, 77, 105));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView description = new TextView(this);
        description.setText(
            "تطبيق البحث في مصادر التيسير في التفسير\n\n" +
            "للبدء، اضبط عنوان الخادم الآمن HTTPS."
        );
        description.setTextSize(17);
        description.setGravity(Gravity.CENTER);
        description.setPadding(10, 28, 10, 28);
        root.addView(description);

        Button configure = new Button(this);
        configure.setText("إعداد اتصال البحث");
        configure.setOnClickListener(v -> showServerDialog());
        root.addView(configure);

        setContentView(root);
    }

    private boolean validUrl(String value) {
        try {
            Uri uri = Uri.parse(value.trim());
            return "https".equalsIgnoreCase(uri.getScheme())
                && uri.getHost() != null
                && uri.getUserInfo() == null;
        } catch (Exception e) {
            return false;
        }
    }

    private void showServerDialog() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("https://your-server.example");
        input.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        input.setText(prefs.getString(KEY_URL, ""));

        new AlertDialog.Builder(this)
            .setTitle("عنوان خادم البحث")
            .setMessage("أدخل رابط HTTPS العام لتطبيق التيسير.")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("حفظ واتصال", (dialog, which) -> {
                String url = input.getText().toString().trim();
                if (!validUrl(url)) {
                    new AlertDialog.Builder(this)
                        .setMessage("الرابط غير صالح. يجب أن يبدأ بـ https://")
                        .setPositiveButton("حسنًا", (d, w) -> showServerDialog())
                        .show();
                    return;
                }
                prefs.edit().putString(KEY_URL, url.replaceAll("/+$", "")).apply();
                loadServer(prefs.getString(KEY_URL, ""));
            })
            .setNegativeButton("إغلاق", (dialog, which) -> finish())
            .show();
    }

    private void loadServer(String url) {
        if (!validUrl(url)) {
            showHome();
            return;
        }

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl(url);
        setContentView(webView);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "إعداد عنوان الخادم");
        menu.add(0, 2, 1, "إعادة تحميل البحث");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            showServerDialog();
            return true;
        }
        if (item.getItemId() == 2 && webView != null) {
            webView.reload();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
