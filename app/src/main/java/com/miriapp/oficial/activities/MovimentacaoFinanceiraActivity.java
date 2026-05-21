package com.miriapp.oficial.activities;

import android.os.AsyncTask;
import android.os.Bundle;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;


import com.miriapp.oficial.R;
import com.miriapp.oficial.adapter.AdapterLinhaGasto;
import com.miriapp.oficial.adapter.AdapterLinhaRecarga;
import com.miriapp.oficial.adapter.AdapterLinhaSaldo;
import com.miriapp.oficial.entity.Saldo;
import com.parse.GetCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import com.miriapp.oficial.util.TimeUtils;

public class MovimentacaoFinanceiraActivity extends AppCompatActivity {


    ListView listViewGasto;
    ListView listViewRecarga;
    ListView listViewSaldo;
    LinearLayoutCompat linearLayout;
    RelativeLayout rl_progress_finaceiro;
    CardView card_recarga, card_gasto, card_saldo;
    private  static String TITLE = "Meus Creditos";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movimentacacao_financeira);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbarCredito);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        //  estes codegos camão o botão home Botao Home
      //  getSupportActionBar().setHomeButtonEnabled(true);
      //  getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(TITLE);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        // toolbar.setNavigationIcon(R.drawable.ic_code_holo_dark);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //  Toast.makeText(CadastroUsuarioActivity.this, "Click sobre a navegacao", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        listViewGasto = (ListView) findViewById(R.id.lst_gasto);
        listViewRecarga =(ListView) findViewById(R.id.lst_recarga);
        listViewSaldo =(ListView) findViewById(R.id.lst_saldo);
        //  financeiro_progress = (ProgressBar) findViewById(R.id.financeiro_progress);
        rl_progress_finaceiro = (RelativeLayout) findViewById(R.id.rl_progresss_financeiro);
        card_recarga = (CardView) findViewById(R.id.card_recarga);
        card_gasto = (CardView) findViewById(R.id.card_gasto);
        card_saldo = (CardView) findViewById(R.id.card_saldo);
        linearLayout  = (LinearLayoutCompat) findViewById(R.id.linearLaout_carrega_historico);
        // pixelsValue / getResources().getDisplayMetrics().density;
        //  CardView.LayoutParams params = new CardView.LayoutParams(100,400);
        //   card_recarga.setLayoutParams(params);

        float dp = getResources().getDisplayMetrics().density;
        float dpAltura = getResources().getDisplayMetrics().heightPixels;
        float dpLargura = getResources().getDisplayMetrics().widthPixels;
        float dpXDpi = getResources().getDisplayMetrics().xdpi;
        float dpYDPi = getResources().getDisplayMetrics().ydpi;
        float  largura = 375*  dp ;
        // float altura = 110 *  dp ;
        double altura = dpAltura/32 * 6;
        card_recarga.getLayoutParams().height = (int) altura;
        card_recarga.getLayoutParams().width = (int) largura;
        card_gasto.getLayoutParams().height = (int) altura * 2;
        card_gasto.getLayoutParams().width = (int)largura;

        card_saldo.getLayoutParams().height = (int) altura;
        card_saldo.getLayoutParams().width = (int) largura;

        //  float dp = getResources().getDisplayMetrics().density;
        //  Log.i("DEnsidade", "de =="+dp);
        //  estes codegos camão o botão home Botao Home
        getSupportActionBar().setHomeButtonEnabled(true);
        //deletarGasto();
      //  new TarefaAtualizarSaldo().execute();
     ///   new TarefaCalculo().execute();
        try {

            Date dataServidor = TimeUtils.agora();

            TarefaAtualizaSaldo t =
                    new TarefaAtualizaSaldo();

            t.execute(dataServidor);

        } catch (Exception e) {

            rl_progress_finaceiro
                    .setVisibility(View.GONE);

            new AlertDialog.Builder(this)
                    .setMessage(
                            "Não foi possível sincronizar o horário.")
                    .setPositiveButton("Ok", null)
                    .show();
        }

    }

   /* private  void getAtualizarHoarario(){
        ParseQuery<ParseObject> query = ParseQuery.getQuery(Key_A.KEY_ATUALIZA_HORA_TABLE);
        query.getInBackground(Key_A.KEY_ATUALIZA_HORA_OBJECT_ID, new GetCallback<ParseObject>() {
            @Override
            public void done(final ParseObject object, ParseException e) {
                //  hideErrorView();
                if(e == null){
                    object.put("a","a");
                    object.saveInBackground(new SaveCallback() {
                        @Override
                        public void done(ParseException e) {
                            if(e== null){
                                //   Log.i("DataAtal", ""+object.getUpdatedAt());
                                TarefaAtualizaSaldo t = new TarefaAtualizaSaldo();
                                t.execute(object.getUpdatedAt());

                            }else {

                            }
                        }
                    });
                }else{

                }

            }
        });
    }*/
    private  class TarefaAtualizaSaldo extends AsyncTask<Date, Void, Void> {


        @Override
        protected Void doInBackground(Date... dates) {

            Date dataNow = dates[0];
            SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss ", new Locale("pt-BR"));
            List<ParseObject> gastos = null;
            List<ParseObject>  recarga = null;
            try{
                gastos = listGasto();
                recarga = listRecarga();

            }catch (ParseException e){}
            if(!recarga.isEmpty() && recarga != null && !gastos.isEmpty() && gastos != null){
                double totalGasto = 0;
                for(ParseObject o : gastos){
                    totalGasto = totalGasto + o.getDouble("gasto");
                }
                int cont = 0;
                for (int i = 0; i<recarga.size(); i++){
                    Date dataEx = recarga.get(i).getDate("dataExpiracao");
                    String dat = dtData.format(dataEx);
                    if(dataNow.after(dataEx)){
                        /// total gasto = 12,50   recarga =10
                        if(totalGasto < recarga.get(i).getDouble("recarga")){
                            for (int ij =0; ij < totalGasto;ij++){
                                excluiGastoParcial(gastos.get(cont).getObjectId());
                                cont = cont +1;
                            }
                            //  totalGasto = totalGasto - cont;
                            excluiRecargaParcial(recarga.get(i).getObjectId());

                        }else  if( totalGasto > recarga.get(i).getDouble("recarga")){
                            for (int il =0; il < recarga.get(i).getDouble("recarga");il++){
                                excluiGastoParcial(gastos.get(cont).getObjectId());
                                cont = cont +1;
                            }
                            totalGasto = totalGasto - recarga.get(i).getDouble("recarga");
                            excluiRecargaParcial(recarga.get(i).getObjectId());
                        }
                    }

                }
            }else if(!recarga.isEmpty() && recarga != null){
               for(int i = 0; i <  recarga.size(); i++){
                   Date dataEx = recarga.get(i).getDate("dataExpiracao");
                   String dat = dtData.format(dataEx);
                   if(dataNow.after(dataEx)){
                     excluiRecargaParcial(recarga.get(i).getObjectId());
                   }
                }

            }

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            new TarefaCalculo().execute();
        }
    }


    private class TarefaCalculo extends AsyncTask<ParseObject, Void, List<List>> {


        @Override
        protected List<List> doInBackground(ParseObject... parseObjects) {
            boolean f = false;

            List<List> listaResultados = null;
            List<ParseObject> listaGasto= null;
            List<ParseObject> listaRecarga= null;
            try{
                listaGasto = listGasto();
                listaRecarga = listRecarga();
                listaResultados = new ArrayList<>();
            }catch (ParseException e){

            }
            //  recarga(ParseUser.getCurrentUser().getObjectId());
            if(listaRecarga != null && listaGasto != null){
                listaResultados.add(listaRecarga);
                listaResultados.add(listaGasto);
            }
            if(!listaGasto.isEmpty() && listaGasto != null && !listaRecarga.isEmpty() && listaRecarga  !=null && f==false){
                f = true;
                List<Saldo> listaSaldo = new ArrayList<>();
                double totalrecarga = 0.0;
                for (ParseObject recarga : listaRecarga) {
                    totalrecarga = totalrecarga+ recarga.getDouble("recarga");
                }
                double totalGasto = 0.0;
                for (ParseObject gasto : listaGasto) {
                    totalGasto = totalGasto+ gasto.getDouble("gasto");
                }


                double saldo= 0;
                boolean flag = false;
                boolean is= false;
                for (int i = 0; i < listaRecarga.size(); i++) {
                    double recarga = listaRecarga.get(i).getDouble("recarga");
                    if(flag ==false){
                        saldo = recarga - totalGasto;
                        if(saldo < recarga && is==false && saldo >=0 ){
                            is = true;
                            flag = true;
                        }else if(saldo < recarga && saldo < 0 ){
                            totalGasto = totalGasto - recarga;
                        }else if(saldo > recarga){
                            totalGasto = saldo  - recarga;
                        }

                    }else {
                        saldo = recarga;
                    }
                    Calendar cal =  Calendar.getInstance();
                    cal.setTime(listaRecarga.get(i).getCreatedAt());
                    cal.add(Calendar.DAY_OF_MONTH, 30);
                    SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy");
                    Saldo novoSaldoRecarga = new Saldo();
                    novoSaldoRecarga.setDate(cal.getTime());
                    novoSaldoRecarga.setSaldo(saldo);
                    listaSaldo.add(novoSaldoRecarga);
                }
                listaResultados.add(listaSaldo);
            }else if(!listaRecarga.isEmpty() && f ==false){
                List<Saldo> listaSaldo = new ArrayList<>();
                for(int i =0; i < listaRecarga.size(); i++){
                    Calendar cal =  Calendar.getInstance();
                    cal.setTime(listaRecarga.get(i).getCreatedAt());
                    cal.add(Calendar.DAY_OF_MONTH, 30);
                    Saldo novoSaldoRecarga = new Saldo();
                    novoSaldoRecarga.setDate(cal.getTime());
                    novoSaldoRecarga.setSaldo(listaRecarga.get(i).getDouble("recarga"));
                    listaSaldo.add(novoSaldoRecarga);
                }
                listaResultados.add(listaSaldo);
            }

            return listaResultados;
        }

        @Override
        protected void onPostExecute(List<List> listResultados ) {
            if(listResultados!= null && !listResultados.isEmpty() && listResultados.size() ==3){

                if(!listResultados.get(0).isEmpty() && listResultados.get(0) != null){

                    AdapterLinhaRecarga adapter = new AdapterLinhaRecarga(listResultados.get(0),MovimentacaoFinanceiraActivity.this);
                    listViewRecarga.setAdapter(adapter);
                }
                if(!listResultados.get(1).isEmpty() && listResultados.get(1) != null){
                    AdapterLinhaGasto adapter = new AdapterLinhaGasto(listResultados.get(1),MovimentacaoFinanceiraActivity.this);
                    listViewGasto.setAdapter(adapter);
                }
                if(!listResultados.get(2).isEmpty()&& listResultados.get(2) != null){
                    AdapterLinhaSaldo adapter = new AdapterLinhaSaldo(listResultados.get(2),MovimentacaoFinanceiraActivity.this);
                    listViewSaldo.setAdapter(adapter);
                }
            }
            if (listResultados != null && !listResultados.isEmpty() && listResultados.size() == 2){
                if(!listResultados.get(0).isEmpty() && listResultados.get(0) != null){
                    AdapterLinhaRecarga adapter = new AdapterLinhaRecarga(listResultados.get(0),MovimentacaoFinanceiraActivity.this);
                    listViewRecarga.setAdapter(adapter);
                }
                if(!listResultados.get(1).isEmpty() && listResultados.get(1) != null){
                    AdapterLinhaGasto adapter = new AdapterLinhaGasto(listResultados.get(1),MovimentacaoFinanceiraActivity.this);
                    listViewGasto.setAdapter(adapter);
                }
            }
            if(listResultados == null || listResultados.size() ==0){

                new AlertDialog.Builder(MovimentacaoFinanceiraActivity.this).setMessage("Aconteceu, algo errado, tente mais tarde!").setPositiveButton("ok", null);
            }

            rl_progress_finaceiro.setVisibility(View.GONE);
            linearLayout.setVisibility(View.VISIBLE);
        }

    }

    private  List<ParseObject> listGasto() throws ParseException {
        List<ParseObject> listaGasto = new ArrayList<>();
        ParseQuery queryGastos = ParseQuery.getQuery("Gasto");
        queryGastos.whereNotEqualTo("expira", "s");
        queryGastos.whereEqualTo("user", ParseUser.getCurrentUser().getObjectId());

        if(!queryGastos.find().isEmpty()){
            listaGasto = queryGastos.find();
        }

        return listaGasto;
    }

    private  List<ParseObject> listRecarga() throws ParseException {
        List<ParseObject> listaRecarga = new ArrayList<>();
        ParseQuery<ParseObject> queryRecarga = ParseQuery.getQuery("Credito");
        queryRecarga.whereNotEqualTo("expira", "s");
        queryRecarga.whereEqualTo("user", ParseUser.getCurrentUser().getObjectId());

        if(!queryRecarga.find().isEmpty()){
            listaRecarga = queryRecarga.find();
        }

        return listaRecarga;

    }

    private void excluiGastoParcial(String objectId)  {
        ParseQuery<ParseObject> queryGasto = ParseQuery.getQuery("Gasto");
        queryGasto.whereEqualTo("user", ParseUser.getCurrentUser().getObjectId());
        queryGasto.getInBackground(objectId, new GetCallback<ParseObject>() {
            @Override
            public void done(ParseObject object, ParseException e) {
                if(e==null){
                    object.put("expira","s");
                    try{
                        object.save();
                    }catch (ParseException ei){
                    }

                }else {

                }
            }
        });
    }

    private void excluiRecargaParcial(String objectId) {
        ParseQuery<ParseObject> queryCredito = ParseQuery.getQuery("Credito");
        queryCredito.whereEqualTo("user", ParseUser.getCurrentUser().getObjectId());
        queryCredito.getInBackground(objectId, new GetCallback<ParseObject>() {
            @Override
            public void done(ParseObject object, ParseException e) {
                if(e==null){
                    object.put("expira","s");
                    try{
                        object.save();
                    }catch (ParseException ei){
                    }

                }else {

                }
            }
        });
    }



    private  void getTamanhoCardView(int tamanhoLista, CardView card){
        int h = 0;
        for (int i = 1 ; i <= tamanhoLista; i++){
            if (i== 1){
                h = 98;
            }else{
                h = h + 53;
            }
        }
        float dp = getResources().getDisplayMetrics().density;

        int  largura = 375 * (int) dp ;
        int altura = h * (int) dp ;
        card.getLayoutParams().height = altura;
        card.getLayoutParams().width = largura;
    }
    private  void getTamanhoCardViewRecarga(int tamanhoLista, CardView card) {
        int h = 0;
        for (int i = 1 ; i <= tamanhoLista; i++){
            if (i== 1){
                h = 100;
            }else{
                h = h + 96;
            }
        }
        float dp = getResources().getDisplayMetrics().density;
        int  largura = 375 * (int) dp ;
        int altura = h * (int) dp ;
        card.getLayoutParams().height = altura;
        card.getLayoutParams().width = largura;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_finaceiro, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.financeiro) {

            AlertDialog.Builder dialog=  new AlertDialog.Builder(this);
            dialog.setTitle(getString(R.string.recarga));
            dialog.setMessage(getString(R.string.msg_efetuar_recarga));
            dialog.setNegativeButton("Ok", null);
            dialog.show();

         return true;
        }else

        if (id == R.id.adm) {
          String codPromotor =  ParseUser.getCurrentUser().getString("promotorCod");
          if(codPromotor !=null &&  !codPromotor.isEmpty()){
              new AlertDialog.Builder(this).setMessage("Você é um promotor" + codPromotor).show();
          }

            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
