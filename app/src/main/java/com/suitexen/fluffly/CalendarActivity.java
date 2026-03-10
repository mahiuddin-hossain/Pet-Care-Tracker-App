package com.suitexen.fluffly;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.suitexen.fluffly.Fragments.EventViewFragment;
import com.suitexen.fluffly.Fragments.DailyAgendaFragment;
import com.suitexen.fluffly.Fragments.AddEventFragment;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class CalendarActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ImageView btnBack;


    private int petId;

    private final String[] tabTitles = {
            "Event",
            "Daily Agenda",
            "Add Event"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_calendar);

        // Get Pet ID from intent
        petId = getIntent().getIntExtra("PET_ID", -1);



        // Initialize views
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        btnBack = findViewById(R.id.btnBack);

        // Handle window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Setup ViewPager with adapter
        CalendarPagerAdapter pagerAdapter = new CalendarPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        // Connect TabLayout with ViewPager2
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(tabTitles[position])
        ).attach();

        // Back button click listener
        btnBack.setOnClickListener(v -> finish());
    }

    // ViewPager2 Adapter
    private class CalendarPagerAdapter extends FragmentStateAdapter {

        public CalendarPagerAdapter(@NonNull AppCompatActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            Bundle bundle = new Bundle();
            bundle.putInt("PET_ID", petId);

            Fragment fragment;
            switch (position) {
                case 0:
                    fragment = new EventViewFragment();
                    break;
                case 1:
                    fragment = new DailyAgendaFragment();
                    break;
                case 2:
                    fragment = new AddEventFragment();
                    break;
                default:
                    fragment = new EventViewFragment();
            }
            fragment.setArguments(bundle);
            return fragment;
        }

        @Override
        public int getItemCount() {
            return tabTitles.length;
        }
    }
}