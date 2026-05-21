package com.miriapp.oficial.model;


import androidx.appcompat.widget.Toolbar;

public class TransfereToobarListener {
    public  interface onCustomerListenerToobar {
        Toolbar mudarToobar(Toolbar toolbar);
    }
    public static TransfereToobarListener mInstance;
    private onCustomerListenerToobar mListerner;
    private boolean mState;
    private Toolbar toolbar;

    public TransfereToobarListener() {
    }
    public static TransfereToobarListener getInstance(){
        if(mInstance == null){
            mInstance = new TransfereToobarListener();
        }
        return mInstance;
    }
    public void setListener(onCustomerListenerToobar listener){
        mListerner = listener;
    }

     public void setToolbar(Toolbar toolbar){
        this.mListerner.mudarToobar(toolbar);
     }


    public Toolbar getToolbar(){
       return this.mListerner.mudarToobar(toolbar);
    }


}
