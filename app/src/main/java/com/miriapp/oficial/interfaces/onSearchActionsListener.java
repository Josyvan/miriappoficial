package com.miriapp.oficial.interfaces;

/**
 * Created by josivan on 5/11/2019.
 */
public interface onSearchActionsListener {
    void onItemClicked(String item);
    void showProgress(boolean show);
    void onScroll();
    void listEmpty();
    void error(String localizedMessage);
}
