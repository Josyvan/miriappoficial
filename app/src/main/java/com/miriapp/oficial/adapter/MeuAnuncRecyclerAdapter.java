package com.miriapp.oficial.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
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

import com.google.android.material.card.MaterialCardView;
import com.miriapp.oficial.R;
import com.miriapp.oficial.activities.MeuDetalheAnuncioActivity;
import com.miriapp.oficial.activities.MeuDetalheServicoActivity;
import com.miriapp.oficial.util.PaginationAdapterCallback;
import com.miriapp.oficial.util.TimeUtils;
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.squareup.picasso.Picasso;

import java.io.Serializable;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MeuAnuncRecyclerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> implements Serializable {

    private static final int ITEM    = 0;
    private static final int LOADING = 1;

    private final List<ParseObject> listaProdutos;
    private final PaginationAdapterCallback mCallback;
    private String  errorMsg;
    private boolean retryPageLoad_tent = false;
    private boolean isLoadingAdded     = false;
    private final Context context;

    public MeuAnuncRecyclerAdapter(Context context, AppCompatActivity compatActivity) {
        this.context      = context;
        this.mCallback    = (PaginationAdapterCallback) compatActivity;
        this.listaProdutos = new ArrayList<>();
    }

    // ─── showRetry ───────────────────────────────────
    public void showRetry(boolean show, @Nullable String errorMsg) {
        retryPageLoad_tent = show;
        notifyItemChanged(listaProdutos.size() - 1);
        if (errorMsg != null) this.errorMsg = errorMsg;
    }

    // ─── onCreateViewHolder ──────────────────────────
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == ITEM) {
            View v = inflater.inflate(R.layout.linha_produto_meu_anuncio, parent, false);
            return new MeuAnuncioViewHolder(v);
        } else {
            View v = inflater.inflate(R.layout.my_item_progreess, parent, false);
            return new LoadingVH(v);
        }
    }

    // ─── onBindViewHolder ────────────────────────────
    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        switch (getItemViewType(position)) {

            case ITEM:
                final ParseObject produto = listaProdutos.get(position);
                MeuAnuncioViewHolder produtoVH = (MeuAnuncioViewHolder) holder;

                // ── Textos básicos ────────────────────
                produtoVH.txtTitulo.setText(produto.getString("titulo"));
                produtoVH.txtDescricao.setText(produto.getString("descricao"));

                NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                double preco = produto.getDouble("preco");
                produtoVH.txtPreco.setText(format.format(preco / 100));

                // ── Status ────────────────────────────
                // 🐛 CORREÇÃO: o campo "status" só vira "expirado" quando algo no
                // servidor atualiza esse valor. Se essa atualização não rodar (ou
                // atrasar), o anúncio já passou da data de expiração mas continua
                // marcado como "veiculando" — e por isso o botão "Republicar"
                // nunca aparecia. Agora calculamos a expiração comparando a data
                // atual com "dataExpiracao", em vez de confiar só no texto salvo.
                String statusSalvo = produto.getString("status");
                Date dataExpiracaoProduto = produto.getDate("dataExpiracao");
                boolean statusExpirado = "expirado".equals(statusSalvo)
                        || ("veiculando".equals(statusSalvo)
                        && dataExpiracaoProduto != null
                        && dataExpiracaoProduto.before(TimeUtils.agora()));
                final String status = statusExpirado ? "expirado" : statusSalvo;
                // 🔍 LOG TEMPORÁRIO — remover depois de confirmar a causa.

                if ("analisar".equals(status)) {
                    produtoVH.txt_status.setText("Em análise");
                    produtoVH.txt_status.setTextColor(
                            context.getResources().getColor(R.color.placeholder_grey));
                } else if ("veiculando".equals(status)) {
                    produtoVH.txt_status.setText("Veiculando");
                    produtoVH.txt_status.setTextColor(
                            context.getResources().getColor(R.color.primarygreen));
                } else if ("expirado".equals(status)) {
                    produtoVH.txt_status.setText("Expirado");
                    produtoVH.txt_status.setTextColor(
                            context.getResources().getColor(android.R.color.holo_red_dark));
                } else {
                    produtoVH.txt_status.setText("Pausado");
                    produtoVH.txt_status.setTextColor(
                            context.getResources().getColor(R.color.placeholder_grey));
                }

                // ── Avatar (thumbnail) ────────────────
                // 🐛 CORREÇÃO: o RecyclerView reaproveita (recicla) as views dos
                // cards. Antes, quando o item não tinha "avatar" (caso comum de
                // serviços sem foto), o código simplesmente não fazia nada com a
                // ImageView — que ficava com a foto do item anterior que estava
                // reciclado nessa mesma view. É por isso que a foto de um produto
                // "vazava" para o card de outro, e por isso apareciam fotos de
                // produto na aba de serviços sem foto.
                // Agora SEMPRE cancelamos qualquer carregamento pendente da view e
                // definimos explicitamente um placeholder quando não há avatar.
                Picasso.get().cancelRequest(produtoVH.imgProduto);
                ParseFile avatar = produto.getParseFile("avatar");
                String url = (avatar != null) ? avatar.getUrl() : null;
                if (url != null && !url.trim().isEmpty()) {
                    Picasso.get()
                            .load(url)
                            .resize(72, 72)
                            .centerCrop()
                            .placeholder(R.color.placeholder_grey)
                            .into(produtoVH.imgProduto);
                } else {
                    // Sem foto: limpa a view e mostra o placeholder, em vez de
                    // deixar a imagem reciclada do item anterior.
                    produtoVH.imgProduto.setImageResource(R.color.placeholder_grey);
                }

                // ── Click ─────────────────────────────
                produtoVH.card_view.setOnClickListener(view -> {

                    ParseObject anuncio = produto.getParseObject("anuncio");

                    String tipo = "produto";
                    if (anuncio != null && anuncio.getString("tipo") != null) {
                        tipo = anuncio.getString("tipo");
                    }

                    Class<?> targetActivity = "servico".equals(tipo)
                            ? MeuDetalheServicoActivity.class
                            : MeuDetalheAnuncioActivity.class;

                    Intent i = new Intent(context, targetActivity);

                    // ── Dados básicos ─────────────────
                    i.putExtra("titulo",    produto.getString("titulo"));
                    i.putExtra("descricao", produto.getString("descricao"));
                    // usa o status já corrigido (considera dataExpiracao), não o
                    // valor bruto salvo no banco, para o botão "Republicar"
                    // aparecer corretamente na tela de detalhes.
                    i.putExtra("status",    status);
                    i.putExtra("tipo",      tipo);

                    NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
                    double p = produto.getDouble("preco");
                    i.putExtra("preco", fmt.format(p / 100));

                    // ── Datas ─────────────────────────
                    if (produto.getCreatedAt() != null)
                        i.putExtra("createdAt", produto.getCreatedAt().getTime());

                    Date dataExpiracao = produto.getDate("dataExpiracao");
                    if (dataExpiracao != null)
                        i.putExtra("dataExpiracao", dataExpiracao.getTime());

                    // ── ID do anúncio ─────────────────
                    if (anuncio != null)
                        i.putExtra("idAnuncio", anuncio.getObjectId());

                    // ✅ CORREÇÃO: "produto" é a chave lida por AMBAS as Activities
                    i.putExtra("produto", produto.getObjectId());
                    if (!"servico".equals(tipo)) {
                        i.putExtra("idProdutoImagem", produto.getObjectId());
                    }

                    // ── Imagens ───────────────────────
                    ParseFile f1 = produto.getParseFile("img1");
                    if (f1 != null) i.putExtra("img1", f1.getUrl());
                    ParseFile f2 = produto.getParseFile("img2");
                    if (f2 != null) i.putExtra("img2", f2.getUrl());
                    ParseFile f3 = produto.getParseFile("img3");
                    if (f3 != null) i.putExtra("img3", f3.getUrl());

                    ((AppCompatActivity) context).startActivityForResult(i, 1001);
                });

                break;

            case LOADING:
                LoadingVH loadingVH = (LoadingVH) holder;
                if (retryPageLoad_tent) {
                    loadingVH.mErrorLayout.setVisibility(View.VISIBLE);
                    loadingVH.mProgressBar.setVisibility(View.GONE);
                    loadingVH.mErrorTxt.setText(
                            errorMsg != null ? errorMsg : context.getString(R.string.error_msg_unknown));
                } else {
                    loadingVH.mErrorLayout.setVisibility(View.GONE);
                    loadingVH.mProgressBar.setVisibility(View.VISIBLE);
                }
                break;
        }
    }

    // ─── Helpers ─────────────────────────────────────
    @Override
    public int getItemCount() {
        return listaProdutos == null ? 0 : listaProdutos.size();
    }

    @Override
    public int getItemViewType(int position) {
        return (position == listaProdutos.size() - 1 && isLoadingAdded) ? LOADING : ITEM;
    }

    public void add(ParseObject produto) {
        listaProdutos.add(produto);
        notifyItemInserted(listaProdutos.size() - 1);
    }

    public void addAll(List<ParseObject> parseList) {
        for (ParseObject parseObject : parseList) {
            add(parseObject);
        }
    }

    public void addLoadingFooter() {
        isLoadingAdded = true;
        add(new ParseObject("produto"));
    }

    public void removeLoadingFooter() {
        isLoadingAdded = false;
        int position = listaProdutos.size() - 1;
        if (position >= 0) {
            listaProdutos.remove(position);
            notifyItemRemoved(position);
        }
    }

    public ParseObject getItem(int position) {
        return listaProdutos.get(position);
    }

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

    // ─── ViewHolders ─────────────────────────────────
    public class MeuAnuncioViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView    card_view;
        AppCompatImageView  imgProduto;
        AppCompatTextView   txtTitulo, txtDescricao, txtPreco, txt_status;

        public MeuAnuncioViewHolder(View itemView) {
            super(itemView);
            card_view    = itemView.findViewById(R.id.card_view);
            imgProduto   = itemView.findViewById(R.id.imgProduto);
            txtTitulo    = itemView.findViewById(R.id.txtTitulo);
            txtDescricao = itemView.findViewById(R.id.txtDescricao_meu_anuncio);
            txtPreco     = itemView.findViewById(R.id.txtPreco);
            txt_status   = itemView.findViewById(R.id.txt_status);
        }
    }

    public class LoadingVH extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final ProgressBar          mProgressBar;
        private final AppCompatImageButton mRetryBtn;
        private final AppCompatTextView    mErrorTxt;
        private final LinearLayoutCompat   mErrorLayout;

        public LoadingVH(View itemView) {
            super(itemView);
            mProgressBar = itemView.findViewById(R.id.my_loadmore_progress);
            mRetryBtn    = itemView.findViewById(R.id.my_loadmore_retry);
            mErrorTxt    = itemView.findViewById(R.id.my_loadmore_errortxt);
            mErrorLayout = itemView.findViewById(R.id.my_loadmore_errorlayout);

            mRetryBtn.setOnClickListener(this);
            mErrorLayout.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            int id = view.getId();
            if (id == R.id.my_loadmore_retry || id == R.id.my_loadmore_errorlayout) {
                showRetry(false, null);
                mCallback.retryPageLoad();
            }
        }
    }
}