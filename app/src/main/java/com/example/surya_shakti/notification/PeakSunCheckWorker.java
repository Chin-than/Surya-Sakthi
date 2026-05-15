// FILE: notification/PeakSunCheckWorker.java
package com.example.surya_shakti.notification;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.surya_shakti.data.db.EnergyLogDao;
import com.example.surya_shakti.data.db.SuryaShaktiDatabase;
import com.example.surya_shakti.data.model.EnergyLog;
import com.example.surya_shakti.data.model.WeatherCondition;
import com.example.surya_shakti.util.DateUtils;
import com.example.surya_shakti.util.SimulationEngine;

import java.util.Calendar;

public class PeakSunCheckWorker extends Worker {

    public static final String WORK_NAME = "peak_sun_check_worker";

    public PeakSunCheckWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        // Only check between 9am and 4pm
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 9 || hour > 16) {
            return Result.success();
        }

        // Try to get today's weather from the database
        WeatherCondition weather = WeatherCondition.SUNNY; // default
        try {
            SuryaShaktiDatabase db = SuryaShaktiDatabase.getDatabase(getApplicationContext());
            EnergyLogDao dao = db.energyLogDao();
            long startOfDay = DateUtils.getStartOfDayTimestamp();
            EnergyLog todayLog = dao.getLogByDate(startOfDay);
            if (todayLog != null && todayLog.getWeatherCondition() != null) {
                weather = todayLog.getWeatherCondition();
            }
        } catch (Exception e) {
            // If DB fails, use default SUNNY
        }

        // Check if it's peak sun time
        if (SimulationEngine.isPeakSunTime(weather)) {
            SolarNotificationManager.showPeakSunNotification(getApplicationContext());
        } else {
            SolarNotificationManager.cancelPeakSunNotification(getApplicationContext());
        }

        return Result.success();
    }
}
