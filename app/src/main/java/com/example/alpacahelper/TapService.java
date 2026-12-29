package com.example.alpacahelper;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;

public class TapService extends AccessibilityService {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private long lastTap = 0;
    private boolean wasRunning = false;
    private final Runnable monitor = new Runnable() {
        @Override public void run() {
            android.content.SharedPreferences p = getSharedPreferences("tap", MODE_PRIVATE);
            boolean running = p.getBoolean("running", false);
            long now = System.currentTimeMillis();
            if (running && !wasRunning) lastTap = now + 5000;
            wasRunning = running;
            if (running) {
                int x = p.getInt("x", 0);
                int y = p.getInt("y", 0);
                int interval = Math.max(500, p.getInt("interval", 1000));
                if (now - lastTap >= interval) {
                    Path path = new Path();
                    path.moveTo(x, y);
                    GestureDescription.StrokeDescription stroke = new GestureDescription.StrokeDescription(path, 0, 60);
                    dispatchGesture(new GestureDescription.Builder().addStroke(stroke).build(), null, null);
                    lastTap = now;
                }
            }
            handler.postDelayed(this, 250);
        }
    };
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { getSharedPreferences("tap", MODE_PRIVATE).edit().putBoolean("running", false).apply(); }
    @Override protected void onServiceConnected() { super.onServiceConnected(); getSharedPreferences("tap", MODE_PRIVATE).edit().putBoolean("running", false).apply(); handler.removeCallbacks(monitor); handler.post(monitor); }
    @Override public void onDestroy() { handler.removeCallbacks(monitor); super.onDestroy(); }
}
