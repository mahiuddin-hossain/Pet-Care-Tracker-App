package com.suitexen.fluffly.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.suitexen.fluffly.data.dao.DailyRoutineDao;
import com.suitexen.fluffly.data.dao.ExpenseDao;
import com.suitexen.fluffly.data.dao.EventDao;
import com.suitexen.fluffly.data.dao.HealthMedicalDao;
import com.suitexen.fluffly.data.dao.NotificationDao;
import com.suitexen.fluffly.data.dao.RecentActivityDao;
import com.suitexen.fluffly.data.dao.PetDao;
import com.suitexen.fluffly.data.dao.UserDao;
import com.suitexen.fluffly.data.entity.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {
        Pet.class,
        User.class,
        Activity.class,
        VaccinationRecord.class,
        MedicationRecord.class,
        WeightRecord.class,
        VetVisitRecord.class,
        AllergyRecord.class,
        SymptomRecord.class,
        FeedingScheduleRecord.class,
        WalkingExerciseRecord.class,
        PottyLogRecord.class,
        DailyGroomingRecord.class,
        PlaytimeRecord.class,
        DailyMedicationRecord.class,
        ExpenseRecord.class,
        EventRecord.class,
        NotificationRecord.class
}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract PetDao petDao();
    public abstract UserDao userDao();
    public abstract RecentActivityDao activityDao();
    public abstract HealthMedicalDao healthMedicalDao();
    public abstract DailyRoutineDao dailyRoutineDao();
    public abstract ExpenseDao expenseDao();
    public abstract EventDao eventDao();
    public abstract NotificationDao notificationDao();

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "pet_care_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    // Legacy method for backward compatibility
    public static AppDatabase getDatabase(final Context context) {
        return getInstance(context);
    }
}