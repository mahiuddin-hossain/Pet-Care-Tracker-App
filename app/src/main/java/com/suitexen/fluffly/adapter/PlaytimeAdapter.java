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
import com.suitexen.fluffly.data.entity.PlaytimeRecord;

import java.util.ArrayList;
import java.util.List;

public class PlaytimeAdapter extends RecyclerView.Adapter<PlaytimeAdapter.PlaytimeViewHolder> {

    private List<PlaytimeRecord> list = new ArrayList<>();
    private Context context;
    private OnPlaytimeClickListener listener;

    public interface OnPlaytimeClickListener {
        void onEditClick(PlaytimeRecord record);
        void onDeleteClick(PlaytimeRecord record);
    }

    public PlaytimeAdapter(Context context, OnPlaytimeClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlaytimeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_playtime, parent, false);
        return new PlaytimeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaytimeViewHolder holder, int position) {
        PlaytimeRecord record = list.get(position);

        holder.tvActivity.setText(record.getActivity());

        // Format Duration
        int hours = record.getTimeSpent() / 60;
        int mins = record.getTimeSpent() % 60;
        String durationText = "";
        if (hours > 0) durationText += hours + " hr ";
        if (mins > 0 || hours == 0) durationText += mins + " min";
        holder.tvDuration.setText(durationText);

        if (record.getNotes() != null && !record.getNotes().isEmpty()) {
            holder.tvNotes.setVisibility(View.VISIBLE);
            holder.tvNotes.setText(record.getNotes());
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }

        // Item click করলে details দেখাবে
        holder.itemView.setOnClickListener(v -> showDetailsDialog(record));

        holder.btnMenu.setOnClickListener(v -> showPopupMenu(v, record));
    }

    private void showDetailsDialog(PlaytimeRecord record) {
        // Format Duration
        int hours = record.getTimeSpent() / 60;
        int mins = record.getTimeSpent() % 60;
        String durationText = "";
        if (hours > 0) durationText += hours + " hr ";
        if (mins > 0 || hours == 0) durationText += mins + " min";

        String notesText = (record.getNotes() != null && !record.getNotes().isEmpty())
                ? record.getNotes()
                : "No notes";

        String message = "Activity: " + record.getActivity() + "\n\n" +
                "Duration: " + durationText + "\n\n" +
                "Notes: " + notesText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Playtime Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showPopupMenu(View view, PlaytimeRecord record) {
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

    public void setList(List<PlaytimeRecord> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    static class PlaytimeViewHolder extends RecyclerView.ViewHolder {
        TextView tvActivity, tvDuration, tvNotes;
        ImageView btnMenu;

        public PlaytimeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvActivity = itemView.findViewById(R.id.tvActivity);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }
}