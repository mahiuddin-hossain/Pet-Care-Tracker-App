package com.suitexen.fluffly.utils.reminders;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.*;

import java.util.List;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {

            Log.d("BootReceiver", "Device restarted, rescheduling alarms...");

            NotificationHelper.createNotificationChannels(context);
            ReminderManager reminderManager = new ReminderManager(context);
            AppDatabase db = AppDatabase.getInstance(context);

            AppDatabase.databaseWriteExecutor.execute(() -> {

                // 1. Reschedule Medications
                List<MedicationRecord> meds = db.healthMedicalDao().getAllMedicationsSync();
                for (MedicationRecord med : meds) {
                    // পেটের নাম ডাটাবেস থেকে আনা হচ্ছে
                    String petName = db.petDao().getPetNameById(med.getPetId());
                    // আপডেটেড মেথড কল করা হচ্ছে (Record + Name)
                    reminderManager.setMedicationReminder(med, petName);
                }

                // 2. Reschedule Feeding Schedules
                List<FeedingScheduleRecord> meals = db.dailyRoutineDao().getAllFeedingsSync();
                for (FeedingScheduleRecord meal : meals) {
                    String petName = db.petDao().getPetNameById(meal.getPetId());
                    reminderManager.setFeedingReminder(meal, petName);
                }

                // 3. Reschedule Vet Visits (Morning 5, 8, 11 AM)
                List<VetVisitRecord> visits = db.healthMedicalDao().getAllVetVisitsSync();
                for (VetVisitRecord visit : visits) {
                    String petName = db.petDao().getPetNameById(visit.getPetId());
                    reminderManager.setVetVisitReminder(visit, petName);
                }

                // 4. Reschedule Vaccinations (Morning 5, 8, 11 AM)
                // আপনার HealthMedicalDao তে যদি getAllVaccinationsSync() না থাকে তবে এটি যোগ করে নিন,
                // অথবা নিচের অংশটুকু কমেন্ট আউট করে রাখুন যদি ভ্যাকসিনেশনের Sync মেথড না থাকে।
                /*
                List<VaccinationRecord> vaccines = db.healthMedicalDao().getAllVaccinationsSync();
                for (VaccinationRecord vax : vaccines) {
                    String petName = db.petDao().getPetNameById(vax.getPetId());
                    reminderManager.setVaccinationReminder(vax, petName);
                }
                */
            });
        }
    }
}