package com.suitexen.fluffly.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.data.entity.EventRecord;

import java.util.ArrayList;
import java.util.List;

public class EventListAdapter extends RecyclerView.Adapter<EventListAdapter.EventViewHolder> {

    private List<EventRecord> events = new ArrayList<>();
    private Context context;
    private OnEventActionListener actionListener;

    // Interface for Edit/Delete callbacks
    public interface OnEventActionListener {
        void onEdit(EventRecord event);
        void onDelete(EventRecord event);
    }

    // Constructor or Setter for listener
    public void setOnEventActionListener(OnEventActionListener listener) {
        this.actionListener = listener;
    }

    public void setEvents(List<EventRecord> events) {
        this.events = events;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_event_record, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        EventRecord event = events.get(position);

        holder.tvTitle.setText(event.getEventTitle());
        holder.tvTime.setText(event.getEventTime());

        if (event.getEventDescription() == null || event.getEventDescription().isEmpty()) {
            holder.tvDesc.setVisibility(View.GONE);
        } else {
            holder.tvDesc.setVisibility(View.VISIBLE);
            holder.tvDesc.setText(event.getEventDescription());
        }

        applyStyleBasedOnType(holder, event.getEventType());

        // Item click করলে details দেখাবে
        holder.itemView.setOnClickListener(v -> showDetailsDialog(event));

        // Menu Click Logic
        holder.ivMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.ivMore);
            popup.getMenu().add("Edit");
            popup.getMenu().add("Delete");

            popup.setOnMenuItemClickListener(item -> {
                if (actionListener == null) return false;

                if (item.getTitle().equals("Edit")) {
                    actionListener.onEdit(event);
                } else if (item.getTitle().equals("Delete")) {
                    actionListener.onDelete(event);
                }
                return true;
            });
            popup.show();
        });
    }

    private void showDetailsDialog(EventRecord event) {
        String description = (event.getEventDescription() != null && !event.getEventDescription().isEmpty())
                ? event.getEventDescription()
                : "No description";

        String message = "Title: " + event.getEventTitle() + "\n\n" +
                "Type: " + event.getEventType() + "\n\n" +
                "Time: " + event.getEventTime() + "\n\n" +
                "Description: " + description;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Event Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void applyStyleBasedOnType(EventViewHolder holder, String type) {
        int bgColor;
        int iconTint;
        int iconRes;

        switch (type) {
            case "Health":
                bgColor = Color.parseColor("#FFF0F0");
                iconTint = Color.parseColor("#FF5252");
                iconRes = R.drawable.ic_health;
                break;
            case "Routine":
                bgColor = Color.parseColor("#E8F5E9");
                iconTint = Color.parseColor("#4CAF50");
                iconRes = R.drawable.ic_routine;
                break;
            case "Expense":
                bgColor = Color.parseColor("#E3F2FD");
                iconTint = Color.parseColor("#2196F3");
                iconRes = R.drawable.ic_attach_money;
                break;
            default: // Custom
                bgColor = Color.parseColor("#FFF8E1");
                iconTint = Color.parseColor("#FFC107");
                iconRes = R.drawable.ic_edit;
                break;
        }

        holder.flIconContainer.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        holder.ivIcon.setImageResource(iconRes);
        holder.ivIcon.setColorFilter(iconTint);
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvTime;
        ImageView ivIcon, ivMore;
        FrameLayout flIconContainer;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvEventTitle);
            tvDesc = itemView.findViewById(R.id.tvEventDesc);
            tvTime = itemView.findViewById(R.id.tvEventTime);
            ivIcon = itemView.findViewById(R.id.ivEventIcon);
            ivMore = itemView.findViewById(R.id.ivMore);
            flIconContainer = itemView.findViewById(R.id.flIconContainer);
        }
    }
}