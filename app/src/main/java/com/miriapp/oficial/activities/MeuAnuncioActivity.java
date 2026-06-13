package com.miriapp.oficial.activities;

import android.content.Context;
import android.content.Intent;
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

import com.google.android.material.tabs.TabLayout;
import com.miriapp.oficial.R;
import com.miriapp.oficial.adapter.MeuAnuncRecyclerAdapter;
import com.miriapp.oficial.util.PaginationAdapterCallback;
import com.miriapp.oficial.util.PaginationScrollListener;
import com.miriapp.oficial.util.TimeUtils;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeoutException;

public class MeuAnuncioActivity extends AppCompatActivity
        implements PaginationAdapterCallback {

    // ─── Views ───────────────────────────────────────
    private RecyclerView        recyclerView;
    private LinearLayoutManager linearLayoutManager;
    private ProgressBar         progressBar;
    private LinearLayoutCompat  errorLayout;
    private Button              btnRetry;
    private TextView            txtError;
    private RelativeLayout      rl_sem_anuncio;
    private TabLayout           tabLayout;

    // ─── Adapter ─────────────────────────────────────
    private MeuAnuncRecyclerAdapter adapter;

    // ─── Paginação ───────────────────────────────────
    private static final int  PAGE_START  = 1;
    private static final int  LIMITE      = 15;
    private static final long TOTAL_PAGES = 1000L;
    private int     currentPage = PAGE_START;
    private boolean isLoading   = false;
    private boolean isLastPage  = false;

    // ─── Aba ativa ───────────────────────────────────
    private String tipoAtivo = "produto";

    // ─────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meu_anuncio);

        configurarToolbar();
        inicializarViews();
        configurarTabs();
        configurarRecycler();
        primeiraPagina();
    }

    // ─── Toolbar ─────────────────────────────────────
    private void configurarToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbarAnuncio);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Meus Anúncios");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    // ─── Views ───────────────────────────────────────
    private void inicializarViews() {
        recyclerView   = findViewById(R.id.rv_meu_anuncio);
        progressBar    = findViewById(R.id.main_progress);
        rl_sem_anuncio = findViewById(R.id.rl_sem_anuncio);
        errorLayout    = findViewById(R.id.error_layout);
        btnRetry       = findViewById(R.id.error_btn_retry);
        txtError       = findViewById(R.id.error_txt_cause);
        tabLayout      = findViewById(R.id.tabLayoutMeuAnuncio);

        rl_sem_anuncio.setVisibility(View.GONE);
        errorLayout.setVisibility(View.GONE);

        btnRetry.setOnClickListener(v -> {
            hideErrorView();
            resetarPaginacao();
            primeiraPagina();
        });
    }

    // ─── Tabs ────────────────────────────────────────
    private void configurarTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("🛒 Produtos"));
        tabLayout.addTab(tabLayout.newTab().setText("🛠️ Serviços"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                tipoAtivo = (tab.getPosition() == 0) ? "produto" : "servico";
                resetarPaginacao();
                primeiraPagina();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    // ─── RecyclerView ────────────────────────────────
    private void configurarRecycler() {
        linearLayoutManager = new LinearLayoutManager(
                this, RecyclerView.VERTICAL, false);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setItemAnimator(new DefaultItemAnimator());

        adapter = new MeuAnuncRecyclerAdapter(this, this);
        recyclerView.setAdapter(adapter);

        recyclerView.addOnScrollListener(
                new PaginationScrollListener(linearLayoutManager) {
                    @Override
                    protected void loadMoreItems() {
                        if (!isLoading && !isLastPage) {
                            isLoading = true;
                            currentPage++;
                            proximaPagina();
                        }
                    }
                    @Override public Long getTotalPageCount() { return TOTAL_PAGES; }
                    @Override public boolean isLastPage()     { return isLastPage; }
                    @Override public boolean isLoading()      { return isLoading; }
                });
    }

    // ─── Reset paginação ─────────────────────────────
    private void resetarPaginacao() {
        currentPage = PAGE_START;
        isLastPage  = false;
        isLoading   = false;
        adapter.clear();
        rl_sem_anuncio.setVisibility(View.GONE);
        errorLayout.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
    }

    // ─── Primeira página ─────────────────────────────
    private void primeiraPagina() {
        hideErrorView();
        try {
            carregarPagina(TimeUtils.agora(), true);
        } catch (Exception e) {
            adapter.showRetry(true, "Erro ao obter horário");
        }
    }

    // ─── Próxima página ──────────────────────────────
    private void proximaPagina() {
        try {
            carregarPagina(TimeUtils.agora(), false);
        } catch (Exception e) {
            adapter.showRetry(true, "Erro ao obter horário");
        }
    }

    // ─── Query principal ─────────────────────────────
    private void carregarPagina(Date date, boolean isPrimeira) {
        if (isPrimeira) {
            hideErrorView();
            progressBar.setVisibility(View.VISIBLE);
        }

        ParseUser usuario = ParseUser.getCurrentUser();
        if (usuario == null) {
            showErrorView(new Exception("Usuário não autenticado"));
            return;
        }

        ParseQuery<ParseObject> anuncioQuery = ParseQuery.getQuery("anuncio");
        anuncioQuery.whereEqualTo("usuario", usuario.getObjectId());
        anuncioQuery.whereEqualTo("tipo", tipoAtivo);

        ParseQuery<ParseObject> query = ParseQuery.getQuery("produto");
        query.whereMatchesQuery("anuncio", anuncioQuery);
        query.whereNotEqualTo("excluido", "s");
        query.include("anuncio");
        query.addDescendingOrder("createdAt");
        query.setLimit(LIMITE);
        query.setSkip(isPrimeira ? 0 : (currentPage - 1) * LIMITE);

        executarQuery(query, isPrimeira);
    }

    // ─── Executa query e atualiza UI ─────────────────
    private void executarQuery(ParseQuery<ParseObject> query, boolean isPrimeira) {
        query.findInBackground((lista, e) -> {
            hideErrorView();

            if (e == null) {
                if (lista.isEmpty() && isPrimeira) {
                    progressBar.setVisibility(View.GONE);
                    rl_sem_anuncio.setVisibility(View.VISIBLE);
                    return;
                }

                rl_sem_anuncio.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);

                if (!isPrimeira) {
                    adapter.removeLoadingFooter();
                    isLoading = false;
                }

                adapter.addAll(lista);

                if (lista.size() < LIMITE) {
                    isLastPage = true;
                } else {
                    if (currentPage < TOTAL_PAGES) {
                        adapter.addLoadingFooter();
                    } else {
                        isLastPage = true;
                    }
                }

            } else {
                progressBar.setVisibility(View.GONE);
                isLoading = false;
                if (!isPrimeira) {
                    adapter.showRetry(true, fetchErrorMessage(e));
                } else {
                    showErrorView(e);
                }
            }
        });
    }

    // ─── Utilitários ─────────────────────────────────
    private boolean isNetworkConnected() {
        ConnectivityManager cm =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm != null && cm.getActiveNetworkInfo() != null;
    }

    private void showErrorView(Throwable t) {
        if (errorLayout.getVisibility() == View.GONE) {
            errorLayout.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);
            txtError.setText(fetchErrorMessage(t));
        }
    }

    private String fetchErrorMessage(Throwable t) {
        if (!isNetworkConnected())
            return getString(R.string.error_msg_no_internet);
        if (t instanceof TimeoutException)
            return getString(R.string.error_msg_timeout);
        return getString(R.string.error_msg_unknown);
    }

    private void hideErrorView() {
        if (errorLayout.getVisibility() == View.VISIBLE) {
            errorLayout.setVisibility(View.GONE);
            progressBar.setVisibility(View.VISIBLE);
        }
    }

    // ─── Callbacks ───────────────────────────────────
    @Override
    public void retryPageLoad() {
        resetarPaginacao();
        primeiraPagina();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            resetarPaginacao();
            primeiraPagina();
        }
    }

    // ─── Limpeza de banco (uso pontual) ──────────────
    private void limparBancoDeDados() {
        ParseQuery<ParseObject> query = ParseQuery.getQuery("produto");
        query.whereEqualTo("excluido", "s");
        query.include("anuncio");
        query.setLimit(1000);

        query.findInBackground((lista, e) -> {
            if (e != null || lista.isEmpty()) return;

            List<ParseObject> anunciosParaDeletar = new ArrayList<>();
            for (ParseObject produto : lista) {
                ParseObject anuncio = produto.getParseObject("anuncio");
                if (anuncio != null) anunciosParaDeletar.add(anuncio);
            }

            ParseObject.deleteAllInBackground(lista, erroProduto -> {
                if (erroProduto != null || anunciosParaDeletar.isEmpty()) return;

                ParseObject.deleteAllInBackground(anunciosParaDeletar, erroAnuncio -> {});
            });
        });
    }
}
