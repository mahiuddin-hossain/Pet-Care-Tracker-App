package com.suitexen.fluffly.utils.reminders;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import androidx.core.app.NotificationManagerCompat;
import com.suitexen.fluffly.data.database.AppDatabase;

public class ActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if ("ACTION_DONE".equals(intent.getAction())) {
            int id = intent.getIntExtra("ID", -1);
            String type = intent.getStringExtra("TYPE");

            if (id != -1) {
                AppDatabase db = AppDatabase.getInstance(context);
                AppDatabase.databaseWriteExecutor.execute(() -> {
                    if ("FEEDING".equals(type)) {
                        db.dailyRoutineDao().setFeedingFed(id, true);
                    } else if ("MEDICATION".equals(type)) {
                        db.dailyRoutineDao().setMedicationTaken(id, true);
                    }
                });

                NotificationManagerCompat.from(context).cancel(id);
                // Use a handler to show toast from background thread if needed,
                // but BroadcastReceiver runs on main thread so this Toast is fine:
                Toast.makeText(context, "Marked as Done!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}