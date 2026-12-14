package pt.alexandre.norte;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

/** Widget com a prioridade de hoje e a pontuação. */
public class NorteWidget extends AppWidgetProvider {

    static final String PREF = "norte_widget";

    static void push(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, NorteWidget.class));
        if (ids == null || ids.length == 0) return;
        SharedPreferences p = c.getSharedPreferences(PREF, 0);
        String prio = p.getString("prio", "");
        boolean done = p.getBoolean("done", false);
        int score = p.getInt("score", 0);
        String week = p.getString("week", "");
        Intent open = new Intent(c, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 77, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.norte_widget);
            v.setTextViewText(R.id.nw_prio, prio.isEmpty() ? "Abre a Norte e define a prioridade de hoje." : prio);
            v.setTextViewText(R.id.nw_label, done ? "PRIORIDADE CUMPRIDA" : "PRIORIDADE DE HOJE");
            v.setTextViewText(R.id.nw_score, score + "%");
            v.setTextViewText(R.id.nw_week, week.isEmpty() ? "" : "Semana: " + week);
            v.setOnClickPendingIntent(R.id.nw_root, pi);
            m.updateAppWidget(id, v);
        }
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        push(c);
    }
}
