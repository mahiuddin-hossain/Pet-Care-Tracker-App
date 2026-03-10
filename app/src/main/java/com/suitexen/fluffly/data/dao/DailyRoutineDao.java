package com.suitexen.fluffly.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.suitexen.fluffly.data.entity.*;

import java.util.List;

@Dao
public interface DailyRoutineDao {

    // ============ Feeding Schedule Records ============
    @Insert
    long insertFeedingSchedule(FeedingScheduleRecord record);

    @Update
    void updateFeedingSchedule(FeedingScheduleRecord record);

    @Delete
    void deleteFeedingSchedule(FeedingScheduleRecord record);

    @Query("SELECT * FROM feeding_schedule_records WHERE petId = :petId ORDER BY createdAt DESC")
    LiveData<List<FeedingScheduleRecord>> getFeedingSchedulesByPetId(int petId);

    // ============ Walking Exercise Records ============
    @Insert
    long insertWalkingExercise(WalkingExerciseRecord record);

    @Update
    void updateWalkingExercise(WalkingExerciseRecord record);

    @Delete
    void deleteWalkingExercise(WalkingExerciseRecord record);

    @Query("SELECT * FROM walking_exercise_records WHERE petId = :petId ORDER BY createdAt DESC")
    LiveData<List<WalkingExerciseRecord>> getWalkingExercisesByPetId(int petId);

    // ============ Potty Log Records ============
    @Insert
    long insertPottyLog(PottyLogRecord record);

    @Update
    void updatePottyLog(PottyLogRecord record);

    @Delete
    void deletePottyLog(PottyLogRecord record);

    @Query("SELECT * FROM potty_log_records WHERE petId = :petId ORDER BY createdAt DESC")
    LiveData<List<PottyLogRecord>> getPottyLogsByPetId(int petId);

    // ============ Daily Grooming Records ============
    @Insert
    long insertDailyGrooming(DailyGroomingRecord record);

    @Update
    void updateDailyGrooming(DailyGroomingRecord record);

    @Delete
    void deleteDailyGrooming(DailyGroomingRecord record);

    @Query("SELECT * FROM daily_grooming_records WHERE petId = :petId ORDER BY createdAt DESC")
    LiveData<List<DailyGroomingRecord>> getDailyGroomingsByPetId(int petId);

    // ============ Playtime Records ============
    @Insert
    long insertPlaytime(PlaytimeRecord record);

    @Update
    void updatePlaytime(PlaytimeRecord record);

    @Delete
    void deletePlaytime(PlaytimeRecord record);

    @Query("SELECT * FROM playtime_records WHERE petId = :petId ORDER BY createdAt DESC")
    LiveData<List<PlaytimeRecord>> getPlaytimesByPetId(int petId);

    // ============ Daily Medication Records ============
    @Insert
    long insertDailyMedication(DailyMedicationRecord record);

    @Update
    void updateDailyMedication(DailyMedicationRecord record);

    @Delete
    void deleteDailyMedication(DailyMedicationRecord record);

    @Query("SELECT * FROM daily_medication_records WHERE petId = :petId ORDER BY createdAt DESC")
    LiveData<List<DailyMedicationRecord>> getDailyMedicationsByPetId(int petId);


    @Query("UPDATE feeding_schedule_records SET isFed = 0 WHERE petId = :petId")
    void resetDailyFeedingStatus(int petId);

    // Walking Exercise Reset
    @Query("UPDATE walking_exercise_records SET isCompleted = 0 WHERE petId = :petId")
    void resetDailyWalkingStatus(int petId);

    // Grooming Reset
    @Query("UPDATE daily_grooming_records SET isCompleted = 0 WHERE petId = :petId")
    void resetDailyGroomingStatus(int petId);

    // Medication Reset
    @Query("UPDATE daily_medication_records SET isTaken = 0 WHERE petId = :petId")
    void resetDailyMedicationStatus(int petId);


    // Add these methods to your existing DailyRoutineDao

    @Query("UPDATE feeding_schedule_records SET isFed = NOT isFed WHERE id = :id")
    void toggleFeedingStatus(int id);

    @Query("UPDATE walking_exercise_records SET isCompleted = NOT isCompleted WHERE id = :id")
    void toggleWalkingStatus(int id);

    @Query("UPDATE daily_grooming_records SET isCompleted = NOT isCompleted WHERE id = :id")
    void toggleGroomingStatus(int id);

    @Query("UPDATE daily_medication_records SET isTaken = NOT isTaken WHERE id = :id")
    void toggleMedicationStatus(int id);


    // NEW METHODS FOR REMINDERS
    @Query("UPDATE feeding_schedule_records SET isFed = :isFed WHERE id = :id")
    void setFeedingFed(int id, boolean isFed);

    @Query("UPDATE daily_medication_records SET isTaken = :isTaken WHERE id = :id")
    void setMedicationTaken(int id, boolean isTaken);

    // Synchronous fetch for BootReceiver (No LiveData)
    @Query("SELECT * FROM feeding_schedule_records")
    List<FeedingScheduleRecord> getAllFeedingsSync();



    @Query("SELECT * FROM feeding_schedule_records WHERE petId = :petId ORDER BY createdAt DESC")
    List<FeedingScheduleRecord> getFeedingSchedulesByPetIdSync(int petId);

    @Query("SELECT * FROM walking_exercise_records WHERE petId = :petId ORDER BY createdAt DESC")
    List<WalkingExerciseRecord> getWalkingExercisesByPetIdSync(int petId);

    @Query("SELECT * FROM potty_log_records WHERE petId = :petId ORDER BY createdAt DESC")
    List<PottyLogRecord> getPottyLogsByPetIdSync(int petId);

    @Query("SELECT * FROM daily_grooming_records WHERE petId = :petId ORDER BY createdAt DESC")
    List<DailyGroomingRecord> getDailyGroomingsByPetIdSync(int petId);

    @Query("SELECT * FROM playtime_records WHERE petId = :petId ORDER BY createdAt DESC")
    List<PlaytimeRecord> getPlaytimesByPetIdSync(int petId);

    @Query("SELECT * FROM daily_medication_records WHERE petId = :petId ORDER BY createdAt DESC")
    List<DailyMedicationRecord> getDailyMedicationsByPetIdSync(int petId);

}