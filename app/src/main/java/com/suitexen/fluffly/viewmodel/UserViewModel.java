package com.suitexen.fluffly.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.suitexen.fluffly.data.entity.User;
import com.suitexen.fluffly.data.repository.UserRepository;

public class UserViewModel extends AndroidViewModel {

    private UserRepository repository;
    private LiveData<User> user;

    public UserViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository(application);
        user = repository.getUser();
    }

    public LiveData<User> getUser() {
        return user;
    }

    public void insert(User user) {
        repository.insert(user);
    }

    public void update(User user) {
        repository.update(user);
    }

    public void deleteUser() {
        repository.deleteUser();
    }
}