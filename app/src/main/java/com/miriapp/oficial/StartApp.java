package com.miriapp.oficial;

import android.app.Application;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.facebook.cache.disk.DiskCacheConfig;
import com.facebook.drawee.backends.pipeline.Fresco;
import com.facebook.imagepipeline.core.ImagePipelineConfig;
import com.google.firebase.messaging.FirebaseMessaging;
import com.instacart.library.truetime.TrueTimeRx;
import com.mikepenz.materialdrawer.util.AbstractDrawerImageLoader;
import com.mikepenz.materialdrawer.util.DrawerImageLoader;
import com.miriapp.oficial.activities.AtualizarAppActivity;
import com.miriapp.oficial.util.Key;
import com.miriapp.oficial.util.MyFirebaseMessagingService;
import com.parse.FindCallback;
import com.parse.Parse;
import com.parse.ParseACL;
import com.parse.ParseException;
import com.parse.ParseInstallation;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.Date;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.observers.DisposableSingleObserver;
import io.reactivex.schedulers.Schedulers;

public class StartApp extends Application {
    private static final String TAG = StartApp.class.getSimpleName();

    @Override
    public void onCreate() {
        super.onCreate();
        new Handler().postDelayed(() -> {
            initRxTrueTime();
        }, 3000); // atualizando o horario
        // esse codigo só limpa o cache
     //   LimparDados.deleteCache(getApplicationContext());
        // Habilite armazenamento local.
        Parse.enableLocalDatastore(this);
        // configuração do fresco
        DiskCacheConfig diskCacheConfig = DiskCacheConfig.newBuilder(this)
                .setMaxCacheSize(100 * 1024 * 1024)
                .build();
        ImagePipelineConfig config = ImagePipelineConfig.newBuilder(this).setBitmapsConfig(Bitmap.Config.RGB_565)
                .setMainDiskCacheConfig(diskCacheConfig)
                .setDownsampleEnabled(true).build();


        Fresco.initialize(this, config);

     //   new MyFirebaseMessagingService();
        // Codigo de configuração do App
     /*   Parse.initialize(new Parse.Configuration.Builder(getApplicationContext())
                .applicationId(Key.APP_ID)
                .clientKey(Key.CLIEN_KEY)
                .server(Key.SERVER)
                .build()
        );*/
        Parse.initialize(new Parse.Configuration.Builder(this)
                .applicationId(Key.a())
                .clientKey(Key.b())
                .server(Key.c())
                .build()
        );


        ParseInstallation installation =
                ParseInstallation.getCurrentInstallation();

        installation.saveInBackground();

        FirebaseMessaging.getInstance()
                .getToken()
                .addOnCompleteListener(task -> {

                    if (!task.isSuccessful()) {
                        Log.e("TOKEN_FIREBASE",
                                "Falha ao gerar token");
                        return;
                    }

                    String token = task.getResult();

                    Log.d("TOKEN_FIREBASE", token);
                });

        ParseACL defaultACL = new ParseACL();
        // Optionally enable public read access.
        defaultACL.setPublicReadAccess(true);
        //ParseACL.setDefaultACL(defaultACL, true)

        ParseQuery<ParseObject> parseQuery = ParseQuery.getQuery(Key.Constante.CONTROL_APP_TABLE);
        parseQuery.whereEqualTo(Key.Constante.CONTROL_VERSAO, getNameVersionApp());
        //  parseQuery.whereEqualTo(Key.Constante.CONTROL_VERSAO, "1.0");
        parseQuery.whereEqualTo(Key.Constante.CONTROL_PERMITIR, false);
        parseQuery.findInBackground(new FindCallback<ParseObject>() {
            @Override
            public void done(List<ParseObject> objects, ParseException e) {
                if (e == null) {
                    if (!objects.isEmpty()) {
                        if (objects.get(0).getBoolean(Key.Constante.CONTROL_PERMITIR) == false) {
                            Intent i = new Intent(getApplicationContext(), AtualizarAppActivity.class);
                            i.putExtra(Key.Constante.CONTROL_MSG, objects.get(0).getString(Key.Constante.CONTROL_MSG));
                            // i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(i);
                        }

                    }

                } else {
                    Toast.makeText(getBaseContext(), Key.Constante.CONTROL_ERRO, Toast.LENGTH_SHORT).show();
                }

            }
        });


        DrawerImageLoader.init(new AbstractDrawerImageLoader() {
            @Override
            public void set(ImageView imageView, Uri uri, Drawable placeholder) {
                super.set(imageView, uri, placeholder);
                //Picasso.get().load(uri).placeholder(placeholder).into(imageView);
                Glide.with(imageView.getContext())
                        .load(uri)
                        .circleCrop()
                        .placeholder(placeholder)
                        .into(imageView);

            }

            @Override
            public void set(ImageView imageView, Uri uri, Drawable placeholder, String tag) {
                super.set(imageView, uri, placeholder, tag);
                Picasso.get().cancelRequest(imageView);
            }


        });

    }

    private String getNameVersionApp() {
        String nameVersion = "";
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            nameVersion = pInfo.versionName;
            //  int verCode = pInfo.versionCode;
        } catch (PackageManager.NameNotFoundException e) {

        }
        return nameVersion;
    }


    /// Metodo para limpar od dados do aplicativo completo
    public void clearApplicationData() {
        //  File cache = getCacheDir();
        File cache = getCacheDir();
        File appDir = new File(cache.getParent());
        if (appDir.exists()) {
            String[] children = appDir.list();
            for (String s : children) {
                if (!s.equals("lib")) {
                    deleteDir(new File(appDir, s));
                    Log.i("TAG", "**************** File /data/data/APP_PACKAGE/" + s + " DELETED *******************");
                }
            }
        }
    }

    public static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (int i = 0; i < children.length; i++) {
                boolean success = deleteDir(new File(dir, children[i]));
                if (!success) {
                    return false;
                }
            }
        }

        return dir.delete();
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
    }


    private void initRxTrueTime() {
        DisposableSingleObserver<Date> disposable = TrueTimeRx.build()
                .withConnectionTimeout(5000)
                .withRetryCount(5)
                .withSharedPreferencesCache(this)
                .withLoggingEnabled(true)
                .initializeRx("pool.ntp.org")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeWith(new DisposableSingleObserver<Date>() {
                    @Override
                    public void onSuccess(Date date) {
                        Log.d(TAG, "Success initialized TrueTime :" + date.toString());
                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.e(TAG, "something went wrong when trying to initializeRx TrueTime", e);
                    }
                });
    }


}
