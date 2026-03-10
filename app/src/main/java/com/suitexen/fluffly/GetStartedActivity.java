package com.suitexen.fluffly;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Log;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.suitexen.fluffly.adapter.OnboardingPagerAdapter;
import com.suitexen.fluffly.data.entity.User;
import com.suitexen.fluffly.utils.PermissionManager;
import com.suitexen.fluffly.utils.SharedPrefManager;
import com.suitexen.fluffly.viewmodel.UserViewModel;

public class GetStartedActivity extends AppCompatActivity implements OnboardingPagerAdapter.OnPageInteractionListener {

    private ViewPager2 viewPager;
    private LinearLayout dotsIndicator;
    private ImageView[] dots;
    private Uri selectedImageUri;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private UserViewModel userViewModel;
    private SharedPrefManager prefManager;
    private boolean permissionsGranted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_get_started);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupViewModel();
        setupViewPager();
        setupDotsIndicator();
        setupImagePicker();

        // Show permission dialog immediately
        showPermissionDialog();
    }

    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        dotsIndicator = findViewById(R.id.dotsIndicator);
        prefManager = SharedPrefManager.getInstance(this);
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
    }

    private void showPermissionDialog() {
        if (PermissionManager.areAllPermissionsGranted(this)) {
            permissionsGranted = true;
            prefManager.setPermissionsGranted(true);
            return;
        }

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_permissions);
        dialog.setCancelable(false);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
        }

        Button buttonAllow = dialog.findViewById(R.id.buttonAllow);
        TextView textViewDeny = dialog.findViewById(R.id.textViewDeny);

        buttonAllow.setOnClickListener(v -> {
            dialog.dismiss();
            requestAllPermissions();
        });

        textViewDeny.setOnClickListener(v -> {
            dialog.dismiss();
            showPermissionRequiredMessage();
        });

        dialog.show();
    }

    private void requestAllPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PermissionManager.requestPermissions(this);
        } else {
            permissionsGranted = true;
            prefManager.setPermissionsGranted(true);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PermissionManager.PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            StringBuilder deniedPermissions = new StringBuilder();

            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    deniedPermissions.append(PermissionManager.getPermissionName(permissions[i]))
                            .append(", ");
                }
            }

            if (allGranted) {
                permissionsGranted = true;
                prefManager.setPermissionsGranted(true);
                Toast.makeText(this, "All permissions granted!", Toast.LENGTH_SHORT).show();
            } else {
                permissionsGranted = false;
                // Remove trailing comma and space
                if (deniedPermissions.length() > 0) {
                    deniedPermissions.setLength(deniedPermissions.length() - 2);
                }
                showPermissionDeniedDialog(deniedPermissions.toString());
            }
        }
    }

    private void showPermissionDeniedDialog(String deniedPermissions) {
        new AlertDialog.Builder(this)
                .setTitle("Permissions Required")
                .setMessage("Fluffly cannot function without these permissions:\n\n" +
                        deniedPermissions +
                        "\n\nPlease grant all permissions to continue.")
                .setPositiveButton("Grant Permissions", (dialog, which) -> {
                    // Check if user permanently denied permissions
                    boolean shouldShowRationale = false;
                    for (String permission : PermissionManager.getRequiredPermissions()) {
                        if (PermissionManager.shouldShowRationale(this, permission)) {
                            shouldShowRationale = true;
                            break;
                        }
                    }

                    if (shouldShowRationale) {
                        requestAllPermissions();
                    } else {
                        // Open app settings
                        openAppSettings();
                    }
                })
                .setNegativeButton("Exit", (dialog, which) -> {
                    finish();
                })
                .setCancelable(false)
                .show();
    }

    private void showPermissionRequiredMessage() {
        new AlertDialog.Builder(this)
                .setTitle("Permissions Required")
                .setMessage("Fluffly needs these permissions to work properly. Without them, you won't be able to:\n\n" +
                        "• Add photos of your pets\n" +
                        "• Receive care reminders\n" +
                        "• Use camera features\n\n" +
                        "Please grant all permissions to continue.")
                .setPositiveButton("Grant Permissions", (dialog, which) -> {
                    requestAllPermissions();
                })
                .setNegativeButton("Exit", (dialog, which) -> {
                    finish();
                })
                .setCancelable(false)
                .show();
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);

        Toast.makeText(this, "Please enable all permissions and restart the app",
                Toast.LENGTH_LONG).show();
    }

    // Class level variable যোগ করুন
    private OnboardingPagerAdapter adapter;

    // setupViewPager() method আপডেট করুন
    private void setupViewPager() {
        adapter = new OnboardingPagerAdapter(this);
        viewPager.setAdapter(adapter);
        viewPager.setUserInputEnabled(false);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateDotsIndicator(position);
            }
        });
    }

    // updateProfileImage() method আপডেট করুন
    private void updateProfileImage() {
        if (selectedImageUri != null && adapter != null) {
            adapter.updateProfileImage(selectedImageUri);
        }
    }

    private void setupDotsIndicator() {
        dots = new ImageView[2];
        dotsIndicator.removeAllViews();

        for (int i = 0; i < dots.length; i++) {
            dots[i] = new ImageView(this);
            dots[i].setImageDrawable(ContextCompat.getDrawable(this, R.drawable.indicator_inactive));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0);
            dotsIndicator.addView(dots[i], params);
        }

        if (dots.length > 0) {
            dots[0].setImageDrawable(ContextCompat.getDrawable(this, R.drawable.indicator_active));
        }
    }

    private void updateDotsIndicator(int position) {
        for (int i = 0; i < dots.length; i++) {
            if (i == position) {
                dots[i].setImageDrawable(ContextCompat.getDrawable(this, R.drawable.indicator_active));
            } else {
                dots[i].setImageDrawable(ContextCompat.getDrawable(this, R.drawable.indicator_inactive));
            }
        }
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();

                        // Take persistable URI permission
                        if (selectedImageUri != null) {
                            try {
                                getContentResolver().takePersistableUriPermission(
                                        selectedImageUri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                                Log.d("GetStartedActivity", "Persistable permission granted for: " + selectedImageUri);
                            } catch (SecurityException e) {
                                Log.w("GetStartedActivity", "Could not take persistable permission: " + e.getMessage());
                            }
                        }

                        updateProfileImage();
                    }
                }
        );
    }



    @Override
    public void onGetStartedClicked() {
        if (!permissionsGranted) {
            showPermissionRequiredMessage();
            return;
        }
        viewPager.setCurrentItem(1, true);
    }

    @Override
    public void onGoToFlufflyClicked(String userName) {
        if (!permissionsGranted) {
            showPermissionRequiredMessage();
            return;
        }

        if (userName.isEmpty()) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save user to SharedPreferences and Database
        String imageUri = selectedImageUri != null ? selectedImageUri.toString() : "";
        prefManager.completeUserSetup(userName, imageUri);

        // Save to database
        User user = new User(userName, imageUri);
        userViewModel.insert(user);

        // Navigate to MainActivity
        Intent intent = new Intent(GetStartedActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    public void onProfileImageClicked() {
        if (!permissionsGranted) {
            showPermissionRequiredMessage();
            return;
        }
        openImagePicker();
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        imagePickerLauncher.launch(intent);
    }

    @SuppressLint({"GestureBackNavigation", "MissingSuperCall"})
    @Override
    public void onBackPressed() {
        if (viewPager.getCurrentItem() == 0) {
            // If on first page, show exit confirmation
            new AlertDialog.Builder(this)
                    .setTitle("Exit Fluffly?")
                    .setMessage("Are you sure you want to exit?")
                    .setPositiveButton("Yes", (dialog, which) -> finish())
                    .setNegativeButton("No", null)
                    .show();
        } else {
            // Go back to previous page
            viewPager.setCurrentItem(viewPager.getCurrentItem() - 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recheck permissions when returning from settings
        if (PermissionManager.areAllPermissionsGranted(this)) {
            permissionsGranted = true;
            prefManager.setPermissionsGranted(true);
        }
    }
}