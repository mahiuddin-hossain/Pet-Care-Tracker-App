package com.suitexen.fluffly;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.suitexen.fluffly.adapter.ViewPagerAdapter;
import com.suitexen.fluffly.utils.SharedPrefManager;
import com.suitexen.fluffly.viewmodel.UserViewModel;

import me.ibrahimsn.lib.OnItemSelectedListener;
import me.ibrahimsn.lib.SmoothBottomBar;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private SmoothBottomBar smoothBottomBar;
    private ViewPager2 viewPager;
    private UserViewModel userViewModel;
    private SharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefManager = SharedPrefManager.getInstance(this);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        initViews();
        setupViewPager();
        setupSmoothBottomBar();
        handleIntentData();
    }

    private void initViews() {
        smoothBottomBar = findViewById(R.id.smoothBottomBar);
        viewPager = findViewById(R.id.viewPager);
    }

    private void setupViewPager() {
        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Enable smooth swiping
        viewPager.setUserInputEnabled(true);

        // Sync ViewPager with SmoothBottomBar
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                smoothBottomBar.setItemActiveIndex(position);
            }
        });
    }

    private void setupSmoothBottomBar() {
        // Set initial selection
        smoothBottomBar.setItemActiveIndex(0);

        // Handle bottom bar item clicks
        smoothBottomBar.setOnItemSelectedListener((OnItemSelectedListener) index -> {
            viewPager.setCurrentItem(index, true);
            return true;
        });
    }

    private void handleIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            String userName = intent.getStringExtra("USER_NAME");
            String profileImageUri = intent.getStringExtra("PROFILE_IMAGE_URI");

            Log.d(TAG, "Intent data - Name: " + userName + ", URI: " + profileImageUri);

            if (userName != null && !userName.isEmpty()) {
                prefManager.setUserName(userName);

                if (profileImageUri != null && !profileImageUri.isEmpty()) {
                    try {
                        Uri imageUri = Uri.parse(profileImageUri);

                        try {
                            getContentResolver().takePersistableUriPermission(
                                    imageUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (SecurityException e) {
                            Log.w(TAG, "Could not take persistable permission: " + e.getMessage());
                        }

                        prefManager.setUserProfileUri(profileImageUri);
                        Log.d(TAG, "Profile image saved from intent");
                    } catch (Exception e) {
                        Log.e(TAG, "Error saving profile image from intent: " + e.getMessage());
                    }
                }
            }
        }
    }


    @SuppressLint({"GestureBackNavigation", "MissingSuperCall"})
    @Override
    public void onBackPressed() {

        new AlertDialog.Builder(this)
                .setTitle("Exit App")
                .setMessage("Are you sure you want to exit the app?")
                .setCancelable(false)
                .setPositiveButton("Yes", (dialog, which) -> finishAffinity())
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }
}