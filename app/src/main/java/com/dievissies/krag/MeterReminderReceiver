
package com.dievissies.krag;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;

public class MeterReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        Intent openApp = new Intent(context, MainActivity.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(
            context,
            1,
            openApp,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification =
            new Notification.Builder(context, "meter_reminders")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Die Vissies Krag")
                .setContentText(
                    "Please record your electricity meter reading."
                )
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build();

        NotificationManager manager =
            (NotificationManager) context.getSystemService(
                Context.NOTIFICATION_SERVICE
            );

        manager.notify(
            (int) (System.currentTimeMillis() / 1000),
            notification
        );
    }
}
