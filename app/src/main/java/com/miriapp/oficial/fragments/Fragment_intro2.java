package com.miriapp.oficial.fragments;

import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.miriapp.oficial.R;

public class Fragment_intro2 extends Fragment {
    AnimationDrawable anim;
    TextView text_title;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View viewRoot =  inflater.inflate(R.layout.intro_fragment2, container,false);
        text_title  = viewRoot.findViewById(R.id.textView_intro2_title);
      ///  TransitionSet set  = new TransitionSet().addTransition(new ChangeBounds());
      // text_title.animate().x(50f).y(100f);
        ConstraintLayout lay = viewRoot.findViewById(R.id.id_container_intro2);
        anim = (AnimationDrawable) lay.getBackground();
        anim.setEnterFadeDuration(6000);
        anim.setExitFadeDuration(2000);
        return viewRoot;
    }

    @Override
    public void onResume() {
        super.onResume();
        /**ObjectAnimator animation = ObjectAnimator.ofFloat(text_title, "translationX", -500f,50);
        animation.setDuration(1000);
        animation.start();   */
       // text_title.animate().x(50f).y(100f).start();


       /** TranslateAnimation animate = new TranslateAnimation(-100,text_title.getWidth(),0,0);
        animate.setDuration(500);
        animate.setFillAfter(true);
        text_title.startAnimation(animate);  */
        if (anim != null && !anim.isRunning())
            anim.start();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (anim != null && anim.isRunning())
            anim.stop();
    }
}
