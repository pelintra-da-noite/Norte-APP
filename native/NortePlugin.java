package pt.alexandre.norte;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@CapacitorPlugin(name = "Norte")
public class NortePlugin extends Plugin {

    /** Guarda um ficheiro em Transferências/Norte (sem pedir permissões). */
    @PluginMethod
    public void saveFile(PluginCall call) {
        if (Build.VERSION.SDK_INT < 29) {
            call.reject("Precisa de Android 10 ou mais recente");
            return;
        }
        try {
            String name = call.getString("name", "norte-copia.json");
            String text = call.getString("text", "");
            ContentResolver cr = getContext().getContentResolver();
            ContentValues v = new ContentValues();
            v.put(MediaStore.Downloads.DISPLAY_NAME, name);
            v.put(MediaStore.Downloads.MIME_TYPE, "application/json");
            v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Norte");
            Uri u = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            if (u == null) {
                call.reject("Não consegui criar o ficheiro");
                return;
            }
            try (OutputStream o = cr.openOutputStream(u)) {
                o.write(text.getBytes(StandardCharsets.UTF_8));
            }
            JSObject r = new JSObject();
            r.put("path", "Transferências/Norte/" + name);
            call.resolve(r);
        } catch (Exception e) {
            call.reject(String.valueOf(e.getMessage()));
        }
    }

    /** Atualiza o widget do ecrã inicial. */
    @PluginMethod
    public void widget(PluginCall call) {
        try {
            Context c = getContext();
            SharedPreferences.Editor e = c.getSharedPreferences(NorteWidget.PREF, 0).edit();
            e.putString("prio", call.getString("prio", ""));
            e.putBoolean("done", Boolean.TRUE.equals(call.getBoolean("done", false)));
            e.putInt("score", call.getInt("score", 0));
            e.putString("week", call.getString("week", ""));
            e.apply();
            NorteWidget.push(c);
        } catch (Exception ex) {}
        call.resolve();
    }

    /** Diz ao Android até quando corre o foco, para avisar se saíres da app. */
    @PluginMethod
    public void focusState(PluginCall call) {
        AppsPlugin.focusEnd = call.getLong("end", 0L);
        call.resolve();
    }
}
