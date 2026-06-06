package com.miriapp.oficial.activities;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;

import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import com.itsronald.widget.ViewPagerIndicator;
import com.miriapp.oficial.R;
import com.miriapp.oficial.adapter.AdapterCircleIndicator;
import com.miriapp.oficial.fragments.FragmentImagem1;
import com.miriapp.oficial.fragments.FragmentImagem2;
import com.miriapp.oficial.fragments.FragmentImagem3;
import com.miriapp.oficial.util.TimeUtils;
import com.parse.FindCallback;
import com.parse.GetCallback;
import com.parse.ParseException;
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;
import com.parse.SaveCallback;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class MeuDetalheAnuncioActivity extends AppCompatActivity {
    ViewPager viewPager;
    Toolbar toolbar;
    private TextView txtTitulo, txtDexcricao, txtPreco , txtVendedor , txtbairro, txtRua, txtTelefone, txt_numero_visualizacao, txt_numero_whatsapp;
    private TextView txtDataCriacao,txtDataExpiracao;
    Button btnExcluirParcial;
    Button btnRepublicar;
    public   StringBuilder objectIdproduto , objectIdAnuncio,objectIdUser, telefone;
    private ProgressDialog dialogProgress;
    public String url1, url2, url3;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meu_detalhe_anuncio);
        this.objectIdproduto = new StringBuilder();
        this.objectIdAnuncio = new StringBuilder();
        this.objectIdUser = new StringBuilder();
        this.telefone = new StringBuilder();
        toolbar = findViewById(R.id.toolbarDetalhes);
        setSupportActionBar(toolbar);

        getSupportActionBar().setTitle("Detalhes");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        // toolbar.setNavigationIcon(R.drawable.ic_code_holo_dark);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //  Toast.makeText(CadastroUsuarioActivity.this, "Click sobre a navegacao", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        viewPager = (ViewPager) findViewById(R.id.pager);
        final ViewPager.LayoutParams layoutParams = new ViewPager.LayoutParams();
        layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
        layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        layoutParams.gravity = Gravity.BOTTOM;

        final ViewPagerIndicator viewPagerIndicator = new ViewPagerIndicator(MeuDetalheAnuncioActivity.this);
        viewPagerIndicator.setSelectedDotColor(getResources().getColor(R.color.primaryDarkColor));
        viewPagerIndicator.setUnselectedDotColor(getResources().getColor(R.color.red));
        viewPager.addView(viewPagerIndicator, layoutParams);

        btnExcluirParcial = findViewById(R.id.btn_excluir_anuncio);
        txtTitulo = findViewById(R.id.txtTitulo);
        txtDexcricao = findViewById(R.id.txtDescricao);
        txtPreco = findViewById(R.id.txtPrecoDetalhes);
        txtVendedor = findViewById(R.id.txtVendedor);
        txtRua = findViewById(R.id.txtRua);
        txtbairro = findViewById(R.id.txtBairro);
        txtDataCriacao = findViewById(R.id.txt_data_criacao);
        txtDataExpiracao = findViewById(R.id.txt_data_expiracao);
        txtTelefone = findViewById(R.id.txtTelefone);
        btnRepublicar = findViewById(R.id.btn_republicar_anuncio);
        // scrollView =  findViewById(R.id.scrollDetalhe);
        txt_numero_visualizacao = findViewById(R.id.txt_numero_visualizacao);
        txt_numero_whatsapp = findViewById(R.id.txt_numero_whatsapp);
        //  scrollView.setVerticalScrollBarEnabled(false);
        //  scrollView.setHorizontalScrollBarEnabled(false);
      //  final String[] idUser = new String[1];

        dialogProgress = new ProgressDialog(this);
        dialogProgress.setCancelable(false);
        dialogProgress.setTitle("Aguarde...");
        btnExcluirParcial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new AlertDialog.Builder(MeuDetalheAnuncioActivity.this)
                        .setMessage("Tem certeza que deseja excluir seu anuncio?").setPositiveButton("ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(final DialogInterface dialogInterface, int i) {
                        dialogProgress.show();
                        ParseObject produto = ParseObject.createWithoutData("produto", objectIdproduto.toString());
                        produto.put("excluido", "s");
                        produto.saveInBackground(new SaveCallback() {
                            @Override
                            public void done(ParseException e) {
                                if (e == null) {
                                    if(dialogProgress.isShowing()){
                                        dialogProgress.dismiss();
                                    }
                                    Toast.makeText(
                                            MeuDetalheAnuncioActivity.this,
                                            "Anúncio excluído com sucesso!",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                    setResult(RESULT_OK);
                                    finish();
                                } else {
                                    if(dialogProgress.isShowing()){
                                        dialogProgress.dismiss();
                                    }
                                    new AlertDialog.Builder(
                                            MeuDetalheAnuncioActivity.this
                                    )
                                            .setMessage(
                                                    "Falha ao excluir seu anuncio, tente novamente daqui a pouco!"
                                            )
                                            .setPositiveButton("ok", null)
                                            .show();
                                }
                            }
                        });
                    }
                }).setNegativeButton("Não", null).show();
            }
        });

        btnRepublicar.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {
                        dialogProgress.show();
                        ParseObject produto = ParseObject.createWithoutData("produto", objectIdproduto.toString());
                        produto.put("status", "veiculando");
                        produto.put("dataExpiracao", TimeUtils.adicionarDias(30));
                        produto.saveInBackground(new SaveCallback() {
                                    @Override
                                    public void done(ParseException e) {

                                        if(dialogProgress.isShowing()){
                                            dialogProgress.dismiss();
                                        }

                                        if(e == null){

                                            Toast.makeText(
                                                    MeuDetalheAnuncioActivity.this,
                                                    "Anúncio republicado com sucesso!",
                                                    Toast.LENGTH_LONG
                                            ).show();

                                            setResult(
                                                    RESULT_OK
                                            );

                                            finish();

                                        } else {
                                            new AlertDialog.Builder(MeuDetalheAnuncioActivity.this)
                                                    .setMessage("Falha ao republicar anúncio.")
                                                    .setPositiveButton("OK", null)
                                                    .show();
                                        }
                                    }
                                });
                    }
                });


        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            final String produto = extras.getString("produto");
            objectIdproduto.append(produto);
            String titulo = extras.getString("titulo");
            String descricao = extras.getString("descricao");
            final String preco = extras.getString("preco");
            txtTitulo.setText(titulo);
            txtDexcricao.setText(descricao);
            txtPreco.setText(preco);
            String status = extras.getString("status");
            if ("expirado".equals(status)) {
                btnRepublicar.setVisibility(View.VISIBLE);}
            String idAnuncio = extras.getString("idAnuncio");
            objectIdAnuncio.append(idAnuncio);
            long createdAt = extras.getLong("createdAt");
            Date dtCriacao = new Date(createdAt);
            SimpleDateFormat dt = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            txtDataCriacao.setText(dt.format(dtCriacao));
            long dataExpiracaoMillis = extras.getLong("dataExpiracao", 0);
            if(dataExpiracaoMillis > 0){
                Date dataExpiracao = new Date(dataExpiracaoMillis);
                txtDataExpiracao.setText(dt.format(dataExpiracao));
            } else {
                txtDataExpiracao.setText("-");
            }
            getAnuncio();
            carregarImagens(produto);
        }
    }

    private void carregarImagens(String produto){

        ParseQuery<ParseObject> queryImagens =
                ParseQuery.getQuery("ImagemProduto");

        queryImagens.whereEqualTo(
                "produto",
                produto
        );

        queryImagens.getFirstInBackground(
                new GetCallback<ParseObject>() {

                    @Override
                    public void done(
                            ParseObject object,
                            ParseException e
                    ) {

                        if(e == null && object != null){

                            AdapterCircleIndicator
                                    viewPagerAdapter =
                                    new AdapterCircleIndicator(
                                            getSupportFragmentManager()
                                    );

                            ParseFile file1 =
                                    object.getParseFile("img1");

                            if(file1 != null){

                                url1 = file1.getUrl();

                                Bundle bundleIm1 =
                                        new Bundle();

                                bundleIm1.putString(
                                        "img1",
                                        url1
                                );

                                FragmentImagem1 fragobj1 =
                                        new FragmentImagem1();

                                fragobj1.setArguments(bundleIm1);

                                viewPagerAdapter.addFragment(
                                        fragobj1
                                );
                            }

                            ParseFile file2 =
                                    object.getParseFile("img2");

                            if(file2 != null){

                                url2 = file2.getUrl();

                                Bundle bundleIm2 =
                                        new Bundle();

                                bundleIm2.putString(
                                        "img2",
                                        url2
                                );

                                FragmentImagem2 fragobj2 =
                                        new FragmentImagem2();

                                fragobj2.setArguments(bundleIm2);

                                viewPagerAdapter.addFragment(
                                        fragobj2
                                );
                            }

                            ParseFile file3 =
                                    object.getParseFile("img3");

                            if(file3 != null){

                                url3 = file3.getUrl();

                                Bundle bundleIm3 =
                                        new Bundle();

                                bundleIm3.putString(
                                        "img3",
                                        url3
                                );

                                FragmentImagem3 fragobj3 =
                                        new FragmentImagem3();

                                fragobj3.setArguments(bundleIm3);

                                viewPagerAdapter.addFragment(
                                        fragobj3
                                );
                            }

                            viewPager.setAdapter(
                                    viewPagerAdapter
                            );
                        }
                    }
                });
    }

    private void getAnuncio() {
        ParseQuery<ParseObject> anuncioQuery = ParseQuery.getQuery("anuncio");
        anuncioQuery.whereEqualTo("objectId", objectIdAnuncio.toString());
        anuncioQuery.getFirstInBackground(new GetCallback<ParseObject>() {
            @Override
            public void done(ParseObject o, ParseException e) {
                if(e == null && o != null){
                    txt_numero_visualizacao.setText(String.valueOf(o.getInt("visualizacao")));
                    txt_numero_whatsapp.setText(String.valueOf(o.getInt("contatosWhatsapp")));
                    String idUser = o.getString("usuario");
                    Log.i("TESTE_USUARIO", "idUser = " + idUser);
                    if(idUser != null && !idUser.isEmpty()){
                        getAnunciante(idUser);
                        getEndereco(idUser);
                    }
                }else if(e != null){
                    e.printStackTrace();
                }
            }
        });
    }

    private void getEndereco(String idUser) {
     /*   if(!dialogProgress.isShowing()){
            dialogProgress.show();
        }*/
        ParseQuery<ParseObject> endrecoQuery = ParseQuery.getQuery("Endereco");
        endrecoQuery.whereEqualTo("usuario",idUser);
        endrecoQuery.getFirstInBackground(new GetCallback<ParseObject>() {
            @Override
            public void done(ParseObject p, ParseException e) {
                if(e == null && p != null){

                    txtRua.setText(
                            p.getString("rua")
                    );

                    txtbairro.setText(
                            p.getString("bairro")
                    );
                    String telefonePrincipal =
                            p.getString("telefone");

                    String telefoneSecundario =
                            p.getString("telefone2");
                    telefone.setLength(0);

                    if(telefonePrincipal != null
                            && !telefonePrincipal.isEmpty()){

                        telefone.append(telefonePrincipal);
                    }

                    if(telefoneSecundario != null
                            && !telefoneSecundario.isEmpty()){

                        if(telefone.length() > 0){
                            telefone.append("\n");
                        }

                        telefone.append(telefoneSecundario);
                    }

                    txtTelefone.setText(
                            telefone.toString()
                    );

                }
            }
        });
    }

    private void getAnunciante(String idUser) {
        ParseQuery<ParseUser> query = ParseUser.getQuery();
        query.whereEqualTo("objectId", idUser);
        query.getFirstInBackground(new GetCallback<ParseUser>() {
            @Override
            public void done(ParseUser o, ParseException e) {
                if(e == null && o != null){

                    txtVendedor.setText(
                            o.getUsername()
                    );

                }else if(e != null){
                    e.printStackTrace();
                }
            }
        });
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        boolean permissionGranted = false;
        switch (requestCode) {
            case 9:
                permissionGranted = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                break;
        }
        if (permissionGranted) {
            //  efetuarligacao();
        } else {
            //  Toast.makeText(MeuDetalheAnuncioActivity.this, "Você não aceitou a permissão.", Toast.LENGTH_SHORT).show();
            new AlertDialog.Builder(MeuDetalheAnuncioActivity.this).setMessage("Você precisa permitir o acesso a chamada telefonica").show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_meu_anuncio_detalhe, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();
        //noinspection SimplifiableIfStatement
        if (id == R.id.menu_add_foto) {
            if(!objectIdproduto.toString().isEmpty()){
                Intent intent = new Intent(MeuDetalheAnuncioActivity.this, ImagemProdutoActivity.class);
                intent.putExtra("idproduto",objectIdproduto.toString());
                intent.putExtra("img1",url1);
                intent.putExtra("img2",url2);
                intent.putExtra("img3",url3);
                startActivity(intent);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }



}
