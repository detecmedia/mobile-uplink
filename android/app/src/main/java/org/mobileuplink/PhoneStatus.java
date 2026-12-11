package org.mobileuplink;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.content.pm.PackageManager;
import android.os.BatteryManager;
import android.os.Build;
import rikka.shizuku.Shizuku;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;

public final class PhoneStatus {
    public final boolean wifiEnabled;
    public final boolean internetValidated;
    public final boolean usbTransport;
    public final boolean wifiTransport;
    public final boolean hotspotEnabled;
    public final boolean usbTethering;
    public final int batteryPercent;
    public final boolean charging;

    private PhoneStatus(boolean wifiEnabled, boolean internetValidated, boolean usbTransport, boolean wifiTransport,
                        boolean hotspotEnabled, boolean usbTethering, int batteryPercent, boolean charging) {
        this.wifiEnabled = wifiEnabled;
        this.internetValidated = internetValidated;
        this.usbTransport = usbTransport;
        this.wifiTransport = wifiTransport;
        this.hotspotEnabled = hotspotEnabled;
        this.usbTethering = usbTethering;
        this.batteryPercent = batteryPercent;
        this.charging = charging;
    }

    public static PhoneStatus read(Context context) {
        WifiManager wifi = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        boolean validated = false, usb = false, wlan = false;
        Network active = cm.getActiveNetwork();
        if (active != null) {
            NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            if (caps != null) {
                validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                usb = caps.hasTransport(NetworkCapabilities.TRANSPORT_USB);
                wlan = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
            }
        }
        boolean hotspot = false;
        if (wifi != null) {
            try {
                Method method = wifi.getClass().getDeclaredMethod("isWifiApEnabled");
                method.setAccessible(true);
                hotspot = (Boolean) method.invoke(wifi);
            } catch (Throwable ignored) { }
        }
        boolean usbTethering = usb || isUsbTetheringConfigured() || isRndisSystemPropertyActive();
        BatteryManager battery = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        int batteryPercent = -1;
        if (battery != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            batteryPercent = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        }
        boolean charging = battery != null && battery.isCharging();
        return new PhoneStatus(wifi != null && wifi.isWifiEnabled(), validated, usb, wlan, hotspot,
                usbTethering, batteryPercent, charging);
    }

    private static boolean isUsbTetheringConfigured() {
        try {
            if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) return false;
            Method method = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
            method.setAccessible(true);
            Process process = (Process) method.invoke(null,
                    new Object[]{new String[]{"sh", "-c", "svc usb getFunctions"}, null, null});
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String functions = reader.readLine();
            process.waitFor();
            return functions != null && functions.toLowerCase().contains("rndis");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Read-only fallback: Samsung exposes the current USB function here even when Shizuku is stopped. */
    private static boolean isRndisSystemPropertyActive() {
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"getprop", "sys.usb.config"});
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String value = reader.readLine();
            process.waitFor();
            return value != null && value.toLowerCase().contains("rndis");
        } catch (Throwable ignored) {
            return false;
        }
    }

    public String display() {
        return "WLAN: " + (wifiEnabled ? "AN" : "AUS")
                + "\nWLAN-Hotspot: " + (hotspotEnabled ? "AN" : "AUS")
                + "\nUSB-Tethering: " + (usbTethering ? "AN" : "AUS")
                + "\nInternet validiert: " + (internetValidated ? "JA" : "NEIN")
                + "\nAktiver Weg: " + (usbTransport ? "USB" : (wifiTransport ? "WLAN" : "Mobil/sonstig"));
    }

    public String toJson() {
        return "{\"device\":\"phone\""
                + ",\"timestamp\":\"" + java.time.Instant.now().toString() + "\""
                + ",\"online\":true"
                + ",\"wifi_enabled\":" + wifiEnabled
                + ",\"internet_validated\":" + internetValidated
                + ",\"usb_transport\":" + usbTransport
                + ",\"wifi_transport\":" + wifiTransport
                + ",\"hotspot_enabled\":" + hotspotEnabled
                + ",\"wifi_hotspot\":" + hotspotEnabled
                + ",\"usb_tethering\":" + usbTethering
                + ",\"mobile_data\":" + internetValidated
                + ",\"battery_percent\":" + batteryPercent
                + ",\"charging\":" + charging
                + ",\"warning\":\"" + ((usbTethering || hotspotEnabled) && wifiEnabled ? "WLAN ist trotz Uplink aktiv" : "") + "\"}";
    }
}
