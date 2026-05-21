package com.miriapp.oficial.interfaces;

/**
 *  Created by josivan on 5/11/2019.
 */
public interface onSearchListener {
    void onSearch(String query);
    void searchViewOpened();
    void searchViewClosed();
    void onCancelSearch();
    void onPesquisar(String s);
}
