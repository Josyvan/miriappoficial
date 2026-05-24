package com.miriapp.oficial.activities;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.miriapp.oficial.R;
import com.miriapp.oficial.util.Messagem;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ProgressCallback;
import com.parse.SaveCallback;
import com.squareup.picasso.Picasso;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;



public class ImagemProdutoActivity extends AppCompatActivity implements SaveCallback , ProgressCallback{
    ImageButton bbtnImg1,bbtnImg2,bbtnImg3;
    Button btnJaEnvieiImagen;
    private  static  int SELECIONAR_IMG1=1;
    private  static  int SELECIONAR_IMG2=2;
    private  static  int SELECIONAR_IMG3=3;
    private  static  String IMAGE_1="img1";
    private  static  String IMAGE_2="img2";
    private  static  String IMAGE_3="img3";
    private  static  int  PERMISSAO_REQUEST =9;

    ProgressDialog progressDialog;
    LinkedList listaParsefile = new LinkedList();
    LinkedList<String> idImagem = new LinkedList<>();
    boolean status1,status2,status3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_imagem_produto);

        Toolbar toolbar  = findViewById(R.id.toolbar_inserir_imagem);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Imagens do produto");
        bbtnImg1 = findViewById(R.id.btnFoto1);
        bbtnImg2 =  findViewById(R.id.btnFoto2);
        bbtnImg3 =  findViewById(R.id.btnFoto3);
        btnJaEnvieiImagen = findViewById(R.id.btnJaEnvieiImagem);

       // bbtnImg1.setEnabled(false);
      //  bbtnImg2.setEnabled(false);
     //   bbtnImg3.setEnabled(false);
        Bundle extras = getIntent().getExtras();
        if(extras != null) {
            final String idImg1 = extras.getString("img1");
            if(idImg1 != null && !idImg1.isEmpty()){
                Picasso.get().load(idImg1).into(bbtnImg1);
                status1 =true;
            }
            final String idImg2 = extras.getString("img2");
            if(idImg2 != null && !idImg2.isEmpty()){
                Picasso.get().load(idImg2).into(bbtnImg2);
                status2 =true;
            }
            final String idImg3 = extras.getString("img3");
            if(idImg3 != null && !idImg3.isEmpty()){
                Picasso.get().load(idImg3).into(bbtnImg3);
                status3 =true;
            }

        }


        if(ContextCompat.checkSelfPermission(this, getPermissaoGaleria())!=  PackageManager.PERMISSION_GRANTED)
        {if(ActivityCompat.shouldShowRequestPermissionRationale(this,getPermissaoGaleria()))  {}  else{
            ActivityCompat.requestPermissions(this,new  String[]{getPermissaoGaleria()},PERMISSAO_REQUEST);}}

        bbtnImg1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ActivityCompat.checkSelfPermission(ImagemProdutoActivity.this, getPermissaoGaleria()) == PackageManager.PERMISSION_GRANTED) {
                   if(!(status1 && status2 && status3 )){
                       abrirGaleria(SELECIONAR_IMG1);
                   }else{
                     mostrarAvisoImagem();
                   }
                }else {
                    final String[] PERMISSIONS_STORAGE = {getPermissaoGaleria()};
                    //Asking request Permissions
                    ActivityCompat.requestPermissions(ImagemProdutoActivity.this, PERMISSIONS_STORAGE, 9);
                }

            }

        });
        bbtnImg2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ActivityCompat.checkSelfPermission(ImagemProdutoActivity.this, getPermissaoGaleria()) == PackageManager.PERMISSION_GRANTED) {
                    if(!(status1 && status2 && status3 )){
                        abrirGaleria(SELECIONAR_IMG2);
                    }else{
                        mostrarAvisoImagem();
                    }
                }else {
                    final String[] PERMISSIONS_STORAGE = {getPermissaoGaleria()};
                    //Asking request Permissions
                    ActivityCompat.requestPermissions(ImagemProdutoActivity.this, PERMISSIONS_STORAGE, 9);
                }

            }
        });

        bbtnImg3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ActivityCompat.checkSelfPermission(ImagemProdutoActivity.this, getPermissaoGaleria()) == PackageManager.PERMISSION_GRANTED) {
                    if(!(status1 && status2 && status3 )){
                        abrirGaleria(SELECIONAR_IMG3);
                    }else{
                        mostrarAvisoImagem();
                    }
                }else {
                    final String[] PERMISSIONS_STORAGE = {getPermissaoGaleria()};
                    //Asking request Permissions
                    ActivityCompat.requestPermissions(ImagemProdutoActivity.this, PERMISSIONS_STORAGE, 9);
                }
            }
        });
        btnJaEnvieiImagen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setResult(RESULT_OK);
                finish();
               // irDashbboard();

            }
        });


    }


    private void abrirGaleria(int codSelecionarImagem) {

        Intent intent =
                new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.setType("image/*");

        intent.addFlags(
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION);

        startActivityForResult(
                intent,
                codSelecionarImagem);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {

            case 1:
                if(resultCode == RESULT_OK &&
                        data != null &&
                        data.getData() != null) {
                    Uri selectedImage = data.getData();
                    getContentResolver()
                            .takePersistableUriPermission(
                                    selectedImage,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    getShowProgressBar();
                    UploadImagem(selectedImage,1 );
                    Picasso.get().load(selectedImage).into(bbtnImg1);
                } else {
                    Toast.makeText(ImagemProdutoActivity.this, "você cancelou ", Toast.LENGTH_SHORT).show();
                }

                break;

            case 2:
                if(resultCode == RESULT_OK &&
                        data != null &&
                        data.getData() != null) {
                    Uri selectedImage2 = data.getData();
                    getContentResolver()
                            .takePersistableUriPermission(
                                    selectedImage2,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    getShowProgressBar();
                    UploadImagem(selectedImage2,  2);
                    Picasso.get().load(selectedImage2).into(bbtnImg2);

                } else {
                    Toast.makeText(ImagemProdutoActivity.this, "você cancelou ", Toast.LENGTH_SHORT).show();
                }
                break;

            case 3:
                if(resultCode == RESULT_OK &&
                        data != null &&
                        data.getData() != null) {
                    Uri selectedImage3 = data.getData();
                    getContentResolver()
                            .takePersistableUriPermission(
                                    selectedImage3,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    getShowProgressBar();
                    UploadImagem(selectedImage3, 3);
                    Picasso.get().load(selectedImage3).into(bbtnImg3);
                    ;

                } else {
                    Toast.makeText(ImagemProdutoActivity.this, "você cancelou ", Toast.LENGTH_SHORT).show();
                }
                break;
        }


    }

    private void UploadImagem(Uri selectedImage, final int ordem) {

        try {

            Bitmap bitmap;

            if(android.os.Build.VERSION.SDK_INT >= 28){

                ImageDecoder.Source source =
                        ImageDecoder.createSource(
                                getContentResolver(),
                                selectedImage);

                bitmap = ImageDecoder.decodeBitmap(source);

            }else{

                bitmap =
                        MediaStore.Images.Media.getBitmap(
                                this.getContentResolver(),
                                selectedImage);
            }

            // REDUZ TAMANHO
            int largura = bitmap.getWidth();
            int altura = bitmap.getHeight();

            int novaLargura = 1024;
            int novaAltura = (altura * novaLargura) / largura;

            Bitmap bitmapReduzido = Bitmap.createScaledBitmap(
                    bitmap,
                    novaLargura,
                    novaAltura,
                    true
            );

            // COMPRESSÃO JPEG
            ByteArrayOutputStream streamImagem1 = new ByteArrayOutputStream();

            bitmapReduzido.compress(
                    Bitmap.CompressFormat.JPEG,
                    70,
                    streamImagem1
            );

            byte[] byteArray = streamImagem1.toByteArray();
                    SimpleDateFormat dateFormat =
                    new SimpleDateFormat(
                            "yyyyMMdd_HHmmss_SSS",
                            new Locale("pt", "BR"));

            String nomeImagem = dateFormat.format(new Date());

            final ParseFile f =
                    new ParseFile(nomeImagem + "imagem.jpg", byteArray);

            Bundle extras = getIntent().getExtras();

            if(extras != null){

                final String idProduto = extras.getString("idproduto");

                if(listaParsefile.isEmpty() || ordem ==1){

                    ParseQuery<ParseObject> queryImgProduto =
                            ParseQuery.getQuery("ImagemProduto");

                    queryImgProduto.whereEqualTo("produto",idProduto);

                    queryImgProduto.findInBackground(new FindCallback<ParseObject>() {

                        @Override
                        public void done(List<ParseObject> objects, ParseException e) {

                            if(e== null){

                                if (objects.isEmpty()){

                                    salvarFotoProduto(f, ordem);

                                    listaParsefile.add(0,'1');
                                    listaParsefile.add(1,'2');
                                    listaParsefile.add(2,'3');

                                }else {

                                    idImagem.add(0,objects.get(0).getObjectId());

                                    if(ordem !=1){

                                        ArrayList<ParseFile> listaParse = new ArrayList<>();

                                        ParseObject imagemObjeto = objects.get(0);

                                        ParseFile arquivoImagem1 =
                                                imagemObjeto.getParseFile("img1");

                                        if(arquivoImagem1 != null){
                                            listaParse.add(arquivoImagem1);
                                        }

                                        ParseFile arquivoImagem2 =
                                                imagemObjeto.getParseFile("img2");

                                        if(arquivoImagem2 != null){
                                            listaParse.add(arquivoImagem2);
                                        }

                                        ParseFile arquivoImagem3 =
                                                imagemObjeto.getParseFile("img3");

                                        if(arquivoImagem3 != null){
                                            listaParse.add(arquivoImagem3);
                                        }

                                        int i = listaParse.size();

                                        switch (i){

                                            case 1:

                                                salvarFotoProduto(f, 2);

                                                break;

                                            case 2:

                                                salvarFotoProduto(f, 3);

                                                break;
                                        }

                                    }else {

                                        salvarFotoProduto(f, ordem);
                                    }
                                }

                            }else{
                                e.printStackTrace();
                            }
                        }
                    });

                }else {

                    salvarFotoProduto(f, ordem);
                }

            }else{

                Toast.makeText(
                        ImagemProdutoActivity.this,
                        "A imagem não está associada a nenhum produto",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (Exception e) {

            e.printStackTrace();

            Toast.makeText(
                    this,
                    "Erro ao processar imagem",
                    Toast.LENGTH_SHORT
            ).show();
        }

    }


    private void getShowProgressBar() {
        progressDialog = new ProgressDialog(ImagemProdutoActivity.this);
        progressDialog.setTitle("Aguarde...");
        progressDialog.setMessage(Messagem.ESTAMOS_SALVANDO_NO_BANCO);
        progressDialog.show();
    }

    /**
     * Método para ir para dashboard
     */

    private void irDashbboard() {
        Intent i = new Intent(ImagemProdutoActivity.this, DashBoardActivity.class);
        startActivity(i);
        finish();
    }
   public void  mostrarAvisoImagem(){
       new MaterialAlertDialogBuilder(ImagemProdutoActivity.this)
               .setMessage("Desculpe ! Mas ão será possível alterar as imagens do produto. Se por acaso " +
                       "você colocou alguma foto indesejada no produto , exclui-o e faça outro anuncio.").setNegativeButton("ok", null).show();
   }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        boolean permissionGranted = false;
        switch (requestCode) {
            case 9:
                 permissionGranted =
                        grantResults.length > 0 &&
                                grantResults[0] ==
                                        PackageManager.PERMISSION_GRANTED;
                break;
        }
        if (permissionGranted) {
            //efetuarligacao();
        } else {
            Toast.makeText(ImagemProdutoActivity.this, "Você precisa permiti para que possamos inclui suas fotos ao seu produto.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     *
     * @param parseFile a foto
     * @param ordem  a ordem da foto
     */
    public void salvarFotoProduto(ParseFile parseFile, int ordem){
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            parseFile.saveInBackground(this, this);
            final ParseObject parseObject = new ParseObject("ImagemProduto");
            parseObject.put("produto", extras.getString("idproduto"));
           if(!idImagem.isEmpty()){
               // parseObject.put("objectId", idImagem.toString());
               parseObject.setObjectId(idImagem.get(0));
               System.out.println("id_imagem dentro=="+idImagem.get(0));
            }
//            System.out.println("id_imagem fora=="+idImagem.get(0));
            if(ordem==1){
                parseObject.put(IMAGE_1,parseFile);
                try {
                    salvarAvatarProduto(getAvatar(parseFile),extras.getString("idproduto") );
                } catch (ParseException e) {
                }
            }
            if(ordem==2){
                parseObject.put(IMAGE_2,parseFile);
            }
            if(ordem==3){
                parseObject.put(IMAGE_3,parseFile);
            }
            parseObject.saveInBackground(new SaveCallback() {
                @Override
                public void done(ParseException e) {
                    if(e == null){
                        idImagem.add(0,parseObject.getObjectId());
                        Toast.makeText(ImagemProdutoActivity.this, "Imagem salva com sucesso", Toast.LENGTH_SHORT).show();
                    }else {
                        Toast.makeText(ImagemProdutoActivity.this, "Não foi possivel salvar a imagem", Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }

                    progressDialog.dismiss();
                }
            });
        } else {
            Toast.makeText(ImagemProdutoActivity.this, "A imagem não estar associada a nenhum produto ", Toast.LENGTH_SHORT).show();
            progressDialog.dismiss();
        }
    }

    @Override
    public void done(Integer percentDone) {
    }

    @Override
    public void done(ParseException e) {
        if(e == null){
         Toast.makeText(this, "Imagem salva com sucesso", Toast.LENGTH_SHORT).show();
        }else {
            Toast.makeText(this, "Não foi possivel salvar a imagem", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }

        progressDialog.dismiss();

    }

 public void salvarAvatarProduto(ParseFile f, String idProduto){
     final ParseObject produtoObject = new ParseObject("produto");
     produtoObject.put("avatar", f);
     produtoObject.setObjectId(idProduto);
     produtoObject.saveInBackground();
 }


 public ParseFile getAvatar(ParseFile f) throws ParseException {
    byte [] array = f.getData();
     BitmapFactory.Options o2 = new BitmapFactory.Options();
     o2.inSampleSize=4;
     ByteArrayOutputStream stream = new ByteArrayOutputStream();
     Bitmap bitmapImage = BitmapFactory.decodeByteArray(array,0, array.length, o2);
     bitmapImage.compress(Bitmap.CompressFormat.JPEG, 100,stream);
     byte [] byteArray = stream.toByteArray();
     SimpleDateFormat dateFormat = new SimpleDateFormat("ddmmaaaahhmmss", new Locale("pt-BR"));
     String nomeImagem = dateFormat.format(new Date());
     final ParseFile file = new ParseFile(nomeImagem + "imagem.jpg", byteArray);
     return  file;

 }

    private String getPermissaoGaleria(){

        if(android.os.Build.VERSION.SDK_INT >= 33){

            return Manifest.permission.READ_MEDIA_IMAGES;

        }else{

            return Manifest.permission.READ_EXTERNAL_STORAGE;
        }
    }
}
