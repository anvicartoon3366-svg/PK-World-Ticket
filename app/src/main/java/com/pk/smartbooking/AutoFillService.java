package com.pk.smartbooking;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;

public class AutoFillService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Filhaal kuch nahi — WebViewActivity khud English click kar raha hai
    }

    @Override
    public void onInterrupt() {}
}
