package com.suitexen.fluffly;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.adapter.PetsAdapter;
import com.suitexen.fluffly.data.entity.Pet;
import com.suitexen.fluffly.data.repository.PetDataRepository;
import com.suitexen.fluffly.utils.ImageUtil;
import com.suitexen.fluffly.utils.PetDataExporter;
import com.suitexen.fluffly.viewmodel.PetViewModel;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class PetProfileActivity extends AppCompatActivity implements PetsAdapter.OnPetClickListener {

    private static final int EDIT_PET_REQUEST_CODE = 200;
    private static final int STORAGE_PERMISSION_CODE = 100;

    private ImageView imageViewBack, imageViewEditPhoto;
    private CircleImageView imageViewPetProfile;
    private TextView textViewPetName, textViewPetInfo;
    private TextView textViewWeight, textViewBirthday, textViewMicrochip;
    private MaterialButton buttonEditProfile, buttonExportData;
    private RecyclerView recyclerViewOtherPets;

    private PetViewModel petViewModel;
    private PetsAdapter petsAdapter;
    private PetDataRepository petDataRepository;

    private int petId;
    private Pet currentPet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pet_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupViewModels();
        setupRecyclerView();
        setupClickListeners();
        loadPetData();
    }

    private void initViews() {
        imageViewBack = findViewById(R.id.imageViewBack);
        imageViewEditPhoto = findViewById(R.id.imageViewEditPhoto);
        imageViewPetProfile = findViewById(R.id.imageViewPetProfile);
        textViewPetName = findViewById(R.id.textViewPetName);
        textViewPetInfo = findViewById(R.id.textViewPetInfo);
        textViewWeight = findViewById(R.id.textViewWeight);
        textViewBirthday = findViewById(R.id.textViewBirthday);
        textViewMicrochip = findViewById(R.id.textViewMicrochip);
        buttonEditProfile = findViewById(R.id.buttonEditProfile);
        buttonExportData = findViewById(R.id.buttonExportData);
        recyclerViewOtherPets = findViewById(R.id.recyclerViewOtherPets);
    }

    private void setupViewModels() {
        petViewModel = new ViewModelProvider(this).get(PetViewModel.class);
        petDataRepository = new PetDataRepository(getApplication());
    }

    private void setupRecyclerView() {
        // Initialize adapter with click listener
        petsAdapter = new PetsAdapter(this);

        // Set GridLayoutManager with 3 columns (same as PetsFragment)
        GridLayoutManager layoutManager = new GridLayoutManager(this, 3);
        recyclerViewOtherPets.setLayoutManager(layoutManager);
        recyclerViewOtherPets.setAdapter(petsAdapter);
        recyclerViewOtherPets.setHasFixedSize(false);
    }

    private void setupClickListeners() {
        imageViewBack.setOnClickListener(v -> finish());

        imageViewEditPhoto.setOnClickListener(v -> {
            openEditPetActivity();
        });

        buttonEditProfile.setOnClickListener(v -> {
            openEditPetActivity();
        });

        buttonExportData.setOnClickListener(v -> {
            // Check if pet data is loaded
            if (currentPet == null) {
                Toast.makeText(this, "Please wait, loading pet data...", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check permissions
            if (checkStoragePermission()) {
                exportPetDataToPdf();
            } else {
                requestStoragePermission();
            }
        });
    }

    private void openEditPetActivity() {
        Intent intent = new Intent(PetProfileActivity.this, AddPetActivity.class);
        intent.putExtra("EDIT_MODE", true);
        intent.putExtra("PET_ID", petId);
        startActivityForResult(intent, EDIT_PET_REQUEST_CODE);
    }

    private void loadPetData() {
        // Get pet ID from intent
        if (getIntent() != null && getIntent().hasExtra("PET_ID")) {
            petId = getIntent().getIntExtra("PET_ID", -1);

            if (petId != -1) {
                // Load pet details
                petViewModel.getPetById(petId).observe(this, pet -> {
                    if (pet != null) {
                        currentPet = pet;
                        displayPetData(pet);
                    }
                });

                // Load all pets and filter to show only other pets (excluding current)
                petViewModel.getAllPets().observe(this, allPets -> {
                    if (allPets != null && !allPets.isEmpty()) {
                        // Filter out the current pet to show only other pets
                        List<Pet> otherPets = new ArrayList<>();
                        for (Pet pet : allPets) {
                            if (pet.getId() != petId) {
                                otherPets.add(pet);
                            }
                        }

                        // Update adapter with other pets
                        petsAdapter.setPets(otherPets);
                    }
                });
            }
        }
    }

    private void displayPetData(Pet pet) {
        // Set pet name
        textViewPetName.setText(pet.getName());

        // Set pet info (breed, age, gender)
        String info = pet.getBreed() + " • " + pet.getAge() + " years • " + pet.getGender();
        textViewPetInfo.setText(info);

        // Set weight
        if (pet.getCurrentWeight() > 0) {
            String weight = pet.getCurrentWeight() + " " + pet.getWeightUnit();
            textViewWeight.setText(weight);
        } else {
            textViewWeight.setText("--");
        }

        // Set birthday
        if (pet.getBirthday() != null && !pet.getBirthday().isEmpty()) {
            textViewBirthday.setText(formatBirthday(pet.getBirthday()));
        } else {
            textViewBirthday.setText("--");
        }

        // Set microchip ID
        if (pet.getMicrochipId() != null && !pet.getMicrochipId().isEmpty()) {
            String chipId = pet.getMicrochipId();
            if (chipId.length() > 4) {
                chipId = "..." + chipId.substring(chipId.length() - 4);
            }
            textViewMicrochip.setText(chipId);
        } else {
            textViewMicrochip.setText("--");
        }

        // Load pet image
        if (pet.getImagePath() != null && !pet.getImagePath().isEmpty()) {
            try {
                Uri imageUri = Uri.parse(pet.getImagePath());
                ImageUtil.loadImageFromUri(this, imageUri, imageViewPetProfile, R.drawable.placeholder_pet);
            } catch (Exception e) {
                imageViewPetProfile.setImageResource(R.drawable.placeholder_pet);
            }
        }
    }

    private String formatBirthday(String birthday) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMM dd", Locale.getDefault());
            Date date = inputFormat.parse(birthday);
            if (date != null) {
                return outputFormat.format(date);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return birthday;
    }

    /**
     * PetsAdapter.OnPetClickListener implementation
     * Handle clicks on other pets in the RecyclerView
     */
    @Override
    public void onPetClick(Pet pet, int position) {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.putExtra("PET_ID", String.valueOf(pet.getId()));
        intent.putExtra("IS_ROOT_DASHBOARD", true);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

    }


    @Override
    public void onAddNewClick() {
        // Navigate to Add Pet Activity
        Intent intent = new Intent(this, AddPetActivity.class);
        startActivity(intent);
    }

    /**
     * Export Pet Data to PDF
     */
    private void exportPetDataToPdf() {
        // Show progress dialog
        AlertDialog progressDialog = new AlertDialog.Builder(this)
                .setTitle("Exporting Data")
                .setMessage("Please wait while we generate your pet's profile PDF...")
                .setCancelable(false)
                .create();
        progressDialog.show();

        // Fetch all data and generate PDF in background
        petDataRepository.getAllPetData(petId).thenAccept(data -> {
            runOnUiThread(() -> {
                if (data.pet == null) {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Error: Pet data not found", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Generate PDF
                File pdfFile = PetDataExporter.exportPetDataToPdf(
                        this,
                        data.pet,
                        data.vaccinations,
                        data.medications,
                        data.weights,
                        data.vetVisits,
                        data.allergies,
                        data.symptoms,
                        data.feedingSchedules,
                        data.exercises,
                        data.pottyLogs,
                        data.grooming,
                        data.playtimes,
                        data.dailyMedications,
                        data.expenses,
                        data.events
                );

                progressDialog.dismiss();

                if (pdfFile != null && pdfFile.exists()) {
                    showExportSuccessDialog(pdfFile);
                } else {
                    Toast.makeText(this, "Failed to export PDF", Toast.LENGTH_SHORT).show();
                }
            });
        }).exceptionally(throwable -> {
            runOnUiThread(() -> {
                progressDialog.dismiss();
                Toast.makeText(this, "Error exporting data: " + throwable.getMessage(),
                        Toast.LENGTH_LONG).show();
            });
            return null;
        });
    }

    /**
     * Show success dialog with options to view or share PDF
     */
    private void showExportSuccessDialog(File pdfFile) {
        new AlertDialog.Builder(this)
                .setTitle("✅ Export Successful")
                .setMessage("Pet profile saved to:\n" + pdfFile.getAbsolutePath())
                .setPositiveButton("Open PDF", (dialog, which) -> {
                    openPdfFile(pdfFile);
                })
                .setNegativeButton("Share", (dialog, which) -> {
                    sharePdfFile(pdfFile);
                })
                .setNeutralButton("Close", null)
                .show();
    }

    /**
     * Open PDF file with default viewer
     */
    private void openPdfFile(File pdfFile) {
        try {
            Uri pdfUri = FileProvider.getUriForFile(
                    this,
                    getApplicationContext().getPackageName() + ".fileprovider",
                    pdfFile
            );

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(intent, "Open PDF with"));
        } catch (Exception e) {
            Toast.makeText(this, "No PDF viewer found. Please install one.", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Share PDF file via other apps
     */
    private void sharePdfFile(File pdfFile) {
        try {
            Uri pdfUri = FileProvider.getUriForFile(
                    this,
                    getApplicationContext().getPackageName() + ".fileprovider",
                    pdfFile
            );

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, currentPet.getName() + " - Pet Profile");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Here is " + currentPet.getName() + "'s complete pet profile.");
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(shareIntent, "Share PDF via"));
        } catch (Exception e) {
            Toast.makeText(this, "Error sharing PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Check storage permission
     */
    private boolean checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ doesn't need WRITE_EXTERNAL_STORAGE for app-specific storage
            return true;
        } else {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    /**
     * Request storage permission
     */
    private void requestStoragePermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    STORAGE_PERMISSION_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                exportPetDataToPdf();
            } else {
                Toast.makeText(this, "Storage permission is required to export PDF",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == EDIT_PET_REQUEST_CODE && resultCode == RESULT_OK) {
            // Reload pet data after editing
            loadPetData();
            Toast.makeText(this, "Pet updated successfully!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload data when activity resumes (e.g., after adding a new pet)
        loadPetData();
    }
}