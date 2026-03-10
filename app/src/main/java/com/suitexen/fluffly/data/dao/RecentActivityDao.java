package com.suitexen.fluffly.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.suitexen.fluffly.data.entity.Activity;

import java.util.List;

@Dao
public interface RecentActivityDao {

    @Insert
    long insert(Activity activity);

    @Update
    void update(Activity activity);

    @Delete
    void delete(Activity activity);

    @Query("SELECT * FROM activities WHERE petId = :petId ORDER BY timestamp DESC")
    LiveData<List<Activity>> getActivitiesByPetId(int petId);

    @Query("SELECT * FROM activities WHERE petId = :petId ORDER BY timestamp DESC LIMIT :limit")
    LiveData<List<Activity>> getRecentActivitiesByPetId(int petId, int limit);

    @Query("DELETE FROM activities WHERE petId = :petId")
    void deleteActivitiesByPetId(int petId);
}