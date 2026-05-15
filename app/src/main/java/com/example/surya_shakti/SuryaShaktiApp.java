// FILE: SuryaShaktiApp.java
package com.example.surya_shakti;

import android.app.Application;

import androidx.preference.PreferenceManager;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.surya_shakti.data.db.SuryaShaktiDatabase;
import com.example.surya_shakti.notification.PeakSunCheckWorker;
import com.example.surya_shakti.notification.SolarNotificationManager;

import java.util.concurrent.TimeUnit;

public class SuryaShaktiApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize Room database eagerly
        SuryaShaktiDatabase.getDatabase(this);

        // Create notification channel
        SolarNotificationManager.createNotificationChannel(this);

        // Schedule peak sun check worker (runs every 1 hour with 15 min flex)
        schedulePeakSunWorker();
    }

    private void schedulePeakSunWorker() {
        // Only schedule if notifications are enabled
        boolean enabled = PreferenceManager.getDefaultSharedPreferences(this)
                .getBoolean("enable_notifications", true);

        if (enabled) {
            PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
                    PeakSunCheckWorker.class,
                    1, TimeUnit.HOURS,
                    15, TimeUnit.MINUTES
            )
                    .setConstraints(new Constraints.Builder().build())
                    .build();

            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                    PeakSunCheckWorker.WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    workRequest
            );
        }
    }
}
