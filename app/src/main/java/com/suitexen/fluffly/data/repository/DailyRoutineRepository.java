package com.suitexen.fluffly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.suitexen.fluffly.data.dao.DailyRoutineDao;
import com.suitexen.fluffly.data.dao.PetDao;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.*;
import com.suitexen.fluffly.utils.reminders.NotificationHelper;
import com.suitexen.fluffly.utils.reminders.ReminderManager;
import java.util.List;

public class DailyRoutineRepository {

    private DailyRoutineDao dailyRoutineDao;
    private PetDao petDao;
    private ReminderManager reminderManager;

    public DailyRoutineRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        dailyRoutineDao = database.dailyRoutineDao();
        petDao = database.petDao();

        NotificationHelper.createNotificationChannels(application);
        reminderManager = new ReminderManager(application);
    }

    // ============ Feeding Schedule Methods ============
    public void insertFeedingSchedule(FeedingScheduleRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.insertFeedingSchedule(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setFeedingReminder(record, petName);
        });
    }

    public void updateFeedingSchedule(FeedingScheduleRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.updateFeedingSchedule(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setFeedingReminder(record, petName);
        });
    }

    public void deleteFeedingSchedule(FeedingScheduleRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.deleteFeedingSchedule(record);
            reminderManager.cancelFeedingReminder(record.getId());
        });
    }

    public LiveData<List<FeedingScheduleRecord>> getFeedingSchedulesByPetId(int petId) {
        return dailyRoutineDao.getFeedingSchedulesByPetId(petId);
    }

    // ============ Walking Exercise Methods ============
    public void insertWalkingExercise(WalkingExerciseRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.insertWalkingExercise(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setWalkingReminder(record, petName);
        });
    }

    public void updateWalkingExercise(WalkingExerciseRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.updateWalkingExercise(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setWalkingReminder(record, petName);
        });
    }

    public void deleteWalkingExercise(WalkingExerciseRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.deleteWalkingExercise(record);
            reminderManager.cancelWalkingReminder(record.getId());
        });
    }

    public LiveData<List<WalkingExerciseRecord>> getWalkingExercisesByPetId(int petId) {
        return dailyRoutineDao.getWalkingExercisesByPetId(petId);
    }

    // ============ Daily Grooming Methods ============
    public void insertDailyGrooming(DailyGroomingRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.insertDailyGrooming(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setGroomingReminder(record, petName);
        });
    }

    public void updateDailyGrooming(DailyGroomingRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.updateDailyGrooming(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setGroomingReminder(record, petName);
        });
    }

    public void deleteDailyGrooming(DailyGroomingRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.deleteDailyGrooming(record);
            reminderManager.cancelGroomingReminder(record.getId());
        });
    }

    public LiveData<List<DailyGroomingRecord>> getDailyGroomingsByPetId(int petId) {
        return dailyRoutineDao.getDailyGroomingsByPetId(petId);
    }

    // ============ Daily Medication Methods ============
    public void insertDailyMedication(DailyMedicationRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.insertDailyMedication(record);
            // Note: Usually logic is same as Health Medication but if separate table:
            // String petName = petDao.getPetNameById(record.getPetId());
            // reminderManager.setMedicationReminder(...); // Adapter needed if classes differ
        });
    }

    public void updateDailyMedication(DailyMedicationRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.updateDailyMedication(record));
    }

    public void deleteDailyMedication(DailyMedicationRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.deleteDailyMedication(record));
    }

    public LiveData<List<DailyMedicationRecord>> getDailyMedicationsByPetId(int petId) {
        return dailyRoutineDao.getDailyMedicationsByPetId(petId);
    }

    // ============ Potty & Playtime (Usually no strict reminder, just logging) ============
    public void insertPottyLog(PottyLogRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.insertPottyLog(record));
    }
    public void updatePottyLog(PottyLogRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.updatePottyLog(record));
    }
    public void deletePottyLog(PottyLogRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.deletePottyLog(record));
    }
    public LiveData<List<PottyLogRecord>> getPottyLogsByPetId(int petId) {
        return dailyRoutineDao.getPottyLogsByPetId(petId);
    }

    public void insertPlaytime(PlaytimeRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.insertPlaytime(record));
    }
    public void updatePlaytime(PlaytimeRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.updatePlaytime(record));
    }
    public void deletePlaytime(PlaytimeRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.deletePlaytime(record));
    }
    public LiveData<List<PlaytimeRecord>> getPlaytimesByPetId(int petId) {
        return dailyRoutineDao.getPlaytimesByPetId(petId);
    }

    // ============ Resets ============
    public void resetDailyFeedingStatus(int petId) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.resetDailyFeedingStatus(petId));
    }
    public void resetDailyWalkingStatus(int petId) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.resetDailyWalkingStatus(petId));
    }
    public void resetDailyGroomingStatus(int petId) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.resetDailyGroomingStatus(petId));
    }
    public void resetDailyMedicationStatus(int petId) {
        AppDatabase.databaseWriteExecutor.execute(() -> dailyRoutineDao.resetDailyMedicationStatus(petId));
    }
}