// FILE: notification/SolarNotificationManager.java
package com.example.surya_shakti.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.surya_shakti.MainActivity;
import com.example.surya_shakti.R;

public final class SolarNotificationManager {

    public static final String CHANNEL_ID = "surya_shakti_peak_sun";
    public static final int NOTIFICATION_ID_PEAK_SUN = 1001;

    private SolarNotificationManager() {
        // Utility class — no instantiation
    }

    /**
     * Call once in Application.onCreate() to register the notification channel.
     */
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Peak Sun Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for peak solar generation times");
            channel.enableVibration(true);

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Posts a high-priority notification alerting the user that it's peak sun time.
     * Tapping it opens MainActivity on the Home tab.
     */
    public static void showPeakSunNotification(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("navigate_to", "home");

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_solar)
                .setContentTitle("\uD83C\uDF1E High Sun Alert!")
                .setContentText("Perfect time to run heavy appliances like pump, washing machine, or AC. You're generating peak solar power right now!")
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("Perfect time to run heavy appliances like pump, washing machine, or AC. You're generating peak solar power right now!"))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setColor(context.getResources().getColor(R.color.solar_yellow, null));

        try {
            NotificationManagerCompat managerCompat = NotificationManagerCompat.from(context);
            managerCompat.notify(NOTIFICATION_ID_PEAK_SUN, builder.build());
        } catch (SecurityException e) {
            // Permission not granted — silently fail
        }
    }

    /**
     * Cancels the peak sun notification.
     */
    public static void cancelPeakSunNotification(Context context) {
        NotificationManagerCompat managerCompat = NotificationManagerCompat.from(context);
        managerCompat.cancel(NOTIFICATION_ID_PEAK_SUN);
    }
}
