package com.vishen.lifemosaic;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

@CapacitorPlugin(name = "ReelGuard")
public class ReelGuardPlugin extends Plugin {
  private SharedPreferences sp() { return getContext().getSharedPreferences("reelguard", Context.MODE_PRIVATE); }

  @PluginMethod public void getStats(PluginCall c) {
    JSArray days = new JSArray();
    Calendar cal = Calendar.getInstance();
    SimpleDateFormat f = new SimpleDateFormat("yyyyMMdd", Locale.US);
    for (int i = 0; i < 7; i++) {
      String d = f.format(cal.getTime());
      JSObject o = new JSObject();
      o.put("d", d);
      o.put("ig", sp().getInt("ig_" + d, 0));
      o.put("yt", sp().getInt("yt_" + d, 0));
      days.put(o);
      cal.add(Calendar.DAY_OF_YEAR, -1);
    }
    String en = Settings.Secure.getString(getContext().getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
    JSObject r = new JSObject();
    r.put("days", days);
    r.put("enabled", en != null && en.contains(getContext().getPackageName() + "/"));
    c.resolve(r);
  }

  @PluginMethod public void setConfig(PluginCall c) {
    sp().edit().putInt("limit", c.getInt("limit", 0)).putBoolean("block", c.getBoolean("block", false)).apply();
    c.resolve();
  }

  @PluginMethod public void openSettings(PluginCall c) {
    Intent i = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    getContext().startActivity(i);
    c.resolve();
  }
}
