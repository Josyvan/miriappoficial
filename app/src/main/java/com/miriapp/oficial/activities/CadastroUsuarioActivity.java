package com.miriapp.oficial.activities;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.LinearLayoutCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.miriapp.oficial.R;
import com.miriapp.oficial.entity.Usuario;
import com.miriapp.oficial.util.CriptoUtil;
import com.miriapp.oficial.util.Mask;
import com.miriapp.oficial.util.MessagemSignUp;
import com.miriapp.oficial.util.ValidaCPF;
import com.miriapp.oficial.util.ValidaEmail;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SuppressLint("ClickableViewAccessibility")
public class CadastroUsuarioActivity extends AppCompatActivity implements View.OnTouchListener {

    public static final String CAMPO_SENHA_COM_MENOS_DE_6_CARACTERES =
            "Campo senha com menos de 6 caracteres";

    private TextInputEditText edtNome, edtCpf, edtEmail, edtConfirma_email,
            edtSenha, edtConfirmaSenha;

    private TextInputLayout lytTxtNome, lytTxtCpf, lytTxtEmail,
            lytConfirmaEmail, lytTxtSenha, lytTxtConfirmaSenha;

    private MaterialButton btnCadastrar;
    private androidx.appcompat.widget.AppCompatTextView txtActionLogin;
    private LinearLayoutCompat lyt_compat;
    private ProgressBar progress_cadastro;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_usuario);

        bindViews();
        setupListeners();
    }

    private void bindViews() {
        edtNome           = findViewById(R.id.txtNome);
        edtCpf            = findViewById(R.id.txtCpf);
        edtEmail          = findViewById(R.id.txtEmail);
        edtConfirma_email = findViewById(R.id.txtConfirmaEmail);
        edtSenha          = findViewById(R.id.txtSenha);
        edtConfirmaSenha  = findViewById(R.id.txtConfirmaSenha);

        lytTxtNome           = findViewById(R.id.lytTxtNome);
        lytTxtCpf            = findViewById(R.id.lytTxtCpf);
        lytTxtEmail          = findViewById(R.id.lytTxtEmail);
        lytConfirmaEmail     = findViewById(R.id.lytConfirmaEmail);
        lytTxtSenha          = findViewById(R.id.lytTxtSenha);
        lytTxtConfirmaSenha  = findViewById(R.id.lytTxtConfirmaSenha);

        txtActionLogin   = findViewById(R.id.txtActionLogin);
        btnCadastrar     = findViewById(R.id.btnCadastrar);
        lyt_compat       = findViewById(R.id.id_container_cadastro);
        progress_cadastro = findViewById(R.id.progress_cadastro);

        edtCpf.addTextChangedListener(Mask.insert("###.###.###-##", edtCpf));
    }

    private void setupListeners() {
        edtNome.setOnTouchListener(this);
        edtCpf.setOnTouchListener(this);
        edtEmail.setOnTouchListener(this);
        edtConfirma_email.setOnTouchListener(this);
        edtSenha.setOnTouchListener(this);
        edtConfirmaSenha.setOnTouchListener(this);

        edtCpf.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus)
                Toast.makeText(this,
                        "Fique tranquilo, seu CPF será criptografado",
                        Toast.LENGTH_SHORT).show();
        });

        txtActionLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        btnCadastrar.setOnClickListener(v -> cadastrar());
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        int id = v.getId();
        if (id == R.id.txtNome)          lytTxtNome.setErrorEnabled(false);
        if (id == R.id.txtCpf)           lytTxtCpf.setErrorEnabled(false);
        if (id == R.id.txtEmail)         lytTxtEmail.setErrorEnabled(false);
        if (id == R.id.txtConfirmaEmail) lytConfirmaEmail.setErrorEnabled(false);
        if (id == R.id.txtSenha)         lytTxtSenha.setErrorEnabled(false);
        if (id == R.id.txtConfirmaSenha) lytTxtConfirmaSenha.setErrorEnabled(false);
        return false;
    }

    // ─── Cadastro ────────────────────────────────────────────────────────────

    private void cadastrar() {
        if (!validaCampos()) return;

        Usuario user = new Usuario();
        user.setNome(edtNome.getText().toString().trim());
        user.setEmail(edtEmail.getText().toString().trim().toLowerCase());
        user.setSenha(edtSenha.getText().toString());
        user.setCpf(edtCpf.getText().toString());

        // Mostrar loading
        progress_cadastro.setVisibility(View.VISIBLE);
        lyt_compat.setAlpha(0.2f);
        btnCadastrar.setEnabled(false);

        executor.execute(() -> {
            MessagemSignUp result = executarCadastro(user);
            mainHandler.post(() -> onCadastroCompleto(result));
        });
    }

    private MessagemSignUp executarCadastro(Usuario userEntity) {
        MessagemSignUp msg = new MessagemSignUp();

        String cpf = null;
        try {
            cpf = CriptoUtil.criptarUtilMD5(Mask.unmask(userEntity.getCpf()));
        } catch (NoSuchAlgorithmException e) {
            msg.setManutencao(true);
            return msg;
        }

        if (!validaCpfBanco(cpf)) {
            // CPF já cadastrado — isCpfValido fica false (padrão)
            return msg;
        }

        msg.setCpfValido(true);

        try {
            if (!permitirCriarUsuario()) {
                msg.setManutencao(true);
                return msg;
            }

            ParseUser usuario = new ParseUser();
            usuario.put("nome", userEntity.getNome());
            usuario.setUsername(userEntity.getEmail());
            usuario.setPassword(userEntity.getSenha());
            usuario.setEmail(userEntity.getEmail());
            usuario.put("cpf", cpf);
            usuario.signUp();

            msg.setSucesso(true);

        } catch (ParseException | PackageManager.NameNotFoundException e) {
            msg.setSucesso(false);
        }

        return msg;
    }

    private void onCadastroCompleto(MessagemSignUp msg) {
        // Esconder loading
        progress_cadastro.setVisibility(View.GONE);
        lyt_compat.setAlpha(1.0f);
        btnCadastrar.setEnabled(true);

        // Garantir logout antes de qualquer diálogo
        if (ParseUser.getCurrentUser() != null) {
            ParseUser.logOutInBackground();
        }

        if (msg.isManutencao()) {
            showDialog("Desculpe. Seu cadastro não pôde ser realizado agora. Tente mais tarde.");
            return;
        }

        if (!msg.isCpfValido()) {
            showDialog("Seu cadastro não pôde ser realizado. CPF já cadastrado no sistema!");
            return;
        }

        if (msg.isSucesso()) {
            new AlertDialog.Builder(this)
                    .setTitle("Conta criada! 🎉")
                    .setMessage("Sua conta foi criada com sucesso!\n\n"
                            + "Enviamos um e-mail de verificação para:\n\n"
                            + edtEmail.getText().toString().trim().toLowerCase()
                            + "\n\nVerifique sua caixa de entrada e spam.")
                    .setPositiveButton("Continuar", (dialog, which) -> {
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                    })
                    .show();
            return;
        }

        // Falha genérica
        showDialog("Seu cadastro não pôde ser realizado. Tente com outro e-mail ou tente mais tarde.");
    }

    private void showDialog(String mensagem) {
        new AlertDialog.Builder(this)
                .setMessage(mensagem)
                .setPositiveButton("OK", null)
                .show();
    }

    // ─── Validações ──────────────────────────────────────────────────────────

    private boolean validaCampos() {
        String cpf          = Mask.unmask(edtCpf.getText().toString());
        String email        = edtEmail.getText().toString().trim().toLowerCase();
        String confirmaEmail = edtConfirma_email.getText().toString().trim().toLowerCase();

        if (edtNome.getText().toString().trim().isEmpty()) {
            lytTxtNome.setError("Campo nome obrigatório");
            return false;
        }
        if (cpf.isEmpty()) {
            lytTxtCpf.setError("Campo CPF obrigatório");
            return false;
        }
        if (!ValidaCPF.isCPF(cpf)) {
            lytTxtCpf.setError("CPF inválido!");
            return false;
        }
        if (email.isEmpty()) {
            lytTxtEmail.setError("Campo e-mail obrigatório");
            return false;
        }
        if (!ValidaEmail.validarEmail(email)) {
            lytTxtEmail.setError("E-mail inválido!");
            return false;
        }
        if (confirmaEmail.isEmpty()) {
            lytConfirmaEmail.setError("Confirme seu e-mail");
            return false;
        }
        if (!ValidaEmail.validarEmail(confirmaEmail)) {
            lytConfirmaEmail.setError("E-mail inválido!");
            return false;
        }
        if (!confirmaEmail.equals(email)) {
            lytConfirmaEmail.setError("E-mails não são iguais!");
            return false;
        }
        return validaSenha();
    }

    private boolean validaSenha() {
        String senha        = edtSenha.getText().toString().trim();
        String confirmaSenha = edtConfirmaSenha.getText().toString().trim();

        if (senha.isEmpty()) {
            lytTxtSenha.setError("Campo senha obrigatório");
            return false;
        }
        if (senha.length() < 6) {
            lytTxtSenha.setError(CAMPO_SENHA_COM_MENOS_DE_6_CARACTERES + "!");
            return false;
        }
        if (confirmaSenha.isEmpty()) {
            lytTxtConfirmaSenha.setError("Confirme sua senha");
            return false;
        }
        if (confirmaSenha.length() < 6) {
            lytTxtConfirmaSenha.setError("Confirmar senha com menos de 6 caracteres!");
            return false;
        }
        if (!confirmaSenha.equals(senha)) {
            lytTxtConfirmaSenha.setError("Senhas não são iguais!");
            return false;
        }
        return true;
    }

    // ─── Parse helpers (rodam em background) ─────────────────────────────────

    private boolean validaCpfBanco(String cpf) {
        try {
            ParseQuery<ParseUser> query = ParseUser.getQuery();
            query.whereEqualTo("cpf", cpf);
            query.whereEqualTo("emailVerified", true);
            List<ParseUser> users = query.find();
            return users.isEmpty();
        } catch (ParseException e) {
            return false;
        }
    }

    private boolean permitirCriarUsuario()
            throws ParseException, PackageManager.NameNotFoundException {
        String versao = getPackageManager()
                .getPackageInfo(getPackageName(), 0).versionName;
        ParseQuery<ParseObject> query = ParseQuery.getQuery("ControleAppUser");
        query.whereEqualTo("versao", versao);
        ParseObject obj = query.find().get(0);
        return obj.getBoolean("permitirCriarUsuario");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
