package com.pk.smartbooking;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;

public class WebViewActivity extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);

        webView = findViewById(R.id.webView);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webView.setWebViewClient(new WebViewClient());

        // JavaScript interface: AutoFillService se click karane ke liye
        webView.addJavascriptInterface(new WebAppInterface(), "AndroidBridge");

        webView.loadUrl("https://www.irctc.co.in/nget/train-search");

        // 15 second baad English button par click karein
        webView.postDelayed(() -> {
            webView.evaluateJavascript(
                "javascript:(function(){" +
                "var buttons = document.querySelectorAll('button, a, div');" +
                "for(var i=0; i<buttons.length; i++){" +
                "  var txt = buttons[i].innerText || buttons[i].textContent || '';" +
                "  if(txt.trim().toLowerCase() === 'english'){" +
                "    buttons[i].click();" +
                "    break;" +
                "  }" +
                "}" +
                "})()", null);
        }, 15000);
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void clickEnglish() {
            runOnUiThread(() -> {
                webView.evaluateJavascript(
                    "javascript:(function(){" +
                    "var buttons = document.querySelectorAll('button, a, div');" +
                    "for(var i=0; i<buttons.length; i++){" +
                    "  var txt = buttons[i].innerText || buttons[i].textContent || '';" +
                    "  if(txt.trim().toLowerCase() === 'english'){" +
                    "    buttons[i].click();" +
                    "    break;" +
                    "  }" +
                    "}" +
                    "})()", null);
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        getSharedPreferences("PKData", MODE_PRIVATE).edit().putBoolean("autoFillActive", false).apply();
    }
}
