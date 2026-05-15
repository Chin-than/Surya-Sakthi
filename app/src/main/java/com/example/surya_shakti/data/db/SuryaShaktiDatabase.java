// FILE: data/db/SuryaShaktiDatabase.java
package com.example.surya_shakti.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.surya_shakti.data.model.EnergyLog;

@Database(entities = {EnergyLog.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class SuryaShaktiDatabase extends RoomDatabase {

    public abstract EnergyLogDao energyLogDao();

    private static volatile SuryaShaktiDatabase INSTANCE;

    public static SuryaShaktiDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (SuryaShaktiDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            SuryaShaktiDatabase.class,
                            "surya_shakti_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
