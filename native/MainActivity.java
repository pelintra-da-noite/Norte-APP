package pt.alexandre.norte;

import android.app.KeyguardManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import androidx.core.app.NotificationCompat;
import android.content.Context;
import android.os.Bundle;
import android.os.PowerManager;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(AppsPlugin.class);
        registerPlugin(AlarmsPlugin.class);
        registerPlugin(NortePlugin.class);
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
        long left = AppsPlugin.focusEnd - System.currentTimeMillis();
        if (!off && left > 5000) warn(left);
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        try {
            ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).cancel(4344);
        } catch (Exception e) {}
    }

    /** Aviso imediato quando sais da app a meio de um foco. */
    private void warn(long left) {
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (android.os.Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel("norte_aviso") == null) {
                nm.createNotificationChannel(new NotificationChannel("norte_aviso", "Avisos de foco", NotificationManager.IMPORTANCE_HIGH));
            }
            Intent open = new Intent(this, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent pi = PendingIntent.getActivity(this, 44, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            long min = Math.max(1, (left + 59999) / 60000);
            nm.notify(4344, new NotificationCompat.Builder(this, "norte_aviso")
                    .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                    .setContentTitle("Estás a meio de um foco")
                    .setContentText("Volta à Norte. Faltam " + min + " min.")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(pi)
                    .build());
        } catch (Exception e) {}
    }
}
