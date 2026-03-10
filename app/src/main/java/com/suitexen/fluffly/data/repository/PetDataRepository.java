package com.suitexen.fluffly.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.suitexen.fluffly.data.dao.*;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Consolidated repository to fetch ALL pet data for export
 */
public class PetDataRepository {

    private final PetDao petDao;
    private final HealthMedicalDao healthMedicalDao;
    private final DailyRoutineDao dailyRoutineDao;
    private final ExpenseDao expenseDao;
    private final EventDao eventDao;

    public PetDataRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        petDao = db.petDao();
        healthMedicalDao = db.healthMedicalDao();
        dailyRoutineDao = db.dailyRoutineDao();
        expenseDao = db.expenseDao();
        eventDao = db.eventDao();
    }

    /**
     * Complete Pet Data Model for Export
     */
    public static class CompletePetData {
        public Pet pet;
        public List<VaccinationRecord> vaccinations;
        public List<MedicationRecord> medications;
        public List<WeightRecord> weights;
        public List<VetVisitRecord> vetVisits;
        public List<AllergyRecord> allergies;
        public List<SymptomRecord> symptoms;
        public List<FeedingScheduleRecord> feedingSchedules;
        public List<WalkingExerciseRecord> exercises;
        public List<PottyLogRecord> pottyLogs;
        public List<DailyGroomingRecord> grooming;
        public List<PlaytimeRecord> playtimes;
        public List<DailyMedicationRecord> dailyMedications;
        public List<ExpenseRecord> expenses;
        public List<EventRecord> events;
    }

    /**
     * Fetch all pet data asynchronously
     * Returns CompletableFuture for better async handling
     */
    public CompletableFuture<CompletePetData> getAllPetData(int petId) {
        return CompletableFuture.supplyAsync(() -> {
            CompletePetData data = new CompletePetData();

            try {
                // Fetch pet basic info
                data.pet = petDao.getPetByIdSync(petId);

                // Fetch health records
                data.vaccinations = healthMedicalDao.getVaccinationsByPetIdSync(petId);
                data.medications = healthMedicalDao.getMedicationsByPetIdSync(petId);
                data.weights = healthMedicalDao.getWeightsByPetIdSync(petId);
                data.vetVisits = healthMedicalDao.getVetVisitsByPetIdSync(petId);
                data.allergies = healthMedicalDao.getAllergiesByPetIdSync(petId);
                data.symptoms = healthMedicalDao.getSymptomsByPetIdSync(petId);

                // Fetch daily routines
                data.feedingSchedules = dailyRoutineDao.getFeedingSchedulesByPetIdSync(petId);
                data.exercises = dailyRoutineDao.getWalkingExercisesByPetIdSync(petId);
                data.pottyLogs = dailyRoutineDao.getPottyLogsByPetIdSync(petId);
                data.grooming = dailyRoutineDao.getDailyGroomingsByPetIdSync(petId);
                data.playtimes = dailyRoutineDao.getPlaytimesByPetIdSync(petId);
                data.dailyMedications = dailyRoutineDao.getDailyMedicationsByPetIdSync(petId);

                // Fetch expenses
                data.expenses = expenseDao.getExpensesByPetSync(petId);

                // Fetch events
                data.events = eventDao.getEventsByPetSync(petId);

            } catch (Exception e) {
                e.printStackTrace();
            }

            return data;
        }, AppDatabase.databaseWriteExecutor);
    }

    /**
     * LiveData version (optional, for observing)
     */
    public LiveData<Pet> getPetById(int petId) {
        return petDao.getPetById(petId);
    }

    public LiveData<List<VaccinationRecord>> getVaccinations(int petId) {
        return healthMedicalDao.getVaccinationsByPetId(petId);
    }

    public LiveData<List<MedicationRecord>> getMedications(int petId) {
        return healthMedicalDao.getMedicationsByPetId(petId);
    }

    public LiveData<List<WeightRecord>> getWeights(int petId) {
        return healthMedicalDao.getWeightsByPetId(petId);
    }

    public LiveData<List<VetVisitRecord>> getVetVisits(int petId) {
        return healthMedicalDao.getVetVisitsByPetId(petId);
    }

    public LiveData<List<AllergyRecord>> getAllergies(int petId) {
        return healthMedicalDao.getAllergiesByPetId(petId);
    }

    public LiveData<List<SymptomRecord>> getSymptoms(int petId) {
        return healthMedicalDao.getSymptomsByPetId(petId);
    }

    public LiveData<List<FeedingScheduleRecord>> getFeedingSchedules(int petId) {
        return dailyRoutineDao.getFeedingSchedulesByPetId(petId);
    }

    public LiveData<List<WalkingExerciseRecord>> getExercises(int petId) {
        return dailyRoutineDao.getWalkingExercisesByPetId(petId);
    }

    public LiveData<List<PottyLogRecord>> getPottyLogs(int petId) {
        return dailyRoutineDao.getPottyLogsByPetId(petId);
    }

    public LiveData<List<DailyGroomingRecord>> getGrooming(int petId) {
        return dailyRoutineDao.getDailyGroomingsByPetId(petId);
    }

    public LiveData<List<PlaytimeRecord>> getPlaytimes(int petId) {
        return dailyRoutineDao.getPlaytimesByPetId(petId);
    }

    public LiveData<List<DailyMedicationRecord>> getDailyMedications(int petId) {
        return dailyRoutineDao.getDailyMedicationsByPetId(petId);
    }

    public LiveData<List<ExpenseRecord>> getExpenses(int petId) {
        return expenseDao.getExpensesByPet(petId);
    }

    public LiveData<List<EventRecord>> getEvents(int petId) {
        return eventDao.getAllEventsByPetId(petId);
    }
}