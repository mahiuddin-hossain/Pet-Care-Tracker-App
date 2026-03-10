package com.suitexen.fluffly.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.models.AgendaItem;

import java.util.List;

public class DailyAgendaAdapter extends RecyclerView.Adapter<DailyAgendaAdapter.ViewHolder> {

    private List<AgendaItem> items;
    private OnItemClickListener listener;
    private Context context; // এটি যোগ করুন

    public interface OnItemClickListener {
        void onItemClick(AgendaItem item);
    }

    public DailyAgendaAdapter(List<AgendaItem> items, Context context) { // Context parameter যোগ করুন
        this.items = items;
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void updateItems(List<AgendaItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_agenda_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AgendaItem item = items.get(position);

        holder.tvEventTitle.setText(item.getTitle());
        holder.tvEventTime.setText(item.getTime());
        holder.tvEventDescription.setText(item.getDescription());

        // Set color theme
        int color = Color.parseColor(item.getColor());
        holder.statusIndicator.setBackgroundColor(color);
        holder.ivEventIcon.setColorFilter(color);
        holder.tvEventTime.setTextColor(color);

        // Set icon based on type
        int iconRes = getIconForType(item.getType());
        holder.ivEventIcon.setImageResource(iconRes);

        // Status badge
        if (item.getStatus().equals(AgendaItem.STATUS_COMPLETED)) {
            holder.tvStatusBadge.setVisibility(View.VISIBLE);
            holder.tvStatusBadge.setText("✓");
            holder.tvStatusBadge.setBackgroundResource(R.drawable.badge_completed);
        } else if (item.getStatus().equals(AgendaItem.STATUS_UPCOMING)) {
            holder.tvStatusBadge.setVisibility(View.VISIBLE);
            holder.tvStatusBadge.setText("UPCOMING");
            holder.tvStatusBadge.setBackgroundResource(R.drawable.badge_upcoming);
        } else {
            holder.tvStatusBadge.setVisibility(View.GONE);
        }

        // Item click করলে details দেখাবে
        holder.itemView.setOnClickListener(v -> showDetailsDialog(item));
    }

    private void showDetailsDialog(AgendaItem item) {
        String statusText = item.getStatus().equals(AgendaItem.STATUS_COMPLETED) ? "Completed" :
                item.getStatus().equals(AgendaItem.STATUS_UPCOMING) ? "Upcoming" : "Pending";

        String message = "Title: " + item.getTitle() + "\n\n" +
                "Type: " + item.getType() + "\n\n" +
                "Time: " + item.getTime() + "\n\n" +
                "Description: " + item.getDescription() + "\n\n" +
                "Status: " + statusText;

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Event Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private int getIconForType(String type) {
        switch (type) {
            case AgendaItem.TYPE_FEEDING: return R.drawable.ic_feeding;
            case AgendaItem.TYPE_EXERCISE: return R.drawable.ic_exercise;
            case AgendaItem.TYPE_GROOMING: return R.drawable.ic_grooming;
            case AgendaItem.TYPE_MEDICATION: return R.drawable.ic_pill;
            case AgendaItem.TYPE_PLAYTIME: return R.drawable.ic_play;
            default: return R.drawable.ic_event;
        }
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        View statusIndicator;
        FrameLayout iconContainer;
        ImageView ivEventIcon;
        TextView tvEventTitle, tvEventTime, tvEventDescription, tvStatusBadge;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            statusIndicator = itemView.findViewById(R.id.statusIndicator);
            iconContainer = itemView.findViewById(R.id.iconContainer);
            ivEventIcon = itemView.findViewById(R.id.ivEventIcon);
            tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
            tvEventTime = itemView.findViewById(R.id.tvEventTime);
            tvEventDescription = itemView.findViewById(R.id.tvEventDescription);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
        }
    }
}