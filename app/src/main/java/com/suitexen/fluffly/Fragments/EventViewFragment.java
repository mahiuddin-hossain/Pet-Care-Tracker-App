package com.suitexen.fluffly.Fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.models.EventItem;
import com.suitexen.fluffly.utils.EventDecorator;
import com.suitexen.fluffly.viewmodel.CalendarViewModel;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventViewFragment extends Fragment {

    private static final String TAG = "EventViewFragment";

    private MaterialCalendarView calendarView;
    private TextView tvMonthYear;
    private ImageView btnPrev, btnNext;
    private CalendarViewModel viewModel;
    private int petId;

    // Stores all loaded events
    private List<EventItem> masterEventList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_event_view, container, false);

        if (getArguments() != null) {
            petId = getArguments().getInt("PET_ID", -1);
        }

        if (petId == -1) {
            Toast.makeText(getContext(), "Error: Pet not found!", Toast.LENGTH_SHORT).show();
            return view;
        }

        initViews(view);
        setupViewModel();

        return view;
    }

    private void initViews(View view) {
        calendarView = view.findViewById(R.id.calendarView);
        tvMonthYear = view.findViewById(R.id.tvMonthYear);
        btnPrev = view.findViewById(R.id.btnPrevMonth);
        btnNext = view.findViewById(R.id.btnNextMonth);

        // Setup Calendar Basic Settings
        calendarView.setTopbarVisible(false);
        calendarView.setSelectedDate(CalendarDay.today());
        updateHeaderMonth(CalendarDay.today());

        // Buttons
        btnPrev.setOnClickListener(v -> {
            calendarView.goToPrevious();
            updateHeaderMonth(calendarView.getCurrentDate());
        });

        btnNext.setOnClickListener(v -> {
            calendarView.goToNext();
            updateHeaderMonth(calendarView.getCurrentDate());
        });

        // Date Click Listener
        calendarView.setOnDateChangedListener((widget, date, selected) -> {
            openBottomSheetForDate(date);
        });

        // Month Change Listener
        calendarView.setOnMonthChangedListener((widget, date) -> updateHeaderMonth(date));
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(CalendarViewModel.class);

        viewModel.getEventsForPet(petId).observe(getViewLifecycleOwner(), events -> {
            if (events != null) {
                masterEventList.clear();
                masterEventList.addAll(events);
                Log.d(TAG, "Events Loaded: " + masterEventList.size());
                updateCalendarDots();
            }
        });
    }

    private void updateCalendarDots() {
        calendarView.removeDecorators();
        List<CalendarDay> healthDates = new ArrayList<>();
        List<CalendarDay> medDates = new ArrayList<>();
        List<CalendarDay> routineDates = new ArrayList<>();

        for (EventItem item : masterEventList) {
            CalendarDay day = fromDate(item.getDate());

            switch (item.getType()) {
                case "Health":
                    healthDates.add(day);
                    break;
                case "Medication":
                    medDates.add(day);
                    break;
                default:
                    routineDates.add(day);
                    break;
            }
        }

        // Add dots (Red for Health, Orange for Meds, Green for Routine/Weight)
        if (!healthDates.isEmpty()) calendarView.addDecorator(new EventDecorator(Color.parseColor("#EF5350"), healthDates));
        if (!medDates.isEmpty()) calendarView.addDecorator(new EventDecorator(Color.parseColor("#FFA726"), medDates));
        if (!routineDates.isEmpty()) calendarView.addDecorator(new EventDecorator(Color.parseColor("#66BB6A"), routineDates));

        // Refresh view
        calendarView.invalidateDecorators();
    }

    private void openBottomSheetForDate(CalendarDay selectedDate) {
        List<EventItem> filteredList = new ArrayList<>();

        for (EventItem item : masterEventList) {
            if (isSameDay(item.getDate(), selectedDate)) {
                filteredList.add(item);
            }
        }

        // Format string for header
        Calendar cal = Calendar.getInstance();
        cal.set(selectedDate.getYear(), selectedDate.getMonth() - 1, selectedDate.getDay());
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMM dd", Locale.getDefault());
        String dateStr = sdf.format(cal.getTime());

        // Open Bottom Sheet
        EventListBottomSheet bottomSheet = EventListBottomSheet.newInstance(filteredList, dateStr);
        bottomSheet.show(getParentFragmentManager(), "EventSheet");
    }

    // Helper: Convert Date to CalendarDay
    private CalendarDay fromDate(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        return CalendarDay.from(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
    }

    // Helper: Check if dates match ignoring time
    private boolean isSameDay(Date date1, CalendarDay day2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);
        return cal1.get(Calendar.YEAR) == day2.getYear() &&
                (cal1.get(Calendar.MONTH) + 1) == day2.getMonth() &&
                cal1.get(Calendar.DAY_OF_MONTH) == day2.getDay();
    }

    private void updateHeaderMonth(CalendarDay date) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        cal.set(date.getYear(), date.getMonth() - 1, 1);
        tvMonthYear.setText(sdf.format(cal.getTime()));
    }
}