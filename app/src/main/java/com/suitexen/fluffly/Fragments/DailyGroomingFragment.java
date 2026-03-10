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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.adapter.DailyGroomingAdapter;
import com.suitexen.fluffly.data.entity.DailyGroomingRecord;
import com.suitexen.fluffly.viewmodel.DailyRoutineViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DailyGroomingFragment extends Fragment implements DailyGroomingAdapter.OnGroomingClickListener {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAdd;
    private DailyRoutineViewModel viewModel;
    private DailyGroomingAdapter adapter;
    private int petId;

    // Time Selection for BottomSheet
    private int selectedHour;
    private int selectedMinute;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_daily_grooming, container, false);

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
        recyclerView = view.findViewById(R.id.recyclerViewDailyGrooming);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(DailyRoutineViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new DailyGroomingAdapter(requireContext(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> showBottomSheet(null));
    }

    private void observeData() {
        if (petId != -1) {
            viewModel.getDailyGroomingsByPetId(petId).observe(getViewLifecycleOwner(), list -> {
                if (list != null && !list.isEmpty()) {
                    layoutEmptyState.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.setList(list);
                } else {
                    layoutEmptyState.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                }
            });
        }
    }

    private void checkAndResetDailyRoutine() {
        SharedPreferences prefs = requireContext().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        String lastRunDate = prefs.getString("last_grooming_reset_date", "");
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (!todayDate.equals(lastRunDate)) {
            if(petId != -1) viewModel.resetDailyGroomingStatus(petId);
            prefs.edit().putString("last_grooming_reset_date", todayDate).apply();
        }
    }

    // ================= BOTTOM SHEET LOGIC =================
    private void showBottomSheet(@Nullable DailyGroomingRecord recordToEdit) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.bottom_sheet_add_grooming, null);

        // Views
        TextView tvHeader = sheetView.findViewById(R.id.tvHeader);
        AutoCompleteTextView actvTaskName = sheetView.findViewById(R.id.actvTaskName);
        AutoCompleteTextView actvFrequency = sheetView.findViewById(R.id.actvFrequency);

        TextView tvHour = sheetView.findViewById(R.id.tvHour);
        TextView tvMinute = sheetView.findViewById(R.id.tvMinute);
        LinearLayout layoutTimePicker = sheetView.findViewById(R.id.layoutTimePicker);
        TextView btnAM = sheetView.findViewById(R.id.btnAM);
        TextView btnPM = sheetView.findViewById(R.id.btnPM);

        MaterialButton btnSave = sheetView.findViewById(R.id.btnSave);
        View btnClose = sheetView.findViewById(R.id.btnClose);

        // Dropdowns Setup
        String[] tasks = {"Teeth Brushing", "Brushing Fur", "Face Cleaning", "Ear Cleaning", "Nail Trimming"};
        actvTaskName.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, tasks));

        String[] frequencies = {"Daily", "Weekly", "Bi-Weekly", "Monthly"};
        actvFrequency.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, frequencies));

        // Time Picker Logic
        Runnable updateTimeUI = () -> {
            int hour12 = selectedHour % 12;
            if (hour12 == 0) hour12 = 12;
            String period = (selectedHour >= 12) ? "PM" : "AM";

            tvHour.setText(String.format(Locale.getDefault(), "%02d", hour12));
            tvMinute.setText(String.format(Locale.getDefault(), "%02d", selectedMinute));

            // Toggle AM/PM UI
            if ("AM".equals(period)) {
                btnAM.setBackgroundResource(R.drawable.bg_chip_green_light);
                btnAM.setTextColor(Color.BLACK);
                btnPM.setBackground(null);
                btnPM.setTextColor(Color.GRAY);
            } else {
                btnPM.setBackgroundResource(R.drawable.bg_chip_green_light);
                btnPM.setTextColor(Color.BLACK);
                btnAM.setBackground(null);
                btnAM.setTextColor(Color.GRAY);
            }
        };

        View.OnClickListener timeListener = v -> {
            TimePickerDialog picker = new TimePickerDialog(requireContext(),
                    (view, h, m) -> {
                        selectedHour = h;
                        selectedMinute = m;
                        updateTimeUI.run();
                    }, selectedHour, selectedMinute, false);
            picker.show();
        };

        layoutTimePicker.setOnClickListener(timeListener);
        tvHour.setOnClickListener(timeListener);
        tvMinute.setOnClickListener(timeListener);

        // Initial Data
        if (recordToEdit != null) {
            tvHeader.setText("Edit Grooming Task");
            actvTaskName.setText(recordToEdit.getTaskName(), false);
            actvFrequency.setText(recordToEdit.getFrequency(), false);

            // Parse Time
            try {
                String[] parts = recordToEdit.getReminder().split(" "); // "08:00 AM"
                String[] time = parts[0].split(":");
                int h = Integer.parseInt(time[0]);
                int m = Integer.parseInt(time[1]);
                String p = parts[1];

                if (p.equals("PM") && h != 12) h += 12;
                if (p.equals("AM") && h == 12) h = 0;

                selectedHour = h;
                selectedMinute = m;
            } catch (Exception e) {
                Calendar cal = Calendar.getInstance();
                selectedHour = cal.get(Calendar.HOUR_OF_DAY);
                selectedMinute = cal.get(Calendar.MINUTE);
            }
        } else {
            Calendar cal = Calendar.getInstance();
            selectedHour = cal.get(Calendar.HOUR_OF_DAY);
            selectedMinute = cal.get(Calendar.MINUTE);
        }
        updateTimeUI.run();

        // Save Action
        btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String task = actvTaskName.getText().toString().trim();
            String freq = actvFrequency.getText().toString().trim();

            if (task.isEmpty() || freq.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int hour12 = selectedHour % 12;
            if (hour12 == 0) hour12 = 12;
            String period = (selectedHour >= 12) ? "PM" : "AM";
            String reminder = String.format(Locale.getDefault(), "%02d:%02d %s", hour12, selectedMinute, period);

            DailyGroomingRecord record = (recordToEdit != null) ? recordToEdit : new DailyGroomingRecord();
            if (recordToEdit == null) {
                record.setPetId(petId);
                record.setCreatedAt(System.currentTimeMillis());
            }

            record.setTaskName(task);
            record.setFrequency(freq);
            record.setReminder(reminder);

            if (recordToEdit != null) {
                viewModel.updateDailyGrooming(record);
                Toast.makeText(requireContext(), "Task updated", Toast.LENGTH_SHORT).show();
            } else {
                viewModel.insertDailyGrooming(record);
                Toast.makeText(requireContext(), "Task added", Toast.LENGTH_SHORT).show();
            }
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.setContentView(sheetView);
        bottomSheetDialog.show();
    }

    @Override
    public void onEditClick(DailyGroomingRecord record) {
        showBottomSheet(record);
    }

    @Override
    public void onDeleteClick(DailyGroomingRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Task")
                .setMessage("Remove " + record.getTaskName() + "?")
                .setPositiveButton("Delete", (d, w) -> viewModel.deleteDailyGrooming(record))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onStatusToggle(DailyGroomingRecord record) {
        viewModel.updateDailyGrooming(record);
    }
}