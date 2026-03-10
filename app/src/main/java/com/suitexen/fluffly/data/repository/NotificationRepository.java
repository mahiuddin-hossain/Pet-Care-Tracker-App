package com.suitexen.fluffly.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.suitexen.fluffly.data.dao.NotificationDao;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.NotificationRecord;
import java.util.List;

public class NotificationRepository {
    private NotificationDao notificationDao;

    public NotificationRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        notificationDao = db.notificationDao();
    }

    public LiveData<List<NotificationRecord>> getAllNotifications() {
        return notificationDao.getAllNotifications();
    }

    public void markAsRead(int id) {
        AppDatabase.databaseWriteExecutor.execute(() -> notificationDao.markAsRead(id));
    }

    public void markAllAsRead() {
        AppDatabase.databaseWriteExecutor.execute(() -> notificationDao.markAllAsRead());
    }

    public void clearAll() {
        AppDatabase.databaseWriteExecutor.execute(() -> notificationDao.clearAll());
    }
}