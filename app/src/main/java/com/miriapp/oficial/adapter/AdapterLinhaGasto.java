package com.miriapp.oficial.adapter;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.miriapp.oficial.R;
import com.parse.ParseObject;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * Created by josivan-nt on 30/07/2018.
 */

public class AdapterLinhaGasto extends BaseAdapter {

    List<ParseObject> listaGasto;
    Activity activity;
    public AdapterLinhaGasto(List<ParseObject> list, Activity activity){
        this.listaGasto = list;
        this.activity = activity;
    }
    @Override
    public int getCount() {
        return listaGasto.size();
    }

    @Override
    public Object getItem(int position) {
        return listaGasto.get(position);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int position, View view, ViewGroup viewGroup) {
       View v = activity.getLayoutInflater().inflate(R.layout.linha_gastos, viewGroup,false);
        ParseObject gasto = listaGasto.get(position);
        TextView valorGasto = v.findViewById(R.id.txt_lg_valor);
        TextView dataGasto= v.findViewById(R.id.txt_lg_data);
         TextView horaGasto = v.findViewById(R.id.txt_lg_hora);

        SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat dtHora = new SimpleDateFormat("HH:mm:ss");

        NumberFormat format=NumberFormat.getCurrencyInstance(new Locale("pt","BR"));
        double  preco = gasto.getDouble("gasto");
        valorGasto.setText(format.format(preco));
        horaGasto.setText(dtHora.format(gasto.getCreatedAt()));
        dataGasto.setText(dtData.format(gasto.getCreatedAt()));


        return v;
    }

}
