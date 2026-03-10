package com.suitexen.fluffly.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.adapter.EventAdapter;
import com.suitexen.fluffly.models.EventItem;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EventListBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_EVENTS = "events_list";
    private static final String ARG_DATE = "date_string";

    private RecyclerView recyclerView;
    private EventAdapter adapter;
    private TextView tvDate, tvCount, tvEmpty;

    public static EventListBottomSheet newInstance(List<EventItem> events, String dateString) {
        EventListBottomSheet fragment = new EventListBottomSheet();
        Bundle args = new Bundle();
        args.putSerializable(ARG_EVENTS, (Serializable) events);
        args.putString(ARG_DATE, dateString);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Ensure you created the XML provided above
        return inflater.inflate(R.layout.fragment_event_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.rvSheetEvents);
        tvDate = view.findViewById(R.id.tvSheetDate);
        tvCount = view.findViewById(R.id.tvSheetCount);
        tvEmpty = view.findViewById(R.id.tvSheetEmpty);

        List<EventItem> eventList = new ArrayList<>();
        String dateStr = "";

        if (getArguments() != null) {
            try {
                eventList = (List<EventItem>) getArguments().getSerializable(ARG_EVENTS);
                dateStr = getArguments().getString(ARG_DATE);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        tvDate.setText(dateStr);
        tvCount.setText((eventList != null ? eventList.size() : 0) + " EVENTS");

        adapter = new EventAdapter(getContext());
        adapter.setOnEventClickListener(this::showDetailsDialog);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        if (eventList != null && !eventList.isEmpty()) {
            adapter.setEvents(eventList);
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        }
    }

    private void showDetailsDialog(EventItem item) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

        // Build formatted message
        StringBuilder message = new StringBuilder();

        // Add type with icon/emoji
        if (item.getType() != null && !item.getType().isEmpty()) {
            String typeIcon = getTypeIcon(item.getType());
            message.append(typeIcon).append(" Type: ").append(item.getType()).append("\n\n");
        }

        // Add date
        if (item.getDate() != null) {
            message.append("📅 Date: ").append(dateFormat.format(item.getDate())).append("\n\n");
        }

        // Add description
        if (item.getDescription() != null && !item.getDescription().isEmpty()) {
            message.append("📝 Details:\n").append(item.getDescription()).append("\n\n");
        }

        // Add status
        String status = item.isCompleted() ? "✅ Completed" : "⏳ Pending";
        message.append("Status: ").append(status);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(item.getTitle())
                .setMessage(message.toString())
                .setPositiveButton("OK", null)
                .show();
    }

    // Helper method for type icons
    private String getTypeIcon(String type) {
        switch (type.toLowerCase()) {
            case "health":
                return "🏥";
            case "medication":
                return "💊";
            case "routine":
                return "📋";
            case "vaccine":
                return "💉";
            default:
                return "📌";
        }
    }
}