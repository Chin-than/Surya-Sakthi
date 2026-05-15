// FILE: data/db/EnergyLogDao.java
package com.example.surya_shakti.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.surya_shakti.data.model.EnergyLog;

import java.util.List;

@Dao
public interface EnergyLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertLog(EnergyLog log);

    @Update
    void updateLog(EnergyLog log);

    @Delete
    void deleteLog(EnergyLog log);

    @Query("SELECT * FROM energy_logs WHERE date >= :startOfDay AND date <= :endOfDay LIMIT 1")
    LiveData<EnergyLog> getTodayLog(long startOfDay, long endOfDay);

    @Query("SELECT * FROM energy_logs WHERE date >= :startDate ORDER BY date DESC")
    LiveData<List<EnergyLog>> getLast30DaysLogs(long startDate);

    @Query("SELECT * FROM energy_logs ORDER BY date DESC")
    LiveData<List<EnergyLog>> getAllLogs();

    @Query("SELECT * FROM energy_logs WHERE date = :date LIMIT 1")
    EnergyLog getLogByDate(long date);

    @Query("DELETE FROM energy_logs")
    void deleteAllLogs();

    @Query("SELECT * FROM energy_logs WHERE date >= :startOfDay AND date <= :endOfDay LIMIT 1")
    EnergyLog getTodayLogSync(long startOfDay, long endOfDay);
}
