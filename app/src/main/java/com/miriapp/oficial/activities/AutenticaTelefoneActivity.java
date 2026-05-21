package com.miriapp.oficial.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.miriapp.oficial.MainActivity;
import com.miriapp.oficial.R;
import com.miriapp.oficial.util.Mask;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.List;

public class AutenticaTelefoneActivity extends AppCompatActivity {
   // AppCompatButton  continue_autenticacao;
    EditText  editTextphone;
    SharedPreferences preferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_autentica_telefone);
        preferences = getSharedPreferences("promotor_preferences", MODE_PRIVATE);
        editTextphone =findViewById(R.id.editTextphone);
        editTextphone.addTextChangedListener(Mask.insert("#####-####", editTextphone));
     //   editTextphone.addTextChangedListener(Mask.insert("# ####-####", editTextphone));
        findViewById(R.id.continue_autenticacao).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String phoneNumber =Mask.unmask(editTextphone.getText().toString().trim());
                if(phoneNumber.length() != 9 ){
                    editTextphone.requestFocus();
                    editTextphone.setError("Digite o número de celular corretamente , sem o DD");
                      return;
                }
                final String numeroTelefone = "+5598"+phoneNumber;

              /**  Intent intent = new Intent(AutenticaTelefoneActivity.this, VerificaTelefoneActivity.class);
                intent.putExtra("phoneNumber", numeroTelefone);
                startActivity(intent);  */
              numeroJaExiste(numeroTelefone);


            }
        });
    }

    public void numeroJaExiste(final String numeroTelefone){
        ParseQuery<ParseObject> listaTelefones = ParseQuery.getQuery("ResgataTelefones");
        listaTelefones.whereEqualTo("Telefone", numeroTelefone);
        listaTelefones.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> objects, ParseException e) {
                if(e== null){
                    if(!objects.isEmpty()){
                       ParseObject parseObject = objects.get(0);
                        DateFormat f = new SimpleDateFormat("dd/MM/yyyy");
                        new MaterialAlertDialogBuilder(AutenticaTelefoneActivity.this)
                                .setMessage("Este telefone ja foi autenticado por alguém no dia "+f.format(parseObject.getCreatedAt()) )
                                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        adicionarRequerimento(preferences);
                                        startActivity(new Intent(AutenticaTelefoneActivity.this, MainActivity.class));
                                    }
                                })
                                .show();
                    }else {
                        Intent intent = new Intent(AutenticaTelefoneActivity.this, VerificaTelefoneActivity.class);
                        intent.putExtra("phoneNumber", numeroTelefone);
                        startActivity(intent);
                    }
                }else{

                    Toast.makeText(AutenticaTelefoneActivity.this, "Um erro aconteceu "+e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

    }

    private void adicionarRequerimento(SharedPreferences preferences) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("requeriu", true);
        editor.commit();
    }
}
