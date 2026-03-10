package com.suitexen.fluffly.Fragments;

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
import com.suitexen.fluffly.adapter.PlaytimeAdapter;
import com.suitexen.fluffly.data.entity.PlaytimeRecord;
import com.suitexen.fluffly.viewmodel.DailyRoutineViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class PlaytimeFragment extends Fragment implements PlaytimeAdapter.OnPlaytimeClickListener {

    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;
    private FloatingActionButton fabAdd;
    private DailyRoutineViewModel viewModel;
    private PlaytimeAdapter adapter;
    private int petId;

    // Bottom Sheet State
    private int currentHours = 0;
    private int currentMinutes = 30;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_playtime, container, false);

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
        recyclerView = view.findViewById(R.id.recyclerViewPlaytime);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        fabAdd = view.findViewById(R.id.fabAdd);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(DailyRoutineViewModel.class);
    }

    private void initRecyclerView() {
        adapter = new PlaytimeAdapter(requireContext(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> showBottomSheet(null));
    }

    private void observeData() {
        if (petId != -1) {
            viewModel.getPlaytimesByPetId(petId).observe(getViewLifecycleOwner(), list -> {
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

    // ================= BOTTOM SHEET LOGIC =================
    private void showBottomSheet(@Nullable PlaytimeRecord recordToEdit) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View sheetView = LayoutInflater.from(requireContext()).inflate(R.layout.bottom_sheet_add_playtime, null);

        // Views
        TextView tvHeader = sheetView.findViewById(R.id.tvHeader);
        TextView tvCancel = sheetView.findViewById(R.id.tvCancel);
        MaterialButton btnSave = sheetView.findViewById(R.id.btnSave);

        ChipGroup chipGroup = sheetView.findViewById(R.id.chipGroupActivity);
        TextInputLayout tilCustom = sheetView.findViewById(R.id.tilCustomActivity);
        TextInputEditText etCustom = sheetView.findViewById(R.id.etCustomActivity);

        TextView tvDurationHour = sheetView.findViewById(R.id.tvDurationHour);
        TextView tvDurationMin = sheetView.findViewById(R.id.tvDurationMin);

        View btnHourUp = sheetView.findViewById(R.id.btnHourUp);
        View btnHourDown = sheetView.findViewById(R.id.btnHourDown);
        View btnMinUp = sheetView.findViewById(R.id.btnMinUp);
        View btnMinDown = sheetView.findViewById(R.id.btnMinDown);

        TextInputEditText etNotes = sheetView.findViewById(R.id.etNotes);

        // Logic for Custom Input Visibility
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipCustom) {
                tilCustom.setVisibility(View.VISIBLE);
            } else {
                tilCustom.setVisibility(View.GONE);
            }
        });

        // Duration Helpers
        Runnable updateDurationUI = () -> {
            tvDurationHour.setText(String.format(Locale.getDefault(), "%02d", currentHours));
            tvDurationMin.setText(String.format(Locale.getDefault(), "%02d", currentMinutes));
        };

        // Listeners for Up/Down
        btnHourUp.setOnClickListener(v -> {
            if (currentHours < 12) currentHours++;
            updateDurationUI.run();
        });
        btnHourDown.setOnClickListener(v -> {
            if (currentHours > 0) currentHours--;
            updateDurationUI.run();
        });
        btnMinUp.setOnClickListener(v -> {
            if (currentMinutes < 55) currentMinutes += 5;
            else currentMinutes = 0; // Loop or clamp
            updateDurationUI.run();
        });
        btnMinDown.setOnClickListener(v -> {
            if (currentMinutes >= 5) currentMinutes -= 5;
            else currentMinutes = 55;
            updateDurationUI.run();
        });


        // Initialize Data
        if (recordToEdit != null) {
            tvHeader.setText("Edit Playtime");
            btnSave.setText("Update Playtime");

            // Set Activity
            String activity = recordToEdit.getActivity();
            // Try to match standard chips
            boolean isStandard = false;
            for (int i = 0; i < chipGroup.getChildCount(); i++) {
                Chip chip = (Chip) chipGroup.getChildAt(i);
                if (chip.getText().toString().equalsIgnoreCase(activity)) {
                    chip.setChecked(true);
                    isStandard = true;
                    break;
                }
            }
            if (!isStandard) {
                chipGroup.check(R.id.chipCustom);
                etCustom.setText(activity);
            }

            // Set Duration
            currentHours = recordToEdit.getTimeSpent() / 60;
            currentMinutes = recordToEdit.getTimeSpent() % 60;

            etNotes.setText(recordToEdit.getNotes());
        } else {
            // Defaults
            currentHours = 0;
            currentMinutes = 30;
        }
        updateDurationUI.run();


        // Save Logic
        tvCancel.setOnClickListener(v -> bottomSheetDialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String activity = "";
            int checkedId = chipGroup.getCheckedChipId();
            if (checkedId == R.id.chipCustom) {
                activity = etCustom.getText().toString().trim();
                if (activity.isEmpty()) {
                    etCustom.setError("Please enter activity");
                    return;
                }
            } else if (checkedId != -1) {
                Chip chip = sheetView.findViewById(checkedId);
                activity = chip.getText().toString();
            } else {
                Toast.makeText(requireContext(), "Select an activity", Toast.LENGTH_SHORT).show();
                return;
            }

            int totalMinutes = (currentHours * 60) + currentMinutes;
            if (totalMinutes == 0) {
                Toast.makeText(requireContext(), "Duration cannot be 0", Toast.LENGTH_SHORT).show();
                return;
            }

            PlaytimeRecord record = (recordToEdit != null) ? recordToEdit : new PlaytimeRecord();
            if (recordToEdit == null) {
                record.setPetId(petId);
                record.setCreatedAt(System.currentTimeMillis());
            }

            record.setActivity(activity);
            record.setTimeSpent(totalMinutes);
            record.setNotes(etNotes.getText().toString().trim());

            if (recordToEdit != null) {
                viewModel.updatePlaytime(record);
                Toast.makeText(requireContext(), "Updated", Toast.LENGTH_SHORT).show();
            } else {
                viewModel.insertPlaytime(record);
                Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show();
            }
            bottomSheetDialog.dismiss();
        });

        bottomSheetDialog.setContentView(sheetView);
        bottomSheetDialog.show();
    }

    @Override
    public void onEditClick(PlaytimeRecord record) {
        showBottomSheet(record);
    }

    @Override
    public void onDeleteClick(PlaytimeRecord record) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Playtime")
                .setMessage("Delete this log?")
                .setPositiveButton("Delete", (d, w) -> viewModel.deletePlaytime(record))
                .setNegativeButton("Cancel", null)
                .show();
    }
}