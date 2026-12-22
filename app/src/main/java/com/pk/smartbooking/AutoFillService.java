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
        if (!pkg.toString().toLowerCase().contains("com.pk.smartbooking")) return;

        // 1. Language popup: "English" text wale node par click
        if (clickByText(root, "english")) {
            Toast.makeText(this, "English clicked", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Hamburger menu
        if (clickByDesc(root, "navigation") || clickByDesc(root, "menu") || clickByDesc(root, "drawer")) {
            return;
        }

        // 3. LOGIN / REGISTER
        if (clickByText(root, "login / register") || clickByText(root, "login/register")) {
            return;
        }

        // 4. Login boxes fill karein
        SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
        String userId = prefs.getString("userId", "");
        String password = prefs.getString("password", "");
        String mpin = prefs.getString("mpin", "");
        String from = prefs.getString("from", "");
        String to = prefs.getString("to", "");
        String name1 = prefs.getString("name1", "");
        String age1 = prefs.getString("age1", "");
        String gender1 = prefs.getString("gender1", "");

        List<AccessibilityNodeInfo> editBoxes = findAllInputs(root);
        if (editBoxes == null || editBoxes.isEmpty()) return;

        StringBuilder dbg = new StringBuilder("Inputs: " + editBoxes.size() + " | ");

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
            } else if (id.contains("user") || h.contains("user") || h.contains("username")) {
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

    // Text ke aadhar par node dhoondh kar click karein (chahe clickable ho ya na ho)
    private boolean clickByText(AccessibilityNodeInfo root, String textToFind) {
        if (root == null) return false;
        CharSequence text = root.getText();
        CharSequence desc = root.getContentDescription();
        String t = text != null ? text.toString().toLowerCase() : "";
        String d = desc != null ? desc.toString().toLowerCase() : "";

        if (t.contains(textToFind) || d.contains(textToFind)) {
            // Clickable parent dhoondhein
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

    // WebView ke saare inputs dhoondhein (EditText ya editable View)
    private List<AccessibilityNodeInfo> findAllInputs(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> result = new ArrayList<>();
        if (root == null) return result;

        CharSequence className = root.getClassName();
        if (className != null) {
            String cls = className.toString().toLowerCase();
            if (cls.contains("edittext") || cls.contains("textinput") || cls.contains("view")) {
                if (root.isEditable() || root.isFocusable()) {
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
