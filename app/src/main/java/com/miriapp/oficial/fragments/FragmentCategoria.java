package com.miriapp.oficial.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.miriapp.oficial.R;
import com.miriapp.oficial.adapter.CategoriaAdapter;
import com.miriapp.oficial.util.CategoriaEnum;

import java.util.ArrayList;
import java.util.List;

public class FragmentCategoria extends Fragment {
    List<String> listaCategoria;
    CategoriaAdapter categoriaAdapter;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View viewRoot =  inflater.inflate(R.layout.fragment_categoria_lista, container,false);
        RecyclerView recyclerViewCategoria= viewRoot.findViewById(R.id.recycleview_categoria);
        listaCategoria = new ArrayList<>();

        for(CategoriaEnum categoriaEnum : CategoriaEnum.values()){
            /**
             Categoria c = new Categoria();
             c.setNome(categoriaEnum.getDescricao());  */
            // 🐛 CORREÇÃO: antes comparava com a string "Selecione a  categoria.."
            // (sem emoji, espaço duplo, só 2 pontos) contra a descrição real do
            // enum "📋 Selecione a categoria..." — nunca batia, então o item
            // "placeholder" nunca era filtrado e aparecia na lista como se
            // fosse uma categoria de verdade. Agora comparamos pelo próprio
            // enum, que é à prova de erro de digitação no texto.
            if (categoriaEnum != CategoriaEnum.SELECIONAR) {
                listaCategoria.add(categoriaEnum.getDescricao());
            }

        }
        categoriaAdapter = new CategoriaAdapter(listaCategoria,getContext());
        recyclerViewCategoria.setAdapter(categoriaAdapter);
        recyclerViewCategoria.setLayoutManager(new LinearLayoutManager(getContext(),RecyclerView.VERTICAL,false));
        recyclerViewCategoria.setItemAnimator( new DefaultItemAnimator());

        return viewRoot;
    }




}