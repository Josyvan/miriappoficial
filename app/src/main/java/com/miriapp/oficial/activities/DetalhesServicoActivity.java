package com.miriapp.oficial.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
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
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class DetalhesServicoActivity extends AppCompatActivity {

    private ViewPager             viewPager;
    private Toolbar               toolbar;
    private ScrollView            scrollView;
    private ProgressBar           progressBar;

    private TextView txtTitulo, txtDescricao, txtPreco;
    private TextView txtCategoria, txtModalidade, txtTempoEstimado, txtDisponibilidade;
    private TextView txtData, txtHora;
    private TextView txtPrestador, txtRua, txtBairro;
    private TextView txtTelefone1, txtTelefone2;
    private TextView txtDenunciar;
    private EditText edtDenunciar;

    private FloatingActionButton btnLigar, btnWhatsapp;

    private String objectIdServico = "";
    private String objectIdAnuncio = "";
    private String objectIdUser    = "";
    private String telefone        = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes_servico);

        inicializarViews();
        configurarToolbar();
        configurarViewPager();
        mostrarCarregamento();
        carregarDadosIntent();
    }

    private void inicializarViews() {
        toolbar            = findViewById(R.id.toolbarDetalhesServico);
        scrollView         = findViewById(R.id.scrollDetalheServico);
        progressBar        = findViewById(R.id.progress_servico);
        viewPager          = findViewById(R.id.viewPagerServico);
        txtTitulo          = findViewById(R.id.txtTituloServico);
        txtDescricao       = findViewById(R.id.txtDescricaoServico);
        txtPreco           = findViewById(R.id.txtPrecoServico);
        txtCategoria       = findViewById(R.id.txtCategoriaServico);
        txtModalidade      = findViewById(R.id.txtModalidadeServico);
        txtTempoEstimado   = findViewById(R.id.txtTempoEstimadoServico);
        txtDisponibilidade = findViewById(R.id.txtDisponibilidadeServico);
        txtData            = findViewById(R.id.txtDataServico);
        txtHora            = findViewById(R.id.txtHoraServico);
        txtPrestador       = findViewById(R.id.txtPrestadorServico);
        txtRua             = findViewById(R.id.txtRuaServico);
        txtBairro          = findViewById(R.id.txtBairroServico);
        txtTelefone1       = findViewById(R.id.txtTelefone1Servico);
        txtTelefone2       = findViewById(R.id.txtTelefone2Servico);
        txtDenunciar       = findViewById(R.id.txtBtnDenunciarServico);
        btnLigar           = findViewById(R.id.btnLigarServico);
        btnWhatsapp        = findViewById(R.id.btnWhatsappServico);

        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setHorizontalScrollBarEnabled(false);
    }

    private void configurarToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Detalhes do Serviço");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void configurarViewPager() {
        final ViewPager.LayoutParams lp = new ViewPager.LayoutParams();
        lp.width   = LayoutParams.MATCH_PARENT;
        lp.height  = LayoutParams.WRAP_CONTENT;
        lp.gravity = Gravity.BOTTOM;

        final ViewPagerIndicator indicator = new ViewPagerIndicator(this);
        indicator.setSelectedDotColor(getResources().getColor(R.color.primaryDarkColor));
        indicator.setUnselectedDotColor(getResources().getColor(R.color.red));
        viewPager.addView(indicator, lp);
    }

    // ──────────────────────────────────────────────────
    // INTENT — preenche UI imediatamente, zero requisição
    // ──────────────────────────────────────────────────
    private void carregarDadosIntent() {
        Bundle extras = getIntent().getExtras();
        if (extras == null) { finish(); return; }

        objectIdServico = extras.getString("idServico", "");

        // ✅ Tudo que veio do Intent é preenchido sem nenhuma requisição
        txtTitulo.setText(extras.getString("titulo", ""));
        txtDescricao.setText(extras.getString("descricao", ""));
        txtPreco.setText(extras.getString("preco", ""));
        txtCategoria.setText(extras.getString("categoria", ""));

        String modalidade = extras.getString("modalidade", "");
        String tempo      = extras.getString("tempoEstimado", "");
        String disponib   = extras.getString("disponibilidade", "");

        txtModalidade.setText(!modalidade.isEmpty() ? "📍 " + modalidade : "");
        txtTempoEstimado.setText(!tempo.isEmpty() ? "⏱️ " + tempo : "");
        txtDisponibilidade.setText(!disponib.isEmpty() ? "🕐 " + disponib : "");

        // ✅ Se o anuncioId veio no Intent, aproveita — evita a req do produto só pra isso
        String idAnuncioExtras = extras.getString("idAnuncio", "");
        if (!idAnuncioExtras.isEmpty()) {
            objectIdAnuncio = idAnuncioExtras;
        }

        configurarBotoes();

        // ─── 3 requisições ao total, rodando em paralelo ─────────────
        // REQ 1 — produto (data/hora + ponteiro anuncio se não veio no intent)
        buscarServico(objectIdServico);

        // REQ 2 — ImagemProduto (imagens)
        carregarImagensServico(objectIdServico);

        // REQ 3 — anuncio → dentro dele dispara as sub-buscas encadeadas:
        //          3a. ParseUser (nome prestador)
        //          3b. Endereco  (rua, bairro, telefones)
        //         As duas são disparadas em paralelo após obter objectIdUser
        if (!objectIdAnuncio.isEmpty()) {
            // Já temos o id — vai direto, sem passar pelo produto
            buscarAnuncio(objectIdAnuncio);
        }
        // Se não veio, buscarServico() vai chamar buscarAnuncio() após obter o ponteiro
    }

    // ──────────────────────────────────────────────────
    // REQ 1 — produto  (só pra data/hora e, se necessário, idAnuncio)
    // ──────────────────────────────────────────────────
    private void buscarServico(String idServico) {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("produto");

        // ✅ Se já temos o idAnuncio do Intent, NÃO incluímos o ponteiro — economiza tráfego
        if (objectIdAnuncio.isEmpty()) {
            query.include("anuncio");
        }

        // ✅ Só seleciona os campos que realmente precisamos
        query.selectKeys(java.util.Arrays.asList("createdAt", "anuncio"));

        query.getInBackground(idServico, (servico, e) -> {
            if (e != null || servico == null) {
                esconderCarregamento();
                return;
            }

            // Data e hora de publicação
            SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy", new Locale("pt", "BR"));
            SimpleDateFormat dtHora = new SimpleDateFormat("HH:mm",       new Locale("pt", "BR"));
            if (servico.getCreatedAt() != null) {
                txtData.setText(dtData.format(servico.getCreatedAt()));
                txtHora.setText(dtHora.format(servico.getCreatedAt()));
            }

            // Só dispara buscarAnuncio se ainda não foi disparado pelo Intent
            if (objectIdAnuncio.isEmpty()) {
                ParseObject anuncioPtr = servico.getParseObject("anuncio");
                if (anuncioPtr != null) {
                    objectIdAnuncio = anuncioPtr.getObjectId();
                    buscarAnuncio(objectIdAnuncio);
                } else {
                    esconderCarregamento();
                }
            }
            // Se já veio do Intent, buscarAnuncio já foi chamado em paralelo — não chama de novo
        });
    }

    // ──────────────────────────────────────────────────
    // REQ 2 — ImagemProduto
    // ──────────────────────────────────────────────────
    private void carregarImagensServico(String idProduto) {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("ImagemProduto");
        query.whereEqualTo("produto", idProduto);
        query.selectKeys(java.util.Arrays.asList("img1", "img2", "img3")); // ✅ só os campos de imagem
        query.setLimit(1); // ✅ sempre 1 registro por produto

        query.findInBackground((objects, e) -> {
            if (e != null || objects.isEmpty()) {
                viewPager.setVisibility(View.GONE);
                return;
            }

            AdapterCircleIndicator adapter =
                    new AdapterCircleIndicator(getSupportFragmentManager());

            ParseObject imagens = objects.get(0);

            String[][] campos = {
                    {"img1"}, {"img2"}, {"img3"}
            };

            for (int i = 0; i < campos.length; i++) {
                ParseFile file = imagens.getParseFile(campos[i][0]);
                if (file != null && file.getUrl() != null) {
                    Bundle b = new Bundle();
                    b.putString(campos[i][0], file.getUrl());
                    androidx.fragment.app.Fragment frag;
                    switch (i) {
                        case 0: frag = new FragmentImagem1(); break;
                        case 1: frag = new FragmentImagem2(); break;
                        default: frag = new FragmentImagem3(); break;
                    }
                    frag.setArguments(b);
                    adapter.addFragment(frag);
                }
            }

            if (adapter.getCount() > 0) {
                viewPager.setAdapter(adapter);
                viewPager.setVisibility(View.VISIBLE);
            } else {
                viewPager.setVisibility(View.GONE);
            }
        });
    }

    // ──────────────────────────────────────────────────
    // REQ 3 — anuncio  (qualquer usuário, logado ou não)
    // ──────────────────────────────────────────────────
    private void buscarAnuncio(String idAnuncio) {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("anuncio");
        query.selectKeys(java.util.Arrays.asList("usuario", "visualizacao")); // ✅ só o necessário

        query.getInBackground(idAnuncio, (anuncio, e) -> {
            if (e != null || anuncio == null) {
                esconderCarregamento();
                return;
            }

            objectIdUser = anuncio.getString("usuario"); // ✅ String, não ponteiro

            // ✅ Incrementa visualização apenas se for outro usuário (logado ou não logado não conta)
            ParseUser current = ParseUser.getCurrentUser();
            String currentUserId = (current != null) ? current.getObjectId() : "";

            if (objectIdUser != null && !objectIdUser.isEmpty()
                    && !objectIdUser.equals(currentUserId)) {
                anuncio.increment("visualizacao");
                anuncio.saveEventually(); // ✅ saveEventually = não bloqueia, não é req imediata
            }

            if (objectIdUser != null && !objectIdUser.isEmpty()) {
                // ✅ REQ 3a e 3b em PARALELO — não espera uma pra chamar a outra
                buscarPrestador(objectIdUser);
                buscarEndereco(objectIdUser);
            } else {
                esconderCarregamento();
            }
        });
    }

    // ──────────────────────────────────────────────────
    // REQ 3a — ParseUser (nome prestador)
    // ──────────────────────────────────────────────────
    private void buscarPrestador(String idUser) {
        ParseQuery<ParseUser> query = ParseUser.getQuery();
        query.selectKeys(java.util.Arrays.asList("nome")); // ✅ só o campo nome
        query.getInBackground(idUser, (user, e) -> {
            if (e == null && user != null) {
                txtPrestador.setText(user.getString("nome"));
            }
            // ⚠️ esconderCarregamento() é responsabilidade do buscarEndereco()
        });
    }

    // ──────────────────────────────────────────────────
    // REQ 3b — Endereco (rua, bairro, telefones)
    // ──────────────────────────────────────────────────
    private void buscarEndereco(String idUser) {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("Endereco");
        query.whereEqualTo("usuario", idUser); // ✅ String
        query.selectKeys(java.util.Arrays.asList("rua", "bairro", "telefone", "telefone2")); // ✅ só os campos necessários
        query.setLimit(1);

        query.findInBackground((objects, e) -> {
            if (e == null && !objects.isEmpty()) {
                ParseObject end = objects.get(0);
                String rua    = end.getString("rua");
                String bairro = end.getString("bairro");
                String tel1   = end.getString("telefone");
                String tel2   = end.getString("telefone2");

                txtRua.setText(rua    != null ? rua    : "");
                txtBairro.setText(bairro != null ? bairro : "");
                txtTelefone1.setText(tel1 != null ? tel1 : "");
                txtTelefone2.setText(tel2 != null ? tel2 : "");
                telefone = tel1 != null ? tel1 : "";
            }
            esconderCarregamento(); // ✅ esconde só quando o último dado chegou
        });
    }

    // ──────────────────────────────────────────────────
    // Botões
    // ──────────────────────────────────────────────────
    private void configurarBotoes() {
        txtDenunciar.setOnClickListener(v -> {
            // ✅ Marketplace: qualquer usuário pode ver, mas denúncia exige login
            if (ParseUser.getCurrentUser() != null) {
                denunciar();
            } else {
                Toast.makeText(this,
                        "Você precisa efetuar login para denunciar",
                        Toast.LENGTH_SHORT).show();
            }
        });

        btnLigar.setOnClickListener(v -> {
            if (telefone.isEmpty()) {
                Toast.makeText(this, "Telefone não disponível", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(Intent.ACTION_DIAL,
                    Uri.parse("tel:" + telefone)));
        });

        btnWhatsapp.setOnClickListener(v -> {
            if (telefone.isEmpty()) {
                Toast.makeText(this, "Telefone não disponível", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!objectIdAnuncio.isEmpty()) {
                ParseObject anuncio = ParseObject.createWithoutData("anuncio", objectIdAnuncio);
                anuncio.increment("contatosWhatsapp");
                anuncio.saveEventually(); // ✅ não é req imediata
            }

            String numero = telefone
                    .replace("(", "").replace(")", "")
                    .replace("-", "").replace(" ", "");

            String mensagem =
                    "Olá " + txtPrestador.getText().toString() + "! 👋\n\n" +
                            "Vi seu serviço no MiriApp:\n\n" +
                            "🛠️ " + txtTitulo.getText().toString() + "\n" +
                            "📂 " + txtCategoria.getText().toString() + "\n" +
                            "📍 " + txtModalidade.getText().toString() + "\n" +
                            "💰 " + txtPreco.getText().toString() + "\n\n" +
                            "Você está disponível para atender?";

            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://wa.me/55" + numero + "?text=" + Uri.encode(mensagem))));
        });
    }

    // ──────────────────────────────────────────────────
    // Denúncia — exige login
    // ──────────────────────────────────────────────────
    private void denunciar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View v = getLayoutInflater().inflate(R.layout.dialogo_denunciar, null);
        edtDenunciar = v.findViewById(R.id.txtDenunciar);
        builder.setView(v);
        builder.setPositiveButton("Enviar denúncia", (dialog, which) -> {
            String texto = edtDenunciar.getText().toString().trim();
            if (texto.length() < 6) {
                edtDenunciar.setError("Campo com menos de 6 caracteres!");
            } else {
                ParseObject denuncia = new ParseObject("denuncia");
                denuncia.put("usuario", ParseUser.getCurrentUser().getObjectId());
                denuncia.put("anuncio", objectIdAnuncio);
                denuncia.put("denuncia", texto);
                denuncia.saveInBackground(ex ->
                        Toast.makeText(this,
                                ex == null ? "Denúncia foi para análise"
                                        : "Falha ao enviar, tente novamente!",
                                Toast.LENGTH_SHORT).show()
                );
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.create().show();
    }

    // ──────────────────────────────────────────────────
    // Loading
    // ──────────────────────────────────────────────────
    public void mostrarCarregamento() {
        progressBar.setVisibility(View.VISIBLE);
        scrollView.setVisibility(View.INVISIBLE);
    }

    public void esconderCarregamento() {
        progressBar.setVisibility(View.GONE);
        scrollView.setVisibility(View.VISIBLE);
    }
}
