package pt.alexandre.norte;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.content.ContextCompat;
import java.util.Calendar;
import org.json.JSONArray;
import org.json.JSONObject;

/** Recebe o disparo de cada alarme e guarda/agenda todos os alarmes. */
public class AlarmReceiver extends BroadcastReceiver {

    static final String PREF = "norte_alarms";
    static final String ACT = "pt.alexandre.norte.ALARM";
    static final int SNOOZE = 100000;

    static JSONArray load(Context c) {
        try {
            return new JSONArray(c.getSharedPreferences(PREF, 0).getString("list", "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    static void store(Context c, JSONArray a) {
        c.getSharedPreferences(PREF, 0).edit().putString("list", a.toString()).apply();
    }

    static PendingIntent pi(Context c, int id, String label, String sound) {
        Intent i = new Intent(c, AlarmReceiver.class);
        i.setAction(ACT);
        i.putExtra("id", id);
        i.putExtra("label", label);
        i.putExtra("sound", sound);
        return PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Próxima ocorrência em milissegundos, ou -1. days usa Calendar.DAY_OF_WEEK (1 = domingo). */
    static long next(JSONObject o) {
        JSONArray d = o.optJSONArray("days");
        Calendar c = Calendar.getInstance();
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.set(Calendar.HOUR_OF_DAY, o.optInt("h"));
        c.set(Calendar.MINUTE, o.optInt("m"));
        long now = System.currentTimeMillis();
        for (int k = 0; k < 8; k++) {
            if (c.getTimeInMillis() > now + 1000) {
                if (d == null || d.length() == 0) return c.getTimeInMillis();
                int dow = c.get(Calendar.DAY_OF_WEEK);
                for (int j = 0; j < d.length(); j++) if (d.optInt(j) == dow) return c.getTimeInMillis();
            }
            c.add(Calendar.DAY_OF_MONTH, 1);
        }
        return -1;
    }

    static void set(Context c, int id, long at, String label, String sound) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent fire = pi(c, id, label, sound);
        Intent show = new Intent(c, MainActivity.class);
        PendingIntent sp = PendingIntent.getActivity(c, id, show, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, sp), fire);
        } catch (SecurityException e) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, fire);
        }
    }

    static void cancel(Context c, int id) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pi(c, id, "", ""));
    }

    static void scheduleAll(Context c) {
        JSONArray a = load(c);
        for (int k = 0; k < a.length(); k++) {
            JSONObject o = a.optJSONObject(k);
            if (o == null) continue;
            int id = o.optInt("id");
            cancel(c, id);
            if (!o.optBoolean("on", true)) continue;
            long t = next(o);
            if (t > 0) set(c, id, t, o.optString("label", ""), o.optString("sound", ""));
        }
    }

    static boolean canExact(Context c) {
        if (Build.VERSION.SDK_INT < 31) return true;
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        return am.canScheduleExactAlarms();
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        String a = intent.getAction();
        if (!ACT.equals(a)) {
            scheduleAll(ctx);
            return;
        }
        int id = intent.getIntExtra("id", 0);
        Intent s = new Intent(ctx, AlarmService.class);
        s.putExtras(intent);
        try {
            ContextCompat.startForegroundService(ctx, s);
        } catch (Exception e) {
            // sem serviço não há som; a notificação do sistema fica como último recurso
        }
        if (id >= SNOOZE) return;
        JSONArray all = load(ctx);
        for (int k = 0; k < all.length(); k++) {
            JSONObject o = all.optJSONObject(k);
            if (o == null || o.optInt("id") != id) continue;
            JSONArray d = o.optJSONArray("days");
            if (d == null || d.length() == 0) {
                try {
                    o.put("on", false);
                } catch (Exception e) {}
                store(ctx, all);
            } else {
                long t = next(o);
                if (t > 0) set(ctx, id, t, o.optString("label", ""), o.optString("sound", ""));
            }
        }
    }
}
