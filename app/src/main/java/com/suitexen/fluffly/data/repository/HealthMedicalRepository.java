package com.suitexen.fluffly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.suitexen.fluffly.data.dao.HealthMedicalDao;
import com.suitexen.fluffly.data.dao.PetDao;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.*;
import com.suitexen.fluffly.utils.reminders.NotificationHelper;
import com.suitexen.fluffly.utils.reminders.ReminderManager;
import java.util.List;

public class HealthMedicalRepository {

    private HealthMedicalDao healthMedicalDao;
    private PetDao petDao; // Need this to get Name
    private ReminderManager reminderManager;

    public HealthMedicalRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        healthMedicalDao = database.healthMedicalDao();
        petDao = database.petDao();

        NotificationHelper.createNotificationChannels(application);
        reminderManager = new ReminderManager(application);
    }

    // ============ Vaccination Methods (3 Reminders) ============
    public void insertVaccination(VaccinationRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            healthMedicalDao.insertVaccination(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setVaccinationReminder(record, petName);
        });
    }

    public void updateVaccination(VaccinationRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            healthMedicalDao.updateVaccination(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setVaccinationReminder(record, petName);
        });
    }

    public void deleteVaccination(VaccinationRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            healthMedicalDao.deleteVaccination(record);
            reminderManager.cancelVaccinationReminders(record.getId());
        });
    }

    public LiveData<List<VaccinationRecord>> getVaccinationsByPetId(int petId) {
        return healthMedicalDao.getVaccinationsByPetId(petId);
    }

    // ============ Medication Methods ============
    public void insertMedication(MedicationRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            healthMedicalDao.insertMedication(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setMedicationReminder(record, petName);
        });
    }

    public void updateMedication(MedicationRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            healthMedicalDao.updateMedication(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setMedicationReminder(record, petName);
        });
    }

    public void deleteMedication(MedicationRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            healthMedicalDao.deleteMedication(record);
            reminderManager.cancelMedicationReminder(record.getId());
        });
    }

    public LiveData<List<MedicationRecord>> getMedicationsByPetId(int petId) {
        return healthMedicalDao.getMedicationsByPetId(petId);
    }

    // ============ Vet Visit Methods (3 Reminders) ============
    public void insertVetVisit(VetVisitRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            healthMedicalDao.insertVetVisit(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setVetVisitReminder(record, petName);
        });
    }

    public void updateVetVisit(VetVisitRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            healthMedicalDao.updateVetVisit(record);
            String petName = petDao.getPetNameById(record.getPetId());
            reminderManager.setVetVisitReminder(record, petName);
        });
    }

    public void deleteVetVisit(VetVisitRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            healthMedicalDao.deleteVetVisit(record);
            reminderManager.cancelVetReminders(record.getId());
        });
    }

    public LiveData<List<VetVisitRecord>> getVetVisitsByPetId(int petId) {
        return healthMedicalDao.getVetVisitsByPetId(petId);
    }

    // ============ Other Standard Methods ============
    // (Weight, Allergy, Symptom - এগুলো আপডেট করা হয়নি কারণ রিমাইন্ডার নেই)

    public void insertWeight(WeightRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> healthMedicalDao.insertWeight(record));
    }
    public void updateWeight(WeightRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> healthMedicalDao.updateWeight(record));
    }
    public void deleteWeight(WeightRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> healthMedicalDao.deleteWeight(record));
    }
    public LiveData<List<WeightRecord>> getWeightsByPetId(int petId) {
        return healthMedicalDao.getWeightsByPetId(petId);
    }

    public void insertAllergy(AllergyRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> healthMedicalDao.insertAllergy(record));
    }
    public void updateAllergy(AllergyRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> healthMedicalDao.updateAllergy(record));
    }
    public void deleteAllergy(AllergyRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> healthMedicalDao.deleteAllergy(record));
    }
    public LiveData<List<AllergyRecord>> getAllergiesByPetId(int petId) {
        return healthMedicalDao.getAllergiesByPetId(petId);
    }

    public void insertSymptom(SymptomRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> healthMedicalDao.insertSymptom(record));
    }
    public void updateSymptom(SymptomRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> healthMedicalDao.updateSymptom(record));
    }
    public void deleteSymptom(SymptomRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> healthMedicalDao.deleteSymptom(record));
    }
    public LiveData<List<SymptomRecord>> getSymptomsByPetId(int petId) {
        return healthMedicalDao.getSymptomsByPetId(petId);
    }
}