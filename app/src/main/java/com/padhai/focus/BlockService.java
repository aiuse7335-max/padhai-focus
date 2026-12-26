package com.padhai.focus;
import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;
import java.util.HashSet;

public class BlockService extends AccessibilityService {
  private long last;
  @Override public void onAccessibilityEvent(AccessibilityEvent e) {
    SharedPreferences p = getSharedPreferences("f", MODE_PRIVATE);
    if (e.getPackageName() == null || System.currentTimeMillis() >= p.getLong("end", 0)) return;
    String k = e.getPackageName().toString();
    if (k.equals("com.android.settings") || k.contains("packageinstaller") || k.equals("com.android.vending") || p.getStringSet("apps", new HashSet<String>()).contains(k)) {
      performGlobalAction(GLOBAL_ACTION_HOME);
      long now = System.currentTimeMillis();
      if (now - last > 5000) {
        last = now;
        p.edit().putLong("end", Math.min(p.getLong("end", 0) + 300000, now + 24 * 60 * 60000L)).apply();
        Toast.makeText(this, "Abhi padhai ka time hai! +5 minute", Toast.LENGTH_SHORT).show();
      }
    }
  }
  @Override public void onInterrupt() {}
}
