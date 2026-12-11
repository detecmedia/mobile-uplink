package org.mobileuplink;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import androidx.annotation.Nullable;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import android.content.pm.PackageManager;
import rikka.shizuku.Shizuku;
import java.lang.reflect.Method;

public class StatusService extends Service {
    private static final String CHANNEL = "mobile-uplink-status";
    private Thread worker;
    private ServerSocket statusSocket;
    private Thread httpWorker;

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL, "RPI Uplink Switcher", NotificationManager.IMPORTANCE_LOW));
        Notification n = new Notification.Builder(this, CHANNEL)
                .setContentTitle("RPI Uplink Switcher")
                .setContentText("Netzwerkstatus wird überwacht")
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .setOngoing(true).build();
        startForeground(1001, n);
        worker = new Thread(this::monitorUplink, "mobile-uplink-monitor");
        worker.start();
        httpWorker = new Thread(this::serveStatus, "mobile-uplink-http");
        httpWorker.start();
    }

    private void monitorUplink() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                PhoneStatus current = PhoneStatus.read(this);
                if ((current.usbTethering || current.hotspotEnabled || isUsbTetheringConfigured()) && current.wifiEnabled) {
                    disableWifiWithShizuku();
                }
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Throwable ignored) { }
        }
    }

    private void disableWifiWithShizuku() {
        try {
            if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) return;
            Method method = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
            method.setAccessible(true);
            Process process = (Process) method.invoke(null,
                    new Object[]{new String[]{"sh", "-c", "cmd wifi set-wifi-enabled disabled"}, null, null});
            process.waitFor();
        } catch (Throwable ignored) { }
    }

    private boolean isUsbTetheringConfigured() {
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

    @Override public int onStartCommand(Intent intent, int flags, int id) { return START_STICKY; }
    private void serveStatus() {
        try (ServerSocket server = new ServerSocket(8787)) {
            statusSocket = server;
            while (!Thread.currentThread().isInterrupted()) {
                try (Socket client = server.accept(); BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.US_ASCII)); OutputStream out = client.getOutputStream()) {
                    String request = in.readLine();
                    String headerLine;
                    while ((headerLine = in.readLine()) != null && !headerLine.isEmpty()) { /* drain headers */ }
                    if (request != null && request.startsWith("GET /status")) {
                        byte[] body = PhoneStatus.read(this).toJson().getBytes(StandardCharsets.UTF_8);
                        String header = "HTTP/1.1 200 OK\r\nContent-Type: application/json; charset=utf-8\r\nContent-Length: " + body.length + "\r\nConnection: close\r\n\r\n";
                        out.write(header.getBytes(StandardCharsets.US_ASCII));
                        out.write(body);
                    } else {
                        byte[] body = "Not Found".getBytes(StandardCharsets.US_ASCII);
                        out.write(("HTTP/1.1 404 Not Found\r\nContent-Length: 9\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
                        out.write(body);
                    }
                    out.flush();
                } catch (IOException ignored) { }
            }
        } catch (IOException ignored) { }
    }

    @Override public void onDestroy() { if (worker != null) worker.interrupt(); if (httpWorker != null) httpWorker.interrupt(); if (statusSocket != null) try { statusSocket.close(); } catch (IOException ignored) { } super.onDestroy(); }
    @Nullable @Override public IBinder onBind(Intent intent) { return null; }
}
