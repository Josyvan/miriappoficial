package com.miriapp.oficial.util;


import androidx.recyclerview.widget.RecyclerView;

public abstract  class PaginationScrollListener_promotor extends RecyclerView.OnScrollListener {

    RecyclerView.LayoutManager layoutManager;

    /**
     * Supporting only LinearLayoutManager for now.
     *
     * @param layoutManager
     */
    public PaginationScrollListener_promotor(RecyclerView.LayoutManager layoutManager) {
        this.layoutManager = layoutManager;
    }

    @Override
    public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
        super.onScrolled(recyclerView, dx, dy);

        int visibleItemCount = layoutManager.getChildCount(); // quantidades de itens visiveis
     //   Log.i("VisibleItemCount", ""+visibleItemCount);
        int totalItemCount = layoutManager.getItemCount();//quantidades total de itens nele
      //  Log.i("TotaltemCount", ""+totalItemCount);
      //  int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();// itens que ja foram visualizados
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


      /***  System.out.println("Fora quantidade" + visibleItemCount);
        System.out.println("Fora total " + totalItemCount);
        System.out.println("Fora metodoIsLoadins  ==" + isLoading());
        System.out.println("Fora metodoIsLastPagina ==" + isLastPage());  */
        if(!isLoading() &&  !isLastPage()){
         if(totalItemCount >0){
            loadMoreItems();
           //  System.out.println("Fora dentro" + totalItemCount);
         }

        }

    }


    protected abstract void loadMoreItems();

    public abstract boolean isLastPage();

    public abstract boolean isLoading();
}
