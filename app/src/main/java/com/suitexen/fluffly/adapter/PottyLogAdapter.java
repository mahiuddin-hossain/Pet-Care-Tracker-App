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
import com.suitexen.fluffly.data.entity.PottyLogRecord;

import java.util.ArrayList;
import java.util.List;

public class PottyLogAdapter extends RecyclerView.Adapter<PottyLogAdapter.PottyViewHolder> {

    private List<PottyLogRecord> logList = new ArrayList<>();
    private Context context;
    private OnPottyClickListener listener;

    public interface OnPottyClickListener {
        void onEditClick(PottyLogRecord record);
        void onDeleteClick(PottyLogRecord record);
    }

    public PottyLogAdapter(Context context, OnPottyClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PottyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_potty_log, parent, false);
        return new PottyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PottyViewHolder holder, int position) {
        PottyLogRecord record = logList.get(position);

        holder.tvType.setText(record.getType());
        holder.tvTime.setText(record.getTime());

        // Visual distinction between Pee and Poop
        if ("Pee".equalsIgnoreCase(record.getType())) {
            holder.viewIndicator.setBackgroundResource(R.drawable.circle_green_light);
        } else {
            holder.viewIndicator.setBackgroundResource(android.R.color.darker_gray);
        }

        if (record.getNote() != null && !record.getNote().isEmpty()) {
            holder.tvNote.setVisibility(View.VISIBLE);
            holder.tvNote.setText(record.getNote());
        } else {
            holder.tvNote.setVisibility(View.GONE);
        }

        // Item click করলে details দেখাবে
        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showDetailsDialog(PottyLogRecord record) {
        String noteText = (record.getNote() != null && !record.getNote().isEmpty())
                ? record.getNote()
                : "No notes";

        String message = "Type: " + record.getType() + "\n\n" +
                "Time: " + record.getTime() + "\n\n" +
                "Notes: " + noteText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Potty Log Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, PottyLogRecord record) {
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
        return logList.size();
    }

    public void setLogList(List<PottyLogRecord> logList) {
        this.logList = logList;
        notifyDataSetChanged();
    }

    static class PottyViewHolder extends RecyclerView.ViewHolder {
        TextView tvType, tvTime, tvNote;
        View viewIndicator;
        ImageView btnMenu;

        public PottyViewHolder(@NonNull View itemView) {
            super(itemView);
            tvType = itemView.findViewById(R.id.tvType);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvNote = itemView.findViewById(R.id.tvNote);
            viewIndicator = itemView.findViewById(R.id.viewIndicator);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }
}