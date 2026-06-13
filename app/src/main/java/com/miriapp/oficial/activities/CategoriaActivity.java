package com.miriapp.oficial.activities;

import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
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

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeoutException;

public class CategoriaActivity extends AppCompatActivity implements PaginationAdapterCallback {

    private static final String TAG = "CategoriaActivity";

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

        Log.d(TAG, "══════════════════════════════════════");
        Log.d(TAG, "onCreate → categoria recebida (original): [" + categoriaSelecionada + "]");
        Log.d(TAG, "onCreate → categoria para busca (limpa):  [" + categoriaParaBusca + "]");
        Log.d(TAG, "══════════════════════════════════════");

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
                    Log.d(TAG, "loadMoreItems → bloqueado | isLoading=" + isLoading + " | isLastPage=" + isLastPage);
                    return;
                }
                isLoading = true;
                currentPage += 1;
                Log.d(TAG, "loadMoreItems → carregando página " + currentPage);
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
            Log.d(TAG, "btnRetry → reiniciando...");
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
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, -30);

        Log.d(TAG, "montarQueryBase → categoriaParaBusca: [" + categoriaParaBusca + "]");
        Log.d(TAG, "montarQueryBase → data mínima: " + c.getTime());

        ParseQuery<ParseObject> query = ParseQuery.getQuery("produto");
        query.addDescendingOrder("createdAt");
        query.whereEqualTo("status", "veiculando");
        query.whereNotEqualTo("excluido", "s");
        query.whereEqualTo("Categoria", categoriaParaBusca); // ✅ usa o valor limpo
        query.include("anuncio");
        query.setLimit(LIMITE);
        query.whereGreaterThanOrEqualTo("createdAt", c.getTime());
        return query;
    }

    // ✅ Primeira página
    private void loadFirstPage() {
        Log.d(TAG, "──────────────────────────────────────");
        Log.d(TAG, "loadFirstPage → iniciando busca...");
        Log.d(TAG, "loadFirstPage → categoriaParaBusca: [" + categoriaParaBusca + "]");
        hideErrorView();

        montarQueryBase().findInBackground((lista, e) -> {
            progressBar.setVisibility(View.GONE);

            if (e == null) {
                Log.d(TAG, "loadFirstPage → sucesso! Total retornado: " + lista.size());

                if (lista.isEmpty()) {
                    Log.w(TAG, "loadFirstPage → lista VAZIA para categoria: [" + categoriaParaBusca + "]");
                    relativeLayoutEstarVazio.setVisibility(View.VISIBLE);
                    return;
                }

                for (int i = 0; i < lista.size(); i++) {
                    ParseObject obj = lista.get(i);
                    Log.d(TAG, "loadFirstPage → item[" + i + "]"
                            + " | titulo: "    + obj.getString("titulo")
                            + " | categoria: " + obj.getString("categoria")
                            + " | status: "    + obj.getString("status")
                            + " | excluido: "  + obj.getString("excluido")
                            + " | createdAt: " + obj.getCreatedAt());
                }

                adapter.clear();
                adapter.addAll(lista);

                ultimaData = lista.get(lista.size() - 1).getCreatedAt();
                Log.d(TAG, "loadFirstPage → cursor (ultimaData): " + ultimaData);

                if (lista.size() < LIMITE) {
                    Log.d(TAG, "loadFirstPage → última página atingida");
                    isLastPage = true;
                } else {
                    adapter.addLoadingFooter();
                }

            } else {
                Log.e(TAG, "loadFirstPage → ERRO: " + e.getMessage());
                Log.e(TAG, "loadFirstPage → código do erro: " + e.getCode());
                showErrorView(e);
            }
        });
    }

    // ✅ Próxima página usando cursor de data — sem setSkip()
    private void loadNextPage() {
        Log.d(TAG, "──────────────────────────────────────");
        Log.d(TAG, "loadNextPage → página: " + currentPage);
        Log.d(TAG, "loadNextPage → ultimaData (cursor): " + ultimaData);

        if (ultimaData == null) {
            Log.w(TAG, "loadNextPage → ultimaData é NULL, abortando");
            isLoading = false;
            return;
        }

        ParseQuery<ParseObject> query = montarQueryBase();
        query.whereLessThan("createdAt", ultimaData);

        query.findInBackground((lista, e) -> {
            adapter.removeLoadingFooter();
            isLoading = false;

            if (e == null) {
                Log.d(TAG, "loadNextPage → sucesso! Total retornado: " + lista.size());

                if (!lista.isEmpty()) {
                    ultimaData = lista.get(lista.size() - 1).getCreatedAt();
                    Log.d(TAG, "loadNextPage → novo cursor (ultimaData): " + ultimaData);

                    for (int i = 0; i < lista.size(); i++) {
                        ParseObject obj = lista.get(i);
                        Log.d(TAG, "loadNextPage → item[" + i + "]"
                                + " | titulo: "    + obj.getString("titulo")
                                + " | categoria: " + obj.getString("categoria")
                                + " | createdAt: " + obj.getCreatedAt());
                    }

                    adapter.addAll(lista);
                } else {
                    Log.w(TAG, "loadNextPage → nenhum item retornado nesta página");
                }

                if (lista.size() < LIMITE) {
                    Log.d(TAG, "loadNextPage → última página atingida");
                    isLastPage = true;
                } else {
                    adapter.addLoadingFooter();
                }

            } else {
                Log.e(TAG, "loadNextPage → ERRO: " + e.getMessage());
                Log.e(TAG, "loadNextPage → código do erro: " + e.getCode());
                adapter.showRetry(true, fetchErrorMessage(e));
            }
        });
    }

    @Override
    public void retryPageLoad() {
        Log.d(TAG, "retryPageLoad → tentando novamente...");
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
