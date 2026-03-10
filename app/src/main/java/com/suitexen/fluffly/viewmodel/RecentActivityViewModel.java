package com.suitexen.fluffly.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.suitexen.fluffly.data.entity.Activity;
import com.suitexen.fluffly.data.repository.RecentActivityRepository;

import java.util.List;

public class RecentActivityViewModel extends AndroidViewModel {

    private RecentActivityRepository repository;

    public RecentActivityViewModel(@NonNull Application application) {
        super(application);
        repository = new RecentActivityRepository(application);
    }

    public LiveData<List<Activity>> getActivitiesByPetId(int petId) {
        return repository.getActivitiesByPetId(petId);
    }

    public LiveData<List<Activity>> getRecentActivitiesByPetId(int petId, int limit) {
        return repository.getRecentActivitiesByPetId(petId, limit);
    }

    public void insert(Activity activity) {
        repository.insert(activity);
    }

    public void update(Activity activity) {
        repository.update(activity);
    }

    public void delete(Activity activity) {
        repository.delete(activity);
    }
}