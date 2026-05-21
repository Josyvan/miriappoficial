package com.miriapp.oficial.activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.instacart.library.truetime.TrueTimeRx;
import com.miriapp.oficial.R;
import com.miriapp.oficial.adapter.NumerosTelefonesRecycleAdapter;
import com.miriapp.oficial.interfaces.CallbackParseObect;
import com.miriapp.oficial.util.CriptoUtil;
import com.miriapp.oficial.util.PaginationAdapterCallback;
import com.miriapp.oficial.util.PaginationScrollListener_promotor;
import com.miriapp.oficial.util.UtilSubstituirCaractere;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;
import com.parse.SaveCallback;

import java.security.NoSuchAlgorithmException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pub.devrel.easypermissions.AfterPermissionGranted;
import pub.devrel.easypermissions.AppSettingsDialog;
import pub.devrel.easypermissions.EasyPermissions;

public class PromotorActivity extends AppCompatActivity implements PaginationAdapterCallback,
        CallbackParseObect, EasyPermissions.PermissionCallbacks {

    RecyclerView recyclerView;
    RecyclerView.LayoutManager linearLayoutManager;
    NumerosTelefonesRecycleAdapter telefonesRecycleAdapter;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private int LIMITE_CARREGAMENTO = 20;
    TextView txt_saldo_disponivel,text_cod_promoter;
    ExtendedFloatingActionButton  id_btn_extend;
    TextInputEditText senha;
    TextInputLayout lyt_senha;
    Set<ParseObject> lista = new HashSet<>();
    Set<ParseObject> listaCom = new HashSet<>();
    final  Integer contagem =0;
    public String relatorio_no_contexto;
    public static final int RC_READ_FILE = 123;
    public static final int RC_WRITE_FILE = 122;
    DateFormat datef = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_promotor);
        findViewById(R.id.imageButton_close_promoter).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
         buscarSaldoDisponivel();
        txt_saldo_disponivel = findViewById(R.id.txt_saldo_disponivel);
        text_cod_promoter = findViewById(R.id.text_cod_promoter);
        recyclerView = findViewById(R.id.recyclerView_telefones);
        linearLayoutManager = new  LinearLayoutManager(this,RecyclerView.VERTICAL,false);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        telefonesRecycleAdapter = new NumerosTelefonesRecycleAdapter(this, this);
        recyclerView.setAdapter(telefonesRecycleAdapter);
        text_cod_promoter.setText("Seu código e : " + ParseUser.getCurrentUser().getString("promotorCod"));
        recyclerView.addOnScrollListener(new PaginationScrollListener_promotor(linearLayoutManager) {
            @Override
            protected void loadMoreItems() {
                isLoading = true;
                buscarProximaPagina();
            }

            @Override
            public boolean isLastPage() {
                return isLastPage;
            }

            @Override
            public boolean isLoading() {
                return isLoading;
            }
        });
        buscarPrimeiraPagina();
        id_btn_extend = findViewById(R.id.id_btn_extend);
        id_btn_extend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SolicitarSenha();
            }
        });
    }
    @AfterPermissionGranted(RC_WRITE_FILE)
    private void SolicitarSenha() {
       // Log.i("DtaSoli",datef.format(TrueTimeRx.now()) );
        String [] perms  = {Manifest.permission.WRITE_EXTERNAL_STORAGE};
        if( EasyPermissions.hasPermissions(this, perms)) {

            AlertDialog.Builder alert = new AlertDialog.Builder(PromotorActivity.this);
            alert.setTitle("Senha de saque");
            View view = getLayoutInflater().inflate(R.layout.text_view_senha_saque, null);
            senha = view.findViewById(R.id.txtSenha_saque);
            lyt_senha = view.findViewById(R.id.lytTxt_Senha_Saque);
            alert.setView(view);
            alert.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    try {
                        String senhaCrip = CriptoUtil.criptarUtilMD5(senha.getText().toString().trim());
                        System.out.println("senha encriptada " + senhaCrip);
                        if (!senhaCrip.equals(ParseUser.getCurrentUser().get("cpf"))) {
                            Toast.makeText(PromotorActivity.this, "Senha Incorreta ", Toast.LENGTH_LONG).show();
                        } else {
                            if (!lista.isEmpty())
                                new TarefaGerarComprovante().execute(lista);
                            else
                                Toast.makeText(PromotorActivity.this, "Você estar sem saldo", Toast.LENGTH_SHORT).show();

                            //   efetuarSaque();
                            //  Log.i("metDone", "tamanho"+efetuarSaque().size());
                        }
                    } catch (NoSuchAlgorithmException e) {
                        Toast.makeText(PromotorActivity.this, "Ocorreu um erro, tente novamente" +
                                "", Toast.LENGTH_SHORT).show();
                    }

                }
            }).setCancelable(false).show();
            //402.892.420-02   cpf de teste
        }else {
            EasyPermissions.requestPermissions(this, "Você precisa permitir que o aplicativo faça a escrita de arquivo",
                    RC_WRITE_FILE, perms);
        }
    }

    private void buscarPrimeiraPagina(){
      ParseQuery<ParseObject> queryTelefones = ParseQuery.getQuery("ResgataTelefones");
    //  queryTelefones.whereEqualTo("UserPromotor", ParseUser.getCurrentUser().getObjectId());
      queryTelefones.addDescendingOrder("createdAt");
      queryTelefones.setLimit(LIMITE_CARREGAMENTO);
      queryTelefones.whereGreaterThan("createdAt",getControleDatasRecargas(-63));
      queryTelefones.findInBackground(new FindCallback<ParseObject>() {
          @Override
          public void done(List<ParseObject> listaTelefones, ParseException e) {
              if(e== null){
                  if(!listaTelefones.isEmpty()){
                      //   progressBar.setVisibility(View.GONE);
                      telefonesRecycleAdapter.addAll(listaTelefones);
                      if(listaTelefones.size() < LIMITE_CARREGAMENTO){
                          isLastPage =true;
                      }else {
                          isLoading =false;
                          telefonesRecycleAdapter.addLoadingFooter();

                      }

                  }else {
                      //  progressBar.setVisibility(View.GONE);
                      //  relativeLayoutEstarVazio.setVisibility(View.VISIBLE);

                  }
              }else{
                  e.printStackTrace();
               //   showErrorView(e);

              }
          }
      });


  }
    private void buscarProximaPagina(){
        ParseQuery<ParseObject> queryTelefones = ParseQuery.getQuery("ResgataTelefones");
      //  queryTelefones.whereEqualTo("UserPromotor", ParseUser.getCurrentUser().getObjectId());
        queryTelefones.addDescendingOrder("createdAt");
        queryTelefones.setSkip(telefonesRecycleAdapter.getItemCount()-1);
        queryTelefones.setLimit(LIMITE_CARREGAMENTO);
        queryTelefones.whereGreaterThan("createdAt",getControleDatasRecargas(-63));
        queryTelefones.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> listaTelefones, ParseException e) {
                if(e== null){
                    if(!listaTelefones.isEmpty()){
                                telefonesRecycleAdapter.removeLoadingFooter();
                                isLoading = false;
                                telefonesRecycleAdapter.notifyDataSetChanged();
                                telefonesRecycleAdapter.addAll(listaTelefones);
                         //    System.out.println("tamanho da lista "+listaTelefones.size());
                                if(listaTelefones.size() < LIMITE_CARREGAMENTO){
                                    isLastPage =true;
                                } else {
                                    isLoading =false;
                                    telefonesRecycleAdapter.addLoadingFooter();

                                }


                    }else {
                        // se ao buscar a proxima a pagina a lista esiver vazia torna isLastPage == verdadeiro  e remove loadingfooter do adapter
                        telefonesRecycleAdapter.removeLoadingFooter();
                        isLastPage =true;
                       // System.out.println("tamanho da lista fora"+listaTelefones.size());

                    }
                }else{
                    //   showErrorView(e);

                }
            }
        });

    }
    @Override
    public void retryPageLoad() {
       buscarProximaPagina();
    }

    /**
     * Método responsável pela contagem de saldo do usuário
     */
    public void buscarSaldoDisponivel(){
        final List<ParseObject> listaLocal = new ArrayList<>();
        ParseQuery<ParseObject> queryTelefones = ParseQuery.getQuery("ResgataTelefones");
     //   queryTelefones.whereEqualTo("UserPromotor", ParseUser.getCurrentUser().getObjectId());
        queryTelefones.addDescendingOrder("createdAt");
        queryTelefones.whereEqualTo("ValorJaRetirado", false);
        queryTelefones.whereGreaterThan("createdAt",getControleDatasRecargas(-33));
        queryTelefones.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> listValor, ParseException e) {
                if(e== null){
                    int valor = 0;
                    for(ParseObject p : listValor){
                        if (getControleDatasRecargas(-3).after(p.getCreatedAt())) {
                            lista.add(p);
                          //  listaLocal.add(p);
                            valor += 1;
                        }
                    }
                    txt_saldo_disponivel.setText("R$ "+valor+",00");

                }else {
                    new AlertDialog.Builder(PromotorActivity.this).setMessage("Problema ao carregar o saldo").show();
                }

            }
        });
    }

// Método para   adicionar ou remover dias de da data atual
public Date getControleDatasRecargas(int dias){
    Calendar c = Calendar.getInstance();
    c.setTime(TrueTimeRx.now());
    c.add(Calendar.DAY_OF_MONTH, dias);
    return c.getTime();
 }


 public List<ParseObject>  efetuarSaque(){
    final List<ParseObject> saque = new ArrayList<>();
        for (final ParseObject p : lista){
            p.setObjectId(p.getObjectId());
            p.put("ValorJaRetirado", true);
            p.put("dataDaRetirada", TrueTimeRx.now());
            p.saveInBackground(new SaveCallback() {
                @Override
                public void done(ParseException e) {
                    if(e== null){
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                               saque.add(p);
                            }
                        });
                    }
                }
            });

        }
     return saque;
        /*
        new SaveCallback() {
                @Override
                public void done(ParseException e) {
                    if(e==null){
                       // Log.i("doneMet", "sucesso proprio metodo"+p.getObjectId());
                      //  listaSaqueEfetuado.add(p);
                       /** gerarComprovantePdfEcompartilhamento(   new SaqueEfetuado(){
                            @Override
                            public ParseObject getSaqueEfetuado() {
                                return p;
                            }
                        });*/
     //  saque.add(p);
   /**  buscarSaldoDisponivel();
 }else{

    }
}
            }

         */

      //  getListaSaqueEfetuado();
       // return saque;


 }

    @Override
    public void setParseObjetct(ParseObject e) {
        Log.i("doneMet", "chamado do Cal ");
    }

    interface  SaqueEfetuado{
        void getSaqueEfetuado(ParseObject e);
 }

/** public void gerarComprovantePdfEcompartilhamento( SaqueEfetuado saqueEfetuado){
        ParseObject parseObject = saqueEfetuado.getSaqueEfetuado();
        listaSaqueEfetuado.add(parseObject);
     Log.i("doneMet", "sucesso proprio metodo"+parseObject.getObjectId());

  /** String texto_comprovante ="Ordem | Código | valor";

   int ordem = 1;
   for(ParseObject p : listaSaqueEfetuado){
       texto_comprovante.concat(String.valueOf(ordem));
       System.out.println("Texto dentro ");
       ordem +=1;
   }
     System.out.println(texto_comprovante);
     Log.i("doneMet", texto_comprovante);   */
 //}

   /** @Override
    public void done(ParseException e) {
      //  System.out.print("Chamando o met do ano");
        Log.i("doneMet", "chamando o done");
    }  */


    private abstract class SalvarSaqueConcluidoComSucesso implements SaveCallback, CallbackParseObect {
       ParseObject saqueConcluidoComSucesso;

     /***   public  SalvarSaqueConcluidoComSucesso(ParseObject p){
            saqueConcluidoComSucesso = p;
         //   System.out.print("Chamando o met");
            Log.i("doneMet", "chamando o construtor");
        }   */
       /** public   SalvarSaqueConcluidoComSucesso salvarSaqueConcluidoComSucesso;

       public  SalvarSaqueConcluidoComSucesso getinstance(){
           if(salvarSaqueConcluidoComSucesso== null){
              return salvarSaqueConcluidoComSucesso = new SalvarSaqueConcluidoComSucesso();
           }
           return salvarSaqueConcluidoComSucesso;
       }    */


       @Override
        public void done(ParseException e) {
            if(e== null){
               // listaSaqueEfetuado.add(saqueConcluidoComSucesso);
               // System.out.print("Chamando o metDone");
                Log.i("doneMet", "salvo com sucesso");
            }else{
               // System.out.print("Chamando o metDone falso");
                Log.i("doneMet", "erro sao salvar ");
            }

        }

       @Override
       public void setParseObjetct(ParseObject e) {
       }
   }
  /*  @AfterPermissionGranted(RC_WRITE_FILE)
    public void salvaArquivoPdf(){
        if(!relatorio_no_contexto.isEmpty()) {
            long tempo = System.currentTimeMillis();
            new CreatePdf(this).
                    openPrintDialog(false)
                    .setContent(relatorio_no_contexto)
                    .setContentBaseUrl(null)
                    .setPdfName("Comprovante "+tempo/60)
                    .setPageSize(PrintAttributes.MediaSize.ISO_A6)
                    .setFilePath(Environment.getExternalStorageDirectory().getAbsolutePath() + "/MiriApp")
                    .setCallbackListener(new CreatePdf.PdfCallbackListener() {
                        @Override
                        public void onFailure(@NotNull String s) {
                            new MaterialAlertDialogBuilder(PromotorActivity.this).setMessage(s).show();
                        }

                        @Override
                        public void onSuccess(@NotNull String s) {
                            new MaterialAlertDialogBuilder(PromotorActivity.this).setMessage("Comprovante salvo em : "+s).show();
                          *//**  Toast.makeText(PromotorActivity.this, "Comprovante gerado com sucesso"
                                    + Environment.getExternalStorageDirectory().getAbsolutePath() + "/MiriAPP", Toast.LENGTH_LONG).show();  *//*
                        }
                    }).create();
            new AlertDialog.Builder(PromotorActivity.this).setMessage(relatorio_no_contexto).show();
            relatorio_no_contexto ="";
        } else {
            new AlertDialog.Builder(this).setMessage("String vazia").show();
        }

    }*/

      class TarefaGerarComprovante extends AsyncTask<Set<ParseObject>, Void, List<ParseObject>>{

           @Override
           protected List<ParseObject> doInBackground(Set<ParseObject>... lists) {
               Set<ParseObject> lista = lists[0];
               List<ParseObject> listaPagamentoComSucesso = new ArrayList<>();
               for (final ParseObject p : lista){
                   p.setObjectId(p.getObjectId());
                   p.put("ValorJaRetirado", true);
                   p.put("dataDaRetirada", TrueTimeRx.now());
                   try {
                       p.save();
                       listaPagamentoComSucesso.add(p);
                   } catch (ParseException e) {
                       ParseObject pe = new ParseObject("erro");
                       pe.setObjectId("123");
                       pe.put("erro", e.getMessage());
                       if(!listaPagamentoComSucesso.isEmpty()){
                           listaPagamentoComSucesso.add(listaPagamentoComSucesso.size()-1, pe);
                       }else{
                           listaPagamentoComSucesso.add(0, pe);
                       }

                   }
               }
               return listaPagamentoComSucesso;
           }

           @Override
           protected void onPostExecute(List<ParseObject> parseObjectList) {
               super.onPostExecute(parseObjectList);
               if(!parseObjectList.isEmpty()){
                   Log.i("Dta",datef.format(TrueTimeRx.now()) );
                    String relatorio ="Miriapp - Compras e Vendas de H.C \n" +
                            "Desenvolvedor responsável: Josivan S. Aguiar | Cpf : 052377993-37 \n"+
                            "Comprovante de recebimentos de valores. \n" +
                            "Valor sacado no dia: "+ datef.format(TrueTimeRx.now())+"\n"
                            +"Favorecido: "+ParseUser.getCurrentUser().get("nome")+", Cpf: "+senha.getText().toString()+" | \n"
                            +"Cod : "+ParseUser.getCurrentUser().getString("promotorCod")+" | \n";
                   int ordem =1;
                   int quantia=1;
                   for(ParseObject p :parseObjectList){
                       if(!p.getObjectId().equals("123")){
                        //   Toast.makeText(PromotorActivity.this, p.getObjectId(), Toast.LENGTH_LONG).show();
                          // Log.i("doneMet", "objeto"+p.getObjectId());
                          relatorio +=ordem+"|"+ UtilSubstituirCaractere.Subst(p.getString("Telefone"))+"| R$ 1,00 |\n";
                          ordem++;
                          quantia++;

                       }else{
                       //  Toast.makeText(PromotorActivity.this, p.getString("erro"), Toast.LENGTH_SHORT).show();
                       }

                   }
                   relatorio+="\n Total de : R$ "+(quantia-1)+",00";
               //  System.out.println(relatorio);
                   relatorio_no_contexto = relatorio;
             //     salvaArquivoPdf();
                 /**  new CreatePdf(PromotorActivity.this)
                           .setPdfName("Comprovante ")
                           .setContent(relatorio)
                           .openPrintDialog(false)
                           .setContentBaseUrl(null)
                           .setPageSize(PrintAttributes.MediaSize.ISO_A4)
                           .setFilePath(Environment.getExternalStorageDirectory().getAbsolutePath() + "MiriAPP/MyPdf")
                           .setCallbackListener(new CreatePdf.PdfCallbackListener() {
                               @Override
                               public void onFailure(@NotNull String s) {

                               }

                               @Override
                               public void onSuccess(@NotNull String s) {
                                   Toast.makeText(PromotorActivity.this, "Comprovante gerado com sucesso"
                                           + Environment.getExternalStorageDirectory().getAbsolutePath() + "MiriAPP/Comprovantes", Toast.LENGTH_LONG).show();
                               }
                           }).create();  */

               }else{

               }

               buscarSaldoDisponivel();
               lista.clear();
           }
       }

        @Override
        public void onPermissionsGranted(int requestCode, @NonNull List<String> perms) {

        }

        @Override
        public void onPermissionsDenied(int requestCode, @NonNull List<String> perms) {
            if (EasyPermissions.somePermissionPermanentlyDenied(this, perms)) {
                new AppSettingsDialog.Builder(this).build().show();
            }
        }

        @Override
        public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
            EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this);
        }

        @Override
        protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            if (requestCode == AppSettingsDialog.DEFAULT_SETTINGS_REQ_CODE) {
                // Do something after user returned from app settings screen, like showing a Toast.
            //    Toast.makeText(this, "Estou vindo das configurações ", Toast.LENGTH_SHORT)
                     //   .show();
            }
        }
    }
