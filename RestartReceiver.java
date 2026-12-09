package com.cloudphone.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class RestartReceiver extends BroadcastReceiver {

    private static final String TAG = "RestartReceiver";
    private static final int REQ_CODE = 2001;

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "Restart triggered — khởi động lại service + activity");
        KeepAliveService.start(context);

        // Mở lại MainActivity nếu bị kill
        Intent act = new Intent(context, MainActivity.class);
        act.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        try {
            context.startActivity(act);
        } catch (Exception e) {
            Log.e(TAG, "Không mở được activity: " + e.getMessage());
        }
    }

    public static void scheduleRestart(Context ctx, long delayMs) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent i = new Intent(ctx, RestartReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pi = PendingIntent.getBroadcast(ctx, REQ_CODE, i, flags);

        long triggerAt = System.currentTimeMillis() + delayMs;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && !am.canScheduleExactAlarms()) {
            // Không có quyền exact alarm → dùng inexact
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        }
    }
}