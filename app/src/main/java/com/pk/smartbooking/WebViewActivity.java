package com.pk.smartbooking;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.inputmethod.InputMethodManager;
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
    private String trainNo;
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
        trainClass = prefs.getString("class", "SL").trim().toUpperCase();
        trainNo = prefs.getString("trainNo", "").trim();

        webView = findViewById(R.id.webView);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);
        ws.setJavaScriptCanOpenWindowsAutomatically(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Page load hote hi English click try karo
                startFastFlow();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage cm) {
                Log.d("IRCTC_JS", cm.message() + " (Line: " + cm.lineNumber() + ")");
                return true;
            }
        });

        webView.addJavascriptInterface(new WebAppInterface(), "AndroidBridge");

        webView.loadUrl("https://www.irctc.co.in/nget/train-search");
    }

    // ==================== SMART FAST FLOW (Poll-based) ====================
    private void startFastFlow() {
        // Step 1: English button ready hone ka wait
        waitForElement(
            "(function(){ var b=document.querySelectorAll('button,a,div'); for(var i=0;i<b.length;i++){ if((b[i].innerText||'').trim().toLowerCase()==='english') return true; } return false; })()",
            () -> {
                clickEnglish();
                // Step 2: Hamburger ready wait
                waitForElement(
                    "!!document.querySelector('button[aria-label*=\"menu\"],.hamburger,.menu-icon,.navbar-toggler')",
                    () -> {
                        clickHamburger();
                        // Step 3: Login/Register ready wait
                        waitForElement(
                            "(function(){ var b=document.querySelectorAll('button,a,div,span'); for(var i=0;i<b.length;i++){ var t=(b[i].innerText||'').trim().toLowerCase(); if(t==='login / register'||t==='login/register') return true; } return false; })()",
                            () -> {
                                clickLoginRegister();
                                // Step 4: Login form input ready wait
                                waitForElement(
                                    "!!document.querySelector('input[formcontrolname=\"userName\"],input[id*=\"user\"]')",
                                    () -> {
                                        fillLogin();
                                        // Step 5: Sign In button ready wait
                                        waitForElement(
                                            "(function(){ var b=document.querySelectorAll('button,input[type=\"submit\"]'); for(var i=0;i<b.length;i++){ var t=(b[i].innerText||b[i].value||'').trim().toLowerCase(); if(t==='sign in'||t==='login'||t==='signin') return true; } return false; })()",
                                            () -> {
                                                clickSignIn();
                                                // Step 6: From input ready wait
                                                waitForElement(
                                                    "!!document.querySelector('input[id*=\"origin\"],input[placeholder*=\"From\"]')",
                                                    () -> {
                                                        fillFrom();
                                                        // Step 7: To input ready wait
                                                        waitForElement(
                                                            "!!document.querySelector('input[id*=\"destination\"],input[placeholder*=\"To\"]')",
                                                            () -> {
                                                                fillTo();
                                                                // Step 8: Date input ready wait
                                                                waitForElement(
                                                                    "!!document.querySelector('input[placeholder*=\"dd/mm\"],input[id*=\"date\"]')",
                                                                    () -> {
                                                                        fillDate();
                                                                        // Step 9: Quota + Class + Search
                                                                        waitForElement(
                                                                            "!!document.querySelector('select[id*=\"quota\"],select[formcontrolname*=\"quota\"]')",
                                                                            () -> {
                                                                                selectQuota();
                                                                                selectClass();
                                                                                waitForElement(
                                                                                    "(function(){ var b=document.querySelectorAll('button'); for(var i=0;i<b.length;i++){ var t=(b[i].innerText||'').trim().toLowerCase(); if(t==='search trains'||t==='search') return true; } return false; })()",
                                                                                    () -> {
                                                                                        clickSearch();
                                                                                        // Step 10: Train list ready wait
                                                                                        if (!trainNo.isEmpty()) {
                                                                                            waitForElement(
                                                                                                "(function(){ var t=document.body.innerText||''; return t.indexOf('" + trainNo + "')!==-1 && t.indexOf('BOOK NOW')!==-1; })()",
                                                                                                () -> {
                                                                                                    selectSavedTrainAndClassBox();
                                                                                                    // Step 11: Class Tab ready
                                                                                                    mainHandler.postDelayed(() -> {
                                                                                                        clickSubClassTab();
                                                                                                        // Step 12: Availability ready
                                                                                                        mainHandler.postDelayed(() -> {
                                                                                                            clickAvailabilitySeat();
                                                                                                            // Step 13: Book Now
                                                                                                            mainHandler.postDelayed(this::clickBookNow, 1000);
                                                                                                        }, 1500);
                                                                                                    }, 1500);
                                                                                                },
                                                                                                15000
                                                                                            );
                                                                                        } else {
                                                                                            showToast("NO_TRAIN_NUMBER_SAVED");
                                                                                        }
                                                                                    },
                                                                                    10000
                                                                                );
                                                                            },
                                                                            5000
                                                                        );
                                                                    },
                                                                    8000
                                                                );
                                                            },
                                                            5000
                                                        );
                                                    },
                                                    10000
                                                );
                                            },
                                            5000
                                        );
                                    },
                                    10000
                                );
                            },
                            10000
                        );
                    },
                    10000
                );
            },
            20000
        );
    }

    // ==================== SMART WAIT HELPER ====================
    private void waitForElement(String jsCheck, Runnable onReady, int maxWaitMs) {
        final long start = System.currentTimeMillis();
        final Runnable[] poll = new Runnable[1];
        poll[0] = () -> {
            if (System.currentTimeMillis() - start > maxWaitMs) {
                Log.e("IRCTC_JS", "Timeout waiting for: " + jsCheck);
                return;
            }
            webView.evaluateJavascript("javascript:(function(){ return " + jsCheck + " ? 'true' : 'false'; })()", result -> {
                if (result != null && result.contains("true")) {
                    mainHandler.post(onReady);
                } else {
                    mainHandler.postDelayed(poll[0], 300);
                }
            });
        };
        mainHandler.post(poll[0]);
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
            "      for(var j=0; j<items.length; j++){" +
            "        var txt = (items[j].innerText || '').toLowerCase();" +
            "        if(txt.indexOf(val.toLowerCase()) !== -1){" +
            "          items[j].click(); clearInterval(timer); if(document.activeElement) document.activeElement.blur(); return;" +
            "        }" +
            "      }" +
            "      if(attempts > 10) clearInterval(timer);" +
            "    }, 200);" +
            "    return;" +
            "  }" +
            "  el.value += val.charAt(i);" +
            "  el.dispatchEvent(new Event('input', {bubbles:true}));" +
            "  i++; setTimeout(typeChar, 30);" +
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
            "      for(var j=0; j<items.length; j++){" +
            "        var txt = (items[j].innerText || '').toLowerCase();" +
            "        if(txt.indexOf(val.toLowerCase()) !== -1){" +
            "          items[j].click(); clearInterval(timer); if(document.activeElement) document.activeElement.blur(); return;" +
            "        }" +
            "      }" +
            "      if(attempts > 10) clearInterval(timer);" +
            "    }, 200);" +
            "    return;" +
            "  }" +
            "  el.value += val.charAt(i);" +
            "  el.dispatchEvent(new Event('input', {bubbles:true}));" +
            "  i++; setTimeout(typeChar, 30);" +
            "}" +
            "typeChar();" +
            "})()", null);
    }

    // ==================== 8. Date ====================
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

        runOnUiThread(this::hideKeyboardNative);

        String jsOpen =
            "javascript:(function(){" +
            "  if(document.activeElement && document.activeElement.blur) document.activeElement.blur();" +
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
            "  input.setAttribute('readonly','true');" +
            "  input.scrollIntoView({block:'center'});" +
            "  var wrapper = input.closest('.p-calendar, .ui-calendar, .form-group, .p-inputgroup, [class*=\"date\"]') || input.parentElement;" +
            "  var icon = null;" +
            "  if(wrapper){" +
            "    icon = wrapper.querySelector('.p-datepicker-trigger, .ui-datepicker-trigger, .pi-calendar, .fa-calendar, span[class*=\"calendar\"], i[class*=\"calendar\"], img[class*=\"calendar\"], svg, button');" +
            "  }" +
            "  if(!icon && input.parentElement){" +
            "    var sibs = input.parentElement.querySelectorAll('span, i, button, div');" +
            "    for(var s=0; s<sibs.length; s++){" +
            "      var cls = (sibs[s].className || '').toString().toLowerCase();" +
            "      if(cls.indexOf('cal') !== -1 || cls.indexOf('date') !== -1){ icon = sibs[s]; break; }" +
            "    }" +
            "  }" +
            "  if(icon){" +
            "    icon.click();" +
            "    icon.dispatchEvent(new MouseEvent('mousedown',{bubbles:true}));" +
            "    icon.dispatchEvent(new MouseEvent('mouseup',{bubbles:true}));" +
            "  } else {" +
            "    input.click();" +
            "  }" +
            "  AndroidBridge.hideKeyboard();" +
            "  AndroidBridge.showToast('OPENING_CALENDAR');" +
            "})()";
        webView.evaluateJavascript(jsOpen, null);

        mainHandler.postDelayed(() -> {
            hideKeyboardNative();
            String jsSelect =
                "javascript:(function(){" +
                "  var targetDay=" + targetDay + ", targetMonth=" + targetMonth + ", targetYear=" + targetYear + ";" +
                "  var openTries = 0;" +
                "  var openTimer = setInterval(function(){" +
                "    openTries++;" +
                "    var cal=document.querySelector('.p-datepicker,.ui-datepicker,.p-datepicker-panel,.mat-calendar,[class*=\"datepicker\"],[class*=\"calendar-panel\"]');" +
                "    if(!cal){" +
                "      if(openTries >= 15){ clearInterval(openTimer); AndroidBridge.showToast('CALENDAR_NOT_OPEN'); }" +
                "      return;" +
                "    }" +
                "    clearInterval(openTimer);" +
                "    navigate();" +
                "  }, 150);" +
                "  function getHeader(){" +
                "    var sels=['.p-datepicker-title','.ui-datepicker-title','.p-datepicker-header','.p-datepicker-month','.p-datepicker-year','.ui-datepicker-header'];" +
                "    var txt='';" +
                "    for(var i=0;i<sels.length;i++){" +
                "      var els=document.querySelectorAll(sels[i]);" +
                "      for(var k=0;k<els.length;k++){" +
                "        if(els[k] && els[k].innerText) txt += ' ' + els[k].innerText.trim();" +
                "      }" +
                "    }" +
                "    return txt.trim();" +
                "  }" +
                "  function curMY(){" +
                "    var txt=getHeader(); if(!txt)return null;" +
                "    var months={jan:1,feb:2,mar:3,apr:4,may:5,jun:6,jul:7,aug:8,sep:9,oct:10,nov:11,dec:12};" +
                "    var m=txt.match(/([A-Za-z]+)\\s*(\\d{4})/);" +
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
                "      if(!cur){ if(attempts>20){clearInterval(t); waitAndPick();} return; }" +
                "      var diff=(targetYear-cur.year)*12+(targetMonth-cur.month);" +
                "      if(diff<=0){ clearInterval(t); waitAndPick(); return; }" +
                "      var nextBtn=document.querySelector('.p-datepicker-next, .ui-datepicker-next, button[aria-label*=\"Next\"], button[aria-label*=\"next\"]');" +
                "      if(!nextBtn){" +
                "        var hs=document.querySelectorAll('.p-datepicker-header button, .ui-datepicker-header a');" +
                "        for(var h=0;h<hs.length;h++){ if((hs[h].className||'').indexOf('next')!==-1){ nextBtn=hs[h]; break; } }" +
                "      }" +
                "      if(!nextBtn || nextBtn.disabled){ clearInterval(t); waitAndPick(); return; }" +
                "      nextBtn.click();" +
                "      if(attempts>3) clearInterval(t);" +
                "    }, 250);" +
                "  }" +
                "  function waitAndPick(){ setTimeout(function(){ pick(); }, 250); }" +
                "  function doNativeTap(el){" +
                "    try {" +
                "      var r = el.getBoundingClientRect();" +
                "      var dpr = window.devicePixelRatio || 1;" +
                "      var x = Math.round((r.left + r.width/2) * dpr);" +
                "      var y = Math.round((r.top + r.height/2) * dpr);" +
                "      AndroidBridge.nativeTap(x, y);" +
                "    } catch(e){}" +
                "  }" +
                "  function pick(){" +
                "    var target=String(targetDay); var done=false;" +
                "    var panel = document.querySelector('.p-datepicker-panel, .ui-datepicker, .p-datepicker, [class*=\"datepicker\"]');" +
                "    if(!panel){ AndroidBridge.showToast('PANEL_GONE'); return; }" +
                "    var table = panel.querySelector('.p-datepicker-calendar, .ui-datepicker-calendar, table');" +
                "    if(table){" +
                "      var cells = table.querySelectorAll('td > span, td > a, td');" +
                "      for(var i=0; i<cells.length; i++){" +
                "        var c = cells[i];" +
                "        var txt = (c.innerText || c.textContent || '').trim();" +
                "        if(txt !== target) continue;" +
                "        var cls = (c.className || '').toString().toLowerCase();" +
                "        if(cls.indexOf('disabled') !== -1) continue;" +
                "        var td = c.closest('td');" +
                "        if(td){" +
                "          var tdCls = (td.className || '').toString().toLowerCase();" +
                "          if(tdCls.indexOf('disabled') !== -1 || tdCls.indexOf('other-month') !== -1) continue;" +
                "        }" +
                "        c.click();" +
                "        c.dispatchEvent(new MouseEvent('mousedown',{bubbles:true}));" +
                "        c.dispatchEvent(new MouseEvent('mouseup',{bubbles:true}));" +
                "        doNativeTap(c);" +
                "        done = true;" +
                "        break;" +
                "      }" +
                "    }" +
                "    if(!done){" +
                "      var all = panel.querySelectorAll('span, a, button');" +
                "      for(var j=0; j<all.length; j++){" +
                "        var e = all[j];" +
                "        var et = (e.innerText || e.textContent || '').trim();" +
                "        if(et !== target) continue;" +
                "        var ecls = (e.className || '').toString().toLowerCase();" +
                "        if(ecls.indexOf('disabled') !== -1) continue;" +
                "        var etd = e.closest('td');" +
                "        if(etd){" +
                "          var tdcls = (etd.className || '').toString().toLowerCase();" +
                "          if(tdcls.indexOf('disabled') !== -1 || tdcls.indexOf('other-month') !== -1) continue;" +
                "        }" +
                "        e.click();" +
                "        doNativeTap(e);" +
                "        done = true;" +
                "        break;" +
                "      }" +
                "    }" +
                "  }" +
                "})()";
            webView.evaluateJavascript(jsSelect, null);
        }, 350);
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

    // ==================== STEP 1: Saved Train + Class Box Click ====================
    private void selectSavedTrainAndClassBox() {
        if (trainNo == null || trainNo.isEmpty()) return;

        String js =
            "javascript:(function(){" +
            "  var wantedTrain = '" + trainNo + "'.trim();" +
            "  var wantedClass = '" + trainClass + "'.trim().toUpperCase();" +
            "  var allEls = document.querySelectorAll('div, li, section, article');" +
            "  var trainCard = null; var bestLen = 999999;" +
            "  for(var i=0; i<allEls.length; i++){" +
            "    var txt = (allEls[i].innerText || '').toUpperCase();" +
            "    if(txt.indexOf('(' + wantedTrain + ')') !== -1 && txt.indexOf('BOOK NOW') !== -1){" +
            "      if(txt.length < bestLen){ bestLen = txt.length; trainCard = allEls[i]; }" +
            "    }" +
            "  }" +
            "  if(!trainCard){" +
            "    for(var j=0; j<allEls.length; j++){" +
            "      var t2 = (allEls[j].innerText || '').toUpperCase();" +
            "      if(t2.indexOf(wantedTrain) !== -1 && t2.indexOf('BOOK NOW') !== -1 && t2.length < bestLen){" +
            "        bestLen = t2.length; trainCard = allEls[j];" +
            "      }" +
            "    }" +
            "  }" +
            "  if(!trainCard){ AndroidBridge.showToast('STEP1_TRAIN_NOT_FOUND'); return; }" +
            "  trainCard.scrollIntoView({block:'center'});" +
            "  var map = {'SL':'SLEEPER', '3A':'AC 3 TIER', '2A':'AC 2 TIER', '1A':'AC FIRST', 'CC':'AC CHAIR', 'EC':'EXECUTIVE', '3E':'AC 3 ECONOMY'};" +
            "  var classBoxTxt = map[wantedClass] || wantedClass;" +
            "  var candidates = trainCard.querySelectorAll('button, label, span, p, div, a');" +
            "  var targetEl = null; var targetLen = 999999;" +
            "  for(var b=0; b<candidates.length; b++){" +
            "    var bt = (candidates[b].innerText || '').toUpperCase().trim();" +
            "    if(bt.length === 0) continue;" +
            "    if(bt.length < 80 && (bt.indexOf('(' + wantedClass + ')') !== -1 || bt.indexOf(classBoxTxt) !== -1)){" +
            "      if(bt.length < targetLen){ targetLen = bt.length; targetEl = candidates[b]; }" +
            "    }" +
            "  }" +
            "  if(!targetEl){ AndroidBridge.showToast('STEP1_CLASS_NOT_IN_TRAIN_' + wantedClass); return; }" +
            "  targetEl.scrollIntoView({block:'center'});" +
            "  targetEl.click();" +
            "})()";
        webView.evaluateJavascript(js, null);
    }

    // ==================== STEP 2: Class Tab Click ====================
    private void clickSubClassTab() {
        if (trainNo == null || trainNo.isEmpty()) return;

        String js =
            "javascript:(function(){" +
            "  var wantedTrain = '" + trainNo + "'.trim();" +
            "  var wantedClass = '" + trainClass + "'.trim().toUpperCase();" +
            "  var allEls = document.querySelectorAll('div, li, section, article');" +
            "  var trainCard = null; var bestLen = 999999;" +
            "  for(var i=0; i<allEls.length; i++){" +
            "    var txt = (allEls[i].innerText || '').toUpperCase();" +
            "    if(txt.indexOf('(' + wantedTrain + ')') !== -1 && txt.indexOf('BOOK NOW') !== -1){" +
            "      if(txt.length < bestLen){ bestLen = txt.length; trainCard = allEls[i]; }" +
            "    }" +
            "  }" +
            "  if(!trainCard) return;" +
            "  var tabs = trainCard.querySelectorAll('span, div, button, label, li, a');" +
            "  for(var t=0; t<tabs.length; t++){" +
            "    var val = (tabs[t].innerText || '').trim().toUpperCase();" +
            "    if(val === wantedClass){" +
            "      tabs[t].scrollIntoView({block:'center'});" +
            "      tabs[t].click();" +
            "      return;" +
            "    }" +
            "  }" +
            "})()";
        webView.evaluateJavascript(js, null);
    }

    // ==================== STEP 3: Availability Seat Box ====================
    private void clickAvailabilitySeat() {
        if (trainNo == null || trainNo.isEmpty()) return;

        String js =
            "javascript:(function(){" +
            "  var wantedTrain = '" + trainNo + "'.trim();" +
            "  var allEls = document.querySelectorAll('div, li, section, article');" +
            "  var trainCard = null; var bestLen = 999999;" +
            "  for(var i=0; i<allEls.length; i++){" +
            "    var txt = (allEls[i].innerText || '').toUpperCase();" +
            "    if(txt.indexOf('(' + wantedTrain + ')') !== -1 && txt.indexOf('BOOK NOW') !== -1){" +
            "      if(txt.length < bestLen){ bestLen = txt.length; trainCard = allEls[i]; }" +
            "    }" +
            "  }" +
            "  if(!trainCard) return;" +
            "  var boxes = trainCard.querySelectorAll('div, span, button, label, p');" +
            "  var target = null; var targetLen = 999999;" +
            "  for(var b=0; b<boxes.length; b++){" +
            "    var t = (boxes[b].innerText || '').toUpperCase().trim();" +
            "    if(t.length === 0 || t.length > 60) continue;" +
            "    if(t.indexOf('AVAILABLE') !== -1 || t.indexOf('AVL') !== -1 || t.indexOf('RAC') !== -1){" +
            "      if(t.length < targetLen){ targetLen = t.length; target = boxes[b]; }" +
            "    }" +
            "  }" +
            "  if(!target) return;" +
            "  target.scrollIntoView({block:'center'});" +
            "  target.click();" +
            "})()";
        webView.evaluateJavascript(js, null);
    }

    // ==================== STEP 4: Book Now Click ====================
    private void clickBookNow() {
        if (trainNo == null || trainNo.isEmpty()) return;

        String js =
            "javascript:(function(){" +
            "  var wantedTrain = '" + trainNo + "'.trim();" +
            "  var allEls = document.querySelectorAll('div, li, section, article');" +
            "  var trainCard = null; var bestLen = 999999;" +
            "  for(var i=0; i<allEls.length; i++){" +
            "    var txt = (allEls[i].innerText || '').toUpperCase();" +
            "    if(txt.indexOf('(' + wantedTrain + ')') !== -1 && txt.indexOf('BOOK NOW') !== -1){" +
            "      if(txt.length < bestLen){ bestLen = txt.length; trainCard = allEls[i]; }" +
            "    }" +
            "  }" +
            "  if(!trainCard) return;" +
            "  var btns = trainCard.querySelectorAll('button, a');" +
            "  for(var b=0; b<btns.length; b++){" +
            "    var t = (btns[b].innerText || '').trim().toLowerCase();" +
            "    if(t.indexOf('book now') !== -1){" +
            "      btns[b].scrollIntoView({block:'center'});" +
            "      btns[b].click();" +
            "      AndroidBridge.showToast('BOOK_NOW_CLICKED');" +
            "      return;" +
            "    }" +
            "  }" +
            "})()";
        webView.evaluateJavascript(js, null);
    }

    private void showToast(final String msg) {
        runOnUiThread(() -> Toast.makeText(WebViewActivity.this, msg, Toast.LENGTH_SHORT).show());
    }

    private void hideKeyboardNative() {
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && webView != null) {
                imm.hideSoftInputFromWindow(webView.getWindowToken(), 0);
            }
        } catch (Exception e) {
            Log.e("IRCTC_JS", "hideKeyboardNative error", e);
        }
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
        @JavascriptInterface public void selectSavedTrainAndClassBox() { runOnUiThread(() -> WebViewActivity.this.selectSavedTrainAndClassBox()); }
        @JavascriptInterface public void clickSubClassTab() { runOnUiThread(() -> WebViewActivity.this.clickSubClassTab()); }
        @JavascriptInterface public void clickAvailabilitySeat() { runOnUiThread(() -> WebViewActivity.this.clickAvailabilitySeat()); }
        @JavascriptInterface public void clickBookNow() { runOnUiThread(() -> WebViewActivity.this.clickBookNow()); }

        @JavascriptInterface
        public void showToast(final String msg) {
            WebViewActivity.this.showToast(msg);
        }

        @JavascriptInterface
        public void hideKeyboard() {
            runOnUiThread(() -> hideKeyboardNative());
        }

        @JavascriptInterface
        public void nativeTap(final int x, final int y) {
            runOnUiThread(() -> {
                try {
                    long downTime = SystemClock.uptimeMillis();
                    MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0);
                    MotionEvent up   = MotionEvent.obtain(downTime, downTime + 60, MotionEvent.ACTION_UP, x, y, 0);
                    webView.dispatchTouchEvent(down);
                    webView.postDelayed(() -> {
                        webView.dispatchTouchEvent(up);
                        up.recycle();
                    }, 60);
                    down.recycle();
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
