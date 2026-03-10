package com.suitexen.fluffly.Fragments;

import android.app.DatePickerDialog;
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
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.adapter.WeightAdapter;
import com.suitexen.fluffly.data.entity.WeightRecord;
import com.suitexen.fluffly.viewmodel.HealthMedicalViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class WeightGrowthFragment extends Fragment implements WeightAdapter.OnWeightClickListener {

    private RecyclerView recyclerViewWeightGrowth;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAddWeight;
    private HealthMedicalViewModel viewModel;
    private WeightAdapter adapter;

    // Bottom Sheet Views
    private BottomSheetDialog bottomSheetDialog;
    private EditText etWeightValue, etNote;
    private TextView tvUnitKg, tvUnitLbs, tvSelectedDate, btnCancel;
    private ImageView btnIncreaseWeight, btnDecreaseWeight;
    private MaterialCardView cardDateSelector;
    private MaterialButton btnSaveWeight;

    // Logic Variables
    private Calendar selectedDate;
    private String currentUnit = "KG";

    // --- UPDATED: Dynamic Pet ID ---
    private int currentPetId = -1;

    // Edit Mode
    private boolean isEditMode = false;
    private WeightRecord editingRecord;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_weight_growth, container, false);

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
        setupClickListeners();
        observeData();

        return view;
    }

    private void initViews(View view) {
        recyclerViewWeightGrowth = view.findViewById(R.id.recyclerViewWeightGrowth);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAddWeight = view.findViewById(R.id.fabAddWeight);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(HealthMedicalViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new WeightAdapter(requireContext(), this);
        recyclerViewWeightGrowth.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewWeightGrowth.setAdapter(adapter);
    }

    private void setupClickListeners() {
        fabAddWeight.setOnClickListener(v -> showAddWeightBottomSheet());
    }

    private void observeData() {
        // --- UPDATED: Use dynamic ID ---
        viewModel.getWeightsByPetId(currentPetId).observe(getViewLifecycleOwner(), weightRecords -> {
            if (weightRecords != null && !weightRecords.isEmpty()) {
                layoutEmptyState.setVisibility(View.GONE);
                recyclerViewWeightGrowth.setVisibility(View.VISIBLE);
                adapter.setWeightList(weightRecords);
            } else {
                layoutEmptyState.setVisibility(View.VISIBLE);
                recyclerViewWeightGrowth.setVisibility(View.GONE);
            }
        });
    }

    // =========================================================================
    // Bottom Sheet Logic
    // =========================================================================

    private void showAddWeightBottomSheet() {
        isEditMode = false;
        editingRecord = null;
        showBottomSheet();
    }

    private void showEditWeightBottomSheet(WeightRecord record) {
        isEditMode = true;
        editingRecord = record;
        showBottomSheet();
        fillDataForEdit(record);
    }

    private void showBottomSheet() {
        bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View bottomSheetView = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_add_weight_growth, null);

        initBottomSheetViews(bottomSheetView);
        setupBottomSheetListeners();

        bottomSheetDialog.setContentView(bottomSheetView);
        bottomSheetDialog.show();
    }

    private void initBottomSheetViews(View view) {
        etWeightValue = view.findViewById(R.id.etWeightValue);
        etNote = view.findViewById(R.id.etNote);
        tvUnitKg = view.findViewById(R.id.tvUnitKg);
        tvUnitLbs = view.findViewById(R.id.tvUnitLbs);
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);
        btnCancel = view.findViewById(R.id.btnCancel);
        btnIncreaseWeight = view.findViewById(R.id.btnIncreaseWeight);
        btnDecreaseWeight = view.findViewById(R.id.btnDecreaseWeight);
        cardDateSelector = view.findViewById(R.id.cardDateSelector);
        btnSaveWeight = view.findViewById(R.id.btnSaveWeight);

        // Initialize Defaults
        selectedDate = Calendar.getInstance();
        updateDateText();

        // Default unit set to KG
        currentUnit = "KG";
        updateUnitUI();
    }

    private void setupBottomSheetListeners() {
        btnCancel.setOnClickListener(v -> bottomSheetDialog.dismiss());

        // Unit Toggles
        tvUnitKg.setOnClickListener(v -> {
            currentUnit = "KG";
            updateUnitUI();
        });

        tvUnitLbs.setOnClickListener(v -> {
            currentUnit = "LBS";
            updateUnitUI();
        });

        // Date Picker
        cardDateSelector.setOnClickListener(v -> showDatePicker());

        // Weight Increase/Decrease Logic
        btnIncreaseWeight.setOnClickListener(v -> adjustWeight(0.1));
        btnDecreaseWeight.setOnClickListener(v -> adjustWeight(-0.1));

        // Save
        btnSaveWeight.setOnClickListener(v -> saveWeightRecord());
    }

    private void updateUnitUI() {
        if (currentUnit.equals("KG")) {
            // Set KG Active
            tvUnitKg.setBackgroundResource(R.drawable.bg_toggle_selected);
            tvUnitKg.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));

            // Set LBS Inactive
            tvUnitLbs.setBackground(null);
            tvUnitLbs.setTextColor(Color.parseColor("#9E9E9E"));
        } else {
            // Set LBS Active
            tvUnitLbs.setBackgroundResource(R.drawable.bg_toggle_selected);
            tvUnitLbs.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));

            // Set KG Inactive
            tvUnitKg.setBackground(null);
            tvUnitKg.setTextColor(Color.parseColor("#9E9E9E"));
        }
    }

    private void adjustWeight(double amount) {
        String currentText = etWeightValue.getText().toString();
        double currentVal = 0.0;
        try {
            if (!currentText.isEmpty()) {
                currentVal = Double.parseDouble(currentText);
            }
        } catch (NumberFormatException e) {
            currentVal = 0.0;
        }

        double newVal = currentVal + amount;
        if (newVal < 0) newVal = 0;

        etWeightValue.setText(String.format(Locale.US, "%.1f", newVal));
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    updateDateText();
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateDateText() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        tvSelectedDate.setText(dateFormat.format(selectedDate.getTime()));
    }

    private void fillDataForEdit(WeightRecord record) {
        etWeightValue.setText(String.valueOf(record.getWeightValue()));
        currentUnit = record.getUnit();
        updateUnitUI();
        selectedDate.setTimeInMillis(record.getDate());
        updateDateText();
        if (record.getNote() != null) {
            etNote.setText(record.getNote());
        }
        btnSaveWeight.setText("Update Weight");
    }

    private void saveWeightRecord() {
        String weightStr = etWeightValue.getText().toString().trim();
        String note = etNote.getText().toString().trim();

        if (TextUtils.isEmpty(weightStr)) {
            Toast.makeText(requireContext(), "Please enter weight", Toast.LENGTH_SHORT).show();
            return;
        }

        double weightValue = Double.parseDouble(weightStr);

        if (isEditMode && editingRecord != null) {
            editingRecord.setWeightValue(weightValue);
            editingRecord.setUnit(currentUnit);
            editingRecord.setDate(selectedDate.getTimeInMillis());
            editingRecord.setNote(note);

            viewModel.updateWeight(editingRecord);
            Toast.makeText(requireContext(), "Record updated", Toast.LENGTH_SHORT).show();
        } else {
            // --- UPDATED: Use dynamic ID ---
            WeightRecord newRecord = new WeightRecord(
                    currentPetId,
                    selectedDate.getTimeInMillis(),
                    weightValue,
                    currentUnit,
                    note
            );

            viewModel.insertWeight(newRecord);
            Toast.makeText(requireContext(), "Record saved", Toast.LENGTH_SHORT).show();
        }

        bottomSheetDialog.dismiss();
    }

    // =========================================================================
    // Adapter Callbacks
    // =========================================================================

    @Override
    public void onEditClick(WeightRecord record) {
        showEditWeightBottomSheet(record);
    }

    @Override
    public void onDeleteClick(WeightRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this weight record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteWeight(record);
                    Toast.makeText(requireContext(), "Record deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}