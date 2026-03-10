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
import com.suitexen.fluffly.data.entity.FeedingScheduleRecord;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class FeedingScheduleAdapter extends RecyclerView.Adapter<FeedingScheduleAdapter.FeedingViewHolder> {

    private List<FeedingScheduleRecord> scheduleList = new ArrayList<>();
    private Context context;
    private OnFeedingClickListener listener;

    public interface OnFeedingClickListener {
        void onEditClick(FeedingScheduleRecord record);
        void onDeleteClick(FeedingScheduleRecord record);
        void onStatusToggle(FeedingScheduleRecord record);
    }

    public FeedingScheduleAdapter(Context context, OnFeedingClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FeedingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_feeding_schedule, parent, false);
        return new FeedingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedingViewHolder holder, int position) {
        FeedingScheduleRecord record = scheduleList.get(position);

        holder.tvMealName.setText(record.getMealName());
        holder.tvTime.setText(record.getTime());
        holder.tvFoodDetails.setText(String.format("%s • %s", record.getFoodType(), record.getPortionSize()));

        // Handle Fed Status visual
        if (record.isFed()) {
            holder.chipStatus.setText("Fed");
            holder.chipStatus.setChipBackgroundColorResource(R.color.primary_teal);
        } else {
            holder.chipStatus.setText("Pending");
            holder.chipStatus.setChipBackgroundColorResource(android.R.color.darker_gray);
        }

        // Chip click to quick toggle
        holder.chipStatus.setOnClickListener(v -> {
            if(listener != null) listener.onStatusToggle(record);
        });

        // Item click করলে details দেখাবে
        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showDetailsDialog(FeedingScheduleRecord record) {
        String statusText = record.isFed() ? "Fed ✓" : "Pending";

        String message = "Meal: " + record.getMealName() + "\n\n" +
                "Time: " + record.getTime() + "\n\n" +
                "Food Type: " + record.getFoodType() + "\n\n" +
                "Portion Size: " + record.getPortionSize() + "\n\n" +
                "Status: " + statusText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Feeding Schedule Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, FeedingScheduleRecord record) {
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
        return scheduleList.size();
    }

    public void setScheduleList(List<FeedingScheduleRecord> scheduleList) {
        this.scheduleList = scheduleList;
        notifyDataSetChanged();
    }

    static class FeedingViewHolder extends RecyclerView.ViewHolder {
        TextView tvMealName, tvTime, tvFoodDetails;
        Chip chipStatus;
        ImageView btnMenu;

        public FeedingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMealName = itemView.findViewById(R.id.tvMealName);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvFoodDetails = itemView.findViewById(R.id.tvFoodDetails);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }
}