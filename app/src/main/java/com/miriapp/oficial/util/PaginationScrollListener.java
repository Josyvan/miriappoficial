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
        int totalItemCount = layoutManager.getItemCount();//quantidades total de itens nele

        int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();// itens que ja foram visualizados

        if(isLoading()==false &&  isLastPage()==false){
            if(((visibleItemCount+firstVisibleItemPosition) >= totalItemCount) && firstVisibleItemPosition >=0){
                loadMoreItems();
            }
        }

    }


    protected abstract void loadMoreItems();

    public abstract Long getTotalPageCount();

    public abstract boolean isLastPage();

    public abstract boolean isLoading();
}
