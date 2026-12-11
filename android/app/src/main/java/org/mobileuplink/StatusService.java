package org.mobileuplink;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import androidx.annotation.Nullable;

public class StatusService extends Service {
    private static final String CHANNEL = "mobile-uplink-status";
    private Thread worker;

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Mobile Uplink", NotificationManager.IMPORTANCE_LOW));
        Notification n = new Notification.Builder(this, CHANNEL)
                .setContentTitle("Mobile Uplink")
                .setContentText("Netzwerkstatus wird überwacht")
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .setOngoing(true).build();
        startForeground(1001, n);
        worker = new Thread(() -> { while (!Thread.currentThread().isInterrupted()) { try { Thread.sleep(15000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } } });
        worker.start();
    }

    @Override public int onStartCommand(Intent intent, int flags, int id) { return START_STICKY; }
    @Override public void onDestroy() { if (worker != null) worker.interrupt(); super.onDestroy(); }
    @Nullable @Override public IBinder onBind(Intent intent) { return null; }
}
