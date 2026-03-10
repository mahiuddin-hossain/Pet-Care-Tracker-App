package com.suitexen.fluffly.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.data.entity.Activity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RecentActivityAdapter extends RecyclerView.Adapter<RecentActivityAdapter.ActivityViewHolder> {

    private List<Activity> activities;
    private OnActivityClickListener listener;

    public interface OnActivityClickListener {
        void onActivityClick(Activity activity);
    }

    public RecentActivityAdapter(OnActivityClickListener listener) {
        this.activities = new ArrayList<>();
        this.listener = listener;
    }

    public void setActivities(List<Activity> activities) {
        this.activities = activities;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ActivityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity, parent, false);
        return new ActivityViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActivityViewHolder holder, int position) {
        Activity activity = activities.get(position);
        holder.bind(activity);
    }

    @Override
    public int getItemCount() {
        return activities.size();
    }

    class ActivityViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewActivityIcon;
        TextView textViewActivityTitle;
        TextView textViewActivityDesc;

        public ActivityViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewActivityIcon = itemView.findViewById(R.id.imageViewActivityIcon);
            textViewActivityTitle = itemView.findViewById(R.id.textViewActivityTitle);
            textViewActivityDesc = itemView.findViewById(R.id.textViewActivityDesc);
        }

        public void bind(Activity activity) {
            Context context = itemView.getContext();

            textViewActivityTitle.setText(activity.getTitle());

            // Format timestamp
            String timeStr = formatTimestamp(activity.getTimestamp());
            String description = activity.getDescription() + " • " + timeStr;
            textViewActivityDesc.setText(description);

            // Set icon based on activity type
            int iconRes = R.drawable.ic_health;
            int colorRes = R.color.health_icon;

            switch (activity.getActivityType()) {
                case "weight":
                    iconRes = R.drawable.ic_weight;
                    colorRes = R.color.health_icon;
                    break;
                case "vaccine":
                    iconRes = R.drawable.ic_health;
                    colorRes = R.color.routine_icon;
                    break;
                case "vet_visit":
                    iconRes = R.drawable.ic_emergency;
                    colorRes = R.color.emergency_icon;
                    break;
                case "medication":
                    iconRes = R.drawable.ic_health;
                    colorRes = R.color.expenses_icon;
                    break;
            }

            imageViewActivityIcon.setImageResource(iconRes);
            imageViewActivityIcon.setColorFilter(context.getColor(colorRes));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onActivityClick(activity);
                }
            });
        }

        private String formatTimestamp(long timestamp) {
            long now = System.currentTimeMillis();
            long diff = now - timestamp;

            if (diff < 60000) { // Less than 1 minute
                return "Just now";
            } else if (diff < 3600000) { // Less than 1 hour
                int minutes = (int) (diff / 60000);
                return minutes + " min ago";
            } else if (diff < 86400000) { // Less than 24 hours
                int hours = (int) (diff / 3600000);
                return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
            } else if (diff < 604800000) { // Less than 7 days
                int days = (int) (diff / 86400000);
                return days + " day" + (days > 1 ? "s" : "") + " ago";
            } else {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
                return sdf.format(new Date(timestamp));
            }
        }
    }
}