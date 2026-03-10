package com.suitexen.fluffly.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.suitexen.fluffly.data.dao.DailyRoutineDao;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.DailyGroomingRecord;
import com.suitexen.fluffly.data.entity.DailyMedicationRecord;
import com.suitexen.fluffly.data.entity.EventRecord;
import com.suitexen.fluffly.data.entity.FeedingScheduleRecord;
import com.suitexen.fluffly.data.entity.PlaytimeRecord;
import com.suitexen.fluffly.data.entity.WalkingExerciseRecord;
import com.suitexen.fluffly.data.repository.EventRepository;
import com.suitexen.fluffly.models.EventItem;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class EventViewModel extends AndroidViewModel {

    // DAOs and Repositories
    private final DailyRoutineDao dailyRoutineDao;
    private final EventRepository eventRepository;

    // LiveData
    private final MediatorLiveData<List<EventItem>> allDailyEventsLiveData = new MediatorLiveData<>();

    public EventViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);

        // Initialize DAOs and Repositories
        dailyRoutineDao = database.dailyRoutineDao();
        eventRepository = new EventRepository(application);
    }

    // =================================================================
    // SECTION 1: Calendar Events (EventRecord) - For AddEventFragment
    // =================================================================

    // Insert a new event
    public void insertEvent(EventRecord event) {
        eventRepository.insertEvent(event);
    }

    // Update an existing event
    public void updateEvent(EventRecord event) {
        eventRepository.updateEvent(event);
    }

    // Delete an event
    public void deleteEvent(EventRecord event) {
        eventRepository.deleteEvent(event);
    }

    // Get all events for a specific pet (RecyclerView data)
    public LiveData<List<EventRecord>> getEventsForPet(int petId) {
        return eventRepository.getAllEventsByPetId(petId);
    }

    // Get events for a specific date (Optional: for filtering)
    public LiveData<List<EventRecord>> getEventsByDate(int petId, long date) {
        return eventRepository.getEventsByDate(petId, date);
    }

    // =================================================================
    // SECTION 2: Daily Routine Logic (Existing Logic)
    // =================================================================

    public LiveData<List<EventItem>> getAllDailyEvents(int petId) {
        LiveData<List<FeedingScheduleRecord>> feeding = dailyRoutineDao.getFeedingSchedulesByPetId(petId);
        LiveData<List<WalkingExerciseRecord>> walks = dailyRoutineDao.getWalkingExercisesByPetId(petId);
        LiveData<List<DailyGroomingRecord>> grooming = dailyRoutineDao.getDailyGroomingsByPetId(petId);
        LiveData<List<DailyMedicationRecord>> medication = dailyRoutineDao.getDailyMedicationsByPetId(petId);
        LiveData<List<PlaytimeRecord>> playtime = dailyRoutineDao.getPlaytimesByPetId(petId);

        // Remove previous sources to avoid duplication if called multiple times
        allDailyEventsLiveData.removeSource(feeding);
        allDailyEventsLiveData.removeSource(walks);
        allDailyEventsLiveData.removeSource(grooming);
        allDailyEventsLiveData.removeSource(medication);
        allDailyEventsLiveData.removeSource(playtime);

        allDailyEventsLiveData.addSource(feeding, records -> combineAllEvents(petId));
        allDailyEventsLiveData.addSource(walks, records -> combineAllEvents(petId));
        allDailyEventsLiveData.addSource(grooming, records -> combineAllEvents(petId));
        allDailyEventsLiveData.addSource(medication, records -> combineAllEvents(petId));
        allDailyEventsLiveData.addSource(playtime, records -> combineAllEvents(petId));

        return allDailyEventsLiveData;
    }

    private void combineAllEvents(int petId) {
        List<EventItem> allEvents = new ArrayList<>();

        List<FeedingScheduleRecord> feedList = dailyRoutineDao.getFeedingSchedulesByPetId(petId).getValue();
        List<WalkingExerciseRecord> walkList = dailyRoutineDao.getWalkingExercisesByPetId(petId).getValue();
        List<DailyGroomingRecord> groomList = dailyRoutineDao.getDailyGroomingsByPetId(petId).getValue();
        List<DailyMedicationRecord> medList = dailyRoutineDao.getDailyMedicationsByPetId(petId).getValue();
        List<PlaytimeRecord> playList = dailyRoutineDao.getPlaytimesByPetId(petId).getValue();

        // 1. Feeding
        if (feedList != null) {
            for (FeedingScheduleRecord r : feedList) {
                allEvents.add(new EventItem(
                        r.getId(),
                        "Feeding: " + r.getMealName(),
                        r.getFoodType() + " - " + r.getPortionSize(),
                        "Routine", // Type mapped to Routine for color
                        new Date(r.getCreatedAt()), // Using creation date or specific date logic
                        r.isFed()
                ));
            }
        }

        // 2. Walking
        if (walkList != null) {
            for (WalkingExerciseRecord r : walkList) {
                allEvents.add(new EventItem(
                        r.getId(),
                        "Exercise: " + r.getActivityType(),
                        r.getDuration() + " min",
                        "Routine",
                        new Date(r.getCreatedAt()),
                        r.isCompleted()
                ));
            }
        }

        // 3. Grooming
        if (groomList != null) {
            for (DailyGroomingRecord r : groomList) {
                allEvents.add(new EventItem(
                        r.getId(),
                        "Grooming: " + r.getTaskName(),
                        "Freq: " + r.getFrequency(),
                        "Routine",
                        new Date(r.getCreatedAt()),
                        r.isCompleted()
                ));
            }
        }

        // 4. Medication
        if (medList != null) {
            for (DailyMedicationRecord r : medList) {
                allEvents.add(new EventItem(
                        r.getId(),
                        "Meds: " + r.getMedicineName(),
                        "Time: " + r.getTime(),
                        "Medication",
                        new Date(r.getCreatedAt()),
                        r.isTaken()
                ));
            }
        }

        // 5. Playtime
        if (playList != null) {
            for (PlaytimeRecord r : playList) {
                allEvents.add(new EventItem(
                        r.getId(),
                        "Play: " + r.getActivity(),
                        r.getTimeSpent() + " min",
                        "Routine",
                        new Date(r.getCreatedAt()),
                        false // Playtime usually has no completion status
                ));
            }
        }

        allDailyEventsLiveData.setValue(allEvents);
    }

    public void resetDailyStatus(int petId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dailyRoutineDao.resetDailyFeedingStatus(petId);
            dailyRoutineDao.resetDailyWalkingStatus(petId);
            dailyRoutineDao.resetDailyGroomingStatus(petId);
            dailyRoutineDao.resetDailyMedicationStatus(petId);
        });
    }
}