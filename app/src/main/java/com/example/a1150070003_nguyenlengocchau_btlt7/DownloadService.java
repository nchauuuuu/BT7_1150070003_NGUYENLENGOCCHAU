package com.example.a1150070003_nguyenlengocchau_btlt7;

import android.app.Notification;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import java.io.BufferedInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class DownloadService extends Service {
    public static final String CHANNEL_ID = "DownloadChannel";
    public static final String ACTION_PAUSE = "ACTION_PAUSE";
    public static final String ACTION_RESUME = "ACTION_RESUME";
    public static final String ACTION_CANCEL = "ACTION_CANCEL";

    // Giữ instance để BroadcastReceiver có thể gọi
    public static DownloadService instance;

    private boolean isPaused = false;
    private boolean isCanceled = false;
    private int currentProgress = 0;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String url = intent.getStringExtra("url");

        // Tạo notification ban đầu (đang chạy nên isPaused = false)
        Notification notification = NotificationHelper.createNotification(this, 0, false);
        startForeground(1, notification);

        if (url != null) startDownload(url);
        return START_NOT_STICKY;
    }

    private void startDownload(String urlStr) {
        new Thread(() -> {
            try {
                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.connect();

                int length = conn.getContentLength();
                InputStream input = new BufferedInputStream(conn.getInputStream());
                FileOutputStream output = openFileOutput("downloaded_file", MODE_PRIVATE);

                byte[] data = new byte[1024];
                int count;
                int total = 0;

                while ((count = input.read(data)) != -1) {
                    if (isCanceled) break;

                    if (isPaused) {
                        synchronized (this) {
                            try {
                                wait();
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                    }

                    total += count;
                    output.write(data, 0, count);

                    // Cập nhật tiến trình hiện tại
                    currentProgress = (int) ((total * 100L) / length);
                    NotificationHelper.updateNotification(this, currentProgress, isPaused);
                }

                output.close();
                input.close();
                stopSelf();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // Control methods
    public void pauseDownload() {
        isPaused = true;
        // Giữ nguyên progress khi pause
        NotificationHelper.updateNotification(this, currentProgress, true);
    }

    public void resumeDownload() {
        isPaused = false;
        synchronized (this) { notify(); }
        // Giữ nguyên progress khi resume
        NotificationHelper.updateNotification(this, currentProgress, false);
    }

    public void cancelDownload() {
        isCanceled = true;
    }
}
