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
import com.suitexen.fluffly.data.entity.WeightRecord;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WeightAdapter extends RecyclerView.Adapter<WeightAdapter.WeightViewHolder> {

    private List<WeightRecord> weightList = new ArrayList<>();
    private Context context;
    private OnWeightClickListener listener;

    public interface OnWeightClickListener {
        void onEditClick(WeightRecord record);
        void onDeleteClick(WeightRecord record);
    }

    public WeightAdapter(Context context, OnWeightClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public WeightViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_weight, parent, false);
        return new WeightViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WeightViewHolder holder, int position) {
        WeightRecord record = weightList.get(position);

        // Set Weight Value and Unit
        holder.tvWeightValue.setText(String.format(Locale.US, "%.1f %s", record.getWeightValue(), record.getUnit()));

        // Set Date
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        holder.tvDate.setText(dateFormat.format(new Date(record.getDate())));

        // Set Note (if exists)
        if (record.getNote() != null && !record.getNote().isEmpty()) {
            holder.tvNote.setVisibility(View.VISIBLE);
            holder.tvNote.setText(record.getNote());
        } else {
            holder.tvNote.setVisibility(View.GONE);
        }

        // Details click
        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        // Menu Click
        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showDetailsDialog(WeightRecord record) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String dateStr = dateFormat.format(new Date(record.getDate()));

        String noteText = (record.getNote() != null && !record.getNote().isEmpty())
                ? record.getNote()
                : "No notes";

        String message = "Weight: " + String.format(Locale.US, "%.1f %s", record.getWeightValue(), record.getUnit()) + "\n\n" +
                "Date: " + dateStr + "\n\n" +
                "Notes: " + noteText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Weight Record Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, WeightRecord record) {
        PopupMenu popupMenu = new PopupMenu(context, view);

        // --- UPDATED: Dynamic Menu Creation ---
        popupMenu.getMenu().add(0, 1, 0, "Edit");
        popupMenu.getMenu().add(0, 2, 1, "Delete");

        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) { // Edit
                if (listener != null) listener.onEditClick(record);
                return true;
            } else if (item.getItemId() == 2) { // Delete
                if (listener != null) listener.onDeleteClick(record);
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    @Override
    public int getItemCount() {
        return weightList != null ? weightList.size() : 0;
    }

    public void setWeightList(List<WeightRecord> weightList) {
        this.weightList = (weightList != null) ? weightList : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class WeightViewHolder extends RecyclerView.ViewHolder {
        TextView tvWeightValue, tvDate, tvNote;
        ImageView btnMenu;

        public WeightViewHolder(@NonNull View itemView) {
            super(itemView);
            tvWeightValue = itemView.findViewById(R.id.tvWeightValue);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvNote = itemView.findViewById(R.id.tvNote);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }
}