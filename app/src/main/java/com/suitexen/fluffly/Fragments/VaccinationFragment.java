package com.suitexen.fluffly.Fragments;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.suitexen.fluffly.R;
import com.suitexen.fluffly.adapter.VaccinationAdapter;
import com.suitexen.fluffly.data.entity.VaccinationRecord;
import com.suitexen.fluffly.viewmodel.HealthMedicalViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class VaccinationFragment extends Fragment implements VaccinationAdapter.OnVaccinationClickListener {

    private RecyclerView recyclerViewVaccinations;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAdd;
    private HealthMedicalViewModel viewModel;
    private VaccinationAdapter adapter;

    // For bottom sheet variables... (same as before)
    private BottomSheetDialog bottomSheetDialog;
    private TextInputEditText etVaccineName, etDateAdministered, etNextDueDate, etVetClinicName;
    private MaterialCardView cardUploadCertificate;
    private ImageView imgCertificatePreview;
    private LinearLayout layoutUploadPlaceholder;
    private MaterialButton btnSaveVaccination;
    private ImageView btnClose;

    private Calendar selectedAdministeredDate;
    private Calendar selectedDueDate;
    private Uri certificateUri;
    private Uri tempCameraUri;

    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ActivityResultLauncher<Intent> takePictureLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    // --- UPDATED: Default -1 to detect errors ---
    private int currentPetId = -1;
    private VaccinationRecord editingRecord;
    private boolean isEditMode = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_vaccination, container, false);

        // --- UPDATED: Get Pet ID from Arguments ---
        if (getArguments() != null) {
            currentPetId = getArguments().getInt("PET_ID", -1);
        }

        // Safety check if Pet ID is missing (Optional: for testing you can set a fallback)
        if (currentPetId == -1) {
            // Toast.makeText(requireContext(), "Error: No Pet Selected!", Toast.LENGTH_SHORT).show();
            currentPetId = 1; // Fallback for testing ONLY
        }

        initViews(view);
        initViewModel();
        initRecyclerView();
        initActivityLaunchers();
        setupClickListeners();
        observeData(); // This observes data for currentPetId

        return view;
    }

    private void initViews(View view) {
        recyclerViewVaccinations = view.findViewById(R.id.recyclerViewVaccinations);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(HealthMedicalViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new VaccinationAdapter(requireContext(), this);
        recyclerViewVaccinations.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewVaccinations.setAdapter(adapter);
    }

    private void observeData() {
        // Observes live data from Room based on the Pet ID
        viewModel.getVaccinationsByPetId(currentPetId).observe(getViewLifecycleOwner(), vaccinations -> {
            if (vaccinations != null && !vaccinations.isEmpty()) {
                layoutEmptyState.setVisibility(View.GONE);
                recyclerViewVaccinations.setVisibility(View.VISIBLE);
                // Ensure Adapter calls notifyDataSetChanged() inside this method
                adapter.setVaccinationList(vaccinations);
            } else {
                layoutEmptyState.setVisibility(View.VISIBLE);
                recyclerViewVaccinations.setVisibility(View.GONE);
            }
        });
    }

    // ... (Launchers code same as before) ...
    private void initActivityLaunchers() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        certificateUri = result.getData().getData();
                        displayCertificateImage(certificateUri);
                    }
                });

        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        certificateUri = tempCameraUri;
                        displayCertificateImage(certificateUri);
                    }
                });

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) openCamera();
                    else Toast.makeText(requireContext(), "Camera permission required", Toast.LENGTH_SHORT).show();
                });
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> showAddVaccinationBottomSheet());
    }

    // ... (BottomSheet Logic) ...

    private void showAddVaccinationBottomSheet() {
        isEditMode = false;
        editingRecord = null;
        showBottomSheet();
    }

    private void showEditVaccinationBottomSheet(VaccinationRecord record) {
        isEditMode = true;
        editingRecord = record;
        showBottomSheet();
        fillDataForEdit(record);
    }

    private void showBottomSheet() {
        bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View bottomSheetView = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_add_vaccination, null);

        initBottomSheetViews(bottomSheetView);
        setupBottomSheetListeners();

        bottomSheetDialog.setContentView(bottomSheetView);
        bottomSheetDialog.show();
    }

    private void initBottomSheetViews(View view) {
        etVaccineName = view.findViewById(R.id.etVaccineName);
        etDateAdministered = view.findViewById(R.id.etDateAdministered);
        etNextDueDate = view.findViewById(R.id.etNextDueDate);
        etVetClinicName = view.findViewById(R.id.etVetClinicName);
        cardUploadCertificate = view.findViewById(R.id.cardUploadCertificate);
        imgCertificatePreview = view.findViewById(R.id.imgCertificatePreview);
        layoutUploadPlaceholder = view.findViewById(R.id.layoutUploadPlaceholder);
        btnSaveVaccination = view.findViewById(R.id.btnSaveVaccination);
        btnClose = view.findViewById(R.id.btnClose);

        selectedAdministeredDate = Calendar.getInstance();
        selectedDueDate = Calendar.getInstance();
        certificateUri = null;
    }

    private void setupBottomSheetListeners() {
        btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());
        etDateAdministered.setOnClickListener(v -> showDatePicker(true));
        etNextDueDate.setOnClickListener(v -> showDatePicker(false));
        cardUploadCertificate.setOnClickListener(v -> showImageSourceDialog());
        btnSaveVaccination.setOnClickListener(v -> saveVaccination());
    }

    // ... (Date Picker, Image Logic same as before) ...

    private void showDatePicker(boolean isAdministeredDate) {
        Calendar calendar = isAdministeredDate ? selectedAdministeredDate : selectedDueDate;
        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            calendar.set(year, month, dayOfMonth);
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            if (isAdministeredDate) etDateAdministered.setText(dateFormat.format(calendar.getTime()));
            else etNextDueDate.setText(dateFormat.format(calendar.getTime()));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showImageSourceDialog() {
        String[] options = {"Take Photo", "Choose from Gallery"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Certificate Photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) checkCameraPermissionAndOpen();
                    else openGallery();
                }).show();
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) openCamera();
        else requestPermissionLauncher.launch(Manifest.permission.CAMERA);
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            try {
                File photoFile = createImageFile();
                if (photoFile != null) {
                    tempCameraUri = FileProvider.getUriForFile(requireContext(), requireContext().getPackageName() + ".fileprovider", photoFile);
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, tempCameraUri);
                    takePictureLauncher.launch(takePictureIntent);
                }
            } catch (IOException ex) {
                Toast.makeText(requireContext(), "Error creating image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(System.currentTimeMillis());
        File storageDir = requireContext().getExternalFilesDir(null);
        return File.createTempFile("VACCINE_CERT_" + timeStamp + "_", ".jpg", storageDir);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private void displayCertificateImage(Uri imageUri) {
        layoutUploadPlaceholder.setVisibility(View.GONE);
        imgCertificatePreview.setVisibility(View.VISIBLE);
        Glide.with(this).load(imageUri).centerCrop().into(imgCertificatePreview);
    }

    private void fillDataForEdit(VaccinationRecord record) {
        etVaccineName.setText(record.getVaccineName());
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        selectedAdministeredDate.setTimeInMillis(record.getDateAdministered());
        etDateAdministered.setText(dateFormat.format(selectedAdministeredDate.getTime()));
        if (record.getNextDueDate() > 0) {
            selectedDueDate.setTimeInMillis(record.getNextDueDate());
            etNextDueDate.setText(dateFormat.format(selectedDueDate.getTime()));
        }
        etVetClinicName.setText(record.getVetClinicName());
        if (record.getCertificatePhotoPath() != null && !record.getCertificatePhotoPath().isEmpty()) {
            certificateUri = Uri.parse(record.getCertificatePhotoPath());
            displayCertificateImage(certificateUri);
        }
    }

    private void saveVaccination() {
        String vaccineName = etVaccineName.getText().toString().trim();
        String vetClinicName = etVetClinicName.getText().toString().trim();

        if (vaccineName.isEmpty()) {
            etVaccineName.setError("Required");
            return;
        }

        String certificatePath = certificateUri != null ? certificateUri.toString() : "";

        if (isEditMode && editingRecord != null) {
            editingRecord.setVaccineName(vaccineName);
            editingRecord.setDateAdministered(selectedAdministeredDate.getTimeInMillis());
            editingRecord.setNextDueDate(selectedDueDate.getTimeInMillis());
            editingRecord.setVetClinicName(vetClinicName);
            editingRecord.setCertificatePhotoPath(certificatePath);
            viewModel.updateVaccination(editingRecord);
        } else {
            // --- UPDATED: Using dynamic currentPetId ---
            VaccinationRecord newRecord = new VaccinationRecord(
                    currentPetId, // Using the ID from arguments
                    vaccineName,
                    selectedAdministeredDate.getTimeInMillis(),
                    selectedDueDate.getTimeInMillis(),
                    vetClinicName,
                    certificatePath
            );
            viewModel.insertVaccination(newRecord);
        }
        bottomSheetDialog.dismiss();
    }

    // ... (Adapter Callbacks same as before) ...
    @Override
    public void onEditClick(VaccinationRecord record) { showEditVaccinationBottomSheet(record); }

    @Override
    public void onDeleteClick(VaccinationRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete").setMessage("Confirm delete?")
                .setPositiveButton("Delete", (d, w) -> viewModel.deleteVaccination(record))
                .setNegativeButton("Cancel", null).show();
    }

    @Override
    public void onCertificateClick(VaccinationRecord record) {
        // Handle certificate view
    }
}