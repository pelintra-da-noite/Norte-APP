package pt.alexandre.norte;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import androidx.core.app.NotificationCompat;

/** Toca o alarme em ciclo, com vibração, até carregares em Parar ou Adiar (máximo 10 minutos). */
public class AlarmService extends Service {

    static final String CH = "norte_alarmes";
    static final String STOP = "pt.alexandre.norte.ALARM_STOP";
    static final String SNZ = "pt.alexandre.norte.ALARM_SNOOZE";
    static final String DONE = "pt.alexandre.norte.ALARM_DONE";
    static final int NID = 4242;

    private MediaPlayer mp;
    private Vibrator vb;
    private final Handler h = new Handler(Looper.getMainLooper());
    private int id;
    private String label = "", sound = "";

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    private PendingIntent svc(String action, int rc) {
        Intent i = new Intent(this, AlarmService.class);
        i.setAction(action);
        i.putExtra("id", id);
        i.putExtra("label", label);
        i.putExtra("sound", sound);
        return PendingIntent.getService(this, rc, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String a = intent != null ? intent.getAction() : null;
        if (STOP.equals(a)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (SNZ.equals(a)) {
            int base = intent.getIntExtra("id", 0) % AlarmReceiver.SNOOZE;
            AlarmReceiver.set(this, AlarmReceiver.SNOOZE + base, System.currentTimeMillis() + 5 * 60000L,
                    intent.getStringExtra("label"), intent.getStringExtra("sound"));
            stopSelf();
            return START_NOT_STICKY;
        }
        if (intent != null) {
            id = intent.getIntExtra("id", 0);
            label = intent.getStringExtra("label") == null ? "" : intent.getStringExtra("label");
            sound = intent.getStringExtra("sound") == null ? "" : intent.getStringExtra("sound");
        }
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && nm.getNotificationChannel(CH) == null) {
            NotificationChannel ch = new NotificationChannel(CH, "Alarmes", NotificationManager.IMPORTANCE_HIGH);
            ch.setSound(null, null);
            ch.enableVibration(false);
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(ch);
        }
        Intent full = new Intent(this, AlarmActivity.class);
        full.putExtra("id", id);
        full.putExtra("label", label);
        full.putExtra("sound", sound);
        full.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_USER_ACTION);
        PendingIntent fp = PendingIntent.getActivity(this, 7, full, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification n = new NotificationCompat.Builder(this, CH)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(label.isEmpty() ? "Alarme" : label)
                .setContentText("Norte")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setFullScreenIntent(fp, true)
                .setContentIntent(fp)
                .addAction(0, "Adiar 5 min", svc(SNZ, 2))
                .addAction(0, "Parar", svc(STOP, 1))
                .build();
        if (Build.VERSION.SDK_INT >= 29) startForeground(NID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(NID, n);
        play();
        h.removeCallbacksAndMessages(null);
        h.postDelayed(this::stopSelf, 10 * 60000L);
        return START_NOT_STICKY;
    }

    private Uri fallback() {
        Uri u = RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_ALARM);
        if (u == null) u = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (u == null) u = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
        return u;
    }

    private boolean start(Uri u) {
        try {
            if (mp != null) mp.release();
            mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            mp.setDataSource(this, u);
            mp.setLooping(true);
            mp.prepare();
            mp.start();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void play() {
        boolean ok = !sound.isEmpty() && start(Uri.parse(sound));
        if (!ok) {
            Uri f = fallback();
            if (f != null) start(f);
        }
        try {
            vb = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            long[] p = {0, 700, 600};
            if (Build.VERSION.SDK_INT >= 26) vb.vibrate(VibrationEffect.createWaveform(p, 0));
            else vb.vibrate(p, 0);
        } catch (Exception e) {}
    }

    @Override
    public void onDestroy() {
        h.removeCallbacksAndMessages(null);
        try {
            if (mp != null) {
                mp.stop();
                mp.release();
            }
        } catch (Exception e) {}
        mp = null;
        try {
            if (vb != null) vb.cancel();
        } catch (Exception e) {}
        Intent d = new Intent(DONE);
        d.setPackage(getPackageName());
        sendBroadcast(d);
        super.onDestroy();
    }
}
