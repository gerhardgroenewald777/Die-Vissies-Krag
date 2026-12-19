
package com.dievissies.krag;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.AlarmManager;
import java.util.Calendar;

public class MeterReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            scheduleReminder(context, 6, 600);
            scheduleReminder(context, 18, 1800);
            return;
        }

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

    private void scheduleReminder(
        Context context, int hour, int requestCode
    ) {

        AlarmManager alarmManager =
            (AlarmManager) context.getSystemService(
                Context.ALARM_SERVICE
            );

        Intent reminderIntent =
            new Intent(context, MeterReminderReceiver.class);

        PendingIntent pendingIntent =
            PendingIntent.getBroadcast(
                context,
                requestCode,
                reminderIntent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );

        Calendar calendar = Calendar.getInstance();

        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.getTimeInMillis(),
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        );
    }
}
