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
        webView.postDelayed(this::selectQuota, 53000);
        webView.postDelayed(this::selectClass, 55000);
        webView.postDelayed(this::clickSearch, 58000);
        webView.postDelayed(this::clickFirstTrain, 65000);
    }

    private String extractCode(String full) {
        if (full == null || full.isEmpty()) return "";
        int s = full.lastIndexOf("(");
        int e = full.lastIndexOf(")");
        if (s != -1 && e != -1 && e > s) return full.substring(s + 1, e);
        return full;
    }

    // ==================== STEP 1: English ====================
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

    // ==================== STEP 2: Hamburger ====================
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

    // ==================== STEP 3: Login/Register ====================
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

    // ==================== STEP 4: Fill Login ====================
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

    // ==================== STEP 5: Sign In ====================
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

    // ==================== STEP 6: From Station ====================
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

    // ==================== STEP 7: To Station ====================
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

    // ==================== STEP 8: Date (FIXED) ====================
    private void fillDate() {
        if (date == null || date.isEmpty()) return;

        // Support both DD/MM/YYYY and YYYY-MM-DD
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
            return;
        }

        String js =
            "javascript:(function(){" +
            "  var targetDay   = " + targetDay   + ";" +
            "  var targetMonth = " + targetMonth + ";" +
            "  var targetYear  = " + targetYear  + ";" +
            "" +
            "  // 1) Find date input" +
            "  var input = null;" +
            "  var inputs = document.querySelectorAll('input');" +
            "  for (var i=0; i<inputs.length; i++){" +
            "    var ph = (inputs[i].placeholder || '').toLowerCase();" +
            "    var id = (inputs[i].id || '').toLowerCase();" +
            "    if (ph.indexOf('dd/mm') !== -1 || id.indexOf('date') !== -1){" +
            "      input = inputs[i]; break;" +
            "    }" +
            "  }" +
            "  if (!input) { console.log('DATE_INPUT_NOT_FOUND'); return; }" +
            "" +
            "  // 2) Open calendar" +
            "  input.focus();" +
            "  input.click();" +
            "" +
            "  // 3) Wait for calendar DOM" +
            "  var openAttempts = 0;" +
            "  var openTimer = setInterval(function(){" +
            "    openAttempts++;" +
            "    var cal = document.querySelector('.ui-datepicker, .p-datepicker, .mat-calendar, [class*=\"datepicker\"]');" +
            "    if (!cal) {" +
            "      if (openAttempts > 20) { console.log('CALENDAR_NOT_OPEN'); clearInterval(openTimer); }" +
            "      return;" +
            "    }" +
            "    clearInterval(openTimer);" +
            "    navigateToMonth();" +
            "  }, 300);" +
            "" +
            "  function getHeaderText(){" +
            "    var sels = ['.ui-datepicker-title', '.p-datepicker-title', '.mat-calendar-period-button', '.ui-datepicker-header'];" +
            "    for (var i=0; i<sels.length; i++){" +
            "      var el = document.querySelector(sels[i]);" +
            "      if (el && el.innerText) return el.innerText.trim();" +
            "    }" +
            "    return '';" +
            "  }" +
            "" +
            "  function currentMonthYear(){" +
            "    var txt = getHeaderText();" +
            "    if (!txt) return null;" +
            "    var months = {jan:1,feb:2,mar:3,apr:4,may:5,jun:6,jul:7,aug:8,sep:9,oct:10,nov:11,dec:12};" +
            "    var m = txt.match(/([A-Za-z]+)\\s+(\\d{4})/);" +
            "    if (!m) return null;" +
            "    var mk = m[1].substring(0,3).toLowerCase();" +
            "    if (!months[mk]) return null;" +
            "    return { month: months[mk], year: parseInt(m[2],10) };" +
            "  }" +
            "" +
            "  function navigateToMonth(){" +
            "    var attempts = 0;" +
            "    var timer = setInterval(function(){" +
            "      attempts++;" +
            "      var cur = currentMonthYear();" +
            "      if (!cur) { if (attempts > 20) { clearInterval(timer); selectDay(); } return; }" +
            "      var diff = (targetYear - cur.year) * 12 + (targetMonth - cur.month);" +
            "      if (diff === 0) { clearInterval(timer); selectDay(); return; }" +
            "      var btn = document.querySelector(diff > 0" +
            "        ? '.ui-datepicker-next, .p-datepicker-next, .mat-calendar-next-button, button[aria-label*=\"Next\"]'" +
            "        : '.ui-datepicker-prev, .p-datepicker-prev, .mat-calendar-previous-button, button[aria-label*=\"Previous\"]');" +
            "      if (!btn || btn.disabled) { clearInterval(timer); selectDay(); return; }" +
            "      btn.click();" +
            "      if (attempts > 30) clearInterval(timer);" +
            "    }, 600);" +
            "  }" +
            "" +
            "  function selectDay(){" +
            "    setTimeout(function(){" +
            "      var target = String(targetDay);" +
            "      var clicked = false;" +
            "" +
            "      // STRATEGY 1: PrimeNG / jQuery UI calendar (IRCTC current)" +
            "      var pCells = document.querySelectorAll(" +
            "        '.ui-datepicker-calendar td:not(.ui-datepicker-other-month) > a, ' +" +
            "        '.ui-datepicker-calendar td:not(.ui-datepicker-other-month) > span, ' +" +
            "        '.p-datepicker-calendar td:not(.p-datepicker-other-month) > span, ' +" +
            "        '.p-datepicker-calendar td:not(.p-datepicker-other-month) > a'" +
            "      );" +
            "      for (var i=0; i<pCells.length; i++){" +
            "        var cell = pCells[i];" +
            "        var txt = (cell.innerText || cell.textContent || '').trim();" +
            "        if (txt === target){" +
            "          if (cell.classList.contains('ui-state-disabled') || cell.classList.contains('p-disabled')) continue;" +
            "          cell.click();" +
            "          clicked = true;" +
            "          console.log('CLICKED_DAY ' + target);" +
            "          break;" +
            "        }" +
            "      }" +
            "" +
            "      // STRATEGY 2: Angular Material calendar" +
            "      if (!clicked){" +
            "        var mCells = document.querySelectorAll('.mat-calendar-body-cell:not(.mat-calendar-body-disabled)');" +
            "        for (var j=0; j<mCells.length; j++){" +
            "          var t2 = (mCells[j].innerText || '').trim();" +
            "          if (t2 === target) { mCells[j].click(); clicked = true; console.log('CLICKED_DAY_MAT ' + target); break; }" +
            "        }" +
            "      }" +
            "" +
            "      // STRATEGY 3: Generic fallback inside active month tbody" +
            "      if (!clicked){" +
            "        var tbs = document.querySelectorAll('.ui-datepicker-calendar tbody, .p-datepicker-calendar tbody, .mat-calendar-body');" +
            "        for (var t=0; t<tbs.length; t++){" +
            "          var tds = tbs[t].querySelectorAll('td');" +
            "          for (var k=0; k<tds.length; k++){" +
            "            var td = tds[k];" +
            "            if (td.classList.contains('ui-datepicker-other-month') ||" +
            "                td.classList.contains('p-datepicker-other-month') ||" +
            "                td.classList.contains('ui-state-disabled') ||" +
            "                td.classList.contains('p-disabled')) continue;" +
            "            var tt = (td.innerText || td.textContent || '').trim();" +
            "            if (tt === target){" +
            "              var inner = td.querySelector('a, span, button');" +
            "              (inner || td).click();" +
            "              clicked = true;" +
            "              console.log('CLICKED_DAY_FALLBACK ' + target);" +
            "              break;" +
            "            }" +
            "          }" +
            "          if (clicked) break;" +
            "        }" +
            "      }" +
            "" +
            "      if (!clicked){" +
            "        console.log('DAY_NOT_FOUND ' + target + ' header=' + getHeaderText());" +
            "      }" +
            "    }, 1000);" +
            "  }" +
            "})()";

        webView.evaluateJavascript(js, null);
    }

    // ==================== STEP 9: Quota ====================
    private void selectQuota() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var sel = document.querySelector('select[id*=\"quota\"], select[formcontrolname*=\"quota\"]');" +
            "if(sel){ sel.value = '" + quota + "'; sel.dispatchEvent(new Event('change', {bubbles:true})); }" +
            "})()", null);
    }

    // ==================== STEP 10: Class ====================
    private void selectClass() {
        webView.evaluateJavascript(
            "javascript:(function(){" +
            "var sel = document.querySelector('select[id*=\"class\"], select[formcontrolname*=\"class\"]');" +
            "if(sel){ sel.value = '" + trainClass + "'; sel.dispatchEvent(new Event('change', {bubbles:true})); }" +
            "})()", null);
    }

    // ==================== STEP 11: Search ====================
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

    // ==================== STEP 12: First Train ====================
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
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        getSharedPreferences("PKData", MODE_PRIVATE).edit().putBoolean("autoFillActive", false).apply();
    }
}
