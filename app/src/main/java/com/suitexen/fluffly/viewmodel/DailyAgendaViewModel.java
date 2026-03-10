package com.suitexen.fluffly.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.suitexen.fluffly.data.dao.DailyRoutineDao;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.*;
import com.suitexen.fluffly.models.AgendaItem;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DailyAgendaViewModel extends AndroidViewModel {

    private static final String TAG = "DailyAgendaViewModel";
    private final DailyRoutineDao dailyRoutineDao;

    public DailyAgendaViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        dailyRoutineDao = database.dailyRoutineDao();
    }

    public LiveData<List<AgendaItem>> getAgendaForDate(int petId, long selectedDateTimestamp) {
        MediatorLiveData<List<AgendaItem>> agendaLiveData = new MediatorLiveData<>();

        // Get all data sources
        LiveData<List<FeedingScheduleRecord>> feeding = dailyRoutineDao.getFeedingSchedulesByPetId(petId);
        LiveData<List<WalkingExerciseRecord>> walks = dailyRoutineDao.getWalkingExercisesByPetId(petId);
        LiveData<List<DailyGroomingRecord>> grooming = dailyRoutineDao.getDailyGroomingsByPetId(petId);
        LiveData<List<DailyMedicationRecord>> medication = dailyRoutineDao.getDailyMedicationsByPetId(petId);
        LiveData<List<PlaytimeRecord>> playtime = dailyRoutineDao.getPlaytimesByPetId(petId);

        // Combine all sources with date filtering
        agendaLiveData.addSource(feeding, feedList -> {
            combineAndUpdate(agendaLiveData, feeding, walks, grooming, medication, playtime, selectedDateTimestamp);
        });

        agendaLiveData.addSource(walks, walkList -> {
            combineAndUpdate(agendaLiveData, feeding, walks, grooming, medication, playtime, selectedDateTimestamp);
        });

        agendaLiveData.addSource(grooming, groomList -> {
            combineAndUpdate(agendaLiveData, feeding, walks, grooming, medication, playtime, selectedDateTimestamp);
        });

        agendaLiveData.addSource(medication, medList -> {
            combineAndUpdate(agendaLiveData, feeding, walks, grooming, medication, playtime, selectedDateTimestamp);
        });

        agendaLiveData.addSource(playtime, playList -> {
            combineAndUpdate(agendaLiveData, feeding, walks, grooming, medication, playtime, selectedDateTimestamp);
        });

        return agendaLiveData;
    }

    private void combineAndUpdate(
            MediatorLiveData<List<AgendaItem>> result,
            LiveData<List<FeedingScheduleRecord>> feeding,
            LiveData<List<WalkingExerciseRecord>> walks,
            LiveData<List<DailyGroomingRecord>> grooming,
            LiveData<List<DailyMedicationRecord>> medication,
            LiveData<List<PlaytimeRecord>> playtime,
            long selectedDateTimestamp) {

        List<AgendaItem> agendaItems = new ArrayList<>();

        // Get current values
        List<FeedingScheduleRecord> feedList = feeding.getValue();
        List<WalkingExerciseRecord> walkList = walks.getValue();
        List<DailyGroomingRecord> groomList = grooming.getValue();
        List<DailyMedicationRecord> medList = medication.getValue();
        List<PlaytimeRecord> playList = playtime.getValue();

        // Get selected date for comparison
        Calendar selectedCal = Calendar.getInstance();
        selectedCal.setTimeInMillis(selectedDateTimestamp);

        // 1. Feeding Schedule
        if (feedList != null && !feedList.isEmpty()) {
            for (FeedingScheduleRecord r : feedList) {
                // Check if this record matches selected date
                if (isSameDay(r.getCreatedAt(), selectedDateTimestamp)) {
                    agendaItems.add(new AgendaItem(
                            r.getId(),
                            AgendaItem.TYPE_FEEDING,
                            r.getMealName() + " fed",
                            r.getTime(),
                            r.getFoodType() + " - " + r.getPortionSize(),
                            r.isFed() ? AgendaItem.STATUS_COMPLETED : AgendaItem.STATUS_PENDING,
                            "#00BFA5"
                    ));
                }
            }
        }

        // 2. Walking/Exercise
        if (walkList != null && !walkList.isEmpty()) {
            for (WalkingExerciseRecord r : walkList) {
                if (isSameDay(r.getCreatedAt(), selectedDateTimestamp)) {
                    agendaItems.add(new AgendaItem(
                            r.getId(),
                            AgendaItem.TYPE_EXERCISE,
                            r.getActivityType(),
                            r.getStartTime(),
                            r.getDuration() + " minutes",
                            r.isCompleted() ? AgendaItem.STATUS_COMPLETED : AgendaItem.STATUS_PENDING,
                            "#42A5F5"
                    ));
                }
            }
        }

        // 3. Grooming
        if (groomList != null && !groomList.isEmpty()) {
            for (DailyGroomingRecord r : groomList) {
                if (isSameDay(r.getCreatedAt(), selectedDateTimestamp)) {
                    agendaItems.add(new AgendaItem(
                            r.getId(),
                            AgendaItem.TYPE_GROOMING,
                            r.getTaskName(),
                            r.getReminder(),
                            "Frequency: " + r.getFrequency(),
                            r.isCompleted() ? AgendaItem.STATUS_COMPLETED : AgendaItem.STATUS_PENDING,
                            "#9C27B0"
                    ));
                }
            }
        }

        // 4. Medication
        if (medList != null && !medList.isEmpty()) {
            for (DailyMedicationRecord r : medList) {
                if (isSameDay(r.getCreatedAt(), selectedDateTimestamp)) {
                    String status = r.isTaken() ? AgendaItem.STATUS_COMPLETED : AgendaItem.STATUS_UPCOMING;
                    agendaItems.add(new AgendaItem(
                            r.getId(),
                            AgendaItem.TYPE_MEDICATION,
                            r.getMedicineName(),
                            r.getTime(),
                            "Daily medication dose",
                            status,
                            "#EF5350"
                    ));
                }
            }
        }

        // 5. Playtime
        if (playList != null && !playList.isEmpty()) {
            for (PlaytimeRecord r : playList) {
                if (isSameDay(r.getCreatedAt(), selectedDateTimestamp)) {
                    agendaItems.add(new AgendaItem(
                            r.getId(),
                            AgendaItem.TYPE_PLAYTIME,
                            r.getActivity(),
                            "",
                            r.getTimeSpent() + " minutes",
                            AgendaItem.STATUS_COMPLETED,
                            "#FFA726"
                    ));
                }
            }
        }

        // Sort by time
        Collections.sort(agendaItems, (a, b) -> {
            if (a.getTime() == null || a.getTime().isEmpty()) return 1;
            if (b.getTime() == null || b.getTime().isEmpty()) return -1;
            return compareTime(a.getTime(), b.getTime());
        });

        Log.d(TAG, "Combined " + agendaItems.size() + " items for selected date");
        result.setValue(agendaItems);
    }

    private boolean isSameDay(long timestamp1, long timestamp2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(timestamp1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTimeInMillis(timestamp2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private int compareTime(String time1, String time2) {
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        try {
            Date date1 = sdf.parse(time1);
            Date date2 = sdf.parse(time2);
            if (date1 != null && date2 != null) {
                return date1.compareTo(date2);
            }
        } catch (ParseException e) {
            Log.e(TAG, "Error parsing time: " + e.getMessage());
        }
        return 0;
    }

    public void toggleItemStatus(AgendaItem item) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            switch (item.getType()) {
                case AgendaItem.TYPE_FEEDING:
                    dailyRoutineDao.toggleFeedingStatus(item.getId());
                    break;
                case AgendaItem.TYPE_EXERCISE:
                    dailyRoutineDao.toggleWalkingStatus(item.getId());
                    break;
                case AgendaItem.TYPE_GROOMING:
                    dailyRoutineDao.toggleGroomingStatus(item.getId());
                    break;
                case AgendaItem.TYPE_MEDICATION:
                    dailyRoutineDao.toggleMedicationStatus(item.getId());
                    break;
            }
        });
    }
}