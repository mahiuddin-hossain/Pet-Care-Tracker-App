package com.suitexen.fluffly.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class PermissionManager {

    // Permission request codes
    public static final int PERMISSION_REQUEST_CODE = 1001;

    // Get required permissions based on Android version
    public static String[] getRequiredPermissions() {
        List<String> permissions = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
            permissions.add(Manifest.permission.READ_MEDIA_IMAGES);
            permissions.add(Manifest.permission.POST_NOTIFICATIONS);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) { // Android 10-12
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            permissions.add(Manifest.permission.POST_NOTIFICATIONS);
        } else { // Android 7-9
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }

        // Camera permission for all versions
        permissions.add(Manifest.permission.CAMERA);

        // Additional permissions for pet care app
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // Android 12+
            permissions.add(Manifest.permission.SCHEDULE_EXACT_ALARM);
        }

        return permissions.toArray(new String[0]);
    }

    // Check if all permissions are granted
    public static boolean areAllPermissionsGranted(Context context) {
        String[] permissions = getRequiredPermissions();
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(context, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    // Get list of denied permissions
    public static List<String> getDeniedPermissions(Context context) {
        List<String> deniedPermissions = new ArrayList<>();
        String[] permissions = getRequiredPermissions();

        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(context, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                deniedPermissions.add(permission);
            }
        }
        return deniedPermissions;
    }

    // Request all required permissions
    public static void requestPermissions(Activity activity) {
        List<String> deniedPermissions = getDeniedPermissions(activity);

        if (!deniedPermissions.isEmpty()) {
            ActivityCompat.requestPermissions(
                    activity,
                    deniedPermissions.toArray(new String[0]),
                    PERMISSION_REQUEST_CODE
            );
        }
    }

    // Check if user denied permission permanently
    public static boolean shouldShowRationale(Activity activity, String permission) {
        return ActivityCompat.shouldShowRequestPermissionRationale(activity, permission);
    }

    // Get permission name for display
    public static String getPermissionName(String permission) {
        switch (permission) {
            case Manifest.permission.CAMERA:
                return "Camera";
            case Manifest.permission.READ_EXTERNAL_STORAGE:
            case Manifest.permission.WRITE_EXTERNAL_STORAGE:
                return "Storage";
            case Manifest.permission.READ_MEDIA_IMAGES:
                return "Photos and Media";
            case Manifest.permission.POST_NOTIFICATIONS:
                return "Notifications";
            case Manifest.permission.SCHEDULE_EXACT_ALARM:
                return "Reminders";
            default:
                return "Unknown";
        }
    }
}