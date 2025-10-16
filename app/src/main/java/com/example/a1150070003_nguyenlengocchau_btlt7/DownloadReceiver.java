package com.example.a1150070003_nguyenlengocchau_btlt7;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class DownloadReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (DownloadService.instance != null) {
            switch (action) {
                case DownloadService.ACTION_PAUSE:
                    DownloadService.instance.pauseDownload();
                    break;

                case DownloadService.ACTION_RESUME:
                    DownloadService.instance.resumeDownload();
                    break;

                case DownloadService.ACTION_CANCEL:
                    DownloadService.instance.cancelDownload();
                    context.stopService(new Intent(context, DownloadService.class));
                    break;
            }
        }
    }
}
