package com.miriapp.oficial;

import android.app.ActivityOptions;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.github.paolorotolo.appintro.AppIntro2;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import com.miriapp.oficial.activities.CadastroUsuarioActivity;
import com.miriapp.oficial.activities.ContratoAdesaoActivity;
import com.miriapp.oficial.fragments.Fragment_intro1;
import com.miriapp.oficial.fragments.Fragment_intro2;
import com.miriapp.oficial.fragments.Fragment_intro3;
import com.miriapp.oficial.fragments.Fragment_intro4;

import java.text.DateFormat;
import java.text.SimpleDateFormat;


public class BemVindoActivity extends AppIntro2 {

    CheckBox checkBox_contrato;
    SharedPreferences preferences;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        preferences = getSharedPreferences("user_preferences", MODE_PRIVATE);
        if (preferences.contains("aceitou_os_termos")) {
            Intent intent = new Intent(BemVindoActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
           addSlide(new Fragment_intro1());
           addSlide(new Fragment_intro2());
           addSlide(new Fragment_intro3());
           addSlide(new Fragment_intro4());

           setZoomAnimation();
           showSkipButton(false);
           showStatusBar(false);
           setProgressButtonEnabled(false);
            DateFormat f = new SimpleDateFormat("dd/MM/yyyy  HH:mm:ss");

         //  Date time  = TrueTime.now();

         //  System.out.println("hora atual "+ f.format(time));

   }

    }

   public void clickAgora(View v) {
      // AlertDialog.Builder builder = new AlertDialog.Builder(this);
       MaterialAlertDialogBuilder  builder =  new  MaterialAlertDialogBuilder(this);
       LayoutInflater inflater = getLayoutInflater();
       View view = inflater.inflate(R.layout.lyt_alert_contrato_adesao,null);// 36 a 52
       checkBox_contrato = view.findViewById(R.id.checkbox_contrato_adesao);
       SpannableString string = new SpannableString(getString(R.string.contrato_adesao));
      // string.setSpan(new UnderlineSpan(), 33,51,  Spanned.SPAN_INCLUSIVE_INCLUSIVE);
      // System.out.println("Tamanho  = ="+string.length());
       string.setSpan( new UnderlineSpan(),23,40, Spanned.SPAN_INCLUSIVE_INCLUSIVE );
      ClickableSpan click = new ClickableSpan() {
           @Override
           public void onClick(@NonNull View widget) {
               Intent intent = new Intent(BemVindoActivity.this, ContratoAdesaoActivity.class);
               startActivity(intent, ActivityOptions.makeSceneTransitionAnimation(BemVindoActivity.this).toBundle() );
             //  startActivity(new Intent(BemVindoActivity.this, ContratoAdesaoActivity.class));
           }
       };
       string.setSpan(click, 23,40,  Spanned.SPAN_INCLUSIVE_INCLUSIVE);
       checkBox_contrato.setMovementMethod(LinkMovementMethod.getInstance());
       checkBox_contrato.setText(string);
       builder.setView(view);
       builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
           @Override
           public void onClick(DialogInterface dialog, int which) {
               if(checkBox_contrato.isChecked()){
                   adicionarPreferenceJaAbriu(preferences);
                   Intent intent = new Intent(BemVindoActivity.this, CadastroUsuarioActivity.class);
                   startActivity(intent, ActivityOptions.makeSceneTransitionAnimation(BemVindoActivity.this).toBundle() );
                   finish();
               }else{
                   Toast.makeText(BemVindoActivity.this, "Você precisa aceitar os nossos termos de contrato e adesão", Toast.LENGTH_SHORT).show();
               }

           }
       });
       builder.setCancelable(false);
       builder.show();

    /**   if (isCheckado) {
           adicionarPreferenceJaAbriu(preferences);
           startActivity(new Intent(BemVindoActivity.this, CadastroUsuarioActivity.class));
           finish();
       }else {
           Toast.makeText(BemVindoActivity.this, "Você precisa aceitar os nossos termos de contrato e adesão", Toast.LENGTH_SHORT).show();
       }   */

    }

    public void clickDepois(View v) {
        // AlertDialog.Builder builder = new AlertDialog.Builder(this);
        MaterialAlertDialogBuilder  builder =  new  MaterialAlertDialogBuilder(this);
        LayoutInflater inflater = getLayoutInflater();
        View view = inflater.inflate(R.layout.lyt_alert_contrato_adesao,null);// 36 a 52
        checkBox_contrato = view.findViewById(R.id.checkbox_contrato_adesao);
        SpannableString string = new SpannableString("Eu aceito os termos de contrato e adesão");
        // string.setSpan(new UnderlineSpan(), 33,51,  Spanned.SPAN_INCLUSIVE_INCLUSIVE);
        // System.out.println("Tamanho  = ="+string.length());
        string.setSpan( new UnderlineSpan(),23,40, Spanned.SPAN_INCLUSIVE_INCLUSIVE );
        ClickableSpan click = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(BemVindoActivity.this, ContratoAdesaoActivity.class);
                startActivity(intent, ActivityOptions.makeSceneTransitionAnimation(BemVindoActivity.this).toBundle() );
                //  startActivity(new Intent(BemVindoActivity.this, ContratoAdesaoActivity.class));
            }
        };
        string.setSpan(click, 23,40,  Spanned.SPAN_INCLUSIVE_INCLUSIVE);
        checkBox_contrato.setMovementMethod(LinkMovementMethod.getInstance());
        checkBox_contrato.setText(string);
        builder.setView(view);
        builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if(checkBox_contrato.isChecked()){
                    adicionarPreferenceJaAbriu(preferences);
                    Intent intent = new Intent(BemVindoActivity.this, MainActivity.class);
                    startActivity(intent, ActivityOptions.makeSceneTransitionAnimation(BemVindoActivity.this).toBundle() );
                    finish();
                }else{
                    Toast.makeText(BemVindoActivity.this, "Você precisa aceitar os nossos termos de contrato e adesão", Toast.LENGTH_SHORT).show();
                }

            }
        });
        builder.setCancelable(false);
        builder.show();

    }

      /**  public boolean isChekado(){
        if(checkBox_contrato.isChecked()){
            return true;
        }else{
            return false;
        }  */
    private void adicionarPreferenceJaAbriu(SharedPreferences preferences) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("aceitou_os_termos", true);
        editor.commit();
    }

   /** public void presentActivity(View view) {
        ActivityOptionsCompat options = ActivityOptionsCompat.
                makeSceneTransitionAnimation(this, view, "transition");
        int revealX = (int) (view.getX() + view.getWidth() / 2);
        int revealY = (int) (view.getY() + view.getHeight() / 2);

        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(MainActivity.EXTRA_CIRCULAR_REVEAL_X, revealX);
        intent.putExtra(MainActivity.EXTRA_CIRCULAR_REVEAL_Y, revealY);

        ActivityCompat.startActivity(this, intent, options.toBundle());
    }   */
}
