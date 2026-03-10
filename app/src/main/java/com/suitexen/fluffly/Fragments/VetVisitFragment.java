package com.suitexen.fluffly.Fragments;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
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
import com.suitexen.fluffly.adapter.VetVisitAdapter;
import com.suitexen.fluffly.data.entity.VetVisitRecord;
import com.suitexen.fluffly.viewmodel.HealthMedicalViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class VetVisitFragment extends Fragment implements VetVisitAdapter.OnVetVisitClickListener {

    private RecyclerView recyclerViewVetVisits;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAddVetVisit;
    private HealthMedicalViewModel viewModel;
    private VetVisitAdapter adapter;

    // Bottom Sheet Elements
    private BottomSheetDialog bottomSheetDialog;
    private EditText etVetName, etDiagnosis;
    private TextView tvVisitDate, tvReason, tvCharCount, btnCancel;
    private FrameLayout layoutUploadPrescription;
    private LinearLayout layoutPlaceholder, layoutDateSelector, layoutReasonSelector;
    private ImageView imgPrescriptionPreview;
    private MaterialButton btnSaveRecord;

    // Logic Variables
    private Calendar selectedDate;
    private Uri prescriptionUri;
    private Uri tempCameraUri;

    // --- UPDATED: Dynamic Pet ID ---
    private int currentPetId = -1;

    private boolean isEditMode = false;
    private VetVisitRecord editingRecord;

    // Image Pickers
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ActivityResultLauncher<Intent> takePictureLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_vet_visit, container, false);

        // --- UPDATED: Receive Pet ID ---
        if (getArguments() != null) {
            currentPetId = getArguments().getInt("PET_ID", -1);
        }

        // Safety fallback
        if (currentPetId == -1) {
            currentPetId = 1;
        }

        initViews(view);
        initViewModel();
        initRecyclerView();
        initActivityLaunchers();
        setupClickListeners();
        observeData();

        return view;
    }

    private void initViews(View view) {
        recyclerViewVetVisits = view.findViewById(R.id.recyclerViewVetVisits);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAddVetVisit = view.findViewById(R.id.fabAddVetVisit);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(HealthMedicalViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new VetVisitAdapter(requireContext(), this);
        recyclerViewVetVisits.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewVetVisits.setAdapter(adapter);
    }

    private void initActivityLaunchers() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        prescriptionUri = result.getData().getData();
                        displayPrescriptionImage(prescriptionUri);
                    }
                });

        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        prescriptionUri = tempCameraUri;
                        displayPrescriptionImage(prescriptionUri);
                    }
                });

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) openCamera();
                    else Toast.makeText(requireContext(), "Permission needed", Toast.LENGTH_SHORT).show();
                });
    }

    private void setupClickListeners() {
        fabAddVetVisit.setOnClickListener(v -> showAddVisitBottomSheet());
    }

    private void observeData() {
        // --- UPDATED: Use dynamic currentPetId ---
        viewModel.getVetVisitsByPetId(currentPetId).observe(getViewLifecycleOwner(), records -> {
            if (records != null && !records.isEmpty()) {
                layoutEmptyState.setVisibility(View.GONE);
                recyclerViewVetVisits.setVisibility(View.VISIBLE);
                adapter.setVisitList(records);
            } else {
                layoutEmptyState.setVisibility(View.VISIBLE);
                recyclerViewVetVisits.setVisibility(View.GONE);
            }
        });
    }

    // =========================================================================
    // Bottom Sheet Logic
    // =========================================================================

    private void showAddVisitBottomSheet() {
        isEditMode = false;
        editingRecord = null;
        showBottomSheet();
    }

    private void showEditVisitBottomSheet(VetVisitRecord record) {
        isEditMode = true;
        editingRecord = record;
        showBottomSheet();
        fillDataForEdit(record);
    }

    private void showBottomSheet() {
        bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View bottomSheetView = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_add_vet_visit, null);

        initBottomSheetViews(bottomSheetView);
        setupBottomSheetListeners();

        bottomSheetDialog.setContentView(bottomSheetView);
        bottomSheetDialog.show();
    }

    private void initBottomSheetViews(View view) {
        etVetName = view.findViewById(R.id.etVetName);
        etDiagnosis = view.findViewById(R.id.etDiagnosis);
        tvVisitDate = view.findViewById(R.id.tvVisitDate);
        tvReason = view.findViewById(R.id.tvReason);
        tvCharCount = view.findViewById(R.id.tvCharCount);
        btnCancel = view.findViewById(R.id.btnCancel);
        layoutUploadPrescription = view.findViewById(R.id.layoutUploadPrescription);
        layoutPlaceholder = view.findViewById(R.id.layoutPlaceholder);
        imgPrescriptionPreview = view.findViewById(R.id.imgPrescriptionPreview);
        btnSaveRecord = view.findViewById(R.id.btnSaveRecord);
        layoutDateSelector = view.findViewById(R.id.layoutDateSelector);
        layoutReasonSelector = view.findViewById(R.id.layoutReasonSelector);

        selectedDate = Calendar.getInstance();
        prescriptionUri = null;
    }

    private void setupBottomSheetListeners() {
        btnCancel.setOnClickListener(v -> bottomSheetDialog.dismiss());

        layoutDateSelector.setOnClickListener(v -> showDatePicker());
        layoutReasonSelector.setOnClickListener(v -> showReasonDialog());
        layoutUploadPrescription.setOnClickListener(v -> showImageSourceDialog());

        // Character counter for diagnosis
        etDiagnosis.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvCharCount.setText(s.length() + "/500");
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnSaveRecord.setOnClickListener(v -> saveVetVisit());
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
                    tvVisitDate.setText(format.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showReasonDialog() {
        String[] reasons = {"Routine Checkup", "Vaccination", "Emergency", "Surgery", "Dental Cleaning", "Illness/Injury"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Select Reason")
                .setItems(reasons, (dialog, which) -> tvReason.setText(reasons[which]))
                .show();
    }

    private void showImageSourceDialog() {
        String[] options = {"Take Photo", "Choose from Gallery"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Prescription/Receipt")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) checkCameraPermissionAndOpen();
                    else openGallery();
                })
                .show();
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (photoFile != null) {
                tempCameraUri = FileProvider.getUriForFile(requireContext(),
                        requireContext().getPackageName() + ".fileprovider", photoFile);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, tempCameraUri);
                takePictureLauncher.launch(intent);
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis());
        File storageDir = requireContext().getExternalFilesDir(null);
        return File.createTempFile("VET_RX_" + timeStamp + "_", ".jpg", storageDir);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private void displayPrescriptionImage(Uri uri) {
        layoutPlaceholder.setVisibility(View.GONE);
        imgPrescriptionPreview.setVisibility(View.VISIBLE);
        Glide.with(this).load(uri).into(imgPrescriptionPreview);
    }

    private void fillDataForEdit(VetVisitRecord record) {
        etVetName.setText(record.getVetName());
        tvReason.setText(record.getReasonForVisit());
        etDiagnosis.setText(record.getDiagnosis());

        selectedDate.setTimeInMillis(record.getVisitDate());
        SimpleDateFormat format = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        tvVisitDate.setText(format.format(selectedDate.getTime()));

        if (record.getPrescriptionPhotoPath() != null && !record.getPrescriptionPhotoPath().isEmpty()) {
            prescriptionUri = Uri.parse(record.getPrescriptionPhotoPath());
            displayPrescriptionImage(prescriptionUri);
        }
    }

    private void saveVetVisit() {
        String vetName = etVetName.getText().toString().trim();
        String dateStr = tvVisitDate.getText().toString().trim();
        String reason = tvReason.getText().toString().trim();
        String diagnosis = etDiagnosis.getText().toString().trim();

        if (TextUtils.isEmpty(vetName)) {
            etVetName.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(dateStr)) {
            Toast.makeText(requireContext(), "Please select date", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(reason)) {
            Toast.makeText(requireContext(), "Please select reason", Toast.LENGTH_SHORT).show();
            return;
        }

        String photoPath = (prescriptionUri != null) ? prescriptionUri.toString() : "";

        if (isEditMode && editingRecord != null) {
            editingRecord.setVetName(vetName);
            editingRecord.setVisitDate(selectedDate.getTimeInMillis());
            editingRecord.setReasonForVisit(reason);
            editingRecord.setDiagnosis(diagnosis);
            editingRecord.setPrescriptionPhotoPath(photoPath);

            viewModel.updateVetVisit(editingRecord);
            Toast.makeText(requireContext(), "Visit updated", Toast.LENGTH_SHORT).show();
        } else {
            // --- UPDATED: Use dynamic ID for new records ---
            VetVisitRecord newRecord = new VetVisitRecord(
                    currentPetId, vetName, selectedDate.getTimeInMillis(),
                    reason, diagnosis, photoPath, 0.0
            );

            viewModel.insertVetVisit(newRecord);
            Toast.makeText(requireContext(), "Visit saved", Toast.LENGTH_SHORT).show();
        }

        bottomSheetDialog.dismiss();
    }

    // =========================================================================
    // Adapter Callbacks
    // =========================================================================

    @Override
    public void onEditClick(VetVisitRecord record) {
        showEditVisitBottomSheet(record);
    }

    @Override
    public void onDeleteClick(VetVisitRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Visit")
                .setMessage("Are you sure?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteVetVisit(record);
                    Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}