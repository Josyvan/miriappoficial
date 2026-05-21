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

public class AdapterLinhaRecarga extends BaseAdapter {
    List<ParseObject> listaRecarga;
    Activity activity;
    public AdapterLinhaRecarga(List<ParseObject> list, Activity activity){
        this.listaRecarga = list;
        this.activity = activity;
    }
    @Override
    public int getCount() {
        return listaRecarga.size();
    }

    @Override
    public Object getItem(int position) {
        return listaRecarga.get(position);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int position, View view, ViewGroup viewGroup) {
        View v = activity.getLayoutInflater().inflate(R.layout.linha_recarga, viewGroup,false);
        ParseObject recarga = listaRecarga.get(position);
        TextView valorRecarga = v.findViewById(R.id.txtRecargaValor);
        TextView dataRecarga= v.findViewById(R.id.txtRecargaData);
        TextView horaRecarga = v.findViewById(R.id.txtReacargaHora);

        SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat dtHora = new SimpleDateFormat("HH:mm:ss");

        NumberFormat format=NumberFormat.getCurrencyInstance(new Locale("pt","BR"));
        double  preco = recarga.getDouble("recarga");
        valorRecarga.setText(format.format(preco));
        horaRecarga.setText(dtHora.format(recarga.getCreatedAt()));
        dataRecarga.setText(dtData.format(recarga.getCreatedAt()));


        return v;
    }

}
