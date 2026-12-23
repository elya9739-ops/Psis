package com.elya9739ops.psis;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final String HOME_URL = "https://www.google.com";

    private WebView webView;
    private EditText addressBar;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildBrowserUi();
        configureWebView();
        webView.loadUrl(HOME_URL);
    }

    private void buildBrowserUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(6, 6, 6, 2);

        addButton(controls, "‹", v -> {
            if (webView.canGoBack()) webView.goBack();
        }, 42);
        addButton(controls, "›", v -> {
            if (webView.canGoForward()) webView.goForward();
        }, 42);
        addButton(controls, "↻", v -> webView.reload(), 42);

        addressBar = new EditText(this);
        addressBar.setSingleLine(true);
        addressBar.setTextSize(14);
        addressBar.setHint("Введите адрес или поисковый запрос");
        addressBar.setImeOptions(EditorInfo.IME_ACTION_GO);
        addressBar.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        addressBar.setSelectAllOnFocus(true);
        addressBar.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO
                    || actionId == EditorInfo.IME_ACTION_DONE) {
                navigate(addressBar.getText().toString());
                return true;
            }
            return false;
        });
        controls.addView(addressBar, new LinearLayout.LayoutParams(
                0, dp(44), 1));

        addButton(controls, "Go", v -> navigate(addressBar.getText().toString()), 48);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(android.view.View.GONE);

        webView = new WebView(this);
        root.addView(controls, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(54)));
        root.addView(progressBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(2)));
        root.addView(webView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
    }

    private void configureWebView() {
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(false);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                addressBar.setText(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                addressBar.setText(url);
            }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                progressBar.setVisibility(newProgress < 100
                        ? android.view.View.VISIBLE : android.view.View.GONE);
                setTitle(view.getTitle() == null ? "Psis Browser" : view.getTitle());
            }
        });
    }

    private void addButton(LinearLayout parent, String label,
                           android.view.View.OnClickListener listener, int widthDp) {
        Button button = new Button(this);
        button.setText(label);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(2, 0, 2, 0);
        parent.addView(button, new LinearLayout.LayoutParams(dp(widthDp), dp(44)));
        button.setOnClickListener(listener);
    }

    private void navigate(String input) {
        String text = input.trim();
        if (text.isEmpty()) return;

        if (text.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) {
            webView.loadUrl(text);
        } else if (text.contains(".") && !text.contains(" ")) {
            webView.loadUrl("https://" + text);
        } else {
            try {
                webView.loadUrl("https://www.google.com/search?q="
                        + URLEncoder.encode(text, StandardCharsets.UTF_8.name()));
            } catch (java.io.UnsupportedEncodingException e) {
                throw new IllegalStateException("UTF-8 is unavailable", e);
            }
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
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
