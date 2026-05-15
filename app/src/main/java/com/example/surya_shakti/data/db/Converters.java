// FILE: data/db/Converters.java
package com.example.surya_shakti.data.db;

import androidx.room.TypeConverter;

import com.example.surya_shakti.data.model.WeatherCondition;

public class Converters {

    @TypeConverter
    public static String fromWeatherCondition(WeatherCondition condition) {
        return condition == null ? null : condition.name();
    }

    @TypeConverter
    public static WeatherCondition toWeatherCondition(String value) {
        return value == null ? null : WeatherCondition.valueOf(value);
    }
}
