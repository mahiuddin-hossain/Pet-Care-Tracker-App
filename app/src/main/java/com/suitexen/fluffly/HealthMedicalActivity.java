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
import com.suitexen.fluffly.viewmodel.HealthMedicalViewModel;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class HealthMedicalActivity extends AppCompatActivity {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ImageView btnBack;
    private HealthMedicalViewModel viewModel;

    private int petId;

    private final String[] tabTitles = {
            "Vaccination",
            "Medication",
            "Weight & Growth",
            "Vet Visit",
            "Allergies & Precautions",
            "Symptom Journal"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_health_medical);

        // Get Pet ID from intent
        petId = getIntent().getIntExtra("PET_ID", -1);

        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(HealthMedicalViewModel.class);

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
        HealthPagerAdapter pagerAdapter = new HealthPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        // Connect TabLayout with ViewPager2
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(tabTitles[position])
        ).attach();

        // Back button click listener
        btnBack.setOnClickListener(v -> finish());


    }

    private void handleAddAction(int tabPosition) {
        if (petId == -1) {
            return;
        }
        // BottomSheet logic removed. You can add new logic here if needed.
    }

    // ViewPager2 Adapter
    private class HealthPagerAdapter extends FragmentStateAdapter {

        public HealthPagerAdapter(@NonNull AppCompatActivity activity) {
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
                    fragment = new VaccinationFragment();
                    break;
                case 1:
                    fragment = new MedicationFragment();
                    break;
                case 2:
                    fragment = new WeightGrowthFragment();
                    break;
                case 3:
                    fragment = new VetVisitFragment();
                    break;
                case 4:
                    fragment = new AllergiesFragment();
                    break;
                case 5:
                    fragment = new SymptomJournalFragment();
                    break;
                default:
                    fragment = new VaccinationFragment();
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