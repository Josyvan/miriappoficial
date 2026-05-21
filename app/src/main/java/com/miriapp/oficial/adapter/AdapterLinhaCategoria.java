package com.miriapp.oficial.adapter;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.appcompat.widget.AppCompatTextView;

import com.miriapp.oficial.R;
import com.miriapp.oficial.entity.Categoria;

import java.util.List;

public class AdapterLinhaCategoria extends BaseAdapter  {
    private final List<Categoria> categoria;
    private final Activity act;
    StringBuilder str = new StringBuilder();

    public  AdapterLinhaCategoria(List<Categoria> categoria, Activity act){
        this.act = act;
        this.categoria = categoria;
    }

    @Override
    public int getCount() {
        return categoria.size();
    }

    @Override
    public Object getItem(int position) {
        return categoria.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = act.getLayoutInflater() .inflate(R.layout.linha_categoria, parent, false);
        Categoria curso = categoria.get(position);

        AppCompatTextView nome =  view.findViewById(R.id. txtNome_categoria);
        /**ImageView imagem = (ImageView)
                view.findViewById(R.id.lista_curso_personalizada_imagem); */

        nome.setText(curso.getNome());
      //  descricao.setText(curso.getDescricao());

        return view;
    }

}
