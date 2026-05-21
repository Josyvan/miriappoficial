package com.miriapp.oficial.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.miriapp.oficial.R;
import com.squareup.picasso.Picasso;

public class ImagemDialogoFragmento extends DialogFragment implements View.OnClickListener {

    public ImageView ivClose, iv_arrowLeft, iv_arrowRight, ivImagem;

      static int COUNT_PLUS = 1;
      static int COUNT_LESS = -1;

      int imagePosition = 0;
      String url_image = "";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
         View root  = inflater.inflate(R.layout.fragmento_zoom_fullscrem, container, false);
         ivClose = root.findViewById(R.id.iv_close);
         iv_arrowLeft = root.findViewById(R.id.iv_arrow_left);
         iv_arrowRight = root.findViewById(R.id.iv_arrow_right);
         ivImagem = root.findViewById(R.id.iv_image);
         ivClose.setOnClickListener(this);
         iv_arrowLeft.setOnClickListener(this);
         iv_arrowRight.setOnClickListener(this);
         iv_arrowRight.setVisibility(View.GONE);
         iv_arrowLeft.setVisibility(View.GONE);
         int posicao =getArguments().getInt("posicao");
         switch (posicao){
             case 1:
                 url_image  =getArguments().getString("img1");
                 imagePosition =1;
                 break;
             case 2 :
                 url_image  =getArguments().getString("img2");
                 imagePosition =2;
                 break;
             case 3 :
                 url_image  =getArguments().getString("img3");
                 imagePosition =3;
                 break;
         }
         setImage(false,posicao );
        return root;
    }

    @Override
    public void onClick(View v) {
       switch (v.getId()){
           case R.id.iv_close:
               close();
               break;
           case R.id.iv_arrow_left:
               anteriorImagem();
               break;
           case R.id.iv_arrow_right:
               proximaImagem();
               break;

       }

    }
    private void anteriorImagem() {
        setImage(true,COUNT_LESS);
    }
    private void proximaImagem(){
       setImage(true,COUNT_PLUS);
    }
    public void setImage(boolean aplicarContador, int typCont){

      Picasso.get().load(url_image).into(ivImagem);
      verifyButtons();
    }
    /*
     * Verificação se os botões passadores de imagem podem ou não
     * permanecer em tela de acordo com a posição atual da imagem
     * em exibição.
     * */

    private void verifyButtons() {
      /**  if(imagePosition == 1){
            iv_arrowLeft.setVisibility(View.GONE);
        }else{
            iv_arrowLeft.setVisibility(View.VISIBLE);
        }

        if(imagePosition == 3){
            iv_arrowRight.setVisibility(View.GONE);
        }else{
            iv_arrowRight.setVisibility(View.VISIBLE);
        }  */
    }

    private void close() {
        dismiss();
    }
}
