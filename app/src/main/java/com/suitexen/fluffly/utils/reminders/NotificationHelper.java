package com.suitexen.fluffly.utils.reminders;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

public class NotificationHelper {
    // Channel IDs changed to force update settings on user devices
    public static final String CHANNEL_ID_HIGH = "fluffly_high_priority_v2";
    public static final String CHANNEL_ID_ROUTINE = "fluffly_routine_v2";

    public static void createNotificationChannels(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);

            // Audio Attributes for forceful sound
            Uri soundUri = Settings.System.DEFAULT_NOTIFICATION_URI;
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE) // Treated like a ringtone/alert
                    .build();

            // CHANNEL 1: Medical & Urgent -> IMPORTANCE_HIGH (Heads-up Enabled)
            NotificationChannel medicalChannel = new NotificationChannel(
                    CHANNEL_ID_HIGH,
                    "Medical Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            medicalChannel.setDescription("Critical reminders for Medication and Vet Visits");
            medicalChannel.enableVibration(true);
            medicalChannel.setVibrationPattern(new long[]{0, 500, 200, 500}); // Vibration is MUST for Heads-up
            medicalChannel.setSound(soundUri, audioAttributes);
            medicalChannel.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
            medicalChannel.setShowBadge(true);

            // CHANNEL 2: Routine -> ALSO IMPORTANCE_HIGH (To force Heads-up for everything)
            NotificationChannel routineChannel = new NotificationChannel(
                    CHANNEL_ID_ROUTINE,
                    "Daily Routine",
                    NotificationManager.IMPORTANCE_HIGH
            );
            routineChannel.setDescription("Reminders for Feeding, Walking, and Grooming");
            routineChannel.enableVibration(true);
            routineChannel.setVibrationPattern(new long[]{0, 500, 200, 500});
            routineChannel.setSound(soundUri, audioAttributes);
            routineChannel.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
            routineChannel.setShowBadge(true);

            if (manager != null) {
                // Delete old channels to avoid confusion
                manager.deleteNotificationChannel("fluffly_high_priority");
                manager.deleteNotificationChannel("fluffly_routine");

                // Create new ones
                manager.createNotificationChannel(medicalChannel);
                manager.createNotificationChannel(routineChannel);
            }
        }
    }
}