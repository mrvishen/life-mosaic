package com.vishen.lifemosaic;
import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReelGuardService extends AccessibilityService {
  private boolean inReel = false;
  private long last = 0, lastCheck = 0;

  private boolean has(AccessibilityNodeInfo r, String id) {
    List<AccessibilityNodeInfo> l = r.findAccessibilityNodeInfosByViewId(id);
    return l != null && !l.isEmpty();
  }

  @Override public void onAccessibilityEvent(AccessibilityEvent e) {
    if (e.getPackageName() == null) return;
    String p = e.getPackageName().toString();
    boolean ig = p.equals("com.instagram.android"), yt = p.equals("com.google.android.youtube");
    if (!ig && !yt) return;
    long now = System.currentTimeMillis();
    int type = e.getEventType();
    if (type == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED && now - lastCheck < 400) return;
    lastCheck = now;
    AccessibilityNodeInfo root = getRootInActiveWindow();
    if (root == null) return;
    // NOTE: these view IDs are set by Instagram/YouTube and can change in app updates.
    boolean reel = ig
        ? has(root, "com.instagram.android:id/clips_viewer_view_pager") || has(root, "com.instagram.android:id/clips_swipe_refresh_container")
        : has(root, "com.google.android.youtube:id/reel_recycler") || has(root, "com.google.android.youtube:id/reel_player_page_container");
    root.recycle();
    if (!reel) { inReel = false; return; }

    SharedPreferences sp = getSharedPreferences("reelguard", MODE_PRIVATE);
    String day = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
    int total = sp.getInt("ig_" + day, 0) + sp.getInt("yt_" + day, 0);
    int limit = sp.getInt("limit", 0);
    if (sp.getBoolean("block", false) || (limit > 0 && total >= limit)) {
      Toast.makeText(this, "Reel Guard: blocked", Toast.LENGTH_SHORT).show();
      performGlobalAction(GLOBAL_ACTION_HOME);
      inReel = false;
      return;
    }
    String key = (ig ? "ig_" : "yt_") + day;
    if (!inReel) { inReel = true; last = now; add(sp, key); }
    else if (type == AccessibilityEvent.TYPE_VIEW_SCROLLED && now - last > 900) { last = now; add(sp, key); }
  }

  private void add(SharedPreferences sp, String key) { sp.edit().putInt(key, sp.getInt(key, 0) + 1).apply(); }
  @Override public void onInterrupt() {}
}
