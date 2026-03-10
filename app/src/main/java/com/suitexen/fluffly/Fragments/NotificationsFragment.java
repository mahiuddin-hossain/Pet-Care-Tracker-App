package com.suitexen.fluffly.Fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.DashboardActivity;
import com.suitexen.fluffly.R;
import com.suitexen.fluffly.adapter.NotificationAdapter;
import com.suitexen.fluffly.data.entity.NotificationRecord;
import com.suitexen.fluffly.viewmodel.NotificationViewModel;

import java.util.Calendar;
import java.util.Locale;

public class NotificationsFragment extends Fragment {

    private RecyclerView recyclerView;
    private LinearLayout emptyStateView; // Added reference for empty state
    private NotificationAdapter adapter;
    private NotificationViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_notifications, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Initialize Views
        recyclerView = view.findViewById(R.id.recyclerViewNotifications);
        emptyStateView = view.findViewById(R.id.emptyStateView); // Initialize empty state view


        // 2. Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NotificationAdapter();
        recyclerView.setAdapter(adapter);

        // 3. Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(NotificationViewModel.class);

        // 4. Observe LiveData from Database
        viewModel.getAllNotifications().observe(getViewLifecycleOwner(), notifications -> {
            if (notifications == null || notifications.isEmpty()) {
                // Show Empty State, Hide RecyclerView
                recyclerView.setVisibility(View.GONE);
                emptyStateView.setVisibility(View.VISIBLE);
            } else {
                // Hide Empty State, Show RecyclerView
                recyclerView.setVisibility(View.VISIBLE);
                emptyStateView.setVisibility(View.GONE);
                adapter.setNotifications(notifications);
            }
        });

        // 5. Handle Click Events
        adapter.setOnItemClickListener(record -> {
            // A. Mark as Read immediately in UI and Database
            if (!record.isViewed()) {
                viewModel.markAsRead(record.getId());
            }

            // B. Show Detailed Alert Dialog
            showNotificationDetailsDialog(record);
        });
    }

    private void showNotificationDetailsDialog(NotificationRecord record) {
        // Format Timestamp to Readable Date/Time
        String formattedDate = getDate(record.getTimestamp());

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(record.getTitle());

        // Construct the message details
        StringBuilder details = new StringBuilder();
        details.append(record.getMessage());
        details.append("\n\n");
        details.append("🕒 Received: ").append(formattedDate);
        if (record.getPetName() != null && !record.getPetName().isEmpty()) {
            details.append("\n🐾 Pet: ").append(record.getPetName());
        }

        builder.setMessage(details.toString());

        // "View Profile" Button Logic
        builder.setPositiveButton("View Profile", (dialog, which) -> {
            if (record.getPetId() != -1) {
                Intent intent = new Intent(requireContext(), DashboardActivity.class);
                intent.putExtra("PET_ID", String.valueOf(record.getPetId()));
                startActivity(intent);
            } else {
                Toast.makeText(getContext(), "Profile not available", Toast.LENGTH_SHORT).show();
            }
        });

        // "Close" Button
        builder.setNegativeButton("Close", (dialog, which) -> dialog.dismiss());

        // Show Dialog
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    // Helper to format timestamp
    private String getDate(long time) {
        Calendar cal = Calendar.getInstance(Locale.ENGLISH);
        cal.setTimeInMillis(time);
        return DateFormat.format("dd-MM-yyyy hh:mm a", cal).toString();
    }
}
