package com.suitexen.fluffly.adapter;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.google.android.material.textfield.TextInputEditText;

public class OnboardingPagerAdapter extends RecyclerView.Adapter<OnboardingPagerAdapter.PagerViewHolder> {

    private OnPageInteractionListener listener;
    private Uri selectedImageUri;

    public interface OnPageInteractionListener {
        void onGetStartedClicked();
        void onGoToFlufflyClicked(String userName);
        void onProfileImageClicked();
    }

    public OnboardingPagerAdapter(OnPageInteractionListener listener) {
        this.listener = listener;
    }

    // নতুন method যোগ করুন
    public void updateProfileImage(Uri imageUri) {
        this.selectedImageUri = imageUri;
        notifyItemChanged(1); // Profile page refresh করুন
    }

    @NonNull
    @Override
    public PagerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view;

        if (viewType == 0) {
            view = inflater.inflate(R.layout.page_welcome, parent, false);
            return new WelcomeViewHolder(view);
        } else {
            view = inflater.inflate(R.layout.page_profile, parent, false);
            return new ProfileViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull PagerViewHolder holder, int position) {
        holder.bind();
    }

    @Override
    public int getItemCount() {
        return 2;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    public abstract class PagerViewHolder extends RecyclerView.ViewHolder {
        public PagerViewHolder(@NonNull View itemView) {
            super(itemView);
        }
        public abstract void bind();
    }

    public class WelcomeViewHolder extends PagerViewHolder {
        private Button buttonGetStarted;

        public WelcomeViewHolder(@NonNull View itemView) {
            super(itemView);
            buttonGetStarted = itemView.findViewById(R.id.buttonGetStarted);
        }

        @Override
        public void bind() {
            buttonGetStarted.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGetStartedClicked();
                }
            });
        }
    }

    public class ProfileViewHolder extends PagerViewHolder {
        private View cardViewProfileImage;
        private Button buttonGoToFluffly;
        private TextInputEditText editTextName;
        private ImageView imageViewProfile;

        public ProfileViewHolder(@NonNull View itemView) {
            super(itemView);
            cardViewProfileImage = itemView.findViewById(R.id.cardViewProfileImage);
            buttonGoToFluffly = itemView.findViewById(R.id.buttonGoToFluffly);
            editTextName = itemView.findViewById(R.id.editTextName);
            imageViewProfile = itemView.findViewById(R.id.imageViewProfile);
        }

        @Override
        public void bind() {
            // Selected image থাকলে সেটি show করুন
            if (selectedImageUri != null) {
                imageViewProfile.setImageURI(selectedImageUri);
            }

            cardViewProfileImage.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProfileImageClicked();
                }
            });

            buttonGoToFluffly.setOnClickListener(v -> {
                if (listener != null) {
                    String userName = editTextName.getText().toString().trim();
                    listener.onGoToFlufflyClicked(userName);
                }
            });
        }
    }
}