package com.suitexen.fluffly.adapter;

import android.graphics.Color;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.suitexen.fluffly.R;
import com.suitexen.fluffly.data.entity.NotificationRecord;
import java.util.ArrayList;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotifViewHolder> {

    private List<NotificationRecord> notifications = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(NotificationRecord record);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setNotifications(List<NotificationRecord> notifications) {
        this.notifications = notifications;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotifViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new NotifViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull NotifViewHolder holder, int position) {
        NotificationRecord item = notifications.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvMessage.setText(item.getMessage());

        // Smart Time Formatting (e.g., "5 mins ago", "Yesterday")
        CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(
                item.getTimestamp(), System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
        holder.tvTime.setText(timeAgo);

//        // Viewing Indicator Logic
//        if (item.isViewed()) {
//            holder.unreadDot.setVisibility(View.INVISIBLE);
//            holder.tvTitle.setTextColor(Color.parseColor("#424242")); // Normal
//        } else {
//            holder.unreadDot.setVisibility(View.VISIBLE);
//            holder.tvTitle.setTextColor(Color.parseColor("#000000")); // Darker Black
//        }

        // --- Background Color Logic ---
        if (item.isViewed()) {
            // ১. যদি Read হয় -> ট্রান্সপারেন্ট এবং Unread Dot গায়েব
            holder.mainCard.setCardBackgroundColor(Color.TRANSPARENT);
            // অথবা চাইলে হালকা ধূসর দিতে পারেন: Color.parseColor("#F5F5F5")

            holder.unreadDot.setVisibility(View.INVISIBLE);
            holder.tvTitle.setTextColor(Color.parseColor("#616161")); // টেক্সট একটু হালকা
        } else {
            // ২. যদি Unread/New হয় -> সাদা এবং Unread Dot দৃশ্যমান
            holder.mainCard.setCardBackgroundColor(Color.parseColor("#BCFFF0"));

            holder.unreadDot.setVisibility(View.VISIBLE);
            holder.tvTitle.setTextColor(Color.parseColor("#000000")); // টেক্সট গাঢ় কালো
        }

        // Icon Logic
        switch (item.getType()) {
            case "MEDICATION": holder.imgIcon.setImageResource(R.drawable.ic_medicine_colorful); break;
            case "FEEDING": holder.imgIcon.setImageResource(R.drawable.ic_food_bowl_colorful); break;
            case "VET": holder.imgIcon.setImageResource(R.drawable.ic_vet_colorful); break;
            default: holder.imgIcon.setImageResource(R.drawable.ic_pets); break;
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    static class NotifViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMessage, tvTime;
        ImageView imgIcon;
        View unreadDot;

        CardView mainCard;

        public NotifViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNotifTitle);
            tvMessage = itemView.findViewById(R.id.tvNotifMessage);
            tvTime = itemView.findViewById(R.id.tvNotifTime);
            imgIcon = itemView.findViewById(R.id.imgNotifIcon);
            unreadDot = itemView.findViewById(R.id.viewUnreadDot);
            mainCard = itemView.findViewById(R.id.main_card);
        }
    }
}