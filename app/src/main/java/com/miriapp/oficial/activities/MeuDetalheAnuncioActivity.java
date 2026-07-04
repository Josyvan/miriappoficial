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
import com.parse.ParseException;
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;
import com.parse.SaveCallback;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MeuDetalheAnuncioActivity extends AppCompatActivity {

    // ─── Views ───────────────────────────────────────
    private ViewPager    viewPager;
    private TextView     txtTitulo, txtDescricao, txtPreco;
    private TextView     txtVendedor, txtBairro, txtRua, txtTelefone;
    private TextView     txtDataCriacao, txtDataExpiracao;
    private TextView     txtNumVisualizacao, txtNumWhatsapp;
    private TextView     txtTipoLabel; // Badge "Serviço" ou "Produto"
    private Button       btnExcluir, btnRepublicar;
    private ProgressDialog dialogProgress;

    // ─── Estado ──────────────────────────────────────
    private String objectIdProduto = "";
    private String objectIdAnuncio = "";
    private String url1, url2, url3;

    // ─────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meu_detalhe_anuncio);

        inicializarViews();
        configurarToolbar();
        configurarViewPager();
        configurarDialog();
        carregarExtras();
    }

    // ─── Inicialização ────────────────────────────────
    private void inicializarViews() {
        txtTitulo          = findViewById(R.id.txtTitulo);
        txtDescricao       = findViewById(R.id.txtDescricao);
        txtPreco           = findViewById(R.id.txtPrecoDetalhes);
        txtVendedor        = findViewById(R.id.txtVendedor);
        txtRua             = findViewById(R.id.txtRua);
        txtBairro          = findViewById(R.id.txtBairro);
        txtDataCriacao     = findViewById(R.id.txt_data_criacao);
        txtDataExpiracao   = findViewById(R.id.txt_data_expiracao);
        txtTelefone        = findViewById(R.id.txtTelefone);
        txtNumVisualizacao = findViewById(R.id.txt_numero_visualizacao);
        txtNumWhatsapp     = findViewById(R.id.txt_numero_whatsapp);
        txtTipoLabel       = findViewById(R.id.txtTipoLabel); // ← novo badge
        btnExcluir         = findViewById(R.id.btn_excluir_anuncio);
        btnRepublicar      = findViewById(R.id.btn_republicar_anuncio);
        viewPager          = findViewById(R.id.pager);
    }

    private void configurarToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbarDetalhes);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Detalhes");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void configurarViewPager() {
        ViewPager.LayoutParams lp = new ViewPager.LayoutParams();
        lp.width   = ViewGroup.LayoutParams.MATCH_PARENT;
        lp.height  = ViewGroup.LayoutParams.WRAP_CONTENT;
        lp.gravity = Gravity.BOTTOM;

        ViewPagerIndicator indicator = new ViewPagerIndicator(this);
        indicator.setSelectedDotColor(
                getResources().getColor(R.color.primaryDarkColor));
        indicator.setUnselectedDotColor(
                getResources().getColor(R.color.red));
        viewPager.addView(indicator, lp);
    }

    private void configurarDialog() {
        dialogProgress = new ProgressDialog(this);
        dialogProgress.setCancelable(false);
        dialogProgress.setTitle("Aguarde...");
    }

    // ─── Extras ───────────────────────────────────────
    private void carregarExtras() {
        Bundle extras = getIntent().getExtras();
        if (extras == null) { finish(); return; }

        objectIdProduto = extras.getString("produto", "");
        objectIdAnuncio = extras.getString("idAnuncio", "");
        String tipo     = extras.getString("tipo", "produto"); // "produto" ou "servico"

        // Badge tipo
        if ("servico".equals(tipo)) {
            txtTipoLabel.setText("🛠️ SERVIÇO");
            txtTipoLabel.setVisibility(View.VISIBLE);
        } else {
            txtTipoLabel.setText("🛒 PRODUTO");
            txtTipoLabel.setVisibility(View.VISIBLE);
        }

        txtTitulo.setText(extras.getString("titulo", ""));
        txtDescricao.setText(extras.getString("descricao", ""));
        txtPreco.setText(extras.getString("preco", ""));

        // Datas
        SimpleDateFormat dt =
                new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("pt", "BR"));
        long createdAt = extras.getLong("createdAt", 0);
        if (createdAt > 0)
            txtDataCriacao.setText(dt.format(new Date(createdAt)));

        long dataExp = extras.getLong("dataExpiracao", 0);
        txtDataExpiracao.setText(
                dataExp > 0 ? dt.format(new Date(dataExp)) : "-");

        // Status → republicar
        // 🐛 CORREÇÃO: não confiar só no texto "status" vindo do banco — se a
        // data de expiração já passou, tratamos como expirado mesmo que o
        // campo "status" ainda esteja como "veiculando" (ex.: quando o job
        // que atualiza esse campo no servidor não rodou). Isso é o que fazia
        // o botão "Republicar" não aparecer para anúncios já expirados.
        String status = extras.getString("status", "");
        boolean expirado = "expirado".equals(status)
                || (dataExp > 0 && dataExp < TimeUtils.agora().getTime());
        btnRepublicar.setVisibility(expirado ? View.VISIBLE : View.GONE);

        // Ações
        configurarBotaoExcluir();
        configurarBotaoRepublicar();

        // Dados remotos
        buscarAnuncio(objectIdAnuncio);
        carregarImagens(objectIdProduto);
    }

    // ─── Botão Excluir ────────────────────────────────
    private void configurarBotaoExcluir() {
        btnExcluir.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Excluir anúncio")
                        .setMessage("Tem certeza que deseja excluir este anúncio?")
                        .setPositiveButton("Excluir", (dialog, which) -> excluirProduto())
                        .setNegativeButton("Cancelar", null)
                        .show()
        );
    }

    private void excluirProduto() {
        dialogProgress.show();
        ParseObject produto =
                ParseObject.createWithoutData("produto", objectIdProduto);
        produto.put("excluido", "s");
        produto.saveInBackground(e -> {
            if (dialogProgress.isShowing()) dialogProgress.dismiss();
            if (e == null) {
                Toast.makeText(this,
                        "Anúncio excluído com sucesso!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                new AlertDialog.Builder(this)
                        .setMessage("Falha ao excluir, tente novamente!")
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    // ─── Botão Republicar ─────────────────────────────
    private void configurarBotaoRepublicar() {
        btnRepublicar.setOnClickListener(v -> {
            dialogProgress.show();
            ParseObject produto =
                    ParseObject.createWithoutData("produto", objectIdProduto);
            produto.put("status", "veiculando");
            produto.put("dataExpiracao", TimeUtils.adicionarDias(30));
            produto.saveInBackground(e -> {
                if (dialogProgress.isShowing()) dialogProgress.dismiss();
                if (e == null) {
                    Toast.makeText(this,
                            "Anúncio republicado com sucesso!",
                            Toast.LENGTH_LONG).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    new AlertDialog.Builder(this)
                            .setMessage("Falha ao republicar anúncio.")
                            .setPositiveButton("OK", null)
                            .show();
                }
            });
        });
    }

    // ─── Buscar Anúncio ───────────────────────────────
    private void buscarAnuncio(String idAnuncio) {
        if (idAnuncio == null || idAnuncio.isEmpty()) return;

        ParseQuery<ParseObject> query = ParseQuery.getQuery("anuncio");
        // ❌ Removemos o include("usuario") — campo é String, não ponteiro
        query.getInBackground(idAnuncio, (anuncio, e) -> {
            if (e == null && anuncio != null) {
                txtNumVisualizacao.setText(String.valueOf(anuncio.getInt("visualizacao")));
                txtNumWhatsapp.setText(String.valueOf(anuncio.getInt("contatosWhatsapp")));

                // ✅ Lê como String (ObjectId salvo direto)
                String idUser = anuncio.getString("usuario");
                if (idUser != null && !idUser.isEmpty()) {
                    buscarAnunciante(idUser);
                    buscarEndereco(idUser);
                }
            }
        });
    }

    // ─── Anunciante ───────────────────────────────────
    private void buscarAnunciante(String idUser) {
        ParseQuery<ParseUser> query = ParseUser.getQuery();
        query.getInBackground(idUser, (user, e) -> {
            if (e == null && user != null) {
                String nome = user.getString("nome");
                txtVendedor.setText(nome != null && !nome.isEmpty()
                        ? nome
                        : user.getUsername());
            }
        });
    }

    // ─── Endereço ─────────────────────────────────────
    private void buscarEndereco(String idUser) {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("Endereco");

        // ✅ Campo "usuario" também foi salvo como String no Endereco
        query.whereEqualTo("usuario", idUser);

        query.getFirstInBackground((end, e) -> {
            if (e == null && end != null) {
                txtRua.setText(end.getString("rua") != null ? end.getString("rua") : "");
                txtBairro.setText(end.getString("bairro") != null ? end.getString("bairro") : "");

                String tel1 = end.getString("telefone");
                String tel2 = end.getString("telefone2");
                StringBuilder sb = new StringBuilder();
                if (tel1 != null && !tel1.isEmpty()) sb.append(tel1);
                if (tel2 != null && !tel2.isEmpty()) {
                    if (sb.length() > 0) sb.append("\n");
                    sb.append(tel2);
                }
                txtTelefone.setText(sb.toString());
            }
        });
    }


    // ─── Imagens ──────────────────────────────────────
    private void carregarImagens(String idProduto) {
        ParseQuery<ParseObject> query =
                ParseQuery.getQuery("ImagemProduto");
        query.whereEqualTo("produto", idProduto);
        query.getFirstInBackground((object, e) -> {
            if (e == null && object != null) {
                AdapterCircleIndicator vpAdapter =
                        new AdapterCircleIndicator(getSupportFragmentManager());

                adicionarFragmentoImagem(
                        vpAdapter, object, "img1", new FragmentImagem1());
                adicionarFragmentoImagem(
                        vpAdapter, object, "img2", new FragmentImagem2());
                adicionarFragmentoImagem(
                        vpAdapter, object, "img3", new FragmentImagem3());

                if (vpAdapter.getCount() > 0) {
                    viewPager.setAdapter(vpAdapter);
                }
            }
        });
    }

    private void adicionarFragmentoImagem(
            AdapterCircleIndicator adapter,
            ParseObject object,
            String campo,
            androidx.fragment.app.Fragment frag) {

        ParseFile file = object.getParseFile(campo);
        if (file != null) {
            String url = file.getUrl();
            // Guarda urls para edição
            if ("img1".equals(campo)) url1 = url;
            else if ("img2".equals(campo)) url2 = url;
            else url3 = url;

            Bundle bundle = new Bundle();
            bundle.putString(campo, url);
            frag.setArguments(bundle);
            adapter.addFragment(frag);
        }
    }

    // ─── Menu ─────────────────────────────────────────
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_meu_anuncio_detalhe, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_add_foto) {
            if (!objectIdProduto.isEmpty()) {
                Intent intent = new Intent(
                        this, ImagemProdutoActivity.class);
                intent.putExtra("idproduto", objectIdProduto);
                intent.putExtra("img1", url1);
                intent.putExtra("img2", url2);
                intent.putExtra("img3", url3);
                startActivity(intent);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 9 &&
                grantResults.length > 0 &&
                grantResults[0] != PackageManager.PERMISSION_GRANTED) {
            new AlertDialog.Builder(this)
                    .setMessage("Você precisa permitir o acesso à chamada telefônica")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }
}