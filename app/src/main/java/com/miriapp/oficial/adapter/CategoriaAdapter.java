package com.miriapp.oficial.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.miriapp.oficial.R;
import com.miriapp.oficial.activities.CategoriaActivity;

import java.util.List;


/**
 * Created by josivan-nt on 03/01/2018.
 */

public class CategoriaAdapter extends  RecyclerView.Adapter<CategoriaAdapter.ViewHolder> {

    private final List<String> lista_categoria;
    private final Context context;

    public CategoriaAdapter(List<String> categoria, Context context) {
        this.lista_categoria = categoria;
        this.context = context;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
       // MaterialCardView cardView;
        CardView cardView;
        AppCompatImageView imgCategroia;
        AppCompatTextView txtNome_categoria;
        public ViewHolder(final View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_categoria);
            imgCategroia =  itemView.findViewById(R.id.img_categoria);
            txtNome_categoria=  itemView.findViewById(R.id.txtNome_categoria);

        }
    }

    @Override
    public ViewHolder onCreateViewHolder(final ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.linha_categoria, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, final  int position) {
        final String categoria  = lista_categoria.get(position);
        holder.txtNome_categoria.setText((lista_categoria.get(position)));
        holder.cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent  i = new Intent(context, CategoriaActivity.class);
                i.putExtra("categoria",categoria);
                context.startActivity(i);
            }
        });
    }

    @Override
    public int getItemCount() {
        return lista_categoria.size();

    }
}
