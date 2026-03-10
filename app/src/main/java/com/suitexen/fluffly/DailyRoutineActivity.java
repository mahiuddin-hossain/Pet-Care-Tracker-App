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
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.suitexen.fluffly.Fragments.*;
import com.suitexen.fluffly.viewmodel.DailyRoutineViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class DailyRoutineActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ImageView btnBack;
    private DailyRoutineViewModel viewModel;

    private int petId;

    private final String[] tabTitles = {
            "Feeding Schedule",
            "Walking & Exercise",
            "Potty/Bathroom Log",
            "Daily Grooming",
            "Playtime",
            "Daily Medication"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_daily_routine);

        // Get Pet ID from intent
        petId = getIntent().getIntExtra("PET_ID", -1);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(DailyRoutineViewModel.class);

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
        RoutinePagerAdapter pagerAdapter = new RoutinePagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        // Connect TabLayout with ViewPager2
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(tabTitles[position])
        ).attach();

        // Back button click listener
        btnBack.setOnClickListener(v -> finish());
    }

    // ViewPager2 Adapter
    private class RoutinePagerAdapter extends FragmentStateAdapter {

        public RoutinePagerAdapter(@NonNull AppCompatActivity activity) {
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
                    fragment = new FeedingScheduleFragment();
                    break;
                case 1:
                    fragment = new WalkingExerciseFragment();
                    break;
                case 2:
                    fragment = new PottyLogFragment();
                    break;
                case 3:
                    fragment = new DailyGroomingFragment();
                    break;
                case 4:
                    fragment = new PlaytimeFragment();
                    break;
                case 5:
                    fragment = new DailyMedicationFragment();
                    break;
                default:
                    fragment = new FeedingScheduleFragment();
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