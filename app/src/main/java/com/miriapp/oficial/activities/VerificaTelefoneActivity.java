package com.miriapp.oficial.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.miriapp.oficial.R;

import java.util.concurrent.TimeUnit;

public class VerificaTelefoneActivity extends AppCompatActivity {

    private String verificationId;
    private FirebaseAuth firebaseAuth;
    private EditText edt_enter_code;
    ProgressBar mProgressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirma_autentica);
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseAuth.setLanguageCode("pt-BR");
        edt_enter_code = findViewById(R.id.edt_enter_code);
        mProgressBar = findViewById(R.id.mProgressBar2);
        String phoneNumber = getIntent().getStringExtra("phoneNumber");
        mProgressBar.setVisibility(View.VISIBLE);
        sendVerificationCode(phoneNumber);
        findViewById(R.id.btn_sign).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               String enterCode = edt_enter_code.getText().toString().trim();

               if(enterCode.isEmpty() || enterCode.length() < 6){
                   edt_enter_code.setError("Entre com código");
                   edt_enter_code.requestFocus();
                   return;
               }
               verifyCode(enterCode);
            }
        });

    }
 private void verifyCode(String code){
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
       singInwithCredential(credential);
        esconderProgressBar();

 }

    private void singInwithCredential(PhoneAuthCredential credential) {
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful()){
                    Intent i = new Intent(VerificaTelefoneActivity.this, SucessoAtenticacaoActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);

                }else{
                    Toast.makeText(VerificaTelefoneActivity.this, task.getException().getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

    }
    private void sendVerificationCode(String number){

        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(firebaseAuth)
                        .setPhoneNumber(number)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(this)
                        .setCallbacks(mCallback)
                        .build();

        PhoneAuthProvider.verifyPhoneNumber(options);


    }



    private  PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallback = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        @Override
        public void onCodeAutoRetrievalTimeOut(@NonNull String s) {
            super.onCodeAutoRetrievalTimeOut(s);
            esconderProgressBar();
        }

        @Override
        public void onCodeSent(@NonNull String s, @NonNull PhoneAuthProvider.ForceResendingToken forceResendingToken) {
            super.onCodeSent(s, forceResendingToken);
            verificationId =s;
        }

        @Override
        public void onVerificationCompleted(@NonNull PhoneAuthCredential phoneAuthCredential) {
            String code = phoneAuthCredential.getSmsCode();
            if(code != null){
                edt_enter_code.setText(code);
                verifyCode(code);
            }

        }

        @Override
        public void onVerificationFailed(@NonNull FirebaseException e) {
             esconderProgressBar();
            Toast.makeText(VerificaTelefoneActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();

        }
    };

    private void  esconderProgressBar(){
        if(mProgressBar.isShown()){
            mProgressBar.setVisibility(View.GONE);
        }
    }
}
