package com.example.chickenfarmapp.Adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.chickenfarmapp.Fragments.FeedbackLogFragment;
import com.example.chickenfarmapp.Fragments.RunningStateFragment;

public class ViewPagerAdapter extends FragmentStateAdapter {

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new RunningStateFragment();
            case 1:
                return new FeedbackLogFragment();
            default:
                return new RunningStateFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2;  // Number of tabs (fragments)
    }
}
