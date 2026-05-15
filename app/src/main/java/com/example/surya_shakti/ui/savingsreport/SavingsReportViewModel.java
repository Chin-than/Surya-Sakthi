// FILE: ui/savingsreport/SavingsReportViewModel.java
package com.example.surya_shakti.ui.savingsreport;

import android.app.Application;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.surya_shakti.data.model.EnergyLog;
import com.example.surya_shakti.data.model.WeatherCondition;
import com.example.surya_shakti.data.repository.EnergyRepository;
import com.example.surya_shakti.util.DateUtils;
import com.example.surya_shakti.util.EnergyCalculator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SavingsReportViewModel extends AndroidViewModel {

    private final EnergyRepository repository;
    private final LiveData<List<EnergyLog>> last30DaysLogs;

    private final MediatorLiveData<Float> totalSavings = new MediatorLiveData<>();
    private final MediatorLiveData<Float> totalGenerated = new MediatorLiveData<>();
    private final MediatorLiveData<Float> totalConsumed = new MediatorLiveData<>();
    private final MediatorLiveData<Float> averageIndependence = new MediatorLiveData<>();

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public SavingsReportViewModel(@NonNull Application application) {
        super(application);
        repository = new EnergyRepository(application);
        last30DaysLogs = repository.getLast30DaysLogs();

        // Initialize defaults
        totalSavings.setValue(0f);
        totalGenerated.setValue(0f);
        totalConsumed.setValue(0f);
        averageIndependence.setValue(0f);

        // Derive computed values from last30DaysLogs
        totalSavings.addSource(last30DaysLogs, this::computeAggregates);
        totalGenerated.addSource(last30DaysLogs, this::computeAggregates);
        totalConsumed.addSource(last30DaysLogs, this::computeAggregates);
        averageIndependence.addSource(last30DaysLogs, this::computeAggregates);
    }

    private void computeAggregates(List<EnergyLog> logs) {
        if (logs == null || logs.isEmpty()) {
            totalSavings.setValue(0f);
            totalGenerated.setValue(0f);
            totalConsumed.setValue(0f);
            averageIndependence.setValue(0f);
            return;
        }

        float savings = EnergyCalculator.calculate30DaySavings(logs);
        float[] totals = EnergyCalculator.calculate30DayTotals(logs);
        float avgIndependence = 0f;

        for (EnergyLog log : logs) {
            avgIndependence += EnergyCalculator.calculateGreenIndependenceScore(
                    log.getGeneratedKwh(), log.getConsumedKwh());
        }
        avgIndependence /= logs.size();

        totalSavings.setValue(savings);
        totalGenerated.setValue(totals[0]);
        totalConsumed.setValue(totals[1]);
        averageIndependence.setValue(avgIndependence);
    }

    /**
     * Exports the 30-day data as a CSV file and returns the URI via LiveData.
     */
    public LiveData<Uri> exportToCsv() {
        MutableLiveData<Uri> resultUri = new MutableLiveData<>();
        List<EnergyLog> logs = last30DaysLogs.getValue();

        executorService.execute(() -> {
            if (logs == null || logs.isEmpty()) {
                resultUri.postValue(null);
                return;
            }

            try {
                Context context = getApplication();
                String fileName = "surya_shakti_report_" + System.currentTimeMillis() + ".csv";

                StringBuilder csv = new StringBuilder();
                csv.append("Date,Generated_kWh,Consumed_kWh,Net_kWh,Savings_INR,Independence_%,Weather,Battery_%\n");

                for (EnergyLog log : logs) {
                    float net = EnergyCalculator.calculateNetEnergy(log.getGeneratedKwh(), log.getConsumedKwh());
                    float savingsVal = EnergyCalculator.calculateSavings(
                            log.getGeneratedKwh(), log.getConsumedKwh(), log.getPerUnitRateRupees());
                    float independence = EnergyCalculator.calculateGreenIndependenceScore(
                            log.getGeneratedKwh(), log.getConsumedKwh());
                    String weatherStr = log.getWeatherCondition() != null ?
                            log.getWeatherCondition().name() : "UNKNOWN";

                    csv.append(String.format(Locale.US, "%s,%.2f,%.2f,%.2f,%.2f,%.1f,%s,%d\n",
                            DateUtils.formatDisplayDate(log.getDate()),
                            log.getGeneratedKwh(),
                            log.getConsumedKwh(),
                            net,
                            savingsVal,
                            independence,
                            weatherStr,
                            log.getBatteryLevelPercent()));
                }

                Uri uri = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // Use MediaStore for Android 10+
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                    values.put(MediaStore.Downloads.MIME_TYPE, "text/csv");
                    values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                    uri = context.getContentResolver().insert(
                            MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

                    if (uri != null) {
                        try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                            if (os != null) {
                                os.write(csv.toString().getBytes());
                            }
                        }
                    }
                } else {
                    // Legacy storage
                    File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                    File file = new File(dir, fileName);
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        fos.write(csv.toString().getBytes());
                    }
                    uri = Uri.fromFile(file);
                }

                resultUri.postValue(uri);
            } catch (IOException e) {
                resultUri.postValue(null);
            }
        });

        return resultUri;
    }

    public void deleteAllLogs() {
        repository.deleteAllLogs();
    }

    // Getters
    public LiveData<List<EnergyLog>> getLast30DaysLogs() { return last30DaysLogs; }
    public LiveData<Float> getTotalSavings() { return totalSavings; }
    public LiveData<Float> getTotalGenerated() { return totalGenerated; }
    public LiveData<Float> getTotalConsumed() { return totalConsumed; }
    public LiveData<Float> getAverageIndependence() { return averageIndependence; }
}
