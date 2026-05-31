package com.miriapp.oficial.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;

import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import com.google.android.material.textfield.TextInputLayout;
import com.miriapp.oficial.MainActivity;
import com.miriapp.oficial.R;
import com.miriapp.oficial.entity.Usuario;
import com.miriapp.oficial.util.Data_Extenso;
import com.miriapp.oficial.model.RespostaAtualizarUsuario;
import com.miriapp.oficial.util.ValidaEmail;
import com.parse.GetCallback;
import com.parse.LogOutCallback;
import com.parse.ParseException;
import com.parse.ParseFile;
import com.parse.ParseQuery;
import com.parse.ParseUser;
import com.parse.SaveCallback;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@SuppressLint("ClickableViewAccessibility")
public class MinhaContaActivity extends AppCompatActivity implements View.OnTouchListener{


    private EditText edtNome, edtEmail,edt_confirma_atualiza_email;
    private TextView txt_nome_usuario_meu_perfil,txt_email_usuario_meu_perfil,txt_data_criacao_usuario_meu_perfil;
    TextInputLayout lytTxtNome,lytTxtEmail,lytTxtConfirmaEmail;
    private Button btnAtualizar;
    protected ImageView imgPerfil;
    Toolbar toolbar;
    private boolean flagIsHabilitCampo= true;
    private FloatingActionButton actionEditar;
    private ProgressDialog dialogProgress;
    private  static  int COD_IMAGEM = 9;
    private ProgressDialog loadAtualizarUsuario;

    SharedPreferences preferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minha_conta);
        toolbar= findViewById(R.id.toolbar_meu_perfil);
        preferences = getSharedPreferences("perfil_preferences", MODE_PRIVATE);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        //  estes codegos camão o botão home Botao Home
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Meu perfil");

        actionEditar =  findViewById(R.id.action_editar);
        edtNome =  findViewById(R.id.txt_novo_nome_atulizar_meu_pefil);
        edtEmail =  findViewById(R.id.txt_novo_email_atulizar_meu_pefil);
        btnAtualizar =  findViewById(R.id.btn_enviar_atualizar_meu_perfil);
        txt_nome_usuario_meu_perfil = findViewById(R.id.txt_nome_usuario_meu_perfil);
        txt_email_usuario_meu_perfil = findViewById(R.id.txt_email_usuario_meu_perfil);
        txt_data_criacao_usuario_meu_perfil = findViewById(R.id.txt_data_criacao_usuario_meu_perfil);
        edt_confirma_atualiza_email = findViewById(R.id.edt_novo_email_confirma_atualizar_meu_pefil);
         imgPerfil = findViewById(R.id.img_perfil);
      //  imgPerfil = new ImageView(getApplicationContext());
       toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        lytTxtConfirmaEmail = findViewById(R.id.lytTxtConfirmaEmail);
        lytTxtEmail = findViewById(R.id.lytTxtEmail);
        lytTxtNome = findViewById(R.id.lytTxtNome);
        String url = "";
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            url  = extras.getString("imagem_perfil");
            Glide.with(this)
                    .load(url)
                    .circleCrop()
                    .placeholder(R.drawable.ic_user_24dp)
                    .into(imgPerfil);
            ;

             //  Glide.with(this).load(url).into(imgPerfil);
        }

        edtNome.setText(ParseUser.getCurrentUser().get("nome").toString());
        edtEmail.setText(ParseUser.getCurrentUser().getEmail());
        edt_confirma_atualiza_email.setText(ParseUser.getCurrentUser().getEmail());
        preecherCampos();
        desabilitarCampos();
        actionEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(flagIsHabilitCampo == true){
                    habilitarCampos();
                    flagIsHabilitCampo = false;
                }else if(flagIsHabilitCampo == false){
                    desabilitarCampos();
                    flagIsHabilitCampo = true;
                }
                view.setVisibility(View.GONE);
            }
        });
        btnAtualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final AlertDialog.Builder alert = new AlertDialog.Builder(MinhaContaActivity.this);
                alert.setMessage("Tem certeza que deseja atualizar seu dados?");
                alert.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if(validaCampos() == true){
                           final Usuario usuario = new Usuario();
                            final String email = edtEmail.getText().toString();
                            if(emailDiferente(email)==2){
                                new AlertDialog.Builder(MinhaContaActivity.this).setTitle("Atenção!")
                                        .setMessage("Oberserve bem o email que você estar colocando, pois não temos como recuperá-lo e você terá que fazer login com ele !")
                                        .setPositiveButton("Estou ciente do meu email", new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialog, int which) {
                                                //if(validaCampos() == true){
                                                    //  atualizarUsuario();
                                                   // Usuario usuario = new Usuario();
                                                    usuario.setNome(edtNome.getText().toString());
                                                    usuario.setEmail(email);
                                                    usuario.setEmail_existente(true);
                                                    new TarefaAtualizarUsuario().execute(usuario);
                                               // }
                                            }
                                        }).setNegativeButton("Não estou ciente desse email", null).show();


                            }else {
                                usuario.setNome(edtNome.getText().toString());
                                usuario.setEmail_existente(false);
                                usuario.setEmail(null);
                                new TarefaAtualizarUsuario().execute(usuario);
                            }

                        }


                    }
                });
                alert.setNegativeButton("Não", null);
                alert.show();

            }
        });
        imgPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                abrirGaleria(COD_IMAGEM);
            }
        });
      //  getFoto();
        edtNome.setOnTouchListener(this);
        edtEmail.setOnTouchListener(this);
        edt_confirma_atualiza_email.setOnTouchListener(this);


    }

    private short emailDiferente(String email){

        if (ParseUser.getCurrentUser().getEmail().equalsIgnoreCase(email)){
            return 1;
        }
        return  2;
    }

 /*   private void abrirGaleria( int codSelecionarImagem) {

        if (ActivityCompat.checkSelfPermission(MinhaContaActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE)== PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            startActivityForResult(Intent.createChooser(intent, "Selecione uma foto"), codSelecionarImagem);
        }else{
            final String[] PERMISSIONS_STORAGE = {Manifest.permission.READ_EXTERNAL_STORAGE ,Manifest.permission.WRITE_EXTERNAL_STORAGE};
            //Asking request Permissions
            ActivityCompat.requestPermissions(MinhaContaActivity.this, PERMISSIONS_STORAGE, 9);
        }
    }*/

    private void abrirGaleria(int codSelecionarImagem) {

        String permissao;

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){

            permissao =
                    Manifest.permission.READ_MEDIA_IMAGES;

        } else {

            permissao =
                    Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if(ActivityCompat.checkSelfPermission(
                MinhaContaActivity.this,
                permissao) == PackageManager.PERMISSION_GRANTED){

            Intent intent =
                    new Intent(
                            Intent.ACTION_PICK,
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI);

            intent.setType("image/*");

            startActivityForResult(
                    Intent.createChooser(
                            intent,
                            "Selecione uma foto"),
                    codSelecionarImagem);

        } else {

            ActivityCompat.requestPermissions(
                    MinhaContaActivity.this,
                    new String[]{permissao},
                    9);
        }
    }

    private  void atualizarUsuario(){
        dialogProgress = new ProgressDialog(this);
         dialogProgress.setMessage("Aguarde!...");
         dialogProgress.show();
        ParseQuery<ParseUser> queryUser = ParseUser.getQuery();
        queryUser.getInBackground(ParseUser.getCurrentUser().getObjectId(), new GetCallback<ParseUser>() {
            @Override
            public void done(ParseUser object, ParseException e) {
                if(e == null){
                    object.setEmail(edtEmail.getText().toString());
                    object.setUsername(edtEmail.getText().toString());
                    object.put("nome", edtNome.getText().toString());
                    object.saveInBackground(new SaveCallback() {
                        @Override
                        public void done(ParseException e) {
                            if(e== null){
                                Toast.makeText(MinhaContaActivity.this, "Seu dados foram atualizados com sucesso!", Toast.LENGTH_SHORT).show();
                                dialogProgress.dismiss();
                            }else{
                                Toast.makeText(MinhaContaActivity.this, "Seu dados não foram atualizados "+e.getMessage(), Toast.LENGTH_SHORT).show();
                                dialogProgress.dismiss();
                            }
                        }
                    });
                }else{
                    Toast.makeText(MinhaContaActivity.this, "Não foi possivel buscar seu dados!!", Toast.LENGTH_SHORT).show();
                    dialogProgress.dismiss();
                }
            }
        });

    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == COD_IMAGEM && resultCode == RESULT_OK && data != null) {
            Uri selectedImageUri = data.getData();
            Glide.with(this).load(selectedImageUri).apply(RequestOptions.circleCropTransform()).into(imgPerfil);
            try {
                String[] filePathColumn = {MediaStore.Images.Media.DATA};
                android.database.Cursor cursor = getContentResolver().query(selectedImageUri, filePathColumn, null, null, null);
                String picturePath = "";
                if(cursor != null && cursor.moveToFirst()){
                    int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
                    if(columnIndex >= 0){picturePath = cursor.getString(columnIndex);
                    }
                    cursor.close();
                }

                Bitmap bitmap = bitmapReduzido(picturePath, 600, 600);

                if(bitmap == null){
                    Toast.makeText(this, "Erro ao processar imagem", Toast.LENGTH_SHORT
                    ).show();
                    return;
                }
                ByteArrayOutputStream stream1 = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 70, stream1);
                byte[] byteArray = stream1.toByteArray();
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault());
                String nomeImagem = dateFormat.format(new Date());
                ParseFile f = new ParseFile(nomeImagem + "_imagem.jpg", byteArray);
                atualizarFoto(f);

            //    bitmap.recycle();

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Erro ao processar imagem", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public Bitmap bitmapReduzido(String  file, int width, int height) {

        BitmapFactory.Options bmpFactoryOptions = new BitmapFactory.Options();
        bmpFactoryOptions.inJustDecodeBounds = true;
        Bitmap bitmap = BitmapFactory.decodeFile(file, bmpFactoryOptions);

        int heightRatio = (int)Math.ceil(bmpFactoryOptions.outHeight/(float)height);
        int widthRatio = (int)Math.ceil(bmpFactoryOptions.outWidth/(float)width);

        if (heightRatio > 1 || widthRatio > 1)
        {
            if (heightRatio > widthRatio)
            {
                bmpFactoryOptions.inSampleSize = heightRatio;
            } else {
                bmpFactoryOptions.inSampleSize = widthRatio;
            }
        }

        bmpFactoryOptions.inJustDecodeBounds = false;
        bmpFactoryOptions.inPreferredConfig = Bitmap.Config.RGB_565;
        bitmap = BitmapFactory.decodeFile(file, bmpFactoryOptions);
        if(bitmap == null){
            return null;
        }

        Bitmap bitMapRotationado =  null;

        ExifInterface exif = null;
        if(file == null){
            return bitmap;
        }
        if(file.toLowerCase().contains(".png")){
            return bitmap;
        }else{
            try {
                exif = new ExifInterface(file);
                String orientacao = exif.getAttribute(ExifInterface.TAG_ORIENTATION);
                if(orientacao == null){
                    orientacao = String.valueOf(ExifInterface.ORIENTATION_NORMAL);}
                int codigoOrientacao;
                try {
                    codigoOrientacao = Integer.parseInt(orientacao);
                } catch (Exception e){
                    codigoOrientacao = ExifInterface.ORIENTATION_NORMAL;
                }
              //  int codigoOrientacao = Integer.parseInt(orientacao);
                switch (codigoOrientacao) {
                    case ExifInterface.ORIENTATION_NORMAL:
                        bitMapRotationado = bitmap;
                        break;
                    case ExifInterface.ORIENTATION_ROTATE_90:
                        bitMapRotationado = rotateImage(bitmap, 90);
                        break;
                    case ExifInterface.ORIENTATION_ROTATE_180:
                        bitMapRotationado = rotateImage(bitmap, 180);
                        break;
                    case ExifInterface.ORIENTATION_ROTATE_270:
                        bitMapRotationado = rotateImage(bitmap, 270);
                        break;

                }
            }catch (IOException e){
                e.printStackTrace();
            }

        }

        return bitMapRotationado != null
                ? bitMapRotationado
                : bitmap;
    }
    private Bitmap rotateImage(Bitmap src, float degree) {
        Matrix matrix = new Matrix();
        matrix.postRotate(degree);
        return Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), matrix, true);
    }

    private  boolean validaCampos(){
        String confirmaEmail = edt_confirma_atualiza_email.getText().toString().trim();
        if (edtNome.getText().toString().trim().isEmpty()) {
         //   edtNome.setError("Cammpo nome vazio");
            lytTxtNome.setError("campo nome vazio");
            return false;
        }
        if (edtEmail.getText().toString().trim().isEmpty()) {
          //  edtEmail.setError("Campo email Vazio");
            lytTxtEmail.setError("campo email vazio");
            return false;
        }else if(!ValidaEmail.validarEmail(edtEmail.getText().toString().trim())){
          //  edtEmail.setError("Campo nao é um email válido!!");
            lytTxtEmail.setError("campo não é um email válido");
            return false;
        }
        if(confirmaEmail == null || confirmaEmail.isEmpty()){
          //  edt_confirma_atualiza_email.setError("Campo confirmar email estar Vazio");
            lytTxtConfirmaEmail.setError("Campo confirmar email estar Vazio");
            return false;
        }else if(!ValidaEmail.validarEmail(confirmaEmail)){
            return false;
        }
        if(!confirmaEmail.equals(edtEmail.getText().toString().trim())){
            String err ="e-mails não iguais";
            lytTxtEmail.setError(err);
            lytTxtConfirmaEmail.setError(err);
         //   edtEmail.setError("e-mails não iguais");
          //  edt_confirma_atualiza_email.setError("e-mails não iguais");
            return false;
        }

        return  true;
    }
    private void desabilitarCampos() {
        edtEmail.setEnabled(false);
        edtNome.setEnabled(false);
        edt_confirma_atualiza_email.setEnabled(false);
        btnAtualizar.setEnabled(false);
        edtNome.setVisibility(View.GONE);
        edtEmail.setVisibility(View.GONE);
        btnAtualizar.setVisibility(View.GONE);
        edt_confirma_atualiza_email.setVisibility(View.GONE);
    }

    private void habilitarCampos() {
        edtEmail.setEnabled(true);
        edt_confirma_atualiza_email.setEnabled(true);
        edtNome.setEnabled(true);
        btnAtualizar.setEnabled(true);

        edt_confirma_atualiza_email.setVisibility(View.VISIBLE);
        edtNome.setVisibility(View.VISIBLE);
        edtEmail.setVisibility(View.VISIBLE);
        btnAtualizar.setVisibility(View.VISIBLE);

    }

    private  void atualizarFoto(final ParseFile file) {
        dialogProgress = new ProgressDialog(this);
        dialogProgress.setCancelable(false);
        dialogProgress.setTitle("Aguarde...");
        dialogProgress.setMessage("Atualizando seu dados");
        dialogProgress.show();
        ParseQuery<ParseUser> queryUser = ParseUser.getQuery();
        queryUser.getInBackground(ParseUser.getCurrentUser().getObjectId(), new GetCallback<ParseUser>() {
            @Override
            public void done(final ParseUser object, ParseException e) {
                if (e == null) {
                    object.put("foto", salvarFoto(file));
                    object.saveInBackground(new SaveCallback() {
                        @Override
                        public void done(ParseException e) {
                            if (e == null) {
                                Toast.makeText(MinhaContaActivity.this, "Sua foto foi atualizada com sucesso!", Toast.LENGTH_SHORT).show();
                                dialogProgress.dismiss();
                            } else {
                                Toast.makeText(MinhaContaActivity.this, "Ops! Não foi possivel atualizar sua foto", Toast.LENGTH_SHORT).show();
                                dialogProgress.dismiss();
                            }
                        }
                    });
                } else {
                    Toast.makeText(MinhaContaActivity.this, "Não foi possivel buscar seu dados!!", Toast.LENGTH_SHORT).show();
                    dialogProgress.dismiss();
                }
            }
        });
    }

    public ParseFile salvarFoto( final ParseFile f){
           f.saveInBackground(new SaveCallback() {
            @Override
            public void done(ParseException e) {
                if(e ==null){ Toast.makeText(MinhaContaActivity.this, "Sua foto foi atualizada!", Toast.LENGTH_SHORT).show();
                Log.i("Url_direto_sal", f.getUrl());
                    SharedPreferences.Editor editor = preferences.edit();
                    editor.putString("nova_url", f.getUrl());
                    editor.commit();
                }else {
                    Toast.makeText(MinhaContaActivity.this, "Não possivel salvar sua foto", Toast.LENGTH_SHORT).show();
                }

            }
        });
        return f;
    }

   private void preecherCampos(){
        SimpleDateFormat dtData = new SimpleDateFormat("dd/MM/yyyy");
        txt_nome_usuario_meu_perfil.setText( ParseUser.getCurrentUser().getString("nome"));
        txt_email_usuario_meu_perfil.setText( ParseUser.getCurrentUser().getEmail());
        String [] dia  = dtData.format(ParseUser.getCurrentUser().getCreatedAt()).split("/");
        String data_fomatada_extenso  = dia[0]+" de "+ Data_Extenso.getMês(Integer.parseInt(dia[1]))+" de "+dia[2];
        txt_data_criacao_usuario_meu_perfil.setText(data_fomatada_extenso);
}

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        int id  = v.getId();
        if(id ==R.id.txt_novo_nome_atulizar_meu_pefil){
            lytTxtNome.setErrorEnabled(false);
           // Toast.makeText(this, "oi", Toast.LENGTH_SHORT).show();
        }
        if(id ==R.id.txt_novo_email_atulizar_meu_pefil){
            lytTxtEmail.setErrorEnabled(false);
        }
        if(id ==R.id.edt_novo_email_confirma_atualizar_meu_pefil){
            lytTxtConfirmaEmail.setErrorEnabled(false);
        }
        return false;
   }

    class TarefaAtualizarUsuario extends AsyncTask<Usuario, Void, RespostaAtualizarUsuario> {
       @Override
       protected void onPreExecute() {
           super.onPreExecute();
          loadAtualizarUsuario = ProgressDialog.show(MinhaContaActivity.this, "", "aguarde!....", true, false);

       }


       @Override
       protected RespostaAtualizarUsuario doInBackground(Usuario... usuarios) {
           Usuario  user = usuarios[0];
           RespostaAtualizarUsuario res = new RespostaAtualizarUsuario();
             try {
                     ParseUser pUser = new ParseUser();
                     pUser.setObjectId(ParseUser.getCurrentUser().getObjectId());
                     if(user.isEmail_existente()){
                         if(!getUserEmailExistente(user.getEmail())){
                             pUser.setEmail(user.getEmail());
                             pUser.setUsername(user.getEmail());
                             res.setEmail_atualizado(true);
                         }else{
                             res.setEmail_existente(true);
                         }
                     }
                     pUser.put("nome", user.getNome());
                     pUser.save();
                   //  res.setSucesso(true);
                     res.setNome_atualizado(true);

             }catch (ParseException e){
                res.setUm_erro_aconteceu(true);
             }
           return  res;
       }

       @Override
       protected void onPostExecute(RespostaAtualizarUsuario respostaAtualizarUsuario) {
           super.onPostExecute(respostaAtualizarUsuario);
           if(respostaAtualizarUsuario != null){
               if(!respostaAtualizarUsuario.isEmail_existente()  && respostaAtualizarUsuario.isNome_atualizado() && !respostaAtualizarUsuario.isEmail_atualizado()){
                   Toast.makeText(MinhaContaActivity.this, "Seus dados foram atualizados com sucesso", Toast.LENGTH_SHORT).show();
                   getHideProgress();
               }else if(!respostaAtualizarUsuario.isEmail_existente() && respostaAtualizarUsuario.isEmail_atualizado()){
                   AlertDialog.Builder alertDialog= new AlertDialog.Builder(MinhaContaActivity.this);
                   alertDialog.setCancelable(false);
                   alertDialog.setMessage("Você terá que logar com o novo endereço de email");
                   alertDialog.setPositiveButton("ok", new DialogInterface.OnClickListener() {
                       @Override
                       public void onClick(DialogInterface dialog, int which) {
                           loadAtualizarUsuario = ProgressDialog.show(MinhaContaActivity.this, "", "saindo!....", true, false);
                           if(ParseUser.getCurrentUser() != null){
                               ParseUser.logOutInBackground(new LogOutCallback() {
                                   @Override
                                   public void done(ParseException e) {
                                       if(e==null){
                                           Intent i = new Intent(MinhaContaActivity.this, MainActivity.class);
                                           startActivity(i);
                                           finish();
                                       }else {
                                           Toast.makeText(MinhaContaActivity.this, "Não foi possivel sair , mas feche o app e tente sair da sua conta atual", Toast.LENGTH_SHORT).show();
                                       }
                                       loadAtualizarUsuario.dismiss();
                                   }
                               });
                           }
                       }
                   });
                   AlertDialog alert = alertDialog.create();
                   alert.show();


               } else if (respostaAtualizarUsuario.isEmail_existente()){
                   getHideProgress();
                   if(respostaAtualizarUsuario.isNome_atualizado()){
                       Toast.makeText(MinhaContaActivity.this, "Atualizou só o nome ,o  email já existe ! !, Tente com outro email válido", Toast.LENGTH_SHORT).show();
                   }
                   Toast.makeText(MinhaContaActivity.this, "Email já existe no nosso banco de dados !, Tente com outro email válido", Toast.LENGTH_SHORT).show();
               }else {
                   getHideProgress();
                   Toast.makeText(MinhaContaActivity.this, "Um erro aconteceu", Toast.LENGTH_SHORT).show();
               }

           }else {
               Toast.makeText(MinhaContaActivity.this, "Erro", Toast.LENGTH_SHORT).show();
           }

           }

   }

    private void getHideProgress() {
        if (loadAtualizarUsuario.isShowing()) {
            loadAtualizarUsuario.dismiss();
        }
    }

    private boolean getUserEmailExistente(String email) throws ParseException {
           ParseQuery<ParseUser> query = ParseUser.getQuery();
           query.whereEqualTo("email",email);
               List<ParseUser> users = query.find();
               if(!users.isEmpty()){
                   if(users.get(0).getBoolean("emailVerified")){
                       Log.d("getUser", "Email Existene! e retrono verdadeiro");
                       return true;
                   }


               }
       Log.d("getUser", "Email Não existe e retorno falso");
           return false;
       }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        boolean permissionGranted = false;
        switch (requestCode) {
            case 9:
                permissionGranted = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                break;
        }
        if (permissionGranted) {
            abrirGaleria(COD_IMAGEM);
        } else {
            Toast.makeText(MinhaContaActivity.this, "Você precisa permitir que o aplicatico acesse as fotos do dispositivo.", Toast.LENGTH_SHORT).show();
        }
    }

}

