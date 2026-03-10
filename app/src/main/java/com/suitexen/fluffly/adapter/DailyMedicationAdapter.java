package com.suitexen.fluffly.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.data.entity.DailyMedicationRecord;

import java.util.ArrayList;
import java.util.List;

public class DailyMedicationAdapter extends RecyclerView.Adapter<DailyMedicationAdapter.MedViewHolder> {

    private List<DailyMedicationRecord> list = new ArrayList<>();
    private Context context;
    private OnMedClickListener listener;

    public interface OnMedClickListener {
        void onEditClick(DailyMedicationRecord record);
        void onDeleteClick(DailyMedicationRecord record);
        void onStatusToggle(DailyMedicationRecord record);
    }

    public DailyMedicationAdapter(Context context, OnMedClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_daily_medication, parent, false);
        return new MedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedViewHolder holder, int position) {
        DailyMedicationRecord record = list.get(position);

        holder.tvMedicineName.setText(record.getMedicineName());
        holder.tvTime.setText(record.getTime());

        // Status Handling
        if (record.isTaken()) {
            holder.tvStatus.setText("Taken");
            holder.tvStatus.setTextColor(Color.parseColor("#00695C")); // Dark Teal
            holder.tvStatus.setBackgroundResource(R.drawable.bg_chip_green_light);
        } else {
            holder.tvStatus.setText("Missed / Pending");
            holder.tvStatus.setTextColor(Color.parseColor("#C62828")); // Red
            holder.tvStatus.setBackgroundColor(Color.parseColor("#FFEBEE")); // Light Red
        }

        // Click on status to toggle
        holder.tvStatus.setOnClickListener(v -> {
            record.setTaken(!record.isTaken());
            listener.onStatusToggle(record);
        });

        // Item click করলে details দেখাবে
        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showDetailsDialog(DailyMedicationRecord record) {
        String statusText = record.isTaken() ? "Taken ✓" : "Missed / Pending";

        String message = "Medicine: " + record.getMedicineName() + "\n\n" +
                "Time: " + record.getTime() + "\n\n" +
                "Status: " + statusText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Medication Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, DailyMedicationRecord record) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.inflate(R.menu.menu_vaccination_item);
        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_edit) {
                listener.onEditClick(record);
                return true;
            } else if (itemId == R.id.action_delete) {
                listener.onDeleteClick(record);
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void setList(List<DailyMedicationRecord> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    static class MedViewHolder extends RecyclerView.ViewHolder {
        TextView tvMedicineName, tvTime, tvStatus;
        ImageView btnMenu;

        public MedViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMedicineName = itemView.findViewById(R.id.tvMedicineName);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }
}