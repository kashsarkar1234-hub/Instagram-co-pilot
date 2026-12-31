package com.screenpilot.ai;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.os.Bundle;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityEvent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.view.KeyEvent;
import java.util.List;
import java.util.Locale;

public class PilotAccessibilityService extends AccessibilityService {
    private static volatile PilotAccessibilityService instance;

    @Override public void onServiceConnected() { super.onServiceConnected(); instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
    @Override public boolean onKeyEvent(KeyEvent event) { return super.onKeyEvent(event); }
    @Override public void onDestroy() { if (instance == this) instance = null; super.onDestroy(); }

    public static boolean isConnected() { return instance != null; }

    public static String inspectScreen() {
        PilotAccessibilityService s = instance;
        if (s == null) return "Accessibility service is not enabled. Enable it first.";
        AccessibilityNodeInfo root = s.getRootInActiveWindow();
        if (root == null) return "No active app window is available. Open the app you want ScreenPilot to inspect.";
        StringBuilder out = new StringBuilder("VISIBLE SCREEN CONTENT\n");
        int[] count = {0};
        collectText(root, out, count);
        if (count[0] == 0) out.append("No readable text found. Some apps hide their content from accessibility.");
        return out.toString();
    }

    private static void collectText(AccessibilityNodeInfo node, StringBuilder out, int[] count) {
        if (node == null || count[0] >= 80) return;
        CharSequence text = node.getText();
        CharSequence desc = node.getContentDescription();
        String value = text != null ? text.toString().trim() : "";
        if (value.isEmpty() && desc != null) value = desc.toString().trim();
        if (!value.isEmpty() && count[0] < 80) {
            out.append("• ").append(value.replace('\n',' ')).append('\n');
            count[0]++;
        }
        for (int i = 0; i < node.getChildCount() && count[0] < 80; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            collectText(child, out, count);
            if (child != null) child.recycle();
        }
    }

    public static String executeCommand(String raw) {
        PilotAccessibilityService s = instance;
        if (s == null) return "Enable ScreenPilot AI in Android Accessibility settings first.";
        if (raw == null || raw.trim().isEmpty()) return "Enter an instruction first.";
        String text = raw.trim();
        String lower = text.toLowerCase(Locale.ROOT);
        try {
            if (lower.equals("back") || lower.contains("go back") || lower.contains("press back")) {
                s.performGlobalAction(GLOBAL_ACTION_BACK); return "Back action sent.";
            }
            if (lower.equals("home") || lower.contains("go home") || lower.contains("home screen")) {
                s.performGlobalAction(GLOBAL_ACTION_HOME); return "Home action sent.";
            }
            if (lower.contains("scan screen") || lower.contains("inspect screen") || lower.contains("see screen") || lower.equals("read screen")) {
                return inspectScreen();
            }
            if (lower.equals("scroll down") || lower.contains("scroll down")) return s.scroll(false);
            if (lower.equals("scroll up") || lower.contains("scroll up")) return s.scroll(true);
            if (lower.startsWith("tap ") || lower.startsWith("click ") || lower.startsWith("press ")) {
                String target = text.substring(text.indexOf(' ') + 1).trim();
                String[] p = target.split("\\s+");
                if (p.length == 2 && isNumber(p[0]) && isNumber(p[1]))
                    return s.gesture(Float.parseFloat(p[0]), Float.parseFloat(p[1]), Float.parseFloat(p[0]), Float.parseFloat(p[1]), 80) ? "Tap sent." : "Tap could not be dispatched.";
                return s.clickText(target);
            }
            if (lower.startsWith("type ")) return s.typeText(text.substring(5));
            if (lower.startsWith("enter text ")) return s.typeText(text.substring(11));
            if (lower.startsWith("swipe ")) {
                String[] p = lower.substring(6).trim().split("\\s+");
                if (p.length != 4) return "Format: swipe X1 Y1 X2 Y2";
                return s.gesture(Float.parseFloat(p[0]), Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3]), 450) ? "Swipe sent." : "Swipe could not be dispatched.";
            }
            if (lower.startsWith("open app ")) return s.openApp(text.substring(9).trim());
            return "I couldn't map that instruction safely. Try: scan screen, tap Search, type hello, scroll down, back, home, open app YouTube, or tap 500 900.";
        } catch (NumberFormatException e) {
            return "Coordinates must be numbers. Example: tap 500 900";
        } catch (Exception e) {
            return "Action failed: " + e.getMessage();
        }
    }

    private static boolean isNumber(String s) {
        try { Float.parseFloat(s); return true; } catch (Exception e) { return false; }
    }

    private String clickText(String target) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return "No active screen found. Open the target app first.";
        List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText(target);
        if (nodes == null || nodes.isEmpty()) { root.recycle(); return "Couldn't find visible text: " + target + ". Try 'scan screen' to see available text."; }
        boolean done = false;
        for (AccessibilityNodeInfo node : nodes) {
            AccessibilityNodeInfo current = node;
            for (int i = 0; current != null && i < 8; i++) {
                if (current.isClickable() && current.performAction(AccessibilityNodeInfo.ACTION_CLICK)) { done = true; break; }
                AccessibilityNodeInfo parent = current.getParent();
                if (current != node) current.recycle();
                current = parent;
            }
            if (done) break;
        }
        for (AccessibilityNodeInfo node : nodes) if (node != null) node.recycle();
        root.recycle();
        return done ? "Clicked: " + target : "Found text, but Android did not allow clicking it.";
    }

    private String typeText(String value) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return "No active screen found. Tap a text field first.";
        AccessibilityNodeInfo focus = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if (focus == null || !focus.isEditable()) {
            root.recycle(); return "No focused text field. Tap the input box first, then try 'type your text'.";
        }
        Bundle args = new Bundle();
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value);
        boolean ok = focus.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
        focus.recycle(); root.recycle();
        return ok ? "Text entered." : "Could not enter text in this field.";
    }

    private String scroll(boolean up) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return "No active screen found.";
        boolean done = scrollNode(root, up);
        root.recycle();
        return done ? (up ? "Scrolled up." : "Scrolled down.") : "No scrollable area found.";
    }

    private boolean scrollNode(AccessibilityNodeInfo node, boolean up) {
        if (node == null) return false;
        if (node.isScrollable() && node.performAction(up ? AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD : AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) return true;
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            boolean done = scrollNode(child, up);
            if (child != null) child.recycle();
            if (done) return true;
        }
        return false;
    }

    private String openApp(String name) {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(0);
        for (ApplicationInfo app : apps) {
            String label = pm.getApplicationLabel(app).toString();
            if (label.toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT))) {
                Intent launch = pm.getLaunchIntentForPackage(app.packageName);
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launch);
                    return "Opening " + label + ".";
                }
            }
        }
        return "Couldn't find an installed app matching: " + name;
    }

    private boolean gesture(float x1, float y1, float x2, float y2, long duration) {
        if (Build.VERSION.SDK_INT < 24) return false;
        Path path = new Path(); path.moveTo(x1, y1); path.lineTo(x2, y2);
        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0, duration));
        return dispatchGesture(builder.build(), null, null);
    }
}
