package com.suitexen.fluffly.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.suitexen.fluffly.data.entity.Pet;

import java.util.List;

@Dao
public interface PetDao {

    @Insert
    long insert(Pet pet);

    @Update
    void update(Pet pet);

    @Delete
    void delete(Pet pet);

    // Get all pets ordered by creation date
    @Query("SELECT * FROM pets ORDER BY createdAt DESC")
    LiveData<List<Pet>> getAllPets();

    // Get a specific pet by ID
    @Query("SELECT * FROM pets WHERE id = :petId")
    LiveData<Pet> getPetById(int petId);

    // Get pets by specific type (Dog, Cat, etc.)
    // Matches the 'petType' field in the Entity
    @Query("SELECT * FROM pets WHERE petType = :petType")
    LiveData<List<Pet>> getPetsByType(String petType);

    // Get the currently selected pet (for main dashboard)
    @Query("SELECT * FROM pets WHERE isSelected = 1 LIMIT 1")
    LiveData<Pet> getSelectedPet();

    // Logic to manage single selection
    @Query("UPDATE pets SET isSelected = 0")
    void clearAllSelections();

    @Query("UPDATE pets SET isSelected = 1 WHERE id = :petId")
    void selectPet(int petId);

    @Query("DELETE FROM pets")
    void deleteAllPets();

    // ==============================================================
    // SYNCHRONOUS METHODS (For Background Threads / Receivers)
    // These return raw data types (String), not LiveData
    // ==============================================================

    // Returns image path string directly (useful for Notifications)
    @Query("SELECT imagePath FROM pets WHERE id = :petId")
    String getPetImagePath(int petId);

    // Returns pet name directly
    @Query("SELECT name FROM pets WHERE id = :petId")
    String getPetNameById(int petId);

    @Query("SELECT * FROM pets WHERE id = :petId LIMIT 1")
    Pet getPetByIdSync(int petId);
}