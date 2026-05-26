package com.miriapp.oficial.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.os.Bundle;

import android.os.Handler;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.miriapp.oficial.R;
import com.miriapp.oficial.activities.PesquisarActivity;
import com.miriapp.oficial.adapter.ProdutoRecycleAdapterHolder;
import com.miriapp.oficial.interfaces.onSearchListener;
import com.miriapp.oficial.model.CustomListener;
import com.miriapp.oficial.model.TransfereToobarListener;
import com.miriapp.oficial.util.PaginationAdapterCallback;
import com.miriapp.oficial.util.PaginationScrollListener;
import com.miriapp.oficial.util.TimeUtils;
import com.miriapp.oficial.widget.MaterialSearchViewJ;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;

import org.jetbrains.annotations.NotNull;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeoutException;

public class FragmentAnuncio extends Fragment implements PaginationAdapterCallback, onSearchListener, CustomListener.onCustomerListener {

    private boolean mSearchViewAdded = false;
    private MaterialSearchViewJ mSearchView;
    private WindowManager mWindowManager;

    private MenuItem searchItem;
    private boolean searchActive = false;
    private Date ultimaData;
    private long ultimaAtualizacao = 0;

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
    private boolean  is_start =true;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    // limiting to 5 for this tutorial, since total pages in actual API is very large. Feel free to modify.
    //   private int TOTAL_PAGES = CalcularPagina.totalPagina();
    private static  Long TOTAL_PAGES =1000l;
    private int currentPage = PAGE_START;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);


    }
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        final View viewRoot = inflater.inflate(R.layout.fragment_anuncio, container, false);
         CustomListener.getInstance().setListener(this);
        rv = viewRoot.findViewById(R.id.rv);
        rv.setHasFixedSize(true);
        progressBar =  viewRoot.findViewById(R.id.main_progress);
        relativeLayoutEstarVazio = viewRoot.findViewById(R.id.rl_sem_anuncio);
        errorLayout =  viewRoot.findViewById(R.id.error_layout);
        btnRetry =  viewRoot.findViewById(R.id.error_btn_retry);
        txtError =  viewRoot.findViewById(R.id.error_txt_cause);
        progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Buscando resultados");
       // linearLayoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        linearLayoutManager = new LinearLayoutManager(getContext(),RecyclerView.VERTICAL,false);
        relativeLayoutEstarVazio.setVisibility(View.GONE);
         if(!is_start){
             progressBar.setVisibility(viewRoot.GONE);
         }
        rv.setLayoutManager(linearLayoutManager);

         adapter = new ProdutoRecycleAdapterHolder(getContext(), this);


        rv.setItemAnimator(new DefaultItemAnimator());
        rv.setAdapter(adapter);

        rv.addOnScrollListener(new PaginationScrollListener(linearLayoutManager) {
            @Override
            protected void loadMoreItems() {

                if(isLoading || isLastPage){
                    return;
                }

                isLoading = true;

                currentPage += 1;

                loadNextPage();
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


         loadFirstPage();

        btnRetry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                 loadFirstPage( );
            }
        });


        return viewRoot;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mWindowManager = (WindowManager) getActivity().getSystemService(Context.WINDOW_SERVICE);
        mSearchView = new MaterialSearchViewJ(getContext());
        mSearchView.setOnSearchListener(this);
      //  mSearchView.setSearchResultsListener(this);
        mSearchView.setHintText("Pesquisar");
        Toolbar mtoolbar =TransfereToobarListener.getInstance().getToolbar();
        if (mtoolbar != null) {
            // Delay adding SearchView until Toolbar has finished loading
            mtoolbar.post(new Runnable() {

                @Override
                public void run() {

                    if(getActivity() == null ||
                            getActivity().isFinishing() ||
                            !isAdded() ||
                            getView() == null){
                        return;
                    }

                    if (!mSearchViewAdded &&
                            mWindowManager != null &&
                            mSearchView != null) {

                        mWindowManager.addView(
                                mSearchView,
                                MaterialSearchViewJ
                                        .getSearchViewLayoutParams(
                                                getActivity()));

                        mSearchViewAdded = true;
                    }
                }
            });
        }



    }


    private void openKeyboard(){
        new Handler().postDelayed(() -> {

            if(getActivity() == null ||
                    getActivity().isFinishing() ||
                    mSearchView == null){
                return;
            }

            mSearchView.getSearchView().dispatchTouchEvent(
                    MotionEvent.obtain(
                            SystemClock.uptimeMillis(),
                            SystemClock.uptimeMillis(),
                            MotionEvent.ACTION_DOWN,
                            0,
                            0,
                            0));

            mSearchView.getSearchView().dispatchTouchEvent(
                    MotionEvent.obtain(
                            SystemClock.uptimeMillis(),
                            SystemClock.uptimeMillis(),
                            MotionEvent.ACTION_UP,
                            0,
                            0,
                            0));

        }, 200);
    }



    private void loadFirstPage() {
        hideErrorView();
        ParseQuery<ParseObject> queryProduto = ParseQuery.getQuery("produto");
        queryProduto.addDescendingOrder("createdAt");
        queryProduto.whereEqualTo("status","veiculando" );
        queryProduto.whereNotEqualTo("excluido", "s");
      //  queryProduto.whereEqualTo("excluido", "s");
        queryProduto.setLimit(LIMITE_CARREGAMENTO);
        Calendar c = Calendar.getInstance();
        c.setTime(TimeUtils.agora());
        c.add(Calendar.DAY_OF_MONTH, -10);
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
                         adapter.clear();
                         adapter.addAll(litaProdutos);
                        ultimaData = litaProdutos.get(litaProdutos.size() - 1).getCreatedAt();

                        if(litaProdutos.size() < LIMITE_CARREGAMENTO){

                            isLastPage = true;

                        }else{

                            if(!isLastPage){

                                adapter.addLoadingFooter();
                            }
                        }
                    }
                }else{
                     Toast.makeText(getContext(),"Você precisa sair e voltar novamente ", Toast.LENGTH_SHORT).show();
                 //   e.printStackTrace();
                    showErrorView(e);

                }
            }
        });
    }

    private void loadNextPage() {
    Log.i("Titulo", "proxima pagina");
        ParseQuery<ParseObject> queryProduto = ParseQuery.getQuery("produto");
        queryProduto.addDescendingOrder("createdAt");
        queryProduto.whereEqualTo("status","veiculando" );
        queryProduto.whereNotEqualTo("excluido", "s");
        queryProduto.whereLessThan("createdAt", ultimaData);
        queryProduto.setLimit(LIMITE_CARREGAMENTO);
        Calendar c = Calendar.getInstance();
        c.setTime(TimeUtils.agora());
        c.add(Calendar.DAY_OF_MONTH, -10);
        queryProduto.whereGreaterThanOrEqualTo("createdAt",c.getTime());
        queryProduto.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> litaProdutos, ParseException e) {
                if(e== null){
                    adapter.removeLoadingFooter();
                    isLoading = false;
                    adapter.notifyDataSetChanged();
                    adapter.addAll(litaProdutos);
                    if(!litaProdutos.isEmpty()){

                        ultimaData = litaProdutos.get(
                                litaProdutos.size() - 1
                        ).getCreatedAt();
                    }
                    if (currentPage <= TOTAL_PAGES) {
                        adapter.addLoadingFooter();
                    }else
                        isLastPage = true;

                    if(litaProdutos.size() < LIMITE_CARREGAMENTO){

                        adapter.removeLoadingFooter();

                        isLastPage = true;
                    }

                }else{
                    //  Toast.makeText(getContext(),"Não veio ", Toast.LENGTH_SHORT).show();
                    //  e.printStackTrace();
                    adapter.showRetry(true, fetchErrorMessage(e));
                }
            }
        });
    }

    private void buscarProdutosFiltroData(final String query){

        progressDialog.show();

        hideErrorView();

        try {

            buscarProduto(TimeUtils.agora(), query);

        } catch (Exception e) {

            progressDialog.dismiss();

            Toast.makeText(
                    getContext(),
                    "Não foi possível obter horário",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
    private void buscarProduto( Date date , String query) {
        ParseQuery<ParseObject> queryProdut = ParseQuery.getQuery("produto");
         queryProdut.addDescendingOrder("createdAt");
        queryProdut.whereContains("titulo", query);
        queryProdut.whereNotEqualTo("excluido", "s");
        queryProdut.setLimit(20);
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DAY_OF_MONTH, -10);
        queryProdut.whereGreaterThanOrEqualTo("createdAt",c.getTime());

      /**
        ParseQuery<ParseObject> queryProduto = ParseQuery.getQuery("produto");
        queryProduto.whereContains("titulo", query);
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DAY_OF_MONTH, -10);
     //   queryProduto.whereGreaterThanOrEqualTo("createdAt",c.getTime());
        List<ParseQuery<ParseObject>> queries = new ArrayList<ParseQuery<ParseObject>>();
        queries.add(queryProdut);
        queries.add(queryProduto);
        SimpleDateFormat dt = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");
        Log.i("josi", ""+dt.format(c.getTime()));
        Log.i("josiv", ""+dt.format(date));
     /**   ParseQuery<ParseObject> mainQuery = ParseQuery.or(queries);
        mainQuery.orderByDescending("createdAt");
        mainQuery.whereGreaterThanOrEqualTo("createdAt",c.getTime());
        mainQuery.setLimit(20);  */

        queryProdut.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> listaProdutos, ParseException e) {
                if(e== null){
                    if(listaProdutos.isEmpty()){
                        Toast.makeText(getContext(), "Nenhum resultado encontrado", Toast.LENGTH_SHORT).show();
                    }else{
                        adapter.clear();
                        // adapter.addAll(litaProdutos);
                        adapter.addAll(listaProdutos);

                    }

                }else{

                    Toast.makeText(getContext(),"Não encontrou nenhum resultado!! ", Toast.LENGTH_SHORT).show();
                    showErrorView(e);
                }
              progressDialog.dismiss();
            }
        });
    }

    private boolean isNetworkConnected() {
        ConnectivityManager cm = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo() != null;
    }


    @NotNull
    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu_busca_anuncio, menu);
      //  MenuItem item = menu.findItem(R.id.action_search);
       // searchView.setMenuItem(item);

        searchItem = menu.findItem(R.id.action_search);
        searchItem.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if(getActivity() == null ||
                        getActivity().isFinishing()){
                    return false;
                }

                mSearchView.display();

                openKeyboard();

                return false;
            }
        });
        if(searchActive &&
                isAdded() &&
                getActivity() != null &&
                !getActivity().isFinishing() &&
                mSearchView != null){

            mSearchView.display();
        }

        super.onCreateOptionsMenu(menu, inflater);

    }


    @Override
    public void onPause() {
        is_start =false;
        CustomListener
                .getInstance()
                .setListener(null);

        super.onPause();


    }

    @Override
    public void onStop() {
        super.onStop();
        is_start =false;
        searchActive = false;
        if(mSearchView != null){

            mSearchView.hide();

            searchActive = false;
        }
    }

    @Override
    public void retryPageLoad() {
      //  proximaPagina();
          loadNextPage();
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
    public void onSearch(String query) {
        Intent intent = new Intent(getActivity(), PesquisarActivity.class);
        intent.putExtra("query", query);
        getActivity().startActivity(intent);

    }

    @Override
    public void searchViewOpened() {

    }

    @Override
    public void searchViewClosed() {

    }

    @Override
    public void onCancelSearch() {
       searchActive = false;
       mSearchView.hide();
    }

    @Override
    public void onPesquisar(String s) {
        //Toast.makeText(getContext(), "Ola muito ", Toast.LENGTH_SHORT).show();
    }

/**    @Override
    public void onItemClicked(String item) {
    }

    @Override
    public void onScroll() {

    }

    @Override
    public void error(String localizedMessage) {

    }  */

 // responsavel por fechar a searview quando sair deste fragment
    @Override
    public void stateChanged() {
        searchActive = false;
        mSearchView.hide();
    }

    @Override
    public void onDestroyView() {

        try {

            if(mSearchView != null){

                mSearchView.hide();
            }

            if(mWindowManager != null &&
                    mSearchViewAdded &&
                    mSearchView != null){

                mWindowManager.removeViewImmediate(
                        mSearchView);

                mSearchViewAdded = false;
            }

        } catch (Exception e){

            Log.e(
                    "SEARCH_VIEW",
                    "Erro ao remover SearchView",
                    e);
        }

        super.onDestroyView();
    }

    public void atualizarLista(){

        currentPage = PAGE_START;

        isLastPage = false;

        isLoading = false;

        ultimaData = null;

        adapter.clear();

        loadFirstPage();
    }


    @Override
    public void onResume() {

        super.onResume();

        if(adapter != null
                && adapter.getItemCount() > 0){

            progressBar.setVisibility(View.GONE);
        }

        CustomListener
                .getInstance()
                .setListener(this);

        long agora = System.currentTimeMillis();

        if(agora - ultimaAtualizacao > 30000){

            ultimaAtualizacao = agora;

            atualizarLista();
        }
    }


}
