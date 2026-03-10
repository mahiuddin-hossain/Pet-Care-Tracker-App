package com.suitexen.fluffly;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.suitexen.fluffly.data.entity.Pet;
import com.suitexen.fluffly.utils.ImageUtil;
import com.suitexen.fluffly.viewmodel.PetViewModel;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.IOException;
import java.util.Calendar;

public class AddPetActivity extends AppCompatActivity {

    private static final String TAG = "AddPetActivity";
    private static final int PERMISSION_REQUEST_GALLERY = 101;
    private static final int PERMISSION_REQUEST_CAMERA = 102;

    private ImageView imageViewBack, imageViewPetPhoto;
    private TextView textViewTitle;
    private Button buttonCamera, buttonGallery, buttonSavePet;
    private TextInputEditText editTextPetName, editTextBreed, editTextAge;
    private TextInputEditText editTextBirthday, editTextWeight, editTextHeight;
    private TextInputEditText editTextColor, editTextMicrochip;
    private RadioGroup radioGroupPetType;
    private AutoCompleteTextView autoCompleteGender, autoCompleteWeightUnit, autoCompleteHeightUnit;

    private PetViewModel petViewModel;
    private Uri selectedImageUri;
    private Uri cameraImageUri;

    private boolean isEditMode = false;
    private int petIdToEdit = -1;
    private Pet currentPet;

    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet);

        // Check if in edit mode
        if (getIntent() != null && getIntent().hasExtra("EDIT_MODE")) {
            isEditMode = getIntent().getBooleanExtra("EDIT_MODE", false);
            petIdToEdit = getIntent().getIntExtra("PET_ID", -1);
        }

        initViews();
        setupViewModel();
        setupDropdowns();
        setupImagePickers();
        setupClickListeners();

        // Load pet data if in edit mode
        if (isEditMode && petIdToEdit != -1) {
            textViewTitle.setText("Edit Pet");
            buttonSavePet.setText("Update Pet");
            loadPetDataForEdit();
        }
    }

    private void initViews() {
        imageViewBack = findViewById(R.id.imageViewBack);
        imageViewPetPhoto = findViewById(R.id.imageViewPetPhoto);
        textViewTitle = findViewById(R.id.textViewTitle);
        buttonCamera = findViewById(R.id.buttonCamera);
        buttonGallery = findViewById(R.id.buttonGallery);
        buttonSavePet = findViewById(R.id.buttonSavePet);

        editTextPetName = findViewById(R.id.editTextPetName);
        editTextBreed = findViewById(R.id.editTextBreed);
        editTextAge = findViewById(R.id.editTextAge);
        editTextBirthday = findViewById(R.id.editTextBirthday);
        editTextWeight = findViewById(R.id.editTextWeight);
        editTextHeight = findViewById(R.id.editTextHeight);
        editTextColor = findViewById(R.id.editTextColor);
        editTextMicrochip = findViewById(R.id.editTextMicrochip);

        radioGroupPetType = findViewById(R.id.radioGroupPetType);
        autoCompleteGender = findViewById(R.id.autoCompleteGender);
        autoCompleteWeightUnit = findViewById(R.id.autoCompleteWeightUnit);
        autoCompleteHeightUnit = findViewById(R.id.autoCompleteHeightUnit);
    }

    private void setupViewModel() {
        petViewModel = new ViewModelProvider(this).get(PetViewModel.class);
    }

    private void loadPetDataForEdit() {
        petViewModel.getPetById(petIdToEdit).observe(this, pet -> {
            if (pet != null) {
                currentPet = pet;
                populateFormWithPetData(pet);
            }
        });
    }

    private void populateFormWithPetData(Pet pet) {
        // Set pet name
        editTextPetName.setText(pet.getName());

        // Set pet type
        if (pet.getPetType().equals("Dog")) {
            radioGroupPetType.check(R.id.radioButtonDog);
        } else if (pet.getPetType().equals("Cat")) {
            radioGroupPetType.check(R.id.radioButtonCat);
        } else if (pet.getPetType().equals("Bird")) {
            radioGroupPetType.check(R.id.radioButtonBird);
        }

        // Set breed
        editTextBreed.setText(pet.getBreed());

        // Set age
        editTextAge.setText(String.valueOf(pet.getAge()));

        // Set gender
        autoCompleteGender.setText(pet.getGender(), false);

        // Set birthday
        if (pet.getBirthday() != null && !pet.getBirthday().isEmpty()) {
            editTextBirthday.setText(pet.getBirthday());
        }

        // Set weight
        if (pet.getCurrentWeight() > 0) {
            editTextWeight.setText(String.valueOf(pet.getCurrentWeight()));
            autoCompleteWeightUnit.setText(pet.getWeightUnit(), false);
        }

        // Set height
        if (pet.getHeight() > 0) {
            editTextHeight.setText(String.valueOf(pet.getHeight()));
            autoCompleteHeightUnit.setText(pet.getHeightUnit(), false);
        }

        // Set color/markings
        if (pet.getColorMarkings() != null && !pet.getColorMarkings().isEmpty()) {
            editTextColor.setText(pet.getColorMarkings());
        }

        // Set microchip ID
        if (pet.getMicrochipId() != null && !pet.getMicrochipId().isEmpty()) {
            editTextMicrochip.setText(pet.getMicrochipId());
        }

        // Load pet image
        if (pet.getImagePath() != null && !pet.getImagePath().isEmpty()) {
            try {
                selectedImageUri = Uri.parse(pet.getImagePath());
                ImageUtil.loadImageFromUri(this, selectedImageUri, imageViewPetPhoto, R.drawable.ic_pet_placeholder);
            } catch (Exception e) {
                Log.e(TAG, "Error loading pet image: " + e.getMessage());
            }
        }
    }

    private void setupDropdowns() {
        // Gender dropdown
        String[] genders = {"Male", "Female"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                genders
        );
        autoCompleteGender.setAdapter(genderAdapter);

        // Weight unit dropdown
        String[] weightUnits = {"kg", "lbs"};
        ArrayAdapter<String> weightAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                weightUnits
        );
        autoCompleteWeightUnit.setAdapter(weightAdapter);

        // Height unit dropdown
        String[] heightUnits = {"cm", "inches"};
        ArrayAdapter<String> heightAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                heightUnits
        );
        autoCompleteHeightUnit.setAdapter(heightAdapter);
    }

    private void setupImagePickers() {
        // Gallery Launcher
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Log.d(TAG, "Gallery result code: " + result.getResultCode());
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        Log.d(TAG, "Gallery URI: " + selectedImageUri);

                        if (selectedImageUri != null) {
                            try {
                                getContentResolver().takePersistableUriPermission(
                                        selectedImageUri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                                Log.d(TAG, "Persistable permission granted");
                            } catch (SecurityException e) {
                                Log.w(TAG, "Could not take persistable permission: " + e.getMessage());
                            }

                            ImageUtil.loadImageFromUri(this, selectedImageUri, imageViewPetPhoto, R.drawable.ic_pet_placeholder);
                            Toast.makeText(this, "Image selected successfully", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e(TAG, "Gallery selection failed or cancelled");
                        Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Camera Launcher
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Log.d(TAG, "Camera result code: " + result.getResultCode());
                    if (result.getResultCode() == RESULT_OK) {
                        selectedImageUri = cameraImageUri;
                        Log.d(TAG, "Camera URI: " + selectedImageUri);

                        if (selectedImageUri != null) {
                            ImageUtil.loadImageFromUri(this, selectedImageUri, imageViewPetPhoto, R.drawable.ic_pet_placeholder);
                            Toast.makeText(this, "Photo captured successfully", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e(TAG, "Camera capture failed or cancelled");
                        Toast.makeText(this, "Photo not captured", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void setupClickListeners() {
        imageViewBack.setOnClickListener(v -> finish());

        buttonGallery.setOnClickListener(v -> {
            Log.d(TAG, "Gallery button clicked");
            openGallery();
        });

        buttonCamera.setOnClickListener(v -> {
            Log.d(TAG, "Camera button clicked");
            openCamera();
        });

        buttonSavePet.setOnClickListener(v -> {
            if (isEditMode) {
                updatePet();
            } else {
                savePet();
            }
        });

        // Birthday DatePicker
        editTextBirthday.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Parse existing birthday if available
        String existingBirthday = editTextBirthday.getText().toString();
        if (!existingBirthday.isEmpty()) {
            try {
                String[] parts = existingBirthday.split("/");
                if (parts.length == 3) {
                    day = Integer.parseInt(parts[0]);
                    month = Integer.parseInt(parts[1]) - 1;
                    year = Integer.parseInt(parts[2]);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error parsing birthday: " + e.getMessage());
            }
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear);
                    editTextBirthday.setText(date);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void openGallery() {
        Log.d(TAG, "Opening gallery...");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Requesting READ_MEDIA_IMAGES permission");
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        PERMISSION_REQUEST_GALLERY);
            } else {
                Log.d(TAG, "Permission already granted, launching gallery");
                launchGallery();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Requesting READ_EXTERNAL_STORAGE permission");
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_GALLERY);
            } else {
                Log.d(TAG, "Permission already granted, launching gallery");
                launchGallery();
            }
        }
    }

    private void launchGallery() {
        try {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

            Log.d(TAG, "Launching gallery intent");
            galleryLauncher.launch(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error launching gallery: " + e.getMessage());
            Toast.makeText(this, "Could not open gallery", Toast.LENGTH_SHORT).show();
        }
    }

    private void openCamera() {
        Log.d(TAG, "Opening camera...");

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "Requesting CAMERA permission");
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    PERMISSION_REQUEST_CAMERA);
        } else {
            Log.d(TAG, "Camera permission granted, launching camera");
            launchCamera();
        }
    }

    private void launchCamera() {
        try {
            File photoFile = createImageFile();
            if (photoFile != null) {
                cameraImageUri = FileProvider.getUriForFile(this,
                        "com.suitexen.fluffly.fileprovider",
                        photoFile);

                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

                Log.d(TAG, "Launching camera intent with URI: " + cameraImageUri);
                cameraLauncher.launch(intent);
            }
        } catch (IOException e) {
            Log.e(TAG, "Error creating image file: " + e.getMessage());
            Toast.makeText(this, "Error opening camera", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String imageFileName = "PET_" + System.currentTimeMillis();
        File storageDir = getExternalFilesDir(null);

        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }

        File imageFile = File.createTempFile(imageFileName, ".jpg", storageDir);
        Log.d(TAG, "Image file created: " + imageFile.getAbsolutePath());
        return imageFile;
    }

    private void updatePet() {
        String name = editTextPetName.getText().toString().trim();
        String breed = editTextBreed.getText().toString().trim();
        String ageStr = editTextAge.getText().toString().trim();
        String gender = autoCompleteGender.getText().toString().trim();
        String birthday = editTextBirthday.getText().toString().trim();
        String weightStr = editTextWeight.getText().toString().trim();
        String weightUnit = autoCompleteWeightUnit.getText().toString().trim();
        String heightStr = editTextHeight.getText().toString().trim();
        String heightUnit = autoCompleteHeightUnit.getText().toString().trim();
        String colorMarkings = editTextColor.getText().toString().trim();
        String microchipId = editTextMicrochip.getText().toString().trim();

        // Validation - Required fields
        if (name.isEmpty()) {
            editTextPetName.setError("Pet name is required");
            editTextPetName.requestFocus();
            return;
        }

        if (breed.isEmpty()) {
            editTextBreed.setError("Breed is required");
            editTextBreed.requestFocus();
            return;
        }

        if (ageStr.isEmpty()) {
            editTextAge.setError("Age is required");
            editTextAge.requestFocus();
            return;
        }

        if (gender.isEmpty()) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedImageUri == null) {
            Toast.makeText(this, "Please add a pet photo", Toast.LENGTH_SHORT).show();
            return;
        }

        int age = Integer.parseInt(ageStr);

        // Get selected pet type
        String petType = "Dog";
        int selectedId = radioGroupPetType.getCheckedRadioButtonId();
        if (selectedId == R.id.radioButtonCat) {
            petType = "Cat";
        } else if (selectedId == R.id.radioButtonBird) {
            petType = "Bird";
        }

        // Update current pet object
        currentPet.setName(name);
        currentPet.setPetType(petType);
        currentPet.setBreed(breed);
        currentPet.setAge(age);
        currentPet.setGender(gender);
        currentPet.setImagePath(selectedImageUri.toString());
        currentPet.setBirthday(birthday);

        if (!weightStr.isEmpty()) {
            currentPet.setCurrentWeight(Double.parseDouble(weightStr));
            currentPet.setWeightUnit(weightUnit);
        }

        if (!heightStr.isEmpty()) {
            currentPet.setHeight(Double.parseDouble(heightStr));
            currentPet.setHeightUnit(heightUnit);
        }

        currentPet.setColorMarkings(colorMarkings);
        currentPet.setMicrochipId(microchipId);

        // Update in database
        petViewModel.update(currentPet);

        Log.d(TAG, "Pet updated: " + name + ", URI: " + selectedImageUri);

        // Set result and finish
        setResult(RESULT_OK);
        finish();
    }

    private void savePet() {
        String name = editTextPetName.getText().toString().trim();
        String breed = editTextBreed.getText().toString().trim();
        String ageStr = editTextAge.getText().toString().trim();
        String gender = autoCompleteGender.getText().toString().trim();
        String birthday = editTextBirthday.getText().toString().trim();
        String weightStr = editTextWeight.getText().toString().trim();
        String weightUnit = autoCompleteWeightUnit.getText().toString().trim();
        String heightStr = editTextHeight.getText().toString().trim();
        String heightUnit = autoCompleteHeightUnit.getText().toString().trim();
        String colorMarkings = editTextColor.getText().toString().trim();
        String microchipId = editTextMicrochip.getText().toString().trim();

        // Validation - Required fields
        if (name.isEmpty()) {
            editTextPetName.setError("Pet name is required");
            editTextPetName.requestFocus();
            return;
        }

        if (breed.isEmpty()) {
            editTextBreed.setError("Breed is required");
            editTextBreed.requestFocus();
            return;
        }

        if (ageStr.isEmpty()) {
            editTextAge.setError("Age is required");
            editTextAge.requestFocus();
            return;
        }

        if (gender.isEmpty()) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedImageUri == null) {
            Toast.makeText(this, "Please add a pet photo", Toast.LENGTH_SHORT).show();
            return;
        }

        int age = Integer.parseInt(ageStr);

        // Get selected pet type
        String petType = "Dog";
        int selectedId = radioGroupPetType.getCheckedRadioButtonId();
        if (selectedId == R.id.radioButtonCat) {
            petType = "Cat";
        } else if (selectedId == R.id.radioButtonBird) {
            petType = "Bird";
        }

        // Create Pet object
        Pet pet = new Pet(name, petType, breed, age, gender, selectedImageUri.toString());

        // Set additional fields
        pet.setBirthday(birthday);

        if (!weightStr.isEmpty()) {
            pet.setCurrentWeight(Double.parseDouble(weightStr));
            pet.setWeightUnit(weightUnit);
        }

        if (!heightStr.isEmpty()) {
            pet.setHeight(Double.parseDouble(heightStr));
            pet.setHeightUnit(heightUnit);
        }

        pet.setColorMarkings(colorMarkings);
        pet.setMicrochipId(microchipId);

        // Save to database
        petViewModel.insert(pet);

        Log.d(TAG, "Pet saved: " + name + ", URI: " + selectedImageUri);
        Toast.makeText(this, "Pet added successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        Log.d(TAG, "Permission result - Code: " + requestCode + ", Results: " +
                (grantResults.length > 0 ? grantResults[0] : "empty"));

        if (requestCode == PERMISSION_REQUEST_GALLERY) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Gallery permission granted");
                launchGallery();
            } else {
                Log.e(TAG, "Gallery permission denied");
                Toast.makeText(this, "Gallery permission is required to select photos",
                        Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == PERMISSION_REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Camera permission granted");
                launchCamera();
            } else {
                Log.e(TAG, "Camera permission denied");
                Toast.makeText(this, "Camera permission is required to take photos",
                        Toast.LENGTH_LONG).show();
            }
        }
    }
}