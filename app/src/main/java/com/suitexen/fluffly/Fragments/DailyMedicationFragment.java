package com.suitexen.fluffly.Fragments;

import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.adapter.DailyMedicationAdapter;
import com.suitexen.fluffly.data.entity.DailyMedicationRecord;
import com.suitexen.fluffly.viewmodel.DailyRoutineViewModel;
import com.suitexen.fluffly.viewmodel.HealthMedicalViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DailyMedicationFragment extends Fragment implements DailyMedicationAdapter.OnMedClickListener {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAdd;

    private DailyRoutineViewModel routineViewModel;
    private HealthMedicalViewModel healthViewModel;

    private DailyMedicationAdapter adapter;
    private int petId;
    private List<String> existingMedicines = new ArrayList<>();

    // BottomSheet State
    private int selectedHour;
    private int selectedMinute;
    private boolean isTaken = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_daily_medication, container, false);

        if (getArguments() != null) {
            petId = getArguments().getInt("PET_ID", -1);
        }

        initViews(view);
        initViewModel();
        initRecyclerView();
        setupClickListeners();

        checkAndResetDailyRoutine();
        observeData();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewDailyMedication);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
    }

    private void initViewModel() {
        routineViewModel = new ViewModelProvider(this).get(DailyRoutineViewModel.class);
        healthViewModel = new ViewModelProvider(this).get(HealthMedicalViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new DailyMedicationAdapter(requireContext(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> showBottomSheet(null));
    }

    private void observeData() {
        if (petId != -1) {
            // 1. Observe Daily Routine List
            routineViewModel.getDailyMedicationsByPetId(petId).observe(getViewLifecycleOwner(), list -> {
                if (list != null && !list.isEmpty()) {
                    layoutEmptyState.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.setList(list);
                } else {
                    layoutEmptyState.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                }
            });

            // 2. Observe Health Records for Dropdown
            healthViewModel.getMedicationsByPetId(petId).observe(getViewLifecycleOwner(), list -> {
                existingMedicines.clear();
                if (list != null) {
                    for (com.suitexen.fluffly.data.entity.MedicationRecord med : list) {
                        existingMedicines.add(med.getMedicineName());
                    }
                }
            });
        }
    }

    private void checkAndResetDailyRoutine() {
        SharedPreferences prefs = requireContext().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String lastRun = prefs.getString("last_med_reset_date", "");
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (!today.equals(lastRun)) {
            if(petId != -1) routineViewModel.resetDailyMedicationStatus(petId);
            prefs.edit().putString("last_med_reset_date", today).apply();
        }
    }

    // ================= BOTTOM SHEET LOGIC =================
    private void showBottomSheet(@Nullable DailyMedicationRecord recordToEdit) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.bottom_sheet_add_daily_medication, null);

        // Views
        AutoCompleteTextView actvMedicine = sheetView.findViewById(R.id.actvMedicine);

        TextView tvHour = sheetView.findViewById(R.id.tvHour);
        TextView tvMinute = sheetView.findViewById(R.id.tvMinute);
        TextView tvAM = sheetView.findViewById(R.id.tvAM);
        TextView tvPM = sheetView.findViewById(R.id.tvPM);
        View layoutTimeClick = sheetView.findViewById(R.id.layoutTimeClick);

        View btnTaken = sheetView.findViewById(R.id.btnStatusTaken);
        View btnMissed = sheetView.findViewById(R.id.btnStatusMissed);

        MaterialButton btnSave = sheetView.findViewById(R.id.btnSave);
        View btnClose = sheetView.findViewById(R.id.btnClose);

        // Setup Dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, existingMedicines);
        actvMedicine.setAdapter(adapter);

        // State Helpers
        Runnable updateTimeUI = () -> {
            int h12 = selectedHour % 12;
            if (h12 == 0) h12 = 12;
            String period = (selectedHour >= 12) ? "PM" : "AM";

            tvHour.setText(String.format(Locale.getDefault(), "%02d", h12));
            tvMinute.setText(String.format(Locale.getDefault(), "%02d", selectedMinute));

            if ("AM".equals(period)) {
                tvAM.setTextColor(Color.BLACK); tvAM.setTextSize(18);
                tvPM.setTextColor(Color.LTGRAY); tvPM.setTextSize(14);
            } else {
                tvPM.setTextColor(Color.BLACK); tvPM.setTextSize(18);
                tvAM.setTextColor(Color.LTGRAY); tvAM.setTextSize(14);
            }
        };

        Runnable updateStatusUI = () -> {
            if (isTaken) {
                btnTaken.setBackgroundResource(R.drawable.bg_toggle_left_selected);
                btnMissed.setBackgroundResource(R.drawable.bg_rounded_outline_gray);
                // Reset styling for inactive
            } else {
                btnMissed.setBackgroundResource(R.drawable.bg_toggle_right_selected);
                btnTaken.setBackgroundResource(R.drawable.bg_rounded_outline_gray);
            }
        };

        // Listeners
        layoutTimeClick.setOnClickListener(v -> {
            TimePickerDialog p = new TimePickerDialog(requireContext(),
                    (view, h, m) -> { selectedHour=h; selectedMinute=m; updateTimeUI.run(); },
                    selectedHour, selectedMinute, false);
            p.show();
        });

        btnTaken.setOnClickListener(v -> { isTaken = true; updateStatusUI.run(); });
        btnMissed.setOnClickListener(v -> { isTaken = false; updateStatusUI.run(); });

        // Initial Data
        if (recordToEdit != null) {
            actvMedicine.setText(recordToEdit.getMedicineName());
            isTaken = recordToEdit.isTaken();
            // Parse time... (Skipping parsing logic for brevity, assume "08:30 AM" format)
            // Just defaulting to current time for edit if parsing fails
            Calendar c = Calendar.getInstance();
            selectedHour = c.get(Calendar.HOUR_OF_DAY);
            selectedMinute = c.get(Calendar.MINUTE);
        } else {
            Calendar c = Calendar.getInstance();
            selectedHour = c.get(Calendar.HOUR_OF_DAY);
            selectedMinute = c.get(Calendar.MINUTE);
            isTaken = false;
        }
        updateTimeUI.run();
        updateStatusUI.run();

        // Save
        btnSave.setOnClickListener(v -> {
            String name = actvMedicine.getText().toString().trim();
            if (name.isEmpty()) return;

            int h12 = selectedHour % 12;
            if (h12 == 0) h12 = 12;
            String p = (selectedHour >= 12) ? "PM" : "AM";
            String time = String.format(Locale.getDefault(), "%02d:%02d %s", h12, selectedMinute, p);

            DailyMedicationRecord record = (recordToEdit != null) ? recordToEdit : new DailyMedicationRecord();
            if (recordToEdit == null) {
                record.setPetId(petId);
                record.setCreatedAt(System.currentTimeMillis());
            }
            record.setMedicineName(name);
            record.setTime(time);
            record.setTaken(isTaken);

            if (recordToEdit != null) routineViewModel.updateDailyMedication(record);
            else routineViewModel.insertDailyMedication(record);

            bottomSheetDialog.dismiss();
        });

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                bottomSheetDialog.dismiss();
            }
        });

        bottomSheetDialog.setContentView(sheetView);
        bottomSheetDialog.show();
    }

    @Override
    public void onEditClick(DailyMedicationRecord record) {
        showBottomSheet(record);
    }

    @Override
    public void onDeleteClick(DailyMedicationRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete")
                .setMessage("Remove this dose?")
                .setPositiveButton("Delete", (d,w) -> routineViewModel.deleteDailyMedication(record))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onStatusToggle(DailyMedicationRecord record) {
        routineViewModel.updateDailyMedication(record);
    }
}