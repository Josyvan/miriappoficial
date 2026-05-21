package com.miriapp.oficial.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.miriapp.oficial.R;

public class AtualizarAppActivity extends AppCompatActivity {
    private TextView txt_msg;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_atualizar_app);
        txt_msg = findViewById(R.id.txt_atualizar_app);
        Bundle extras = getIntent().getExtras();
        if(extras != null){
            txt_msg.setText(extras.getString("msg"));
            AlertDialog.Builder alert = new AlertDialog.Builder(this);
            alert.setMessage(extras.getString("msg"));
            alert.setCancelable(false);
            AlertDialog al = alert.create();
            al.show();
        }


    }
}
