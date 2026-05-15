// FILE: ui/generationlog/GenerationLogViewModel.java
package com.example.surya_shakti.ui.generationlog;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.surya_shakti.data.model.EnergyLog;
import com.example.surya_shakti.data.model.WeatherCondition;
import com.example.surya_shakti.data.repository.EnergyRepository;
import com.example.surya_shakti.util.SimulationEngine;

public class GenerationLogViewModel extends AndroidViewModel {

    private final EnergyRepository repository;

    private final MutableLiveData<Boolean> saveSuccess = new MutableLiveData<>();
    private final MutableLiveData<Float> simulatedGeneration = new MutableLiveData<>();

    public GenerationLogViewModel(@NonNull Application application) {
        super(application);
        repository = new EnergyRepository(application);
    }

    public void simulateGeneration(WeatherCondition weather) {
        float simulated = SimulationEngine.simulateDailyGeneration(weather);
        // Round to 2 decimal places
        simulated = Math.round(simulated * 100f) / 100f;
        simulatedGeneration.setValue(simulated);
    }

    public void saveLog(float generatedKwh, float consumedKwh, int batteryLevel,
                        WeatherCondition weather, float perUnitRate, boolean isSimulated) {
        EnergyLog log = new EnergyLog(
                0, // date will be set by repository
                generatedKwh,
                consumedKwh,
                batteryLevel,
                weather,
                perUnitRate,
                isSimulated
        );

        repository.insertOrUpdateToday(log, () -> saveSuccess.postValue(true));
    }

    public MutableLiveData<Boolean> getSaveSuccess() { return saveSuccess; }
    public MutableLiveData<Float> getSimulatedGeneration() { return simulatedGeneration; }
}
