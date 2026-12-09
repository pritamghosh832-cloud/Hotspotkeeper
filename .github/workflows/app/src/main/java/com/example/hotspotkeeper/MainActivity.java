package com.example.hotspotkeeper;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView status;
    private Button toggle;
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);

        status = new TextView(this);
        status.setTextSize(22);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 0, 0, 48);

        toggle = new Button(this);
        toggle.setTextSize(20);
        toggle.setOnClickListener(v -> {
            Intent i = new Intent(this, KeepAliveService.class);
            if (KeepAliveService.running) {
                stopService(i);
            } else {
                startForegroundService(i);
            }
            handler.postDelayed(this::refresh, 400);
        });

        Button battery = new Button(this);
        battery.setText("Allow unrestricted battery");
        battery.setOnClickListener(v -> {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (!pm.isIgnoringBatteryOptimizations(getPackageName())) {
                Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                i.setData(Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } else {
                status.setText("Battery is already unrestricted.");
            }
        });

        TextView tip = new TextView(this);
        tip.setText("\nAlso set this app to Allow background activity and Allow auto launch in Settings > Battery, and lock it in Recent Apps.");
        tip.setGravity(Gravity.CENTER);

        layout.addView(status);
        layout.addView(toggle);
        layout.addView(battery);
        layout.addView(tip);
        setContentView(layout);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        if (KeepAliveService.running) {
            status.setText("Status: ON");
            toggle.setText("Turn OFF");
        } else {
            status.setText("Status: OFF");
            toggle.setText("Turn ON");
        }
    }
}
