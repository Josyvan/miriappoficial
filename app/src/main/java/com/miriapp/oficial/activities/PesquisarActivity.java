package com.miriapp.oficial.activities;

import android.app.ProgressDialog;
import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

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
import com.miriapp.oficial.util.TimeUtils;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeoutException;

public class PesquisarActivity extends AppCompatActivity implements PaginationAdapterCallback {
    private RecyclerView rv;
    ProdutoRecycleAdapterHolder adapter;
    LinearLayoutManager linearLayoutManager;
    ProgressBar progressBar;
    RelativeLayout relativeLayoutEstarVazio;
    LinearLayoutCompat errorLayout;
    Button btnRetry;
    TextView txtError;
    ProgressDialog progressDialog;
    private int LIMITE_CARREGAMENTO =10;

    private static final int PAGE_START = 1;

    private boolean isLoading = false;
    private boolean isLastPage = false;
    private static  Long TOTAL_PAGES =1000l;
    private int currentPage = PAGE_START;
    StringBuilder str;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categoria);
        Toolbar toolbar = findViewById(R.id.toolbar_categoria);
        setSupportActionBar(toolbar);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        Bundle extras = getIntent().getExtras();
        str = new StringBuilder();
        if(extras != null){
           str.append(extras.get("query"));
           Toast.makeText(this, "Pesqyuisar"+str.toString(), Toast.LENGTH_SHORT).show();
            getSupportActionBar().setTitle(str.toString());
        }
        rv = findViewById(R.id.rv);
        rv.setHasFixedSize(true);
        relativeLayoutEstarVazio = findViewById(R.id.rl_sem_anuncio);
        progressBar =  findViewById(R.id.main_progress);
        errorLayout = findViewById(R.id.error_layout);
        btnRetry =  findViewById(R.id.error_btn_retry);
        txtError =   findViewById(R.id.error_txt_cause);

        linearLayoutManager = new LinearLayoutManager(PesquisarActivity.this, RecyclerView.VERTICAL, false);
        relativeLayoutEstarVazio.setVisibility(View.GONE);
        rv.setLayoutManager(linearLayoutManager);
        adapter = new ProdutoRecycleAdapterHolder(PesquisarActivity.this);
        rv.setItemAnimator(new DefaultItemAnimator());
        rv.setAdapter(adapter);
        rv.addOnScrollListener(new PaginationScrollListener(linearLayoutManager) {
            @Override
            protected void loadMoreItems() {
                isLoading = true;
                currentPage += 1;
                proximaPagina();
            }

            @Override
            public Long getTotalPageCount() {
                return TOTAL_PAGES;
            }

            @Override
            public boolean isLastPage() {
                return isLastPage;
            }

            @Override
            public boolean isLoading() {
                return isLoading;
            }
        });


        primeiraPagina();

        btnRetry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                primeiraPagina();
            }
        });

    }

    private  void primeiraPagina(){
        hideErrorView();
        try {

            loadFirstPage(TimeUtils.agora());

        } catch (Exception e) {

            adapter.showRetry(true, "Erro ao obter horário");

        }

    }

    private void loadFirstPage(Date date) {
        hideErrorView();
        ParseQuery<ParseObject> queryProduto = ParseQuery.getQuery("produto");
        queryProduto.addDescendingOrder("createdAt");
        queryProduto.whereNotEqualTo("excluido", "s");
        queryProduto.whereContains("titulo".trim(), str.toString());
        queryProduto.setLimit(LIMITE_CARREGAMENTO);
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, -10);
        queryProduto.whereGreaterThanOrEqualTo("createdAt",c.getTime());
        queryProduto.findInBackground(new FindCallback<ParseObject>() {

            @Override
            public void done(List<ParseObject> litaProdutos, ParseException e) {
                hideErrorView();
                if(e== null){
                    if(litaProdutos.isEmpty()){
                        progressBar.setVisibility(View.GONE);
                        relativeLayoutEstarVazio.setVisibility(View.VISIBLE);
                    }else {
                        progressBar.setVisibility(View.GONE);
                        adapter.addAll(litaProdutos);

                        if(litaProdutos.size() < LIMITE_CARREGAMENTO){
                            isLastPage =true;

                        }else {
                            if (currentPage != TOTAL_PAGES) adapter.addLoadingFooter();
                            else isLastPage = true;
                        }
                    }
                }else{
                    showErrorView(e);

                }
            }
        });
    }

    private  void proximaPagina(){
        try {

            loadNextPage(TimeUtils.agora());

        } catch (Exception e) {

            adapter.showRetry(true, "Erro ao obter horário");

        }

    }

    private void loadNextPage(Date date) {
        ParseQuery<ParseObject> queryProduto = ParseQuery.getQuery("produto");
        queryProduto.addDescendingOrder("createdAt");
        queryProduto.whereNotEqualTo("excluido", "s");
        queryProduto.setSkip(adapter.getItemCount());
        queryProduto.whereContains("titulo".trim(), str.toString());
        queryProduto.setLimit(LIMITE_CARREGAMENTO);
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, -10);
        queryProduto.whereGreaterThanOrEqualTo("createdAt",c.getTime());
        queryProduto.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> litaProdutos, ParseException e) {
                if(e== null){
                    for(ParseObject o : litaProdutos){
                        Log.i("Nome", ""+ o.get("titulo"));
                    }
                    adapter.removeLoadingFooter();
                    isLoading = false;
                    adapter.notifyDataSetChanged();
                    adapter.addAll(litaProdutos);

                    if (currentPage <= TOTAL_PAGES) {
                        adapter.addLoadingFooter();
                    }else
                        isLastPage = true;

                    if(litaProdutos.size()<= LIMITE_CARREGAMENTO){
                        adapter.removeLoadingFooter();
                        adapter.notifyDataSetChanged();
                        isLastPage = true;
                    }

                }else{
                    adapter.showRetry(true, fetchErrorMessage(e));
                }
            }
        });
    }

    private void buscarProdutosFiltroData(final String query){

        hideErrorView();

        buscarProduto(TimeUtils.agora(), query);

    }

    private void buscarProduto( Date date , String query) {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Buscando resultados");
        progressDialog.show();
        ParseQuery<ParseObject> queryProduto = ParseQuery.getQuery("produto");
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        Log.i("dataAtualFirst", ""+c.getTime());
        c.add(Calendar.DATE, -10);
        queryProduto.whereGreaterThanOrEqualTo("createdAt",c.getTime());
        queryProduto.addDescendingOrder("createdAt");
        queryProduto.whereNotEqualTo("excluido", "s");
        // queryProduto.whereFullText("titulo", query);
        queryProduto.whereContains("titulo", query);
        queryProduto.setLimit(20);

        queryProduto.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> litaProdutos, ParseException e) {
                if(e== null){
                    if(litaProdutos.isEmpty()){
                        Toast.makeText(PesquisarActivity.this, "nenhum resultado encontrado", Toast.LENGTH_SHORT).show();
                    }else{
                        adapter.clear();
                        // adapter.addAll(litaProdutos);
                        adapter.addAll(litaProdutos);


                    }
                    progressDialog.dismiss();
                }else{
                    progressDialog.dismiss();
                    showErrorView(e);
                }
            }
        });
    }
    private void showErrorView(Throwable throwable) {

        if (errorLayout.getVisibility() == View.GONE) {
            errorLayout.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);

            txtError.setText(fetchErrorMessage(throwable));
        }
    }
    private String fetchErrorMessage(Throwable throwable) {
        String errorMsg = getResources().getString(R.string.error_msg_unknown);

        if (!isNetworkConnected()) {
            errorMsg = getResources().getString(R.string.error_msg_no_internet);
        } else if (throwable instanceof TimeoutException) {
            errorMsg = getResources().getString(R.string.error_msg_timeout);
        }

        return errorMsg;
    }
    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo() != null;
    }
    private void hideErrorView() {
        if (errorLayout.getVisibility() == View.VISIBLE) {
            errorLayout.setVisibility(View.GONE);
            progressBar.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void retryPageLoad() {
        primeiraPagina();
            }
}
