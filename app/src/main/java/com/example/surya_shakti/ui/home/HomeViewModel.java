// FILE: ui/home/HomeViewModel.java
package com.example.surya_shakti.ui.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.surya_shakti.data.model.EnergyLog;
import com.example.surya_shakti.data.model.WeatherCondition;
import com.example.surya_shakti.data.repository.EnergyRepository;
import com.example.surya_shakti.util.EnergyCalculator;
import com.example.surya_shakti.util.SimulationEngine;

import java.util.List;

public class HomeViewModel extends AndroidViewModel {

    private final EnergyRepository repository;

    private final LiveData<EnergyLog> todayLog;
    private final LiveData<List<EnergyLog>> last30DaysLogs;

    private final MediatorLiveData<Float> todaySavings = new MediatorLiveData<>();
    private final MediatorLiveData<Float> independenceScore = new MediatorLiveData<>();
    private final MediatorLiveData<Boolean> isOverGeneration = new MediatorLiveData<>();
    private final MediatorLiveData<Float> exportKwh = new MediatorLiveData<>();
    private final MutableLiveData<WeatherCondition> currentWeather = new MutableLiveData<>(WeatherCondition.SUNNY);
    private final MediatorLiveData<Boolean> isPeakSun = new MediatorLiveData<>();

    public HomeViewModel(@NonNull Application application) {
        super(application);
        repository = new EnergyRepository(application);
        todayLog = repository.getTodayLog();
        last30DaysLogs = repository.getLast30DaysLogs();

        // Derive computed values from todayLog
        todaySavings.addSource(todayLog, log -> updateDerivedValues(log));
        independenceScore.addSource(todayLog, log -> updateDerivedValues(log));
        isOverGeneration.addSource(todayLog, log -> updateDerivedValues(log));
        exportKwh.addSource(todayLog, log -> updateDerivedValues(log));

        // isPeakSun depends on currentWeather
        isPeakSun.addSource(currentWeather, weather ->
                isPeakSun.setValue(SimulationEngine.isPeakSunTime(weather))
        );

        // Initialize defaults
        todaySavings.setValue(0f);
        independenceScore.setValue(0f);
        isOverGeneration.setValue(false);
        exportKwh.setValue(0f);
        isPeakSun.setValue(SimulationEngine.isPeakSunTime(WeatherCondition.SUNNY));
    }

    private void updateDerivedValues(EnergyLog log) {
        if (log != null) {
            float gen = log.getGeneratedKwh();
            float con = log.getConsumedKwh();
            float rate = log.getPerUnitRateRupees();

            todaySavings.setValue(EnergyCalculator.calculateSavings(gen, con, rate));
            independenceScore.setValue(EnergyCalculator.calculateGreenIndependenceScore(gen, con));
            isOverGeneration.setValue(EnergyCalculator.isOverGeneration(gen, con));
            exportKwh.setValue(EnergyCalculator.calculateGridExport(gen, con));
        } else {
            todaySavings.setValue(0f);
            independenceScore.setValue(0f);
            isOverGeneration.setValue(false);
            exportKwh.setValue(0f);
        }
    }

    public void cycleWeather() {
        WeatherCondition current = currentWeather.getValue();
        if (current == null) current = WeatherCondition.SUNNY;
        switch (current) {
            case SUNNY:
                currentWeather.setValue(WeatherCondition.PARTLY_CLOUDY);
                break;
            case PARTLY_CLOUDY:
                currentWeather.setValue(WeatherCondition.CLOUDY);
                break;
            case CLOUDY:
                currentWeather.setValue(WeatherCondition.SUNNY);
                break;
        }
    }

    // Getters
    public LiveData<EnergyLog> getTodayLog() { return todayLog; }
    public LiveData<List<EnergyLog>> getLast30DaysLogs() { return last30DaysLogs; }
    public LiveData<Float> getTodaySavings() { return todaySavings; }
    public LiveData<Float> getIndependenceScore() { return independenceScore; }
    public LiveData<Boolean> getIsOverGeneration() { return isOverGeneration; }
    public LiveData<Float> getExportKwh() { return exportKwh; }
    public LiveData<WeatherCondition> getCurrentWeather() { return currentWeather; }
    public LiveData<Boolean> getIsPeakSun() { return isPeakSun; }
}
