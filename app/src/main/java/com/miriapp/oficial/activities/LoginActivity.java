package com.miriapp.oficial.activities;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.miriapp.oficial.MainActivity;
import com.miriapp.oficial.R;

import com.parse.ParseUser;
import com.parse.ParseException;

public class LoginActivity extends AppCompatActivity implements View.OnTouchListener {

    // ── Views ──────────────────────────────────────────────
    private TextInputLayout   lytEmail, lytSenha;
    private TextInputEditText edtEmail, edtSenha;

    private MaterialButton btnEntrar;
    private MaterialButton btnGoogle;   // login social (futuro)

    private TextView txtEsqueci, txtCadastrar;

    private ProgressDialog progressDialog;

    // ──────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Se já está logado, vai direto para o Main
        if (ParseUser.getCurrentUser() != null) {
            irParaMain();
            return;
        }

        bindViews();
        configurarListeners();
    }

    // ── Bind ───────────────────────────────────────────────
    private void bindViews() {
        lytEmail    = findViewById(R.id.lyt_email);
        lytSenha    = findViewById(R.id.lyt_senha);
        edtEmail    = findViewById(R.id.edt_email);
        edtSenha    = findViewById(R.id.edt_senha);
        btnEntrar   = findViewById(R.id.btn_entrar);
        btnGoogle   = findViewById(R.id.btn_google);
        txtEsqueci  = findViewById(R.id.txt_esqueci_senha);
        txtCadastrar = findViewById(R.id.txt_cadastrar);

        // limpa erro ao tocar
        edtEmail.setOnTouchListener(this);
        edtSenha.setOnTouchListener(this);
    }

    // ── Listeners ──────────────────────────────────────────
    private void configurarListeners() {

        btnEntrar.setOnClickListener(v -> efetuarLogin());

        txtEsqueci.setOnClickListener(v -> {
            startActivity(new Intent(this, EsqueciMinhaSenhaActivity.class));
        });

        txtCadastrar.setOnClickListener(v -> {
            startActivity(new Intent(this, CadastroUsuarioActivity.class));
            finish();
        });

        // ── Social login (placeholders) ─────────────────────
        btnGoogle.setOnClickListener(v ->
                mostrarInfo("Login com Google em breve!"));

    }

    // ── Login ──────────────────────────────────────────────
    private void efetuarLogin() {
        if (!validarCampos()) return;

        String email = edtEmail.getText().toString().trim();
        String senha = edtSenha.getText().toString().trim();

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Aguarde…");
        progressDialog.setCancelable(false);
        progressDialog.show();

        ParseUser.logInInBackground(email, senha, (user, e) -> {
            dispensarProgress();

            if (e == null) {
                // Login OK — verifica e-mail confirmado
                if (user.getBoolean("emailVerified")) {
                    btnEntrar.setEnabled(false);
                    irParaMain();
                } else {
                    fazerLogout();
                    new MaterialAlertDialogBuilder(this)
                            .setTitle("E-mail não confirmado")
                            .setMessage("Confirme seu e-mail na caixa de entrada ou spam antes de continuar.")
                            .setPositiveButton("OK", null)
                            .show();
                }
            } else {
                fazerLogout();
                btnEntrar.setEnabled(true);
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Falha no login")
                        .setMessage(mensagemErro(e))
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    // ── Validação ──────────────────────────────────────────
    private boolean validarCampos() {
        boolean ok = true;

        if (edtEmail.getText().toString().trim().isEmpty()) {
            lytEmail.setError("Preencha seu e-mail ou telefone");
            ok = false;
        }
        if (edtSenha.getText().toString().trim().isEmpty()) {
            lytSenha.setError("Preencha sua senha");
            ok = false;
        }
        return ok;
    }

    // ── Helpers ────────────────────────────────────────────
    private void irParaMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void fazerLogout() {
        if (ParseUser.getCurrentUser() != null) ParseUser.logOut();
    }

    private void dispensarProgress() {
        if (progressDialog != null && progressDialog.isShowing())
            progressDialog.dismiss();
    }

    private void mostrarInfo(String msg) {
        new MaterialAlertDialogBuilder(this)
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }

    /** Traduz os códigos de erro mais comuns do Parse */
    private String mensagemErro(ParseException e) {
        switch (e.getCode()) {
            case ParseException.OBJECT_NOT_FOUND:
                return "E-mail ou senha incorretos. Verifique e tente novamente.";
            case ParseException.CONNECTION_FAILED:
                return "Sem conexão com a internet. Verifique sua rede.";
            default:
                return "Erro inesperado: " + e.getMessage();
        }
    }

    // ── OnTouchListener — limpa erros ao digitar ───────────
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        if (v.getId() == R.id.edt_email) lytEmail.setErrorEnabled(false);
        if (v.getId() == R.id.edt_senha) lytSenha.setErrorEnabled(false);
        return false;
    }
}
