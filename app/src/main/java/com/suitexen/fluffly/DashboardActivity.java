package com.suitexen.fluffly;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import android.widget.ImageView;
import android.widget.TextView;

import com.suitexen.fluffly.viewmodel.PetViewModel;
import com.jakewharton.threetenabp.AndroidThreeTen;

import java.io.File;

public class DashboardActivity extends AppCompatActivity {

    private CardView card_health, card_routine, card_expenses, card_calendar;
    private TextView tvPetName;
    private ImageView ivPetProfile;
    private PetViewModel petViewModel;
    private int petId;

    private boolean isRootDashboard = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        // Window Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        isRootDashboard = getIntent().getBooleanExtra("IS_ROOT_DASHBOARD", false);



        AndroidThreeTen.init(this);


        // Get Pet ID from Intent
        String petIdString = getIntent().getStringExtra("PET_ID");
        if (petIdString != null) {
            petId = Integer.parseInt(petIdString);
        }

        // Initialize Views
        initViews();

        // Initialize ViewModel
        petViewModel = new ViewModelProvider(this).get(PetViewModel.class);

        // Load Data
        loadPetData();

        // Set Click Listeners
        setupClickListeners();
    }

    private void initViews() {
        tvPetName = findViewById(R.id.tv_pet_name);
        ivPetProfile = findViewById(R.id.iv_pet_profile);
        card_health = findViewById(R.id.card_health);
        card_routine = findViewById(R.id.card_routine);
        card_expenses = findViewById(R.id.card_expenses);
        card_calendar = findViewById(R.id.card_calendar);
    }

    private void setupClickListeners() {
        // Profile Image Click -> Pet Profile
        ivPetProfile.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, PetProfileActivity.class);
            intent.putExtra("PET_ID", petId);
            startActivity(intent);
        });

        // Health Card Click
        card_health.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, HealthMedicalActivity.class);
            intent.putExtra("PET_ID", petId);
            startActivity(intent);
        });

        // Routine Card Click
        card_routine.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, DailyRoutineActivity.class);
            intent.putExtra("PET_ID", petId);
            startActivity(intent);
        });

        // Expenses Card Click (Future Implementation)
        card_expenses.setOnClickListener(v -> {
            // Intent for ExpensesActivity
            Intent intent = new Intent(DashboardActivity.this, ExpensesActivity.class);
            intent.putExtra("PET_ID", petId);
            startActivity(intent);
        });

        // Weight Card Click (Future Implementation)
        card_calendar.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, CalendarActivity.class);
            intent.putExtra("PET_ID", petId);
            startActivity(intent);
        });
    }

    private void loadPetData() {

        // Case 1: Pet ID came from Intent
        if (petId > 0) {
            petViewModel.getPetById(petId).observe(this, pet -> {
                if (pet != null) {
                    tvPetName.setText(pet.getName());
                    loadPetImage(pet.getImagePath());
                }
            });
        }
        // Case 2: No Pet ID → use selected pet from ViewModel
        else {
            petViewModel.getSelectedPetId().observe(this, selectedPetId -> {
                if (selectedPetId != null) {
                    petViewModel.getPetById(selectedPetId).observe(this, pet -> {
                        if (pet != null) {
                            tvPetName.setText(pet.getName());
                            loadPetImage(pet.getImagePath());
                        }
                    });
                } else {
                    tvPetName.setText("Fluffy");
                }
            });
        }
    }

    @SuppressLint("GestureBackNavigation")
    @Override
    public void onBackPressed() {

        if (isRootDashboard) {
            // Root activity → show exit dialog
            new AlertDialog.Builder(this)
                    .setTitle("Exit App")
                    .setMessage("Are you sure you want to exit the app?")
                    .setCancelable(false)
                    .setPositiveButton("Yes", (dialog, which) -> finishAffinity())
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                    .show();
        } else {
            // Normal flow → default back behavior
            super.onBackPressed();
        }
    }


    @SuppressLint("GestureBackNavigation")
    private void loadPetImage(String imagePath) {
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                // Check if it's a URI
                if (imagePath.startsWith("content://") || imagePath.startsWith("file://")) {
                    Uri imageUri = Uri.parse(imagePath);
                    ivPetProfile.setImageURI(imageUri);
                } else {
                    // Check if it's a file path
                    File imageFile = new File(imagePath);
                    if (imageFile.exists()) {
                        Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
                        ivPetProfile.setImageBitmap(bitmap);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                // Keep default icon if image loading fails
            }
        }
    }





}