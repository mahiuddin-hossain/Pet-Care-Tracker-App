package com.suitexen.fluffly.Fragments;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.adapter.MedicationAdapter;
import com.suitexen.fluffly.data.entity.MedicationRecord;
import com.suitexen.fluffly.viewmodel.HealthMedicalViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MedicationFragment extends Fragment {

    private HealthMedicalViewModel viewModel;
    private RecyclerView recyclerView;
    private MedicationAdapter adapter;
    private LinearLayout emptyStateLayout;
    private FloatingActionButton fabAddMedication;

    // --- UPDATED: Dynamic Pet ID ---
    private int currentPetId = -1;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // --- UPDATED: Receive Pet ID from Arguments ---
        if (getArguments() != null) {
            currentPetId = getArguments().getInt("PET_ID", -1);
        }

        // Safety fallback for testing
        if (currentPetId == -1) {
            currentPetId = 1;
        }

        return inflater.inflate(R.layout.fragment_medication, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(HealthMedicalViewModel.class);

        // Initialize views
        recyclerView = view.findViewById(R.id.recyclerViewMedications);
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout);
        fabAddMedication = view.findViewById(R.id.fabAddMedication);

        // Setup RecyclerView
        setupRecyclerView();

        // Setup FAB click listener
        fabAddMedication.setOnClickListener(v -> showAddMedicationDialog());

        // Observe medications
        observeMedications();
    }

    private void setupRecyclerView() {
        adapter = new MedicationAdapter(requireContext(), new MedicationAdapter.OnMedicationClickListener() {
            @Override
            public void onEditClick(MedicationRecord record) {
                showEditMedicationDialog(record);
            }

            @Override
            public void onDeleteClick(MedicationRecord record) {
                showDeleteConfirmationDialog(record);
            }

            @Override
            public void onItemClick(MedicationRecord record) {
                // Item click handled inside Adapter's onBindViewHolder via showDetailsDialog
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    private void observeMedications() {
        // --- UPDATED: Fetch data using dynamic petId ---
        viewModel.getMedicationsByPetId(currentPetId).observe(getViewLifecycleOwner(), medications -> {
            if (medications != null && !medications.isEmpty()) {
                recyclerView.setVisibility(View.VISIBLE);
                emptyStateLayout.setVisibility(View.GONE);
                // ListAdapter uses submitList
                adapter.submitList(medications);
            } else {
                recyclerView.setVisibility(View.GONE);
                emptyStateLayout.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showAddMedicationDialog() {
        // Pass the dynamic petId here
        AddMedicationBottomSheet bottomSheet = AddMedicationBottomSheet.newInstance(currentPetId);
        bottomSheet.show(getChildFragmentManager(), "AddMedicationBottomSheet");
    }

    private void showEditMedicationDialog(MedicationRecord record) {
        EditMedicationBottomSheet bottomSheet = EditMedicationBottomSheet.newInstance(record);
        bottomSheet.show(getChildFragmentManager(), "EditMedicationBottomSheet");
    }

    private void showDeleteConfirmationDialog(MedicationRecord record) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Medication")
                .setMessage("Are you sure you want to delete " + record.getMedicineName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteMedication(record);
                    Toast.makeText(requireContext(), "Medication deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ============================================================================
    // INNER CLASS: AddMedicationBottomSheet (Same logic, ensured dynamic ID usage)
    // ============================================================================

    public static class AddMedicationBottomSheet extends BottomSheetDialogFragment {
        // ... (Same variables as provided)
        private static final String ARG_PET_ID = "pet_id";
        private EditText etMedicineName, etDosage, etStartDate, etEndDate, etReminderTime, etInstruction;
        private Spinner spinnerFrequency;
        private MaterialButton btnSave;
        private HealthMedicalViewModel viewModel;
        private int petId;
        private Calendar startDateCalendar = Calendar.getInstance();
        private Calendar endDateCalendar = Calendar.getInstance();
        private Calendar reminderTimeCalendar = Calendar.getInstance();

        public static AddMedicationBottomSheet newInstance(int petId) {
            AddMedicationBottomSheet fragment = new AddMedicationBottomSheet();
            Bundle args = new Bundle();
            args.putInt(ARG_PET_ID, petId);
            fragment.setArguments(args);
            return fragment;
        }

        @Override
        public void onCreate(@Nullable Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            if (getArguments() != null) petId = getArguments().getInt(ARG_PET_ID);
            viewModel = new ViewModelProvider(requireActivity()).get(HealthMedicalViewModel.class);
        }

        @Nullable @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            return inflater.inflate(R.layout.bottom_sheet_add_medication, container, false);
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            initializeViews(view);
            setupFrequencySpinner();
            setupClickListeners();
        }

        private void initializeViews(View view) {
            etMedicineName = view.findViewById(R.id.etMedicineName);
            etDosage = view.findViewById(R.id.etDosage);
            spinnerFrequency = view.findViewById(R.id.spinnerFrequency);
            etStartDate = view.findViewById(R.id.etStartDate);
            etEndDate = view.findViewById(R.id.etEndDate);
            etReminderTime = view.findViewById(R.id.etReminderTime);
            etInstruction = view.findViewById(R.id.etInstruction);
            btnSave = view.findViewById(R.id.btnSaveMedication);
            view.findViewById(R.id.btnClose).setOnClickListener(v -> dismiss());
        }

        private void setupFrequencySpinner() {
            String[] frequencies = {"Daily", "1 time", "2 times", "3 times", "4 times", "Weekly", "As needed"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, frequencies);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerFrequency.setAdapter(adapter);
        }

        private void setupClickListeners() {
            etStartDate.setOnClickListener(v -> showDatePicker(true));
            etEndDate.setOnClickListener(v -> showDatePicker(false));
            etReminderTime.setOnClickListener(v -> showTimePicker());
            btnSave.setOnClickListener(v -> saveMedication());
        }

        private void showDatePicker(boolean isStartDate) {
            Calendar calendar = isStartDate ? startDateCalendar : endDateCalendar;
            new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                calendar.set(year, month, dayOfMonth);
                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
                if (isStartDate) etStartDate.setText(sdf.format(calendar.getTime()));
                else etEndDate.setText(sdf.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        }

        private void showTimePicker() {
            new TimePickerDialog(requireContext(), (view, hourOfDay, minute) -> {
                reminderTimeCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                reminderTimeCalendar.set(Calendar.MINUTE, minute);
                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.US);
                etReminderTime.setText(sdf.format(reminderTimeCalendar.getTime()));
            }, reminderTimeCalendar.get(Calendar.HOUR_OF_DAY), reminderTimeCalendar.get(Calendar.MINUTE), false).show();
        }

        private void saveMedication() {
            String medicineName = etMedicineName.getText().toString().trim();
            String dosage = etDosage.getText().toString().trim();

            if (TextUtils.isEmpty(medicineName)) { etMedicineName.setError("Required"); return; }
            if (TextUtils.isEmpty(dosage)) { etDosage.setError("Required"); return; }
            if (TextUtils.isEmpty(etStartDate.getText())) { Toast.makeText(getContext(), "Start Date Required", Toast.LENGTH_SHORT).show(); return; }
            if (TextUtils.isEmpty(etReminderTime.getText())) { Toast.makeText(getContext(), "Time Required", Toast.LENGTH_SHORT).show(); return; }

            MedicationRecord record = new MedicationRecord(
                    petId, // Using the dynamic ID
                    medicineName, dosage, spinnerFrequency.getSelectedItem().toString(),
                    startDateCalendar.getTimeInMillis(),
                    TextUtils.isEmpty(etEndDate.getText()) ? 0 : endDateCalendar.getTimeInMillis(),
                    reminderTimeCalendar.getTimeInMillis(),
                    etInstruction.getText().toString().trim()
            );
            viewModel.insertMedication(record);
            dismiss();
        }
    }

    // ============================================================================
    // INNER CLASS: EditMedicationBottomSheet (No major changes needed, just keeping structure)
    // ============================================================================
    public static class EditMedicationBottomSheet extends BottomSheetDialogFragment {
        // Same implementation as provided, works fine since it takes the record object directly.
        // Copy the EditMedicationBottomSheet code you provided here.
        private static final String ARG_MEDICATION = "medication";
        private EditText etMedicineName, etDosage, etStartDate, etEndDate, etReminderTime, etInstruction;
        private Spinner spinnerFrequency;
        private MaterialButton btnSave;
        private HealthMedicalViewModel viewModel;
        private MedicationRecord medicationRecord;
        private Calendar startDateCalendar = Calendar.getInstance();
        private Calendar endDateCalendar = Calendar.getInstance();
        private Calendar reminderTimeCalendar = Calendar.getInstance();

        public static EditMedicationBottomSheet newInstance(MedicationRecord record) {
            EditMedicationBottomSheet fragment = new EditMedicationBottomSheet();
            Bundle args = new Bundle();
            args.putSerializable(ARG_MEDICATION, (Serializable) record);
            fragment.setArguments(args);
            return fragment;
        }

        @Override
        public void onCreate(@Nullable Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            if (getArguments() != null) medicationRecord = (MedicationRecord) getArguments().getSerializable(ARG_MEDICATION);
            viewModel = new ViewModelProvider(requireActivity()).get(HealthMedicalViewModel.class);
        }

        @Nullable @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            return inflater.inflate(R.layout.bottom_sheet_add_medication, container, false);
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            initializeViews(view);
            setupFrequencySpinner();
            populateData();
            setupClickListeners();
        }

        private void initializeViews(View view) {
            etMedicineName = view.findViewById(R.id.etMedicineName);
            etDosage = view.findViewById(R.id.etDosage);
            spinnerFrequency = view.findViewById(R.id.spinnerFrequency);
            etStartDate = view.findViewById(R.id.etStartDate);
            etEndDate = view.findViewById(R.id.etEndDate);
            etReminderTime = view.findViewById(R.id.etReminderTime);
            etInstruction = view.findViewById(R.id.etInstruction);
            btnSave = view.findViewById(R.id.btnSaveMedication);
            view.findViewById(R.id.btnClose).setOnClickListener(v -> dismiss());
        }

        private void setupFrequencySpinner() {
            String[] frequencies = {"Daily", "1 time", "2 times", "3 times", "4 times", "Weekly", "As needed"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, frequencies);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerFrequency.setAdapter(adapter);
        }

        private void populateData() {
            if (medicationRecord == null) return;
            etMedicineName.setText(medicationRecord.getMedicineName());
            etDosage.setText(medicationRecord.getDosage());
            etInstruction.setText(medicationRecord.getInstruction());

            // Spinner logic
            String[] frequencies = {"Daily", "1 time", "2 times", "3 times", "4 times", "Weekly", "As needed"};
            for (int i = 0; i < frequencies.length; i++) {
                if (frequencies[i].equals(medicationRecord.getFrequency())) {
                    spinnerFrequency.setSelection(i);
                    break;
                }
            }

            SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
            startDateCalendar.setTimeInMillis(medicationRecord.getStartDate());
            etStartDate.setText(dateFormat.format(startDateCalendar.getTime()));
            if (medicationRecord.getEndDate() > 0) {
                endDateCalendar.setTimeInMillis(medicationRecord.getEndDate());
                etEndDate.setText(dateFormat.format(endDateCalendar.getTime()));
            }
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
            reminderTimeCalendar.setTimeInMillis(medicationRecord.getReminderTime());
            etReminderTime.setText(timeFormat.format(reminderTimeCalendar.getTime()));
        }

        private void setupClickListeners() {
            etStartDate.setOnClickListener(v -> showDatePicker(true));
            etEndDate.setOnClickListener(v -> showDatePicker(false));
            etReminderTime.setOnClickListener(v -> showTimePicker());
            btnSave.setOnClickListener(v -> updateMedication());
        }

        private void showDatePicker(boolean isStartDate) {
            Calendar calendar = isStartDate ? startDateCalendar : endDateCalendar;
            new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                calendar.set(year, month, dayOfMonth);
                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
                if (isStartDate) etStartDate.setText(sdf.format(calendar.getTime()));
                else etEndDate.setText(sdf.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        }

        private void showTimePicker() {
            new TimePickerDialog(requireContext(), (view, hourOfDay, minute) -> {
                reminderTimeCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                reminderTimeCalendar.set(Calendar.MINUTE, minute);
                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.US);
                etReminderTime.setText(sdf.format(reminderTimeCalendar.getTime()));
            }, reminderTimeCalendar.get(Calendar.HOUR_OF_DAY), reminderTimeCalendar.get(Calendar.MINUTE), false).show();
        }

        private void updateMedication() {
            if (TextUtils.isEmpty(etMedicineName.getText())) { etMedicineName.setError("Required"); return; }

            medicationRecord.setMedicineName(etMedicineName.getText().toString().trim());
            medicationRecord.setDosage(etDosage.getText().toString().trim());
            medicationRecord.setFrequency(spinnerFrequency.getSelectedItem().toString());
            medicationRecord.setStartDate(startDateCalendar.getTimeInMillis());
            medicationRecord.setEndDate(TextUtils.isEmpty(etEndDate.getText()) ? 0 : endDateCalendar.getTimeInMillis());
            medicationRecord.setReminderTime(reminderTimeCalendar.getTimeInMillis());
            medicationRecord.setInstruction(etInstruction.getText().toString().trim());

            viewModel.updateMedication(medicationRecord);
            dismiss();
        }
    }
}