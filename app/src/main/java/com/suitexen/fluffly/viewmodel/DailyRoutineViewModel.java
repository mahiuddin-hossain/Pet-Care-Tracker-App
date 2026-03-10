package com.suitexen.fluffly.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.suitexen.fluffly.data.entity.*;
import com.suitexen.fluffly.data.repository.DailyRoutineRepository;

import java.util.List;

public class DailyRoutineViewModel extends AndroidViewModel {

    private DailyRoutineRepository repository;

    public DailyRoutineViewModel(@NonNull Application application) {
        super(application);
        repository = new DailyRoutineRepository(application);
    }

    // ============ Feeding Schedule Methods ============
    public void insertFeedingSchedule(FeedingScheduleRecord record) {
        repository.insertFeedingSchedule(record);
    }

    public void updateFeedingSchedule(FeedingScheduleRecord record) {
        repository.updateFeedingSchedule(record);
    }

    public void deleteFeedingSchedule(FeedingScheduleRecord record) {
        repository.deleteFeedingSchedule(record);
    }

    public LiveData<List<FeedingScheduleRecord>> getFeedingSchedulesByPetId(int petId) {
        return repository.getFeedingSchedulesByPetId(petId);
    }

    /**
     * NEW: Resets the 'Fed' status of all meals for a specific pet to false.
     * Call this when a new day starts.
     */
    public void resetDailyFeedingStatus(int petId) {
        repository.resetDailyFeedingStatus(petId);
    }

    // ============ Walking Exercise Methods ============
    public void insertWalkingExercise(WalkingExerciseRecord record) {
        repository.insertWalkingExercise(record);
    }

    public void updateWalkingExercise(WalkingExerciseRecord record) {
        repository.updateWalkingExercise(record);
    }

    public void deleteWalkingExercise(WalkingExerciseRecord record) {
        repository.deleteWalkingExercise(record);
    }

    public LiveData<List<WalkingExerciseRecord>> getWalkingExercisesByPetId(int petId) {
        return repository.getWalkingExercisesByPetId(petId);
    }

    // ============ Potty Log Methods ============
    public void insertPottyLog(PottyLogRecord record) {
        repository.insertPottyLog(record);
    }

    public void updatePottyLog(PottyLogRecord record) {
        repository.updatePottyLog(record);
    }

    public void deletePottyLog(PottyLogRecord record) {
        repository.deletePottyLog(record);
    }

    public LiveData<List<PottyLogRecord>> getPottyLogsByPetId(int petId) {
        return repository.getPottyLogsByPetId(petId);
    }

    // ============ Daily Grooming Methods ============
    public void insertDailyGrooming(DailyGroomingRecord record) {
        repository.insertDailyGrooming(record);
    }

    public void updateDailyGrooming(DailyGroomingRecord record) {
        repository.updateDailyGrooming(record);
    }

    public void deleteDailyGrooming(DailyGroomingRecord record) {
        repository.deleteDailyGrooming(record);
    }

    public LiveData<List<DailyGroomingRecord>> getDailyGroomingsByPetId(int petId) {
        return repository.getDailyGroomingsByPetId(petId);
    }

    // ============ Playtime Methods ============
    public void insertPlaytime(PlaytimeRecord record) {
        repository.insertPlaytime(record);
    }

    public void updatePlaytime(PlaytimeRecord record) {
        repository.updatePlaytime(record);
    }

    public void deletePlaytime(PlaytimeRecord record) {
        repository.deletePlaytime(record);
    }

    public LiveData<List<PlaytimeRecord>> getPlaytimesByPetId(int petId) {
        return repository.getPlaytimesByPetId(petId);
    }

    // ============ Daily Medication Methods ============
    public void insertDailyMedication(DailyMedicationRecord record) {
        repository.insertDailyMedication(record);
    }

    public void updateDailyMedication(DailyMedicationRecord record) {
        repository.updateDailyMedication(record);
    }

    public void deleteDailyMedication(DailyMedicationRecord record) {
        repository.deleteDailyMedication(record);
    }

    public LiveData<List<DailyMedicationRecord>> getDailyMedicationsByPetId(int petId) {
        return repository.getDailyMedicationsByPetId(petId);
    }

    public void resetDailyWalkingStatus(int petId) {
        repository.resetDailyWalkingStatus(petId); // Make sure to add this in Repository too
    }

    // In ViewModel
    public void resetDailyGroomingStatus(int petId) {
        repository.resetDailyGroomingStatus(petId);
    }

    public void resetDailyMedicationStatus(int petId) {
        repository.resetDailyMedicationStatus(petId);
    }

}