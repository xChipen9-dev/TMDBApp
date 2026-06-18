package com.example.tmdbapp.ui.list;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.tmdbapp.ui.list.peliculas.PeliculasFragment;
import com.example.tmdbapp.ui.list.tv.TvFragment;

public class ListPagerAdapter extends FragmentStateAdapter {

    public ListPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) return new PeliculasFragment();
        return new TvFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
