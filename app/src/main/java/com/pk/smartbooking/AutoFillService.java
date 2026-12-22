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
        String packageName = pkg.toString().toLowerCase();
        if (!packageName.contains("com.pk.smartbooking")) return;

        SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
        String userId = prefs.getString("userId", "");
        String password = prefs.getString("password", "");
        String mpin = prefs.getString("mpin", "");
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

            // Login page logic: pehla box = User ID, doosra = Password/MPIN
            if (i == 0) {
                fillField(box, userId);
            } else if (i == 1) {
                if (!mpin.isEmpty() && mpin.length() == 4) {
                    fillField(box, mpin);
                } else if (!password.isEmpty()) {
                    fillField(box, password);
                }
            }
            // Baaki boxes (passenger form ke liye)
            else if (h.contains("name") || id.contains("name")) {
                fillField(box, name1);
            } else if (h.contains("age") || id.contains("age")) {
                fillField(box, age1);
            } else if (h.contains("gender") || id.contains("gender")) {
                fillField(box, gender1);
            }
        }

        Toast.makeText(this, dbg.toString(), Toast.LENGTH_LONG).show();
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
