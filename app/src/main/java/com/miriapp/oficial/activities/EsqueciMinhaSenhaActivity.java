package com.miriapp.oficial.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.miriapp.oficial.R;
import com.miriapp.oficial.util.ValidaEmail;
import com.parse.ParseException;
import com.parse.ParseUser;

public class EsqueciMinhaSenhaActivity extends AppCompatActivity {

    private TextInputEditText edtEmail;
    private TextInputLayout lytTxtLoginEmail;
    private MaterialButton btnRecuperarSenha;

    private androidx.appcompat.widget.AppCompatTextView
            textViewRecuperaSenha,
            textViewRecuperaSenha_email,
            txtNaoTemConta,
            txtVoltarLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_esqueci_minha_senha);

        bindViews();
        setupListeners();
    }

    // ─── Bind ────────────────────────────────────────────────────────────────

    private void bindViews() {
        edtEmail                   = findViewById(R.id.txtLoginEmailRecuperaSenha);
        lytTxtLoginEmail           = findViewById(R.id.lytTxtLoginEmail);
        btnRecuperarSenha          = findViewById(R.id.btnRecuperarSenha);
        textViewRecuperaSenha      = findViewById(R.id.textViewRecuperaSenha);
        textViewRecuperaSenha_email = findViewById(R.id.textViewRecuperaSenha_email);
        txtNaoTemConta             = findViewById(R.id.textViewNaoTemConta);
        txtVoltarLogin             = findViewById(R.id.txtVoltarLogin);
    }

    // ─── Listeners ───────────────────────────────────────────────────────────

    private void setupListeners() {

        // Limpa erro ao tocar no campo
        edtEmail.setOnTouchListener((v, event) -> {
            lytTxtLoginEmail.setErrorEnabled(false);
            return false;
        });

        // Botão enviar código
        btnRecuperarSenha.setOnClickListener(v -> enviarRecuperacao());

        // Não tem conta → Cadastro
        txtNaoTemConta.setOnClickListener(v -> {
            startActivity(new Intent(this, CadastroUsuarioActivity.class));
            finish();
        });

        // Voltar para login
        txtVoltarLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    // ─── Lógica de recuperação ───────────────────────────────────────────────

    private void enviarRecuperacao() {
        String email = edtEmail.getText().toString().trim().toLowerCase();

        // Validação
        if (email.isEmpty()) {
            lytTxtLoginEmail.setError("Campo e-mail obrigatório");
            return;
        }
        if (!ValidaEmail.validarEmail(email)) {
            lytTxtLoginEmail.setError("Ops! E-mail inválido");
            return;
        }

        // Loading no botão
        btnRecuperarSenha.setEnabled(false);
        btnRecuperarSenha.setText("Enviando...");

        ParseUser.requestPasswordResetInBackground(email, (ParseException e) -> {
            // Restaura botão
            btnRecuperarSenha.setEnabled(true);
            btnRecuperarSenha.setText("Enviar código");

            if (e == null) {
                onEmailEnviado(email);
            } else {
                onErrroEnvio(e);
            }
        });
    }

    private void onEmailEnviado(String email) {
        // Atualiza textos da tela
        textViewRecuperaSenha.setText(R.string.view_recuperar_senha);
        textViewRecuperaSenha_email.setText(email);

        new MaterialAlertDialogBuilder(this)
                .setTitle("📧 E-mail enviado!")
                .setMessage(
                        "Enviamos um link de recuperação de senha para:\n\n"
                                + email
                                + "\n\nVerifique sua caixa de entrada e também a pasta de spam.")
                .setCancelable(false)
                .setPositiveButton("Ir para login", (dialog, which) -> {
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .show();
    }

    private void onErrroEnvio(ParseException e) {
        String mensagem;

        // Trata os erros mais comuns do Parse
        switch (e.getCode()) {
            case ParseException.EMAIL_NOT_FOUND:
                mensagem = "E-mail não encontrado. Verifique e tente novamente.";
                lytTxtLoginEmail.setError(mensagem);
                break;
            case ParseException.CONNECTION_FAILED:
                mensagem = "Sem conexão. Verifique sua internet e tente novamente.";
                Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
                break;
            default:
                mensagem = "Falha ao enviar e-mail. Tente novamente mais tarde.";
                Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
