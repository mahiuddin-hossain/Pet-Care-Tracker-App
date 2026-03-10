package com.suitexen.fluffly.Fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.adapter.DailyAgendaAdapter;
import com.suitexen.fluffly.models.AgendaItem;
import com.suitexen.fluffly.viewmodel.DailyAgendaViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DailyAgendaFragment extends Fragment {

    private static final String TAG = "DailyAgendaFragment";

    private RecyclerView recyclerViewAgenda;
    private TextView tvSelectedDate, tvEmptyAgenda;
    private ImageView btnCalendar;
    private LinearLayout weekDaysContainer;

    private DailyAgendaViewModel viewModel;
    private DailyAgendaAdapter adapter;
    private int petId;
    private Calendar selectedDate;
    private Observer<List<AgendaItem>> currentObserver;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            petId = getArguments().getInt("PET_ID", -1);
            Log.d(TAG, "Pet ID: " + petId);
        }
        selectedDate = Calendar.getInstance(); // Today by default
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_daily_agenda, container, false);

        initViews(view);
        setupViewModel();
        setupRecyclerView();
        setupWeekCalendar();
        loadAgendaForDate(selectedDate);

        return view;
    }

    private void initViews(View view) {
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);
        tvEmptyAgenda = view.findViewById(R.id.tvEmptyAgenda);
        btnCalendar = view.findViewById(R.id.btnCalendar);
        recyclerViewAgenda = view.findViewById(R.id.recyclerViewAgenda);
        weekDaysContainer = view.findViewById(R.id.weekDaysContainer);

        // Calendar Button Click
        btnCalendar.setOnClickListener(v -> openFullCalendar());

        updateHeaderDate();
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(DailyAgendaViewModel.class);
    }

    private void setupRecyclerView() {
        adapter = new DailyAgendaAdapter(new ArrayList<>(), getContext());
        recyclerViewAgenda.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewAgenda.setAdapter(adapter);

        // Item Click Listener
        adapter.setOnItemClickListener(item -> {
            Log.d(TAG, "Item clicked: " + item.getTitle());
            viewModel.toggleItemStatus(item);
        });
    }

    private void setupWeekCalendar() {
        weekDaysContainer.removeAllViews();

        Calendar weekStart = (Calendar) selectedDate.clone();
        weekStart.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);

        for (int i = 0; i < 7; i++) {
            View dayView = createDayView(weekStart, i);
            weekDaysContainer.addView(dayView);
            weekStart.add(Calendar.DATE, 1);
        }
    }

    private View createDayView(Calendar date, int index) {
        LinearLayout dayLayout = new LinearLayout(getContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dayLayout.setLayoutParams(params);
        dayLayout.setOrientation(LinearLayout.VERTICAL);
        dayLayout.setGravity(android.view.Gravity.CENTER);
        dayLayout.setPadding(8, 8, 8, 8);

        // Day Label
        TextView tvDay = new TextView(getContext());
        String dayLabel = new SimpleDateFormat("E", Locale.getDefault()).format(date.getTime()).substring(0, 1);
        tvDay.setText(dayLabel);
        tvDay.setTextSize(12);
        tvDay.setTextColor(Color.parseColor("#9E9E9E"));
        tvDay.setGravity(android.view.Gravity.CENTER);

        // Date Number
        TextView tvDate = new TextView(getContext());
        tvDate.setText(String.valueOf(date.get(Calendar.DAY_OF_MONTH)));
        tvDate.setTextSize(16);
        tvDate.setGravity(android.view.Gravity.CENTER);
        tvDate.setPadding(12, 12, 12, 12);

        // Highlight selected date
        boolean isSelected = isSameDay(date, selectedDate);
        if (isSelected) {
            tvDate.setBackgroundResource(R.drawable.selected_date_background);
            tvDate.setTextColor(Color.WHITE);
        } else {
            tvDate.setTextColor(Color.parseColor("#212121"));
            tvDate.setBackgroundColor(Color.TRANSPARENT);
        }

        Calendar finalDate = (Calendar) date.clone();
        dayLayout.setOnClickListener(v -> {
            selectedDate = finalDate;
            updateHeaderDate();
            setupWeekCalendar(); // Refresh calendar to show new selection
            loadAgendaForDate(selectedDate); // Load agenda for new date
        });

        dayLayout.addView(tvDay);
        dayLayout.addView(tvDate);

        return dayLayout;
    }

    private void loadAgendaForDate(Calendar date) {
        long dateTimestamp = getStartOfDay(date);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Log.d(TAG, "Loading agenda for petId: " + petId + ", date: " + sdf.format(date.getTime()));

        // Remove previous observer if exists
        if (currentObserver != null) {
            viewModel.getAgendaForDate(petId, dateTimestamp).removeObserver(currentObserver);
        }

        // Create new observer
        currentObserver = agendaItems -> {
            Log.d(TAG, "Received agenda items: " + (agendaItems != null ? agendaItems.size() : "null"));

            if (agendaItems == null || agendaItems.isEmpty()) {
                recyclerViewAgenda.setVisibility(View.GONE);
                tvEmptyAgenda.setVisibility(View.VISIBLE);
                Log.d(TAG, "No agenda items - showing empty state");
            } else {
                recyclerViewAgenda.setVisibility(View.VISIBLE);
                tvEmptyAgenda.setVisibility(View.GONE);
                adapter.updateItems(agendaItems);
                Log.d(TAG, "Updated adapter with " + agendaItems.size() + " items");

                // Debug: Print all items
                for (AgendaItem item : agendaItems) {
                    Log.d(TAG, "Item: " + item.getTitle() + " at " + item.getTime() + " - Status: " + item.getStatus());
                }
            }
        };

        // Observe with new observer
        viewModel.getAgendaForDate(petId, dateTimestamp).observe(getViewLifecycleOwner(), currentObserver);
    }

    private void updateHeaderDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault());
        tvSelectedDate.setText(sdf.format(selectedDate.getTime()));
    }

    private void openFullCalendar() {
        // Navigate to EventViewFragment
        Log.d(TAG, "Open full calendar clicked");
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private long getStartOfDay(Calendar cal) {
        Calendar start = (Calendar) cal.clone();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        return start.getTimeInMillis();
    }
}