// FILE: data/repository/EnergyRepository.java
package com.example.surya_shakti.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.surya_shakti.data.db.EnergyLogDao;
import com.example.surya_shakti.data.db.SuryaShaktiDatabase;
import com.example.surya_shakti.data.model.EnergyLog;

import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EnergyRepository {

    private final EnergyLogDao energyLogDao;
    private final ExecutorService executorService;

    public EnergyRepository(Application application) {
        SuryaShaktiDatabase db = SuryaShaktiDatabase.getDatabase(application);
        energyLogDao = db.energyLogDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    public void insertLog(EnergyLog log) {
        executorService.execute(() -> energyLogDao.insertLog(log));
    }

    public void updateLog(EnergyLog log) {
        executorService.execute(() -> energyLogDao.updateLog(log));
    }

    public void deleteLog(EnergyLog log) {
        executorService.execute(() -> energyLogDao.deleteLog(log));
    }

    public LiveData<EnergyLog> getTodayLog() {
        long[] dayRange = getTodayRange();
        return energyLogDao.getTodayLog(dayRange[0], dayRange[1]);
    }

    public LiveData<List<EnergyLog>> getLast30DaysLogs() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -30);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return energyLogDao.getLast30DaysLogs(cal.getTimeInMillis());
    }

    public LiveData<List<EnergyLog>> getAllLogs() {
        return energyLogDao.getAllLogs();
    }

    public void insertOrUpdateToday(EnergyLog log, OnCompleteListener listener) {
        executorService.execute(() -> {
            long startOfDay = getStartOfDay();
            EnergyLog existing = energyLogDao.getLogByDate(startOfDay);
            if (existing != null) {
                log.setId(existing.getId());
                log.setDate(startOfDay);
                energyLogDao.updateLog(log);
            } else {
                log.setDate(startOfDay);
                energyLogDao.insertLog(log);
            }
            if (listener != null) {
                listener.onComplete();
            }
        });
    }

    private long getStartOfDay() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private long[] getTodayRange() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        long end = cal.getTimeInMillis();

        return new long[]{start, end};
    }

    public void deleteAllLogs() {
        executorService.execute(() -> energyLogDao.deleteAllLogs());
    }

    public interface OnCompleteListener {
        void onComplete();
    }
}
