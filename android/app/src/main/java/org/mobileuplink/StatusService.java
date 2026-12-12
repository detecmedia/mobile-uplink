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

public class StatusService extends Service {
    private static final String CHANNEL = "mobile-uplink-status";
    private ServerSocket statusSocket;
    private Thread httpWorker;

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL, getString(R.string.notification_channel), NotificationManager.IMPORTANCE_LOW));
        Notification n = new Notification.Builder(this, CHANNEL)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getString(R.string.notification_text))
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .setOngoing(true).build();
        startForeground(1001, n);
        httpWorker = new Thread(this::serveStatus, "mobile-uplink-http");
        httpWorker.start();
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

    @Override public void onDestroy() { if (httpWorker != null) httpWorker.interrupt(); if (statusSocket != null) try { statusSocket.close(); } catch (IOException ignored) { } super.onDestroy(); }
    @Nullable @Override public IBinder onBind(Intent intent) { return null; }
}
