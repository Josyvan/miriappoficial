package com.miriapp.oficial.activities;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.transition.Slide;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.appcompat.widget.Toolbar;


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
@SuppressLint("ClickableViewAccessibility")
public class CadastroUsuarioActivity extends AppCompatActivity implements View.OnTouchListener{
    public static final String CAMPO_SENHA_COM_MENOS_DE_6_CARACTERES = "Campo senha com menos de 6 caracteres";
    private TextInputEditText edtNome, edtCpf, edtEmail, edtSenha, edtConfirmaSenha, edtConfirma_email;
    TextView txtActionLogin;
    Button btnCadastrar;
    LinearLayoutCompat lyt_compat;
    ProgressBar progress_cadastro;
    TextInputLayout  lytTxtNome,lytTxtCpf,lytTxtEmail,lytConfirmaEmail,lytTxtSenha,lytTxtConfirmaSenha;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_usuario);
        getWindow().setExitTransition(new android.transition.Explode());
        getWindow().setEnterTransition(new Slide());
        Toolbar toolbar = findViewById(R.id.toolbar_cadastro_usuario);
        setSupportActionBar(toolbar);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setTitle("Cadastro de Usuario");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        System.out.println("Cadastro activity");

        edtNome =  findViewById(R.id.txtNome);
        edtCpf = findViewById(R.id.txtCpf);
        edtEmail =  findViewById(R.id.txtEmail);
        edtSenha = findViewById(R.id.txtSenha);
        edtConfirmaSenha = findViewById(R.id.txtConfirmaSenha);
        edtConfirma_email =  findViewById(R.id.txtConfirmaEmail);
        txtActionLogin =  findViewById(R.id.txtActionLogin);
        edtCpf.addTextChangedListener(Mask.insert("###.###.###-##" , edtCpf));
        btnCadastrar =  findViewById(R.id.btnCadastrar);
        lyt_compat = findViewById(R.id.id_container_cadastro);

        lytTxtNome = findViewById(R.id.lytTxtNome);
        lytTxtCpf = findViewById(R.id.lytTxtCpf);
        lytTxtEmail = findViewById(R.id.lytTxtEmail);
        lytConfirmaEmail = findViewById(R.id.lytConfirmaEmail);
        lytTxtSenha = findViewById(R.id.lytTxtSenha);
        lytTxtConfirmaSenha = findViewById(R.id.lytTxtConfirmaSenha);
        progress_cadastro = findViewById(R.id.progress_cadastro);

        edtNome.setOnTouchListener(this);
        edtCpf .setOnTouchListener(this);
        edtEmail.setOnTouchListener(this);
        edtSenha.setOnTouchListener(this);
        edtConfirmaSenha .setOnTouchListener(this);
        edtConfirma_email.setOnTouchListener(this);

        txtActionLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(CadastroUsuarioActivity.this, LoginActivity.class);
                startActivity(i);
                finish();
            }
        });
        btnCadastrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                    cadastrar();
            }
        });
        ///  preencherCampos();
        /**
        if (Build.VERSION.SDK_INT > 21) {
            Slide slide = new Slide(Gravity.BOTTOM);
            getWindow().setEnterTransition(slide);
            getWindow().setExitTransition(new android.transition.Explode());
        }  */
        edtCpf.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if(v.isFocusable() == hasFocus)
                    Toast.makeText(CadastroUsuarioActivity.this, "Fique tranquilo, Seu Cpf será criptografado", Toast.LENGTH_SHORT).show();
            }
        });
  // Criar usuario Teste

    }


    @Override
    public boolean onTouch(View v, MotionEvent event) {
        int id  = v.getId();
        if(id ==R.id.txtNome){
            lytTxtNome.setErrorEnabled(false);
        }
        if(id ==R.id.txtCpf){
            lytTxtCpf.setErrorEnabled(false);
        }
        if(id ==R.id.txtEmail){
            lytTxtEmail.setErrorEnabled(false);
        }
        if(id ==R.id.txtConfirmaEmail){
            lytConfirmaEmail.setErrorEnabled(false);
        }
        if(id ==R.id.txtSenha){
            lytTxtSenha.setErrorEnabled(false);
        }
        if(id ==R.id.txtConfirmaSenha){
            lytTxtConfirmaSenha.setErrorEnabled(false);
        }

        return false;
    }

    public void cadastrar() {
        if(validaCampos()){
            TarefaCadastrarUsuario cadastarUsuario = new TarefaCadastrarUsuario();
            Usuario user = new Usuario();
            user.setNome(edtNome.getText().toString());
            String email =edtEmail.getText().toString().trim().toLowerCase();
            user.setEmail( email);
            user.setSenha(edtSenha.getText().toString());
            user.setCpf(edtCpf.getText().toString());
           // cadastarUsuario.execute(user);
            cadastarUsuario.executeOnExecutor(
                    AsyncTask.THREAD_POOL_EXECUTOR,
                    user);
        }
    }
    private boolean validaCampos() {
        boolean isValido = false;

        String cpf =  Mask.unmask(edtCpf.getText().toString());
        String email  = edtEmail.getText().toString().trim().toLowerCase();
        String confirmaEmail = edtConfirma_email.getText().toString().trim().toLowerCase();
        if (edtNome.getText().toString().trim().isEmpty()) {
          //  edtNome.setError("Cammpo nome vazio");
            lytTxtNome.setError("Cammpo nome vazio");
            return false;
        }
        if (cpf.isEmpty()) {
            lytTxtCpf.setError("Campo Cpf Vazio");
            return false;
        }else if(!ValidaCPF.isCPF(cpf)){
            lytTxtCpf.setError("Campo nao eh um cpf valido!!");
            return false;
        }
        if ( email.isEmpty()) {
            lytTxtEmail.setError("Campo Email Obrigatorio");
            return false;
        }else if(!ValidaEmail.validarEmail(email)){
            lytTxtEmail.setError("email Invalido!");
            return false;
        }
        if ( confirmaEmail.isEmpty()) {
            lytConfirmaEmail.setError("Campo confirmar email obrigatorio");
            return false;
        }else if(!ValidaEmail.validarEmail(confirmaEmail)){
            lytConfirmaEmail.setError("email Invalido!");
            return false;
        }
        if(!confirmaEmail.equals(email)){
            lytConfirmaEmail.setError("e-emails não são iguais!");
            //edtEmail.setError("e-emails não são iguais!");
            return false;
        }
        if (validaSenha()== false) {
            return isValido;
        }else{
            isValido = true;
        }
        return isValido;
    }

    public boolean validaSenha() {
        boolean senhaValida = false;
        if ((!edtSenha.getText().toString().isEmpty())) {
            if (edtSenha.getText().toString().trim().length() > 5) {
                senhaValida = true;
            } else {
               // edtSenha.setError(CAMPO_SENHA_COM_MENOS_DE_6_CARACTERES + "!");
                lytTxtSenha.setError(CAMPO_SENHA_COM_MENOS_DE_6_CARACTERES + "!");
                return senhaValida;
            }

        } else {
            lytTxtSenha.setError("Campo senha estar vazio!");
          //  edtSenha.setError("Campo senha estar vazio!");
            return senhaValida;

        }
        if ((!edtConfirmaSenha.getText().toString().isEmpty())) {
            if (edtConfirmaSenha.getText().toString().trim().length() > 5) {
            } else {
              //  edtConfirmaSenha.setError("Campo confirmar senha com menos de 6 caracteres!");
                lytTxtConfirmaSenha.setError("Campo confirmar senha com menos de 6 caracteres!");
                return false;
            }
        } else {
           // edtConfirmaSenha.setError("Campo confirmar senha estar vazio!");
            lytTxtConfirmaSenha.setError("Campo confirmar senha estar vazio!");

            return false;

        }
        if (!edtConfirmaSenha.getText().toString().trim().equals(edtSenha.getText().toString().trim())) {
           // Toast.makeText(this, "Campos senhas diferentes", Toast.LENGTH_SHORT).show();
            lytTxtConfirmaSenha.setError("Campos senhas diferentes");

            return false;

        }
        return senhaValida;

    }



    private  class TarefaCadastrarUsuario extends AsyncTask<Usuario, Void,MessagemSignUp> {


    @Override
    protected void onPreExecute() {
     //   dialogProgress = ProgressDialog.show(CadastroUsuarioActivity.this, "",
           //     "Realizando seu cadastro");
        progress_cadastro.setIndeterminate(true);
        progress_cadastro.setVisibility(View.VISIBLE);
        lyt_compat.setAlpha(0.2f);
    }


    @Override
    protected MessagemSignUp doInBackground(Usuario... usuarios) {
        MessagemSignUp messagemSignUp = new MessagemSignUp();
        Usuario userEntity = usuarios[0];
        ParseUser usuario = new ParseUser();
        usuario.put("nome", userEntity.getNome());
        usuario.setUsername(userEntity.getEmail());
        usuario.setPassword(userEntity.getSenha());
        usuario.setEmail(userEntity.getEmail());
        String cpf = null;
        try {
            cpf = CriptoUtil.criptarUtilMD5(Mask.unmask(userEntity.getCpf()));
            usuario.put("cpf",cpf);
        } catch (NoSuchAlgorithmException e) {
          //  e.printStackTrace();
            messagemSignUp.setManutencao(true);
        }

        if(validaCpfBanco(cpf)){
            try {
                if(permitirCriarUsuario()){
                    usuario.signUp();
                    messagemSignUp.setSucesso(true);
                }else{
                    messagemSignUp.setManutencao(true);
                }
                messagemSignUp.setCpfValido(true);

            } catch (ParseException  | PackageManager.NameNotFoundException  e) {
              //  e.printStackTrace();
                messagemSignUp.setSucesso(false);
                messagemSignUp.setCpfValido(true);

            }
        }

        return messagemSignUp;
    }

    @Override
    protected void onPostExecute(MessagemSignUp messagemSignUp) {
        if(messagemSignUp.isCpfValido() && messagemSignUp.isSucesso()){
         //   Intent intent = new Intent(CadastroUsuarioActivity.this, DashBoardActivity.class);
            if(ParseUser.getCurrentUser() !=null){
                ParseUser.logOut();
                new AlertDialog.Builder(CadastroUsuarioActivity.this)
                        .setMessage("Sua conta foi criada com sucesso!\n\n"
                                +
                                "Enviamos um email de verificação para:\n\n"
                                +
                                edtEmail.getText()
                                        .toString()
                                        .trim()
                                        .toLowerCase()
                                +
                                "\n\nVerifique sua caixa de entrada e spam antes de fazer login.").setPositiveButton("continuar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(CadastroUsuarioActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    }
                }).show();

            }

        }else if(!messagemSignUp.isCpfValido()){
            if(ParseUser.getCurrentUser() !=null){
                ParseUser.logOut();}
            new AlertDialog.Builder(CadastroUsuarioActivity.this)
                    .setMessage("Seu cadastro não pode ser relizado, cpf ja estar cadastrado no sistema!!").setPositiveButton("ok", null).show();
        }else if(!messagemSignUp.isSucesso()) {
            if(ParseUser.getCurrentUser() !=null){
                ParseUser.logOut();
            }
            new AlertDialog.Builder(CadastroUsuarioActivity.this)
                    .setMessage("Seu cadastro não pode ser relizado. Tente com outro email ou tente mais tarde!").setPositiveButton("ok", null).show();
        }else if(messagemSignUp.isManutencao()){
            if(ParseUser.getCurrentUser() !=null){
                ParseUser.logOut();}
            new AlertDialog.Builder(CadastroUsuarioActivity.this)
                    .setMessage("Desculpe . Seu cadastro não pederá realizado. Tente mais tarde").setPositiveButton("ok", null).show();
        } else {
            if(ParseUser.getCurrentUser() !=null){
                ParseUser.logOut();
            }
            new AlertDialog.Builder(CadastroUsuarioActivity.this)
                    .setMessage("Seu cadastro não pode ser relizado, tente daqui a pouco!").setPositiveButton("ok", null).show();
        }
        if(ParseUser.getCurrentUser() !=null){
            ParseUser.logOut();
        }
        progress_cadastro.setIndeterminate(true);
        progress_cadastro.setVisibility(View.GONE);
        lyt_compat.setAlpha(1.0f);
    }
}

    public  boolean validaCpfBanco(String cpf){
        ParseQuery<ParseUser> query = ParseUser.getQuery();
        query.whereEqualTo("cpf", cpf);
        query.whereEqualTo("emailVerified", true);
        try {
            List<ParseUser> user = query.find();
            if(user.isEmpty()){
                return true;
            }
        } catch (ParseException e) {
          //  e.printStackTrace();
        }

        return false;
    }
    public  boolean permitirCriarUsuario() throws ParseException, PackageManager.NameNotFoundException {
        ParseQuery<ParseObject> parseQuery = ParseQuery.getQuery("ControleAppUser");
        parseQuery.whereEqualTo("versao", getPackageManager().getPackageInfo(getPackageName(), 0).versionName);
      //  parseQuery.whereEqualTo("versao", "1.0");
            ParseObject p =parseQuery.find().get(0);
            if(p.getBoolean("permitirCriarUsuario")){
                return true;
            }else{
                return false;
            }

    }

  /**  private String getNameVersionApp(){
        String nameVersion = "";
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            nameVersion = pInfo.versionName;
           // int verCode = pInfo.versionCode;
        }catch (PackageManager.NameNotFoundException e){

        }
        return nameVersion;
    }  */

}

