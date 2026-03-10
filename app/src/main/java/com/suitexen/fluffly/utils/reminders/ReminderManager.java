package com.suitexen.fluffly.utils.reminders;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.suitexen.fluffly.data.entity.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ReminderManager {

    private final Context context;
    private final AlarmManager alarmManager;

    // Unique ID bases
    // We use larger gaps to handle multiple alarms for same event (e.g. 5am, 8am, 11am)
    private static final int TYPE_MEDICATION = 100000;
    private static final int TYPE_FEEDING = 300000;
    private static final int TYPE_VACCINATION = 400000;
    private static final int TYPE_VET = 500000;
    private static final int TYPE_GROOMING = 600000;
    private static final int TYPE_WALK = 700000;
    private static final int TYPE_PLAY = 800000;

    // NEW: Type for Custom Events
    private static final int TYPE_EVENT = 900000;

    public ReminderManager(Context context) {
        this.context = context;
        this.alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    }

    // =========================================================================
    // CORE ALARM SETTER (HANDLES DOZE MODE)
    // =========================================================================
    private void setAlarm(long timeInMillis, int requestCode, String title, String message, String type, int recordId, int petId) {
        if (timeInMillis < System.currentTimeMillis()) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                // Ideally, prompt user in UI to allow permission
                return;
            }
        }

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("TITLE", title);
        intent.putExtra("MESSAGE", message);
        intent.putExtra("TYPE", type);
        intent.putExtra("ID", recordId);
        intent.putExtra("PET_ID", petId);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // DOZE MODE HANDLING (CRITICAL)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent);
        }

        Log.d("ReminderManager", "Alarm set for: " + new Date(timeInMillis).toString());
    }

    private void cancelAlarm(int requestCode) {
        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }

    // =========================================================================
    // MULTIPLE REMINDER LOGIC (Vaccination & Vet Visit) - 5 AM, 8 AM, 11 AM
    // =========================================================================

    public void setVaccinationReminder(VaccinationRecord record, String petName) {
        String title = "🛡️ " + petName + "'s Vaccination Day!";
        String message = "⚠️ Don't forget!\n\n" +
                "• Vaccine: " + record.getVaccineName() + "\n" +
                "• Clinic: " + record.getVetClinicName() + "\n" +
                "It's crucial for " + petName + "'s health.";

        setMultipleAlarms(record.getNextDueDate(), TYPE_VACCINATION, record.getId(), title, message, "VACCINATION", record.getPetId());
    }

    public void setVetVisitReminder(VetVisitRecord record, String petName) {
        String title = "🩺 " + petName + "'s Vet Appointment";
        String message = "📅 Appointment Details:\n\n" +
                "• Doctor: " + record.getVetName() + "\n" +
                "• Reason: " + record.getReasonForVisit() + "\n" +
                "• Diagnosis (Prev): " + (record.getDiagnosis() != null ? record.getDiagnosis() : "N/A") + "\n" +
                "Please get " + petName + " ready on time!";

        setMultipleAlarms(record.getVisitDate(), TYPE_VET, record.getId(), title, message, "VET", record.getPetId());
    }

    // Helper to set 5 AM, 8 AM, 11 AM
    private void setMultipleAlarms(long dateTimestamp, int baseType, int recordId, String title, String msg, String typeStr, int petId) {
        int baseReqCode = baseType + (recordId * 10);

        // 5:00 AM
        setAlarm(getTimeOnDate(dateTimestamp, 5), baseReqCode + 1, title, msg, typeStr, recordId, petId);
        // 8:00 AM
        setAlarm(getTimeOnDate(dateTimestamp, 8), baseReqCode + 2, title, msg, typeStr, recordId, petId);
        // 11:00 AM
        setAlarm(getTimeOnDate(dateTimestamp, 11), baseReqCode + 3, title, msg, typeStr, recordId, petId);
    }

    public void cancelVaccinationReminders(int id) {
        int base = TYPE_VACCINATION + (id * 10);
        cancelAlarm(base + 1);
        cancelAlarm(base + 2);
        cancelAlarm(base + 3);
    }

    public void cancelVetReminders(int id) {
        int base = TYPE_VET + (id * 10);
        cancelAlarm(base + 1);
        cancelAlarm(base + 2);
        cancelAlarm(base + 3);
    }

    // =========================================================================
    // SINGLE REMINDER LOGIC (Routine Tasks)
    // =========================================================================

    public void setMedicationReminder(MedicationRecord record, String petName) {
        String title = "💊 Time for " + petName + "'s Meds";
        String message = "Prescription Details:\n" +
                "• Medicine: " + record.getMedicineName() + "\n" +
                "• Dosage: " + record.getDosage() + "\n" +
                "• Instruction: " + record.getInstruction() + "\n" +
                "Keep " + petName + " healthy!";

        int reqCode = TYPE_MEDICATION + record.getId();
        setAlarm(record.getReminderTime(), reqCode, title, message, "MEDICATION", record.getId(), record.getPetId());
    }

    public void setFeedingReminder(FeedingScheduleRecord record, String petName) {
        String title = "🥣 Yummy Time for " + petName + "!";
        String message = "Menu for " + record.getMealName() + ":\n" +
                "• Food: " + record.getFoodType() + "\n" +
                "• Portion: " + record.getPortionSize() + "\n" +
                petName + " is waiting for you! 🐾";

        int reqCode = TYPE_FEEDING + record.getId();
        long time = parseTimeForTodayOrTomorrow(record.getTime());
        setAlarm(time, reqCode, title, message, "FEEDING", record.getId(), record.getPetId());
    }

    public void setWalkingReminder(WalkingExerciseRecord record, String petName) {
        String title = "🦮 Let's Walk " + petName + "!";
        String message = "Activity Time:\n" +
                "• Type: " + record.getActivityType() + "\n" +
                "• Goal: " + record.getDuration() + " minutes\n" +
                "Fresh air is good for both of you!";

        int reqCode = TYPE_WALK + record.getId();
        long time = parseTimeForTodayOrTomorrow(record.getStartTime());
        setAlarm(time, reqCode, title, message, "WALK", record.getId(), record.getPetId());
    }

    public void setGroomingReminder(DailyGroomingRecord record, String petName) {
        String title = "✂️ Grooming Time for " + petName;
        String message = "Task: " + record.getTaskName() + "\n" +
                "Frequency: " + record.getFrequency() + "\n" +
                "Let's ensure " + petName + " looks fabulous! ✨";

        int reqCode = TYPE_GROOMING + record.getId();
        long time = parseTimeForTodayOrTomorrow(record.getReminder());
        setAlarm(time, reqCode, title, message, "GROOMING", record.getId(), record.getPetId());
    }

    // =========================================================================
    // CUSTOM EVENT REMINDERS (CALENDAR)
    // =========================================================================

    public void setEventReminder(EventRecord record, String petName) {
        String emoji = "📅";
        if("Health".equals(record.getEventType())) emoji = "🏥";
        else if("Expense".equals(record.getEventType())) emoji = "💰";

        String title = emoji + " " + record.getEventTitle();
        String message = "Reminder for " + petName + ":\n" +
                (record.getEventDescription() != null ? record.getEventDescription() : "") + "\n" +
                "⏰ Time: " + record.getEventTime();

        // Calculate Trigger Time
        long triggerTime = parseDateTime(record.getEventDate(), record.getEventTime());

        int reqCode = TYPE_EVENT + record.getId();
        setAlarm(triggerTime, reqCode, title, message, "EVENT", record.getId(), record.getPetId());
    }

    public void cancelEventReminder(int id) {
        cancelAlarm(TYPE_EVENT + id);
    }

    // --- Cancel Helpers ---
    public void cancelMedicationReminder(int id) { cancelAlarm(TYPE_MEDICATION + id); }
    public void cancelFeedingReminder(int id) { cancelAlarm(TYPE_FEEDING + id); }
    public void cancelWalkingReminder(int id) { cancelAlarm(TYPE_WALK + id); }
    public void cancelGroomingReminder(int id) { cancelAlarm(TYPE_GROOMING + id); }

    // --- Time Utilities ---
    private long getTimeOnDate(long dateTimestamp, int hour) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dateTimestamp);
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        return c.getTimeInMillis();
    }

    private long parseTimeForTodayOrTomorrow(String timeString) {
        if(timeString == null || timeString.isEmpty()) return System.currentTimeMillis() - 1000;
        Calendar now = Calendar.getInstance();
        Calendar target = Calendar.getInstance();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
            Date d = sdf.parse(timeString);
            if (d != null) {
                Calendar t = Calendar.getInstance();
                t.setTime(d);
                target.set(Calendar.HOUR_OF_DAY, t.get(Calendar.HOUR_OF_DAY));
                target.set(Calendar.MINUTE, t.get(Calendar.MINUTE));
                target.set(Calendar.SECOND, 0);
            }
        } catch (Exception e) { e.printStackTrace(); }

        if (target.before(now)) {
            target.add(Calendar.DAY_OF_YEAR, 1);
        }
        return target.getTimeInMillis();
    }

    // Helper to combine Date + Time for Events
    private long parseDateTime(long dateTimestamp, String timeString) {
        Calendar dateCal = Calendar.getInstance();
        dateCal.setTimeInMillis(dateTimestamp);

        Calendar timeCal = Calendar.getInstance();
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            Date t = sdf.parse(timeString);
            if (t != null) {
                timeCal.setTime(t);
            }
        } catch (Exception e) { e.printStackTrace(); }

        dateCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
        dateCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
        dateCal.set(Calendar.SECOND, 0);
        return dateCal.getTimeInMillis();
    }
}