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
    private String userId, password, mpin, from, to, date, quota, trainClass;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);

        SharedPreferences prefs = getSharedPreferences("PKData", MODE_PRIVATE);
        userId = prefs.getString("userId", "");
        password = prefs.getString("password", "");
        mpin = prefs.getString("mpin", "");
        from = extractCode(prefs.getString("from", ""));
        to = extractCode(prefs.getString("to", ""));
        date = prefs.getString("date", "");
        quota = prefs.getString("quota", "General");
        trainClass = prefs.getString("class", "SL");

        webView = findViewById(R.id.webView);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new WebAppInterface(), "AndroidBridge");

        webView.loadUrl("https://www.irctc.co.in/nget/train-search");

        webView.postDelayed(this::clickEnglish, 15000);
        webView.postDelayed(this::clickHamburger, 18000);
        webView.postDelayed(this::clickLoginRegister, 21000);
        webView.postDelayed(this::fillLogin, 23000);
        webView.postDelayed(this::clickSignIn, 25000);
        webView.postDelayed(this::fillFrom, 27000);
        webView.postDelayed(this::fillTo, 34000);
        webView.postDelayed(this::fillDate, 41000);
        webView.postDelayed(this::selectQuota, 51000);
        webView.postDelayed(this::selectClass, 53000);
        webView.postDelayed(this::clickSearch, 56000);
        webView.postDelayed(this::clickFirstTrain, 63000);
    }

    private String extractCode(String full) {
        if (full == null || full.isEmpty()) return "";
        int s = full.lastIndexOf("(");
        int e = full.lastIndexOf(")");
        if (s != -1 && e != -1 && e > s) return full.substring(s + 1, e);
        return full;
    }

    private void clickEnglish() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var els = document.querySelectorAll('button, a, div');" +
            "for(var i=0; i<els.length; i++){" +
            "  var txt = els[i].innerText || els[i].textContent || '';" +
            "  if(txt.trim().toLowerCase() === 'english'){ els[i].click(); break; }" +
            "}" +
            "})()", null);
    }

    private void clickHamburger() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var menuBtn = document.querySelector('button[aria-label*=\"menu\"], .hamburger, .menu-icon, .navbar-toggler');" +
            "if(menuBtn){ menuBtn.click(); return; }" +
            "var all = document.querySelectorAll('button, a, span, i');" +
            "for(var j=0; j<all.length; j++){" +
            "  var cls = (all[j].className || '').toString().toLowerCase();" +
            "  var aria = (all[j].getAttribute('aria-label') || '').toLowerCase();" +
            "  if(cls.indexOf('menu') !== -1 || aria.indexOf('menu') !== -1){ all[j].click(); break; }" +
            "}" +
            "})()", null);
    }

    private void clickLoginRegister() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var all = document.querySelectorAll('button, a, div, span');" +
            "for(var j=0; j<all.length; j++){" +
            "  var txt = (all[j].innerText || all[j].textContent || '').trim().toLowerCase();" +
            "  if(txt === 'login / register' || txt === 'login/register'){ all[j].click(); break; }" +
            "}" +
            "})()", null);
    }

    private void fillLogin() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "function setVal(sel, val){" +
            "  var el = document.querySelector(sel);" +
            "  if(el){ el.value = val; el.dispatchEvent(new Event('input', {bubbles:true})); el.dispatchEvent(new Event('change', {bubbles:true})); }" +
            "}" +
            "setVal('input[formcontrolname=\"userName\"], input[id*=\"user\"], input[placeholder*=\"User\"]', '" + userId + "');" +
            "setVal('input[formcontrolname=\"password\"], input[id*=\"pass\"], input[placeholder*=\"Password\"]', '" + password + "');" +
            "})()", null);
    }

    private void clickSignIn() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var els = document.querySelectorAll('button, input[type=\"submit\"]');" +
            "for(var i=0; i<els.length; i++){" +
            "  var txt = (els[i].innerText || els[i].value || '').trim().toLowerCase();" +
            "  if(txt === 'sign in' || txt === 'login' || txt === 'signin'){ els[i].click(); break; }" +
            "}" +
            "})()", null);
    }

    private void fillFrom() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var el = document.querySelector('input[id*=\"origin\"], input[placeholder*=\"From\"]');" +
            "if(!el) return;" +
            "el.focus(); el.click();" +
            "var val = '" + from + "';" +
            "var i = 0;" +
            "function typeChar(){" +
            "  if(i >= val.length){" +
            "    var attempts = 0;" +
            "    var timer = setInterval(function(){" +
            "      attempts++;" +
            "      var items = document.querySelectorAll('ul li, li, .dropdown-item, [role=\"option\"], .ui-dropdown-item');" +
            "      for(var j=0; j<items.length; j++){" +
            "        var txt = (items[j].innerText || '').toLowerCase();" +
            "        if(txt.indexOf(val.toLowerCase()) !== -1){" +
            "          items[j].click(); clearInterval(timer); return;" +
            "        }" +
            "      }" +
            "      if(attempts > 8) clearInterval(timer);" +
            "    }, 500);" +
            "    return;" +
            "  }" +
            "  el.value += val.charAt(i);" +
            "  el.dispatchEvent(new Event('input', {bubbles:true}));" +
            "  i++; setTimeout(typeChar, 100);" +
            "}" +
            "typeChar();" +
            "})()", null);
    }

    private void fillTo() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var el = document.querySelector('input[id*=\"destination\"], input[placeholder*=\"To\"]');" +
            "if(!el) return;" +
            "el.focus(); el.click();" +
            "var val = '" + to + "';" +
            "var i = 0;" +
            "function typeChar(){" +
            "  if(i >= val.length){" +
            "    var attempts = 0;" +
            "    var timer = setInterval(function(){" +
            "      attempts++;" +
            "      var items = document.querySelectorAll('ul li, li, .dropdown-item, [role=\"option\"], .ui-dropdown-item');" +
            "      for(var j=0; j<items.length; j++){" +
            "        var txt = (items[j].innerText || '').toLowerCase();" +
            "        if(txt.indexOf(val.toLowerCase()) !== -1){" +
            "          items[j].click(); clearInterval(timer); return;" +
            "        }" +
            "      }" +
            "      if(attempts > 8) clearInterval(timer);" +
            "    }, 500);" +
            "    return;" +
            "  }" +
            "  el.value += val.charAt(i);" +
            "  el.dispatchEvent(new Event('input', {bubbles:true}));" +
            "  i++; setTimeout(typeChar, 100);" +
            "}" +
            "typeChar();" +
            "})()", null);
    }

    private void fillDate() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var inputs = document.querySelectorAll('input');" +
            "for(var i=0; i<inputs.length; i++){" +
            "  var ph = (inputs[i].placeholder || '').toLowerCase();" +
            "  var id = (inputs[i].id || '').toLowerCase();" +
            "  if(ph.indexOf('dd/mm') !== -1 || id.indexOf('date') !== -1){" +
            "    var el = inputs[i];" +
            "    el.focus();" +
            "    el.click();" +
            "    var rect = el.getBoundingClientRect();" +
            "    var clickX = rect.right - 5;" +
            "    var clickY = rect.top + rect.height / 2;" +
            "    var event = new MouseEvent('click', {bubbles:true, clientX:clickX, clientY:clickY});" +
            "    el.dispatchEvent(event);" +
            "    setTimeout(function(){" +
            "      var cur = el.value;" +
            "      var delIdx = cur.length;" +
            "      function deleteChar(){" +
            "        if(delIdx <= 0){" +
            "          setTimeout(typeNew, 500);" +
            "          return;" +
            "        }" +
            "        el.value = cur.substring(0, delIdx - 1);" +
            "        el.dispatchEvent(new Event('input', {bubbles:true}));" +
            "        el.dispatchEvent(new KeyboardEvent('keydown', {key:'Backspace', bubbles:true}));" +
            "        el.dispatchEvent(new KeyboardEvent('keyup', {key:'Backspace', bubbles:true}));" +
            "        delIdx--;" +
            "        setTimeout(deleteChar, 100);" +
            "      }" +
            "      function typeNew(){" +
            "        var val = '" + date + "';" +
            "        var idx = 0;" +
            "        function typeChar(){" +
            "          if(idx >= val.length){" +
            "            setTimeout(function(){" +
            "              var cells = document.querySelectorAll('td, a, span, button, div');" +
            "              for(var j=0; j<cells.length; j++){" +
            "                var txt = (cells[j].innerText || '').trim();" +
            "                var cls = (cells[j].className || '').toString().toLowerCase();" +
            "                var parentCls = (cells[j].parentElement ? cells[j].parentElement.className : '').toString().toLowerCase();" +
            "                if(txt.length > 0 && txt.length <= 2 && !isNaN(txt) && cls.indexOf('disabled') === -1 && parentCls.indexOf('disabled') === -1){" +
            "                  cells[j].click(); return;" +
            "                }" +
            "              }" +
            "            }, 1000);" +
            "            return;" +
            "          }" +
            "          var ch = val.charAt(idx);" +
            "          el.value += ch;" +
            "          el.dispatchEvent(new Event('input', {bubbles:true}));" +
            "          el.dispatchEvent(new KeyboardEvent('keydown', {key:ch, bubbles:true}));" +
            "          el.dispatchEvent(new KeyboardEvent('keypress', {key:ch, bubbles:true}));" +
            "          el.dispatchEvent(new KeyboardEvent('keyup', {key:ch, bubbles:true}));" +
            "          idx++; setTimeout(typeChar, 120);" +
            "        }" +
            "        typeChar();" +
            "      }" +
            "      deleteChar();" +
            "    }, 500);" +
            "  }" +
            "}" +
            "})()", null);
    }

    private void selectQuota() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var sel = document.querySelector('select[id*=\"quota\"], select[formcontrolname*=\"quota\"]');" +
            "if(sel){ sel.value = '" + quota + "'; sel.dispatchEvent(new Event('change', {bubbles:true})); }" +
            "})()", null);
    }

    private void selectClass() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var sel = document.querySelector('select[id*=\"class\"], select[formcontrolname*=\"class\"]');" +
            "if(sel){ sel.value = '" + trainClass + "'; sel.dispatchEvent(new Event('change', {bubbles:true})); }" +
            "})()", null);
    }

    private void clickSearch() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var btns = document.querySelectorAll('button');" +
            "for(var i=0; i<btns.length; i++){" +
            "  var txt = (btns[i].innerText || '').trim().toLowerCase();" +
            "  if(txt === 'search trains' || txt === 'search'){" +
            "    btns[i].scrollIntoView(); btns[i].click(); return;" +
            "  }" +
            "}" +
            "})()", null);
    }

    private void clickFirstTrain() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var buttons = document.querySelectorAll('button, a');" +
            "for(var i=0; i<buttons.length; i++){" +
            "  var txt = (buttons[i].innerText || '').trim().toLowerCase();" +
            "  if(txt.indexOf('book now') !== -1 || txt.indexOf('check availability') !== -1){" +
            "    buttons[i].click(); return;" +
            "  }" +
            "}" +
            "})()", null);
    }

    public class WebAppInterface {
        @JavascriptInterface public void clickEnglish() { runOnUiThread(() -> clickEnglish()); }
        @JavascriptInterface public void clickHamburger() { runOnUiThread(() -> clickHamburger()); }
        @JavascriptInterface public void clickLoginRegister() { runOnUiThread(() -> clickLoginRegister()); }
        @JavascriptInterface public void fillLogin() { runOnUiThread(() -> fillLogin()); }
        @JavascriptInterface public void clickSignIn() { runOnUiThread(() -> clickSignIn()); }
        @JavascriptInterface public void fillFrom() { runOnUiThread(() -> fillFrom()); }
        @JavascriptInterface public void fillTo() { runOnUiThread(() -> fillTo()); }
        @JavascriptInterface public void fillDate() { runOnUiThread(() -> fillDate()); }
        @JavascriptInterface public void selectQuota() { runOnUiThread(() -> selectQuota()); }
        @JavascriptInterface public void selectClass() { runOnUiThread(() -> selectClass()); }
        @JavascriptInterface public void clickSearch() { runOnUiThread(() -> clickSearch()); }
        @JavascriptInterface public void clickFirstTrain() { runOnUiThread(() -> clickFirstTrain()); }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        getSharedPreferences("PKData", MODE_PRIVATE).edit().putBoolean("autoFillActive", false).apply();
    }
}
