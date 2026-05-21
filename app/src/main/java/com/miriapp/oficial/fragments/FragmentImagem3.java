package com.miriapp.oficial.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;


import com.miriapp.oficial.R;
import com.squareup.picasso.Picasso;

public class FragmentImagem3 extends Fragment {

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        final String img3 =getArguments().getString("img3");
        View viewRoot =  inflater.inflate(R.layout.img3_fragment, container,false);
        final RelativeLayout lytLoading = viewRoot.findViewById(R.id.lytLoadingImg3);
        lytLoading.setVisibility(View.VISIBLE);

        AppCompatImageView image3 =viewRoot.findViewById(R.id.img3);
        if(img3 != null && !img3.isEmpty()){
          //  Glide.with(getContext()).load(image3).apply(new RequestOptions().override(720,700).placeholder(R.color.placeholder_grey_20).centerCrop()).into(image3);
            Picasso.get().load(img3)
                    .resize(720,700).placeholder(R.color.placeholder_grey_20).into(image3);
            image3.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    FragmentTransaction manager = getFragmentManager().beginTransaction();
                    ImagemDialogoFragmento imagemDialogoFragmento = new ImagemDialogoFragmento();
                    Bundle bundle = new Bundle();
                    bundle.putInt("posicao", 3);
                    bundle.putString("img3", img3);
                    imagemDialogoFragmento.setArguments(bundle);
                    imagemDialogoFragmento.show(manager, "frag");
                }
            });
        }else{
            lytLoading.setVisibility(View.GONE);
        }

        return viewRoot;
    }


}
