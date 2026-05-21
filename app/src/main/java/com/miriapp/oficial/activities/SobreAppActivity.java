package com.miriapp.oficial.activities;

import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.miriapp.oficial.R;


public class SobreAppActivity extends AppCompatActivity {
    TextView txtVersion;
    SharedPreferences preferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sobre_app);
        preferences = getSharedPreferences("promotor_preferences", MODE_PRIVATE);

        Toolbar toolbar = findViewById(R.id.toolbar_sobre_app);
        setSupportActionBar(toolbar);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setTitle("Sobre ");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_black_24dp);
        // toolbar.setNavigationIcon(R.drawable.ic_code_holo_dark);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //  Toast.makeText(CadastroUsuarioActivity.this, "Click sobre a navegacao", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        txtVersion = findViewById(R.id.txt_str_sobre_app_footer_version);
        txtVersion.setText("Versão do Aplicativo:"+getNameVersionApp()+"beta");

    }
    private String getNameVersionApp(){
        String nameVersion = "";
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            nameVersion = pInfo.versionName;
          //  int verCode = pInfo.versionCode;
        }catch (PackageManager.NameNotFoundException e){

        }
        return nameVersion;
    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_sobre, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
       /* int id = item.getItemId();
        if (id == R.id.action_ativar) {
            if (preferences.contains("requeriu")) {
                new AlertDialog.Builder(SobreAppActivity.this).setMessage("Aplicativo já validado!").show();
               return true;
            }else if(FirebaseAuth.getInstance().getCurrentUser() != null){
                Intent i = new Intent(SobreAppActivity.this, SucessoAtenticacaoActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                return true;
            }
            startActivity(new Intent(this, AutenticaTelefoneActivity.class ));
            return true;
        }*/
        return super.onOptionsItemSelected(item);


    }
}
