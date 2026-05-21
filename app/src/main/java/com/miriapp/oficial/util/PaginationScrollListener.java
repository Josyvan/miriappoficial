package com.miriapp.oficial.util;


import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public abstract  class PaginationScrollListener extends RecyclerView.OnScrollListener {

    LinearLayoutManager layoutManager;

    /**
     * Supporting only LinearLayoutManager for now.
     *
     * @param layoutManager
     */
    public PaginationScrollListener(LinearLayoutManager layoutManager) {
        this.layoutManager = layoutManager;
    }

    @Override
    public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
        super.onScrolled(recyclerView, dx, dy);

        int visibleItemCount = layoutManager.getChildCount(); // quantidades de itens visiveis
     //   Log.i("VisibleItemCount", ""+visibleItemCount);
        int totalItemCount = layoutManager.getItemCount();//quantidades total de itens nele
      //  Log.i("TotaltemCount", ""+totalItemCount);
        int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();// itens que ja foram visualizados
       // Log.i("FisrtVisibleCount", ""+firstVisibleItemPosition);
       // Log.i("isLoading", ""+isLoading());
       // Log.i("isLastPage", ""+isLastPage());
        /**
         if (!isLoading() && !isLastPage()) {
         if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
         && firstVisibleItemPosition >= 0 ) {
         loadMoreItems();
         }
         }
         */
        if(isLoading()==false &&  isLastPage()==false){
         //   Log.i("Dentroe", "Dentro");
            if(((visibleItemCount+firstVisibleItemPosition) >= totalItemCount) && firstVisibleItemPosition >=0){
             //   Log.i("Aja", "Carregou mais itens!");
                loadMoreItems();
            }
        }

    }


    protected abstract void loadMoreItems();

    public abstract Long getTotalPageCount();

    public abstract boolean isLastPage();

    public abstract boolean isLoading();
}
