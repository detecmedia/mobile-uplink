package org.mobileuplink;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;

public final class PhoneStatus {
    public final boolean wifiEnabled;
    public final boolean internetValidated;
    public final boolean usbTransport;
    public final boolean wifiTransport;

    private PhoneStatus(boolean wifiEnabled, boolean internetValidated, boolean usbTransport, boolean wifiTransport) {
        this.wifiEnabled = wifiEnabled;
        this.internetValidated = internetValidated;
        this.usbTransport = usbTransport;
        this.wifiTransport = wifiTransport;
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
        return new PhoneStatus(wifi != null && wifi.isWifiEnabled(), validated, usb, wlan);
    }

    public String display() {
        return "WLAN: " + (wifiEnabled ? "AN" : "AUS")
                + "\nInternet validiert: " + (internetValidated ? "JA" : "NEIN")
                + "\nAktiver Weg: " + (usbTransport ? "USB" : (wifiTransport ? "WLAN" : "Mobil/sonstig"));
    }

    public String toJson() {
        return "{\"wifi_enabled\":" + wifiEnabled
                + ",\"internet_validated\":" + internetValidated
                + ",\"usb_transport\":" + usbTransport
                + ",\"wifi_transport\":" + wifiTransport
                + ",\"warning\":\"" + (usbTransport && wifiEnabled ? "WLAN ist trotz USB-Tethering aktiv" : "") + "\"}";
    }
}
