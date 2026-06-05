package com.miriapp.oficial.activities;


import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.itsronald.widget.ViewPagerIndicator;
import com.miriapp.oficial.R;
import com.miriapp.oficial.adapter.AdapterCircleIndicator;
import com.miriapp.oficial.fragments.FragmentImagem1;
import com.miriapp.oficial.fragments.FragmentImagem2;
import com.miriapp.oficial.fragments.FragmentImagem3;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;
import com.parse.SaveCallback;

import java.text.SimpleDateFormat;
import java.util.List;


public class DetalhesAnuncioActivity extends AppCompatActivity {
    ViewPager viewPager;
    Toolbar toolbar;
    ScrollView  scrollView;
    private TextView txtTitulo, txtDexcricao, txtPreco , txtVendedor , txtbairro, txtRua, txtTelefone1, txtTelefone2 ,txtData,txtHora, txtDenunciar;
    private EditText edtDenunciar;
    FloatingActionButton btnAactionLigar, btnWhatsapp;
    public   StringBuilder objectIdproduto , objectIdAnuncio,objectIdUser, telefone;
   // private ProgressDialog dialogProgress;
    ProgressBar progress_anuncio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes_anuncio);

        this.objectIdproduto = new StringBuilder();
        this.objectIdAnuncio = new StringBuilder();
        this.objectIdUser = new StringBuilder();
        this.telefone = new StringBuilder();

        toolbar  =  findViewById(R.id.toolbarDetalhes);
        setSupportActionBar(toolbar);

        getSupportActionBar().setTitle("Detalhes do anúncio ");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        progress_anuncio = findViewById(R.id.progress_anuncio);
        // toolbar.setNavigationIcon(R.drawable.ic_code_holo_dark);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //  Toast.makeText(CadastroUsuarioActivity.this, "Click sobre a navegacao", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        viewPager =  findViewById(R.id.pager);
        final ViewPager.LayoutParams layoutParams = new ViewPager.LayoutParams();
        layoutParams.width = LayoutParams.MATCH_PARENT;
        layoutParams.height = LayoutParams.WRAP_CONTENT;
        layoutParams.gravity = Gravity.BOTTOM;
        final ViewPagerIndicator viewPagerIndicator = new ViewPagerIndicator(DetalhesAnuncioActivity.this);
        viewPagerIndicator.setSelectedDotColor(getResources().getColor(R.color.primaryDarkColor));
        viewPagerIndicator.setUnselectedDotColor(getResources().getColor(R.color.red));
        viewPager.addView(viewPagerIndicator, layoutParams);
        txtTitulo =  findViewById(R.id.txtTitulo);
        txtDexcricao = findViewById(R.id.txtDescricao);
        txtPreco =  findViewById(R.id.txtPrecoDetalhes);
        txtVendedor = findViewById(R.id.txtVendedor);
        txtRua =  findViewById(R.id.txtRua);
        txtbairro =  findViewById(R.id.txtBairro);
        txtData =  findViewById(R.id.txtDate);
        txtHora =  findViewById(R.id.txtHora);
        txtDenunciar=  findViewById(R.id.id_txt_denunciar);
        txtTelefone1 =  findViewById(R.id.txtTelefone1);
        txtTelefone2 = findViewById(R.id.txtTelefone2);
        btnAactionLigar =  findViewById(R.id.btn_ac_ligar);
        btnWhatsapp = findViewById(R.id.btn_whatsapp);
        scrollView = findViewById(R.id.scrollDetalhe);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setHorizontalScrollBarEnabled(false);
        txtDenunciar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(ParseUser.getCurrentUser() != null){
                   denunciar();
                }else{
                    Toast.makeText(DetalhesAnuncioActivity.this, "Você precisa efetuar  login para realizar esta operação", Toast.LENGTH_SHORT).show();
                }

            }
        });
        btnAactionLigar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + telefone.toString()));

                startActivity(intent);

            }
        });

        btnWhatsapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (objectIdAnuncio.length() > 0) {

                    ParseObject anuncio = ParseObject.createWithoutData(
                            "anuncio",
                            objectIdAnuncio.toString()
                    );

                    anuncio.increment("contatosWhatsapp");
                    anuncio.saveEventually();
                }

                String numero = telefone.toString()
                        .replace("(", "")
                        .replace(")", "")
                        .replace("-", "")
                        .replace(" ", "");

                String mensagem =
                        "Olá " + txtVendedor.getText().toString() + "! 👋\n\n" +
                                "Vi seu anúncio no MiriApp:\n\n" +
                                "📌 " + txtTitulo.getText().toString() +
                                "\n💰 " + txtPreco.getText().toString() +
                                "\n📍 " + txtbairro.getText().toString() +
                                "\n\nEle ainda está disponível?";

                String url = "https://wa.me/55" +
                        numero +
                        "?text=" +
                        Uri.encode(mensagem);

                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));

                startActivity(intent);
            }
        });

        mostrarCarregamento();
        final String[] idUser = new String[1];

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            String idproduto = extras.getString("idProduto");
            String titulo = extras.getString("titulo");
            String descricao = extras.getString("descricao");
            String preco = extras.getString("preco");
            String img1 = extras.getString("img1");
            String img2 = extras.getString("img2");
            String img3 = extras.getString("img3");

            txtTitulo.setText(titulo);
            txtDexcricao.setText(descricao);
            txtPreco.setText(preco);

            ParseQuery<ParseObject> queryProduto = ParseQuery.getQuery("produto");
            queryProduto.whereEqualTo("objectId", idproduto);
            queryProduto.findInBackground(new FindCallback<ParseObject>() {
                @Override
                public void done(List<ParseObject> objects, ParseException e) {
                    if(e== null){
                        for (ParseObject o : objects){
                            objectIdAnuncio.append(o.getParseObject("anuncio").getObjectId());
                            //  NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                            SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy");
                            SimpleDateFormat dtHora = new SimpleDateFormat("HH:mm:ss");
                            txtData.setText(dtData.format(o.getCreatedAt()));
                            txtHora.setText(dtHora.format(o.getCreatedAt()));
                            getAnuncio(idUser);
                        }
                    }else{
                        Toast.makeText(DetalhesAnuncioActivity.this, " Não foi possivel trazer anuncios", Toast.LENGTH_SHORT).show();
                    }

                }
            });

           ParseQuery<ParseObject> queryImagens = ParseQuery.getQuery("ImagemProduto");
            queryImagens.whereEqualTo("produto",idproduto );
            queryImagens.findInBackground(new FindCallback<ParseObject>() {
                @Override
                public void done(List<ParseObject> objects, ParseException e) {
                     if(e== null){
                         AdapterCircleIndicator viewPagerAdapter = new AdapterCircleIndicator(getSupportFragmentManager());
                         if(!objects.isEmpty()){
                             ParseObject imagens = objects.get(0);
                             ParseFile imagen1 = imagens.getParseFile("img1");
                             if(imagen1 != null){
                                 String url1 =imagen1.getUrl();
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
                                 String url2 =imagen2.getUrl();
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
                                 String url3 =imagen3.getUrl();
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


       /**     Bundle bundleIm1=new Bundle();
            bundleIm1.putString("img1", img1);
            FragmentImagem1 fragobj1=new FragmentImagem1();
            fragobj1.setArguments(bundleIm1);

            Bundle bundleIm2=new Bundle();
            bundleIm2.putString("img2", img2);
            FragmentImagem2 fragobj2=new FragmentImagem2();
            fragobj2.setArguments(bundleIm2);

            Bundle bundleIm3=new Bundle();
            bundleIm3.putString("img3", img3);
            FragmentImagem3 fragobj3=new FragmentImagem3();
            fragobj3.setArguments(bundleIm3);

            AdapterCircleIndicator viewPagerAdapter = new AdapterCircleIndicator(getSupportFragmentManager());

            viewPagerAdapter.addFragment(fragobj1);
            viewPagerAdapter.addFragment(fragobj2);
            viewPagerAdapter.addFragment(fragobj3);
            viewPager.setAdapter(viewPagerAdapter);   */


         //   if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            //    getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.primary_dark));
         //   }


        }

    }
    private void denunciar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View v = inflater.inflate(R.layout.dialogo_denunciar,null);
        edtDenunciar  = v.findViewById(R.id.txtDenunciar);
        builder.setView(v);
        builder.setPositiveButton("Enviar denuncia", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {

                if(edtDenunciar.getText().toString().length() <6){
                    edtDenunciar.setError("campo como menos de 6 caracteres!");
                }else{
                    ParseObject parseDenunciar = new ParseObject("denuncia");
                    parseDenunciar.put("usuario", ParseUser.getCurrentUser().getObjectId());
                    parseDenunciar.put("anuncio", objectIdAnuncio.toString());
                    parseDenunciar.put("denuncia", edtDenunciar.getText().toString());
                    parseDenunciar.saveInBackground(new SaveCallback() {
                        @Override
                        public void done(ParseException e) {
                            if(e== null){
                                Toast.makeText(DetalhesAnuncioActivity.this, "Denuncia foi para análise", Toast.LENGTH_SHORT).show();
                            }else {
                                Toast.makeText(DetalhesAnuncioActivity.this, "Falha ao efetuar sua denuncia , tente daqui a pouco!", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }

            }
        });
        builder.setNegativeButton("Cancelar", null);
        AlertDialog dialogoDenuncia = builder.create();
        dialogoDenuncia.show();


    }

    private void getAnuncio( final String[] idUser) {
        mostrarCarregamento();
        ParseQuery<ParseObject> anuncioQuery = ParseQuery.getQuery("anuncio");
        anuncioQuery.whereEqualTo("objectId", objectIdAnuncio.toString());
        anuncioQuery.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> objects, ParseException e) {
                if(e== null){
                        ParseObject anuncio = objects.get(0);
                        //    preco[0] = o.getNumber("preco");
                        idUser[0] = anuncio.getString("usuario");
                        //  txtVendedor.setText(idUser[0]);
                        String user =anuncio.getString("usuario");
                      //  System.out.println("Anuncio ="+ user);
                        if(ParseUser.getCurrentUser()== null ){
                          //  ParseObject anuncio = new ParseObject("anuncio");
                            //anuncio.setObjectId(o.getParseObject("anuncio").getObjectId());
                            anuncio.setObjectId(anuncio.getObjectId());
                            anuncio.increment("visualizacao");
                            anuncio.saveInBackground();
                        }else if( !user.equals(ParseUser.getCurrentUser().getObjectId())){
                        //    ParseObject anuncio = new ParseObject("anuncio");
                            anuncio.setObjectId(anuncio.getObjectId());
                            anuncio.increment("visualizacao");
                            anuncio.saveInBackground();
                        }
                        getAnunciante(idUser);// Método para recupera o anunciante
                        getEndereco(idUser);// Metdo para recuperar o endereço



                }else{
                    e.printStackTrace();
                }

            }
        });
    }

    private void getEndereco(String[] idUser) {
      //  mostrarCarregamento();
        ParseQuery<ParseObject> endrecoQuery = ParseQuery.getQuery("Endereco");
        endrecoQuery.whereEqualTo("usuario",idUser[0].toString());
        endrecoQuery.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> objects, ParseException e) {
                if(e== null){
                    for(ParseObject p : objects){
                        txtRua.setText(p.getString("rua"));
                        txtbairro.setText(p.getString("bairro"));
                        txtTelefone1.setText(p.getString("telefone"));
                        txtTelefone2.setText(p.getString("telefone2"));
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
                        txtVendedor.setText(o.getString("nome"));
                       esconderCarregamento();
                    }
                }else{
                    e.printStackTrace();
                }
            }
        });
    }


    public void mostrarCarregamento(){
       if( !progress_anuncio.isShown()) {
           progress_anuncio.setVisibility(View.VISIBLE) ;
       }

    }

    public void esconderCarregamento(){
        if(progress_anuncio.isShown()){
            progress_anuncio.setVisibility(View.GONE);
        }
    }

}
