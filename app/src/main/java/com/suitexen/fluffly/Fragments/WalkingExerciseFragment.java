package com.suitexen.fluffly.Fragments;

import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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
import com.suitexen.fluffly.adapter.WalkingExerciseAdapter;
import com.suitexen.fluffly.data.entity.WalkingExerciseRecord;
import com.suitexen.fluffly.viewmodel.DailyRoutineViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class WalkingExerciseFragment extends Fragment implements WalkingExerciseAdapter.OnWalkingClickListener {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAdd;
    private DailyRoutineViewModel viewModel;
    private WalkingExerciseAdapter adapter;
    private int petId;

    // Time Selection Variables for Bottom Sheet
    private int selectedHour;
    private int selectedMinute;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_walking_exercise, container, false);

        if (getArguments() != null) {
            petId = getArguments().getInt("PET_ID", -1);
        }

        initViews(view);
        initViewModel();
        initRecyclerView();
        setupClickListeners();

        // Check for Daily Reset
        checkAndResetDailyRoutine();

        observeData();
        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewWalkingExercise);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(DailyRoutineViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new WalkingExerciseAdapter(requireContext(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> showBottomSheet(null));
    }

    private void observeData() {
        if (petId != -1) {
            viewModel.getWalkingExercisesByPetId(petId).observe(getViewLifecycleOwner(), list -> {
                if (list != null && !list.isEmpty()) {
                    layoutEmptyState.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.setExerciseList(list);
                } else {
                    layoutEmptyState.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                }
            });
        }
    }

    // ==========================================
    // DAILY RESET LOGIC
    // ==========================================
    private void checkAndResetDailyRoutine() {
        SharedPreferences prefs = requireContext().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String lastRunDate = prefs.getString("last_walking_reset_date", "");
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (!todayDate.equals(lastRunDate)) {
            if(petId != -1) {
                viewModel.resetDailyWalkingStatus(petId);
            }
            prefs.edit().putString("last_walking_reset_date", todayDate).apply();
        }
    }

    // ==========================================
    // BOTTOM SHEET LOGIC
    // ==========================================
    private void showBottomSheet(@Nullable WalkingExerciseRecord recordToEdit) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.bottom_sheet_add_walking, null);

        // --- Init Views ---
        TextView tvHeader = sheetView.findViewById(R.id.tvHeader);
        TextView tvCancel = sheetView.findViewById(R.id.tvCancel);
        MaterialButton btnSave = sheetView.findViewById(R.id.btnSaveActivity);

        AutoCompleteTextView actvActivityType = sheetView.findViewById(R.id.actvActivityType);
        TextInputEditText etStartTime = sheetView.findViewById(R.id.etStartTime);
        TextInputEditText etDuration = sheetView.findViewById(R.id.etDuration);
        TextInputEditText etDistance = sheetView.findViewById(R.id.etDistance);

        ChipGroup chipGroupActivity = sheetView.findViewById(R.id.chipGroupActivity);

        // --- Setup Dropdown & Chips ---
        String[] activities = {"Walking", "Running", "Playtime", "Training", "Hiking"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, activities);
        actvActivityType.setAdapter(adapter);

        // Chip Selection Logic
        chipGroupActivity.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                actvActivityType.setText(chip.getText().toString(), false);
            }
        });

        // --- Set Initial Data (Edit vs Add) ---
        if (recordToEdit != null) {
            // EDIT MODE
            tvHeader.setText("Edit Exercise");
            btnSave.setText("Update Activity");

            actvActivityType.setText(recordToEdit.getActivityType(), false);
            etStartTime.setText(recordToEdit.getStartTime());
            etDuration.setText(String.valueOf(recordToEdit.getDuration()));
            etDistance.setText(recordToEdit.getDistance());

            // Parse Time for Picker
            parseTimeForPicker(recordToEdit.getStartTime());

        } else {
            // ADD MODE
            tvHeader.setText("Add Exercise");
            Calendar cal = Calendar.getInstance();
            updateTimeUI(etStartTime, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
        }

        // --- Listeners ---
        tvCancel.setOnClickListener(v -> bottomSheetDialog.dismiss());

        // Time Picker
        etStartTime.setOnClickListener(v -> {
            TimePickerDialog picker = new TimePickerDialog(requireContext(),
                    (view, hourOfDay, minute) -> updateTimeUI(etStartTime, hourOfDay, minute),
                    selectedHour, selectedMinute, false);
            picker.show();
        });

        btnSave.setOnClickListener(v -> {
            String activity = actvActivityType.getText().toString().trim();
            String time = etStartTime.getText().toString().trim();
            String durationStr = etDuration.getText().toString().trim();
            String distance = etDistance.getText().toString().trim();

            if (activity.isEmpty() || durationStr.isEmpty()) {
                Toast.makeText(requireContext(), "Activity and Duration are required", Toast.LENGTH_SHORT).show();
                return;
            }

            WalkingExerciseRecord record;
            if (recordToEdit != null) {
                record = recordToEdit;
            } else {
                record = new WalkingExerciseRecord();
                record.setPetId(petId);
                record.setCreatedAt(System.currentTimeMillis());
            }

            record.setActivityType(activity);
            record.setStartTime(time);
            record.setDuration(Integer.parseInt(durationStr));
            record.setDistance(distance); // Optional

            if (recordToEdit != null) {
                viewModel.updateWalkingExercise(record);
                Toast.makeText(requireContext(), "Updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                viewModel.insertWalkingExercise(record);
                Toast.makeText(requireContext(), "Added successfully", Toast.LENGTH_SHORT).show();
            }
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.setContentView(sheetView);
        bottomSheetDialog.show();
    }

    private void updateTimeUI(TextInputEditText et, int hourOfDay, int minute) {
        selectedHour = hourOfDay;
        selectedMinute = minute;

        int hour12 = hourOfDay % 12;
        if (hour12 == 0) hour12 = 12;
        String period = (hourOfDay >= 12) ? "PM" : "AM";

        String formattedTime = String.format(Locale.getDefault(), "%02d:%02d %s", hour12, minute, period);
        et.setText(formattedTime);
    }

    private void parseTimeForPicker(String timeString) {
        try {
            String[] parts = timeString.split(" ");
            String[] timeParts = parts[0].split(":");
            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);
            String period = parts[1];

            if (period.equalsIgnoreCase("PM") && hour != 12) hour += 12;
            else if (period.equalsIgnoreCase("AM") && hour == 12) hour = 0;

            selectedHour = hour;
            selectedMinute = minute;
        } catch (Exception e) {
            Calendar cal = Calendar.getInstance();
            selectedHour = cal.get(Calendar.HOUR_OF_DAY);
            selectedMinute = cal.get(Calendar.MINUTE);
        }
    }

    // ================= Adapter Callbacks =================
    @Override
    public void onEditClick(WalkingExerciseRecord record) {
        showBottomSheet(record);
    }

    @Override
    public void onDeleteClick(WalkingExerciseRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Activity")
                .setMessage("Delete " + record.getActivityType() + "?")
                .setPositiveButton("Delete", (d, w) -> viewModel.deleteWalkingExercise(record))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onStatusToggle(WalkingExerciseRecord record) {
        // Updated via reference in adapter, now save to DB
        viewModel.updateWalkingExercise(record);
    }
}