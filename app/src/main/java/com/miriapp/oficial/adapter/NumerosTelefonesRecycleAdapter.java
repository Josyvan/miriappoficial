package com.miriapp.oficial.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.instacart.library.truetime.TrueTime;
import com.miriapp.oficial.R;
import com.miriapp.oficial.util.PaginationAdapterCallback;
import com.parse.ParseObject;

import java.io.Serializable;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;



/**
 * Created by josivan-nt on 03/01/2018.
 */
public class NumerosTelefonesRecycleAdapter extends  RecyclerView.Adapter<RecyclerView.ViewHolder> implements Serializable {

    private static final int ITEM = 0;
    private static final int LOADING = 1;
    private final List<ParseObject> listaTelefones;
    private PaginationAdapterCallback mCallback;
    private String errorMsg;
    private boolean retryPageLoad_tent = false;
    private boolean isLoadingAdded = false;
    private Context context;


    public NumerosTelefonesRecycleAdapter(Context context, AppCompatActivity compatActivity) {
        this.context = context;
        this.mCallback = (PaginationAdapterCallback) compatActivity;
        this.listaTelefones = new ArrayList<>();
    }

    public void showRetry(boolean show, @Nullable String errorMsg) {
        retryPageLoad_tent = show;
        notifyItemChanged(listaTelefones.size() - 1);
        if (errorMsg != null) this.errorMsg = errorMsg;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(final ViewGroup parent, int viewType) {
        RecyclerView.ViewHolder viewHolder = null;
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case ITEM:
                View v = inflater.inflate(R.layout.linha_telefones, parent, false);
                viewHolder = new MeusTelefonesViewHolder(v);
                break;
            case LOADING:
                View v2 = inflater.inflate(R.layout.my_item_progreess, parent, false);
                viewHolder = new LoadingVH(v2);
                break;
        }
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final  int position) {
     //   final ParseObject produto = listaTelefones.get(position);
        switch (getItemViewType(position)){
            case ITEM:
                final ParseObject telefones= listaTelefones.get(position);
                MeusTelefonesViewHolder telefoneVH = (MeusTelefonesViewHolder) holder;
                telefoneVH.txt_numero_telefone.setText(telefones.getString("Telefone"));
                DateFormat dt = new SimpleDateFormat("dd/MM/yyyy");
                telefoneVH.txt_dt_criacao.setText("Adicionado em :".concat(dt.format(telefones.getCreatedAt())));
                String data_da_retirada = dt.format(telefones.getDate("dataDaRetirada")!= null? telefones.getDate("dataDaRetirada"):new Date());
                Calendar c = Calendar.getInstance();
                c.setTime(telefones.getCreatedAt());
               // c.setTime(TrueTime.now());
                c.add(Calendar.DAY_OF_MONTH, +3);
             //   System.out.println("data de criação "+dt.format(telefones.getCreatedAt()));
              //  System.out.println("data três dias depois da criação"+dt.format(c.getTime()));
                String status_disponivel = TrueTime.now().after(c.getTime())?getSituacaoDisponivelParaSaque(telefones.getCreatedAt()): "Em Processamento";
                String situacao = telefones.getBoolean("ValorJaRetirado")?"Retirado".concat(data_da_retirada): status_disponivel;
                telefoneVH.txt_status_telefone.setText(situacao);
                 // se 20 for antes 19  = Disonivel para saque , senão Em processamnento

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
        return listaTelefones == null ? 0 : listaTelefones.size();

    }

    @Override
    public int getItemViewType(int position) {
       // Log.i("MeuLoading",""+position);
        return (position == listaTelefones.size() - 1 && isLoadingAdded) ? LOADING : ITEM;
    }


    public void add(ParseObject telefone) {
        listaTelefones.add(telefone);
        notifyItemInserted(listaTelefones.size() - 1);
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
        add(new ParseObject("ResgataTelefones"));
    }

    public void removeLoadingFooter() {
        isLoadingAdded = false;
        int position = listaTelefones.size() - 1;
        ParseObject item = getItem(position);

        if (item != null) {
            listaTelefones.remove(position);
            notifyItemRemoved(position);
        }
    }

    public ParseObject getItem(int position) {
        return listaTelefones.get(position);
    }

    public void clear() {
        isLoadingAdded = false;
        while (getItemCount() > 0) {
            remove(getItem(0));
        }
    }

    public void remove(ParseObject produto) {
        int position = listaTelefones.indexOf(produto);
        if (position > -1) {
            listaTelefones.remove(position);
            notifyItemRemoved(position);
        }
    }

    public String getSituacaoValorExpirado(Date date_criacao){
        Calendar c = Calendar.getInstance();
        c.setTime(date_criacao);
        c.add(Calendar.DAY_OF_MONTH, +33);
        return TrueTime.now().after(c.getTime())?"Valor Expirado": "Em Processamento" ;
    }
    public String getSituacaoDisponivelParaSaque(Date date_criacao){
        Calendar c = Calendar.getInstance();
        c.setTime(date_criacao);
        c.add(Calendar.DAY_OF_MONTH, +33);
        return TrueTime.now().after(c.getTime())?"Valor Expirado":"Disponível para saque" ;
    }


    public class MeusTelefonesViewHolder extends RecyclerView.ViewHolder{
        TextView txt_numero_telefone,txt_status_telefone,txt_dt_criacao;
        public MeusTelefonesViewHolder(final View itemView) {
            super(itemView);
            txt_numero_telefone = itemView.findViewById(R.id.txt_numero_telefone);
            txt_status_telefone = itemView.findViewById(R.id.txt_status_telefone);
            txt_dt_criacao= itemView.findViewById(R.id.txt_dt_criacao);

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
