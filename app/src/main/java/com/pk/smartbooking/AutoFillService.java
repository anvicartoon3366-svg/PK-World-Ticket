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
    private long lastClick = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.getEventType() != AccessibilityEvent.TYPE_VIEW_FOCUSED &&
            event.getEventType() != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastRun < 2000) return;
        lastRun = now;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        CharSequence pkg = event.getPackageName();
        if (pkg == null) return;
        String packageName = pkg.toString().toLowerCase();
        if (!packageName.contains("com.pk.smartbooking")) return;

        // 1. Language popup: pehle English par click
        if (clickLanguageEnglish(root)) {
            Toast.makeText(this, "English selected", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Hamburger menu (≡) par click - jo teen lines wala icon hai
        if (clickHamburger(root)) {
            Toast.makeText(this, "Menu khula", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Menu mein LOGIN / REGISTER par click
        if (clickLoginRegister(root)) {
            Toast.makeText(this, "Login/Register clicked", Toast.LENGTH_SHORT).show();
            return;
        }

        // 4. Login page ke boxes fill karein
        SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
        String userId = prefs.getString("userId", "");
        String password = prefs.getString("password", "");
        String mpin = prefs.getString("mpin", "");
        String from = prefs.getString("from", "");
        String to = prefs.getString("to", "");
        String name1 = prefs.getString("name1", "");
        String age1 = prefs.getString("age1", "");
        String gender1 = prefs.getString("gender1", "");

        List<AccessibilityNodeInfo> editBoxes = findAllEditTexts(root);
        if (editBoxes == null || editBoxes.isEmpty()) return;

        StringBuilder dbg = new StringBuilder("Boxes: " + editBoxes.size() + " | ");

        for (int i = 0; i < editBoxes.size(); i++) {
            AccessibilityNodeInfo box = editBoxes.get(i);
            CharSequence hint = box.getHintText();
            String h = hint != null ? hint.toString().toLowerCase() : "";
            String id = box.getViewIdResourceName() != null ? box.getViewIdResourceName().toLowerCase() : "";

            if (i < 2) {
                dbg.append("[").append(i).append("] h=").append(h).append(" id=").append(id).append(" ");
            }

            if (id.contains("origin") || h.contains("from")) {
                fillField(box, from);
            } else if (id.contains("destination") || h.contains("to")) {
                fillField(box, to);
            } else if (id.contains("user") || h.contains("user") || h.contains("login")) {
                fillField(box, userId);
            } else if (id.contains("pass") || h.contains("password")) {
                fillField(box, password);
            } else if (id.contains("mpin") || h.contains("mpin")) {
                fillField(box, mpin);
            } else if (h.contains("name") || id.contains("name")) {
                fillField(box, name1);
            } else if (h.contains("age") || id.contains("age")) {
                fillField(box, age1);
            } else if (h.contains("gender") || id.contains("gender")) {
                fillField(box, gender1);
            }
        }

        Toast.makeText(this, dbg.toString(), Toast.LENGTH_LONG).show();
    }

    // Pehle "English" button dhoondh kar click karein
    private boolean clickLanguageEnglish(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> clickables = findAllClickables(root);
        for (AccessibilityNodeInfo node : clickables) {
            CharSequence text = node.getText();
            CharSequence desc = node.getContentDescription();
            String t = text != null ? text.toString().toLowerCase() : "";
            String d = desc != null ? desc.toString().toLowerCase() : "";

            if (t.contains("english") || d.contains("english")) {
                long now = System.currentTimeMillis();
                if (now - lastClick < 2000) return false;
                lastClick = now;
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return true;
            }
        }
        return false;
    }

    // Hamburger menu (≡) par click - aksar contentDescription "Open navigation drawer" hota hai
    private boolean clickHamburger(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> clickables = findAllClickables(root);
        for (AccessibilityNodeInfo node : clickables) {
            CharSequence desc = node.getContentDescription();
            String d = desc != null ? desc.toString().toLowerCase() : "";
            if (d.contains("navigation") || d.contains("menu") || d.contains("drawer")) {
                long now = System.currentTimeMillis();
                if (now - lastClick < 2000) return false;
                lastClick = now;
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return true;
            }
        }
        return false;
    }

    // Menu mein "LOGIN / REGISTER" par click
    private boolean clickLoginRegister(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> clickables = findAllClickables(root);
        for (AccessibilityNodeInfo node : clickables) {
            CharSequence text = node.getText();
            String t = text != null ? text.toString().toLowerCase() : "";
            if (t.contains("login / register") || t.contains("login/register")) {
                long now = System.currentTimeMillis();
                if (now - lastClick < 2000) return false;
                lastClick = now;
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return true;
            }
        }
        return false;
    }

    private List<AccessibilityNodeInfo> findAllClickables(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> result = new ArrayList<>();
        if (root == null) return result;
        if (root.isClickable()) result.add(root);

        int childCount = root.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null) result.addAll(findAllClickables(child));
        }
        return result;
    }

    private List<AccessibilityNodeInfo> findAllEditTexts(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> result = new ArrayList<>();
        if (root == null) return result;

        CharSequence className = root.getClassName();
        if (className != null) {
            String cls = className.toString().toLowerCase();
            if (cls.contains("edittext") || cls.contains("textinput")) {
                if (root.isEditable()) result.add(root);
            }
        }

        int childCount = root.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null) result.addAll(findAllEditTexts(child));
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
