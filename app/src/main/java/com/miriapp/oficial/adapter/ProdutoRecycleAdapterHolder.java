package com.miriapp.oficial.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import com.facebook.drawee.view.SimpleDraweeView;
import com.miriapp.oficial.R;
import com.miriapp.oficial.activities.DetalhesAnuncioActivity;
import com.miriapp.oficial.util.PaginationAdapterCallback;
import com.parse.ParseFile;
import com.parse.ParseObject;

import java.io.Serializable;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProdutoRecycleAdapterHolder extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements Serializable {
    private static final int ITEM = 0;
    private static final int LOADING = 1;

    private List<ParseObject> objectsProduto ;
    private Context context;
    private boolean isLoadingAdded = false;
    private boolean retryPageLoad = false;

    private PaginationAdapterCallback mCallback;
    private String errorMsg;

    public ProdutoRecycleAdapterHolder(Context context, Fragment fragment)  {
        this.context = context;
        this.mCallback = (PaginationAdapterCallback) fragment;
        objectsProduto = new ArrayList<>();
    }
    public ProdutoRecycleAdapterHolder(Context context) {
        this.context = context;
        this.mCallback = (PaginationAdapterCallback) context;
        objectsProduto = new ArrayList<>();
    }
    public void setList(List<ParseObject> produtos){
        objectsProduto = produtos;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        RecyclerView.ViewHolder viewHolder = null;
        switch (viewType) {
            case ITEM:
                View v = inflater.inflate(R.layout.linha_produto, parent, false);
                viewHolder = new ViewHolderProduto(v);
                break;
            case LOADING:
                View v2 = inflater.inflate(R.layout.item_progress, parent, false);
                viewHolder = new LoadingVH(v2);
                break;
        }
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position)  {
        final ParseObject produto = objectsProduto.get(position);
       int posi = position;
        switch (getItemViewType(position)) {
            case ITEM:
                ViewHolderProduto produtoVH = (ViewHolderProduto) holder;
                Glide.with(context).clear(produtoVH.imgProduto);
                produtoVH.txtTitulo.setText(produto.getString("titulo"));
              //  SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy E HH:mm:ss ",new Locale("pt","BR"));
                SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy  HH:mm ",new Locale("pt","BR"));
                produtoVH.txtDateTime.setText(dtData.format(produto.getCreatedAt()));
                NumberFormat format=NumberFormat.getCurrencyInstance(new Locale("pt","BR"));
                double  preco = produto.getDouble("preco");
                produtoVH.txtPreco.setText(format.format(preco/100));
                ParseFile parseFile = produto.getParseFile("avatar");
                if(parseFile != null){
                    Uri uri = Uri.parse(parseFile.getUrl());

                   /** produtoVH.imgProduto.setController(Fresco.newDraweeControllerBuilder()
                            .setOldController(produtoVH.imgProduto.getController())
                            .setImageRequest(request)
                            .build());   */
                   produtoVH.imgProduto.setImageURI(uri);
                }else{
                    produtoVH.imgProduto.setImageResource(R.drawable.fundo_avatar_2);

                }
                produtoVH.card.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        enviarDadosAnuncio(produto);
                    }
                });
                break;

            case LOADING:

                LoadingVH loadingVH = (LoadingVH) holder;

                if (retryPageLoad) {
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

    private void enviarDadosAnuncio(ParseObject produto) {
        Intent i = new Intent(context, DetalhesAnuncioActivity.class);
        i.putExtra("idProduto", produto.getObjectId());
        i.putExtra("titulo",produto.getString("titulo") );
        i.putExtra("descricao",produto.getString("descricao"));
        NumberFormat format=NumberFormat.getCurrencyInstance(new Locale("pt","BR"));
        double  preco = produto.getDouble("preco");
        i.putExtra("preco", format.format(preco/100));
        i.putExtra("idAnuncio", produto.getString("anuncio"));
        ParseFile fileImg1 = produto.getParseFile("img1");
        if(fileImg1 != null){
            String img1 = fileImg1.getUrl();
            i.putExtra("img1", img1);
        }
        ParseFile fileImg2 = produto.getParseFile("img2");
        if(fileImg2 != null){
            String img2 = fileImg2.getUrl();
            i.putExtra("img2", img2);
        }

        ParseFile fileImg3 = produto.getParseFile("img3");
        if(fileImg3 != null){
            String img3 = fileImg3.getUrl();
            i.putExtra("img3", img3);
        }
        context.startActivity(i);
    }
    // Método de teste

    public   void setfilter(List<ParseObject> list){
        objectsProduto = new ArrayList<>();
        objectsProduto.addAll(list);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
     return objectsProduto == null ? 0 :objectsProduto.size();
    }

    @Override
    public int getItemViewType(int position) {
        return (position == objectsProduto.size() - 1 && isLoadingAdded) ? LOADING : ITEM;
    }
    public void add(ParseObject produto) {
        objectsProduto.add(produto);
        notifyItemInserted(objectsProduto.size() - 1);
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

    public void remove(ParseObject produto) {
        int position = objectsProduto.indexOf(produto);
        if (position > -1) {
            objectsProduto.remove(position);
            notifyItemRemoved(position);
        }
    }

/*    public void clear() {
        isLoadingAdded = false;
        while (getItemCount() > 0) {
            remove(getItem(0));
        }
    }*/

    @SuppressLint("NotifyDataSetChanged")
    public void clear() {

        isLoadingAdded = false;

        objectsProduto.clear();

        notifyDataSetChanged();
    }

    public void addLoadingFooter() {
        isLoadingAdded = true;
        add(new ParseObject("produto"));
    }

    public void removeLoadingFooter() {
        isLoadingAdded = false;

        int position = objectsProduto.size() - 1;
        ParseObject item = getItem(position);

        if (item != null) {
            objectsProduto.remove(position);
            notifyItemRemoved(position);
        }
    }
    public ParseObject getItem(int position) {
        return objectsProduto.get(position);
    }


    public void showRetry(boolean show, @Nullable String errorMsg) {
        retryPageLoad = show;
        notifyItemChanged(objectsProduto.size() - 1);

        if (errorMsg != null) this.errorMsg = errorMsg;
    }


    public   class ViewHolderProduto extends RecyclerView.ViewHolder  {
      //  AppCompatImageView imgProduto;
        SimpleDraweeView imgProduto;
        TextView txtTitulo, txtDateTime;
        TextView txtPreco;
        CardView card;

        public ViewHolderProduto(final View itemView) {
            super(itemView);

            imgProduto =  itemView.findViewById(R.id.imgProduto);
            txtTitulo= itemView.findViewById(R.id.txtTitulo);
            txtPreco =  itemView.findViewById(R.id.txtPreco);
            card = itemView.findViewById(R.id.card_view);
            txtDateTime  = itemView.findViewById(R.id.txt_date_time_produto);

        }

    }


    public  class LoadingVH extends RecyclerView.ViewHolder  implements View.OnClickListener {
        private ProgressBar mProgressBar;
        private ImageButton mRetryBtn;
        private TextView mErrorTxt;
        private LinearLayout mErrorLayout;

        public LoadingVH(final View itemView) {
            super(itemView);

            mProgressBar =  itemView.findViewById(R.id.loadmore_progress);
            mRetryBtn =  itemView.findViewById(R.id.loadmore_retry);
            mErrorTxt = itemView.findViewById(R.id.loadmore_errortxt);
            mErrorLayout =  itemView.findViewById(R.id.loadmore_errorlayout);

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
