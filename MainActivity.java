package com.vishen.lifemosaic;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;
public class MainActivity extends BridgeActivity {
  @Override public void onCreate(Bundle s) { registerPlugin(ReelGuardPlugin.class); super.onCreate(s); }
}
