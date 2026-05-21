package com.miriapp.oficial.model;

public class CustomListener {
    public  interface  onCustomerListener{
        void stateChanged();
    }
    public static CustomListener mInstance;
    private onCustomerListener mListerner;
    private boolean mState;

    public CustomListener() {
    }
    public static CustomListener getInstance(){
        if(mInstance == null){
            mInstance = new CustomListener();
        }
        return mInstance;
    }
    public void setListener(onCustomerListener listener){
        mListerner = listener;
    }
    public void changedState(boolean mstate){
        if(mListerner != null){
            mstate = mState;
            notifyStateChanged();
        }
    }

    public  boolean getState(){
        return mState;
    }

    private void notifyStateChanged() {
        mListerner.stateChanged();
    }


}
