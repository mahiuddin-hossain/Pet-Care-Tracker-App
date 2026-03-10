package com.suitexen.fluffly.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.suitexen.fluffly.data.entity.*;
import com.suitexen.fluffly.data.repository.HealthMedicalRepository;

import java.util.List;

public class HealthMedicalViewModel extends AndroidViewModel {

    private HealthMedicalRepository repository;

    public HealthMedicalViewModel(@NonNull Application application) {
        super(application);
        repository = new HealthMedicalRepository(application);
    }

    // ============ Vaccination Methods ============
    public void insertVaccination(VaccinationRecord record) {
        repository.insertVaccination(record);
    }

    public void updateVaccination(VaccinationRecord record) {
        repository.updateVaccination(record);
    }

    public void deleteVaccination(VaccinationRecord record) {
        repository.deleteVaccination(record);
    }

    public LiveData<List<VaccinationRecord>> getVaccinationsByPetId(int petId) {
        return repository.getVaccinationsByPetId(petId);
    }

    // ============ Medication Methods ============
    public void insertMedication(MedicationRecord record) {
        repository.insertMedication(record);
    }

    public void updateMedication(MedicationRecord record) {
        repository.updateMedication(record);
    }

    public void deleteMedication(MedicationRecord record) {
        repository.deleteMedication(record);
    }

    public LiveData<List<MedicationRecord>> getMedicationsByPetId(int petId) {
        return repository.getMedicationsByPetId(petId);
    }

    // ============ Weight Methods ============
    public void insertWeight(WeightRecord record) {
        repository.insertWeight(record);
    }

    public void updateWeight(WeightRecord record) {
        repository.updateWeight(record);
    }

    public void deleteWeight(WeightRecord record) {
        repository.deleteWeight(record);
    }

    public LiveData<List<WeightRecord>> getWeightsByPetId(int petId) {
        return repository.getWeightsByPetId(petId);
    }

    // ============ Vet Visit Methods ============
    public void insertVetVisit(VetVisitRecord record) {
        repository.insertVetVisit(record);
    }

    public void updateVetVisit(VetVisitRecord record) {
        repository.updateVetVisit(record);
    }

    public void deleteVetVisit(VetVisitRecord record) {
        repository.deleteVetVisit(record);
    }

    public LiveData<List<VetVisitRecord>> getVetVisitsByPetId(int petId) {
        return repository.getVetVisitsByPetId(petId);
    }

    // ============ Allergy Methods ============
    public void insertAllergy(AllergyRecord record) {
        repository.insertAllergy(record);
    }

    public void updateAllergy(AllergyRecord record) {
        repository.updateAllergy(record);
    }

    public void deleteAllergy(AllergyRecord record) {
        repository.deleteAllergy(record);
    }

    public LiveData<List<AllergyRecord>> getAllergiesByPetId(int petId) {
        return repository.getAllergiesByPetId(petId);
    }

    // ============ Symptom Methods ============
    public void insertSymptom(SymptomRecord record) {
        repository.insertSymptom(record);
    }

    public void updateSymptom(SymptomRecord record) {
        repository.updateSymptom(record);
    }

    public void deleteSymptom(SymptomRecord record) {
        repository.deleteSymptom(record);
    }

    public LiveData<List<SymptomRecord>> getSymptomsByPetId(int petId) {
        return repository.getSymptomsByPetId(petId);
    }
}