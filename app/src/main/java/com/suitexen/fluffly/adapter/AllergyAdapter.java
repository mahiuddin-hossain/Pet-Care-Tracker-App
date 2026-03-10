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
import com.suitexen.fluffly.data.entity.AllergyRecord;

import java.util.ArrayList;
import java.util.List;

public class AllergyAdapter extends RecyclerView.Adapter<AllergyAdapter.AllergyViewHolder> {

    private List<AllergyRecord> allergyList = new ArrayList<>();
    private Context context;
    private OnAllergyClickListener listener;

    public interface OnAllergyClickListener {
        void onEditClick(AllergyRecord record);
        void onDeleteClick(AllergyRecord record);
    }

    public AllergyAdapter(Context context, OnAllergyClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AllergyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_allergy, parent, false);
        return new AllergyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AllergyViewHolder holder, int position) {
        AllergyRecord record = allergyList.get(position);

        holder.tvAllergenName.setText(record.getAllergenName());

        String typeAndSeverity = record.getAllergyType() + " • " + record.getSeverity();
        holder.tvAllergyType.setText(typeAndSeverity);

        // Note: Check if getter name is getReactionDetails() or getReaction() in your Entity
        if (record.getReactionDetails() != null && !record.getReactionDetails().isEmpty()) {
            holder.tvReaction.setVisibility(View.VISIBLE);
            holder.tvReaction.setText(record.getReactionDetails());
        } else {
            holder.tvReaction.setVisibility(View.GONE);
        }

        // Details click
        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        // Menu click
        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showPopupMenu(View view, AllergyRecord record) {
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
        return allergyList != null ? allergyList.size() : 0;
    }

    public void setAllergyList(List<AllergyRecord> allergyList) {
        this.allergyList = (allergyList != null) ? allergyList : new ArrayList<>();
        notifyDataSetChanged();
    }

    static class AllergyViewHolder extends RecyclerView.ViewHolder {
        TextView tvAllergenName, tvAllergyType, tvReaction;
        ImageView btnMenu;

        public AllergyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAllergenName = itemView.findViewById(R.id.tvAllergenName);
            tvAllergyType = itemView.findViewById(R.id.tvAllergyType);
            tvReaction = itemView.findViewById(R.id.tvReaction);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }

    private void showDetailsDialog(AllergyRecord record) {
        String reaction = (record.getReactionDetails() != null && !record.getReactionDetails().isEmpty())
                ? record.getReactionDetails()
                : "No reaction details provided";

        String message = "Allergen: " + record.getAllergenName() + "\n\n" +
                "Type: " + record.getAllergyType() + "\n\n" +
                "Severity: " + record.getSeverity() + "\n\n" +
                "Reaction: " + reaction;

        // If 'treatment' exists in your Entity, add it here too
        // + "\n\nTreatment: " + record.getTreatment();

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Allergy Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}