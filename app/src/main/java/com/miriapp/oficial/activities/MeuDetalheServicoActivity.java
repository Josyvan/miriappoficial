package com.miriapp.oficial.activities;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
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
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MeuDetalheServicoActivity extends AppCompatActivity {

    private static final String TAG     = "MeuDetalheServico";
    private static final String TAG_IMG = "MeuDetalheServico_IMG";

    // ─── Views ───────────────────────────────────────
    private ViewPager  viewPager;
    private TextView   txtTitulo, txtDescricao, txtPreco;
    private TextView   txtPrestador, txtBairro, txtRua, txtTelefone;
    private TextView   txtDataCriacao, txtDataExpiracao;
    private TextView   txtNumVisualizacao, txtNumWhatsapp;
    private TextView   txtCategoria, txtModalidade;
    private TextView   txtStatus;
    private Button     btnExcluir, btnRepublicar;
    private ProgressDialog dialogProgress;

    // ─── Estado ──────────────────────────────────────
    private String objectIdServico = "";
    private String objectIdAnuncio = "";
    private String url1, url2, url3;

    // ─── onCreate ────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meu_detalhe_servico);

        inicializarViews();
        configurarToolbar();
        configurarViewPager();
        configurarDialog();
        carregarExtras();
    }

    // ─── inicializarViews ────────────────────────────
    private void inicializarViews() {
        txtTitulo          = findViewById(R.id.txtTituloMeuServico);
        txtDescricao       = findViewById(R.id.txtDescricaoMeuServico);
        txtPreco           = findViewById(R.id.txtPrecoMeuServico);
        txtPrestador       = findViewById(R.id.txtPrestadorMeuServico);
        txtRua             = findViewById(R.id.txtRuaMeuServico);
        txtBairro          = findViewById(R.id.txtBairroMeuServico);
        txtTelefone        = findViewById(R.id.txtTelefoneMeuServico);
        txtDataCriacao     = findViewById(R.id.txtDataCriacaoMeuServico);
        txtDataExpiracao   = findViewById(R.id.txtDataExpiracaoMeuServico);
        txtNumVisualizacao = findViewById(R.id.txtVisualizacaoMeuServico);
        txtNumWhatsapp     = findViewById(R.id.txtWhatsappMeuServico);
        txtCategoria       = findViewById(R.id.txtCategoriaMeuServico);
        txtModalidade      = findViewById(R.id.txtModalidadeMeuServico);
        txtStatus          = findViewById(R.id.txtStatusMeuServico);
        btnExcluir         = findViewById(R.id.btnExcluirMeuServico);
        btnRepublicar      = findViewById(R.id.btnRepublicarMeuServico);
        viewPager          = findViewById(R.id.pagerMeuServico);
    }

    // ─── Toolbar ─────────────────────────────────────
    private void configurarToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbarMeuDetalheServico);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Meu Serviço");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    // ─── ViewPager ───────────────────────────────────
    private void configurarViewPager() {
        ViewPager.LayoutParams lp = new ViewPager.LayoutParams();
        lp.width   = ViewGroup.LayoutParams.MATCH_PARENT;
        lp.height  = ViewGroup.LayoutParams.WRAP_CONTENT;
        lp.gravity = Gravity.BOTTOM;

        ViewPagerIndicator indicator = new ViewPagerIndicator(this);
        indicator.setSelectedDotColor(getResources().getColor(R.color.primaryDarkColor));
        indicator.setUnselectedDotColor(getResources().getColor(R.color.red));
        viewPager.addView(indicator, lp);
    }

    // ─── ProgressDialog ──────────────────────────────
    private void configurarDialog() {
        dialogProgress = new ProgressDialog(this);
        dialogProgress.setCancelable(false);
        dialogProgress.setTitle("Aguarde...");
    }

    // ─── Extras do Intent ────────────────────────────
    private void carregarExtras() {
        Bundle extras = getIntent().getExtras();
        if (extras == null) { finish(); return; }

        objectIdServico = extras.getString("produto",   "");
        objectIdAnuncio = extras.getString("idAnuncio", "");

        Log.d(TAG, "objectIdServico = " + objectIdServico);
        Log.d(TAG, "objectIdAnuncio = " + objectIdAnuncio);

        // ── campos que já vieram no Intent ────────────
        txtTitulo.setText(extras.getString("titulo",    ""));
        txtDescricao.setText(extras.getString("descricao", ""));
        txtPreco.setText(extras.getString("preco",      ""));

        // ── Status ────────────────────────────────────
        String status = extras.getString("status", "");
        txtStatus.setText(status);
        btnRepublicar.setVisibility(
                "expirado".equalsIgnoreCase(status) ? View.VISIBLE : View.GONE);

        // ── Datas ─────────────────────────────────────
        SimpleDateFormat dt =
                new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("pt", "BR"));

        long createdAt = extras.getLong("createdAt", 0);
        if (createdAt > 0)
            txtDataCriacao.setText(dt.format(new Date(createdAt)));

        long dataExp = extras.getLong("dataExpiracao", 0);
        txtDataExpiracao.setText(dataExp > 0 ? dt.format(new Date(dataExp)) : "-");

        // ── Ações ─────────────────────────────────────
        configurarBotaoExcluir();
        configurarBotaoRepublicar();

        // ── Dados remotos ─────────────────────────────
        buscarAnuncio(objectIdAnuncio);
        buscarDadosProduto(objectIdServico); // ✅ categoria, modalidade, tempo, disponib
        carregarImagens(objectIdServico);    // ✅ imagens da tabela ImagemProduto
    }

    // ─── Excluir ─────────────────────────────────────
    private void configurarBotaoExcluir() {
        btnExcluir.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Excluir serviço")
                        .setMessage("Tem certeza que deseja excluir este serviço?")
                        .setPositiveButton("Excluir", (d, w) -> excluirServico())
                        .setNegativeButton("Cancelar", null)
                        .show()
        );
    }

    private void excluirServico() {
        dialogProgress.show();
        ParseObject servico = ParseObject.createWithoutData("produto", objectIdServico);
        servico.put("excluido", "s");
        servico.saveInBackground(e -> {
            if (dialogProgress.isShowing()) dialogProgress.dismiss();
            if (e == null) {
                Toast.makeText(this, "Serviço excluído com sucesso!", Toast.LENGTH_SHORT).show();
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

    // ─── Republicar ──────────────────────────────────
    private void configurarBotaoRepublicar() {
        btnRepublicar.setOnClickListener(v -> {
            dialogProgress.show();
            ParseObject servico = ParseObject.createWithoutData("produto", objectIdServico);
            servico.put("status", "veiculando");
            servico.put("dataExpiracao", TimeUtils.adicionarDias(30));
            servico.saveInBackground(e -> {
                if (dialogProgress.isShowing()) dialogProgress.dismiss();
                if (e == null) {
                    Toast.makeText(this, "Serviço republicado com sucesso!", Toast.LENGTH_LONG).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    new AlertDialog.Builder(this)
                            .setMessage("Falha ao republicar serviço.")
                            .setPositiveButton("OK", null)
                            .show();
                }
            });
        });
    }

    // ─── Buscar Anúncio (visualizações / whatsapp / idUser) ──
    private void buscarAnuncio(String idAnuncio) {
        if (idAnuncio == null || idAnuncio.isEmpty()) {
            Log.e(TAG, "⚠️ idAnuncio está vazio — pulando busca");
            return;
        }

        Log.d(TAG, "🔍 Buscando anuncio id: " + idAnuncio);

        ParseQuery<ParseObject> query = ParseQuery.getQuery("anuncio");
        query.getInBackground(idAnuncio, (anuncio, e) -> {
            if (e != null) {
                Log.e(TAG, "❌ Erro ao buscar anuncio: " + e.getMessage());
                return;
            }
            if (anuncio == null) {
                Log.e(TAG, "❌ anuncio veio NULL");
                return;
            }

            Log.d(TAG, "✅ anuncio encontrado!");

            int visualizacao     = anuncio.getInt("visualizacao");
            int contatosWhatsapp = anuncio.getInt("contatosWhatsapp");
            String idUser        = anuncio.getString("usuario");

            Log.d(TAG, "idUser = " + idUser);

            runOnUiThread(() -> {
                txtNumVisualizacao.setText(String.valueOf(visualizacao));
                txtNumWhatsapp.setText(String.valueOf(contatosWhatsapp));
            });

            if (idUser != null && !idUser.isEmpty()) {
                buscarPrestador(idUser);
                buscarEndereco(idUser);
            }
        });
    }

    // ─── Buscar dados do produto (categoria, modalidade, etc.) ──
    private void buscarDadosProduto(String idServico) {
        if (idServico == null || idServico.isEmpty()) {
            Log.e(TAG, "⚠️ idServico vazio — pulando buscarDadosProduto");
            return;
        }

        Log.d(TAG, "🔍 Buscando dados do produto: " + idServico);

        ParseQuery<ParseObject> query = ParseQuery.getQuery("produto");
        query.getInBackground(idServico, (produto, e) -> {
            if (e != null) {
                Log.e(TAG, "❌ Erro ao buscar produto: " + e.getMessage());
                return;
            }
            if (produto == null) {
                Log.e(TAG, "❌ produto veio NULL");
                return;
            }

            String categoria  = produto.getString("categoria");
            String modalidade = produto.getString("modalidade");
            String tempo      = produto.getString("tempoEstimado");
            String disponib   = produto.getString("disponibilidade");

            Log.d(TAG, "categoria     = " + categoria);
            Log.d(TAG, "modalidade    = " + modalidade);
            Log.d(TAG, "tempoEstimado = " + tempo);
            Log.d(TAG, "disponib      = " + disponib);

            runOnUiThread(() -> {
                txtCategoria.setText(
                        categoria != null && !categoria.isEmpty()
                                ? categoria : "Não informado");
                txtModalidade.setText(
                        modalidade != null && !modalidade.isEmpty()
                                ? modalidade : "Não informado");
            });
        });
    }

    // ─── Prestador ───────────────────────────────────
    private void buscarPrestador(String idUser) {
        Log.d(TAG, "🔍 Buscando prestador id: " + idUser);
        ParseUser.getQuery().getInBackground(idUser, (user, e) -> {
            if (e != null) {
                Log.e(TAG, "❌ Erro ao buscar prestador: " + e.getMessage());
                return;
            }
            if (user == null) return;

            String nome   = user.getString("nome");
            String exibir = (nome != null && !nome.isEmpty()) ? nome : user.getUsername();
            Log.d(TAG, "✅ Prestador: " + exibir);

            runOnUiThread(() -> txtPrestador.setText(exibir));
        });
    }

    // ─── Endereço ────────────────────────────────────
    private void buscarEndereco(String idUser) {
        Log.d(TAG, "🔍 Buscando endereço do user: " + idUser);
        ParseQuery<ParseObject> query = ParseQuery.getQuery("Endereco");
        query.whereEqualTo("usuario", idUser);
        query.getFirstInBackground((end, e) -> {
            if (e != null) {
                Log.e(TAG, "❌ Erro ao buscar endereço: " + e.getMessage());
                return;
            }
            if (end == null) return;

            String rua    = end.getString("rua")    != null ? end.getString("rua")    : "";
            String bairro = end.getString("bairro") != null ? end.getString("bairro") : "";
            String tel1   = end.getString("telefone");
            String tel2   = end.getString("telefone2");

            StringBuilder sb = new StringBuilder();
            if (tel1 != null && !tel1.isEmpty()) sb.append(tel1);
            if (tel2 != null && !tel2.isEmpty()) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(tel2);
            }

            String telefones = sb.toString();

            runOnUiThread(() -> {
                txtRua.setText(rua);
                txtBairro.setText(bairro);
                txtTelefone.setText(telefones);
            });
        });
    }

    // ─── Carregar Imagens ────────────────────────────
    // ✅ A chave usada em ImagemProdutoActivity é:
    //    parseObject.put("produto", extras.getString("idproduto")); ← String simples!
    private void carregarImagens(String idServico) {
        if (idServico == null || idServico.isEmpty()) {
            Log.e(TAG_IMG, "⚠️ idServico vazio");
            carregarImagensViaIntent();
            return;
        }

        Log.d(TAG_IMG, "🔍 Buscando ImagemProduto para produto: " + idServico);

        // ✅ Mesma chave usada ao salvar: "produto" = String (não pointer!)
        ParseQuery<ParseObject> query = ParseQuery.getQuery("ImagemProduto");
        query.whereEqualTo("produto", idServico);
        query.findInBackground((objects, e) -> {
            if (e != null) {
                Log.e(TAG_IMG, "❌ Erro na query ImagemProduto: " + e.getMessage());
                carregarImagensViaIntent();
                return;
            }

            if (objects == null || objects.isEmpty()) {
                Log.w(TAG_IMG, "⚠️ Nenhum registro em ImagemProduto");
                carregarImagensViaIntent();
                return;
            }

            // ✅ Pega o registro mais recente
            ParseObject object = objects.get(0);
            Log.d(TAG_IMG, "✅ ImagemProduto encontrado: " + object.getObjectId());
            montarViewPager(object);
        });
    }

    // ─── Monta ViewPager com as imagens ──────────────
    private void montarViewPager(ParseObject object) {
        ParseFile f1 = object.getParseFile("img1");
        ParseFile f2 = object.getParseFile("img2");
        ParseFile f3 = object.getParseFile("img3");

        Log.d(TAG_IMG, "img1 = " + (f1 != null ? f1.getUrl() : "NULL"));
        Log.d(TAG_IMG, "img2 = " + (f2 != null ? f2.getUrl() : "NULL"));
        Log.d(TAG_IMG, "img3 = " + (f3 != null ? f3.getUrl() : "NULL"));

        final ParseFile fi1 = f1, fi2 = f2, fi3 = f3;

        runOnUiThread(() -> {
            AdapterCircleIndicator vpAdapter =
                    new AdapterCircleIndicator(getSupportFragmentManager());

            if (fi1 != null) adicionarImagem(vpAdapter, fi1.getUrl(), "img1", new FragmentImagem1());
            if (fi2 != null) adicionarImagem(vpAdapter, fi2.getUrl(), "img2", new FragmentImagem2());
            if (fi3 != null) adicionarImagem(vpAdapter, fi3.getUrl(), "img3", new FragmentImagem3());

            if (vpAdapter.getCount() > 0) {
                viewPager.setAdapter(vpAdapter);
                Log.d(TAG_IMG, "✅ ViewPager OK com " + vpAdapter.getCount() + " imagens");
            } else {
                Log.w(TAG_IMG, "⚠️ Sem imagens válidas — usando fallback Intent");
                carregarImagensViaIntent();
            }
        });
    }

    // ─── Fallback via Intent ─────────────────────────
    private void carregarImagensViaIntent() {
        Bundle extras = getIntent().getExtras();
        if (extras == null) {
            Log.e(TAG_IMG, "❌ Extras NULL — sem imagens");
            return;
        }

        String img1 = extras.getString("img1", "");
        String img2 = extras.getString("img2", "");
        String img3 = extras.getString("img3", "");

        Log.d(TAG_IMG, "📦 Fallback img1=" + img1);
        Log.d(TAG_IMG, "📦 Fallback img2=" + img2);
        Log.d(TAG_IMG, "📦 Fallback img3=" + img3);

        AdapterCircleIndicator vpAdapter =
                new AdapterCircleIndicator(getSupportFragmentManager());

        if (!img1.isEmpty()) adicionarImagem(vpAdapter, img1, "img1", new FragmentImagem1());
        if (!img2.isEmpty()) adicionarImagem(vpAdapter, img2, "img2", new FragmentImagem2());
        if (!img3.isEmpty()) adicionarImagem(vpAdapter, img3, "img3", new FragmentImagem3());

        if (vpAdapter.getCount() > 0) {
            viewPager.setAdapter(vpAdapter);
            Log.d(TAG_IMG, "✅ Fallback OK: " + vpAdapter.getCount() + " imagens");
        } else {
            Log.e(TAG_IMG, "❌ Nenhuma imagem disponível");
        }
    }

    // ─── Helper: adicionar imagem no adapter ─────────
    private void adicionarImagem(AdapterCircleIndicator adapter,
                                 String url,
                                 String campo,
                                 androidx.fragment.app.Fragment frag) {
        if (url == null || url.isEmpty()) return;

        if ("img1".equals(campo))      url1 = url;
        else if ("img2".equals(campo)) url2 = url;
        else                           url3 = url;

        Bundle b = new Bundle();
        b.putString(campo, url);
        frag.setArguments(b);
        adapter.addFragment(frag);
    }
}
