package com.suitexen.fluffly.Fragments;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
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
import com.suitexen.fluffly.adapter.EventListAdapter;
import com.suitexen.fluffly.data.entity.EventRecord;
import com.suitexen.fluffly.viewmodel.EventViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEventFragment extends Fragment {

    private EventViewModel eventViewModel;
    private RecyclerView rvEventList;
    private EventListAdapter adapter;
    private FloatingActionButton fabAddEvent;
    private int petId;

    // Default selection
    private String selectedEventType = "Health";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            petId = getArguments().getInt("PET_ID", -1);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_event, container, false);

        eventViewModel = new ViewModelProvider(this).get(EventViewModel.class);
        rvEventList = view.findViewById(R.id.rvEventList);
        fabAddEvent = view.findViewById(R.id.fabAddEvent);

        rvEventList.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new EventListAdapter();
        rvEventList.setAdapter(adapter);

        // Handle Edit/Delete
        adapter.setOnEventActionListener(new EventListAdapter.OnEventActionListener() {
            @Override
            public void onEdit(EventRecord event) {
                showAddEventBottomSheet(event);
            }

            @Override
            public void onDelete(EventRecord event) {
                showDeleteConfirmationDialog(event);
            }
        });

        if (petId != -1) {
            eventViewModel.getEventsForPet(petId).observe(getViewLifecycleOwner(), events -> {
                adapter.setEvents(events);
                // Optional: handle empty state visibility here
            });
        }

        fabAddEvent.setOnClickListener(v -> showAddEventBottomSheet(null));

        return view;
    }

    private void showAddEventBottomSheet(@Nullable EventRecord eventToEdit) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View sheetView = LayoutInflater.from(getContext()).inflate(R.layout.bottom_sheet_add_event, null);
        bottomSheetDialog.setContentView(sheetView);

        // Views
        LinearLayout typeHealth = sheetView.findViewById(R.id.typeHealth);
        LinearLayout typeRoutine = sheetView.findViewById(R.id.typeRoutine);
        LinearLayout typeExpense = sheetView.findViewById(R.id.typeExpense);
        LinearLayout typeCustom = sheetView.findViewById(R.id.typeCustom);

        View checkHealth = sheetView.findViewById(R.id.checkHealth);
        View checkRoutine = sheetView.findViewById(R.id.checkRoutine);
        View checkExpense = sheetView.findViewById(R.id.checkExpense);
        View checkCustom = sheetView.findViewById(R.id.checkCustom);

        TextInputEditText etTitle = sheetView.findViewById(R.id.etEventTitle);
        TextInputEditText etNotes = sheetView.findViewById(R.id.etNotes);
        TextView tvSelectedTime = sheetView.findViewById(R.id.tvSelectedTime);
        TextView tvCurrentDate = sheetView.findViewById(R.id.tvCurrentDate);
        SwitchMaterial switchReminder = sheetView.findViewById(R.id.switchReminder);
        MaterialButton btnSave = sheetView.findViewById(R.id.btnSaveEvent);
        TextView btnCancel = sheetView.findViewById(R.id.btnCancel);

        // Calendar to hold Date & Time selection
        final Calendar selectedCal = Calendar.getInstance();

        // 1. SETUP TYPE SELECTION
        View.OnClickListener typeClickListener = v -> {
            checkHealth.setVisibility(View.INVISIBLE);
            checkRoutine.setVisibility(View.INVISIBLE);
            checkExpense.setVisibility(View.INVISIBLE);
            checkCustom.setVisibility(View.INVISIBLE);

            int id = v.getId();
            if (id == R.id.typeHealth) {
                selectedEventType = "Health";
                checkHealth.setVisibility(View.VISIBLE);
            } else if (id == R.id.typeRoutine) {
                selectedEventType = "Routine";
                checkRoutine.setVisibility(View.VISIBLE);
            } else if (id == R.id.typeExpense) {
                selectedEventType = "Expense";
                checkExpense.setVisibility(View.VISIBLE);
            } else if (id == R.id.typeCustom) {
                selectedEventType = "Custom";
                checkCustom.setVisibility(View.VISIBLE);
            }
        };

        typeHealth.setOnClickListener(typeClickListener);
        typeRoutine.setOnClickListener(typeClickListener);
        typeExpense.setOnClickListener(typeClickListener);
        typeCustom.setOnClickListener(typeClickListener);

        // 2. PRE-FILL DATA IF EDIT MODE
        if (eventToEdit != null) {
            btnSave.setText("Update Event");
            etTitle.setText(eventToEdit.getEventTitle());
            etNotes.setText(eventToEdit.getEventDescription());
            switchReminder.setChecked(eventToEdit.isHasReminder());

            // Set Calendar to saved date/time
            selectedCal.setTimeInMillis(eventToEdit.getEventDate());
            // Need to parse saved time string to update hour/minute in calendar for consistency
            try {
                SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                java.util.Date d = timeFormat.parse(eventToEdit.getEventTime());
                if (d != null) {
                    Calendar temp = Calendar.getInstance();
                    temp.setTime(d);
                    selectedCal.set(Calendar.HOUR_OF_DAY, temp.get(Calendar.HOUR_OF_DAY));
                    selectedCal.set(Calendar.MINUTE, temp.get(Calendar.MINUTE));
                }
            } catch (Exception e) { e.printStackTrace(); }

            // Set UI Type
            switch (eventToEdit.getEventType()) {
                case "Health": typeHealth.performClick(); break;
                case "Routine": typeRoutine.performClick(); break;
                case "Expense": typeExpense.performClick(); break;
                case "Custom": typeCustom.performClick(); break;
            }
        } else {
            // New Event defaults
            typeHealth.performClick();
        }

        // Update Date/Time Text views initially
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        tvCurrentDate.setText(dateFormat.format(selectedCal.getTime()));
        tvSelectedTime.setText(timeFormat.format(selectedCal.getTime()));

        // 3. DATE PICKER
        tvCurrentDate.setOnClickListener(v -> {
            new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                selectedCal.set(Calendar.YEAR, year);
                selectedCal.set(Calendar.MONTH, month);
                selectedCal.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                tvCurrentDate.setText(dateFormat.format(selectedCal.getTime()));
            }, selectedCal.get(Calendar.YEAR), selectedCal.get(Calendar.MONTH), selectedCal.get(Calendar.DAY_OF_MONTH)).show();
        });

        // 4. TIME PICKER
        tvSelectedTime.setOnClickListener(v -> {
            new TimePickerDialog(getContext(), (view, hourOfDay, min) -> {
                selectedCal.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selectedCal.set(Calendar.MINUTE, min);
                tvSelectedTime.setText(timeFormat.format(selectedCal.getTime()));
            }, selectedCal.get(Calendar.HOUR_OF_DAY), selectedCal.get(Calendar.MINUTE), false).show();
        });

        // 5. SAVE BUTTON
        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            if (TextUtils.isEmpty(title)) {
                etTitle.setError("Title required");
                return;
            }

            EventRecord event;
            if (eventToEdit != null) {
                event = eventToEdit;
            } else {
                event = new EventRecord();
                event.setPetId(petId);
                event.setCreatedAt(System.currentTimeMillis());
            }

            event.setEventTitle(title);
            event.setEventType(selectedEventType);
            event.setEventDescription(etNotes.getText().toString());

            // Set Date and Time
            event.setEventDate(selectedCal.getTimeInMillis());
            event.setEventTime(tvSelectedTime.getText().toString());

            event.setHasReminder(switchReminder.isChecked());

            if (eventToEdit != null) {
                eventViewModel.updateEvent(event);
                Toast.makeText(getContext(), "Event Updated!", Toast.LENGTH_SHORT).show();
            } else {
                eventViewModel.insertEvent(event);
                Toast.makeText(getContext(), "Event Saved!", Toast.LENGTH_SHORT).show();
            }
            bottomSheetDialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> bottomSheetDialog.dismiss());
        bottomSheetDialog.show();
    }

    private void showDeleteConfirmationDialog(EventRecord event) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Event")
                .setMessage("Are you sure to delete this event?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    eventViewModel.deleteEvent(event);
                    Toast.makeText(getContext(), "Event Deleted!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}