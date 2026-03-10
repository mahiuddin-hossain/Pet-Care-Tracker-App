package com.suitexen.fluffly.Fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.adapter.AllergyAdapter;
import com.suitexen.fluffly.data.entity.AllergyRecord;
import com.suitexen.fluffly.viewmodel.HealthMedicalViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class AllergiesFragment extends Fragment implements AllergyAdapter.OnAllergyClickListener {

    private RecyclerView recyclerViewAllergies;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAddAllergy;
    private HealthMedicalViewModel viewModel;
    private AllergyAdapter adapter;

    // Bottom Sheet Elements
    private BottomSheetDialog bottomSheetDialog;
    private EditText etAllergenName, etReactionDetails;
    private TextView tvAllergyType;
    private TextView btnLow, btnMedium, btnHigh;
    private LinearLayout layoutTypeSelector;
    private MaterialButton btnSaveAllergy;
    private ImageView btnClose;

    // Logic Variables
    private String currentSeverity = "Medium"; // Default

    // Dynamic Pet ID
    private int currentPetId = -1;

    private boolean isEditMode = false;
    private AllergyRecord editingRecord;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_allergies, container, false);

        // Receive Pet ID from Arguments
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
        setupClickListeners();
        observeData();

        return view;
    }

    private void initViews(View view) {
        recyclerViewAllergies = view.findViewById(R.id.recyclerViewAllergies);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAddAllergy = view.findViewById(R.id.fabAddAllergy);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(HealthMedicalViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new AllergyAdapter(requireContext(), this);
        recyclerViewAllergies.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewAllergies.setAdapter(adapter);
    }

    private void setupClickListeners() {
        fabAddAllergy.setOnClickListener(v -> showAddAllergyBottomSheet());
    }

    private void observeData() {
        // Use dynamic ID
        viewModel.getAllergiesByPetId(currentPetId).observe(getViewLifecycleOwner(), records -> {
            if (records != null && !records.isEmpty()) {
                layoutEmptyState.setVisibility(View.GONE);
                recyclerViewAllergies.setVisibility(View.VISIBLE);
                adapter.setAllergyList(records);
            } else {
                layoutEmptyState.setVisibility(View.VISIBLE);
                recyclerViewAllergies.setVisibility(View.GONE);
            }
        });
    }

    // =========================================================================
    // Bottom Sheet Logic
    // =========================================================================

    private void showAddAllergyBottomSheet() {
        isEditMode = false;
        editingRecord = null;
        showBottomSheet();
    }

    private void showEditAllergyBottomSheet(AllergyRecord record) {
        isEditMode = true;
        editingRecord = record;
        showBottomSheet();
        fillDataForEdit(record);
    }

    private void showBottomSheet() {
        bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View bottomSheetView = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_add_allergy, null);

        initBottomSheetViews(bottomSheetView);
        setupBottomSheetListeners();

        bottomSheetDialog.setContentView(bottomSheetView);
        bottomSheetDialog.show();
    }

    private void initBottomSheetViews(View view) {
        etAllergenName = view.findViewById(R.id.etAllergenName);
        etReactionDetails = view.findViewById(R.id.etReactionDetails);
        tvAllergyType = view.findViewById(R.id.tvAllergyType);
        layoutTypeSelector = view.findViewById(R.id.layoutTypeSelector);

        btnLow = view.findViewById(R.id.btnLow);
        btnMedium = view.findViewById(R.id.btnMedium);
        btnHigh = view.findViewById(R.id.btnHigh);

        btnSaveAllergy = view.findViewById(R.id.btnSaveAllergy);
        btnClose = view.findViewById(R.id.btnClose);

        // Default UI State
        currentSeverity = "Medium";
        updateSeverityUI();
    }

    private void setupBottomSheetListeners() {
        btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());

        // Type Selector
        layoutTypeSelector.setOnClickListener(v -> showTypeDialog());

        // Severity Toggles
        btnLow.setOnClickListener(v -> {
            currentSeverity = "Low";
            updateSeverityUI();
        });
        btnMedium.setOnClickListener(v -> {
            currentSeverity = "Medium";
            updateSeverityUI();
        });
        btnHigh.setOnClickListener(v -> {
            currentSeverity = "High";
            updateSeverityUI();
        });

        // Save
        btnSaveAllergy.setOnClickListener(v -> saveAllergy());
    }

    private void showTypeDialog() {
        String[] types = {"Food", "Environmental", "Medication", "Insect", "Other"};
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Select Allergy Type")
                .setItems(types, (dialog, which) -> tvAllergyType.setText(types[which]))
                .show();
    }

    private void updateSeverityUI() {
        resetToggle(btnLow);
        resetToggle(btnMedium);
        resetToggle(btnHigh);

        switch (currentSeverity) {
            case "Low":
                setToggleSelected(btnLow);
                break;
            case "Medium":
                setToggleSelected(btnMedium);
                break;
            case "High":
                setToggleSelected(btnHigh);
                break;
        }
    }

    private void resetToggle(TextView btn) {
        btn.setBackgroundResource(R.drawable.bg_toggle_unselected);
        btn.setTextColor(Color.parseColor("#90A4AE")); // Gray
    }

    private void setToggleSelected(TextView btn) {
        btn.setBackgroundResource(R.drawable.bg_toggle_selected_teal);
        btn.setTextColor(Color.parseColor("#212121")); // Dark
    }

    private void fillDataForEdit(AllergyRecord record) {
        etAllergenName.setText(record.getAllergenName());
        tvAllergyType.setText(record.getAllergyType());
        etReactionDetails.setText(record.getReactionDetails());

        currentSeverity = record.getSeverity();
        updateSeverityUI();
    }

    private void saveAllergy() {
        String name = etAllergenName.getText().toString().trim();
        String type = tvAllergyType.getText().toString().trim();
        String reaction = etReactionDetails.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etAllergenName.setError("Required");
            return;
        }
        if (TextUtils.isEmpty(type)) {
            Toast.makeText(requireContext(), "Select type", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isEditMode && editingRecord != null) {
            editingRecord.setAllergenName(name);
            editingRecord.setAllergyType(type);
            editingRecord.setSeverity(currentSeverity);
            editingRecord.setReactionDetails(reaction);

            viewModel.updateAllergy(editingRecord);
            Toast.makeText(requireContext(), "Updated", Toast.LENGTH_SHORT).show();
        } else {
            // --- FIXED CONSTRUCTOR CALL ---
            // Removed the extra 'treatment' parameter to match your Entity definition
            AllergyRecord newRecord = new AllergyRecord(
                    currentPetId, name, type, currentSeverity, reaction
            );
            viewModel.insertAllergy(newRecord);
            Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show();
        }

        bottomSheetDialog.dismiss();
    }

    // =========================================================================
    // Adapter Callbacks
    // =========================================================================

    @Override
    public void onEditClick(AllergyRecord record) {
        showEditAllergyBottomSheet(record);
    }

    @Override
    public void onDeleteClick(AllergyRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Allergy")
                .setMessage("Are you sure?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteAllergy(record);
                    Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}