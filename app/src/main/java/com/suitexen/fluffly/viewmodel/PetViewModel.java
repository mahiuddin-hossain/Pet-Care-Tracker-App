package com.suitexen.fluffly.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.suitexen.fluffly.data.entity.Pet;
import com.suitexen.fluffly.data.repository.PetRepository;

import java.util.List;

public class PetViewModel extends AndroidViewModel {

    private final PetRepository repository;
    private final LiveData<List<Pet>> allPets;

    // 🔹 Selected Pet ID (shared between fragments/activities)
    private final MutableLiveData<Integer> selectedPetId = new MutableLiveData<>();

    public PetViewModel(@NonNull Application application) {
        super(application);
        repository = new PetRepository(application);
        allPets = repository.getAllPets();
    }

    // -------------------- CRUD OPERATIONS --------------------

    public void insert(Pet pet) {
        repository.insert(pet);
    }

    public void update(Pet pet) {
        repository.update(pet);
    }

    public void delete(Pet pet) {
        repository.delete(pet);
    }

    // -------------------- QUERY METHODS --------------------

    public LiveData<List<Pet>> getAllPets() {
        return allPets;
    }

    public LiveData<Pet> getPetById(int petId) {
        return repository.getPetById(petId);
    }

    public LiveData<List<Pet>> getPetsByType(String petType) {
        return repository.getPetsByType(petType);
    }

    // -------------------- SELECTED PET (IMPORTANT) --------------------

    // ✅ PetsFragment থেকে কল হবে
    public void selectPet(int petId) {
        selectedPetId.setValue(petId);
    }

    // ✅ Dashboard / Calendar / Timeline fragment থেকে observe করবে
    public LiveData<Integer> getSelectedPetId() {
        return selectedPetId;
    }
}
