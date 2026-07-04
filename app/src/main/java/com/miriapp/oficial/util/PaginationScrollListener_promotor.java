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
        int totalItemCount = layoutManager.getItemCount();//quantidades total de itens nele

        if(!isLoading() &&  !isLastPage()){
         if(totalItemCount >0){
            loadMoreItems();
         }

        }

    }


    protected abstract void loadMoreItems();

    public abstract boolean isLastPage();

    public abstract boolean isLoading();
}
