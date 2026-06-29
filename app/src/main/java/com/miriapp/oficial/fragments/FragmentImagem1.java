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
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

public class FragmentImagem1 extends Fragment {
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        final String img1 = getArguments().getString("img1");
        View viewRoot = inflater.inflate(R.layout.img1_fragment, container, false);
        final RelativeLayout lytLoading = viewRoot.findViewById(R.id.lytLoadingImg1);
        lytLoading.setVisibility(View.VISIBLE);
        final AppCompatImageView image1 = viewRoot.findViewById(R.id.img1);
        if (img1 != null && !img1.isEmpty()) {
            Picasso.get()
                    .load(img1)
                    .placeholder(R.color.placeholder_grey_20)
                    .resize(720, 700)
                    .into(image1, new Callback() {
                        @Override
                        public void onSuccess() {
                            // ✅ Imagem carregada com sucesso — esconde o loading
                            lytLoading.setVisibility(View.GONE);
                        }

                        @Override
                        public void onError(Exception e) {
                            // ✅ Falhou ao carregar — esconde o loading mesmo assim,
                            // pra não ficar girando pra sempre
                            lytLoading.setVisibility(View.GONE);
                        }
                    });

            image1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    FragmentTransaction manager = getFragmentManager().beginTransaction();
                    ImagemDialogoFragmento imagemDialogoFragmento = new ImagemDialogoFragmento();
                    Bundle bundle = new Bundle();
                    bundle.putInt("posicao", 1);
                    bundle.putString("img1", img1);
                    imagemDialogoFragmento.setArguments(bundle);
                    imagemDialogoFragmento.show(manager, "frag");
                }
            });

        } else {
            lytLoading.setVisibility(View.GONE);
        }

        return viewRoot;
    }

}