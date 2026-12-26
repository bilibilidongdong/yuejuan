package com.smartgrading.teacher;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final String PREFS = "smart_grading_prefs";
    private static final String KEY_URL = "server_url";

    private LinearLayout setupPanel;
    private LinearLayout errorPanel;
    private TextView tvErrorMsg;
    private EditText etServerUrl;
    private WebView webView;
    private SharedPreferences prefs;
    private String currentUrl = "";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        setupPanel = findViewById(R.id.setup_panel);
        errorPanel = findViewById(R.id.error_panel);
        tvErrorMsg = findViewById(R.id.tv_error_msg);
        etServerUrl = findViewById(R.id.et_server_url);
        webView = findViewById(R.id.webview);

        Button btnConnect = findViewById(R.id.btn_connect);
        Button btnRetry = findViewById(R.id.btn_retry);
        Button btnChangeUrl = findViewById(R.id.btn_change_url);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    showError("连接失败：" + error.getDescription());
                }
            }
        });

        String saved = prefs.getString(KEY_URL, "");
        if (!saved.isEmpty()) {
            etServerUrl.setText(saved);
            loadMobileUrl(saved);
        }

        btnConnect.setOnClickListener(v -> {
            String raw = etServerUrl.getText().toString().trim();
            if (raw.isEmpty()) {
                Toast.makeText(this, "请输入考务端地址", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putString(KEY_URL, raw).apply();
            loadMobileUrl(raw);
        });

        btnRetry.setOnClickListener(v -> {
            if (!currentUrl.isEmpty()) {
                showWeb();
                webView.loadUrl(currentUrl);
            }
        });

        btnChangeUrl.setOnClickListener(v -> {
            errorPanel.setVisibility(View.GONE);
            webView.setVisibility(View.GONE);
            setupPanel.setVisibility(View.VISIBLE);
        });
    }

    private void loadMobileUrl(String raw) {
        String base = raw.trim();
        if (!base.startsWith("http://") && !base.startsWith("https://")) {
            base = "http://" + base;
        }
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        currentUrl = base.endsWith("/m") ? base : (base + "/m");
        showWeb();
        webView.loadUrl(currentUrl);
    }

    private void showWeb() {
        setupPanel.setVisibility(View.GONE);
        errorPanel.setVisibility(View.GONE);
        webView.setVisibility(View.VISIBLE);
    }

    private void showError(String msg) {
        tvErrorMsg.setText(msg + "\n\n" + currentUrl);
        webView.setVisibility(View.GONE);
        setupPanel.setVisibility(View.GONE);
        errorPanel.setVisibility(View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        if (webView.getVisibility() == View.VISIBLE && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
