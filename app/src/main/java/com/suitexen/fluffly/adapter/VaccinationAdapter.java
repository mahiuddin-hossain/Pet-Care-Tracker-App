package com.suitexen.fluffly.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.data.entity.VaccinationRecord;
import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VaccinationAdapter extends RecyclerView.Adapter<VaccinationAdapter.VaccinationViewHolder> {

    private List<VaccinationRecord> vaccinationList = new ArrayList<>();
    private Context context;
    private OnVaccinationClickListener listener;

    public interface OnVaccinationClickListener {
        void onEditClick(VaccinationRecord record);
        void onDeleteClick(VaccinationRecord record);
        void onCertificateClick(VaccinationRecord record);
    }

    public VaccinationAdapter(Context context, OnVaccinationClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VaccinationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vaccination, parent, false);
        return new VaccinationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VaccinationViewHolder holder, int position) {
        VaccinationRecord record = vaccinationList.get(position);

        // Set vaccine name
        holder.tvVaccineName.setText(record.getVaccineName());

        // Format and set dates
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        holder.tvDateAdministered.setText(dateFormat.format(new Date(record.getDateAdministered())));
        holder.tvNextDueDate.setText(dateFormat.format(new Date(record.getNextDueDate())));

        // Set vet clinic name
        if (record.getVetClinicName() != null && !record.getVetClinicName().isEmpty()) {
            holder.layoutVetClinic.setVisibility(View.VISIBLE);
            holder.tvVetClinicName.setText(record.getVetClinicName());
        } else {
            holder.layoutVetClinic.setVisibility(View.GONE);
        }

        // Load certificate image if available
        if (record.getCertificatePhotoPath() != null && !record.getCertificatePhotoPath().isEmpty()) {
            holder.cardCertificate.setVisibility(View.VISIBLE);
            Glide.with(context)
                    .load(Uri.parse(record.getCertificatePhotoPath()))
                    .centerCrop()
                    .placeholder(R.drawable.ic_image_placeholder)
                    .into(holder.imgCertificate);

            holder.cardCertificate.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCertificateClick(record);
                }
            });
        } else {
            holder.cardCertificate.setVisibility(View.GONE);
        }

        // Item click করলে details দেখাবে
        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        // Menu button click
        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showDetailsDialog(VaccinationRecord record) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String dateAdministered = dateFormat.format(new Date(record.getDateAdministered()));
        String nextDueDate = dateFormat.format(new Date(record.getNextDueDate()));

        String vetClinicText = (record.getVetClinicName() != null && !record.getVetClinicName().isEmpty())
                ? record.getVetClinicName()
                : "Not specified";

        String certificateText = (record.getCertificatePhotoPath() != null && !record.getCertificatePhotoPath().isEmpty())
                ? "Yes (attached)"
                : "No certificate";

        String message = "Vaccine: " + record.getVaccineName() + "\n\n" +
                "Date Administered: " + dateAdministered + "\n\n" +
                "Next Due Date: " + nextDueDate + "\n\n" +
                "Vet Clinic: " + vetClinicText + "\n\n" +
                "Certificate: " + certificateText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Vaccination Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, VaccinationRecord record) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        popupMenu.inflate(R.menu.menu_vaccination_item);

        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_edit) {
                if (listener != null) {
                    listener.onEditClick(record);
                }
                return true;
            } else if (itemId == R.id.action_delete) {
                if (listener != null) {
                    listener.onDeleteClick(record);
                }
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    @Override
    public int getItemCount() {
        return vaccinationList.size();
    }

    public void setVaccinationList(List<VaccinationRecord> vaccinationList) {
        this.vaccinationList = vaccinationList;
        notifyDataSetChanged();
    }

    static class VaccinationViewHolder extends RecyclerView.ViewHolder {
        TextView tvVaccineName, tvDateAdministered, tvNextDueDate, tvVetClinicName;
        ImageView btnMenu, imgCertificate;
        View layoutVetClinic;
        CardView cardCertificate;

        public VaccinationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVaccineName = itemView.findViewById(R.id.tvVaccineName);
            tvDateAdministered = itemView.findViewById(R.id.tvDateAdministered);
            tvNextDueDate = itemView.findViewById(R.id.tvNextDueDate);
            tvVetClinicName = itemView.findViewById(R.id.tvVetClinicName);
            btnMenu = itemView.findViewById(R.id.btnMenu);
            imgCertificate = itemView.findViewById(R.id.imgCertificate);
            layoutVetClinic = itemView.findViewById(R.id.layoutVetClinic);
            cardCertificate = itemView.findViewById(R.id.cardCertificate);
        }
    }
}