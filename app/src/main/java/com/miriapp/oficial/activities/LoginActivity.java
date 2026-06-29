package com.miriapp.oficial.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.credentials.exceptions.NoCredentialException;

import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.miriapp.oficial.MainActivity;
import com.miriapp.oficial.R;
import com.miriapp.oficial.util.Key;

import com.parse.ParseUser;
import com.parse.ParseException;

import com.parse.boltsinternal.Continuation;
import com.parse.boltsinternal.Task;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LoginActivity extends AppCompatActivity implements View.OnTouchListener {

    // ── Views ──────────────────────────────────────────────
    private TextInputLayout   lytEmail, lytSenha;
    private TextInputEditText edtEmail, edtSenha;

    private MaterialButton btnEntrar;
    private MaterialButton btnGoogle;   // login social com Google

    private TextView txtEsqueci, txtCadastrar;

    private ProgressDialog progressDialog;

    // ── Login com Google ───────────────────────────────────
    private CredentialManager credentialManager;
    private final java.util.concurrent.ExecutorService credentialExecutor =
            java.util.concurrent.Executors.newSingleThreadExecutor();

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

        credentialManager = CredentialManager.create(this);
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

        // ── Social login ─────────────────────────────────────
        btnGoogle.setOnClickListener(v -> efetuarLoginGoogle());

    }

    // ── Login com Google ─────────────────────────────────────
    private void efetuarLoginGoogle() {
        btnGoogle.setEnabled(false);

        String nonce = gerarNonce();

        GetSignInWithGoogleOption signInOption =
                new GetSignInWithGoogleOption.Builder(Key.Constante.GOOGLE_WEB_CLIENT_ID)
                        .setNonce(nonce)
                        .build();

        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build();

        credentialManager.getCredentialAsync(
                this,
                request,
                new CancellationSignal(),
                credentialExecutor,
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse response) {
                        runOnUiThread(() -> tratarCredencialGoogle(response));
                    }

                    @Override
                    public void onError(GetCredentialException e) {
                        runOnUiThread(() -> {
                            btnGoogle.setEnabled(true);
                            Log.e("LOGIN_GOOGLE", "Falha ao obter credencial", e);
                            mostrarInfo(mensagemErroCredencial(e));
                        });
                    }
                }
        );
    }

    private void tratarCredencialGoogle(GetCredentialResponse response) {
        Credential credential = response.getCredential();

        if (!(credential instanceof CustomCredential)
                || !GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credential.getType())) {
            btnGoogle.setEnabled(true);
            mostrarInfo("Não foi possível reconhecer a credencial do Google.");
            return;
        }

        try {
            GoogleIdTokenCredential googleIdTokenCredential =
                    GoogleIdTokenCredential.createFrom(((CustomCredential) credential).getData());

            logarNoParseComGoogle(googleIdTokenCredential);

        } catch (RuntimeException e) {
            btnGoogle.setEnabled(true);
            Log.e("LOGIN_GOOGLE", "Token do Google inválido", e);
            mostrarInfo("Não foi possível validar sua conta Google. Tente novamente.");
        }
    }

    private void logarNoParseComGoogle(GoogleIdTokenCredential googleIdTokenCredential) {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Conectando com Google…");
        progressDialog.setCancelable(false);
        progressDialog.show();

        String idToken = googleIdTokenCredential.getIdToken();
        org.json.JSONObject payload = decodificarPayloadDoIdToken(idToken);
        String googleUserId = payload != null ? payload.optString("sub", null) : null;

        if (googleUserId == null) {
            dispensarProgress();
            btnGoogle.setEnabled(true);
            mostrarInfo("Não foi possível validar sua conta Google. Tente novamente.");
            return;
        }

        Map<String, String> authData = new HashMap<>();
        authData.put("id", googleUserId);
        authData.put("id_token", idToken);

        ParseUser.logInWithInBackground("google", authData)
                .continueWith(new Continuation<ParseUser, Object>() {
                    @Override
                    public Object then(Task<ParseUser> task) {
                        runOnUiThread(() -> {
                            dispensarProgress();
                            btnGoogle.setEnabled(true);

                            if (task.isFaulted()) {
                                Exception erro = task.getError();
                                Log.e("LOGIN_GOOGLE", "Falha ao logar no Parse", erro);
                                String msg = (erro instanceof ParseException)
                                        ? mensagemErro((ParseException) erro)
                                        : "Erro inesperado: " + erro.getMessage();
                                new MaterialAlertDialogBuilder(LoginActivity.this)
                                        .setTitle("Falha no login")
                                        .setMessage(msg)
                                        .setPositiveButton("OK", null)
                                        .show();
                                return;
                            }

                            if (task.isCancelled()) {
                                return; // login cancelado, nada a fazer
                            }

                            completarPerfilSeNovoUsuario(task.getResult(), googleIdTokenCredential);
                        });
                        return null;
                    }
                });
    }

    /** Decodifica o payload do JWT (idToken do Google) e devolve um JSONObject com os
     *  claims (sub, email, name, etc). Não depende de métodos específicos de versão
     *  da lib googleid, que variam entre releases (getEmail/getUniqueId nem sempre existem). */
    private org.json.JSONObject decodificarPayloadDoIdToken(String idToken) {
        try {
            String[] partes = idToken.split("\\.");
            if (partes.length < 2) return null;

            byte[] payloadBytes = android.util.Base64.decode(
                    partes[1], android.util.Base64.URL_SAFE | android.util.Base64.NO_WRAP | android.util.Base64.NO_PADDING);
            String payloadJson = new String(payloadBytes, "UTF-8");

            return new org.json.JSONObject(payloadJson);

        } catch (Exception ex) {
            Log.e("LOGIN_GOOGLE", "Falha ao decodificar payload do idToken", ex);
            return null;
        }
    }

    /** Preenche nome/e-mail na primeira vez que o usuário entra via Google.
     *  Não exige CPF aqui — o CPF será solicitado depois, no momento de anunciar. */

    /** Preenche nome/e-mail na primeira vez que o usuário entra via Google.
     *  Não exige CPF aqui — o CPF será solicitado depois, no momento de anunciar. */
    private void completarPerfilSeNovoUsuario(ParseUser user, GoogleIdTokenCredential googleIdTokenCredential) {
        boolean perfilIncompleto = user.getString("nome") == null;

        if (!perfilIncompleto) {
            irParaMain();
            return;
        }

        org.json.JSONObject payload = decodificarPayloadDoIdToken(googleIdTokenCredential.getIdToken());

        String nome    = payload != null ? payload.optString("name", null) : null;
        String email   = payload != null ? payload.optString("email", null) : null;
        String fotoUrl = payload != null ? payload.optString("picture", null) : null;

        if (nome != null) {
            user.put("nome", nome);
        }
        if (email != null && user.getEmail() == null) {
            user.setEmail(email);
        }

        // Navega assim que nome/e-mail estão salvos — não espera a foto baixar
        user.saveInBackground(e -> {
            irParaMain();
            if (fotoUrl != null) {
                baixarESalvarFotoDoGoogle(user, fotoUrl);
            }
        });
    }

    /** Baixa a foto de perfil do Google (claim "picture" do idToken) e salva
     *  como ParseFile no campo "foto", no mesmo formato que o resto do app espera
     *  (ver MinhaContaActivity/MainActivity, que leem via getParseFile("foto")).
     *  Roda inteiramente em background; falhas aqui não afetam o login. */
    private void baixarESalvarFotoDoGoogle(ParseUser user, String fotoUrl) {
        new Thread(() -> {
            try {
                java.net.URL url = new java.net.URL(fotoUrl);
                java.net.HttpURLConnection conexao = (java.net.HttpURLConnection) url.openConnection();
                conexao.setConnectTimeout(10_000);
                conexao.setReadTimeout(10_000);
                conexao.connect();

                java.io.InputStream input = conexao.getInputStream();
                byte[] bytes = readAllBytes(input);
                input.close();

                com.parse.ParseFile fotoFile = new com.parse.ParseFile("foto_google.jpg", bytes);

                fotoFile.saveInBackground(new com.parse.SaveCallback() {
                    @Override
                    public void done(ParseException saveErro) {
                        if (saveErro != null) {
                            Log.e("LOGIN_GOOGLE", "Falha ao salvar ParseFile da foto", saveErro);
                            return;
                        }
                        user.put("foto", fotoFile);
                        user.saveInBackground(new com.parse.SaveCallback() {
                            @Override
                            public void done(ParseException userErro) {
                                if (userErro != null) {
                                    Log.e("LOGIN_GOOGLE", "Falha ao associar foto ao usuário", userErro);
                                }
                            }
                        });
                    }
                });

            } catch (Exception ex) {
                Log.e("LOGIN_GOOGLE", "Falha ao baixar foto do Google", ex);
            }
        }).start();
    }

    /** Lê todos os bytes de um InputStream (substitui InputStream.readAllBytes(),
     *  indisponível em minSdk 21 — esse método só exige API 24+). */
    private byte[] readAllBytes(java.io.InputStream input) throws java.io.IOException {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int lidos;
        while ((lidos = input.read(chunk)) != -1) {
            buffer.write(chunk, 0, lidos);
        }
        return buffer.toByteArray();
    }

    private String gerarNonce() {
        String raw = UUID.randomUUID().toString();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(raw.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return raw; // fallback improvável, mas não trava o login
        }
    }

    private String mensagemErroCredencial(GetCredentialException e) {
        if (e instanceof GetCredentialCancellationException) {
            return null; // usuário cancelou — não precisa mostrar erro
        }
        if (e instanceof NoCredentialException) {
            return "Nenhuma conta Google encontrada no aparelho. Adicione uma conta Google em Configurações.";
        }
        return "Não foi possível conectar com o Google agora. Tente novamente.";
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
        if (msg == null) return; // ex: usuário cancelou o seletor de contas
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        credentialExecutor.shutdown();
    }
}