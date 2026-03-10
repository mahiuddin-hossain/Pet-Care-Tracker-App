package com.suitexen.fluffly.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.suitexen.fluffly.R;
import com.suitexen.fluffly.models.EventItem;
import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {

    private List<EventItem> eventList = new ArrayList<>();
    private OnEventClickListener listener;
    private Context context;

    public interface OnEventClickListener {
        void onEventClick(EventItem event);
    }

    public EventAdapter(Context context) {
        this.context = context;
    }

    public void setOnEventClickListener(OnEventClickListener listener) {
        this.listener = listener;
    }

    public void setEvents(List<EventItem> events) {
        this.eventList = events;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_calendar_event, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EventItem item = eventList.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvDesc.setText(item.getDescription());

        // Dynamic Styling based on Type
        switch (item.getType()) {
            case "Health": // Vaccines, Vet Visits, Symptoms
                setAppearance(holder, R.drawable.ic_health_two, "#FFEBEE", "#EF5350"); // Red
                break;
            case "Medication":
                setAppearance(holder, R.drawable.ic_pill, "#FFF3E0", "#FFA726"); // Orange
                break;
            case "Routine": // Weight, Exercises
                setAppearance(holder, R.drawable.ic_routine, "#E8F5E9", "#66BB6A"); // Green
                break;
            default:
                setAppearance(holder, R.drawable.ic_check, "#F5F5F5", "#9E9E9E"); // Grey
                break;
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEventClick(item);
        });
    }

    private void setAppearance(ViewHolder holder, int iconRes, String bgColor, String tintColor) {
        holder.ivIcon.setImageResource(iconRes);
        holder.ivIcon.setColorFilter(Color.parseColor(tintColor));
        if (holder.iconContainer.getBackground() != null) {
            holder.iconContainer.getBackground().setTint(Color.parseColor(bgColor));
        }
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc;
        ImageView ivIcon;
        View iconContainer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDesc = itemView.findViewById(R.id.tvDescription);
            ivIcon = itemView.findViewById(R.id.ivEventIcon);
            iconContainer = itemView.findViewById(R.id.iconContainer);
        }
    }
}