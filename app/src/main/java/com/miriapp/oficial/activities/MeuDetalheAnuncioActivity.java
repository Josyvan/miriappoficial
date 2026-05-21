package com.miriapp.oficial.activities;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;

import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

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
    private AdapterCircleIndicator mAdapterIndicator;
    ViewPager viewPager;
    Toolbar toolbar;
    private TextView txtTitulo, txtDexcricao, txtPreco , txtVendedor , txtbairro, txtRua, txtTelefone, txt_numero_visualizacao;
    private TextView txtDataCriacao,txtDataExpiracao;
    Button btnExcluirParcial;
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
        // scrollView =  findViewById(R.id.scrollDetalhe);
        txt_numero_visualizacao = findViewById(R.id.txt_numero_visualizacao);
        //  scrollView.setVerticalScrollBarEnabled(false);
        //  scrollView.setHorizontalScrollBarEnabled(false);
        final String[] idUser = new String[1];
        btnExcluirParcial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new AlertDialog.Builder(MeuDetalheAnuncioActivity.this)
                        .setMessage("Tem certeza que deseja excluir seu anuncio?").setPositiveButton("ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(final DialogInterface dialogInterface, int i) {
                        dialogProgress = new ProgressDialog(MeuDetalheAnuncioActivity.this);
                        dialogProgress.setCancelable(false);
                        dialogProgress.setTitle("Aguarde...");
                        dialogProgress.show();
                        ParseQuery<ParseObject> queryProduto = ParseQuery.getQuery("produto");
                        queryProduto.getInBackground(objectIdproduto.toString(), new GetCallback<ParseObject>() {
                            @Override
                            public void done(ParseObject object, ParseException e) {
                                if (e == null) {
                                    object.put("excluido", "s");
                                    object.saveInBackground(new SaveCallback() {
                                        @Override
                                        public void done(ParseException e) {
                                            if (e == null) {
                                                dialogProgress.dismiss();
                                                new AlertDialog.Builder(MeuDetalheAnuncioActivity.this)
                                                        .setMessage("Seu anuncio foi exluido com sucesso!").setPositiveButton("ok", null).show();
                                            } else {
                                                dialogProgress.dismiss();
                                                new AlertDialog.Builder(MeuDetalheAnuncioActivity.this)
                                                        .setMessage("Falha ao excluir seu anuncio, tente novammente daqui a pouco!").setPositiveButton("ok", null).show();
                                            }
                                        }
                                    });
                                } else {
                                    dialogProgress.dismiss();
                                }
                            }
                        });
                    }
                }).setNegativeButton("Não", null).show();
            }
        });
        dialogProgress = new ProgressDialog(this);
        dialogProgress.setCancelable(false);
        dialogProgress.setTitle("Aguarde...");
        dialogProgress.show();


        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            final String produto = extras.getString("produto");
            objectIdproduto.append(produto);
            String titulo = extras.getString("titulo");
            String descricao = extras.getString("descricao");
            final String preco = extras.getString("preco");
            String img1 = extras.getString("img1");
            String img2 = extras.getString("img2");
            String img3 = extras.getString("img3");

            txtTitulo.setText(titulo);
            txtDexcricao.setText(descricao);
            txtPreco.setText(preco);

            ParseQuery<ParseObject> queryProduto = ParseQuery.getQuery("produto");
         //   Log.i("ObjectId", produto);
            queryProduto.whereEqualTo("objectId", produto);
            queryProduto.findInBackground(new FindCallback<ParseObject>() {
                @Override
                public void done(List<ParseObject> objects, ParseException e) {
                    for (ParseObject o : objects) {
                        objectIdAnuncio.append(o.getParseObject("anuncio").getObjectId());
                        // NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                        SimpleDateFormat dt = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
                        Date dtCriacao = o.getCreatedAt();
                        txtDataCriacao.setText(dt.format(dtCriacao));
                        Calendar c = Calendar.getInstance();
                        c.setTime(dtCriacao);
                        c.add(Calendar.DATE, +10);
                        txtDataExpiracao.setText(dt.format(c.getTime()));
                        getAnuncio(idUser);
                    }

                }
            });
            ParseQuery<ParseObject> queryImagens = ParseQuery.getQuery("ImagemProduto");
            queryImagens.whereEqualTo("produto",produto );
            queryImagens.findInBackground(new FindCallback<ParseObject>() {
                @Override
                public void done(List<ParseObject> objects, ParseException e) {
                    if(e== null){
                        AdapterCircleIndicator viewPagerAdapter = new AdapterCircleIndicator(getSupportFragmentManager());
                        if(!objects.isEmpty()){
                            ParseObject imagens = objects.get(0);
                            ParseFile imagen1 = imagens.getParseFile("img1");
                            if(imagen1 != null){
                                 url1 =imagen1.getUrl();
                                if(!url1.isEmpty()){
                                    Bundle bundleIm1=new Bundle();
                                    bundleIm1.putString("img1", url1);
                                    FragmentImagem1 fragobj1=new FragmentImagem1();
                                    fragobj1.setArguments(bundleIm1);
                                    viewPagerAdapter.addFragment(fragobj1);
                                }
                            }
                            ParseFile imagen2 = imagens.getParseFile("img2");
                            if(imagen2 != null){
                                url2 =imagen2.getUrl();
                                if(!url2.isEmpty()){
                                    Bundle bundleIm2=new Bundle();
                                    bundleIm2.putString("img2", url2);
                                    FragmentImagem2 fragobj2=new FragmentImagem2();
                                    fragobj2.setArguments(bundleIm2);
                                    viewPagerAdapter.addFragment(fragobj2);
                                }

                            }
                            ParseFile imagen3  = imagens.getParseFile("img3");
                            if(imagen3 != null){
                                url3 =imagen3.getUrl();
                                if(!url3.isEmpty()){
                                    Bundle bundleIm3=new Bundle();
                                    bundleIm3.putString("img3", url3);
                                    FragmentImagem3 fragobj3=new FragmentImagem3();
                                    fragobj3.setArguments(bundleIm3);
                                    viewPagerAdapter.addFragment(fragobj3);

                                }
                            }
                            viewPager.setAdapter(viewPagerAdapter);
                        }

                    }

                }
            });

         /**   Bundle bundleIm1 = new Bundle();
            bundleIm1.putString("img1", "");
            FragmentImagem1 fragobj1 = new FragmentImagem1();
            fragobj1.setArguments(bundleIm1);

            Bundle bundleIm2 = new Bundle();
            bundleIm2.putString("img2", "");
            FragmentImagem2 fragobj2 = new FragmentImagem2();
            fragobj2.setArguments(bundleIm2);

            Bundle bundleIm3 = new Bundle();
            bundleIm3.putString("img3", "");
            FragmentImagem3 fragobj3 = new FragmentImagem3();
            fragobj3.setArguments(bundleIm3);


            mAdapterIndicator = new AdapterCircleIndicator(getSupportFragmentManager());


            mAdapterIndicator.addFragment(fragobj1);
            mAdapterIndicator.addFragment(fragobj2);
            mAdapterIndicator.addFragment(fragobj3);

            viewPager.setAdapter(mAdapterIndicator);


            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.primary_dark));

            } */

        }

    }

    private void getAnuncio( final String[] idUser) {
        ParseQuery<ParseObject> anuncioQuery = ParseQuery.getQuery("anuncio");
        anuncioQuery.whereEqualTo("objectId", objectIdAnuncio.toString());
        anuncioQuery.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> objects, ParseException e) {
                if(e== null){
                    for(final ParseObject o : objects){
                        //    preco[0] = o.getNumber("preco");
                          txt_numero_visualizacao.setText(String.valueOf(o.getInt("visualizacao")));
                        idUser[0] = o.getString("usuario");
                        //  txtVendedor.setText(idUser[0]);

                        getAnunciante(idUser);// Método para recupera o anucnciante
                        getEndereco(idUser);// Metdo para recuperar o endereço


                    }
                }else{
                    e.printStackTrace();
                }

            }
        });
    }

    private void getEndereco(String[] idUser) {
        if(!dialogProgress.isShowing()){
            dialogProgress.show();
        }
        ParseQuery<ParseObject> endrecoQuery = ParseQuery.getQuery("Endereco");
        endrecoQuery.whereEqualTo("usuario",idUser[0].toString());
        endrecoQuery.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> objects, ParseException e) {
                if(e== null){
                    for(ParseObject p : objects){
                        txtRua.setText(p.getString("rua"));
                        txtbairro.setText(p.getString("bairro"));
                        txtTelefone.setText(p.getString("telefone"));
                        telefone.append(p.getString("telefone"));
                    }

                }else{
                    e.printStackTrace();
                }
            }
        });
    }

    private void getAnunciante(String[] idUser) {
        ParseQuery<ParseUser> query = ParseUser.getQuery();
        query.whereEqualTo("objectId", idUser[0].toString());
        query.findInBackground(new FindCallback<ParseUser>() {
            @Override
            public void done(List<ParseUser> objects, ParseException e) {
                if(e== null){
                    for(ParseUser o : objects){
                      //  Log.i("Usuario", o.getUsername());
                        txtVendedor.setText(o.getUsername());
                        if(dialogProgress.isShowing()){
                            dialogProgress.dismiss();
                        }
                    }
                }else{
                    e.printStackTrace();
                }
            }
        });
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        boolean permissionGranted = false;
        switch(requestCode){
            case 9:
                permissionGranted = grantResults[0]== PackageManager.PERMISSION_GRANTED;
                break;
        }
        if(permissionGranted){
          //  efetuarligacao();
        }else {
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
