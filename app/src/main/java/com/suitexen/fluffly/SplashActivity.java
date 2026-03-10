package com.suitexen.fluffly;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.suitexen.fluffly.utils.SharedPrefManager;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                checkUserStatus();
            }
        }, SPLASH_DELAY);
    }

    private void checkUserStatus() {
        SharedPrefManager prefManager = SharedPrefManager.getInstance(this);

        Intent intent;

        // Check if user has completed setup
        if (prefManager.isUserLoggedIn() && !prefManager.isFirstTime()) {
            // User has already completed setup, go to MainActivity
            intent = new Intent(SplashActivity.this, MainActivity.class);
        } else {
            // First time user or not logged in, go to GetStartedActivity
            intent = new Intent(SplashActivity.this, GetStartedActivity.class);
        }

        startActivity(intent);
        finish();
    }

    @SuppressLint({"GestureBackNavigation", "MissingSuperCall"})
    @Override
    public void onBackPressed() {
        // Disable back button on splash screen
    }
}