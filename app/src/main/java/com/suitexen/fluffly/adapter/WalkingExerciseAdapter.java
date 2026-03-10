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
import com.suitexen.fluffly.data.entity.WalkingExerciseRecord;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

public class WalkingExerciseAdapter extends RecyclerView.Adapter<WalkingExerciseAdapter.WalkingViewHolder> {

    private List<WalkingExerciseRecord> exerciseList = new ArrayList<>();
    private Context context;
    private OnWalkingClickListener listener;

    public interface OnWalkingClickListener {
        void onEditClick(WalkingExerciseRecord record);
        void onDeleteClick(WalkingExerciseRecord record);
        void onStatusToggle(WalkingExerciseRecord record);
    }

    public WalkingExerciseAdapter(Context context, OnWalkingClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public WalkingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_walking_exercise, parent, false);
        return new WalkingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WalkingViewHolder holder, int position) {
        WalkingExerciseRecord record = exerciseList.get(position);

        holder.tvActivityType.setText(record.getActivityType());
        holder.tvTime.setText(record.getStartTime());
        holder.tvDuration.setText(record.getDuration() + " min");

        if (record.getDistance() != null && !record.getDistance().isEmpty()) {
            holder.tvDistance.setText(record.getDistance() + " km");
            holder.tvDistance.setVisibility(View.VISIBLE);
            holder.imgDistance.setVisibility(View.VISIBLE);
        } else {
            holder.tvDistance.setVisibility(View.GONE);
            holder.imgDistance.setVisibility(View.GONE);
        }

        // Handle Status
        holder.cbStatus.setOnCheckedChangeListener(null);
        holder.cbStatus.setChecked(record.isCompleted());
        holder.cbStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                record.setCompleted(isChecked);
                listener.onStatusToggle(record);
            }
        });

        // Item click করলে details দেখাবে
        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        // Menu
        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showDetailsDialog(WalkingExerciseRecord record) {
        String statusText = record.isCompleted() ? "Completed ✓" : "Pending";
        String distanceText = (record.getDistance() != null && !record.getDistance().isEmpty())
                ? record.getDistance() + " km"
                : "Not specified";

        String message = "Activity: " + record.getActivityType() + "\n\n" +
                "Start Time: " + record.getStartTime() + "\n\n" +
                "Duration: " + record.getDuration() + " min\n\n" +
                "Distance: " + distanceText + "\n\n" +
                "Status: " + statusText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Exercise Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, WalkingExerciseRecord record) {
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
        return exerciseList.size();
    }

    public void setExerciseList(List<WalkingExerciseRecord> exerciseList) {
        this.exerciseList = exerciseList;
        notifyDataSetChanged();
    }

    static class WalkingViewHolder extends RecyclerView.ViewHolder {
        TextView tvActivityType, tvTime, tvDuration, tvDistance;
        ImageView btnMenu, imgDistance;
        MaterialCheckBox cbStatus;

        public WalkingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvActivityType = itemView.findViewById(R.id.tvActivityType);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            imgDistance = itemView.findViewById(R.id.imgDistance);
            btnMenu = itemView.findViewById(R.id.btnMenu);
            cbStatus = itemView.findViewById(R.id.cbStatus);
        }
    }
}