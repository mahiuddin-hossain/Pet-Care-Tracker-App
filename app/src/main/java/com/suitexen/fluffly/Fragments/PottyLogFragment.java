package com.suitexen.fluffly.Fragments;

import android.app.TimePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.suitexen.fluffly.adapter.PottyLogAdapter;
import com.suitexen.fluffly.data.entity.PottyLogRecord;
import com.suitexen.fluffly.viewmodel.DailyRoutineViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

public class PottyLogFragment extends Fragment implements PottyLogAdapter.OnPottyClickListener {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAdd;
    private DailyRoutineViewModel viewModel;
    private PottyLogAdapter adapter;
    private int petId;

    // Bottom Sheet Variables
    private String selectedType = "Pee"; // Default
    private int selectedHour;
    private int selectedMinute;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_potty_log, container, false);

        if (getArguments() != null) {
            petId = getArguments().getInt("PET_ID", -1);
        }

        initViews(view);
        initViewModel();
        initRecyclerView();
        setupClickListeners();
        observeData();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewPottyLog);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(DailyRoutineViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new PottyLogAdapter(requireContext(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> showBottomSheet(null));
    }

    private void observeData() {
        if (petId != -1) {
            viewModel.getPottyLogsByPetId(petId).observe(getViewLifecycleOwner(), list -> {
                if (list != null && !list.isEmpty()) {
                    layoutEmptyState.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.setLogList(list);
                } else {
                    layoutEmptyState.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                }
            });
        }
    }

    // ==========================================
    // BOTTOM SHEET LOGIC
    // ==========================================

    private void showBottomSheet(@Nullable PottyLogRecord recordToEdit) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.bottom_sheet_add_potty_log, null);

        // --- Init Views ---
        TextView tvHeader = sheetView.findViewById(R.id.tvHeader);
        TextView tvSelectedTime = sheetView.findViewById(R.id.tvSelectedTime);
        TextView btnNow = sheetView.findViewById(R.id.btnNow);
        LinearLayout layoutTimeBox = sheetView.findViewById(R.id.layoutTimeBox);

        TextView btnTypePee = sheetView.findViewById(R.id.btnTypePee);
        TextView btnTypePoop = sheetView.findViewById(R.id.btnTypePoop);

        TextInputEditText etNote = sheetView.findViewById(R.id.etNote);
        MaterialButton btnSave = sheetView.findViewById(R.id.btnSaveLog);
        View btnClose = sheetView.findViewById(R.id.btnClose);

        // --- Set Initial Logic ---
        selectedType = "Pee"; // Reset
        updateTypeSelectionUI(btnTypePee, btnTypePoop);

        if (recordToEdit != null) {
            // Edit Mode
            tvHeader.setText("Edit Potty Log");
            btnSave.setText("Update Log");

            selectedType = recordToEdit.getType();
            updateTypeSelectionUI(btnTypePee, btnTypePoop);

            tvSelectedTime.setText(recordToEdit.getTime());
            parseTimeForPicker(recordToEdit.getTime());
            etNote.setText(recordToEdit.getNote());

        } else {
            // Add Mode
            Calendar cal = Calendar.getInstance();
            updateTimeUI(tvSelectedTime, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
        }

        // --- Listeners ---

        btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());

        // Time Picker
        layoutTimeBox.setOnClickListener(v -> {
            TimePickerDialog picker = new TimePickerDialog(requireContext(),
                    (view, hourOfDay, minute) -> updateTimeUI(tvSelectedTime, hourOfDay, minute),
                    selectedHour, selectedMinute, false);
            picker.show();
        });

        // "Now" Button
        btnNow.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            updateTimeUI(tvSelectedTime, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
        });

        // Toggle Type Listeners
        btnTypePee.setOnClickListener(v -> {
            selectedType = "Pee";
            updateTypeSelectionUI(btnTypePee, btnTypePoop);
        });

        btnTypePoop.setOnClickListener(v -> {
            selectedType = "Poop";
            updateTypeSelectionUI(btnTypePee, btnTypePoop);
        });

        // Save Button
        btnSave.setOnClickListener(v -> {
            String time = tvSelectedTime.getText().toString();
            String note = etNote.getText().toString().trim();

            PottyLogRecord record;
            if (recordToEdit != null) {
                record = recordToEdit;
            } else {
                record = new PottyLogRecord();
                record.setPetId(petId);
                record.setCreatedAt(System.currentTimeMillis());
            }

            record.setTime(time);
            record.setType(selectedType);
            record.setNote(note);

            if (recordToEdit != null) {
                viewModel.updatePottyLog(record);
                Toast.makeText(requireContext(), "Log updated", Toast.LENGTH_SHORT).show();
            } else {
                viewModel.insertPottyLog(record);
                Toast.makeText(requireContext(), "Log saved", Toast.LENGTH_SHORT).show();
            }
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.setContentView(sheetView);
        bottomSheetDialog.show();
    }

    // --- Helper Methods ---

    private void updateTypeSelectionUI(TextView btnPee, TextView btnPoop) {
        int selectedColor = Color.parseColor("#1DE9B6"); // Teal Accent
        int unselectedColor = Color.parseColor("#F5F5F5"); // Gray
        int selectedTextColor = Color.BLACK;
        int unselectedTextColor = Color.parseColor("#757575");

        if ("Pee".equals(selectedType)) {
            btnPee.setBackgroundColor(selectedColor);
            btnPee.setTextColor(selectedTextColor);
            btnPee.setTypeface(null, Typeface.BOLD);

            btnPoop.setBackgroundColor(unselectedColor);
            btnPoop.setTextColor(unselectedTextColor);
            btnPoop.setTypeface(null, Typeface.NORMAL);
        } else {
            btnPoop.setBackgroundColor(selectedColor);
            btnPoop.setTextColor(selectedTextColor);
            btnPoop.setTypeface(null, Typeface.BOLD);

            btnPee.setBackgroundColor(unselectedColor);
            btnPee.setTextColor(unselectedTextColor);
            btnPee.setTypeface(null, Typeface.NORMAL);
        }
    }

    private void updateTimeUI(TextView tv, int hourOfDay, int minute) {
        selectedHour = hourOfDay;
        selectedMinute = minute;
        int hour12 = hourOfDay % 12;
        if (hour12 == 0) hour12 = 12;
        String period = (hourOfDay >= 12) ? "PM" : "AM";
        tv.setText(String.format(Locale.getDefault(), "%02d:%02d %s", hour12, minute, period));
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
    public void onEditClick(PottyLogRecord record) {
        showBottomSheet(record);
    }

    @Override
    public void onDeleteClick(PottyLogRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Log")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (d, w) -> viewModel.deletePottyLog(record))
                .setNegativeButton("Cancel", null)
                .show();
    }
}