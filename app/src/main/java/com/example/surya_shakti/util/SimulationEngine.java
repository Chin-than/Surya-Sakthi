// FILE: util/SimulationEngine.java
package com.example.surya_shakti.util;

import com.example.surya_shakti.data.model.WeatherCondition;

import java.util.Calendar;
import java.util.Random;

public final class SimulationEngine {

    private static final Random random = new Random();

    private SimulationEngine() {
        // Utility class — no instantiation
    }

    /**
     * Returns simulated kWh based on weather:
     * SUNNY:         random between 4.0–6.5 kWh
     * PARTLY_CLOUDY: random between 2.0–3.5 kWh
     * CLOUDY:        random between 0.5–1.5 kWh
     */
    public static float simulateDailyGeneration(WeatherCondition weather) {
        switch (weather) {
            case SUNNY:
                return 4.0f + random.nextFloat() * 2.5f;       // 4.0 – 6.5
            case PARTLY_CLOUDY:
                return 2.0f + random.nextFloat() * 1.5f;       // 2.0 – 3.5
            case CLOUDY:
                return 0.5f + random.nextFloat() * 1.0f;       // 0.5 – 1.5
            default:
                return 0f;
        }
    }

    /**
     * Returns true only for SUNNY condition between 10am–3pm
     */
    public static boolean isPeakSunTime(WeatherCondition weather) {
        if (weather != WeatherCondition.SUNNY) {
            return false;
        }
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 10 && hour < 15;
    }

    /**
     * Returns a human-readable weather description string
     */
    public static String getWeatherDescription(WeatherCondition weather) {
        switch (weather) {
            case SUNNY:
                return "Clear skies with bright sunshine — ideal solar generation conditions.";
            case PARTLY_CLOUDY:
                return "Partly cloudy skies — moderate solar generation expected.";
            case CLOUDY:
                return "Overcast skies — low solar generation expected today.";
            default:
                return "Unknown weather condition.";
        }
    }
}
