package com.suitexen.fluffly.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.suitexen.fluffly.data.entity.EventRecord;

import java.util.List;

@Dao
public interface EventDao {

    // ============ Event CRUD Operations ============
    @Insert
    long insertEvent(EventRecord record);

    @Update
    void updateEvent(EventRecord record);

    @Delete
    void deleteEvent(EventRecord record);

    // Get all events for a specific pet
    @Query("SELECT * FROM event_records WHERE petId = :petId ORDER BY eventDate ASC, eventTime ASC")
    LiveData<List<EventRecord>> getAllEventsByPetId(int petId);

    // Get events for a specific date
    @Query("SELECT * FROM event_records WHERE petId = :petId AND eventDate = :date ORDER BY eventTime ASC")
    LiveData<List<EventRecord>> getEventsByDate(int petId, long date);

    // Get events for a date range (for weekly/monthly view)
    @Query("SELECT * FROM event_records WHERE petId = :petId AND eventDate BETWEEN :startDate AND :endDate ORDER BY eventDate ASC, eventTime ASC")
    LiveData<List<EventRecord>> getEventsByDateRange(int petId, long startDate, long endDate);

    // Get upcoming events
    @Query("SELECT * FROM event_records WHERE petId = :petId AND eventDate >= :today AND isCompleted = 0 ORDER BY eventDate ASC, eventTime ASC LIMIT :limit")
    LiveData<List<EventRecord>> getUpcomingEvents(int petId, long today, int limit);

    // Get pending events for today
    @Query("SELECT * FROM event_records WHERE petId = :petId AND eventDate = :today AND isCompleted = 0 ORDER BY eventTime ASC")
    LiveData<List<EventRecord>> getTodayPendingEvents(int petId, long today);

    // Get completed events
    @Query("SELECT * FROM event_records WHERE petId = :petId AND isCompleted = 1 ORDER BY eventDate DESC")
    LiveData<List<EventRecord>> getCompletedEvents(int petId);

    // Count events for a specific date
    @Query("SELECT COUNT(*) FROM event_records WHERE petId = :petId AND eventDate = :date")
    LiveData<Integer> getEventCountByDate(int petId, long date);

    // Mark event as completed
    @Query("UPDATE event_records SET isCompleted = 1 WHERE id = :eventId")
    void markEventAsCompleted(int eventId);

    // Mark event as pending
    @Query("UPDATE event_records SET isCompleted = 0 WHERE id = :eventId")
    void markEventAsPending(int eventId);

    // Delete all events for a pet
    @Query("DELETE FROM event_records WHERE petId = :petId")
    void deleteAllEventsForPet(int petId);

    // Get events by type
    @Query("SELECT * FROM event_records WHERE petId = :petId AND eventType = :eventType ORDER BY eventDate ASC")
    LiveData<List<EventRecord>> getEventsByType(int petId, String eventType);

    @Query("SELECT * FROM event_records WHERE petId = :petId ORDER BY eventDate ASC")
    List<EventRecord> getEventsByPetSync(int petId);
}