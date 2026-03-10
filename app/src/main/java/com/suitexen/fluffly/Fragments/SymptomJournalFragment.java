package com.suitexen.fluffly.Fragments;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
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
import com.suitexen.fluffly.adapter.SymptomAdapter;
import com.suitexen.fluffly.data.entity.SymptomRecord;
import com.suitexen.fluffly.viewmodel.HealthMedicalViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class SymptomJournalFragment extends Fragment implements SymptomAdapter.OnSymptomClickListener {

    private RecyclerView recyclerViewSymptoms;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAddSymptom;
    private HealthMedicalViewModel viewModel;
    private SymptomAdapter adapter;

    // Bottom Sheet
    private BottomSheetDialog bottomSheetDialog;
    private MaterialCardView cardDateTimeSelector;
    private TextView tvSelectedDateTime, btnCancel;
    private EditText etSymptom, etNote;
    private ChipGroup chipGroupSymptoms;
    private Chip chipVomiting, chipLethargy, chipLimping;

    private FrameLayout layoutUploadEvidence;
    private LinearLayout layoutPlaceholder;
    private ImageView imgEvidencePreview;
    private MaterialButton btnSaveSymptom;

    // Duration Buttons
    private TextView btnDur1, btnDur2, btnDur3, btnDur4;
    private String selectedDuration = "< 1hr"; // Default

    // Logic Vars
    private Calendar selectedDateTime;
    private Uri evidenceUri;
    private Uri tempCameraUri;

    // --- UPDATED: Dynamic Pet ID ---
    private int currentPetId = -1;

    private boolean isEditMode = false;
    private SymptomRecord editingRecord;

    // Launchers
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ActivityResultLauncher<Intent> takePictureLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_symptom_journal, container, false);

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
        recyclerViewSymptoms = view.findViewById(R.id.recyclerViewSymptoms);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAddSymptom = view.findViewById(R.id.fabAddSymptom);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(HealthMedicalViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new SymptomAdapter(requireContext(), this);
        recyclerViewSymptoms.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewSymptoms.setAdapter(adapter);
    }

    private void initActivityLaunchers() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        evidenceUri = result.getData().getData();
                        displayEvidence(evidenceUri);
                    }
                });

        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        evidenceUri = tempCameraUri;
                        displayEvidence(evidenceUri);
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
        fabAddSymptom.setOnClickListener(v -> showAddSymptomBottomSheet());
    }

    private void observeData() {
        // --- UPDATED: Use dynamic ID ---
        viewModel.getSymptomsByPetId(currentPetId).observe(getViewLifecycleOwner(), records -> {
            if (records != null && !records.isEmpty()) {
                layoutEmptyState.setVisibility(View.GONE);
                recyclerViewSymptoms.setVisibility(View.VISIBLE);
                adapter.setSymptomList(records);
            } else {
                layoutEmptyState.setVisibility(View.VISIBLE);
                recyclerViewSymptoms.setVisibility(View.GONE);
            }
        });
    }

    // =========================================================================
    // Bottom Sheet Logic
    // =========================================================================

    private void showAddSymptomBottomSheet() {
        isEditMode = false;
        editingRecord = null;
        showBottomSheet();
    }

    private void showEditSymptomBottomSheet(SymptomRecord record) {
        isEditMode = true;
        editingRecord = record;
        showBottomSheet();
        fillDataForEdit(record);
    }

    private void showBottomSheet() {
        bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View bottomSheetView = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_add_symptom, null);

        initBottomSheetViews(bottomSheetView);
        setupBottomSheetListeners();

        bottomSheetDialog.setContentView(bottomSheetView);
        bottomSheetDialog.show();
    }

    private void initBottomSheetViews(View view) {
        cardDateTimeSelector = view.findViewById(R.id.cardDateTimeSelector);
        tvSelectedDateTime = view.findViewById(R.id.tvSelectedDateTime);
        etSymptom = view.findViewById(R.id.etSymptom);
        chipGroupSymptoms = view.findViewById(R.id.chipGroupSymptoms);

        // Chip Initialization (Fixed NullPointer)
        chipVomiting = view.findViewById(R.id.chipVomiting);
        chipLethargy = view.findViewById(R.id.chipLethargy);
        chipLimping = view.findViewById(R.id.chipLimping);

        etNote = view.findViewById(R.id.etNote);
        layoutUploadEvidence = view.findViewById(R.id.layoutUploadEvidence);
        layoutPlaceholder = view.findViewById(R.id.layoutPlaceholder);
        imgEvidencePreview = view.findViewById(R.id.imgEvidencePreview);
        btnSaveSymptom = view.findViewById(R.id.btnSaveSymptom);
        btnCancel = view.findViewById(R.id.btnCancel);

        btnDur1 = view.findViewById(R.id.btnDur1);
        btnDur2 = view.findViewById(R.id.btnDur2);
        btnDur3 = view.findViewById(R.id.btnDur3);
        btnDur4 = view.findViewById(R.id.btnDur4);

        selectedDateTime = Calendar.getInstance();
        updateDateTimeText();

        selectedDuration = "< 1hr";
        updateDurationUI();
        evidenceUri = null;
    }

    private void setupBottomSheetListeners() {
        btnCancel.setOnClickListener(v -> bottomSheetDialog.dismiss());
        cardDateTimeSelector.setOnClickListener(v -> showDateTimePicker());
        layoutUploadEvidence.setOnClickListener(v -> showImageSourceDialog());

        // Chip Listeners
        if (chipVomiting != null) {
            chipVomiting.setOnClickListener(v -> etSymptom.setText("Vomiting"));
        }
        if (chipLethargy != null) {
            chipLethargy.setOnClickListener(v -> etSymptom.setText("Lethargy"));
        }
        if (chipLimping != null) {
            chipLimping.setOnClickListener(v -> etSymptom.setText("Limping"));
        }

        // Duration Toggles
        btnDur1.setOnClickListener(v -> setDuration("< 1hr"));
        btnDur2.setOnClickListener(v -> setDuration("1-6hrs"));
        btnDur3.setOnClickListener(v -> setDuration("1 day"));
        btnDur4.setOnClickListener(v -> setDuration("Ongoing"));

        btnSaveSymptom.setOnClickListener(v -> saveSymptom());
    }

    private void setDuration(String duration) {
        selectedDuration = duration;
        updateDurationUI();
    }

    private void updateDurationUI() {
        resetToggle(btnDur1);
        resetToggle(btnDur2);
        resetToggle(btnDur3);
        resetToggle(btnDur4);

        if (selectedDuration.equals("< 1hr")) setToggleSelected(btnDur1);
        else if (selectedDuration.equals("1-6hrs")) setToggleSelected(btnDur2);
        else if (selectedDuration.equals("1 day")) setToggleSelected(btnDur3);
        else if (selectedDuration.equals("Ongoing")) setToggleSelected(btnDur4);
    }

    private void resetToggle(TextView btn) {
        btn.setBackgroundResource(R.drawable.bg_toggle_unselected);
        btn.setTextColor(Color.parseColor("#757575"));
    }

    private void setToggleSelected(TextView btn) {
        btn.setBackgroundResource(R.drawable.bg_toggle_selected_teal);
        btn.setTextColor(Color.parseColor("#212121"));
    }

    private void showDateTimePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedDateTime.set(Calendar.YEAR, year);
                    selectedDateTime.set(Calendar.MONTH, month);
                    selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    new TimePickerDialog(requireContext(), (tView, hourOfDay, minute) -> {
                        selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        selectedDateTime.set(Calendar.MINUTE, minute);
                        updateDateTimeText();
                    }, selectedDateTime.get(Calendar.HOUR_OF_DAY), selectedDateTime.get(Calendar.MINUTE), false).show();

                },
                selectedDateTime.get(Calendar.YEAR),
                selectedDateTime.get(Calendar.MONTH),
                selectedDateTime.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateDateTimeText() {
        SimpleDateFormat format = new SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault());
        tvSelectedDateTime.setText(format.format(selectedDateTime.getTime()));
    }

    private void showImageSourceDialog() {
        String[] options = {"Take Photo", "Choose from Gallery"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add Evidence")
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
        return File.createTempFile("SYMPTOM_" + timeStamp + "_", ".jpg", storageDir);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private void displayEvidence(Uri uri) {
        layoutPlaceholder.setVisibility(View.GONE);
        imgEvidencePreview.setVisibility(View.VISIBLE);
        Glide.with(this).load(uri).into(imgEvidencePreview);
    }

    private void fillDataForEdit(SymptomRecord record) {
        etSymptom.setText(record.getSymptom());
        etNote.setText(record.getObservationNote());

        selectedDuration = record.getDuration();
        updateDurationUI();

        selectedDateTime.setTimeInMillis(record.getDateTime());
        updateDateTimeText();

        if (record.getMediaPath() != null && !record.getMediaPath().isEmpty()) {
            evidenceUri = Uri.parse(record.getMediaPath());
            displayEvidence(evidenceUri);
        }
    }

    private void saveSymptom() {
        String symptom = etSymptom.getText().toString().trim();
        String note = etNote.getText().toString().trim();

        if (TextUtils.isEmpty(symptom)) {
            etSymptom.setError("Required");
            return;
        }

        String mediaPath = (evidenceUri != null) ? evidenceUri.toString() : "";

        if (isEditMode && editingRecord != null) {
            editingRecord.setSymptom(symptom);
            editingRecord.setDuration(selectedDuration);
            editingRecord.setDateTime(selectedDateTime.getTimeInMillis());
            editingRecord.setObservationNote(note);
            editingRecord.setMediaPath(mediaPath);

            viewModel.updateSymptom(editingRecord);
            Toast.makeText(requireContext(), "Updated", Toast.LENGTH_SHORT).show();
        } else {
            // --- UPDATED: Use dynamic ID ---
            SymptomRecord newRecord = new SymptomRecord(
                    currentPetId, selectedDateTime.getTimeInMillis(),
                    symptom, selectedDuration, note, mediaPath
            );
            viewModel.insertSymptom(newRecord);
            Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show();
        }
        bottomSheetDialog.dismiss();
    }

    @Override
    public void onEditClick(SymptomRecord record) {
        showEditSymptomBottomSheet(record);
    }

    @Override
    public void onDeleteClick(SymptomRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Entry")
                .setMessage("Are you sure?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteSymptom(record);
                    Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}