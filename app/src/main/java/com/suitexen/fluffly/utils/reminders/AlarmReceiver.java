package com.suitexen.fluffly.utils.reminders;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.PowerManager;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.suitexen.fluffly.MainActivity;
import com.suitexen.fluffly.R;
import com.suitexen.fluffly.data.database.AppDatabase;
import com.suitexen.fluffly.data.entity.NotificationRecord;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AlarmReceiver extends BroadcastReceiver {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    public void onReceive(Context context, Intent intent) {

        // --- এই অংশটুকু সবার উপরে যোগ করুন ---
        SharedPreferences sharedPreferences = context.getSharedPreferences("FlufflySettings", Context.MODE_PRIVATE);
        boolean isNotificationOn = sharedPreferences.getBoolean("ALL_NOTIFICATIONS", true);

        // যদি নোটিফিকেশন অফ থাকে, তাহলে এখানেই কাজ শেষ (return করে দিন)
        if (!isNotificationOn) {
            return;
        }


        // 1. Acquire WakeLock (Keep CPU awake)
        PowerManager powerManager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wakeLock = powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "Fluffly::AlarmWakeLock"
        );
        wakeLock.acquire(10 * 60 * 1000L); // 10 mins

        // 2. Go Async
        final PendingResult result = goAsync();

        executor.execute(() -> {
            try {
                handleNotification(context, intent);
            } finally {
                if (wakeLock.isHeld()) wakeLock.release();
                result.finish();
            }
        });
    }

    private void handleNotification(Context context, Intent intent) {
        String title = intent.getStringExtra("TITLE");
        String message = intent.getStringExtra("MESSAGE");
        String type = intent.getStringExtra("TYPE");
        int id = intent.getIntExtra("ID", -1);
        int petId = intent.getIntExtra("PET_ID", -1);

        AppDatabase db = AppDatabase.getInstance(context);

        // --- Database Logic (Save History) ---
        String petName = "My Pet";
        Bitmap largeIcon = null;

        if (petId != -1) {
            String fetchedName = db.petDao().getPetNameById(petId);
            if (fetchedName != null) petName = fetchedName;

            String imagePath = db.petDao().getPetImagePath(petId);
            if (imagePath != null && !imagePath.isEmpty()) {
                Bitmap rawBitmap = ImageHelper.getBitmapFromPath(context, imagePath);
                if (rawBitmap != null) {
                    largeIcon = ImageHelper.getCircularBitmap(rawBitmap);
                }
            }
        }

        NotificationRecord record = new NotificationRecord(
                petId, petName, title, message, type, System.currentTimeMillis()
        );
        db.notificationDao().insert(record);

        // --- Notification Display Logic ---
        if (largeIcon == null) {
            if ("MEDICATION".equals(type)) largeIcon = BitmapFactory.decodeResource(context.getResources(), R.drawable.ic_medicine_colorful);
            else if ("FEEDING".equals(type)) largeIcon = BitmapFactory.decodeResource(context.getResources(), R.drawable.ic_food_bowl_colorful);
            else if ("VET".equals(type)) largeIcon = BitmapFactory.decodeResource(context.getResources(), R.drawable.ic_vet_colorful);
            else if ("EVENT".equals(type)) largeIcon = BitmapFactory.decodeResource(context.getResources(), R.drawable.ic_pets); // Or use specific ic_event_colorful if you have it
            else largeIcon = BitmapFactory.decodeResource(context.getResources(), R.drawable.ic_pet_avatar_default);
        }

        Intent activityIntent = new Intent(context, MainActivity.class);
        activityIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context, 0, activityIntent, PendingIntent.FLAG_IMMUTABLE);

        Intent actionIntent = new Intent(context, ActionReceiver.class);
        actionIntent.putExtra("TYPE", type);
        actionIntent.putExtra("ID", id);
        actionIntent.setAction("ACTION_DONE");
        PendingIntent actionPendingIntent = PendingIntent.getBroadcast(
                context, id, actionIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Use NEW Channel IDs
        String channelId = NotificationHelper.CHANNEL_ID_ROUTINE;
        int color = ContextCompat.getColor(context, R.color.primary_teal);

        if ("MEDICATION".equals(type) || "VET".equals(type) || "VACCINATION".equals(type)) {
            channelId = NotificationHelper.CHANNEL_ID_HIGH;
            if ("MEDICATION".equals(type)) color = Color.parseColor("#E53935");
            else color = Color.parseColor("#1E88E5");
        } else if ("FEEDING".equals(type)) {
            color = Color.parseColor("#FF6F00");
        } else if ("EVENT".equals(type)) {
            channelId = NotificationHelper.CHANNEL_ID_HIGH;
            color = Color.parseColor("#673AB7"); // Purple for Events
        }

        // --- BUILDER FOR HEADS-UP NOTIFICATION ---
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_pets)
                .setColor(color)
                .setContentTitle(title)
                .setContentText(message)
                .setLargeIcon(largeIcon)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))

                // CRITICAL SETTINGS FOR POP-UP
                .setPriority(NotificationCompat.PRIORITY_MAX) // For Pre-Oreo & Heads-up signal
                .setCategory(NotificationCompat.CATEGORY_ALARM) // Ensures it breaks through DND if allowed
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC) // Show on lock screen
                .setDefaults(NotificationCompat.DEFAULT_ALL) // Sound + Vibrate + Light
                .setVibrate(new long[]{0, 500, 200, 500}) // Explicit vibration pattern

                .setContentIntent(contentIntent)
                .setAutoCancel(true);

        if ("FEEDING".equals(type)) {
            builder.addAction(R.drawable.ic_check, "Mark as Fed", actionPendingIntent);
        } else if ("MEDICATION".equals(type)) {
            builder.addAction(R.drawable.ic_check, "Take Medicine", actionPendingIntent);
        }

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify(id, builder.build());
        }
    }
}