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
import com.miriapp.oficial.adapter.MeuAnuncRecyclerAdapter;
import com.miriapp.oficial.util.PaginationAdapterCallback;
import com.miriapp.oficial.util.PaginationScrollListener;
import com.miriapp.oficial.util.TimeUtils;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeoutException;

public class MeuAnuncioActivity extends AppCompatActivity implements PaginationAdapterCallback {


    MeuAnuncRecyclerAdapter meuAnuncRecyclerAdapter;
    private RecyclerView recycleView_meu_anuncio;
    LinearLayoutManager linearLayoutManager;
    ProgressBar progressBar;
    LinearLayoutCompat errorLayout;
    Button btnRetry;
    TextView txtError;
    private int LIMITE_CARREGAMENTO =15;
    private  RelativeLayout rl_sem_anuncio;

    private static final int PAGE_START = 1;
    private boolean  is_start =true;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    // limiting to 5 for this tutorial, since total pages in actual API is very large. Feel free to modify.
    //   private int TOTAL_PAGES = CalcularPagina.totalPagina();
    private static  Long TOTAL_PAGES =1000l;
    private int currentPage = PAGE_START;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meu_anuncio);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbarAnuncio);
        setSupportActionBar(toolbar);

        getSupportActionBar().setDisplayShowHomeEnabled(true);

        //  estes codegos camão o botão home Botao Home
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Meus Anúncios ");
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        recycleView_meu_anuncio =  findViewById(R.id.rv_meu_anuncio);
      //  recycleView_meu_anuncio.setLayoutManager(new LinearLayoutManager(this));
        //  final SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

        progressBar = findViewById(R.id.main_progress);
        rl_sem_anuncio = findViewById(R.id.rl_sem_anuncio);
        errorLayout =  findViewById(R.id.error_layout);
        btnRetry =  findViewById(R.id.error_btn_retry);
        txtError =  findViewById(R.id.error_txt_cause);

        linearLayoutManager = new LinearLayoutManager(this,RecyclerView.VERTICAL,false);
        rl_sem_anuncio.setVisibility(View.GONE);

        recycleView_meu_anuncio.setLayoutManager(linearLayoutManager);

        meuAnuncRecyclerAdapter = new MeuAnuncRecyclerAdapter(this, this);

        recycleView_meu_anuncio.setItemAnimator(new DefaultItemAnimator());
        recycleView_meu_anuncio.setAdapter(meuAnuncRecyclerAdapter);

        recycleView_meu_anuncio.addOnScrollListener(new PaginationScrollListener(linearLayoutManager) {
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
                //  loadFirstPage( );
                primeiraPagina();
            }
        });
        /**
        ParseQuery<ParseObject> query = ParseQuery.getQuery("dataHora");
        query.getInBackground(KEY_ATUALIZA_HORA, new GetCallback<ParseObject>() {
            @Override
            public void done(final ParseObject object, ParseException e) {
                if(e == null){
                    object.put("a","a");
                    object.saveInBackground(new SaveCallback() {
                        @Override
                        public void done(ParseException e) {
                            if(e== null){;
                                mostrarMeuAnuncio(object.getUpdatedAt());
                                relativeLayoutLoading.setVisibility(View.GONE);
                            }else {
                                relativeLayoutLoading.setVisibility(View.GONE);
                            }
                        }
                    });
                }else{
                    if(relativeLayoutLoading.isShown()){
                        relativeLayoutLoading.setVisibility(View.GONE);
                        relativeLayoutErro.setVisibility(View.VISIBLE);
                    }

                }

            }
        });
      */

    }

    private void mostrarMeuAnuncio(Date date) {
        final ParseQuery<ParseObject> anuncioQuery = ParseQuery.getQuery("anuncio");
        anuncioQuery.whereEqualTo("usuario", ParseUser.getCurrentUser().getObjectId());
        ParseQuery<ParseObject> queryProdutos = ParseQuery.getQuery("produto");
        queryProdutos.addDescendingOrder("createdAt");
        queryProdutos.whereNotEqualTo("excluido", "s");
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, -30);
        queryProdutos.whereGreaterThanOrEqualTo("createdAt",c.getTime());
        queryProdutos.whereMatchesQuery("anuncio", anuncioQuery);
        queryProdutos.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> objects, ParseException e) {
                if(e == null){
                  //  MeuAnuncioRecyclerAdapter adapter = new MeuAnuncioRecyclerAdapter(objects);
                  //  recycleView_meu_anuncio.setAdapter(adapter);
                    if(objects.isEmpty()){
                     //   relativeLayout_sem_anuncio.setVisibility(View.VISIBLE);
                    }
                }else{

                    Log.i("Falha"," faha ao efetuar carreagamento"+e.getCode() );
                    e.printStackTrace();
                }

            }
        });
    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }


    private  void primeiraPagina(){
        hideErrorView();
       try {
           loadFirstPage(TimeUtils.agora());
       }catch ( Exception e){
           meuAnuncRecyclerAdapter.showRetry(true, "Erro ao obter horário");
       }

    }

    private void loadFirstPage(Date date) {
        hideErrorView();
        final ParseQuery<ParseObject> anuncioQuery = ParseQuery.getQuery("anuncio");
        anuncioQuery.whereEqualTo("usuario", ParseUser.getCurrentUser().getObjectId());
        ParseQuery<ParseObject> queryProdutos = ParseQuery.getQuery("produto");
        queryProdutos.addDescendingOrder("createdAt");
        //linha de teste
     //   queryProdutos.whereEqualTo("excluido", "s");
        queryProdutos.whereNotEqualTo("excluido", "s");
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, -30);
        queryProdutos.whereGreaterThanOrEqualTo("createdAt",c.getTime());
        queryProdutos.whereMatchesQuery("anuncio", anuncioQuery);
        queryProdutos.setLimit(LIMITE_CARREGAMENTO);
        queryProdutos.findInBackground(new FindCallback<ParseObject>() {

            @Override
            public void done(List<ParseObject> listaProdutos, ParseException e) {
                hideErrorView();
                if(e== null){
                    if(listaProdutos.isEmpty()){
                        progressBar.setVisibility(View.GONE);
                        rl_sem_anuncio.setVisibility(View.VISIBLE);
                    }else {
                        progressBar.setVisibility(View.GONE);
                        meuAnuncRecyclerAdapter.addAll(listaProdutos);

                        if(listaProdutos.size() < LIMITE_CARREGAMENTO){
                            isLastPage =true;

                        }else {
                            if (currentPage != TOTAL_PAGES) meuAnuncRecyclerAdapter.addLoadingFooter();
                            else isLastPage = true;
                        }
                    }
                }else{
                    // Toast.makeText(getContext(),"Não veio ", Toast.LENGTH_SHORT).show();
                    // e.printStackTrace();
                    showErrorView(e);

                }
            }
        });
    }

    private void proximaPagina() {

        try {

            loadNextPage(TimeUtils.agora());

        } catch (Exception e) {

            meuAnuncRecyclerAdapter.showRetry(true, "Erro ao obter horário");

        }

    }

    private void loadNextPage(Date date) {
        final ParseQuery<ParseObject> anuncioQuery = ParseQuery.getQuery("anuncio");
        anuncioQuery.whereEqualTo("usuario", ParseUser.getCurrentUser().getObjectId());
        ParseQuery<ParseObject> queryProdutos = ParseQuery.getQuery("produto");
        queryProdutos.addDescendingOrder("createdAt");
        queryProdutos.whereNotEqualTo("excluido", "s");
        queryProdutos.setSkip(meuAnuncRecyclerAdapter.getItemCount());
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, -30);
        queryProdutos.whereGreaterThanOrEqualTo("createdAt",c.getTime());
        queryProdutos.whereMatchesQuery("anuncio", anuncioQuery);
        queryProdutos.setLimit(LIMITE_CARREGAMENTO);
        queryProdutos.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> litaProdutos, ParseException e) {
                if(e== null){
                    meuAnuncRecyclerAdapter.removeLoadingFooter();
                    isLoading = false;
                    meuAnuncRecyclerAdapter.notifyDataSetChanged();
                    meuAnuncRecyclerAdapter.addAll(litaProdutos);
                    if (currentPage <= TOTAL_PAGES) {
                        meuAnuncRecyclerAdapter.addLoadingFooter();
                    }else
                        isLastPage = true;

                    if(litaProdutos.size()<= LIMITE_CARREGAMENTO){
                        meuAnuncRecyclerAdapter.removeLoadingFooter();
                        meuAnuncRecyclerAdapter.notifyDataSetChanged();
                        isLastPage = true;
                    }

                }else{
                    //  Toast.makeText(getContext(),"Não veio ", Toast.LENGTH_SHORT).show();
                    //  e.printStackTrace();
                    meuAnuncRecyclerAdapter.showRetry(true, fetchErrorMessage(e));
                }
            }
        });
    }


    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo() != null;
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
