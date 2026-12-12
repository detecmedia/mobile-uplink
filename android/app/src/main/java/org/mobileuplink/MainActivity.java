package org.mobileuplink;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {
    private TextView status, statusDetail, online, usb, hotspot, wifi, battery, server, warning, testResult, lastUpdate, eventLog;
    private final ExecutorService serverExecutor = Executors.newSingleThreadExecutor();
    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable refreshLoop = this::runRefreshLoop;
    private final LinkedList<String> events = new LinkedList<>();
    private String lastUplink, lastRoute, lastServerSuccess;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_main);
        status = findViewById(R.id.status); statusDetail = findViewById(R.id.statusDetail); online = findViewById(R.id.online);
        usb = findViewById(R.id.usb); hotspot = findViewById(R.id.hotspot); wifi = findViewById(R.id.wifi);
        battery = findViewById(R.id.battery); server = findViewById(R.id.server); warning = findViewById(R.id.warning);
        testResult = findViewById(R.id.testResult); lastUpdate = findViewById(R.id.lastUpdate); eventLog = findViewById(R.id.eventLog);
        loadEvents(); startForegroundService(new Intent(this, StatusService.class)); refresh(); refreshHandler.postDelayed(refreshLoop, 10000);
    }

    @Override protected void onResume() { super.onResume(); refresh(); }
    @Override protected void onDestroy() { refreshHandler.removeCallbacks(refreshLoop); serverExecutor.shutdownNow(); super.onDestroy(); }

    private void runRefreshLoop() { refresh(); refreshHandler.postDelayed(refreshLoop, 10000); }
    private String now() { return new SimpleDateFormat("HH:mm:ss", Locale.GERMANY).format(new Date()); }

    private void refresh() {
        PhoneStatus s = PhoneStatus.read(this);
        String uplink = s.usbTethering ? getString(R.string.usb_tethering) : (s.hotspotEnabled ? getString(R.string.wifi_hotspot) : (s.wifiTransport ? "Wi-Fi" : getString(R.string.offline)));
        if (lastUplink != null && !lastUplink.equals(uplink)) addEvent(uplink + " · " + now());
        lastUplink = uplink; status.setText(uplink);
        if (statusDetail.getText().length() == 0) statusDetail.setText(R.string.server_wan_unknown);
        online.setText((s.usbTethering || s.hotspotEnabled || s.wifiTransport) ? R.string.online_uplink : R.string.offline);
        lastUpdate.setText(getString(R.string.last_phone_read, now()));
        usb.setText(getString(R.string.usb_tethering) + "\n" + (s.usbTethering ? getString(R.string.on) : getString(R.string.off)) + " · " + getString(R.string.usb_detail));
        hotspot.setText(getString(R.string.wifi_hotspot) + "\n" + (s.hotspotEnabled ? getString(R.string.on) : getString(R.string.off)) + " · " + getString(R.string.hotspot_detail));
        wifi.setText(getString(R.string.normal_wifi) + "\n" + (s.wifiEnabled ? getString(R.string.on) : getString(R.string.off)) + " · " + getString(R.string.wifi_detail));
        battery.setText(getString(R.string.battery) + "\n" + (s.charging ? getString(R.string.charging, s.batteryPercent) : s.batteryPercent + " %"));
        server.setText(getString(R.string.server_status) + "\n" + getString(R.string.status_transferred)); warning.setText(R.string.read_only_note); testResult.setText("");
        serverExecutor.execute(this::readServerWan);
    }

    private void readServerWan() {
        String[] candidates = {"http://10.180.223.78/?format=json", "http://10.14.160.132/?format=json", "http://192.168.2.6/?format=json", "http://server.lan/?format=json"};
        for (String candidate : candidates) try {
            HttpURLConnection c = (HttpURLConnection) new URL(candidate).openConnection(); c.setConnectTimeout(1500); c.setReadTimeout(12000); c.setRequestMethod("GET"); c.setRequestProperty("Host", "server.lan");
            if (c.getResponseCode() != 200) continue; BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream())); StringBuilder body = new StringBuilder(); String line; while ((line = r.readLine()) != null) body.append(line);
            Matcher m = Pattern.compile("\\\"route_info\\\"\\s*:\\s*\\{[^}]*\\\"iface\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(body);
            if (!m.find()) continue; String route = m.group(1); String label = "eth0.10".equals(route) ? getString(R.string.server_speedport) : ("usb0".equals(route) ? getString(R.string.server_usb) : ("wlan0".equals(route) ? getString(R.string.server_hotspot) : route));
            if (lastRoute != null && !lastRoute.equals(route)) addEvent("Server-WAN: " + route + " · " + now()); lastRoute = route; lastServerSuccess = now();
            runOnUiThread(() -> { statusDetail.setText("Server-WAN: " + route + " · " + label); lastUpdate.setText(getString(R.string.last_server_read, lastServerSuccess)); }); return;
        } catch (Throwable ignored) { }
        runOnUiThread(() -> statusDetail.setText(lastServerSuccess == null ? getString(R.string.server_unreachable) : getString(R.string.server_last_status, lastServerSuccess)));
    }

    private void loadEvents() { String saved = getPreferences(MODE_PRIVATE).getString("events", ""); if (!saved.isEmpty()) events.addAll(Arrays.asList(saved.split("\\n"))); renderEvents(); }
    private void addEvent(String event) { events.addFirst(event); while (events.size() > 8) events.removeLast(); getPreferences(MODE_PRIVATE).edit().putString("events", String.join("\\n", events)).apply(); runOnUiThread(this::renderEvents); }
    private void renderEvents() { if (eventLog != null) eventLog.setText(events.isEmpty() ? getString(R.string.no_events) : String.join("\\n", events)); }
}
