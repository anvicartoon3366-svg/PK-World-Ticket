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

        webView.addJavascriptInterface(new WebAppInterface(), "AndroidBridge");

        webView.loadUrl("https://www.irctc.co.in/nget/train-search");

        // 15 second baad English popup click
        webView.postDelayed(this::clickEnglish, 15000);

        // English click ke 3 second baad hamburger menu (≡) click
        webView.postDelayed(this::clickHamburger, 18000);

        // Menu click ke 3 second baad LOGIN / REGISTER click
        webView.postDelayed(this::clickLoginRegister, 21000);
    }

    private void clickEnglish() {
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
    }

    private void clickHamburger() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var menuBtn = document.querySelector('button[aria-label*=\"menu\"], button[aria-label*=\"Menu\"], .hamburger, .menu-icon, .navbar-toggler');" +
            "if(menuBtn){ menuBtn.click(); return; }" +
            "var all = document.querySelectorAll('button, a, span, i');" +
            "for(var j=0; j<all.length; j++){" +
            "  var txt = (all[j].innerText || all[j].textContent || '').trim();" +
            "  var cls = (all[j].className || '').toString().toLowerCase();" +
            "  var aria = (all[j].getAttribute('aria-label') || '').toLowerCase();" +
            "  if(cls.indexOf('menu') !== -1 || aria.indexOf('menu') !== -1 || txt === '☰' || txt === '≡'){" +
            "    all[j].click(); break;" +
            "  }" +
            "}" +
            "})()", null);
    }

    private void clickLoginRegister() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var all = document.querySelectorAll('button, a, div, span');" +
            "for(var j=0; j<all.length; j++){" +
            "  var txt = (all[j].innerText || all[j].textContent || '').trim().toLowerCase();" +
            "  if(txt === 'login / register' || txt === 'login/register'){" +
            "    all[j].click(); break;" +
            "  }" +
            "}" +
            "})()", null);
    }

    public class WebAppInterface {
        @JavascriptInterface
        public void clickEnglish() { runOnUiThread(() -> clickEnglish()); }
        @JavascriptInterface
        public void clickHamburger() { runOnUiThread(() -> clickHamburger()); }
        @JavascriptInterface
        public void clickLoginRegister() { runOnUiThread(() -> clickLoginRegister()); }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        getSharedPreferences("PKData", MODE_PRIVATE).edit().putBoolean("autoFillActive", false).apply();
    }
}
