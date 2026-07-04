package com.miriapp.oficial.activities;

import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.miriapp.oficial.R;
import com.miriapp.oficial.adapter.ProdutoRecycleAdapterHolder;
import com.miriapp.oficial.util.PaginationAdapterCallback;
import com.miriapp.oficial.util.PaginationScrollListener;
import com.parse.ParseObject;
import com.parse.ParseQuery;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeoutException;

public class CategoriaActivity extends AppCompatActivity implements PaginationAdapterCallback {

    private RecyclerView rv;
    private ProdutoRecycleAdapterHolder adapter;
    private LinearLayoutManager linearLayoutManager;
    private ProgressBar progressBar;
    private RelativeLayout relativeLayoutEstarVazio;
    private LinearLayoutCompat errorLayout;
    private Button btnRetry;
    private TextView txtError;

    private static final int LIMITE = 10;
    private static final Long TOTAL_PAGES = 1000L;

    private boolean isLoading = false;
    private boolean isLastPage = false;
    private int currentPage = 1;

    private String categoriaSelecionada;      // ← valor original (com emoji) usado no título
    private String categoriaParaBusca;        // ← valor limpo (sem emoji) usado na query
    private Date ultimaData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categoria);

        // ── Toolbar ──────────────────────────────────────────────────────────
        Toolbar toolbar = findViewById(R.id.toolbar_categoria);
        setSupportActionBar(toolbar);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        toolbar.setNavigationOnClickListener(v -> finish());

        // ── Recebe a categoria enviada pelo CategoriaAdapter ─────────────────
        categoriaSelecionada = getIntent().getStringExtra("categoria");
        if (categoriaSelecionada == null) categoriaSelecionada = "";

        // ✅ Remove emojis e espaços extras para usar na query
        categoriaParaBusca = limparCategoria(categoriaSelecionada);

        // Título da toolbar mantém o emoji (visual)
        getSupportActionBar().setTitle(categoriaSelecionada);

        // ── Views ─────────────────────────────────────────────────────────────
        rv                       = findViewById(R.id.rv);
        progressBar              = findViewById(R.id.main_progress);
        relativeLayoutEstarVazio = findViewById(R.id.rl_sem_anuncio);
        errorLayout              = findViewById(R.id.error_layout);
        btnRetry                 = findViewById(R.id.error_btn_retry);
        txtError                 = findViewById(R.id.error_txt_cause);

        relativeLayoutEstarVazio.setVisibility(View.GONE);
        rv.setHasFixedSize(true);

        // ── RecyclerView ──────────────────────────────────────────────────────
        linearLayoutManager = new LinearLayoutManager(this, RecyclerView.VERTICAL, false);
        rv.setLayoutManager(linearLayoutManager);
        rv.setItemAnimator(new DefaultItemAnimator());

        adapter = new ProdutoRecycleAdapterHolder(this);
        rv.setAdapter(adapter);

        // ── Paginação por scroll ──────────────────────────────────────────────
        rv.addOnScrollListener(new PaginationScrollListener(linearLayoutManager) {
            @Override
            protected void loadMoreItems() {
                if (isLoading || isLastPage) {
                    return;
                }
                isLoading = true;
                currentPage += 1;
                loadNextPage();
            }

            @Override
            public Long getTotalPageCount() { return TOTAL_PAGES; }

            @Override
            public boolean isLastPage() { return isLastPage; }

            @Override
            public boolean isLoading() { return isLoading; }
        });

        loadFirstPage();

        btnRetry.setOnClickListener(v -> {
            adapter.clear();
            currentPage = 1;
            isLastPage  = false;
            isLoading   = false;
            ultimaData  = null;
            loadFirstPage();
        });
    }

    // ✅ Remove emojis e caracteres especiais, mantendo apenas letras, números e espaços
    private String limparCategoria(String categoriaComEmoji) {
        if (categoriaComEmoji == null) return "";
        // Remove tudo que não for letra (qualquer idioma), número ou espaço
        return categoriaComEmoji.replaceAll("[^\\p{L}\\p{N}\\s]", "").trim();
    }

    // ✅ Query base reutilizada em primeira e próxima página
    private ParseQuery<ParseObject> montarQueryBase() {
        // 🐛 CORREÇÃO: filtrar por "createdAt >= 30 dias atrás" escondia
        // anúncios republicados (createdAt original antigo, mas ainda
        // válidos pela dataExpiracao nova). Filtramos pela validade real,
        // com fallback pros poucos registros antigos sem esse campo.
        Date agora = Calendar.getInstance().getTime();
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, -30);

        // 🐛 CORREÇÃO ADICIONAL: o campo de categoria passou de "categoria"
        // (minúsculo) pra "Categoria" (maiúsculo). Anúncios antigos só têm o
        // minúsculo, anúncios novos só têm o maiúsculo. Combinamos as 4
        // possibilidades (maiúsculo/minúsculo × com/sem dataExpiracao) num
        // único OR pra funcionar com os dois.
        ParseQuery<ParseObject> q1 = ParseQuery.getQuery("produto"); // Categoria (novo) + válido por data
        q1.whereEqualTo("Categoria", categoriaParaBusca);
        q1.whereGreaterThanOrEqualTo("dataExpiracao", agora);

        ParseQuery<ParseObject> q2 = ParseQuery.getQuery("produto"); // categoria (antigo) + válido por data
        q2.whereEqualTo("categoria", categoriaParaBusca);
        q2.whereGreaterThanOrEqualTo("dataExpiracao", agora);

        ParseQuery<ParseObject> q3 = ParseQuery.getQuery("produto"); // Categoria (novo) + sem dataExpiracao (fallback por idade)
        q3.whereEqualTo("Categoria", categoriaParaBusca);
        q3.whereDoesNotExist("dataExpiracao");
        q3.whereGreaterThanOrEqualTo("createdAt", c.getTime());

        ParseQuery<ParseObject> q4 = ParseQuery.getQuery("produto"); // categoria (antigo) + sem dataExpiracao
        q4.whereEqualTo("categoria", categoriaParaBusca);
        q4.whereDoesNotExist("dataExpiracao");
        q4.whereGreaterThanOrEqualTo("createdAt", c.getTime());

        ParseQuery<ParseObject> query = ParseQuery.or(Arrays.asList(q1, q2, q3, q4));
        query.addDescendingOrder("createdAt");
        query.whereEqualTo("status", "veiculando");
        query.whereNotEqualTo("excluido", "s");
        query.include("anuncio");
        query.setLimit(LIMITE);
        return query;
    }

    // ✅ Primeira página
    private void loadFirstPage() {
        hideErrorView();

        montarQueryBase().findInBackground((lista, e) -> {
            progressBar.setVisibility(View.GONE);

            if (e == null) {
                if (lista.isEmpty()) {
                    relativeLayoutEstarVazio.setVisibility(View.VISIBLE);
                    return;
                }

                adapter.clear();
                adapter.addAll(lista);

                ultimaData = lista.get(lista.size() - 1).getCreatedAt();

                if (lista.size() < LIMITE) {
                    isLastPage = true;
                } else {
                    adapter.addLoadingFooter();
                }

            } else {
                showErrorView(e);
            }
        });
    }

    // ✅ Próxima página usando cursor de data — sem setSkip()
    private void loadNextPage() {
        if (ultimaData == null) {
            isLoading = false;
            return;
        }

        ParseQuery<ParseObject> query = montarQueryBase();
        query.whereLessThan("createdAt", ultimaData);

        query.findInBackground((lista, e) -> {
            adapter.removeLoadingFooter();
            isLoading = false;

            if (e == null) {
                if (!lista.isEmpty()) {
                    ultimaData = lista.get(lista.size() - 1).getCreatedAt();
                    adapter.addAll(lista);
                }

                if (lista.size() < LIMITE) {
                    isLastPage = true;
                } else {
                    adapter.addLoadingFooter();
                }

            } else {
                adapter.showRetry(true, fetchErrorMessage(e));
            }
        });
    }

    @Override
    public void retryPageLoad() {
        loadNextPage();
    }

    // ── Utilitários ───────────────────────────────────────────────────────────

    private void showErrorView(Throwable throwable) {
        if (errorLayout.getVisibility() == View.GONE) {
            errorLayout.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);
            txtError.setText(fetchErrorMessage(throwable));
        }
    }

    private void hideErrorView() {
        if (errorLayout.getVisibility() == View.VISIBLE) {
            errorLayout.setVisibility(View.GONE);
            progressBar.setVisibility(View.VISIBLE);
        }
    }

    private String fetchErrorMessage(Throwable throwable) {
        if (!isNetworkConnected())
            return getResources().getString(R.string.error_msg_no_internet);
        if (throwable instanceof TimeoutException)
            return getResources().getString(R.string.error_msg_timeout);
        return getResources().getString(R.string.error_msg_unknown);
    }

    private boolean isNetworkConnected() {
        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo() != null;
    }
}