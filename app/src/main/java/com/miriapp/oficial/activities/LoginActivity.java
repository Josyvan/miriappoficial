package com.miriapp.oficial.activities;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.miriapp.oficial.MainActivity;
import com.miriapp.oficial.R;
import com.parse.LogInCallback;
import com.parse.ParseException;
import com.parse.ParseUser;

public class LoginActivity extends AppCompatActivity implements View.OnTouchListener {

    private TextView txtActioCadastrarUsuario, txtActionRecupearSenha;
    EditText edtLogin , edtSenha;
    String userName, pasaword;
    private ProgressDialog progressDialog;
    private MaterialButton btnLogar;
    TextInputLayout lytTxtLoginEmail, lytTxtLoginSenha;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Toolbar toolbar = findViewById(R.id.toolbar_login);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Faça seu login");
        btnLogar = findViewById(R.id.btnLogar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        // toolbar.setNavigationIcon(R.drawable.ic_code_holo_dark);
      //  loginListener  = (LoginListener) getApplication();
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });




        /**
         * Verrifiva se o usuario ja estar logado , se tiver ele passa direto!!
         */
        if(ParseUser.getCurrentUser() != null){
            irDashbboard();
        }
        /**
         * pega as  views  pelo os id
         */
        edtLogin =  findViewById(R.id.txtLoginEmail);
        edtSenha =  findViewById(R.id.txtLoginSenha);
        userName = edtLogin.getText().toString();
        pasaword = edtSenha.getText().toString().trim();

        lytTxtLoginSenha = findViewById(R.id.lytTxtLoginSenha);
        lytTxtLoginEmail = findViewById(R.id.lytTxtLoginEmail);

        edtLogin.setOnTouchListener(this);
        edtSenha.setOnTouchListener(this);

        txtActioCadastrarUsuario= findViewById(R.id.textViewNaoTemConta);
        txtActionRecupearSenha= findViewById(R.id.textViewEsqueciSenha);

        txtActioCadastrarUsuario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
              /**
                Bundle bundle  = ActivityOptionsCompat.makeSceneTransitionAnimation(LoginActivity.this).toBundle();
                Intent intent = new Intent(LoginActivity.this, CadastroUsuarioActivity.class);
                if (Build.VERSION.SDK_INT < 23) {
                    startActivity(intent);
                    finish();
                }else {
                    startActivity(intent, bundle);
                    finish();
                }
               */
                Intent intent = new Intent(LoginActivity.this, CadastroUsuarioActivity.class);
                startActivity(intent);
                finish();
            }
        });
        txtActionRecupearSenha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(LoginActivity.this, EsqueciMinhaSenhaActivity.class);
                startActivity(i);
                finish();
            }
        });

        btnLogar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //btnLogar.setEnabled(false);
                efetuarLogin();

            }
        });

    }
    /**
     * Efetua o login
     */
    private void efetuarLogin(){
      if(!isEmpty()){
          return;
      }
          progressDialog = new ProgressDialog(LoginActivity.this);
          progressDialog.setMessage("Aguarde");
          progressDialog.show();
          ParseUser.logInInBackground(edtLogin.getText().toString().trim(),edtSenha.getText().toString().trim(), new LogInCallback() {
              @Override
              public void done(ParseUser user, ParseException e) {
                  if(e == null){
                      if(user.getBoolean("emailVerified")){
                          // Toast.makeText(LoginActivity.this, "Login efetuado  com Sucesso",Toast.LENGTH_SHORT).show();
                          btnLogar.setEnabled(false);
                         irDashbboard();


                      }else{
                          new AlertDialog.Builder(LoginActivity.this).setMessage("Você precisa confirmar seu email!Por favor, acesse a caixa de entrada ou spam da sua conta de email  ")
                                  .setPositiveButton("ok", new DialogInterface.OnClickListener() {
                                      @Override
                                      public void onClick(DialogInterface dialog, int which) {
                                         // finish();
                                      }
                                  }).show();
                          if(ParseUser.getCurrentUser() != null){
                              ParseUser.logOut();
                          }
                      }

                  }
                  else{
                      if( ParseUser.getCurrentUser() != null){
                          ParseUser.logOut();
                      }
                      btnLogar.setEnabled(true);
                      new AlertDialog.Builder(LoginActivity.this).setMessage("Falha ao efetuar o login "+e.getMessage())
                              .setPositiveButton("ok",null).show();

                  }
                  if(progressDialog != null &&
                          progressDialog.isShowing()){

                      progressDialog.dismiss();
                  }
              }
          });
      }




    private void irDashbboard() {

        Intent intent =
                new Intent(LoginActivity.this,
                        MainActivity.class);

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);

        finish();
    }

    public boolean isEmpty(){
        if(edtLogin.getText().toString().isEmpty()){
            lytTxtLoginEmail.setError("Ops! você não preencheu esse campo");
            return false;
        }
        if(edtSenha.getText().toString().isEmpty()){
            lytTxtLoginSenha.setError("Ops! você não precisa colocar a senha");
            return false;
        }
        return true;
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        int id = v.getId();
        if(id == R.id.txtLoginEmail){
            lytTxtLoginEmail.setErrorEnabled(false);
        }
        if(id ==R.id.txtLoginSenha){
            lytTxtLoginSenha.setErrorEnabled(false);
        }
        return false;
    }
}
