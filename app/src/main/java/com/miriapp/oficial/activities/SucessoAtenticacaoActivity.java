package com.miriapp.oficial.activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.miriapp.oficial.MainActivity;
import com.miriapp.oficial.R;
import com.parse.FindCallback;
import com.parse.GetCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;
import com.parse.SaveCallback;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.List;

public class SucessoAtenticacaoActivity extends AppCompatActivity {

    EditText editText_resgate_cod ;
    CheckBox checkBox_contrato_promotor;
    ProgressBar mProgress;
    AppCompatButton btn_resgatar;
    SharedPreferences preferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sucesso_atenticacao);
        preferences = getSharedPreferences("promotor_preferences", MODE_PRIVATE);
         checkBox_contrato_promotor = findViewById(R.id.checkBox_contrato_promotor);
         editText_resgate_cod= findViewById(R.id.editText_resgate_cod);
        mProgress = findViewById(R.id.mProgress);
        /** findViewById(R.id.btn_deslogar_sucess).setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View v) {

                 FirebaseAuth.getInstance().signOut();
                 finish();
             }
         });   */

        btn_resgatar = findViewById(R.id.btn_resgatar);
        btn_resgatar.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View v) {
              // numeroJaCadastrado();
               numeroJaCadastrado2();

           }
       });
    }

    private void requerer() {
        if(getCodeRequerimento().length() != 6){
            editText_resgate_cod.setError("Código inválido");
            editText_resgate_cod.requestFocus();
            return;
        }
        if(!checkBox_contrato_promotor.isChecked()){
            checkBox_contrato_promotor.setError("Você precisa aceitar os termor contrato");
            return;
        }
        mostrarProgres();
        ParseQuery<ParseUser> usuarioPromotor = ParseUser.getQuery();
        usuarioPromotor.whereEqualTo("promotorCod", getCodeRequerimento());
        usuarioPromotor.getFirstInBackground(new GetCallback<ParseUser>() {
            @Override
            public void done(final ParseUser parseUser, ParseException e) {
                if(e == null){
                    if(!parseUser.getObjectId().isEmpty()){
                        new MaterialAlertDialogBuilder(SucessoAtenticacaoActivity.this).setTitle("Confirme")
                        .setTitle("Seu nome é "+parseUser.get("nome")+" e seu email é : "+ parseUser.getUsername()+" ?")
                                .setPositiveButton("Sim ", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        ParseObject objectTelefones = new ParseObject("ResgataTelefones");
                                        objectTelefones.put("Telefone", FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber());
                                        objectTelefones.put("UserPromotor",parseUser.getObjectId());
                                        objectTelefones.put("ValorJaRetirado",false);
                                        objectTelefones.saveInBackground(new SaveCallback() {
                                            @Override
                                            public void done(ParseException e) {
                                                if(e != null){
                                                    Toast.makeText(SucessoAtenticacaoActivity.this, " Ocorreu um erro"+e.getMessage(),Toast.LENGTH_LONG ).show();
                                                    return;
                                                }
                                               new AlertDialog.Builder(SucessoAtenticacaoActivity.this).setTitle("Parabéns")
                                                       .setIcon(R.drawable.ic_sucess_24dp)
                                               .setMessage("Você já pode requerer seu dinheiro,no prazo mínimo de 3 dias e no máximo 30 dias").setPositiveButton("ok", new DialogInterface.OnClickListener() {
                                                   @Override
                                                   public void onClick(DialogInterface dialog, int which) {
                                                       adicionarRequerimento(preferences);
                                                       startActivity(new Intent(SucessoAtenticacaoActivity.this, MainActivity.class));
                                                       finish();
                                                   }
                                               }).show();


                                            }
                                        });

                                    }
                                }).setNegativeButton(" Não", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                new MaterialAlertDialogBuilder(SucessoAtenticacaoActivity.this).setMessage("Tire um print(auto fotografia) da tela atual e entre contato com o suporte nos horários comercias")
                                        .setPositiveButton("ok", null)
                                        .show();

                            }
                        }).show();


                    }
                }else{
                   new MaterialAlertDialogBuilder(SucessoAtenticacaoActivity.this).setTitle("Desculpe").setMessage("Vocẽ não estar cadastrado, como promotor de instalação do Miriapp").show();
                }
                esconderProgres();
            }

        });
    }


    public String getCodeRequerimento(){
        return   editText_resgate_cod.getText().toString().trim();
    }

    private void numeroJaCadastrado2(){
        mostrarProgres();
        ParseQuery<ParseObject> listaTelefones = ParseQuery.getQuery("ResgataTelefones");
        listaTelefones.whereEqualTo("Telefone", FirebaseAuth.getInstance().getCurrentUser().getPhoneNumber());
        listaTelefones.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> parseObjectList, ParseException e) {
                if(e == null){
                    if(!parseObjectList.isEmpty()){
                        final ParseObject p = parseObjectList.get(0);
                        final DateFormat f = new SimpleDateFormat("dd/MM/yyyy");
                        ParseQuery<ParseUser> usuarioAutentico = ParseUser.getQuery();
                        usuarioAutentico.whereEqualTo("objectId",p.getString("UserPromotor") );
                        usuarioAutentico.getFirstInBackground(new GetCallback<ParseUser>() {
                            @Override
                            public void done(ParseUser parseUserPromotor, ParseException e) {
                                if(e == null){
                                    new MaterialAlertDialogBuilder(SucessoAtenticacaoActivity.this)
                                            .setCancelable(false)
                                            .setMessage("Este telefone ja foi autenticado por :"
                                                    +parseUserPromotor.getString("nome")+ " no dia "+f.format(p.getCreatedAt()) ).setCancelable(false).setPositiveButton("ok", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            adicionarRequerimento(preferences);
                                            startActivity(new Intent(SucessoAtenticacaoActivity.this, MainActivity.class));

                                        }
                                    }) .show();
                                }else{

                                }
                            }
                        });
                    }else{
                        requerer();
                    }


                }else{
                    e.printStackTrace();
                    Toast.makeText(SucessoAtenticacaoActivity.this, "Um erro aconteceu "+e.getMessage(), Toast.LENGTH_LONG).show();
                }
                esconderProgres();
            }
        });


    }




    public void mostrarProgres(){
        if(!mProgress.isShown()){
            mProgress.setVisibility(View.VISIBLE);
        }
    }

    public void esconderProgres(){
        if(mProgress.isShown()){
            mProgress.setVisibility(View.GONE);
        }
    }

    private void adicionarRequerimento(SharedPreferences preferences) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("requeriu", true);
        editor.commit();
    }

}
