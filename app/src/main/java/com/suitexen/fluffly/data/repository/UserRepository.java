package com.suitexen.fluffly.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.suitexen.fluffly.data.dao.UserDao;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.User;

public class UserRepository {

    private UserDao userDao;
    private LiveData<User> user;

    public UserRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        userDao = database.userDao();
        user = userDao.getUser();
    }

    public LiveData<User> getUser() {
        return user;
    }

    public void insert(User user) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.insert(user);
        });
    }

    public void update(User user) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.update(user);
        });
    }

    public void deleteUser() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.deleteUser();
        });
    }
}