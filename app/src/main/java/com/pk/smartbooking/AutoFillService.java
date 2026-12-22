package com.pk.smartbooking;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class AutoFillService extends AccessibilityService {

    private long lastRun = 0;
    private long startTime = 0;
    private boolean languageClicked = false;
    private boolean menuClicked = false;
    private boolean loginClicked = false;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.getEventType() != AccessibilityEvent.TYPE_VIEW_FOCUSED &&
            event.getEventType() != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            return;
        }

        CharSequence pkg = event.getPackageName();
        if (pkg == null) return;
        if (!pkg.toString().toLowerCase().contains("com.pk.smartbooking")) return;

        SharedPreferences prefsCheck = getSharedPreferences("PKData", Context.MODE_PRIVATE);
        if (!prefsCheck.getBoolean("autoFillActive", false)) {
            // Jab tak Start Auto Booking na dabaye, kuch na karein
            startTime = 0;
            languageClicked = false;
            menuClicked = false;
            loginClicked = false;
            return;
        }

        // Pehli baar start hone par time note karein
        if (startTime == 0) {
            startTime = System.currentTimeMillis();
            Toast.makeText(this, "IRCTC load hone ka wait (15 sec)...", Toast.LENGTH_SHORT).show();
            return;
        }

        // Kam se kam 15 second wait karein
        long elapsed = System.currentTimeMillis() - startTime;
        if (elapsed < 15000) return;

        long now = System.currentTimeMillis();
        if (now - lastRun < 2500) return;
        lastRun = now;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        // Step 1: English popup par click
        if (!languageClicked) {
            if (clickEnglish(root)) {
                languageClicked = true;
                Toast.makeText(this, "English selected", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Step 2: Hamburger menu (≡) par click
        if (!menuClicked) {
            if (clickByDesc(root, "navigation") || clickByDesc(root, "menu") || clickByDesc(root, "drawer")) {
                menuClicked = true;
                Toast.makeText(this, "Menu clicked", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Step 3: LOGIN / REGISTER par click
        if (!loginClicked) {
            if (clickByText(root, "login / register") || clickByText(root, "login/register")) {
                loginClicked = true;
                Toast.makeText(this, "Login/Register clicked", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Step 4: Login boxes fill karein (sirf jab login clicked ho chuka ho)
        if (loginClicked) {
            SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
            String userId = prefs.getString("userId", "");
            String password = prefs.getString("password", "");
            String mpin = prefs.getString("mpin", "");

            List<AccessibilityNodeInfo> editBoxes = findAllInputs(root);
            if (editBoxes == null || editBoxes.isEmpty()) return;

            for (AccessibilityNodeInfo box : editBoxes) {
                CharSequence hint = box.getHintText();
                String h = hint != null ? hint.toString().toLowerCase() : "";
                String id = box.getViewIdResourceName() != null ? box.getViewIdResourceName().toLowerCase() : "";

                if (id.contains("user") || h.contains("user") || h.contains("username")) {
                    fillField(box, userId);
                } else if (id.contains("pass") || h.contains("password")) {
                    fillField(box, password);
                } else if (id.contains("mpin") || h.contains("mpin")) {
                    fillField(box, mpin);
                }
            }
        }
    }

    private boolean clickEnglish(AccessibilityNodeInfo root) {
        if (root == null) return false;
        CharSequence text = root.getText();
        CharSequence desc = root.getContentDescription();
        String t = text != null ? text.toString().trim().toLowerCase() : "";
        String d = desc != null ? desc.toString().trim().toLowerCase() : "";

        if (t.equals("english") || d.equals("english") || t.contains("english")) {
            AccessibilityNodeInfo clickable = root;
            while (clickable != null && !clickable.isClickable()) {
                clickable = clickable.getParent();
            }
            if (clickable != null) {
                clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return true;
            }
            root.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            return true;
        }

        int childCount = root.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null && clickEnglish(child)) return true;
        }
        return false;
    }

    private boolean clickByText(AccessibilityNodeInfo root, String textToFind) {
        if (root == null) return false;
        CharSequence text = root.getText();
        CharSequence desc = root.getContentDescription();
        String t = text != null ? text.toString().toLowerCase() : "";
        String d = desc != null ? desc.toString().toLowerCase() : "";

        if (t.contains(textToFind) || d.contains(textToFind)) {
            AccessibilityNodeInfo clickable = root;
            while (clickable != null && !clickable.isClickable()) {
                clickable = clickable.getParent();
            }
            if (clickable != null) {
                clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return true;
            }
            root.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            return true;
        }

        int childCount = root.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null && clickByText(child, textToFind)) return true;
        }
        return false;
    }

    private boolean clickByDesc(AccessibilityNodeInfo root, String descToFind) {
        if (root == null) return false;
        CharSequence desc = root.getContentDescription();
        String d = desc != null ? desc.toString().toLowerCase() : "";
        if (d.contains(descToFind)) {
            AccessibilityNodeInfo clickable = root;
            while (clickable != null && !clickable.isClickable()) {
                clickable = clickable.getParent();
            }
            if (clickable != null) {
                clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return true;
            }
        }
        int childCount = root.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null && clickByDesc(child, descToFind)) return true;
        }
        return false;
    }

    private List<AccessibilityNodeInfo> findAllInputs(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> result = new ArrayList<>();
        if (root == null) return result;

        CharSequence className = root.getClassName();
        if (className != null) {
            String cls = className.toString().toLowerCase();
            if (cls.contains("edittext") || cls.contains("textinput")) {
                if (root.isEditable()) {
                    result.add(root);
                }
            }
        }

        int childCount = root.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null) result.addAll(findAllInputs(child));
        }
        return result;
    }

    private void fillField(AccessibilityNodeInfo node, String value) {
        if (node == null || value == null || value.isEmpty()) return;
        Bundle args = new Bundle();
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value);
        node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
    }

    @Override
    public void onInterrupt() {}
}
