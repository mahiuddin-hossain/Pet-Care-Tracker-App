package com.suitexen.fluffly.Fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.AddPetActivity;
import com.suitexen.fluffly.DashboardActivity;
import com.suitexen.fluffly.R;
import com.suitexen.fluffly.UserProfileActivity;
import com.suitexen.fluffly.adapter.PetsAdapter;
import com.suitexen.fluffly.data.entity.Pet;
import com.suitexen.fluffly.utils.ImageUtil;
import com.suitexen.fluffly.utils.SharedPrefManager;
import com.suitexen.fluffly.viewmodel.PetViewModel;
import com.suitexen.fluffly.viewmodel.UserViewModel;

import java.util.Calendar;

public class PetsFragment extends Fragment implements PetsAdapter.OnPetClickListener {

    private static final String TAG = "PetsFragment";
    private TextView textViewGreeting, textViewWelcome;
    private ImageView imageViewUserProfile;
    private RecyclerView recyclerViewPets;

    CardView cardViewUserProfile;

    private PetViewModel petViewModel;
    private UserViewModel userViewModel;
    private PetsAdapter petsAdapter;
    private SharedPrefManager prefManager;
    private ProgressBar progressBarPets;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pets, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModels();
        setupRecyclerView();
        loadUserDataFromPreferences();
        observeData();
    }

    private void initViews(View view) {
        textViewGreeting = view.findViewById(R.id.textViewGreeting);
        textViewWelcome = view.findViewById(R.id.textViewWelcome);
        imageViewUserProfile = view.findViewById(R.id.imageViewUserProfile);
        recyclerViewPets = view.findViewById(R.id.recyclerViewPets);
        prefManager = SharedPrefManager.getInstance(requireContext());
        cardViewUserProfile = view.findViewById(R.id.cardViewUserProfile);
        progressBarPets = view.findViewById(R.id.progressBarPets);

        cardViewUserProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                Intent intent = new Intent(getActivity(), UserProfileActivity.class);
                startActivity(intent);


            }
        });
    }

    private void setupViewModels() {
        petViewModel = new ViewModelProvider(requireActivity()).get(PetViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    private void setupRecyclerView() {
        petsAdapter = new PetsAdapter(this);

        GridLayoutManager layoutManager = new GridLayoutManager(requireContext(), 3);
        recyclerViewPets.setLayoutManager(layoutManager);
        recyclerViewPets.setAdapter(petsAdapter);
        recyclerViewPets.setHasFixedSize(false);
    }

    private void loadUserDataFromPreferences() {
        String userName = prefManager.getUserName();
        String profileUri = prefManager.getUserProfileUri();

        if (!userName.isEmpty()) {
            textViewWelcome.setText("Hello, " + userName + " 👋");
            Log.d(TAG, "User name loaded: " + userName);
        }

        if (!profileUri.isEmpty()) {
            try {
                Uri imageUri = Uri.parse(profileUri);

                try {
                    requireActivity().getContentResolver().takePersistableUriPermission(
                            imageUri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                } catch (SecurityException e) {
                    Log.w(TAG, "Could not take persistable permission: " + e.getMessage());
                }

                ImageUtil.loadImageFromUri(requireContext(), imageUri, imageViewUserProfile, R.drawable.ic_user_profile);
                Log.d(TAG, "Profile image loaded from URI: " + profileUri);
            } catch (Exception e) {
                Log.e(TAG, "Error loading profile image: " + e.getMessage());
                imageViewUserProfile.setImageResource(R.drawable.ic_user_profile);
            }
        } else {
            Log.d(TAG, "No profile image URI found");
            imageViewUserProfile.setImageResource(R.drawable.ic_user_profile);
        }
    }

    private void observeData() {
        userViewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                String userName = user.getName();
                String profileUri = user.getProfileImageUri();

                textViewWelcome.setText("Hello, " + userName + " 👋");
                prefManager.setUserName(userName);

                if (profileUri != null && !profileUri.isEmpty()) {
                    try {
                        Uri imageUri = Uri.parse(profileUri);

                        try {
                            requireActivity().getContentResolver().takePersistableUriPermission(
                                    imageUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (SecurityException e) {
                            Log.w(TAG, "Could not take persistable permission: " + e.getMessage());
                        }

                        ImageUtil.loadImageFromUri(requireContext(), imageUri, imageViewUserProfile, R.drawable.ic_user_profile);
                        prefManager.setUserProfileUri(profileUri);
                        Log.d(TAG, "Profile image updated from database: " + profileUri);
                    } catch (Exception e) {
                        Log.e(TAG, "Error loading profile image from database: " + e.getMessage());
                        imageViewUserProfile.setImageResource(R.drawable.ic_user_profile);
                    }
                } else {
                    imageViewUserProfile.setImageResource(R.drawable.ic_user_profile);
                }
            }
        });

        progressBarPets.setVisibility(View.VISIBLE);

        petViewModel.getAllPets().observe(getViewLifecycleOwner(), pets -> {
            if (pets != null) {
                petsAdapter.setPets(pets);
                progressBarPets.setVisibility(View.GONE);
                Log.d(TAG, "Pets loaded: " + pets.size());
            }
        });

        updateGreeting();
    }

    private void updateGreeting() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        String greeting;
        if (hour >= 5 && hour < 12) {
            greeting = "GOOD MORNING";
        } else if (hour >= 12 && hour < 17) {
            greeting = "GOOD AFTERNOON";
        } else if (hour >= 17 && hour < 21) {
            greeting = "GOOD EVENING";
        } else {
            greeting = "GOOD NIGHT";
        }

        textViewGreeting.setText(greeting);
    }

    @Override
    public void onPetClick(Pet pet, int position) {
        petViewModel.selectPet(pet.getId());

        Intent intent = new Intent(requireContext(), DashboardActivity.class);
        intent.putExtra("PET_ID", String.valueOf(pet.getId()));
        startActivity(intent);
    }

    @Override
    public void onAddNewClick() {
        Intent intent = new Intent(requireContext(), AddPetActivity.class);
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        updateGreeting();
        loadUserDataFromPreferences();
    }
}