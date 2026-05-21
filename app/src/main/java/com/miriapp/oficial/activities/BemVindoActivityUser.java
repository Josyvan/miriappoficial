package com.miriapp.oficial.activities;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager.widget.ViewPager;

import com.itsronald.widget.ViewPagerIndicator;
import com.miriapp.oficial.R;
import com.miriapp.oficial.adapter.ViewPagerAdapter;
import com.miriapp.oficial.fragments.FragmentBemVindo1;
import com.miriapp.oficial.fragments.FragmentBemVindo2;
import com.miriapp.oficial.fragments.FragmentBemVindo3;

public class BemVindoActivityUser extends AppCompatActivity {
    private ViewPager viewPager;
    Button button_iniciar;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bem_vindo_user);
        viewPager =  findViewById(R.id.view_pager_bem_vindo);
        button_iniciar = findViewById(R.id.btn_bem_vindo_usuario_começar);
        final ViewPager.LayoutParams layoutParams = new ViewPager.LayoutParams();
        layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
        layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        layoutParams.gravity = Gravity.BOTTOM;


        final ViewPagerIndicator viewPagerIndicator = new ViewPagerIndicator(BemVindoActivityUser.this);
        viewPagerIndicator.setSelectedDotColor(getResources().getColor(R.color.primaryDarkColor));
        viewPagerIndicator.setUnselectedDotColor(getResources().getColor(R.color.red));
        viewPager.addView(viewPagerIndicator, layoutParams);

        ViewPagerAdapter viewPagerAdapter = new ViewPagerAdapter(getSupportFragmentManager());


        viewPagerAdapter.addFragment(new FragmentBemVindo1(), "");
        viewPagerAdapter.addFragment(new FragmentBemVindo2(), "");
        viewPagerAdapter.addFragment(new FragmentBemVindo3(), "");

        viewPager.setAdapter(viewPagerAdapter);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.primaryColor));
        }
    }
}
