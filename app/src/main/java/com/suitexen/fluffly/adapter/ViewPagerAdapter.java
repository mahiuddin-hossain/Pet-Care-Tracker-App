package com.suitexen.fluffly.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.suitexen.fluffly.Fragments.NotificationsFragment;
import com.suitexen.fluffly.Fragments.PetsFragment;


public class ViewPagerAdapter extends FragmentStateAdapter {

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new PetsFragment();
            case 1:
                return new NotificationsFragment();
            default:
                return new PetsFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2; // Number of fragments
    }
}