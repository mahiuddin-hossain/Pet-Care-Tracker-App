package com.suitexen.fluffly.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.suitexen.fluffly.data.entity.VaccinationRecord;
import com.suitexen.fluffly.data.entity.MedicationRecord;
import com.suitexen.fluffly.data.entity.WeightRecord;
import com.suitexen.fluffly.data.entity.VetVisitRecord;
import com.suitexen.fluffly.data.entity.AllergyRecord;
import com.suitexen.fluffly.data.entity.SymptomRecord;

import java.util.List;

@Dao
public interface HealthMedicalDao {

    // ============ Vaccination Records ============
    @Insert
    long insertVaccination(VaccinationRecord record);

    @Update
    void updateVaccination(VaccinationRecord record);

    @Delete
    void deleteVaccination(VaccinationRecord record);

    @Query("SELECT * FROM vaccination_records WHERE petId = :petId ORDER BY dateAdministered DESC")
    LiveData<List<VaccinationRecord>> getVaccinationsByPetId(int petId);

    // ============ Medication Records ============
    @Insert
    long insertMedication(MedicationRecord record);

    @Update
    void updateMedication(MedicationRecord record);

    @Delete
    void deleteMedication(MedicationRecord record);

    @Query("SELECT * FROM medication_records WHERE petId = :petId ORDER BY startDate DESC")
    LiveData<List<MedicationRecord>> getMedicationsByPetId(int petId);

    // ============ Weight Records ============
    @Insert
    long insertWeight(WeightRecord record);

    @Update
    void updateWeight(WeightRecord record);

    @Delete
    void deleteWeight(WeightRecord record);

    @Query("SELECT * FROM weight_records WHERE petId = :petId ORDER BY date DESC")
    LiveData<List<WeightRecord>> getWeightsByPetId(int petId);

    // ============ Vet Visit Records ============
    @Insert
    long insertVetVisit(VetVisitRecord record);

    @Update
    void updateVetVisit(VetVisitRecord record);

    @Delete
    void deleteVetVisit(VetVisitRecord record);

    @Query("SELECT * FROM vet_visit_records WHERE petId = :petId ORDER BY visitDate DESC")
    LiveData<List<VetVisitRecord>> getVetVisitsByPetId(int petId);

    // ============ Allergy Records ============
    @Insert
    long insertAllergy(AllergyRecord record);

    @Update
    void updateAllergy(AllergyRecord record);

    @Delete
    void deleteAllergy(AllergyRecord record);

    @Query("SELECT * FROM allergy_records WHERE petId = :petId ORDER BY createdAt DESC")
    LiveData<List<AllergyRecord>> getAllergiesByPetId(int petId);

    // ============ Symptom Records ============
    @Insert
    long insertSymptom(SymptomRecord record);

    @Update
    void updateSymptom(SymptomRecord record);

    @Delete
    void deleteSymptom(SymptomRecord record);

    @Query("SELECT * FROM symptom_records WHERE petId = :petId ORDER BY dateTime DESC")
    LiveData<List<SymptomRecord>> getSymptomsByPetId(int petId);


    // NEW METHODS FOR REMINDERS
    // Synchronous fetch for BootReceiver
    @Query("SELECT * FROM medication_records")
    List<MedicationRecord> getAllMedicationsSync();

    @Query("SELECT * FROM vet_visit_records")
    List<VetVisitRecord> getAllVetVisitsSync();

    // In HealthMedicalDao.java
    @Query("SELECT * FROM vaccination_records")
    List<VaccinationRecord> getAllVaccinationsSync();


    @Query("SELECT * FROM vaccination_records WHERE petId = :petId ORDER BY dateAdministered DESC")
    List<VaccinationRecord> getVaccinationsByPetIdSync(int petId);

    @Query("SELECT * FROM medication_records WHERE petId = :petId ORDER BY startDate DESC")
    List<MedicationRecord> getMedicationsByPetIdSync(int petId);

    @Query("SELECT * FROM weight_records WHERE petId = :petId ORDER BY date DESC")
    List<WeightRecord> getWeightsByPetIdSync(int petId);

    @Query("SELECT * FROM vet_visit_records WHERE petId = :petId ORDER BY visitDate DESC")
    List<VetVisitRecord> getVetVisitsByPetIdSync(int petId);

    @Query("SELECT * FROM allergy_records WHERE petId = :petId ORDER BY createdAt DESC")
    List<AllergyRecord> getAllergiesByPetIdSync(int petId);

    @Query("SELECT * FROM symptom_records WHERE petId = :petId ORDER BY dateTime DESC")
    List<SymptomRecord> getSymptomsByPetIdSync(int petId);
}