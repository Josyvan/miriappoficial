package com.miriapp.oficial;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityOptionsCompat;
import androidx.viewpager.widget.ViewPager;

import com.miriapp.oficial.activities.AjudaActivity;
import com.miriapp.oficial.activities.EnderecoActivity;
import com.miriapp.oficial.activities.MeuAnuncioActivity;
import com.miriapp.oficial.activities.MinhaContaActivity;
import com.miriapp.oficial.activities.MovimentacaoFinanceiraActivity;
import com.miriapp.oficial.fragments.FragmentAnunciar;

import android.animation.Animator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewAnimationUtils;
import android.view.animation.AccelerateInterpolator;
import android.widget.Toast;

import com.google.android.material.tabs.TabLayout;
import com.mikepenz.google_material_typeface_library.GoogleMaterial;
import com.mikepenz.materialdrawer.AccountHeader;
import com.mikepenz.materialdrawer.AccountHeaderBuilder;
import com.mikepenz.materialdrawer.Drawer;
import com.mikepenz.materialdrawer.DrawerBuilder;
import com.mikepenz.materialdrawer.model.PrimaryDrawerItem;
import com.mikepenz.materialdrawer.model.ProfileDrawerItem;
import com.mikepenz.materialdrawer.model.SecondaryDrawerItem;
import com.mikepenz.materialdrawer.model.SectionDrawerItem;
import com.mikepenz.materialdrawer.model.interfaces.IDrawerItem;
import com.miriapp.oficial.activities.ContratoAdesaoActivity;
import com.miriapp.oficial.activities.DashBoardActivity;
import com.miriapp.oficial.activities.LoginActivity;
import com.miriapp.oficial.activities.SobreAppActivity;
import com.miriapp.oficial.adapter.ViewPagerAdapter;
import com.miriapp.oficial.fragments.FragmentAnuncio;
import com.miriapp.oficial.fragments.FragmentCategoria;
import com.miriapp.oficial.model.CustomListener;
import com.miriapp.oficial.model.TransfereToobarListener;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import java.util.List;

public class MainActivity extends AppCompatActivity implements CustomListener.onCustomerListener ,
        TransfereToobarListener.onCustomerListenerToobar{
   /* public static final String EXTRA_CIRCULAR_REVEAL_X = "EXTRA_CIRCULAR_REVEAL_X";
    public static final String EXTRA_CIRCULAR_REVEAL_Y = "EXTRA_CIRCULAR_REVEAL_Y";*/
    View rootLayout;

  /*  private int revealX;
    private int revealY;*/
    private boolean usuarioLogado = false;
    Toolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager viewPager;
    private Drawer drawer;
    private String ultimaUrlPerfil;
   // private ProgressDialog loadAtualizarEndereco;
    private SharedPreferences preferences;
    private String url_perfil;
    private static final long ID_SOBRE_APP = 1;
    private static final long ID_ENTRE = 2;
    private static final long ID_INSERIR_ANUNCIO = 3;
    private static final long ID_SAIR = 4;
    private static final long ID_FILTRO = 5;
    private static final long ID_ADESAO_CONTRATO = 6;
    private static final long ID_NA_DRAWER_FOOTER = 10;
    private static final long ID_MEU_PERFIL = 11;
    private static final long ID_MEU_ENDERECO = 12;
    private static final long ID_MEU_CREDITO = 13;
    private static final long ID_MEU_SAIR = 14;
    private static final long ID_MEU_ANUNCIO = 15;
    private static final long ID_AJUDA = 16;
    private static final long ID_PROMOTOR = 17;


    @Override
    protected void onStart() {
        super.onStart();
       /* if(ParseUser.getCurrentUser() != null){
            irDashbboard();
        }*/
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar_main);
        setSupportActionBar(toolbar);
        preferences = getSharedPreferences("perfil_preferences",
                        MODE_PRIVATE);

        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabs);

        verificarUsuario();
        usuarioLogado =
                ParseUser.getCurrentUser() != null;

      //  CustomListener.getInstance().setListener(this);
        TransfereToobarListener.getInstance().setListener(this);
        TransfereToobarListener.getInstance().setToolbar(toolbar);
        rootLayout = findViewById(R.id.act_main);
        rootLayout.setVisibility(View.VISIBLE);
      /*  getWindow().setExitTransition(new android.transition.Explode());
        getWindow().setEnterTransition(new Explode());*/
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


    }

    private void configuraItemDrawer(int position, IDrawerItem drawerItem) {
        if(position ==5){
            viewPager.setCurrentItem(position);
        }
        switch ((int) drawerItem.getIdentifier()) {
            case (int) ID_ENTRE:
                Intent i = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(i);
                break;
            case (int) ID_INSERIR_ANUNCIO:
                Intent intentLogin = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intentLogin);
                break;
            case (int) ID_ADESAO_CONTRATO:
                Intent intentAjuda = new Intent(this, ContratoAdesaoActivity.class);
                startActivity(intentAjuda);
                break;
            case (int) ID_SAIR:
                finish();
                break;
            case (int) ID_SOBRE_APP:
                Intent intentSobre = new Intent(MainActivity.this, SobreAppActivity.class);
                startActivity(intentSobre);
                break;

        }
        drawer.closeDrawer();
    }
    private void configurarViewPagerVisitante() {
        ViewPagerAdapter viewPagerAdapter =
                new ViewPagerAdapter(getSupportFragmentManager());

        viewPagerAdapter.addFragment(
                new FragmentAnuncio(),
                "Anúncios");

        viewPagerAdapter.addFragment(
                new FragmentCategoria(),
                "Categoria");

        viewPager.setOffscreenPageLimit(1);

        viewPager.setAdapter(viewPagerAdapter);

        tabLayout.setupWithViewPager(viewPager);

    }

    private void configurarDrawerVisitante(){
        final SecondaryDrawerItem itemPerfil = new SecondaryDrawerItem()
                .withIcon(GoogleMaterial.Icon.gmd_person)
                .withIdentifier(ID_ENTRE).withName(R.string.action_entre)
                .withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);
        final SecondaryDrawerItem anunciar = new SecondaryDrawerItem()
                .withIdentifier(ID_INSERIR_ANUNCIO)
                .withName(R.string.action_anunciar_gratis)
                .withIcon(GoogleMaterial.Icon.gmd_add_alert)
                .withSelectedTextColorRes(R.color.colorPrimary)
                .withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);
        //// .withSelectedColorRes(R.color.primary_dark)
        final PrimaryDrawerItem adesao_contrato = new PrimaryDrawerItem()
                .withIdentifier(ID_ADESAO_CONTRATO)
                .withIcon(GoogleMaterial.Icon.gmd_border_color)
                .withName("Adesão e Contrato")
                . withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);
        final SecondaryDrawerItem sair = new SecondaryDrawerItem()
                .withIdentifier(ID_SAIR)
                .withName(R.string.action_sair)
                .withIcon(GoogleMaterial.Icon.gmd_exit_to_app)
                .withTextColorRes(R.color.red)
                .withIconColorRes(R.color.red);
        final SecondaryDrawerItem filtrar = new SecondaryDrawerItem()
                .withIdentifier(ID_FILTRO)
                .withName(R.string.busca_categoria)
                .withIcon(GoogleMaterial.Icon.gmd_find_replace)
                .withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);

        final SecondaryDrawerItem sobre = new SecondaryDrawerItem()
                .withIdentifier(ID_SOBRE_APP)
                .withName(R.string.sobre_app)
                .withIcon(GoogleMaterial.Icon.gmd_info)
                .withTextColorRes(R.color.colorPrimary)
                .withIconColorRes(R.color.colorPrimaryDark);

        AccountHeader drawerReader =
                new AccountHeaderBuilder()
                        .withActivity(this)
                        .withHeaderBackground(
                                getResources().getDrawable(
                                        R.drawable.fundo_caixa_gradiente_toobar))
                        .addProfiles(
                                new ProfileDrawerItem()
                                        .withName("Seu nome")
                                        .withEmail("seuemail@exemplo.com")
                                        .withIcon(R.drawable.ic_user_24dp)
                        )
                        .build();
        //  .withHeaderBackground(R.drawable.logo_drawer)

        drawer = new DrawerBuilder()
                .withAccountHeader(drawerReader)
                .withActivity(this)
                .withToolbar(toolbar)
                .addDrawerItems(
                        new SectionDrawerItem().withName("Conta do Usuario"),
                        itemPerfil,
                        new SectionDrawerItem().withName("Ações do Sistema"),
                        anunciar,
                        filtrar,
                        sair,
                        adesao_contrato,
                        sobre



                )
                .withOnDrawerItemClickListener(new Drawer.OnDrawerItemClickListener() {
                    @Override
                    public boolean onItemClick(View view, int position, IDrawerItem drawerItem) {
                        // do something with the clicked item :D
                        // Toast.makeText(MainActivity.this, "Position"+position, Toast.LENGTH_SHORT).show();
                       configuraItemDrawer(position, drawerItem);



                        return true;
                    }
                })
                .build();

    }


    private void configurarUsuarioLogado(){

        toolbar.setSubtitle("Usuário");
        if(ParseUser.getCurrentUser()
                .getParseFile("foto") != null){

            url_perfil =
                    ParseUser.getCurrentUser()
                            .getParseFile("foto")
                            .getUrl();
        }

        configurarViewPagerLogado();

        configurarDrawerLogado();

    }
    private void configurarViewPagerLogado(){

        viewPager = findViewById(R.id.viewPager);

        ViewPagerAdapter adapter =
                new ViewPagerAdapter(getSupportFragmentManager());

        adapter.addFragment(new FragmentAnuncio(), "Anúncios");
        adapter.addFragment(new FragmentCategoria(), "Categoria");
        adapter.addFragment(new FragmentAnunciar(), "Anunciar");

        viewPager.setOffscreenPageLimit(3);

        viewPager.setAdapter(adapter);

        tabLayout = findViewById(R.id.tabs);
        tabLayout.setupWithViewPager(viewPager);

    }
    private void configurarDrawerLogado(){
        ParseUser usuario = ParseUser.getCurrentUser();
        if(usuario == null){
            configurarUsuarioVisitante();
            return;
        }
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

    private void configuraItemDrawerLogado(
            IDrawerItem drawerItem){

        switch ((int) drawerItem.getIdentifier()) {

            case (int) ID_MEU_PERFIL:

                Intent intentPerfil =
                        new Intent(
                                this,
                                MinhaContaActivity.class
                        );

                intentPerfil.putExtra(
                        "imagem_perfil",
                        url_perfil
                );
                startActivity(intentPerfil);

                break;

            case (int) ID_MEU_ENDERECO:
                ParseQuery<ParseObject> queryEndereco = ParseQuery.getQuery("Endereco");
                queryEndereco.whereEqualTo("usuario", ParseUser.getCurrentUser().getObjectId());
                queryEndereco.findInBackground(new FindCallback<ParseObject>() {
                    @Override
                    public void done(List<ParseObject> objects, ParseException e) {
                        if (e == null) {
                            Intent intenEndereco = new Intent(MainActivity.this, EnderecoActivity.class);
                            if (!objects.isEmpty()) {
                                ParseObject o = objects.get(0);
                                intenEndereco.putExtra("acao", "atualizar");
                                intenEndereco.putExtra("codEndereco", o.getObjectId());
                                intenEndereco.putExtra("rua", o.getString("rua"));
                                intenEndereco.putExtra("bairro", o.getString("bairro"));
                                intenEndereco.putExtra("telefone", o.getString("telefone"));
                                intenEndereco.putExtra("telefone2", o.getString("telefone2"));
                            } else {
                                intenEndereco.putExtra("acao", "cadastrar");
                            }
                            startActivity(intenEndereco);
                        }
                    }
                });
                break;

            case (int) ID_MEU_ANUNCIO:

                startActivity(
                        new Intent(this,
                                MeuAnuncioActivity.class));

                break;

            case (int) ID_MEU_CREDITO:

                startActivity(
                        new Intent(this,
                                MovimentacaoFinanceiraActivity.class));

                break;

            case (int) ID_AJUDA:

                startActivity(
                        new Intent(this,
                                AjudaActivity.class));

                break;

            case (int) ID_MEU_SAIR:
             /*   drawer.closeDrawer();

                ParseUser.logOut();

                usuarioLogado = false;

                viewPager.setAdapter(null);

                toolbar.postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        configurarUsuarioVisitante();

                    }
                }, 250);*/

                drawer.closeDrawer();

                ParseUser.logOut();

                Intent intent = new Intent(MainActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

                startActivity(intent);
                finish();

                return;

            case (int) ID_ADESAO_CONTRATO:

                startActivity(
                        new Intent(
                                this,
                                ContratoAdesaoActivity.class
                        )
                );

                break;
            case (int) ID_NA_DRAWER_FOOTER:

                startActivity(
                        new Intent(
                                this,
                                SobreAppActivity.class
                        )
                );

                break;

        }

        drawer.closeDrawer();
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

                      //  configuraItemDrawer(position, drawerItem);
                        configuraItemDrawerLogado(drawerItem);
                        return true;
                    }
                })
                .build();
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

                     //   configuraItemDrawer(position, drawerItem);
                        configuraItemDrawerLogado(drawerItem);

                        return true;
                    }
                })
                .build();
    }
    /** metodo com trnsition
     private void irDashbboard() {
     Bundle bundle  = ActivityOptionsCompat.makeSceneTransitionAnimation(MainActivity.this).toBundle();
     Intent intent = new Intent(MainActivity.this, DashBoardActivity.class);
     if (Build.VERSION.SDK_INT < 23) {
     startActivity(intent);
     finish();
     }else {
     startActivity(intent, bundle);
     finish();
     }
     }   */
    private void verificarUsuario(){

        if(ParseUser.getCurrentUser() != null){

            configurarUsuarioLogado();

        } else {

            configurarUsuarioVisitante();
        }

    }

    private void configurarUsuarioVisitante(){

        toolbar.setSubtitle(getString(R.string.subtitle_dash));

        configurarViewPagerVisitante();

        configurarDrawerVisitante();

    }

    private void irDashbboard() {
        Bundle bundle  = ActivityOptionsCompat.makeSceneTransitionAnimation(MainActivity.this).toBundle();
        Intent intent = new Intent(MainActivity.this, DashBoardActivity.class);
        if (Build.VERSION.SDK_INT < 23) {
            startActivity(intent);
            finish();
        }else {
            startActivity(intent, bundle);
            finish();
        }
    }

    protected void revealActivity(int x, int y) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            float finalRadius = (float) (Math.max(rootLayout.getWidth(), rootLayout.getHeight()) * 1.1);

            // create the animator for this view (the start radius is zero)
            Animator circularReveal = ViewAnimationUtils.createCircularReveal(rootLayout, x, y, 0, finalRadius);
            circularReveal.setDuration(400);
            circularReveal.setInterpolator(new AccelerateInterpolator());

            // make the view visible and start the animation
            rootLayout.setVisibility(View.VISIBLE);
            circularReveal.start();
        } else {
            finish();
        }

    }

    @Override
    protected void onResume() {
        super.onResume();

        String novaUrl =
                preferences.getString(
                        "nova_url",
                        null
                );

        if(novaUrl != null
                && !novaUrl.isEmpty()
                && !novaUrl.equals(ultimaUrlPerfil)){

            url_perfil = novaUrl;

            ultimaUrlPerfil = novaUrl;

            if(drawer != null){

                drawer.removeAllItems();

                drawer = null;
            }

            configurarDrawerLogado();
        }

        atualizarInterface();
    }
    private void atualizarInterface(){

        boolean logado =
                ParseUser.getCurrentUser() != null;

        if(logado == usuarioLogado){
            return;
        }

        usuarioLogado = logado;

        if(logado){

            configurarUsuarioLogado();

        } else {

            configurarUsuarioVisitante();
        }
    }
    @Override
    public void stateChanged() {
       // CustomListener.getInstance().getState();
        // implementção tirada de : https://stackoverflow.com/questions/19026515/how-to-use-interface-to-communicate-between-two-activities
     //   Log.i("log", "log_josivan");
       finish();
    }

    @Override
    public Toolbar mudarToobar(Toolbar toolbar) {
        return this.toolbar;
    }
}
