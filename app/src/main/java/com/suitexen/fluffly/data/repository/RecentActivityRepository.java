package com.suitexen.fluffly.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.suitexen.fluffly.data.dao.RecentActivityDao;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.Activity;

import java.util.List;

public class RecentActivityRepository {

    private RecentActivityDao activityDao;

    public RecentActivityRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        activityDao = database.activityDao();
    }

    public LiveData<List<Activity>> getActivitiesByPetId(int petId) {
        return activityDao.getActivitiesByPetId(petId);
    }

    public LiveData<List<Activity>> getRecentActivitiesByPetId(int petId, int limit) {
        return activityDao.getRecentActivitiesByPetId(petId, limit);
    }

    public void insert(Activity activity) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            activityDao.insert(activity);
        });
    }

    public void update(Activity activity) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            activityDao.update(activity);
        });
    }

    public void delete(Activity activity) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            activityDao.delete(activity);
        });
    }
}