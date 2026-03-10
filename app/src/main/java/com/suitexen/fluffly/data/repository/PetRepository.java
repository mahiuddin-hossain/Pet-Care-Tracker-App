package com.suitexen.fluffly.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.suitexen.fluffly.data.dao.PetDao;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.Pet;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PetRepository {

    private PetDao petDao;
    private LiveData<List<Pet>> allPets;
    private ExecutorService executorService;

    public PetRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        petDao = database.petDao();
        allPets = petDao.getAllPets();
        executorService = Executors.newSingleThreadExecutor();
    }

    // Insert
    public void insert(Pet pet) {
        executorService.execute(() -> petDao.insert(pet));
    }

    // Update
    public void update(Pet pet) {
        executorService.execute(() -> petDao.update(pet));
    }

    // Delete
    public void delete(Pet pet) {
        executorService.execute(() -> petDao.delete(pet));
    }

    // Get all pets
    public LiveData<List<Pet>> getAllPets() {
        return allPets;
    }

    // Get pet by ID
    public LiveData<Pet> getPetById(int petId) {
        return petDao.getPetById(petId);
    }

    // Get pets by type
    public LiveData<List<Pet>> getPetsByType(String petType) {
        return petDao.getPetsByType(petType);
    }
}