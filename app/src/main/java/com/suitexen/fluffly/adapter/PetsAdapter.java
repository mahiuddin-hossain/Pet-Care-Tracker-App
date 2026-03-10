package com.suitexen.fluffly.adapter;

import android.content.Context;
import android.net.Uri;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suitexen.fluffly.R;
import com.suitexen.fluffly.data.entity.Pet;
import com.suitexen.fluffly.utils.ImageUtil;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class PetsAdapter extends RecyclerView.Adapter<PetsAdapter.PetViewHolder> {

    private List<Pet> pets;
    private OnPetClickListener listener;
    private int selectedPosition = 0;

    public interface OnPetClickListener {
        void onPetClick(Pet pet, int position);
        void onAddNewClick();
    }

    public PetsAdapter(OnPetClickListener listener) {
        this.pets = new ArrayList<>();
        this.listener = listener;
    }

    public void setPets(List<Pet> pets) {
        this.pets = pets;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pet, parent, false);
        return new PetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        if (position < pets.size()) {
            // Regular pet item
            Pet pet = pets.get(position);
            holder.bind(pet, position);
        } else {
            // Add new pet item
            holder.bindAddNew();
        }
    }

    @Override
    public int getItemCount() {
        return pets.size() + 1; // +1 for "Add New" button
    }

    public void setSelectedPosition(int position) {
        int previousPosition = selectedPosition;
        selectedPosition = position;
        notifyItemChanged(previousPosition);
        notifyItemChanged(selectedPosition);
    }

    class PetViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewAddIcon;
        CircleImageView imageViewPet;
        TextView textViewPetName;
        View viewSelectionRing;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewPet = itemView.findViewById(R.id.imageViewPet);
            imageViewAddIcon = itemView.findViewById(R.id.imageViewAddIcon);
            textViewPetName = itemView.findViewById(R.id.textViewPetName);
            viewSelectionRing = itemView.findViewById(R.id.viewSelectionRing);
        }

        public void bind(Pet pet, int position) {
            Context context = itemView.getContext();

            // 1. Reset Visibility for Normal Pet
            imageViewAddIcon.setVisibility(View.GONE);
            imageViewPet.setVisibility(View.VISIBLE);

            // Set border width
            int borderWidthPx = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    4,
                    context.getResources().getDisplayMetrics()
            );
            imageViewPet.setBorderWidth(borderWidthPx);
            imageViewPet.setBorderColor(context.getColor(android.R.color.white));

            // 2. Set Text
            textViewPetName.setText(pet.getName());
            textViewPetName.setTextColor(context.getColor(android.R.color.black));

            // 3. Load Image using imagePath instead of photoUri
            if (pet.getImagePath() != null && !pet.getImagePath().isEmpty()) {
                try {
                    Uri imageUri = Uri.parse(pet.getImagePath());
                    ImageUtil.loadImageFromUri(context, imageUri, imageViewPet, R.drawable.placeholder_pet);
                } catch (Exception e) {
                    imageViewPet.setImageResource(R.drawable.placeholder_pet);
                }
            } else {
                imageViewPet.setImageResource(R.drawable.placeholder_pet);
            }

            // 4. Selection Logic
            if (pet.isSelected() || position == selectedPosition) {
                viewSelectionRing.setVisibility(View.VISIBLE);
            } else {
                viewSelectionRing.setVisibility(View.GONE);
            }

            // Click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    setSelectedPosition(position);
                    listener.onPetClick(pet, position);
                }
            });
        }

        public void bindAddNew() {
            Context context = itemView.getContext();

            // 1. Setup for "Add New" look
            viewSelectionRing.setVisibility(View.GONE);
            textViewPetName.setText("Add New");
            textViewPetName.setTextColor(context.getColor(android.R.color.black));

            // 2. Image Logic for Add Button
            imageViewPet.setVisibility(View.VISIBLE);
            imageViewPet.setBorderWidth(0);
            imageViewPet.setImageResource(R.color.add_pet_background);

            // 3. Show Plus Icon on top
            imageViewAddIcon.setVisibility(View.VISIBLE);

            // Click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddNewClick();
                }
            });
        }
    }
}