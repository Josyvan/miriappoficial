package com.miriapp.oficial.fragments;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;


import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.miriapp.oficial.MainActivity;
import com.miriapp.oficial.R;
import com.miriapp.oficial.activities.EnderecoActivity;
import com.miriapp.oficial.activities.ImagemProdutoActivity;
import com.miriapp.oficial.util.CategoriaEnum;
import com.miriapp.oficial.util.Mask;
import com.miriapp.oficial.util.MaskReal;
import com.miriapp.oficial.model.MessagemInserirAnuncio;
import com.miriapp.oficial.util.TimeUtils;
import com.parse.GetCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FragmentAnunciar extends Fragment {

    TextInputEditText edtTitulo, edtDescricao, edtPrecoProduto, edtPrecoAnuncio;
    Button btnAnuncio;
    private String categoria_selecionada = "";
    private List<String> listaCategoria = new ArrayList<>();
    private Spinner spnCategoria;
    private ProgressDialog loadInserirAnuncio ;
    private static final boolean MONETIZACAO_ATIVA = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadInserirAnuncio = new ProgressDialog(getContext());
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable final ViewGroup container, @Nullable Bundle savedInstanceState) {

        View viewRoot = inflater.inflate(R.layout.fragment_anunciar, container, false);

        spnCategoria = viewRoot.findViewById(R.id.spnCategoria);
        edtTitulo = viewRoot.findViewById(R.id.txtTitulo);
        edtDescricao = viewRoot.findViewById(R.id.txtDescricao);
        edtPrecoProduto = viewRoot.findViewById(R.id.txtPreco);
        btnAnuncio = viewRoot.findViewById(R.id.btnInserirAnuncio);
        btnAnuncio.setEnabled(true);

        btnAnuncio.setText("Próximo");
        btnAnuncio.setOnClickListener( v ->{
            if (validarCampos()) {

                btnAnuncio.setEnabled(false);
                btnAnuncio.setText("Enviando...");

                if(MONETIZACAO_ATIVA){

                    new TarefaAtualizarSaldo()
                            .execute(TimeUtils.agora());

                }else{

                    new TarefaInserirAnuncio().execute();
                }

            }
        });

        Locale mLocale = new Locale("pt", "BR");
        edtPrecoProduto.addTextChangedListener(new MaskReal(edtPrecoProduto, mLocale));
        edtPrecoProduto.setText(String.valueOf(0.00));
        selcionaCategoriaSpinner();
        return viewRoot;
    }


    private String inserirAnucio(boolean isFranquiaMensal) {
        String idProduto ="";
        final String precoProduto = Mask.omlyNumber(edtPrecoProduto.getText().toString());
        final ParseObject anuncioObject = new ParseObject("anuncio");
        anuncioObject.put("usuario", ParseUser.getCurrentUser().getObjectId());
        final ParseObject produtoObject = new ParseObject("produto");
        produtoObject.put("titulo", edtTitulo.getText().toString());
        produtoObject.put("descricao", edtDescricao.getText().toString());
        produtoObject.put("preco", Integer.parseInt(precoProduto));
        // inserir produtos sem analisar
       // produtoObject.put("status","analisar");
        produtoObject.put("status","veiculando");
      // Linha de teste deproduto
       // produtoObject.put("excluido", "s");
        produtoObject.put("Categoria", categoria_selecionada);
        produtoObject.put("anuncio", anuncioObject);
        try {
            produtoObject.save();
            if(!isFranquiaMensal){
                salvarGasto(1, anuncioObject);
            }
            idProduto = produtoObject.getObjectId();
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return idProduto;
    }

    public boolean  validarCampos(){
        boolean isValido = true;

        String precoProduto = Mask.omlyNumber(edtPrecoProduto.getText().toString());

        if(edtTitulo.getText().toString().isEmpty()){
            edtTitulo.setError("Campo precisa ser preenchido");
            return false;
        }else if(edtTitulo.getText().toString().length() < 2){
            edtTitulo.setError("Titulo do poduto muito Pequeno!");
            return false;
        }
        if(edtDescricao.getText().toString().isEmpty()){
            edtDescricao.setError("Campo precisa ser preenchido");
            return false;
        }if(edtDescricao.getText().toString().length() < 2){
            edtDescricao.setError("Descrição do poduto Muito Pequeno!");
            return false;
        }
        if(precoProduto.isEmpty()){
            edtPrecoProduto.setError("Campos precsar ser preenhido!1");
            return false;
        }if(edtTitulo.getText().toString().length() < 3){
            edtTitulo.setError("O titulo preciss conter no minimo 3 caraceres!!");
            return false;
        }
        if(validarCampoCategora()==false){
            return false;
        }

        return  isValido;
    }

    public boolean validarCampoCategora(){
        if(categoria_selecionada.equals("Selecione a  categoria..")){
            Toast.makeText(getContext(), "Por Favor Selecione a Categoria", Toast.LENGTH_SHORT).show();
            return false;
        }else{
            return true;
        }
    }

    private void selcionaCategoriaSpinner() {

        if(!listaCategoria.isEmpty()){
            listaCategoria.clear();
        }
        for (CategoriaEnum categoria : CategoriaEnum.values()) {
            listaCategoria.add(categoria.getDescricao());
        }
        ArrayAdapter<String> adapterCategoria = new ArrayAdapter<String>(getContext(), android.R.layout.simple_list_item_1, listaCategoria);
        adapterCategoria.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategoria.setAdapter(adapterCategoria);
        spnCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                categoria_selecionada = listaCategoria.get(pos);
                // Toast.makeText(getApplication(), "A cidades selecionada" + listaCidades.get(pos), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                // Toast.makeText(getActivity(), "A seleciona claera", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private  void salvarGasto(int valor, ParseObject parseObject){
        ParseObject parseGasto = new ParseObject("Gasto");
        parseGasto.put("user", ParseUser.getCurrentUser().getObjectId());
        parseGasto.put("anuncio", parseObject);
        parseGasto.put("gasto", valor);
        try {
            parseGasto.save();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private Double consultaCredito(){
        double credito = 0;
        ParseQuery<ParseObject> parseCredito = ParseQuery.getQuery("Credito");
        parseCredito.whereNotEqualTo("expira", "s");
        parseCredito.whereEqualTo("user", ParseUser.getCurrentUser().getObjectId());
        try {

            for (ParseObject o :parseCredito.find()){
                credito = credito+o.getDouble("recarga");
            };
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return credito;
    }

    public List<Integer> consultaGasto(){
        List<Integer> gastos = new ArrayList<>();
        ParseQuery<ParseObject> queryGasto = ParseQuery.getQuery("Gasto");
        queryGasto.whereNotEqualTo("expira", "s");
        queryGasto.whereEqualTo("user", ParseUser.getCurrentUser().getObjectId());
        try {
            for (ParseObject o :queryGasto.find()){
                gastos.add(o.getInt("gasto"));
            };
        } catch (ParseException e) {
            e.printStackTrace();

        }

        return  gastos;
    }

    public  boolean temSaldo(){
        if(!MONETIZACAO_ATIVA){
            return true;
        }
        int valor = 0;
        List<Integer> valores = consultaGasto();
        Double credito = consultaCredito();
        if (valores != null && !valores.isEmpty() ) {
            for (Integer val : valores) {
                valor = valor + val;
            }
        }
        if (credito != null) {
            if (valor < credito) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }

    }

    public boolean getEndereco() {

        ParseQuery<ParseObject> queryEndereco =
                ParseQuery.getQuery("Endereco");

        queryEndereco.whereEqualTo(
                "usuario",
                ParseUser.getCurrentUser().getObjectId()
        );

        try {

            return queryEndereco.count() > 0;

        } catch (ParseException e) {

            e.printStackTrace();

            return false;
        }
    }


    private class TarefaInserirAnuncio extends AsyncTask<Void, Void, MessagemInserirAnuncio> {

        @Override
        protected void onPreExecute() {
           // loadInserirAnuncio = ProgressDialog.show(getContext(), "Por favor Aguarde ...",
            //        "Inserindo seu anuncio!...");
            loadInserirAnuncio.setMessage("Inserindo seu anúncio, por favor aguarde...");
            loadInserirAnuncio.setCancelable(false);
            loadInserirAnuncio.show();
        }

        @Override
        protected MessagemInserirAnuncio doInBackground(Void... voids) {
            MessagemInserirAnuncio messagemInserirAnuncio = new MessagemInserirAnuncio();
            try {
                boolean temEndereco = getEndereco();
                boolean temSaldo = temSaldo();
                messagemInserirAnuncio.setEndereco(temEndereco);

                int quantos_anuncios  = 0;
                if(MONETIZACAO_ATIVA){
                    quantos_anuncios =
                            pegar_quanto_anuncio_mês_atual();
                    messagemInserirAnuncio
                            .setAnuncios_restantes(quantos_anuncios);
                }
                messagemInserirAnuncio.setAnuncios_restantes(quantos_anuncios);
                int anunciosHoje = pegar_quanto_anuncio_hoje();

                if((!MONETIZACAO_ATIVA && anunciosHoje < 5)
                        || (MONETIZACAO_ATIVA && quantos_anuncios < 3)
                        && temEndereco){
                    String idAnuncio = inserirAnucio(true);
                    messagemInserirAnuncio.setIdAnuncio(idAnuncio);
                    messagemInserirAnuncio.setAnuncios_restantes(quantos_anuncios);
                    messagemInserirAnuncio.setSaldo(true);

                }else if(quantos_anuncios<3 && !temEndereco) {
                    messagemInserirAnuncio.setEndereco(false);
                    messagemInserirAnuncio.setSaldo(true);

                } else if(temEndereco && temSaldo) {
                    String idAnuncio = inserirAnucio(false);
                    messagemInserirAnuncio.setIdAnuncio(idAnuncio);
                    messagemInserirAnuncio.setSaldo(temSaldo);
                    Log.i("tem saldo", "tem saldo opaõ 2");

                }

            }catch (ParseException e){
                messagemInserirAnuncio.setSucesso(false);

            }



            return messagemInserirAnuncio;
        }

        @Override
        protected void onPostExecute(final  MessagemInserirAnuncio messagemInserirAnuncio) {
            btnAnuncio.setEnabled(true);
            btnAnuncio.setText("Próximo");
            String idAnuncio =
                    messagemInserirAnuncio.getIdAnuncio();

            if(idAnuncio == null){
                idAnuncio = "";
            }

            if(!messagemInserirAnuncio.isSaldo()){

          MaterialAlertDialogBuilder materialAlertDialogBuilder = new MaterialAlertDialogBuilder(getActivity());
              //  materialAlertDialogBuilder.setMessage("Para você continuar fazendo anuncios este mês , você precisa efetuar uma recarga");
                materialAlertDialogBuilder.setMessage("Você atingiu o limite de anúncios gratuitos deste mês.");
                materialAlertDialogBuilder.setPositiveButton("Fazer recarga", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                      Toast.makeText(getActivity(), "Estamos trabalhando nessa função", Toast.LENGTH_LONG).show();
                    }
                }).setNegativeButton("Agora não", null).show();

            }else  if(!messagemInserirAnuncio.isEndereco()){
                new AlertDialog.Builder(getActivity()).setTitle("Atenção").setIcon(R.drawable.ic_priority_high_red_24dp).
                        setMessage("Por favor cadraste seu endereço").setPositiveButton("ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent  = new Intent(getActivity(), EnderecoActivity.class);
                        intent.putExtra("acao", "cadastrar");
                        startActivity(intent);
                    }
                }).setNegativeButton("Agora não", null).show();

            }else if(!idAnuncio.isEmpty())  {
                if(messagemInserirAnuncio.getAnuncios_restantes() > 2){
                    Toast.makeText(getContext(), "Seu anúncio foi publicado!", Toast.LENGTH_SHORT).show();
                  //  getActivity().finish();
                }else {
                    new AlertDialog.Builder(getActivity()).setTitle("Parabéns").
                            setIcon(R.drawable.ic_sucess_24dp)
                           .setMessage(
                            MONETIZACAO_ATIVA
                                    ? "Seu anúncio foi enviado para análise. Este mês você ainda pode fazer "
                                    + (2 - messagemInserirAnuncio.getAnuncios_restantes())
                                    + " anúncios gratuitos"
                                    : "Seu anúncio foi publicado com sucesso!"
                    ).setPositiveButton("Adicionar fotos", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                            btnAnuncio.setText("Enviando...");
                            btnAnuncio.setEnabled(false);

                            Intent i = new Intent(getActivity(), ImagemProdutoActivity.class);
                            i.putExtra("idproduto", messagemInserirAnuncio.getIdAnuncio());
                            startActivityForResult(i, 500);
                            limparFormulario();
                          //  Toast.makeText(getContext(), "Anúncio inserido com sucesso, ", Toast.LENGTH_SHORT).show();
                           // getActivity().finish();
                        }
                    }).setCancelable(false).show();

                }


               //setNegativeButton("Agora não", null)

               /*** Intent i = new Intent(getActivity(), ImagemProdutoActivity.class);
                i.putExtra("idproduto",messagemInserirAnuncio.getIdAnuncio());
                startActivity(i);
                Toast.makeText(getContext(), "Anuncio inserido com sucesso, ", Toast.LENGTH_SHORT).show();
                getActivity().finish();   */
            }else if(!messagemInserirAnuncio.isSucesso()){
                Toast.makeText(getContext(), "Falha ao inserir seu anúncio, ", Toast.LENGTH_SHORT).show();
            }

            loadInserirAnuncio.dismiss();
        }

    }
    private void limparFormulario(){

        edtTitulo.setText("");
        edtTitulo.setError(null);

        edtDescricao.setText("");
        edtDescricao.setError(null);

        edtPrecoProduto.setText("0,00");
        edtPrecoProduto.setError(null);

        spnCategoria.setSelection(0);

        categoria_selecionada = "";
    }

    private  class TarefaAtualizarSaldo extends AsyncTask<Date, Void, Void> {


        @Override
        protected Void doInBackground(Date... dates) {
            if(!MONETIZACAO_ATIVA){
                return null;
            }
            Date dataNow = dates[0];
            List<ParseObject> gastos = null;
            List<ParseObject>  recarga = null;
            try{
                gastos = listGasto();
                recarga = listRecarga();

            }catch (ParseException e){}
            if(recarga != null && !recarga.isEmpty()  && gastos != null && !gastos.isEmpty()  ){
                double totalGasto = 0;
                for(ParseObject o : gastos){
                    totalGasto = totalGasto + o.getDouble("gasto");
                }
                int cont = 0;
                for (int i = 0; i<recarga.size(); i++){
                    Date dataEx = recarga.get(i).getDate("dataExpiracao");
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
            }

            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
           // new MovimentacaoFinanceiraActivity.TarefaCalculo().execute();
            new TarefaInserirAnuncio().execute();
        }
    }

    private List<ParseObject> listGasto() throws ParseException {

        ParseQuery<ParseObject> queryGastos =
                ParseQuery.getQuery("Gasto");

        queryGastos.whereNotEqualTo("expira", "s");

        queryGastos.whereEqualTo(
                "user",
                ParseUser.getCurrentUser().getObjectId()
        );

        return queryGastos.find();
    }

    private List<ParseObject> listRecarga() throws ParseException {

        ParseQuery<ParseObject> queryRecarga =
                ParseQuery.getQuery("Credito");

        queryRecarga.whereNotEqualTo("expira", "s");

        queryRecarga.whereEqualTo(
                "user",
                ParseUser.getCurrentUser().getObjectId()
        );

        return queryRecarga.find();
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

    //pegar quantos anuncios do mês atual

    public int pegar_quanto_anuncio_mês_atual()
            throws ParseException {

        ParseQuery<ParseObject> anuncio =
                ParseQuery.getQuery("anuncio");

        anuncio.whereEqualTo(
                "usuario",
                ParseUser.getCurrentUser().getObjectId()
        );

        Date dataAtual = TimeUtils.agora();

        java.util.Calendar calendar =
                java.util.Calendar.getInstance();

        calendar.setTime(dataAtual);

        calendar.set(
                java.util.Calendar.DAY_OF_MONTH,
                1
        );

        calendar.set(
                java.util.Calendar.HOUR_OF_DAY,
                0
        );

        calendar.set(
                java.util.Calendar.MINUTE,
                0
        );

        calendar.set(
                java.util.Calendar.SECOND,
                0
        );

        calendar.set(
                java.util.Calendar.MILLISECOND,
                0
        );

        anuncio.whereGreaterThanOrEqualTo(
                "createdAt",
                calendar.getTime()
        );

        return anuncio.count();
    }

    public int pegar_quanto_anuncio_hoje()
            throws ParseException {

        ParseQuery<ParseObject> anuncio =
                ParseQuery.getQuery("anuncio");

        anuncio.whereEqualTo(
                "usuario",
                ParseUser.getCurrentUser().getObjectId()
        );

        java.util.Calendar calendar =
                java.util.Calendar.getInstance();

        calendar.set(
                java.util.Calendar.HOUR_OF_DAY,
                0
        );

        calendar.set(
                java.util.Calendar.MINUTE,
                0
        );

        calendar.set(
                java.util.Calendar.SECOND,
                0
        );

        calendar.set(
                java.util.Calendar.MILLISECOND,
                0
        );

        anuncio.whereGreaterThanOrEqualTo(
                "createdAt",
                calendar.getTime()
        );

        return anuncio.count();
    }

    @Override
    public void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(
                requestCode,
                resultCode,
                data);

        if(requestCode == 500 &&
                resultCode == getActivity().RESULT_OK){

            if(getActivity() == null){
                return;
            }

            Toast.makeText(
                    getContext(),
                    "Anúncio publicado com sucesso!",
                    Toast.LENGTH_SHORT
            ).show();

            MainActivity mainActivity =
                    (MainActivity) getActivity();

            mainActivity.findViewById(R.id.viewPager);

            mainActivity.atualizarFragmentAnuncio();

            ViewPager viewPager =
                    mainActivity.findViewById(R.id.viewPager);
            btnAnuncio.setEnabled(true);

            btnAnuncio.setText("Próximo");
            viewPager.setCurrentItem(0);
        }
    }

}
