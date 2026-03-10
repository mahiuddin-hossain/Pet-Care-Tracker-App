package com.suitexen.fluffly.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.suitexen.fluffly.data.entity.NotificationRecord;
import com.suitexen.fluffly.data.repository.NotificationRepository;
import java.util.List;

public class NotificationViewModel extends AndroidViewModel {
    private NotificationRepository repository;

    public NotificationViewModel(@NonNull Application application) {
        super(application);
        repository = new NotificationRepository(application);
    }

    public LiveData<List<NotificationRecord>> getAllNotifications() {
        return repository.getAllNotifications();
    }

    public void markAsRead(int id) {
        repository.markAsRead(id);
    }

    public void markAllAsRead() {
        repository.markAllAsRead();
    }

    public void clearAll() {
        repository.clearAll();
    }
}