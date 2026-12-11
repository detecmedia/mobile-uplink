package org.mobileuplink;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private TextView status;
    private TextView warning;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        status = findViewById(R.id.status);
        warning = findViewById(R.id.warning);
        if (android.os.Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        startForegroundService(new Intent(this, StatusService.class));
        refresh();
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    private void refresh() {
        PhoneStatus s = PhoneStatus.read(this);
        status.setText(s.display());
        warning.setText(s.usbTransport && s.wifiEnabled
                ? "WARNUNG: USB-Tethering aktiv, WLAN ist ebenfalls eingeschaltet."
                : "");
    }
}
