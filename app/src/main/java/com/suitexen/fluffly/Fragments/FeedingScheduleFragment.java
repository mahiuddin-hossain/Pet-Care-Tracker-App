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
import com.suitexen.fluffly.adapter.FeedingScheduleAdapter;
import com.suitexen.fluffly.data.entity.FeedingScheduleRecord;
import com.suitexen.fluffly.viewmodel.DailyRoutineViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FeedingScheduleFragment extends Fragment implements FeedingScheduleAdapter.OnFeedingClickListener {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAdd;
    private DailyRoutineViewModel viewModel;
    private FeedingScheduleAdapter adapter;
    private int petId;

    // Time Selection Variables
    private int selectedHour;
    private int selectedMinute;
    private TextView tvHourRef, tvMinuteRef, tvPeriodRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_feeding_schedule, container, false);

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
        recyclerView = view.findViewById(R.id.recyclerViewFeedingSchedule);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(DailyRoutineViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new FeedingScheduleAdapter(requireContext(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        // Pass null because we are Adding a NEW record
        fabAdd.setOnClickListener(v -> showBottomSheet(null));
    }

    private void observeData() {
        if (petId != -1) {
            viewModel.getFeedingSchedulesByPetId(petId).observe(getViewLifecycleOwner(), list -> {
                if (list != null && !list.isEmpty()) {
                    layoutEmptyState.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    adapter.setScheduleList(list);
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
        String lastRunDate = prefs.getString("last_feeding_reset_date", "");
        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (!todayDate.equals(lastRunDate)) {
            // Dates are different, meaning it's a new day!
            // 1. Update database to set all isFed = false
            if(petId != -1) {
                viewModel.resetDailyFeedingStatus(petId);
            }

            // 2. Save today as the last run date
            prefs.edit().putString("last_feeding_reset_date", todayDate).apply();

            // Optional: Show a small message or log
            // Toast.makeText(requireContext(), "New day! Routine reset.", Toast.LENGTH_SHORT).show();
        }
    }


    // ==========================================
    // BOTTOM SHEET LOGIC (ADD & EDIT)
    // ==========================================

    private void showBottomSheet(@Nullable FeedingScheduleRecord recordToEdit) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.bottom_sheet_add_feeding_schedule, null);

        // --- Init Views ---
        ImageView btnClose = sheetView.findViewById(R.id.btnClose);
        MaterialButton btnSave = sheetView.findViewById(R.id.btnSaveSchedule);
        TextView tvHeader = sheetView.findViewById(R.id.tvHeader);

        AutoCompleteTextView actvMealName = sheetView.findViewById(R.id.actvMealName);
        AutoCompleteTextView actvFoodType = sheetView.findViewById(R.id.actvFoodType);
        AutoCompleteTextView actvPortionUnit = sheetView.findViewById(R.id.actvPortionUnit);
        TextInputEditText etPortionAmount = sheetView.findViewById(R.id.etPortionAmount);

        LinearLayout layoutTimePicker = sheetView.findViewById(R.id.layoutTimePicker);
        tvHourRef = sheetView.findViewById(R.id.tvHour);
        tvMinuteRef = sheetView.findViewById(R.id.tvMinute);
        tvPeriodRef = sheetView.findViewById(R.id.tvPeriod);
        SwitchMaterial switchFed = sheetView.findViewById(R.id.switchFed);

        setupDropdowns(actvMealName, actvFoodType, actvPortionUnit);

        // --- Handle Edit vs Add Mode ---
        if (recordToEdit != null) {
            // EDIT MODE
            tvHeader.setText("Edit Feeding Schedule");
            btnSave.setText("Update Schedule");

            // Populate Fields
            // Use setText(..., false) so dropdown filter doesn't trigger
            actvMealName.setText(recordToEdit.getMealName(), false);
            actvFoodType.setText(recordToEdit.getFoodType(), false);

            // Parse Portion "1 cup" -> "1" and "cup"
            String[] portionParts = recordToEdit.getPortionSize().split(" ");
            if (portionParts.length >= 1) etPortionAmount.setText(portionParts[0]);
            if (portionParts.length >= 2) actvPortionUnit.setText(portionParts[1], false);

            switchFed.setChecked(recordToEdit.isFed());

            // Parse Time "07:30 AM" -> hour, minute
            parseTimeAndSetUI(recordToEdit.getTime());

        } else {
            // ADD MODE
            tvHeader.setText("Add Feeding Schedule");
            btnSave.setText("Save Feeding Task");

            Calendar cal = Calendar.getInstance();
            updateTimeUI(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
        }

        // --- Listeners ---
        btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());

        View.OnClickListener timeListener = v -> {
            TimePickerDialog picker = new TimePickerDialog(requireContext(),
                    (view, hourOfDay, minute) -> updateTimeUI(hourOfDay, minute),
                    selectedHour, selectedMinute, false);
            picker.show();
        };
        layoutTimePicker.setOnClickListener(timeListener);
        tvHourRef.setOnClickListener(timeListener);
        tvMinuteRef.setOnClickListener(timeListener);
        tvPeriodRef.setOnClickListener(timeListener);

        btnSave.setOnClickListener(v -> {
            String mealName = actvMealName.getText().toString().trim();
            String foodType = actvFoodType.getText().toString().trim();
            String amount = etPortionAmount.getText().toString().trim();
            String unit = actvPortionUnit.getText().toString().trim();

            if (mealName.isEmpty() || foodType.isEmpty() || amount.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String fullPortion = amount + " " + unit;
            String formattedTime = String.format(Locale.getDefault(), "%02d:%02d %s",
                    Integer.parseInt(tvHourRef.getText().toString()),
                    Integer.parseInt(tvMinuteRef.getText().toString()),
                    tvPeriodRef.getText().toString());

            FeedingScheduleRecord record;
            if (recordToEdit != null) {
                // Update Existing
                record = recordToEdit;
            } else {
                // Create New
                record = new FeedingScheduleRecord();
                record.setPetId(petId);
                record.setCreatedAt(System.currentTimeMillis());
            }

            record.setMealName(mealName);
            record.setTime(formattedTime);
            record.setFoodType(foodType);
            record.setPortionSize(fullPortion);
            record.setFed(switchFed.isChecked());

            if (recordToEdit != null) {
                viewModel.updateFeedingSchedule(record);
                Toast.makeText(requireContext(), "Updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                viewModel.insertFeedingSchedule(record);
                Toast.makeText(requireContext(), "Saved successfully", Toast.LENGTH_SHORT).show();
            }

            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.setContentView(sheetView);
        bottomSheetDialog.show();
    }

    private void setupDropdowns(AutoCompleteTextView meal, AutoCompleteTextView food, AutoCompleteTextView unit) {
        String[] meals = {"Breakfast", "Lunch", "Dinner", "Snack", "Treat"};
        meal.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, meals));

        String[] foods = {"Dry Food", "Wet Food", "Home-made", "Raw Food", "Supplements"};
        food.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, foods));

        String[] units = {"cup", "gram", "kg", "ml", "can", "scoop"};
        unit.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, units));
    }

    // Parses "07:30 PM" string back to integers for the UI and TimePicker
    private void parseTimeAndSetUI(String timeString) {
        try {
            // timeString format: "07:30 PM"
            String[] parts = timeString.split(" "); // ["07:30", "PM"]
            String[] timeParts = parts[0].split(":"); // ["07", "30"]

            int hour = Integer.parseInt(timeParts[0]);
            int minute = Integer.parseInt(timeParts[1]);
            String period = parts[1];

            // Convert back to 24h format for the TimePicker variable (selectedHour)
            int hour24 = hour;
            if (period.equalsIgnoreCase("PM") && hour != 12) {
                hour24 += 12;
            } else if (period.equalsIgnoreCase("AM") && hour == 12) {
                hour24 = 0;
            }

            updateTimeUI(hour24, minute);

        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to current time if parsing fails
            Calendar cal = Calendar.getInstance();
            updateTimeUI(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
        }
    }

    private void updateTimeUI(int hourOfDay, int minute) {
        selectedHour = hourOfDay;
        selectedMinute = minute;

        int hour12 = hourOfDay % 12;
        if (hour12 == 0) hour12 = 12;
        String period = (hourOfDay >= 12) ? "PM" : "AM";

        if (tvHourRef != null) {
            tvHourRef.setText(String.format(Locale.getDefault(), "%02d", hour12));
            tvMinuteRef.setText(String.format(Locale.getDefault(), "%02d", minute));
            tvPeriodRef.setText(period);
        }
    }

    // ================= Adapter Callbacks =================

    @Override
    public void onEditClick(FeedingScheduleRecord record) {
        // Now we pass the existing record to the same bottom sheet method!
        showBottomSheet(record);
    }

    @Override
    public void onDeleteClick(FeedingScheduleRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Schedule")
                .setMessage("Are you sure you want to remove " + record.getMealName() + "?")
                .setPositiveButton("Delete", (d, w) -> viewModel.deleteFeedingSchedule(record))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onStatusToggle(FeedingScheduleRecord record) {
        record.setFed(!record.isFed());
        viewModel.updateFeedingSchedule(record);
    }
}