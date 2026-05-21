package com.miriapp.oficial.activities;


import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.mikepenz.google_material_typeface_library.GoogleMaterial;
import com.mikepenz.materialdrawer.AccountHeader;
import com.mikepenz.materialdrawer.AccountHeaderBuilder;
import com.mikepenz.materialdrawer.Drawer;
import com.mikepenz.materialdrawer.DrawerBuilder;
import com.mikepenz.materialdrawer.model.PrimaryDrawerItem;
import com.mikepenz.materialdrawer.model.ProfileDrawerItem;
import com.mikepenz.materialdrawer.model.SectionDrawerItem;
import com.mikepenz.materialdrawer.model.interfaces.IDrawerItem;


import com.miriapp.oficial.MainActivity;
import com.miriapp.oficial.R;
import com.miriapp.oficial.adapter.ViewPagerAdapter;
import com.miriapp.oficial.adapter.ViewPagerAdapterFragment;
import com.miriapp.oficial.fragments.FragmentAnunciar;
import com.miriapp.oficial.fragments.FragmentAnuncio;
import com.miriapp.oficial.fragments.FragmentCategoria;
import com.miriapp.oficial.model.CustomListener;
import com.miriapp.oficial.model.TransfereToobarListener;
import com.parse.FindCallback;
import com.parse.LogOutCallback;
import com.parse.ParseException;
import com.parse.ParseFile;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import java.util.List;

public class DashBoardActivity extends AppCompatActivity implements
        TransfereToobarListener.onCustomerListenerToobar, CustomListener.onCustomerListener {
    private TabLayout tabLayout;
    private ViewPager viewPager;
    private Drawer drawer;
    ViewPagerAdapterFragment viewPagerAdapterFragment;
    ViewPagerAdapter viewPagerAdapter;
    private static final long ID_NA_DRAWER_FOOTER = 1;
    private static final long ID_MEU_PERFIL = 2;
    private static final long ID_MEU_ENDERECO = 3;
    private static final long ID_MEU_CREDITO = 4;
    private static final long ID_MEU_SAIR = 5;
    private static final long ID_MEU_ANUNCIO = 6;
    private static final long ID_INSERIR_ANUNCIO = 7;
    private static final long ID_AJUDA = 8;
    private static final long ID_ADESAO_CONTRATO = 9;
    private static final long ID_PROMOTOR = 10;
    Toolbar toolbar;
    private ProgressDialog loadAtualizarEndereco;
    Bitmap bitmap_fora = null;
    SharedPreferences preferences;
    String url_perfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        toolbar = findViewById(R.id.toolbar_main);
        toolbar.setSubtitle(getString(R.string.subtitle_dash));
        setSupportActionBar(toolbar);
        TransfereToobarListener.getInstance().setListener(this);
        TransfereToobarListener.getInstance().setToolbar(toolbar);
        CustomListener.getInstance().setListener(this);
        preferences = getSharedPreferences("perfil_preferences", MODE_PRIVATE);
        viewPager = findViewById(R.id.viewPager);
        configurarViewPager(viewPager);
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
               // Toast.makeText(DashBoardActivity.this, "Ola", Toast.LENGTH_LONG).show();
            }

            @Override
            public void onPageSelected(int position) {
              //  Toast.makeText(DashBoardActivity.this, "pagina selecionada"+position, Toast.LENGTH_LONG).show();
                if (position != 0) {
                    CustomListener.getInstance().changedState(true);
                }

            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        String url_ = preferences.getString("nova_url", url_perfil);
     //    Log.i("url_teste",url_ );
        if( ParseUser.getCurrentUser().getParseFile("foto")!=null){
            url_perfil = ParseUser.getCurrentUser() != null ? ParseUser.getCurrentUser().getParseFile("foto").getUrl():null;
        }

        if((url_!= null)&& !url_.isEmpty() &&!url_.equalsIgnoreCase(url_perfil)){
            url_perfil = url_;
        }
        tabLayout =  findViewById(R.id.tabs);
        tabLayout.setupWithViewPager(viewPager);
        viewPagerAdapterFragment = new ViewPagerAdapterFragment(getSupportFragmentManager());

       // new TarefaBuscarUrl().execute();


     //   getEffectInto();

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            boolean novo_user = extras.getBoolean("novo_user");
            if(novo_user = true){
                // diga alguma coisa para o novo usuario
            }
        }

     configuarDrawerLayout(toolbar);

    }

    private void getEffectInto() {
        if (Build.VERSION.SDK_INT > 21) {
          //  Slide slide = new Slide(Gravity.BOTTOM);
            getWindow().setEnterTransition(new android.transition.Explode());
        }

    }


    private void configuarDrawerLayout(Toolbar toolbar) {
        final PrimaryDrawerItem meuPerfil = new PrimaryDrawerItem()
                .withIcon(GoogleMaterial.Icon.gmd_person)
                .withIdentifier(ID_MEU_PERFIL).withName("Atualizar Meu Perfil")
           .withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);

        final PrimaryDrawerItem meuEndreco = new PrimaryDrawerItem()
                .withIcon(GoogleMaterial.Icon.gmd_place)
                .withIdentifier(ID_MEU_ENDERECO).withName("Meu Endereço e Contato")
                 .   withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);
        final PrimaryDrawerItem anunciar = new PrimaryDrawerItem()
                .withIdentifier(ID_INSERIR_ANUNCIO)
                .withName("Inserir Anúncio")
                .withIcon(GoogleMaterial.Icon.gmd_playlist_add)
              . withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);
                //   .withBadgeStyle(new BadgeStyle().withTextColor(Color.WHITE).withColorRes(R.color.md_orange_700));

        ;
        final PrimaryDrawerItem ajuda = new PrimaryDrawerItem()
                .withIdentifier(ID_AJUDA)
                .withIcon(GoogleMaterial.Icon.gmd_help)
                .withName("Ajuda e Suporte")
                . withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);
        final PrimaryDrawerItem adesao_contrato = new PrimaryDrawerItem()
                .withIdentifier(ID_ADESAO_CONTRATO)
                .withIcon(GoogleMaterial.Icon.gmd_border_color)
                .withName("Adesão e Contrato")
                . withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);
        final PrimaryDrawerItem anuncio = new PrimaryDrawerItem()
                .withIdentifier(ID_MEU_ANUNCIO)
                .withIcon(GoogleMaterial.Icon.gmd_playlist_add_check)
                .withName("Meus Anúncios")
       . withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);
                //    .withBadgeStyle(new BadgeStyle().withTextColor(Color.WHITE).withColorRes(R.color.md_orange_700))
                ;
        final PrimaryDrawerItem credito = new PrimaryDrawerItem()
                .withIdentifier(ID_MEU_CREDITO)
                .withIcon(GoogleMaterial.Icon.gmd_work)
                .withName("Meus Créditos")
                . withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);
                //    .withBadgeStyle(new BadgeStyle().withTextColor(Color.WHITE).withColorRes(R.color.md_orange_700))
                ;


        final PrimaryDrawerItem sair = new PrimaryDrawerItem()
                .withIdentifier(ID_MEU_SAIR)
                .withName("Deslogar").withIcon(GoogleMaterial.Icon.gmd_exit_to_app)
                .withTextColorRes(R.color.red)
                .withIconColorRes(R.color.red);
        final PrimaryDrawerItem promotor = new PrimaryDrawerItem()
                .withIdentifier(ID_PROMOTOR)
                .withName("Promoter").withIcon(GoogleMaterial.Icon.gmd_supervisor_account)
                .withTextColorRes(R.color.primaryTextColor)
                .withIconColorRes(R.color.colorPrimary);


        //  getFot();
        // Create the AccountHeader
        ProfileDrawerItem profile = new ProfileDrawerItem();
        profile.withTextColorRes(R.color.colorPrimary);
        profile.withName(ParseUser.getCurrentUser() != null ? ParseUser.getCurrentUser().getString("nome") : null);
        profile.withEmail(ParseUser.getCurrentUser() != null ? ParseUser.getCurrentUser().getEmail() : null);
        profile.withIcon(url_perfil !=null? url_perfil: "");
       // profile.withIcon(ParseUser.getCurrentUser() != null ? ParseUser.getCurrentUser().getParseFile("foto").getUrl():null);
        AccountHeader drawerReader = new AccountHeaderBuilder()
                .withActivity(this)
                .withHeaderBackground(getResources().getDrawable(R.drawable.fundo_caixa_gradiente_toobar))
                .addProfiles(profile).build();

        String codPromotor =  ParseUser.getCurrentUser().getString("promotorCod");
        if(codPromotor !=null &&  !codPromotor.isEmpty()){
            getDrawerBuilderPromoter(toolbar, meuPerfil, meuEndreco, anunciar, ajuda, adesao_contrato, anuncio, credito, sair, promotor, drawerReader);
        }else {
            getDrawerBuilder(toolbar, meuPerfil, meuEndreco, anunciar, ajuda, adesao_contrato, anuncio, credito, sair, drawerReader);
        }
        drawer.addStickyFooterItem(new PrimaryDrawerItem().withName("Sobre o App")
                .withTextColorRes(R.color.colorPrimaryDark)
                .withIconColorRes(R.color.colorPrimaryDark)
                .withIcon(GoogleMaterial.Icon.gmd_info)
                .withIdentifier(ID_NA_DRAWER_FOOTER));

    }

    private void getDrawerBuilder(Toolbar toolbar, PrimaryDrawerItem meuPerfil, PrimaryDrawerItem meuEndreco, PrimaryDrawerItem anunciar, PrimaryDrawerItem ajuda, PrimaryDrawerItem adesao_contrato, PrimaryDrawerItem anuncio, PrimaryDrawerItem credito, PrimaryDrawerItem sair, AccountHeader drawerReader) {
        drawer = new DrawerBuilder()
                 .withAccountHeader(drawerReader)
                .withActivity(this)
                .withToolbar(toolbar)
                .addDrawerItems(
                        new SectionDrawerItem().withName("Meus Dados"),
                        meuPerfil,
                        meuEndreco,
                        credito,
                        anuncio,
                        new SectionDrawerItem().withName("Ação do Sistema"),
                        anunciar,
                        sair,
                    new SectionDrawerItem().withName("Mais Informações"),
                        ajuda,
                        adesao_contrato

                ).withOnDrawerItemClickListener(new Drawer.OnDrawerItemClickListener() {
                    @Override
                    public boolean onItemClick(View view, int position, IDrawerItem drawerItem) {
                        // do something with the clicked item :D

                        configuraItemDrawer(position, drawerItem);

                        return true;
                    }
                })
                .build();
    }
    private void getDrawerBuilderPromoter(Toolbar toolbar, PrimaryDrawerItem meuPerfil, PrimaryDrawerItem meuEndreco,
                                          PrimaryDrawerItem anunciar, PrimaryDrawerItem ajuda,
                                          PrimaryDrawerItem adesao_contrato, PrimaryDrawerItem anuncio,
                                          PrimaryDrawerItem credito, PrimaryDrawerItem sair,PrimaryDrawerItem promoter, AccountHeader drawerReader) {
        drawer = new DrawerBuilder()
                .withAccountHeader(drawerReader)
                .withActivity(this)
                .withToolbar(toolbar)
                .addDrawerItems(
                        new SectionDrawerItem().withName("Meus Dados"),
                        meuPerfil,
                        meuEndreco,
                        credito,
                        anuncio,
                        new SectionDrawerItem().withName("Ação do Sistema"),
                        anunciar,
                        sair,
                        new SectionDrawerItem().withName("Mais Informações"),
                        ajuda,
                        adesao_contrato,
                        promoter

                ).withOnDrawerItemClickListener(new Drawer.OnDrawerItemClickListener() {
                    @Override
                    public boolean onItemClick(View view, int position, IDrawerItem drawerItem) {
                        // do something with the clicked item :D

                        configuraItemDrawer(position, drawerItem);

                        return true;
                    }
                })
                .build();
    }

    private void configuraItemDrawer(int position, IDrawerItem drawerItem) {
        if(position ==7){
            viewPager.setCurrentItem(position);
        }
        switch ((int) drawerItem.getIdentifier()) {
            case (int) ID_MEU_ENDERECO:
                loadAtualizarEndereco = ProgressDialog.show(DashBoardActivity.this, "", "aguarde!....", true, false);

                ParseQuery<ParseObject> queryEndereco = ParseQuery.getQuery("Endereco");
                queryEndereco.whereEqualTo("usuario", ParseUser.getCurrentUser().getObjectId());
                queryEndereco.findInBackground(new FindCallback<ParseObject>() {
                    @Override
                    public void done(List<ParseObject> objects, ParseException e) {
                        if (e == null) {
                            if (!objects.isEmpty()) {
                                Intent intenEndereco = new Intent(DashBoardActivity.this, EnderecoActivity.class);
                                intenEndereco.putExtra("acao", "atualizar");
                                startActivity(intenEndereco);
                            } else {
                                Intent intenEndereco = new Intent(DashBoardActivity.this, EnderecoActivity.class);
                                intenEndereco.putExtra("acao", "cadastrar");
                                startActivity(intenEndereco);
                            }

                        } else {

                        }
                        if(loadAtualizarEndereco.isShowing()){
                            loadAtualizarEndereco.dismiss();
                        }
                    }
                });
                break;
            case (int) ID_MEU_ANUNCIO:
                final Intent intentMeuAnuncio = new Intent(DashBoardActivity.this, MeuAnuncioActivity.class);
                startActivity(intentMeuAnuncio);
                break;
            case (int) ID_MEU_SAIR:
                if (ParseUser.getCurrentUser() != null) {
                    final ProgressDialog dialog = ProgressDialog.show(DashBoardActivity.this, null,
                            "Saindo do app!...");
                    ParseUser.logOutInBackground(new LogOutCallback() {
                        @Override
                        public void done(ParseException e) {
                            if (e == null) {
                                final Intent intenSair = new Intent(DashBoardActivity.this, MainActivity.class);
                                startActivity(intenSair);
                                finish();
                            } else {
                                Toast.makeText(getApplication(), "falha ao Sair", Toast.LENGTH_SHORT).show();
                            }
                            dialog.dismiss();
                        }
                    });
                }
                break;
            case (int) ID_MEU_PERFIL:
                Intent intentPerfil = new Intent(DashBoardActivity.this, MinhaContaActivity.class);
                intentPerfil.putExtra("imagem_perfil",url_perfil );
                startActivity(intentPerfil);
                break;
            case (int) ID_MEU_CREDITO:
                Intent intent = new Intent(this, MovimentacaoFinanceiraActivity.class);
                startActivity(intent);
                break;
            case (int) ID_AJUDA:
                Intent intentAjuda = new Intent(this, AjudaActivity.class);
                startActivity(intentAjuda);
                break;
            case (int) ID_ADESAO_CONTRATO:
                Intent intentAdesao = new Intent(this, ContratoAdesaoActivity.class);
                startActivity(intentAdesao);
                break;
            case (int) ID_PROMOTOR:
                startActivity(new Intent(DashBoardActivity.this, PromotorActivity.class));
                break;
            case (int) ID_NA_DRAWER_FOOTER:
                Intent intentSobre = new Intent(DashBoardActivity.this, SobreAppActivity.class);
              // Intent intentSobre = new Intent(DashBoardActivity.this,BemVindoActivityUser.class);
                startActivity(intentSobre);
                break;

        }
        drawer.closeDrawer();
    }


    private void configurarViewPager(ViewPager viewPager) {
        viewPagerAdapter = new ViewPagerAdapter(getSupportFragmentManager());
        viewPagerAdapter.addFragment( new FragmentAnuncio(), "Anúncios");
        viewPagerAdapter.addFragment( new FragmentCategoria(), "Categoria");
        viewPagerAdapter.addFragment(new FragmentAnunciar(), "Anunciar");
        viewPager.setOffscreenPageLimit(3);// define a quantidade de paginas visiveis
        viewPager.setAdapter(viewPagerAdapter);

    }

    @Override
    public Toolbar mudarToobar(Toolbar toolbar) {
        return this.toolbar;
    }

    @Override
    public void stateChanged() {

    }

    private class TarefaBuscarUrl extends AsyncTask<Void, Void, byte[]> {

        @Override
        protected byte[] doInBackground(Void... voids) {
            byte [] s = null;
            ParseQuery<ParseUser> queryUser = ParseUser.getQuery();
            queryUser.whereEqualTo("objectId", ParseUser.getCurrentUser().getObjectId());

            try {
                List<ParseUser> users  = queryUser.find();
                ParseUser user = users.get(0);
                ParseFile file =user.getParseFile("foto");
                if(file !=null){
                    s  = file.getData();
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }

            return s;
        }

        @Override
        protected void onPostExecute(final byte[] s) {
            if(s != null ){
             //  final Bitmap bitmapImage = BitmapFactory.decodeByteArray(s, 0, s.length);
                Log.i("tetBitema", "Antes");
                bitmap_fora= BitmapFactory.decodeByteArray(s, 0, s.length);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                       //  bitmap_fora = bitmapImage;
                         bitmap_fora= BitmapFactory.decodeByteArray(s, 0, s.length);
                       // Log.i("tetBitema", "depois");
                    }
                });

             //   configuarDrawerLayout(toolbar, bitmapImage);

            }else{
             //   configuarDrawerLayout(toolbar, null);
            }
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
       // new AlertDialog.Builder(this).setTitle("Ola").show().setCancelable(false);
    }
}