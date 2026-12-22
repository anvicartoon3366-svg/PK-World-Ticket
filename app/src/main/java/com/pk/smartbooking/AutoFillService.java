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
    private boolean dateFillStarted = false;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        CharSequence pkg = event.getPackageName();
        if (pkg == null) return;
        if (!pkg.toString().toLowerCase().contains("com.pk.smartbooking")) return;

        SharedPreferences prefs = getSharedPreferences("PKData", Context.MODE_PRIVATE);
        boolean active = prefs.getBoolean("autoFillActive", false);
        boolean fillDateNow = prefs.getBoolean("fillDateNow", false);

        if (!active) {
            dateFillStarted = false;
            return;
        }

        if (!fillDateNow) return;
        if (dateFillStarted) return;

        long now = System.currentTimeMillis();
        if (now - lastRun < 1500) return;
        lastRun = now;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        // Station fill hone ke baad 2 second wait
        // (Yeh service 41s par activate hota hai, toh station already fill ho chuka hoga)

        AccessibilityNodeInfo dateBox = findDateInput(root);
        if (dateBox == null) return;

        dateFillStarted = true;
        String savedDate = prefs.getString("date", "");

        // Date box ke last mein click karein
        dateBox.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        dateBox.performAction(AccessibilityNodeInfo.ACTION_FOCUS);

        // Purani date clear karein
        Bundle clearArgs = new Bundle();
        clearArgs.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "");
        dateBox.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, clearArgs);

        // Nayi date set karein
        Bundle setArgs = new Bundle();
        setArgs.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, savedDate);
        dateBox.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, setArgs);

        Toast.makeText(this, "Date fill (Accessibility): " + savedDate, Toast.LENGTH_SHORT).show();
    }

    private AccessibilityNodeInfo findDateInput(AccessibilityNodeInfo root) {
        if (root == null) return null;

        CharSequence className = root.getClassName();
        if (className != null) {
            String cls = className.toString().toLowerCase();
            if (cls.contains("edittext") || cls.contains("textinput")) {
                CharSequence hint = root.getHintText();
                String h = hint != null ? hint.toString().toLowerCase() : "";
                if (h.contains("dd/mm") || h.contains("date") || root.isEditable()) {
                    return root;
                }
            }
        }

        int childCount = root.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = root.getChild(i);
            if (child != null) {
                AccessibilityNodeInfo found = findDateInput(child);
                if (found != null) return found;
            }
        }
        return null;
    }

    @Override
    public void onInterrupt() {}
}
