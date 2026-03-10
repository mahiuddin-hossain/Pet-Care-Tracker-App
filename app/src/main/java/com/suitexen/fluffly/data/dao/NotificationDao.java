package com.suitexen.fluffly.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.suitexen.fluffly.data.entity.NotificationRecord;
import java.util.List;

@Dao
public interface NotificationDao {

    @Insert
    void insert(NotificationRecord record);

    @Query("SELECT * FROM notification_records ORDER BY timestamp DESC")
    LiveData<List<NotificationRecord>> getAllNotifications();

    @Query("UPDATE notification_records SET isViewed = 1 WHERE id = :id")
    void markAsRead(int id);

    @Query("UPDATE notification_records SET isViewed = 1")
    void markAllAsRead();

    @Query("SELECT COUNT(*) FROM notification_records WHERE isViewed = 0")
    LiveData<Integer> getUnreadCount();

    @Delete
    void delete(NotificationRecord record);

    @Query("DELETE FROM notification_records")
    void clearAll();
}