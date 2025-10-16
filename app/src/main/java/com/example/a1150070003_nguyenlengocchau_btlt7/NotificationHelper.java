package com.example.a1150070003_nguyenlengocchau_btlt7;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class NotificationHelper {

    public static Notification createNotification(Context context, int progress, boolean isPaused) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    DownloadService.CHANNEL_ID,
                    "Download Channel",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, DownloadService.CHANNEL_ID)
                .setContentTitle("Download Manager")
                .setContentText("Progress: " + progress + "%")
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setOnlyAlertOnce(true)
                .setProgress(100, progress, false);

        // 🔹 Cancel action (luôn có)
        Intent cancelIntent = new Intent(context, DownloadReceiver.class).setAction(DownloadService.ACTION_CANCEL);
        PendingIntent cancelPending = PendingIntent.getBroadcast(
                context, 2, cancelIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        builder.addAction(android.R.drawable.ic_delete, "Cancel", cancelPending);

        if (isPaused) {
            // 🔹 Nếu đang PAUSE thì hiển thị Resume
            Intent resumeIntent = new Intent(context, DownloadReceiver.class).setAction(DownloadService.ACTION_RESUME);
            PendingIntent resumePending = PendingIntent.getBroadcast(
                    context, 1, resumeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            builder.addAction(android.R.drawable.ic_media_play, "Resume", resumePending);
        } else {
            // 🔹 Nếu đang tải thì hiển thị Pause
            Intent pauseIntent = new Intent(context, DownloadReceiver.class).setAction(DownloadService.ACTION_PAUSE);
            PendingIntent pausePending = PendingIntent.getBroadcast(
                    context, 0, pauseIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            builder.addAction(android.R.drawable.ic_media_pause, "Pause", pausePending);
        }

        return builder.build();
    }

    public static void updateNotification(Context context, int progress, boolean isPaused) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(1, createNotification(context, progress, isPaused));
        }
    }
}
