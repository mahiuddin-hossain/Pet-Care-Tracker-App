package com.suitexen.fluffly.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.suitexen.fluffly.data.dao.EventDao;
import com.suitexen.fluffly.data.dao.PetDao;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.EventRecord;
import com.suitexen.fluffly.utils.reminders.NotificationHelper;
import com.suitexen.fluffly.utils.reminders.ReminderManager;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EventRepository {

    private final EventDao eventDao;
    private final PetDao petDao; // Added: To fetch Pet Name
    private final ReminderManager reminderManager; // Added: To manage alarms
    private final ExecutorService executorService;

    public EventRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        eventDao = database.eventDao();
        petDao = database.petDao();
        executorService = Executors.newSingleThreadExecutor();

        // Initialize Notification Channels & Reminder Manager
        NotificationHelper.createNotificationChannels(application);
        reminderManager = new ReminderManager(application);
    }

    // ============ Insert Event ============
    public void insertEvent(EventRecord event) {
        executorService.execute(() -> {
            // 1. Insert into DB
            eventDao.insertEvent(event);

            // 2. Set Reminder if enabled
            if (event.isHasReminder()) {
                // Fetch Pet Name
                String petName = petDao.getPetNameById(event.getPetId());
                // Set Alarm
                reminderManager.setEventReminder(event, petName);
            }
        });
    }

    // ============ Update Event ============
    public void updateEvent(EventRecord event) {
        executorService.execute(() -> {
            // 1. Update DB
            eventDao.updateEvent(event);

            // 2. Handle Reminder
            if (event.isHasReminder()) {
                String petName = petDao.getPetNameById(event.getPetId());
                reminderManager.setEventReminder(event, petName);
            } else {
                // If reminder turned off, cancel existing alarm
                reminderManager.cancelEventReminder(event.getId());
            }
        });
    }

    // ============ Delete Event ============
    public void deleteEvent(EventRecord event) {
        executorService.execute(() -> {
            // 1. Delete from DB
            eventDao.deleteEvent(event);

            // 2. Cancel Alarm
            reminderManager.cancelEventReminder(event.getId());
        });
    }

    // ============ Get All Events ============
    public LiveData<List<EventRecord>> getAllEventsByPetId(int petId) {
        return eventDao.getAllEventsByPetId(petId);
    }

    // ============ Get Events by Date ============
    public LiveData<List<EventRecord>> getEventsByDate(int petId, long date) {
        return eventDao.getEventsByDate(petId, date);
    }

    // ============ Get Events by Date Range ============
    public LiveData<List<EventRecord>> getEventsByDateRange(int petId, long startDate, long endDate) {
        return eventDao.getEventsByDateRange(petId, startDate, endDate);
    }

    // ============ Get Upcoming Events ============
    public LiveData<List<EventRecord>> getUpcomingEvents(int petId, long today, int limit) {
        return eventDao.getUpcomingEvents(petId, today, limit);
    }

    // ============ Get Today's Pending Events ============
    public LiveData<List<EventRecord>> getTodayPendingEvents(int petId, long today) {
        return eventDao.getTodayPendingEvents(petId, today);
    }

    // ============ Get Completed Events ============
    public LiveData<List<EventRecord>> getCompletedEvents(int petId) {
        return eventDao.getCompletedEvents(petId);
    }

    // ============ Get Event Count by Date ============
    public LiveData<Integer> getEventCountByDate(int petId, long date) {
        return eventDao.getEventCountByDate(petId, date);
    }

    // ============ Mark Event as Completed ============
    public void markEventAsCompleted(int eventId) {
        executorService.execute(() -> eventDao.markEventAsCompleted(eventId));
    }

    // ============ Mark Event as Pending ============
    public void markEventAsPending(int eventId) {
        executorService.execute(() -> eventDao.markEventAsPending(eventId));
    }

    // ============ Delete All Events for Pet ============
    public void deleteAllEventsForPet(int petId) {
        executorService.execute(() -> {
            // Note: If you want to cancel all alarms for this pet,
            // you would need to fetch all events first, then loop cancel.
            // For now, just deleting from DB.
            eventDao.deleteAllEventsForPet(petId);
        });
    }

    // ============ Get Events by Type ============
    public LiveData<List<EventRecord>> getEventsByType(int petId, String eventType) {
        return eventDao.getEventsByType(petId, eventType);
    }
}