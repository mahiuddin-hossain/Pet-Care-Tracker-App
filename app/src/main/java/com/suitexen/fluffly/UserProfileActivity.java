package com.suitexen.fluffly;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.suitexen.fluffly.data.entity.User;
import com.suitexen.fluffly.viewmodel.UserViewModel;

import de.hdodenhof.circleimageview.CircleImageView;

public class UserProfileActivity extends AppCompatActivity {

    // UI Components
    private CircleImageView ivProfile;
    private ImageView editIcon;
    private TextView tvName;
    private SwitchMaterial swNotificationReminder;

    // Support & Engagement Section
    private ConstraintLayout helpFeedback;
    private ConstraintLayout rateUs;
    private ConstraintLayout shareApp;

    // Data & Backup Section
    private CardView cardDataBackup;

    // Legal Section
    private ConstraintLayout terms;
    private ConstraintLayout privacy;

    // Delete Account
    private CardView cardDeleteAccount;

    // ViewModel
    private UserViewModel userViewModel;

    // SharedPreferences
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    // Image picker
    private ActivityResultLauncher<String> imagePickerLauncher;
    private Uri selectedImageUri;

    // Bottom sheet reference
    private BottomSheetDialog currentBottomSheet;
    private CircleImageView currentBsProfileImage;

    // Permission launcher
    private ActivityResultLauncher<String> requestPermissionLauncher;
    private static final int PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize ViewModel
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("FlufflySettings", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();

        // Initialize permission launcher
        initializePermissionLauncher();

        // Initialize image picker
        initializeImagePicker();

        // Initialize all views
        initializeViews();

        // Setup click listeners
        setupClickListeners();

        // Setup notification switch
        setupNotificationSwitch();

        // Load user data from database
        loadUserData();
    }

    /**
     * Initialize permission launcher for Android 13+
     */
    private void initializePermissionLauncher() {
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        // Permission granted, launch image picker
                        launchImagePicker();
                    } else {
                        // Permission denied
                        showPermissionDeniedDialog();
                    }
                }
        );
    }

    /**
     * Initialize image picker launcher
     */
    private void initializeImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedImageUri = uri;

                        // Take persistable URI permission for Android 7+
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (SecurityException e) {
                            // If we can't take persistable permission, that's okay
                            // The URI will still work for this session
                            e.printStackTrace();
                        }

                        // Update bottom sheet image if it's open
                        if (currentBsProfileImage != null) {
                            currentBsProfileImage.setImageURI(uri);
                        }

                        // Update main profile image
                        ivProfile.setImageURI(uri);

                        // DO NOT dismiss bottom sheet - keep it open
                    }
                }
        );
    }

    /**
     * Initialize all views
     */
    private void initializeViews() {
        // Profile section
        ivProfile = findViewById(R.id.ivProfile);
        editIcon = findViewById(R.id.editIcon);
        tvName = findViewById(R.id.tvName);

        // Notification section
        swNotificationReminder = findViewById(R.id.swNotificationReminder);

        // Support & Engagement section
        helpFeedback = findViewById(R.id.helpFeedback);
        rateUs = findViewById(R.id.rateUs);
        shareApp = findViewById(R.id.shareApp);

        // Data & Backup section
        cardDataBackup = findViewById(R.id.cardDataBackup);

        // Legal section
        terms = findViewById(R.id.terms);
        privacy = findViewById(R.id.privacy);

        // Delete Account
        cardDeleteAccount = findViewById(R.id.cardDeleteAccount);
    }

    /**
     * Setup all click listeners
     */
    private void setupClickListeners() {
        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Profile edit icon
        editIcon.setOnClickListener(v -> showEditProfileBottomSheet());

        helpFeedback.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:fluffly.support@gmail.com")); // তোমাদের support mail
            intent.putExtra(Intent.EXTRA_SUBJECT, "Fluffly App Feedback");
            intent.putExtra(Intent.EXTRA_TEXT, "Hi Fluffly Team,\n\n");

            try {
                startActivity(Intent.createChooser(intent, "Send Feedback"));
            } catch (Exception e) {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
            }
        });


        rateUs.setOnClickListener(v -> {
            openPlayStoreForRating();
        });

        shareApp.setOnClickListener(v -> {
            shareAppWithOthers();
        });

        // DATA & BACKUP section
        cardDataBackup.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Coming Soon 🚀")
                    .setMessage("Data backup & sync feature is under development and will be available soon.")
                    .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                    .show();
        });


        // LEGAL section
        terms.setOnClickListener(v -> {
            openWebPage("https://yourapp.com/terms");
        });

        privacy.setOnClickListener(v -> {
            openWebPage("https://yourapp.com/privacy");
        });

        // DELETE ACCOUNT
        cardDeleteAccount.setOnClickListener(v -> {
            showDeleteAccountDialog();
        });
    }

    /**
     * Setup notification switch mechanism
     */
    private void setupNotificationSwitch() {
        // Load previous saved state (default is true/ON)
        boolean isNotificationOn = sharedPreferences.getBoolean("ALL_NOTIFICATIONS", true);
        swNotificationReminder.setChecked(isNotificationOn);

        // Set listener for switch changes
        swNotificationReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Save setting
            editor.putBoolean("ALL_NOTIFICATIONS", isChecked);
            editor.apply();

            if (isChecked) {
                Toast.makeText(this, "All Notifications Enabled", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "All Notifications Disabled", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Load user data from database
     */
    private void loadUserData() {
        userViewModel.getUser().observe(this, user -> {
            if (user != null) {
                tvName.setText(user.getName());

                // Load profile image
                if (user.getProfileImageUri() != null && !user.getProfileImageUri().isEmpty()) {
                    try {
                        Uri imageUri = Uri.parse(user.getProfileImageUri());
                        ivProfile.setImageURI(imageUri);
                    } catch (Exception e) {
                        // If loading fails, keep default avatar
                        e.printStackTrace();
                    }
                }
            } else {
                // Default name if no user exists
                tvName.setText("Guest User");
            }
        });
    }

    /**
     * Check and request storage permission based on Android version
     */
    private void checkAndRequestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
            // For Android 13+, we need READ_MEDIA_IMAGES permission
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
            } else {
                launchImagePicker();
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) { // Android 6.0+
            // For Android 6.0 to 12, we need READ_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            } else {
                launchImagePicker();
            }
        } else {
            // For Android 5.1 and below, no runtime permission needed
            launchImagePicker();
        }
    }

    /**
     * Handle permission request result for Android 6.0-12
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchImagePicker();
            } else {
                showPermissionDeniedDialog();
            }
        }
    }

    /**
     * Launch image picker
     */
    private void launchImagePicker() {
        imagePickerLauncher.launch("image/*");
    }

    /**
     * Show permission denied dialog
     */
    private void showPermissionDeniedDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Permission Required")
                .setMessage("Storage permission is required to select profile photo. Please grant permission in app settings.")
                .setPositiveButton("Settings", (dialog, which) -> {
                    // Open app settings
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Show bottom sheet for editing profile
     */
    private void showEditProfileBottomSheet() {
        currentBottomSheet = new BottomSheetDialog(this);
        View bottomSheetView = LayoutInflater.from(this).inflate(
                R.layout.bottom_sheet_edit_profile,
                null
        );

        // Find views in bottom sheet
        currentBsProfileImage = bottomSheetView.findViewById(R.id.bsProfileImage);
        ImageView bsChangePhoto = bottomSheetView.findViewById(R.id.bsChangePhoto);
        TextInputEditText etName = bottomSheetView.findViewById(R.id.etName);
        MaterialButton btnSave = bottomSheetView.findViewById(R.id.btnSave);
        MaterialButton btnCancel = bottomSheetView.findViewById(R.id.btnCancel);

        // Load current user data
        userViewModel.getUser().observe(this, user -> {
            if (user != null && currentBottomSheet != null && currentBottomSheet.isShowing()) {
                etName.setText(user.getName());

                if (user.getProfileImageUri() != null && !user.getProfileImageUri().isEmpty()) {
                    try {
                        Uri imageUri = Uri.parse(user.getProfileImageUri());
                        currentBsProfileImage.setImageURI(imageUri);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });

        // Set current selected image if exists
        if (selectedImageUri != null) {
            currentBsProfileImage.setImageURI(selectedImageUri);
        }

        // Change photo button - DO NOT dismiss bottom sheet
        bsChangePhoto.setOnClickListener(v -> {
            // Check and request permission, then launch picker
            checkAndRequestPermission();
            // Bottom sheet will remain open
        });

        // Save button
        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();

            if (newName.isEmpty()) {
                Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update or create user
            userViewModel.getUser().observe(this, user -> {
                if (user != null) {
                    // Update existing user
                    user.setName(newName);
                    if (selectedImageUri != null) {
                        user.setProfileImageUri(selectedImageUri.toString());
                    }
                    userViewModel.update(user);
                } else {
                    // Create new user
                    String imageUri = selectedImageUri != null ? selectedImageUri.toString() : "";
                    User newUser = new User(newName, imageUri);
                    userViewModel.insert(newUser);
                }
            });

            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();

            // Clear reference and dismiss
            currentBottomSheet.dismiss();
            currentBottomSheet = null;
            currentBsProfileImage = null;
        });

        // Cancel button
        btnCancel.setOnClickListener(v -> {
            currentBottomSheet.dismiss();
            currentBottomSheet = null;
            currentBsProfileImage = null;
        });

        // Handle dismiss
        currentBottomSheet.setOnDismissListener(dialog -> {
            currentBottomSheet = null;
            currentBsProfileImage = null;
        });

        currentBottomSheet.setContentView(bottomSheetView);
        currentBottomSheet.show();
    }

    /**
     * Open Play Store for rating
     */
    private void openPlayStoreForRating() {
        try {
            String packageName = getPackageName();
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + packageName));
            startActivity(intent);
        } catch (Exception e) {
            // If Play Store app not found, open in browser
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName()));
            startActivity(intent);
        }
    }

    /**
     * Share app with others
     */
    private void shareAppWithOthers() {
        try {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Fluffly App");
            String shareMessage = "Check out this amazing pet care app!\n" +
                    "https://play.google.com/store/apps/details?id=" + getPackageName();
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
            startActivity(Intent.createChooser(shareIntent, "Share Fluffly App"));
        } catch (Exception e) {
            Toast.makeText(this, "Unable to share", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Open web page in browser
     */
    private void openWebPage(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open page", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Show delete account confirmation dialog
     */
    private void showDeleteAccountDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action cannot be undone and all your data will be permanently deleted.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // Delete user from database
                    userViewModel.deleteUser();

                    // Clear all preferences
                    editor.clear();
                    editor.apply();

                    Toast.makeText(this, "Account deleted successfully", Toast.LENGTH_SHORT).show();

                    // TODO: Navigate to welcome/login screen
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up references
        currentBottomSheet = null;
        currentBsProfileImage = null;
    }
}