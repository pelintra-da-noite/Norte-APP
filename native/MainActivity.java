package pt.alexandre.norte;

import android.app.KeyguardManager;
import android.content.Context;
import android.os.Bundle;
import android.os.PowerManager;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(AppsPlugin.class);
        registerPlugin(AlarmsPlugin.class);
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onPause() {
        boolean off = false;
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            off = (pm != null && !pm.isInteractive()) || (km != null && km.isKeyguardLocked());
        } catch (Exception e) {}
        AppsPlugin.pauseScreenOff = off;
        AppsPlugin.pauseAt = System.currentTimeMillis();
        super.onPause();
    }
}
