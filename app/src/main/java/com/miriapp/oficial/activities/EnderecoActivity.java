package com.miriapp.oficial.activities;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.miriapp.oficial.R;
import com.miriapp.oficial.util.Mask;
import com.parse.FindCallback;
import com.parse.GetCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;
import com.parse.SaveCallback;

import java.util.List;

public class EnderecoActivity extends AppCompatActivity {
    private EditText edtRua, edtBairro, edtTelefone, edtTelefone2;
    private MaterialButton btnEndrereco;
    public static String codEndereco ;
    public static boolean isExitsEndereco = new Boolean(true);
    private ProgressDialog dialogProgress;
    private boolean flagIsHabilitCampo= true;
    private String acaoAtual = "cadastrar";

    FloatingActionButton float_action_btn_editar_endereco;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_endereco);
        final Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar_endereco);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        //  estes codegos camão o botão home Botao Home
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Endereço e contato");

        edtRua =  findViewById(R.id.txtRua);
        edtBairro = findViewById(R.id.txtBairro);
        edtTelefone =  findViewById(R.id.txtTelefone);
        edtTelefone2 =  findViewById(R.id.txtTelefone2);
        edtTelefone.addTextChangedListener(Mask.insert("(##)#####-####", edtTelefone));
        edtTelefone2.addTextChangedListener(Mask.insert("(##)#####-####", edtTelefone2));
        btnEndrereco =  findViewById(R.id.btnCadastrarEndereco);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        float_action_btn_editar_endereco = findViewById(R.id.float_action_btn_editar_endereco);
        // toolbar.setNavigationIcon(R.drawable.ic_code_holo_dark);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //  Toast.makeText(CadastroUsuarioActivity.this, "Click sobre a navegacao", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
      /*  float_action_btn_editar_endereco.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(flagIsHabilitCampo){
                    habilitarCampos();
                    flagIsHabilitCampo = false;
                    float_action_btn_editar_endereco.setVisibility(View.GONE);

                }else if(!flagIsHabilitCampo){
                    desabilitarCampos();
                    flagIsHabilitCampo = true;
                }
            }
        });*/

        float_action_btn_editar_endereco.setOnClickListener(v -> {
            if (flagIsHabilitCampo) {
                // usuário quer editar
                habilitarCampos();
                flagIsHabilitCampo = false;
            } else {
                // usuário quer cancelar a edição
                desabilitarCampos();
                flagIsHabilitCampo = true;
            }
        });
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            String acao = extras.getString("acao");
            acaoAtual = acao;
            if (acao.equalsIgnoreCase("atualizar")) {
                btnEndrereco.setText("Atualizar");
                float_action_btn_editar_endereco.setImageResource(R.drawable.ic_edit_white_24dp);

                // ✅ preenche os campos sem fazer nova requisição
                EnderecoActivity.codEndereco = extras.getString("codEndereco");
                EnderecoActivity.isExitsEndereco = false;
                edtRua.setText(extras.getString("rua"));
                edtBairro.setText(extras.getString("bairro"));
                edtTelefone.setText(extras.getString("telefone"));
                edtTelefone2.setText(extras.getString("telefone2"));

            } else {
                btnEndrereco.setText("Cadastrar");
                float_action_btn_editar_endereco.setImageResource(R.drawable.ic_add_white_24dp);
            }
        }

// ✅ remove a chamada getEndereco() daqui
// getEndereco();  ← delete ou comente essa linha
        desabilitarCampos();
       /* Bundle extras = getIntent().getExtras();
        if (extras != null) {
            String acao = extras.getString("acao");
            if(acao.equalsIgnoreCase("atualizar")){
                btnEndrereco.setText("Atualizar");
                float_action_btn_editar_endereco.setImageResource(R.drawable.ic_edit_white_24dp);
            }else{
                btnEndrereco.setText("Cadastrar");
                float_action_btn_editar_endereco.setImageResource(R.drawable.ic_add_white_24dp);;
            }

        }*/
        btnEndrereco.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (vereficarVazio() == true && isExitsEndereco == true) {
                    cadastrarEndereco();
                }else if(vereficarVazio() == true ){
                    //   Toast.makeText(EnderecoActivity.this, "AtualizarEndereco  acionado", Toast.LENGTH_LONG).show();
                    atualizarEndreco();
                }
                return;
            }
        });
    }
    private void desabilitarCampos() {
        edtRua.setEnabled(false);
        edtBairro.setEnabled(false);
        edtTelefone.setEnabled(false);
        edtTelefone2.setEnabled(false);
        btnEndrereco.setEnabled(false);
        btnEndrereco.setVisibility(View.GONE);
        // ícone correto conforme a ação
        if (acaoAtual.equalsIgnoreCase("atualizar")) {
            float_action_btn_editar_endereco.setImageResource(R.drawable.ic_edit_white_24dp);
        } else {
            float_action_btn_editar_endereco.setImageResource(R.drawable.ic_add_white_24dp);
        }
    }
    private void habilitarCampos() {
        edtRua.setEnabled(true);
        edtBairro.setEnabled(true);
        edtTelefone.setEnabled(true);
        edtTelefone2.setEnabled(true);
        btnEndrereco.setEnabled(true);
        btnEndrereco.setVisibility(View.VISIBLE);
        float_action_btn_editar_endereco.setImageResource(R.drawable.ic_close_white_24dp);
    }

    private void atualizarEndreco() {
        dialogProgress = new ProgressDialog(this);
        dialogProgress.setCancelable(false);
        dialogProgress.setMessage("Atualizando Endereço");
        dialogProgress.show();
        final ParseQuery<ParseObject> atualizarEndereco = ParseQuery.getQuery("Endereco");
        atualizarEndereco.getInBackground(codEndereco, new GetCallback<ParseObject>() {
            @Override
            public void done(ParseObject updateEndereco, ParseException e) {
                if(e == null){
                    updateEndereco.put("rua", edtRua.getText().toString());
                    updateEndereco.put("bairro", edtBairro.getText().toString());
                    String telefone = Mask.omlyNumber(edtTelefone.getText().toString());
                    String telefone2 = Mask.omlyNumber(edtTelefone2.getText().toString());
                    updateEndereco.put("telefone", telefone);
                    updateEndereco.put("telefone2", telefone2);
                    updateEndereco.put("usuario", ParseUser.getCurrentUser().getObjectId());
                    updateEndereco.put("cidade", "humberto de Campos");
                    updateEndereco.saveInBackground(new SaveCallback() {
                        @Override
                        public void done(ParseException e) {
                            if (e == null) {
                                if(dialogProgress.isShowing()){
                                    dialogProgress.dismiss();
                                }
                                Toast.makeText(getApplication(), "Endereço atualizado com sucesso", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                if(dialogProgress.isShowing()){
                                    dialogProgress.dismiss();
                                }
                                Toast.makeText(getApplication(), "falha ao atualizar o endereço", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }else{
                    if(dialogProgress.isShowing()){
                        dialogProgress.dismiss();
                    }
                    e.printStackTrace();
                    Toast.makeText(getApplication(), "Erro ao buscar endereço", Toast.LENGTH_SHORT).show();
                }

            }
        });

    }


    private void cadastrarEndereco() {
        dialogProgress = new ProgressDialog(this);
        dialogProgress.setCancelable(false);
        dialogProgress.setTitle("Aguarde...");
        dialogProgress.setMessage("Cadastrando  Endereço");
        dialogProgress.show();
        ParseObject enderecoOjetc = new ParseObject("Endereco");
        enderecoOjetc.put("rua", edtRua.getText().toString());
        enderecoOjetc.put("bairro", edtBairro.getText().toString());
        String telefone = Mask.omlyNumber(edtTelefone.getText().toString());
        String telefone2 = Mask.omlyNumber(edtTelefone2.getText().toString());
        enderecoOjetc.put("telefone", telefone);
        enderecoOjetc.put("telefone2", telefone2);
        enderecoOjetc.put("usuario", ParseUser.getCurrentUser().getObjectId());
        enderecoOjetc.put("cidade", "Humberto de Campos");
        enderecoOjetc.saveInBackground(new SaveCallback() {
            @Override
            public void done(ParseException e) {
                if (e == null) {
                    if(dialogProgress.isShowing()){
                        dialogProgress.dismiss();
                    }

                    Toast.makeText(getApplication(), "endereço salvo com sucesso", Toast.LENGTH_SHORT).show();
                    finish();

                } else {
                    if(dialogProgress.isShowing()){
                        dialogProgress.dismiss();
                    }
                    Toast.makeText(getApplication(), "falha ao efetuar o endereço", Toast.LENGTH_SHORT).show();

                }
            }
        });


    }


    private boolean vereficarVazio() {
        if (edtRua.getText().toString().isEmpty() || edtRua.getText().toString().length() < 2) {
            edtRua.setError("Campo  vazio/ou menos de dois caracteres");
            return false;
        }
        if (edtBairro.getText().toString().isEmpty() || edtBairro.getText().toString().length() < 2) {
            edtBairro.setError("Campo  vazio/ou menos de dois caracteres");
            return false;
        }
        if (edtTelefone.getText().toString().isEmpty() || edtTelefone.getText().toString().length() < 2) {
            edtTelefone.setError("Campo  vazio/ou menos de dois caracteres");
            return false;
        }

        return true;
    }

    public void getEndereco() {
        dialogProgress = new ProgressDialog(this);
        dialogProgress.setCancelable(false);
        dialogProgress.setMessage("Buscando Endereço");
        dialogProgress.show();
        ParseQuery<ParseObject> queryEndereco = ParseQuery.getQuery("Endereco");
        queryEndereco.whereEqualTo("usuario", ParseUser.getCurrentUser().getObjectId());
        queryEndereco.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> objects, ParseException e) {

                if(e == null){
                    if(!objects.isEmpty()){
                        for (ParseObject o : objects) {
                            if(objects.isEmpty()){

                            }else{
                                isExitsEndereco = false;
                                codEndereco = o.getObjectId();
                                String rua = o.getString("rua");
                                String bairro = o.getString("bairro");
                                String telefone = o.getString("telefone");
                                String telefone2 = o.getString("telefone2");
                                String cidade = o.getString("cidade");

                                edtRua.setText(rua);
                                edtBairro.setText(bairro);
                                edtTelefone.setText(telefone);
                                edtTelefone2.setText(telefone2);

                                if(dialogProgress.isShowing()){
                                    dialogProgress.dismiss();
                                }
                              //  Log.i("Pesquisar", "Metodo pegarEndereco");
                            }

                        }
                    }else{
                        if(dialogProgress.isShowing()){
                            dialogProgress.dismiss();
                        }
                    }

                }else{

                }

            }
        });

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
      //  getMenuInflater().inflate(R.menu.menu_endereco, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_editar) {
            if(flagIsHabilitCampo == true){
                habilitarCampos();
                flagIsHabilitCampo = false;
            }else if(flagIsHabilitCampo == false){
                desabilitarCampos();
                flagIsHabilitCampo = true;
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }


}
