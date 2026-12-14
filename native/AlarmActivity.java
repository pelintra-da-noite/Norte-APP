package pt.alexandre.norte;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Ecrã do alarme, por cima do bloqueio. */
public class AlarmActivity extends Activity {

    private final BroadcastReceiver done = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            finish();
        }
    };

    private Button btn(String t, int bg, int fg) {
        Button b = new Button(this);
        b.setText(t);
        b.setAllCaps(false);
        b.setTextSize(18);
        b.setTextColor(fg);
        GradientDrawable g = new GradientDrawable();
        g.setColor(bg);
        g.setCornerRadius(200);
        b.setBackground(g);
        b.setPadding(0, 40, 0, 40);
        return b;
    }

    private void send(String action) {
        Intent i = new Intent(this, AlarmService.class);
        i.setAction(action);
        i.putExtras(getIntent());
        startService(i);
        finish();
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        float dp = getResources().getDisplayMetrics().density;
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);
        l.setBackgroundColor(Color.BLACK);
        int pad = (int) (28 * dp);
        l.setPadding(pad, pad, pad, pad);
        TextView t = new TextView(this);
        t.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
        t.setTextColor(Color.WHITE);
        t.setTextSize(84);
        t.setGravity(Gravity.CENTER);
        TextView s = new TextView(this);
        String label = getIntent().getStringExtra("label");
        s.setText(label == null || label.isEmpty() ? "Alarme" : label);
        s.setTextColor(0xB3FFFFFF);
        s.setTextSize(20);
        s.setGravity(Gravity.CENTER);
        Button stop = btn("Parar", 0xFF2F7BF5, Color.WHITE);
        Button snz = btn("Adiar 5 min", 0x33FFFFFF, Color.WHITE);
        stop.setOnClickListener(v -> send(AlarmService.STOP));
        snz.setOnClickListener(v -> send(AlarmService.SNZ));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (14 * dp);
        l.addView(t);
        l.addView(s);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(1, (int) (60 * dp));
        l.addView(new TextView(this), gap);
        l.addView(stop, lp);
        l.addView(snz, lp);
        setContentView(l);
        ContextCompat.registerReceiver(this, done, new IntentFilter(AlarmService.DONE), ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override
    protected void onDestroy() {
        try {
            unregisterReceiver(done);
        } catch (Exception e) {}
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        // o alarme só se fecha com Parar ou Adiar
    }
}
