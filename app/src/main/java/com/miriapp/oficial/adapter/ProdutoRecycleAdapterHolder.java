package com.miriapp.oficial.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.miriapp.oficial.R;
import com.miriapp.oficial.activities.DetalhesAnuncioActivity;
import com.miriapp.oficial.activities.DetalhesServicoActivity;
import com.miriapp.oficial.util.DateUtils;
import com.miriapp.oficial.util.PaginationAdapterCallback;
import com.parse.ParseFile;
import com.parse.ParseObject;

import java.io.Serializable;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProdutoRecycleAdapterHolder extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements Serializable {

    // ──────────────────────────────────────────────────
    // Tipos de ViewHolder
    // ──────────────────────────────────────────────────
    private static final int ITEM_PRODUTO = 0;
    private static final int LOADING      = 1;
    private static final int ITEM_SERVICO = 2;

    // ──────────────────────────────────────────────────
    // Campos
    // ──────────────────────────────────────────────────
    private List<ParseObject>         objectsProduto;
    private Context                   context;
    private boolean                   isLoadingAdded = false;
    private boolean                   retryPageLoad  = false;
    private PaginationAdapterCallback mCallback;
    private String                    errorMsg;

    // ──────────────────────────────────────────────────
    // Construtores
    // ──────────────────────────────────────────────────
    public ProdutoRecycleAdapterHolder(Context context, Fragment fragment) {
        this.context   = context;
        this.mCallback = (PaginationAdapterCallback) fragment;
        objectsProduto = new ArrayList<>();
        setHasStableIds(true);
    }

    public ProdutoRecycleAdapterHolder(Context context) {
        this.context   = context;
        this.mCallback = (PaginationAdapterCallback) context;
        objectsProduto = new ArrayList<>();
        setHasStableIds(true);
    }

    // ──────────────────────────────────────────────────
    // getItemViewType
    // ──────────────────────────────────────────────────
    @Override
    public int getItemViewType(int position) {
        if (position == objectsProduto.size() - 1 && isLoadingAdded) {
            return LOADING;
        }

        ParseObject item    = objectsProduto.get(position);
        ParseObject anuncio = item.getParseObject("anuncio");
        String tipo         = (anuncio != null) ? anuncio.getString("tipo") : "produto";

        return "servico".equals(tipo) ? ITEM_SERVICO : ITEM_PRODUTO;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    // ──────────────────────────────────────────────────
    // onCreateViewHolder
    // ──────────────────────────────────────────────────
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case ITEM_SERVICO:
                View vs = inflater.inflate(R.layout.linha_servico, parent, false);
                return new ViewHolderServico(vs);
            case LOADING:
                View vl = inflater.inflate(R.layout.item_progress, parent, false);
                return new LoadingVH(vl);
            case ITEM_PRODUTO:
            default:
                View vp = inflater.inflate(R.layout.linha_produto, parent, false);
                return new ViewHolderProduto(vp);
        }
    }

    // ──────────────────────────────────────────────────
    // onBindViewHolder
    // ──────────────────────────────────────────────────
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        final ParseObject item = objectsProduto.get(position);

        switch (getItemViewType(position)) {

            // ────────────────────────
            // PRODUTO
            // ────────────────────────
            case ITEM_PRODUTO:
                ViewHolderProduto produtoVH = (ViewHolderProduto) holder;

                produtoVH.imgProduto.setImageURI((Uri) null);
                produtoVH.txtTitulo.setText(item.getString("titulo"));

                // ← Tempo relativo
                produtoVH.txtDateTime.setText(
                        DateUtils.tempoRelativo(item.getCreatedAt())
                );

                NumberFormat fmtProduto = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                produtoVH.txtPreco.setText(
                        fmtProduto.format(item.getDouble("preco") / 100)
                );

                ParseFile fotoProduto = item.getParseFile("avatar");

                if (fotoProduto != null) {

                    Glide.with(context)
                            .load(fotoProduto.getUrl())
                            .placeholder(R.drawable.fundo_avatar_2)
                            .error(R.drawable.fundo_avatar_2)
                            .centerCrop()
                            .into(produtoVH.imgProduto);

                } else {

                    produtoVH.imgProduto.setImageResource(R.drawable.fundo_avatar_2);

                }

                produtoVH.card.setOnClickListener(v -> enviarDadosProduto(item));
                break;

            // ────────────────────────
            // SERVIÇO
            // ────────────────────────
            case ITEM_SERVICO:
                ViewHolderServico servicoVH = (ViewHolderServico) holder;
                servicoVH.txtTituloServico.setText(item.getString("titulo"));

                // 🐛 CORREÇÃO: o campo é salvo como "Categoria" (C maiúsculo,
                // ver FragmentAnunciar.java), mas aqui líamos "categoria"
                // minúsculo. Parse é case-sensitive nos nomes de campo, então
                // isso sempre voltava null — só o(s) anúncio(s) antigo(s),
                // salvos antes dessa padronização, ainda tinham o campo em
                // minúsculo e por isso mostravam a badge.
                String categoria = item.getString("Categoria");
                servicoVH.txtCategoriaServico.setText(categoria != null ? categoria : "");

                String modalidade = item.getString("modalidade");
                servicoVH.txtModalidade.setText(modalidade != null ? modalidade : "");

                NumberFormat fmtServico = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                servicoVH.txtPrecoServico.setText(
                        fmtServico.format(item.getDouble("preco") / 100)
                );

                // ← Tempo relativo
                servicoVH.txtDataServico.setText(
                        DateUtils.tempoRelativo(item.getCreatedAt())
                );

                ParseFile fotoServico = item.getParseFile("avatar");

                if (fotoServico != null) {

                    Glide.with(context)
                            .load(fotoServico.getUrl())
                            .placeholder(R.drawable.fundo_avatar_2)
                            .error(R.drawable.fundo_avatar_2)
                            .centerCrop()
                            .into(servicoVH.imgServico);

                } else {

                    servicoVH.imgServico.setImageResource(R.drawable.fundo_avatar_2);

                }

                servicoVH.cardServico.setOnClickListener(v -> enviarDadosServico(item));
                break;

            // ────────────────────────
            // LOADING / RETRY
            // ────────────────────────
            case LOADING:
                LoadingVH loadingVH = (LoadingVH) holder;
                if (retryPageLoad) {
                    loadingVH.mErrorLayout.setVisibility(View.VISIBLE);
                    loadingVH.mProgressBar.setVisibility(View.GONE);
                    loadingVH.mErrorTxt.setText(
                            errorMsg != null ? errorMsg : context.getString(R.string.error_msg_unknown)
                    );
                } else {
                    loadingVH.mErrorLayout.setVisibility(View.GONE);
                    loadingVH.mProgressBar.setVisibility(View.VISIBLE);
                }
                break;
        }
    }

    // ──────────────────────────────────────────────────
    // Navegação — Produto
    // ──────────────────────────────────────────────────
    private void enviarDadosProduto(ParseObject produto) {
        Intent i = new Intent(context, DetalhesAnuncioActivity.class);
        i.putExtra("idProduto", produto.getObjectId());
        i.putExtra("titulo",    produto.getString("titulo"));
        i.putExtra("descricao", produto.getString("descricao"));

        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        i.putExtra("preco", format.format(produto.getDouble("preco") / 100));

        ParseObject anuncio = produto.getParseObject("anuncio");
        if (anuncio != null) {
            i.putExtra("idAnuncio", anuncio.getObjectId());
        }

        anexarImagens(i, produto);
        context.startActivity(i);
    }

    // ──────────────────────────────────────────────────
    // Navegação — Serviço
    // ──────────────────────────────────────────────────
    private void enviarDadosServico(ParseObject servico) {
        Intent i = new Intent(context, DetalhesServicoActivity.class);
        i.putExtra("idServico",       servico.getObjectId());
        i.putExtra("titulo",          servico.getString("titulo"));
        i.putExtra("descricao",       servico.getString("descricao"));
        i.putExtra("categoria",       servico.getString("Categoria")); // 🐛 campo é "Categoria" (C maiúsculo)
        i.putExtra("modalidade",      servico.getString("modalidade"));
        i.putExtra("tempoEstimado",   servico.getString("tempoEstimado"));
        i.putExtra("disponibilidade", servico.getString("disponibilidade"));

        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        i.putExtra("preco", format.format(servico.getDouble("preco") / 100));

        ParseObject anuncio = servico.getParseObject("anuncio");
        if (anuncio != null) {
            i.putExtra("idAnuncio", anuncio.getObjectId());
        }

        anexarImagens(i, servico);
        context.startActivity(i);
    }

    // ──────────────────────────────────────────────────
    // Anexa img1, img2, img3 ao Intent
    // ──────────────────────────────────────────────────
    private void anexarImagens(Intent intent, ParseObject objeto) {
        String[] campos = {"img1", "img2", "img3"};
        for (String campo : campos) {
            ParseFile file = objeto.getParseFile(campo);
            if (file != null) intent.putExtra(campo, file.getUrl());
        }
    }

    // ──────────────────────────────────────────────────
    // Utilitários da lista
    // ──────────────────────────────────────────────────
    public void setList(List<ParseObject> produtos) {
        objectsProduto = produtos;
    }

    public void setfilter(List<ParseObject> list) {
        objectsProduto = new ArrayList<>();
        objectsProduto.addAll(list);
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return objectsProduto == null ? 0 : objectsProduto.size();
    }

    public void add(ParseObject produto) {
        objectsProduto.add(produto);
        notifyItemInserted(objectsProduto.size() - 1);
    }

    public void addAll(List<ParseObject> parseList) {
        for (ParseObject parseObject : parseList) {
            add(parseObject);
        }
    }

    public void remove(ParseObject produto) {
        int position = objectsProduto.indexOf(produto);
        if (position > -1) {
            objectsProduto.remove(position);
            notifyItemRemoved(position);
        }
    }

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
        if (position >= 0) {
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

    // ──────────────────────────────────────────────────
    // ViewHolder — Produto
    // ──────────────────────────────────────────────────
    public class ViewHolderProduto extends RecyclerView.ViewHolder {
        ImageView imgProduto;
        TextView         txtTitulo, txtDateTime, txtPreco;
        CardView         card;

        public ViewHolderProduto(View itemView) {
            super(itemView);
            imgProduto  = itemView.findViewById(R.id.imgProduto);
            txtTitulo   = itemView.findViewById(R.id.txtTitulo);
            txtPreco    = itemView.findViewById(R.id.txtPreco);
            card        = itemView.findViewById(R.id.card_view);
            txtDateTime = itemView.findViewById(R.id.txt_date_time_produto);
        }
    }

    // ──────────────────────────────────────────────────
    // ViewHolder — Serviço
    // ──────────────────────────────────────────────────
    public class ViewHolderServico extends RecyclerView.ViewHolder {
        ImageView imgServico;
        TextView         txtTituloServico, txtCategoriaServico,
                txtModalidade, txtPrecoServico, txtDataServico;
        CardView         cardServico;

        public ViewHolderServico(View itemView) {
            super(itemView);
            imgServico          = itemView.findViewById(R.id.imgServico);
            txtTituloServico    = itemView.findViewById(R.id.txtTituloServico);
            txtCategoriaServico = itemView.findViewById(R.id.txtCategoriaServico);
            txtModalidade       = itemView.findViewById(R.id.txtModalidade);
            txtPrecoServico     = itemView.findViewById(R.id.txtPrecoServico);
            txtDataServico      = itemView.findViewById(R.id.txtDataServico);
            cardServico         = itemView.findViewById(R.id.card_view_servico);
        }
    }

    // ──────────────────────────────────────────────────
    // ViewHolder — Loading / Retry
    // ──────────────────────────────────────────────────
    public class LoadingVH extends RecyclerView.ViewHolder implements View.OnClickListener {
        private ProgressBar  mProgressBar;
        private ImageButton  mRetryBtn;
        private TextView     mErrorTxt;
        private LinearLayout mErrorLayout;

        public LoadingVH(View itemView) {
            super(itemView);
            mProgressBar = itemView.findViewById(R.id.loadmore_progress);
            mRetryBtn    = itemView.findViewById(R.id.loadmore_retry);
            mErrorTxt    = itemView.findViewById(R.id.loadmore_errortxt);
            mErrorLayout = itemView.findViewById(R.id.loadmore_errorlayout);
            mRetryBtn.setOnClickListener(this);
            mErrorLayout.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (view.getId() == R.id.loadmore_retry
                    || view.getId() == R.id.loadmore_errorlayout) {
                showRetry(false, null);
                mCallback.retryPageLoad();
            }
        }
    }
}