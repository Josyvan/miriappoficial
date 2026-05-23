package com.miriapp.oficial.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;

import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.miriapp.oficial.R;
import com.miriapp.oficial.util.ValidaEmail;
import com.parse.ParseException;
import com.parse.ParseUser;
import com.parse.RequestPasswordResetCallback;

public class EsqueciMinhaSenhaActivity extends AppCompatActivity {

    private EditText emailRecuperaSenha;
    private Button btnRecuperaSnha;
    private TextView textViewRecuperarSenha, txtNaoTemConta, textViewRecuperaSenha_email;
    private ProgressDialog progressDialog;
     TextInputLayout lytTxtLoginEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_esqueci_minha_senha);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar_esqueci_minha_senha);
      setSupportActionBar(toolbar);
    //  estes codegos camão o botão home Botao Home
    getSupportActionBar().setHomeButtonEnabled(true);
    getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    getSupportActionBar().setTitle("Recuperar Senha");

    emailRecuperaSenha =  findViewById(R.id.txtLoginEmailRecuperaSenha);
    btnRecuperaSnha =  findViewById(R.id.btnRecuperarSenha);
    textViewRecuperarSenha=  findViewById(R.id.textViewRecuperaSenha);
    txtNaoTemConta = findViewById(R.id.textViewNaoTemConta);
        lytTxtLoginEmail = findViewById(R.id.lytTxtLoginEmail);
        textViewRecuperaSenha_email = findViewById(R.id.textViewRecuperaSenha_email);
        emailRecuperaSenha.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                lytTxtLoginEmail.setErrorEnabled(false);
                return false;
            }
        });
        btnRecuperaSnha.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View view) {

            if(!ValidaEmail.validarEmail(emailRecuperaSenha.getText().toString().toLowerCase())){
                lytTxtLoginEmail.setError("Ops! Campo vazio ou email inválido");
                return;
            }else {
                progressDialog = new ProgressDialog(EsqueciMinhaSenhaActivity.this);
                progressDialog.setMessage("Enviando email de recuperação...");
                progressDialog.show();
                // Toast.makeText(EsqueciSenhaActivity.this,"Email certo!!", Toast.LENGTH_LONG).show(); }
                ParseUser.requestPasswordResetInBackground(emailRecuperaSenha.getText().toString().toLowerCase(), new RequestPasswordResetCallback() {
                    public void done(ParseException e) {
                        if (e == null) {
                            textViewRecuperarSenha.setText(R.string.view_recuperar_senha);
                            textViewRecuperaSenha_email.setText(emailRecuperaSenha.getText().toString());
                            new MaterialAlertDialogBuilder(
                                    EsqueciMinhaSenhaActivity.this)

                                    .setTitle("Email enviado")

                                    .setMessage(
                                            "Enviamos um link de recuperação de senha para:\n\n"
                                                    + emailRecuperaSenha
                                                    .getText()
                                                    .toString()

                                                    + "\n\nVerifique sua caixa de entrada e também a pasta de spam.")

                                    .setCancelable(false)

                                    .setPositiveButton(
                                            "Ir para login",
                                            (dialog, which) -> {

                                                Intent i =
                                                        new Intent(
                                                                EsqueciMinhaSenhaActivity.this,
                                                                LoginActivity.class);

                                                startActivity(i);

                                                finish();
                                            })

                                    .show();

                        } else {
                            // Something went wrong. Look at the ParseException to see what's up.
                            Toast.makeText(EsqueciMinhaSenhaActivity.this, "falha ao recupera senha" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                        if(progressDialog != null &&
                                progressDialog.isShowing()){
                            progressDialog.dismiss();
                        }
                    }
                });
            }

        }
    });
        txtNaoTemConta.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            Intent i = new Intent(EsqueciMinhaSenhaActivity.this, CadastroUsuarioActivity.class);
            startActivity(i);
            finish();
        }
    });



}

    @Override
    public void onBackPressed() {
      //  finish();
        super.onBackPressed();
    }
}
