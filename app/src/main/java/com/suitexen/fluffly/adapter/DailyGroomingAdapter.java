package com.suitexen.fluffly.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.data.entity.DailyGroomingRecord;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

public class DailyGroomingAdapter extends RecyclerView.Adapter<DailyGroomingAdapter.GroomingViewHolder> {

    private List<DailyGroomingRecord> list = new ArrayList<>();
    private Context context;
    private OnGroomingClickListener listener;

    public interface OnGroomingClickListener {
        void onEditClick(DailyGroomingRecord record);
        void onDeleteClick(DailyGroomingRecord record);
        void onStatusToggle(DailyGroomingRecord record);
    }

    public DailyGroomingAdapter(Context context, OnGroomingClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GroomingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_daily_grooming, parent, false);
        return new GroomingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GroomingViewHolder holder, int position) {
        DailyGroomingRecord record = list.get(position);

        holder.tvTaskName.setText(record.getTaskName());
        holder.tvDetails.setText(String.format("%s • %s", record.getFrequency(), record.getReminder()));

        holder.cbStatus.setOnCheckedChangeListener(null);
        holder.cbStatus.setChecked(record.isCompleted());
        holder.cbStatus.setOnCheckedChangeListener((v, isChecked) -> {
            record.setCompleted(isChecked);
            if (listener != null) listener.onStatusToggle(record);
        });

        // Item click করলে details দেখাবে
        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showDetailsDialog(DailyGroomingRecord record) {
        String statusText = record.isCompleted() ? "Completed ✓" : "Pending";

        String message = "Task: " + record.getTaskName() + "\n\n" +
                "Frequency: " + record.getFrequency() + "\n\n" +
                "Reminder: " + record.getReminder() + "\n\n" +
                "Status: " + statusText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Grooming Task Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, DailyGroomingRecord record) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.inflate(R.menu.menu_vaccination_item);
        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_edit) {
                if (listener != null) listener.onEditClick(record);
                return true;
            } else if (itemId == R.id.action_delete) {
                if (listener != null) listener.onDeleteClick(record);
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

    public void setList(List<DailyGroomingRecord> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    static class GroomingViewHolder extends RecyclerView.ViewHolder {
        TextView tvTaskName, tvDetails;
        MaterialCheckBox cbStatus;
        ImageView btnMenu;

        public GroomingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskName = itemView.findViewById(R.id.tvTaskName);
            tvDetails = itemView.findViewById(R.id.tvDetails);
            cbStatus = itemView.findViewById(R.id.cbStatus);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }
}