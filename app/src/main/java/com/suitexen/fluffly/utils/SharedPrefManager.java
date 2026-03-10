package com.suitexen.fluffly.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {

    private static final String PREF_NAME = "FlufflyPrefs";
    private static final String KEY_FIRST_TIME = "isFirstTime";
    private static final String KEY_USER_LOGGED_IN = "isUserLoggedIn";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_PROFILE_URI = "userProfileUri";
    private static final String KEY_PERMISSIONS_GRANTED = "permissionsGranted";

    private static SharedPrefManager instance;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    private SharedPrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context.getApplicationContext());
        }
        return instance;
    }

    // First time user check
    public boolean isFirstTime() {
        return sharedPreferences.getBoolean(KEY_FIRST_TIME, true);
    }

    public void setFirstTime(boolean isFirstTime) {
        editor.putBoolean(KEY_FIRST_TIME, isFirstTime);
        editor.apply();
    }

    // User logged in status
    public boolean isUserLoggedIn() {
        return sharedPreferences.getBoolean(KEY_USER_LOGGED_IN, false);
    }

    public void setUserLoggedIn(boolean isLoggedIn) {
        editor.putBoolean(KEY_USER_LOGGED_IN, isLoggedIn);
        editor.apply();
    }

    // User name
    public String getUserName() {
        return sharedPreferences.getString(KEY_USER_NAME, "");
    }

    public void setUserName(String userName) {
        editor.putString(KEY_USER_NAME, userName);
        editor.apply();
    }

    // User profile URI
    public String getUserProfileUri() {
        return sharedPreferences.getString(KEY_USER_PROFILE_URI, "");
    }

    public void setUserProfileUri(String profileUri) {
        editor.putString(KEY_USER_PROFILE_URI, profileUri);
        editor.apply();
    }

    // Permissions granted status
    public boolean arePermissionsGranted() {
        return sharedPreferences.getBoolean(KEY_PERMISSIONS_GRANTED, false);
    }

    public void setPermissionsGranted(boolean granted) {
        editor.putBoolean(KEY_PERMISSIONS_GRANTED, granted);
        editor.apply();
    }

    // Complete user setup
    public void completeUserSetup(String userName, String profileUri) {
        editor.putBoolean(KEY_FIRST_TIME, false);
        editor.putBoolean(KEY_USER_LOGGED_IN, true);
        editor.putString(KEY_USER_NAME, userName);
        editor.putString(KEY_USER_PROFILE_URI, profileUri);
        editor.apply();
    }

    // Clear all preferences (logout)
    public void clearAll() {
        editor.clear();
        editor.apply();
    }

    // Clear user data only (keep first time flag)
    public void logout() {
        editor.putBoolean(KEY_USER_LOGGED_IN, false);
        editor.remove(KEY_USER_NAME);
        editor.remove(KEY_USER_PROFILE_URI);
        editor.apply();
    }
}