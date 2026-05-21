package com.miriapp.oficial.fragments;

import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.github.paolorotolo.appintro.ISlidePolicy;
import com.miriapp.oficial.R;

public class Fragment_intro4 extends Fragment implements ISlidePolicy {
    AnimationDrawable anim;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View viewRoot =  inflater.inflate(R.layout.intro_fragment5, container,false);
        ConstraintLayout lay = viewRoot.findViewById(R.id.id_container_intro4);
        anim = (AnimationDrawable) lay.getBackground();
        anim.setEnterFadeDuration(6000);
        anim.setExitFadeDuration(2000);
        return viewRoot;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (anim != null && !anim.isRunning())
            anim.start();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (anim != null && !anim.isRunning())
            anim.start();
    }

    @Override
    public boolean isPolicyRespected() {
        return true;
    }

    @Override
    public void onUserIllegallyRequestedNextPage() {

    }
}
