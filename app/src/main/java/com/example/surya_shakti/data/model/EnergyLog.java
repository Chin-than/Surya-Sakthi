// FILE: data/model/EnergyLog.java
package com.example.surya_shakti.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "energy_logs")
public class EnergyLog {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long date;                      // Unix timestamp (start of day)
    private float generatedKwh;             // Solar energy produced today
    private float consumedKwh;              // Total household consumption
    private int batteryLevelPercent;         // Battery charge (0–100)
    private WeatherCondition weatherCondition;
    private float perUnitRateRupees;         // Electricity rate (₹/kWh)
    private boolean isSimulated;             // Was this entry auto-simulated?

    public EnergyLog() {
        this.perUnitRateRupees = 8.0f;
        this.isSimulated = false;
    }

    public EnergyLog(long date, float generatedKwh, float consumedKwh,
                     int batteryLevelPercent, WeatherCondition weatherCondition,
                     float perUnitRateRupees, boolean isSimulated) {
        this.date = date;
        this.generatedKwh = generatedKwh;
        this.consumedKwh = consumedKwh;
        this.batteryLevelPercent = batteryLevelPercent;
        this.weatherCondition = weatherCondition;
        this.perUnitRateRupees = perUnitRateRupees;
        this.isSimulated = isSimulated;
    }

    // Getters
    public long getId() { return id; }
    public long getDate() { return date; }
    public float getGeneratedKwh() { return generatedKwh; }
    public float getConsumedKwh() { return consumedKwh; }
    public int getBatteryLevelPercent() { return batteryLevelPercent; }
    public WeatherCondition getWeatherCondition() { return weatherCondition; }
    public float getPerUnitRateRupees() { return perUnitRateRupees; }
    public boolean isSimulated() { return isSimulated; }

    // Setters
    public void setId(long id) { this.id = id; }
    public void setDate(long date) { this.date = date; }
    public void setGeneratedKwh(float generatedKwh) { this.generatedKwh = generatedKwh; }
    public void setConsumedKwh(float consumedKwh) { this.consumedKwh = consumedKwh; }
    public void setBatteryLevelPercent(int batteryLevelPercent) { this.batteryLevelPercent = batteryLevelPercent; }
    public void setWeatherCondition(WeatherCondition weatherCondition) { this.weatherCondition = weatherCondition; }
    public void setPerUnitRateRupees(float perUnitRateRupees) { this.perUnitRateRupees = perUnitRateRupees; }
    public void setSimulated(boolean simulated) { isSimulated = simulated; }
}
