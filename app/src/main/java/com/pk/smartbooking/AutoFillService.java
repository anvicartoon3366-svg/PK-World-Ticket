package com.pk.smartbooking;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

public class AutoFillService extends AccessibilityService {

    private long startTime = 0;
    private boolean englishClicked = false;
    private long englishClickTime = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        CharSequence pkg = event.getPackageName();
        if (pkg == null) return;
        if (!pkg.toString().toLowerCase().contains("com.pk.smartbooking")) return;

        SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
        boolean active = prefs.getBoolean("autoFillActive", false);

        if (!active) {
            startTime = 0;
            englishClicked = false;
            englishClickTime = 0;
            return;
        }

        // 1. Pehli baar active hone par time note karein
        if (startTime == 0) {
            startTime = System.currentTimeMillis();
            Toast.makeText(this, "Wait 10 sec for IRCTC load...", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. 10 second wait
        long elapsed = System.currentTimeMillis() - startTime;
        if (elapsed < 10000) return;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        // 3. English popup par click (sirf ek baar)
        if (!englishClicked) {
            if (clickEnglish(root)) {
                englishClicked = true;
                englishClickTime = System.currentTimeMillis();
                Toast.makeText(this, "English clicked!", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        // 4. 5 second wait after English click
        long afterClick = System.currentTimeMillis() - englishClickTime;
        if (afterClick < 5000) return;

        // 5. (Yahan aage ke steps aayenge — abhi sirf wait)
    }

    private boolean clickEnglish(AccessibilityNodeInfo root) {
        if (root == null) return false;

        CharSequence text = root.getText();
        CharSequence desc = root.getContentDescription();
        String t = text != null ? text.toString().trim().toLowerCase() : "";
        String d = desc != null ? desc.toString().trim().toLowerCase() : "";

        if (t.equals("english") || d.equals("english") || t.contains("english") || d.contains("english")) {
            AccessibilityNodeInfo target = root;
            while (target != null) {
                if (target.isClickable()) {
                    target.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    return true;
                }
                target = target.getParent();
            }
            root.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            return true;
        }

        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null && clickEnglish(child)) return true;
        }
        return false;
    }

    @Override
    public void onInterrupt() {}
}
