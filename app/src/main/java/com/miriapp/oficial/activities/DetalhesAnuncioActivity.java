package com.miriapp.oficial.activities;


import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.button.MaterialButton;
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
    ScrollView scrollView;
    private TextView txtTitulo, txtDexcricao, txtPreco, txtVendedor, txtbairro, txtRua,
            txtTelefone1, txtTelefone2, txtData, txtHora, txtDenunciar,
            txtIndicadorImagem, chipCategoria, txtInfoCategoria;
    private EditText edtDenunciar;
    private View btnVoltarOverlay;
    MaterialButton btnLigar, btnChatWhatsapp;
    public StringBuilder objectIdproduto, objectIdAnuncio, objectIdUser, telefone;
    ProgressBar progress_anuncio;

    // Total de imagens carregadas no ViewPager — usado pelo indicador "1/3"
    private int totalImagens = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes_anuncio);

        this.objectIdproduto = new StringBuilder();
        this.objectIdAnuncio = new StringBuilder();
        this.objectIdUser = new StringBuilder();
        this.telefone = new StringBuilder();

        progress_anuncio = findViewById(R.id.progress_anuncio);

        // ── Botão de voltar flutuante (substitui a Toolbar antiga) ──
        btnVoltarOverlay = findViewById(R.id.btnVoltarOverlay);
        btnVoltarOverlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        viewPager = findViewById(R.id.pager);

        txtTitulo = findViewById(R.id.txtTitulo);
        txtDexcricao = findViewById(R.id.txtDescricao);
        txtPreco = findViewById(R.id.txtPrecoDetalhes);
        txtVendedor = findViewById(R.id.txtVendedor);
        txtRua = findViewById(R.id.txtRua);
        txtbairro = findViewById(R.id.txtBairro);
        txtData = findViewById(R.id.txtData);
        txtHora = findViewById(R.id.txtHora);
        txtDenunciar = findViewById(R.id.id_txt_denunciar);
        txtTelefone1 = findViewById(R.id.txtTelefone1);
        txtTelefone2 = findViewById(R.id.txtTelefone2);
        txtIndicadorImagem = findViewById(R.id.txtIndicadorImagem);
        chipCategoria = findViewById(R.id.chipCategoria);
        txtInfoCategoria = findViewById(R.id.txtInfoCategoria);

        btnLigar = findViewById(R.id.btnLigar);
        btnChatWhatsapp = findViewById(R.id.btnChatWhatsapp);

        scrollView = findViewById(R.id.scrollDetalhe);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setHorizontalScrollBarEnabled(false);

        txtDenunciar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ParseUser.getCurrentUser() != null) {
                    denunciar();
                } else {
                    Toast.makeText(DetalhesAnuncioActivity.this, "Você precisa efetuar  login para realizar esta operação", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // ── "Ligar" (antigo FAB btnAactionLigar) ──
        btnLigar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + telefone.toString()));
                startActivity(intent);
            }
        });

        // ── "Chat" (antigo FAB btnWhatsapp) ──
        btnChatWhatsapp.setOnClickListener(new View.OnClickListener() {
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

            txtTitulo.setText(titulo);
            txtDexcricao.setText(descricao);
            txtPreco.setText(preco);

            objectIdproduto.append(idproduto);

            ParseQuery<ParseObject> queryProduto = ParseQuery.getQuery("produto");
            queryProduto.whereEqualTo("objectId", idproduto);
            queryProduto.findInBackground(new FindCallback<ParseObject>() {
                @Override
                public void done(List<ParseObject> objects, ParseException e) {
                    if (e == null) {
                        for (ParseObject o : objects) {
                            objectIdAnuncio.append(o.getParseObject("anuncio").getObjectId());
                            SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy");
                            SimpleDateFormat dtHora = new SimpleDateFormat("HH:mm:ss");
                            txtData.setText(dtData.format(o.getCreatedAt()));
                            txtHora.setText(dtHora.format(o.getCreatedAt()));

                            // ── Categoria — popula chip + linha "Informações" ──
                            String categoria = o.getString("Categoria");
                            if (categoria != null && !categoria.isEmpty()) {
                                chipCategoria.setText(categoria);
                                chipCategoria.setVisibility(View.VISIBLE);
                                txtInfoCategoria.setText(categoria);
                            } else {
                                txtInfoCategoria.setText("—");
                            }

                            getAnuncio(idUser);
                        }
                    } else {
                        Toast.makeText(DetalhesAnuncioActivity.this, " Não foi possivel trazer anuncios", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            ParseQuery<ParseObject> queryImagens = ParseQuery.getQuery("ImagemProduto");
            queryImagens.whereEqualTo("produto", idproduto);
            queryImagens.findInBackground(new FindCallback<ParseObject>() {
                @Override
                public void done(List<ParseObject> objects, ParseException e) {
                    if (e == null) {
                        AdapterCircleIndicator viewPagerAdapter = new AdapterCircleIndicator(getSupportFragmentManager());
                        if (!objects.isEmpty()) {
                            ParseObject imagens = objects.get(0);
                            ParseFile imagen1 = imagens.getParseFile("img1");
                            if (imagen1 != null) {
                                String url1 = imagen1.getUrl();
                                if (!url1.isEmpty()) {
                                    Bundle bundleIm1 = new Bundle();
                                    bundleIm1.putString("img1", url1);
                                    FragmentImagem1 fragobj1 = new FragmentImagem1();
                                    fragobj1.setArguments(bundleIm1);
                                    viewPagerAdapter.addFragment(fragobj1);
                                }
                            }
                            ParseFile imagen2 = imagens.getParseFile("img2");
                            if (imagen2 != null) {
                                String url2 = imagen2.getUrl();
                                if (!url2.isEmpty()) {
                                    Bundle bundleIm2 = new Bundle();
                                    bundleIm2.putString("img2", url2);
                                    FragmentImagem2 fragobj2 = new FragmentImagem2();
                                    fragobj2.setArguments(bundleIm2);
                                    viewPagerAdapter.addFragment(fragobj2);
                                }
                            }
                            ParseFile imagen3 = imagens.getParseFile("img3");
                            if (imagen3 != null) {
                                String url3 = imagen3.getUrl();
                                if (!url3.isEmpty()) {
                                    Bundle bundleIm3 = new Bundle();
                                    bundleIm3.putString("img3", url3);
                                    FragmentImagem3 fragobj3 = new FragmentImagem3();
                                    fragobj3.setArguments(bundleIm3);
                                    viewPagerAdapter.addFragment(fragobj3);
                                }
                            }
                        }
                        viewPager.setAdapter(viewPagerAdapter);

                        // ── Indicador "1/N" ──
                        totalImagens = Math.max(1, viewPagerAdapter.getCount());
                        atualizarIndicadorImagem(0);
                        viewPager.addOnPageChangeListener(new ViewPager.SimpleOnPageChangeListener() {
                            @Override
                            public void onPageSelected(int position) {
                                atualizarIndicadorImagem(position);
                            }
                        });
                    }
                }
            });
        }
    }

    /**
     * Atualiza o texto do pill "posição/total" sobre a imagem,
     * ex: "1/3", "2/3" etc.
     */
    private void atualizarIndicadorImagem(int posicaoAtual) {
        txtIndicadorImagem.setText((posicaoAtual + 1) + "/" + totalImagens);
    }

    private void denunciar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View v = inflater.inflate(R.layout.dialogo_denunciar, null);
        edtDenunciar = v.findViewById(R.id.txtDenunciar);
        builder.setView(v);
        builder.setPositiveButton("Enviar denuncia", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {

                if (edtDenunciar.getText().toString().length() < 6) {
                    edtDenunciar.setError("campo como menos de 6 caracteres!");
                } else {
                    ParseObject parseDenunciar = new ParseObject("denuncia");
                    parseDenunciar.put("usuario", ParseUser.getCurrentUser().getObjectId());
                    parseDenunciar.put("anuncio", objectIdAnuncio.toString());
                    parseDenunciar.put("denuncia", edtDenunciar.getText().toString());
                    parseDenunciar.saveInBackground(new SaveCallback() {
                        @Override
                        public void done(ParseException e) {
                            if (e == null) {
                                Toast.makeText(DetalhesAnuncioActivity.this, "Denuncia foi para análise", Toast.LENGTH_SHORT).show();
                            } else {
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

    private void getAnuncio(final String[] idUser) {
        mostrarCarregamento();
        ParseQuery<ParseObject> anuncioQuery = ParseQuery.getQuery("anuncio");
        anuncioQuery.whereEqualTo("objectId", objectIdAnuncio.toString());
        anuncioQuery.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> objects, ParseException e) {
                if (e == null) {
                    ParseObject anuncio = objects.get(0);
                    idUser[0] = anuncio.getString("usuario");
                    String user = anuncio.getString("usuario");

                    if (ParseUser.getCurrentUser() == null) {
                        anuncio.setObjectId(anuncio.getObjectId());
                        anuncio.increment("visualizacao");
                        anuncio.saveInBackground();
                    } else if (!user.equals(ParseUser.getCurrentUser().getObjectId())) {
                        anuncio.setObjectId(anuncio.getObjectId());
                        anuncio.increment("visualizacao");
                        anuncio.saveInBackground();
                    }
                    getAnunciante(idUser); // Método para recupera o anunciante
                    getEndereco(idUser);   // Método para recuperar o endereço

                } else {
                    e.printStackTrace();
                }
            }
        });
    }

    private void getEndereco(String[] idUser) {
        ParseQuery<ParseObject> endrecoQuery = ParseQuery.getQuery("Endereco");
        endrecoQuery.whereEqualTo("usuario", idUser[0].toString());
        endrecoQuery.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> objects, ParseException e) {
                if (e == null) {
                    for (ParseObject p : objects) {
                        txtRua.setText(p.getString("rua"));
                        txtbairro.setText(p.getString("bairro"));
                        txtTelefone1.setText(p.getString("telefone"));
                        txtTelefone2.setText(p.getString("telefone2"));
                        telefone.append(p.getString("telefone"));
                    }
                } else {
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
                if (e == null) {
                    for (ParseUser o : objects) {
                        txtVendedor.setText(o.getString("nome"));
                        esconderCarregamento();
                    }
                } else {
                    e.printStackTrace();
                }
            }
        });
    }

    public void mostrarCarregamento() {
        if (!progress_anuncio.isShown()) {
            progress_anuncio.setVisibility(View.VISIBLE);
        }
    }

    public void esconderCarregamento() {
        if (progress_anuncio.isShown()) {
            progress_anuncio.setVisibility(View.GONE);
        }
    }

}