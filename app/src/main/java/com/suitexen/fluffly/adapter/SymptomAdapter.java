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
import com.suitexen.fluffly.data.entity.SymptomRecord;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SymptomAdapter extends RecyclerView.Adapter<SymptomAdapter.SymptomViewHolder> {

    private List<SymptomRecord> symptomList = new ArrayList<>();
    private Context context;
    private OnSymptomClickListener listener;

    public interface OnSymptomClickListener {
        void onEditClick(SymptomRecord record);
        void onDeleteClick(SymptomRecord record);
    }

    public SymptomAdapter(Context context, OnSymptomClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SymptomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_symptom, parent, false);
        return new SymptomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SymptomViewHolder holder, int position) {
        SymptomRecord record = symptomList.get(position);

        holder.tvSymptomName.setText(record.getSymptom());
        holder.tvDuration.setText("Duration: " + record.getDuration());

        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault());
        holder.tvDateTime.setText(dateFormat.format(new Date(record.getDateTime())));

        if (record.getMediaPath() != null && !record.getMediaPath().isEmpty()) {
            holder.layoutAttachment.setVisibility(View.VISIBLE);
        } else {
            holder.layoutAttachment.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showDetailsDialog(SymptomRecord record) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault());
        String dateTimeStr = dateFormat.format(new Date(record.getDateTime()));

        String attachmentText = (record.getMediaPath() != null && !record.getMediaPath().isEmpty())
                ? "Yes (attached)"
                : "No attachment";

        String noteText = (record.getObservationNote() != null && !record.getObservationNote().isEmpty())
                ? record.getObservationNote()
                : "None";

        String message = "Symptom: " + record.getSymptom() + "\n\n" +
                "Duration: " + record.getDuration() + "\n\n" +
                "Date & Time: " + dateTimeStr + "\n\n" +
                "Note: " + noteText + "\n\n" +
                "Attachment: " + attachmentText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Symptom Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, SymptomRecord record) {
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
        return symptomList != null ? symptomList.size() : 0;
    }

    public void setSymptomList(List<SymptomRecord> symptomList) {
        this.symptomList = (symptomList != null) ? symptomList : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class SymptomViewHolder extends RecyclerView.ViewHolder {
        TextView tvSymptomName, tvDuration, tvDateTime;
        ImageView btnMenu;
        View layoutAttachment;

        public SymptomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSymptomName = itemView.findViewById(R.id.tvSymptomName);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            btnMenu = itemView.findViewById(R.id.btnMenu);
            layoutAttachment = itemView.findViewById(R.id.layoutAttachment);
        }
    }
}