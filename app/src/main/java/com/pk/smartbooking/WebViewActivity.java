package com.pk.smartbooking;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.webkit.ConsoleMessage;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class WebViewActivity extends AppCompatActivity {

    private WebView webView;
    private String userId, password, mpin, from, to, date, quota, trainClass;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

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
        ws.setJavaScriptCanOpenWindowsAutomatically(true);

        webView.setWebViewClient(new WebViewClient());

        // Debugging ke liye console logs capture karein
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage cm) {
                Log.d("IRCTC_JS", cm.message() + " (Line: " + cm.lineNumber() + ")");
                return true;
            }
        });

        webView.addJavascriptInterface(new WebAppInterface(), "AndroidBridge");

        webView.loadUrl("https://www.irctc.co.in/nget/train-search");

        // Timing sequence
        webView.postDelayed(this::clickEnglish, 15000);
        webView.postDelayed(this::clickHamburger, 18000);
        webView.postDelayed(this::clickLoginRegister, 21000);
        webView.postDelayed(this::fillLogin, 23000);
        webView.postDelayed(this::clickSignIn, 25000);
        webView.postDelayed(this::fillFrom, 28000);
        webView.postDelayed(this::fillTo, 35000);
        webView.postDelayed(this::fillDate, 42000);
        webView.postDelayed(this::selectQuota, 56000);
        webView.postDelayed(this::selectClass, 58000);
        webView.postDelayed(this::clickSearch, 61000);
        webView.postDelayed(this::clickFirstTrain, 68000);
    }

    private String extractCode(String full) {
        if (full == null || full.isEmpty()) return "";
        int s = full.lastIndexOf("(");
        int e = full.lastIndexOf(")");
        if (s != -1 && e != -1 && e > s) return full.substring(s + 1, e);
        return full;
    }

    // ==================== 1. English ====================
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

    // ==================== 2. Hamburger ====================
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

    // ==================== 3. Login/Register ====================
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

    // ==================== 4. Fill Login ====================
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

    // ==================== 5. Sign In ====================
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

    // ==================== 6. From Station ====================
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
            "      var exact = null, partial = null;" +
            "      for(var j=0; j<items.length; j++){" +
            "        var txt = (items[j].innerText || '').toLowerCase();" +
            "        if(txt.indexOf(val.toLowerCase()) !== -1){" +
            "          if(txt.indexOf('(' + val.toLowerCase() + ')') !== -1){ exact = items[j]; break; }" +
            "          if(!partial) partial = items[j];" +
            "        }" +
            "      }" +
            "      var pick = exact || partial;" +
            "      if(pick){ pick.click(); clearInterval(timer); return; }" +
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

    // ==================== 7. To Station ====================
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
            "      var exact = null, partial = null;" +
            "      for(var j=0; j<items.length; j++){" +
            "        var txt = (items[j].innerText || '').toLowerCase();" +
            "        if(txt.indexOf(val.toLowerCase()) !== -1){" +
            "          if(txt.indexOf('(' + val.toLowerCase() + ')') !== -1){ exact = items[j]; break; }" +
            "          if(!partial) partial = items[j];" +
            "        }" +
            "      }" +
            "      var pick = exact || partial;" +
            "      if(pick){ pick.click(); clearInterval(timer); return; }" +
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

    // ==================== 8. Date (FIXED WITH NATIVE TAP) ====================
    private void fillDate() {
        if (date == null || date.isEmpty()) return;

        String normalized = date.trim();
        if (normalized.contains("-")) {
            String[] p = normalized.split("-");
            if (p.length == 3) normalized = p[2] + "/" + p[1] + "/" + p[0];
        }
        String[] parts = normalized.split("/");
        if (parts.length != 3) return;

        int targetDay, targetMonth, targetYear;
        try {
            targetDay   = Integer.parseInt(parts[0].trim());
            targetMonth = Integer.parseInt(parts[1].trim());
            targetYear  = Integer.parseInt(parts[2].trim());
        } catch (Exception e) {
            showToast("Invalid Date Format");
            return;
        }

        // Step A: Find input and call nativeTap using coordinates
        String jsOpen =
            "javascript:(function(){" +
            "  var input = null;" +
            "  var inputs = document.querySelectorAll('input');" +
            "  for(var i=0; i<inputs.length; i++){" +
            "    var ph = (inputs[i].placeholder || '').toLowerCase();" +
            "    var id = (inputs[i].id || '').toLowerCase();" +
            "    var fc = (inputs[i].getAttribute('formcontrolname') || '').toLowerCase();" +
            "    if(ph.indexOf('dd/mm') !== -1 || id.indexOf('date') !== -1 || fc.indexOf('date') !== -1){" +
            "      input = inputs[i]; break;" +
            "    }" +
            "  }" +
            "  if(!input){ AndroidBridge.showToast('DATE_INPUT_NOT_FOUND'); return; }" +
            "  input.scrollIntoView({block:'center'});" +
            "  input.removeAttribute('readonly');" +
            "  input.focus();" +
            "  input.click();" +
            "  var r = input.getBoundingClientRect();" +
            "  var dpr = window.devicePixelRatio || 1;" +
            "  var x = Math.round((r.left + r.width/2) * dpr);" +
            "  var y = Math.round((r.top + r.height/2) * dpr);" +
            "  AndroidBridge.showToast('TAPPING_DATE');" +
            "  AndroidBridge.nativeTap(x, y);" +
            "})()";
        webView.evaluateJavascript(jsOpen, null);

        // Step B: 1.5 sec baad calendar check karo, navigate karo aur date select karo
        mainHandler.postDelayed(() -> {
            String jsSelect =
                "javascript:(function(){" +
                "  var targetDay=" + targetDay + ", targetMonth=" + targetMonth + ", targetYear=" + targetYear + ";" +
                "  var cal=document.querySelector('.p-datepicker,.ui-datepicker,.p-datepicker-panel,.mat-calendar,[class*=\"datepicker\"],[class*=\"calendar-panel\"]');" +
                "  if(!cal){ AndroidBridge.showToast('CALENDAR_NOT_OPEN'); return; }" +
                "  AndroidBridge.showToast('CALENDAR_OPENED');" +
                "  function getHeader(){" +
                "    var sels=['.p-datepicker-title','.ui-datepicker-title','.p-datepicker-header','.mat-calendar-period-button','.ui-datepicker-header'];" +
                "    for(var i=0;i<sels.length;i++){var el=document.querySelector(sels[i]); if(el&&el.innerText)return el.innerText.trim();}" +
                "    return '';" +
                "  }" +
                "  function curMY(){" +
                "    var txt=getHeader(); if(!txt)return null;" +
                "    var months={jan:1,feb:2,mar:3,apr:4,may:5,jun:6,jul:7,aug:8,sep:9,oct:10,nov:11,dec:12};" +
                "    var m=txt.match(/([A-Za-z]+)\\s+(\\d{4})/);" +
                "    if(!m)return null;" +
                "    var mk=m[1].substring(0,3).toLowerCase();" +
                "    if(!months[mk])return null;" +
                "    return {month:months[mk],year:parseInt(m[2],10)};" +
                "  }" +
                "  function navigate(){" +
                "    var attempts=0;" +
                "    var t=setInterval(function(){" +
                "      attempts++;" +
                "      var cur=curMY();" +
                "      if(!cur){ if(attempts>20){clearInterval(t); pick();} return; }" +
                "      var diff=(targetYear-cur.year)*12+(targetMonth-cur.month);" +
                "      if(diff===0){ clearInterval(t); pick(); return; }" +
                "      var btn=document.querySelector(diff>0" +
                "        ?'.ui-datepicker-next,.p-datepicker-next,.mat-calendar-next-button,button[aria-label*=\"Next\"]'" +
                "        :'.ui-datepicker-prev,.p-datepicker-prev,.mat-calendar-previous-button,button[aria-label*=\"Previous\"]');" +
                "      if(!btn||btn.disabled){ clearInterval(t); pick(); return; }" +
                "      btn.click();" +
                "      if(attempts>30) clearInterval(t);" +
                "    }, 600);" +
                "  }" +
                "  function pick(){" +
                "    setTimeout(function(){" +
                "      var target=String(targetDay); var done=false;" +
                "      var cells=document.querySelectorAll(" +
                "        '.ui-datepicker-calendar td:not(.ui-datepicker-other-month)>a,'+" +
                "        '.ui-datepicker-calendar td:not(.ui-datepicker-other-month)>span,'+" +
                "        '.p-datepicker-calendar td:not(.p-datepicker-other-month)>span,'+" +
                "        '.p-datepicker-calendar td:not(.p-datepicker-other-month)>a');" +
                "      for(var i=0;i<cells.length;i++){" +
                "        var c=cells[i]; var txt=(c.innerText||c.textContent||'').trim();" +
                "        if(txt===target){" +
                "          if(c.classList.contains('ui-state-disabled')||c.classList.contains('p-disabled'))continue;" +
                "          c.click(); done=true; AndroidBridge.showToast('CLICKED_DAY '+target); break;" +
                "        }" +
                "      }" +
                "      if(!done){" +
                "        var mCells=document.querySelectorAll('.mat-calendar-body-cell:not(.mat-calendar-body-disabled)');" +
                "        for(var j=0;j<mCells.length;j++){" +
                "          var t2=(mCells[j].innerText||'').trim();" +
                "          if(t2===target){mCells[j].click();done=true;AndroidBridge.showToast('CLICKED_DAY_MAT '+target);break;}" +
                "        }" +
                "      }" +
                "      if(!done) AndroidBridge.showToast('DAY_NOT_FOUND '+target+' header='+getHeader());" +
                "    }, 1000);" +
                "  }" +
                "  navigate();" +
                "})()";
            webView.evaluateJavascript(jsSelect, null);
        }, 1500);
    }

    // ==================== 9. Quota ====================
    private void selectQuota() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var sel = document.querySelector('select[id*=\"quota\"], select[formcontrolname*=\"quota\"]');" +
            "if(sel){ sel.value = '" + quota + "'; sel.dispatchEvent(new Event('change', {bubbles:true})); }" +
            "})()", null);
    }

    // ==================== 10. Class ====================
    private void selectClass() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var sel = document.querySelector('select[id*=\"class\"], select[formcontrolname*=\"class\"]');" +
            "if(sel){ sel.value = '" + trainClass + "'; sel.dispatchEvent(new Event('change', {bubbles:true})); }" +
            "})()", null);
    }

    // ==================== 11. Search ====================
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

    // ==================== 12. First Train ====================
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

    private void showToast(final String msg) {
        runOnUiThread(() -> Toast.makeText(WebViewActivity.this, msg, Toast.LENGTH_SHORT).show());
    }

    // ==================== JS Bridge ====================
    public class WebAppInterface {
        @JavascriptInterface public void clickEnglish() { runOnUiThread(() -> WebViewActivity.this.clickEnglish()); }
        @JavascriptInterface public void clickHamburger() { runOnUiThread(() -> WebViewActivity.this.clickHamburger()); }
        @JavascriptInterface public void clickLoginRegister() { runOnUiThread(() -> WebViewActivity.this.clickLoginRegister()); }
        @JavascriptInterface public void fillLogin() { runOnUiThread(() -> WebViewActivity.this.fillLogin()); }
        @JavascriptInterface public void clickSignIn() { runOnUiThread(() -> WebViewActivity.this.clickSignIn()); }
        @JavascriptInterface public void fillFrom() { runOnUiThread(() -> WebViewActivity.this.fillFrom()); }
        @JavascriptInterface public void fillTo() { runOnUiThread(() -> WebViewActivity.this.fillTo()); }
        @JavascriptInterface public void fillDate() { runOnUiThread(() -> WebViewActivity.this.fillDate()); }
        @JavascriptInterface public void selectQuota() { runOnUiThread(() -> WebViewActivity.this.selectQuota()); }
        @JavascriptInterface public void selectClass() { runOnUiThread(() -> WebViewActivity.this.selectClass()); }
        @JavascriptInterface public void clickSearch() { runOnUiThread(() -> WebViewActivity.this.clickSearch()); }
        @JavascriptInterface public void clickFirstTrain() { runOnUiThread(() -> WebViewActivity.this.clickFirstTrain()); }

        @JavascriptInterface
        public void showToast(final String msg) {
            WebViewActivity.this.showToast(msg);
        }

        @JavascriptInterface
        public void nativeTap(final int x, final int y) {
            runOnUiThread(() -> {
                try {
                    // WebView ke screen coordinates ke hisaab se adjust karein
                    int[] loc = new int[2];
                    webView.getLocationOnScreen(loc);
                    final float fx = x - loc[0];
                    final float fy = y - loc[1];

                    long downTime = SystemClock.uptimeMillis();
                    MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, fx, fy, 0);
                    MotionEvent up   = MotionEvent.obtain(downTime, downTime + 60, MotionEvent.ACTION_UP, fx, fy, 0);

                    webView.dispatchTouchEvent(down);
                    webView.postDelayed(() -> webView.dispatchTouchEvent(up), 60);

                    down.recycle();
                    up.recycle();
                } catch (Exception e) {
                    Log.e("IRCTC_JS", "nativeTap error", e);
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        getSharedPreferences("PKData", MODE_PRIVATE).edit().putBoolean("autoFillActive", false).apply();
    }
}
