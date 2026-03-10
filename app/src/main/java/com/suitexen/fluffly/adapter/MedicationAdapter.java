package com.suitexen.fluffly.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.data.entity.MedicationRecord;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MedicationAdapter extends ListAdapter<MedicationRecord, MedicationAdapter.MedicationViewHolder> {

    private final Context context;
    private final OnMedicationClickListener listener;

    public interface OnMedicationClickListener {
        void onEditClick(MedicationRecord record);
        void onDeleteClick(MedicationRecord record);
        void onItemClick(MedicationRecord record);
    }

    public MedicationAdapter(Context context, OnMedicationClickListener listener) {
        super(DIFF_CALLBACK);
        this.context = context;
        this.listener = listener;
    }

    // --- UPDATED: Helper method for compatibility ---
    public void setMedicationList(List<MedicationRecord> list) {
        submitList(list);
    }

    private static final DiffUtil.ItemCallback<MedicationRecord> DIFF_CALLBACK = new DiffUtil.ItemCallback<MedicationRecord>() {
        @Override
        public boolean areItemsTheSame(@NonNull MedicationRecord oldItem, @NonNull MedicationRecord newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull MedicationRecord oldItem, @NonNull MedicationRecord newItem) {
            return oldItem.getMedicineName().equals(newItem.getMedicineName()) &&
                    oldItem.getDosage().equals(newItem.getDosage()) &&
                    oldItem.getStartDate() == newItem.getStartDate() &&
                    oldItem.getReminderTime() == newItem.getReminderTime();
        }
    };

    @NonNull
    @Override
    public MedicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medication, parent, false);
        return new MedicationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicationViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class MedicationViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvMedicineName, tvDosageFreq, tvDateRange, tvReminderTime, tvInstructions;
        private final ImageView btnMenu;
        private final View layoutInstructions;

        public MedicationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMedicineName = itemView.findViewById(R.id.tvMedicineName);
            tvDosageFreq = itemView.findViewById(R.id.tvDosageFreq);
            tvDateRange = itemView.findViewById(R.id.tvDateRange);
            tvReminderTime = itemView.findViewById(R.id.tvReminderTime);
            tvInstructions = itemView.findViewById(R.id.tvInstructions);
            btnMenu = itemView.findViewById(R.id.btnMenu);
            layoutInstructions = itemView.findViewById(R.id.layoutInstructions);

            itemView.setOnClickListener(v -> {
                int pos = getBindingAdapterPosition(); // Safe position check
                if (pos != RecyclerView.NO_POSITION) {
                    showDetailsDialog(getItem(pos));
                }
            });
        }

        public void bind(MedicationRecord medication) {
            tvMedicineName.setText(medication.getMedicineName());
            tvDosageFreq.setText(medication.getDosage() + " • " + medication.getFrequency());

            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
            String startDateStr = dateFormat.format(new Date(medication.getStartDate()));

            if (medication.getEndDate() > 0) {
                String endDateStr = dateFormat.format(new Date(medication.getEndDate()));
                tvDateRange.setText(startDateStr + " - " + endDateStr);
            } else {
                tvDateRange.setText("Started: " + startDateStr);
            }

            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
            tvReminderTime.setText("Reminder: " + timeFormat.format(new Date(medication.getReminderTime())));

            if (medication.getInstruction() != null && !medication.getInstruction().trim().isEmpty()) {
                layoutInstructions.setVisibility(View.VISIBLE);
                tvInstructions.setText(medication.getInstruction());
            } else {
                layoutInstructions.setVisibility(View.GONE);
            }

            btnMenu.setOnClickListener(v -> showPopupMenu(v, medication));
        }
    }

    private void showDetailsDialog(MedicationRecord medication) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);

        String message = "Medicine: " + medication.getMedicineName() + "\n" +
                "Dosage: " + medication.getDosage() + "\n" +
                "Frequency: " + medication.getFrequency() + "\n" +
                "Start Date: " + dateFormat.format(new Date(medication.getStartDate())) + "\n" +
                "Time: " + timeFormat.format(new Date(medication.getReminderTime()));

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Medication Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, MedicationRecord record) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        // Using dynamic menu creation to avoid resource crash if XML missing
        popupMenu.getMenu().add(0, 1, 0, "Edit");
        popupMenu.getMenu().add(0, 2, 1, "Delete");

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1 && listener != null) {
                listener.onEditClick(record);
                return true;
            } else if (item.getItemId() == 2 && listener != null) {
                listener.onDeleteClick(record);
                return true;
            }
            return false;
        });
        popupMenu.show();
    }
}