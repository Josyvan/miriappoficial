package com.miriapp.oficial.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.miriapp.oficial.R;
import com.miriapp.oficial.activities.MeuDetalheAnuncioActivity;
import com.miriapp.oficial.util.PaginationAdapterCallback;
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.squareup.picasso.Picasso;

import java.io.Serializable;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


/**
 * Created by josivan-nt on 03/01/2018.
 */
public class MeuAnuncRecyclerAdapter extends  RecyclerView.Adapter<RecyclerView.ViewHolder> implements Serializable {

    private static final int ITEM = 0;
    private static final int LOADING = 1;
    private final List<ParseObject> listaProdutos;
    private PaginationAdapterCallback mCallback;
    private String errorMsg;
    private boolean retryPageLoad_tent = false;
    private boolean isLoadingAdded = false;
    private Context context;


    public MeuAnuncRecyclerAdapter(Context context, AppCompatActivity compatActivity) {
        this.context = context;
        this.mCallback = (PaginationAdapterCallback) compatActivity;
        this.listaProdutos = new ArrayList<>();
    }

    public void showRetry(boolean show, @Nullable String errorMsg) {
        retryPageLoad_tent = show;
        notifyItemChanged(listaProdutos.size() - 1);
        if (errorMsg != null) this.errorMsg = errorMsg;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(final ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case ITEM:
                View v = inflater.inflate(R.layout.linha_produto_meu_anuncio, parent, false);
                viewHolder = new MeuAnuncioViewHolder(v);
                break;
            case LOADING:
                View v2 = inflater.inflate(R.layout.my_item_progreess, parent, false);
                viewHolder = new LoadingVH(v2);
                break;
        }
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, @SuppressLint("RecyclerView") int position) {
     //   final ParseObject produto = listaProdutos.get(position);
        switch (getItemViewType(position)){
            case ITEM:
                final ParseObject produto = listaProdutos.get(position);
                MeuAnuncioViewHolder produtoVH = (MeuAnuncioViewHolder) holder;
                Glide.with(context).clear(produtoVH.imgProduto);
                produtoVH.txtTitulo.setText((produto.getString("titulo")));
                produtoVH.txtDescricao.setText(produto.getString("descricao"));
                NumberFormat format=NumberFormat.getCurrencyInstance(new Locale("pt","BR"));
                double  preco = produto.getDouble("preco");
                produtoVH.txtPreco.setText(format.format(preco/100));
             /*   String status = produto.getString("status");
                produtoVH.txt_status.setText(status.equals("analisar") ?"Em análise": status.equals("veiculando")?"Veiculando":"Pausado");
                produtoVH.txt_status.setTextColor(status.equals("analisar") ?context.getResources().getColor(R.color.placeholder_grey):
                        status.equals("veiculando")?context.getResources().getColor(R.color.primarygreen):context.getResources().getColor(R.color.placeholder_grey));*/

                String status = produto.getString("status");

                if ("analisar".equals(status)) {

                    produtoVH.txt_status.setText("Em análise");
                    produtoVH.txt_status.setTextColor(
                            context.getResources().getColor(
                                    R.color.placeholder_grey));

                } else if ("veiculando".equals(status)) {

                    produtoVH.txt_status.setText("Veiculando");
                    produtoVH.txt_status.setTextColor(
                            context.getResources().getColor(
                                    R.color.primarygreen));

                } else if ("expirado".equals(status)) {

                    produtoVH.txt_status.setText("Expirado");
                    produtoVH.txt_status.setTextColor(
                            context.getResources().getColor(
                                    android.R.color.holo_red_dark));

                } else {

                    produtoVH.txt_status.setText("Pausado");
                    produtoVH.txt_status.setTextColor(
                            context.getResources().getColor(
                                    R.color.placeholder_grey));
                }
                ParseFile parseFile = produto.getParseFile("avatar");

                if (parseFile != null) {

                    String url = parseFile.getUrl();

                    if (url != null && !url.trim().isEmpty()) {

                        Picasso.get()
                                .load(url)
                                .resize(72,72)
                                .centerCrop()
                                .placeholder(R.color.placeholder_grey)
                                .into(produtoVH.imgProduto);
                    }
                }

                produtoVH.card_view.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        Intent i = new Intent(context, MeuDetalheAnuncioActivity.class);
                        i.putExtra("produto", (produto.getObjectId()));
                        i.putExtra("titulo", produto.getString("titulo"));
                        i.putExtra("descricao", produto.getString("descricao"));
                        i.putExtra("status", produto.getString("status"));
                        i.putExtra("visualizacao", produto.getInt("visualizacao"));
                        Date dataExpiracao = produto.getDate("dataExpiracao");
                        if(dataExpiracao != null){
                            i.putExtra("dataExpiracao", dataExpiracao.getTime());}
                        if(produto.getCreatedAt() != null){
                            i.putExtra("createdAt", produto.getCreatedAt().getTime());
                        }

                        NumberFormat format=NumberFormat.getCurrencyInstance(new Locale("pt","BR"));
                        double  preco = produto.getDouble("preco");
                        i.putExtra("preco", format.format(preco/100));
                        String  idProduto = produto.getObjectId();

                        i.putExtra("idProdutoImagem", idProduto);
                      /*  i.putExtra("idAnuncio",  listaProdutos.get(position).getString("anuncio"));*/
                        ParseObject anuncio = listaProdutos.get(position).getParseObject("anuncio");
                        if(anuncio != null){i.putExtra("idAnuncio", anuncio.getObjectId());}
                        ParseFile fileImg1 = listaProdutos.get(position).getParseFile("img1");
                        if(fileImg1 != null){
                            String img1 = fileImg1.getUrl();
                            i.putExtra("img1", img1);
                        }
                        ParseFile fileImg2 = listaProdutos.get(position).getParseFile("img2");
                        if(fileImg2 != null){
                            String img2 = fileImg2.getUrl();
                            i.putExtra("img2", img2);
                        }

                        ParseFile fileImg3 = listaProdutos.get(position).getParseFile("img3");
                        if(fileImg3 != null){
                            String img3 = fileImg3.getUrl();
                            i.putExtra("img3", img3);
                        }
                      //  context.startActivity(i);
                        ((AppCompatActivity) context)
                                .startActivityForResult(i, 1001);
                    }
                });
                 break;
            case LOADING:
                LoadingVH loadingVH = (LoadingVH) holder;
                if (retryPageLoad_tent) {
                    loadingVH.mErrorLayout.setVisibility(View.VISIBLE);
                    loadingVH.mProgressBar.setVisibility(View.GONE);

                    loadingVH.mErrorTxt.setText(
                            errorMsg != null ?
                                    errorMsg :
                                    context.getString(R.string.error_msg_unknown));

                } else {
                    loadingVH.mErrorLayout.setVisibility(View.GONE);
                    loadingVH.mProgressBar.setVisibility(View.VISIBLE);
                }
                break;


        }

    }

    @Override
    public int getItemCount() {
        return listaProdutos == null ? 0 : listaProdutos.size();

    }

    @Override
    public int getItemViewType(int position) {
       // Log.i("MeuLoading",""+position);
        return (position == listaProdutos.size() - 1 && isLoadingAdded) ? LOADING : ITEM;
    }


    public void add(ParseObject produto) {
        listaProdutos.add(produto);
        notifyItemInserted(listaProdutos.size() - 1);
    }

    public void addAll(List<ParseObject> parseList) {
        if(parseList.size() ==1){
            add(parseList.get(0));
        }else {
            for (ParseObject parseObject : parseList) {
                add(parseObject);
            }
        }
    }

    public void addLoadingFooter() {
        isLoadingAdded = true;
        add(new ParseObject("produto"));
    }

    public void removeLoadingFooter() {
        isLoadingAdded = false;
        int position = listaProdutos.size() - 1;
        ParseObject item = getItem(position);

        if (item != null) {
            listaProdutos.remove(position);
            notifyItemRemoved(position);
        }
    }

    public ParseObject getItem(int position) {
        return listaProdutos.get(position);
    }

    /*public void clear() {
        isLoadingAdded = false;
        while (getItemCount() > 0) {
            remove(getItem(0));
        }
    }*/

    @SuppressLint("NotifyDataSetChanged")
    public void clear() {

        isLoadingAdded = false;

        listaProdutos.clear();

        notifyDataSetChanged();
    }

    public void remove(ParseObject produto) {
        int position = listaProdutos.indexOf(produto);
        if (position > -1) {
            listaProdutos.remove(position);
            notifyItemRemoved(position);
        }
    }



    public class MeuAnuncioViewHolder extends RecyclerView.ViewHolder{
        MaterialCardView card_view;
        AppCompatImageView imgProduto;
        AppCompatTextView txtTitulo,txtDescricao,txtPreco,txt_status ;
        public MeuAnuncioViewHolder(final View itemView) {
            super(itemView);
            card_view =  itemView.findViewById(R.id.card_view);
            imgProduto =  itemView.findViewById(R.id.imgProduto);
            txtTitulo=  itemView.findViewById(R.id.txtTitulo);
            txtDescricao=  itemView.findViewById(R.id.txtDescricao_meu_anuncio);
            txtPreco =  itemView.findViewById(R.id.txtPreco);
            txt_status =  itemView.findViewById(R.id.txt_status);
        }
    }

    public  class LoadingVH extends RecyclerView.ViewHolder implements View.OnClickListener {
        private ProgressBar mProgressBar;
        private AppCompatImageButton mRetryBtn;
        private AppCompatTextView mErrorTxt;
        private LinearLayoutCompat mErrorLayout;

        public LoadingVH(final View itemView) {
            super(itemView);

            mProgressBar =  itemView.findViewById(R.id.my_loadmore_progress);
            mRetryBtn =  itemView.findViewById(R.id.my_loadmore_retry);
            mErrorTxt = itemView.findViewById(R.id.my_loadmore_errortxt);
            mErrorLayout =  itemView.findViewById(R.id.my_loadmore_errorlayout);

             mRetryBtn.setOnClickListener(this);
             mErrorLayout.setOnClickListener(this);


        }

         @Override
         public void onClick(View view) {
         switch (view.getId()) {
         case R.id.loadmore_retry:
         case R.id.loadmore_errorlayout:

         showRetry(false, null);
         mCallback.retryPageLoad();

         break;
         }

         }

    }

}
