package com.miriapp.oficial.adapter;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.miriapp.oficial.R;
import com.miriapp.oficial.entity.Saldo;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * Created by josivan-nt on 30/07/2018.
 */

public class AdapterLinhaSaldo extends BaseAdapter {

    List<Saldo> listaSaldo;
    Activity activity;
    public AdapterLinhaSaldo(List<Saldo> list, Activity activity){
        this.listaSaldo = list;
        this.activity = activity;
    }
    @Override
    public int getCount() {
        return listaSaldo.size();
    }

    @Override
    public Object getItem(int position) {
        return listaSaldo.get(position);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int position, View view, ViewGroup viewGroup) {
       View v = activity.getLayoutInflater().inflate(R.layout.linha_saldo, viewGroup,false);
        Saldo saldo = listaSaldo.get(position);
        TextView valorSaldo = v.findViewById(R.id.txt_saldo);
        TextView dataSaldo= v.findViewById(R.id.txt_dt_expiracao_saldo);
         TextView horaSaldo = v.findViewById(R.id.txt_hora_expiracao_saldo);

        SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat dtHora = new SimpleDateFormat("HH:mm:ss");

        NumberFormat format=NumberFormat.getCurrencyInstance(new Locale("pt","BR"));
          double  saldoPorPrduto = saldo.getSaldo();
         if(saldoPorPrduto < 0){
             saldoPorPrduto = 0;
         }
        valorSaldo.setText(format.format(saldoPorPrduto));
        horaSaldo.setText(dtHora.format(saldo.getDate()));
        dataSaldo.setText(dtData.format(saldo.getDate()));


        return v;
    }

}
