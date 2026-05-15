// FILE: util/EnergyCalculator.java
package com.example.surya_shakti.util;

import com.example.surya_shakti.data.model.EnergyLog;

import java.util.List;

public final class EnergyCalculator {

    private EnergyCalculator() {
        // Utility class — no instantiation
    }

    /**
     * Net energy = generated - consumed
     * Negative = deficit, Positive = surplus/export
     */
    public static float calculateNetEnergy(float generated, float consumed) {
        return generated - consumed;
    }

    /**
     * Savings = min(generated, consumed) * perUnitRate
     * You don't pay for solar energy you used yourself
     */
    public static float calculateSavings(float generated, float consumed, float perUnitRate) {
        return Math.min(generated, consumed) * perUnitRate;
    }

    /**
     * Export = max(0, generated - consumed) * perUnitRate
     * Energy sold back to the grid
     */
    public static float calculateGridExport(float generated, float consumed) {
        return Math.max(0f, generated - consumed);
    }

    /**
     * Independence score = (generated / consumed) clamped to [0, 1] * 100
     * Returns percentage (0–100)
     */
    public static float calculateGreenIndependenceScore(float generated, float consumed) {
        if (consumed <= 0f) {
            return generated > 0f ? 100f : 0f;
        }
        float ratio = generated / consumed;
        return Math.max(0f, Math.min(1f, ratio)) * 100f;
    }

    /**
     * Aggregate 30-day savings from a list of EnergyLog entries
     */
    public static float calculate30DaySavings(List<EnergyLog> logs) {
        float totalSavings = 0f;
        if (logs != null) {
            for (EnergyLog log : logs) {
                totalSavings += calculateSavings(
                        log.getGeneratedKwh(),
                        log.getConsumedKwh(),
                        log.getPerUnitRateRupees()
                );
            }
        }
        return totalSavings;
    }

    /**
     * Over-generation check: returns true if generated > consumed
     */
    public static boolean isOverGeneration(float generated, float consumed) {
        return generated > consumed;
    }

    /**
     * 30-day totals for generation and consumption
     * Returns float[2]: [totalGenerated, totalConsumed]
     */
    public static float[] calculate30DayTotals(List<EnergyLog> logs) {
        float totalGenerated = 0f;
        float totalConsumed = 0f;
        if (logs != null) {
            for (EnergyLog log : logs) {
                totalGenerated += log.getGeneratedKwh();
                totalConsumed += log.getConsumedKwh();
            }
        }
        return new float[]{totalGenerated, totalConsumed};
    }
}
