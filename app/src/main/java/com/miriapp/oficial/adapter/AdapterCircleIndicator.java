package com.miriapp.oficial.adapter;


import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by josivan-nt on 16/01/2018.
 */

public class AdapterCircleIndicator extends FragmentStatePagerAdapter {
    private List<Fragment> fragments = new ArrayList<>();
   // private List<String> titulos = new ArrayList<>();

    public AdapterCircleIndicator(FragmentManager fm) {
        super(fm);
    }
    @Override
    public Fragment getItem(int position) {
        return fragments.get(position);
    }

    @Override
    public int getCount() {
        return fragments.size();
    }
    public void addFragment(Fragment fragment) {
        fragments.add(fragment);
     //   titulos.add(titulo);
    }
}
