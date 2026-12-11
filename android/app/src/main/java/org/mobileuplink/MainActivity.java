package org.mobileuplink;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.os.SystemClock;
import android.net.wifi.WifiManager;
import android.content.Context;
import android.content.pm.PackageManager;
import rikka.shizuku.Shizuku;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.concurrent.Executors;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final int SHIZUKU_REQUEST_CODE = 42;
    private TextView status;
    private TextView warning;
    private TextView testResult;
    private IControlService controlService;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        status = findViewById(R.id.status);
        warning = findViewById(R.id.warning);
        testResult = findViewById(R.id.testResult);
        Button testButton = findViewById(R.id.testButton);
        testButton.setOnClickListener(v -> runStatusTest());
        findViewById(R.id.shizukuButton).setOnClickListener(v -> checkShizuku());
        findViewById(R.id.wifiOnButton).setOnClickListener(v -> setWifi(true));
        findViewById(R.id.wifiOffButton).setOnClickListener(v -> setWifi(false));
        findViewById(R.id.usbOnButton).setOnClickListener(v -> runShizukuCommand("svc usb setFunctions rndis,adb", "USB-Tethering einschalten"));
        findViewById(R.id.usbOffButton).setOnClickListener(v -> runShizukuCommand("svc usb setFunctions mtp,adb", "USB-Tethering ausschalten"));
        findViewById(R.id.hotspotOnButton).setOnClickListener(v -> reportUnavailable("Hotspot einschalten"));
        findViewById(R.id.hotspotOffButton).setOnClickListener(v -> reportUnavailable("Hotspot ausschalten"));
        if (android.os.Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        Shizuku.addBinderReceivedListenerSticky(this::autoCheckShizuku);
        Shizuku.addRequestPermissionResultListener(this::onShizukuPermissionResult);
        findViewById(R.id.hotspotOnButton).setOnClickListener(v -> controlWifiTethering(true));
        findViewById(R.id.hotspotOffButton).setOnClickListener(v -> controlWifiTethering(false));
        startForegroundService(new Intent(this, StatusService.class));
        refresh();
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    @Override protected void onDestroy() {
        Shizuku.removeBinderReceivedListener(this::autoCheckShizuku);
        Shizuku.removeRequestPermissionResultListener(this::onShizukuPermissionResult);
        super.onDestroy();
    }

    private void refresh() {
        PhoneStatus s = PhoneStatus.read(this);
        status.setText(s.display());
        warning.setText(s.usbTransport && s.wifiEnabled
                ? "WARNUNG: USB-Tethering aktiv, WLAN ist ebenfalls eingeschaltet."
                : "");
    }

    private void runStatusTest() {
        long started = SystemClock.elapsedRealtime();
        PhoneStatus current = PhoneStatus.read(this);
        refresh();
        long elapsed = SystemClock.elapsedRealtime() - started;
        testResult.setText("Test erfolgreich · Status lokal gelesen · " + elapsed + " ms\n" + current.toJson());
    }

    private void setWifi(boolean enabled) {
        try {
            if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                runShizukuCommand("cmd wifi set-wifi-enabled " + (enabled ? "enabled" : "disabled"), "WLAN " + (enabled ? "an" : "aus"));
                return;
            }
            WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            boolean accepted = wifi != null && wifi.setWifiEnabled(enabled);
            testResult.setText(accepted ? "WLAN-Befehl angenommen: " + (enabled ? "AN" : "AUS") : "WLAN-Befehl abgelehnt");
            refresh();
        } catch (SecurityException e) {
            testResult.setText("WLAN-Steuerung von Android blockiert (keine Systemberechtigung)");
        }
    }

    private void runShizukuCommand(String command, String label) {
        testResult.setText(label + " über Shizuku läuft …");
        Executors.newSingleThreadExecutor().execute(() -> {
            String result;
            try {
                Method method = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
                method.setAccessible(true);
                Object process = method.invoke(null, new Object[]{new String[]{"sh", "-c", command + "; settings get global wifi_on"}, null, null});
                BufferedReader reader = new BufferedReader(new InputStreamReader(((Process) process).getInputStream()));
                StringBuilder output = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) output.append(line).append('\n');
                int exit = ((Process) process).waitFor();
                result = label + " über Shizuku beendet (Exit " + exit + "):\n" + output;
            } catch (Throwable error) {
                result = label + " über Shizuku fehlgeschlagen: " + error.getClass().getSimpleName() + " · " + error.getMessage();
            }
            String finalResult = result;
            runOnUiThread(() -> { testResult.setText(finalResult); refresh(); });
        });
    }

    private void reportUnavailable(String command) {
        testResult.setText(command + ": Android erlaubt diese Steuerung für normale Apps nicht. Test bleibt folgenlos.");
    }

    private void checkShizuku() {
        try {
            if (!Shizuku.pingBinder()) {
                testResult.setText("Shizuku ist nicht erreichbar. Bitte Shizuku starten.");
            } else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                runShizukuReadTest();
            } else {
                Shizuku.requestPermission(SHIZUKU_REQUEST_CODE);
                testResult.setText("Berechtigungsdialog für RPI Uplink Switcher wurde in Shizuku angefordert.");
            }
        } catch (Throwable error) {
            testResult.setText("Shizuku-Test fehlgeschlagen: " + error.getClass().getSimpleName());
        }
    }

    private void autoCheckShizuku() { runOnUiThread(this::checkShizuku); }

    private void onShizukuPermissionResult(int requestCode, int grantResult) {
        if (requestCode != SHIZUKU_REQUEST_CODE) return;
        runOnUiThread(() -> {
            if (grantResult == PackageManager.PERMISSION_GRANTED) runShizukuReadTest();
            else testResult.setText("Shizuku-Berechtigung wurde nicht erteilt.");
        });
    }

    private void runShizukuReadTest() {
        testResult.setText("Shizuku autorisiert (UID " + Shizuku.getUid() + "). Lesetest läuft …");
        Executors.newSingleThreadExecutor().execute(() -> {
            String result;
            try {
                Method method = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
                method.setAccessible(true);
                Object process = method.invoke(null, new Object[]{new String[]{"sh", "-c", "settings get global wifi_on; svc usb getFunctions; cmd wifi status | head -5"}, null, null});
                BufferedReader reader = new BufferedReader(new InputStreamReader(((Process) process).getInputStream()));
                StringBuilder output = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) output.append(line).append('\n');
                ((Process) process).waitFor();
                result = "Shizuku-Lesetest erfolgreich:\n" + output;
            } catch (Throwable error) {
                result = "Shizuku-Lesetest fehlgeschlagen: " + error.getClass().getSimpleName() + " · " + error.getMessage();
            }
            String finalResult = result;
            runOnUiThread(() -> testResult.setText(finalResult));
        });
    }

    private final ServiceConnection controlConnection = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            controlService = IControlService.Stub.asInterface(binder);
        }
        @Override public void onServiceDisconnected(ComponentName name) { controlService = null; }
    };

    private final Shizuku.UserServiceArgs controlArgs = new Shizuku.UserServiceArgs(
            new ComponentName(BuildConfig.APPLICATION_ID, ControlUserService.class.getName()))
            .daemon(false).processNameSuffix("control").debuggable(BuildConfig.DEBUG).version(BuildConfig.VERSION_CODE);

    private void controlWifiTethering(boolean start) {
        if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            testResult.setText("Hotspot-Steuerung benötigt eine aktive Shizuku-Berechtigung.");
            return;
        }
        testResult.setText("Hotspot-Befehl wird über Shizuku ausgeführt …");
        try {
            Shizuku.bindUserService(controlArgs, controlConnection);
            Executors.newSingleThreadExecutor().execute(() -> {
                try {
                    Thread.sleep(700);
                    String result = controlService == null ? "User-Service nicht verbunden" : (start ? controlService.startWifiTethering() : controlService.stopWifiTethering());
                    runOnUiThread(() -> testResult.setText("Hotspot " + (start ? "an" : "aus") + ": " + result));
                } catch (Throwable error) {
                    runOnUiThread(() -> testResult.setText("Hotspot-Steuerung fehlgeschlagen: " + error.getMessage()));
                }
            });
        } catch (Throwable error) {
            testResult.setText("User-Service konnte nicht gestartet werden: " + error.getMessage());
        }
    }
}
