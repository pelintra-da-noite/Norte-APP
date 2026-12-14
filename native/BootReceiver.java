package pt.alexandre.norte;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Volta a agendar os alarmes depois de reiniciar o telemóvel ou atualizar a app. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        AlarmReceiver.scheduleAll(ctx);
    }
}
