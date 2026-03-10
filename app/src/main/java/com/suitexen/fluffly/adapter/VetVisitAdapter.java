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
import com.suitexen.fluffly.data.entity.VetVisitRecord;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VetVisitAdapter extends RecyclerView.Adapter<VetVisitAdapter.VetVisitViewHolder> {

    private List<VetVisitRecord> visitList = new ArrayList<>();
    private Context context;
    private OnVetVisitClickListener listener;

    public interface OnVetVisitClickListener {
        void onEditClick(VetVisitRecord record);
        void onDeleteClick(VetVisitRecord record);
    }

    public VetVisitAdapter(Context context, OnVetVisitClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VetVisitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vet_visit, parent, false);
        return new VetVisitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VetVisitViewHolder holder, int position) {
        VetVisitRecord record = visitList.get(position);

        holder.tvVetName.setText(record.getVetName());
        holder.tvReason.setText(record.getReasonForVisit());

        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        holder.tvDate.setText(dateFormat.format(new Date(record.getVisitDate())));

        // Show attachment indicator
        if (record.getPrescriptionPhotoPath() != null && !record.getPrescriptionPhotoPath().isEmpty()) {
            holder.layoutAttachment.setVisibility(View.VISIBLE);
        } else {
            holder.layoutAttachment.setVisibility(View.GONE);
        }

        // Details click
        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        // Menu click
        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showDetailsDialog(VetVisitRecord record) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String visitDateStr = dateFormat.format(new Date(record.getVisitDate()));

        String prescriptionText = (record.getPrescriptionPhotoPath() != null && !record.getPrescriptionPhotoPath().isEmpty())
                ? "Yes (attached)"
                : "No prescription";

        String message = "Vet Name: " + record.getVetName() + "\n\n" +
                "Reason: " + record.getReasonForVisit() + "\n\n" +
                "Visit Date: " + visitDateStr + "\n\n" +
                "Diagnosis: " + (record.getDiagnosis() != null ? record.getDiagnosis() : "N/A") + "\n\n" +
                "Prescription: " + prescriptionText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Vet Visit Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, VetVisitRecord record) {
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
        return visitList != null ? visitList.size() : 0;
    }

    public void setVisitList(List<VetVisitRecord> visitList) {
        this.visitList = (visitList != null) ? visitList : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class VetVisitViewHolder extends RecyclerView.ViewHolder {
        TextView tvVetName, tvReason, tvDate;
        ImageView btnMenu;
        View layoutAttachment;

        public VetVisitViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVetName = itemView.findViewById(R.id.tvVetName);
            tvReason = itemView.findViewById(R.id.tvReason);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnMenu = itemView.findViewById(R.id.btnMenu);
            layoutAttachment = itemView.findViewById(R.id.layoutAttachment);
        }
    }
}