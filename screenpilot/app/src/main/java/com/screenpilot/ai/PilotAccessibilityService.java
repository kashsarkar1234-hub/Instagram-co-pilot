package com.screenpilot.ai;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;
import android.view.KeyEvent;

public class PilotAccessibilityService extends AccessibilityService {
    private static volatile PilotAccessibilityService instance;
    @Override public void onServiceConnected() { super.onServiceConnected(); instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
    @Override public boolean onKeyEvent(KeyEvent event) { return super.onKeyEvent(event); }
    @Override public void onDestroy() { if (instance == this) instance = null; super.onDestroy(); }

    public static String executeCommand(String raw) {
        PilotAccessibilityService s = instance;
        if (s == null) return "Enable ScreenPilot AI in Android Accessibility settings first.";
        if (raw == null || raw.trim().isEmpty()) return "Enter a command first.";
        String[] p = raw.trim().toLowerCase().split("\\s+");
        try {
            switch (p[0]) {
                case "back": s.performGlobalAction(GLOBAL_ACTION_BACK); return "Back action sent.";
                case "home": s.performGlobalAction(GLOBAL_ACTION_HOME); return "Home action sent.";
                case "tap":
                    if (p.length != 3) return "Format: tap X Y (screen coordinates).";
                    return s.gesture(Float.parseFloat(p[1]),Float.parseFloat(p[2]),Float.parseFloat(p[1]),Float.parseFloat(p[2]),80) ? "Tap sent." : "Tap could not be dispatched.";
                case "swipe":
                    if (p.length != 5) return "Format: swipe X1 Y1 X2 Y2.";
                    return s.gesture(Float.parseFloat(p[1]),Float.parseFloat(p[2]),Float.parseFloat(p[3]),Float.parseFloat(p[4]),450) ? "Swipe sent." : "Swipe could not be dispatched.";
                default: return "Prototype command not recognised. Use: tap X Y, swipe X1 Y1 X2 Y2, back, or home.";
            }
        } catch (NumberFormatException e) { return "Coordinates must be numbers."; }
    }
    private boolean gesture(float x1,float y1,float x2,float y2,long duration) {
        if (Build.VERSION.SDK_INT < 24) return false;
        Path path = new Path(); path.moveTo(x1,y1); path.lineTo(x2,y2);
        GestureDescription.Builder b = new GestureDescription.Builder();
        b.addStroke(new GestureDescription.StrokeDescription(path,0,duration));
        return dispatchGesture(b.build(),null,null);
    }
}
