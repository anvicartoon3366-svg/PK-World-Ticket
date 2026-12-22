package com.pk.smartbooking;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class AutoFillService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Filhaal kuch nahi — saara kaam WebViewActivity se hota hai
    }

    @Override
    public void onInterrupt() {}
}
