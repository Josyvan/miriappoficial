package com.miriapp.oficial.fragments;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.miriapp.oficial.MainActivity;
import com.miriapp.oficial.R;
import com.miriapp.oficial.activities.EnderecoActivity;
import com.miriapp.oficial.activities.ImagemProdutoActivity;
import com.miriapp.oficial.model.MessagemInserirAnuncio;
import com.miriapp.oficial.util.CategoriaEnum;
import com.miriapp.oficial.util.CategoriaServicoEnum;
import com.miriapp.oficial.util.Mask;
import com.miriapp.oficial.util.MaskReal;
import com.miriapp.oficial.util.TimeUtils;
import com.miriapp.oficial.util.TipoAnuncioEnum;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.google.android.material.textfield.TextInputLayout;
import com.miriapp.oficial.util.CriptoUtil;
import com.miriapp.oficial.util.ValidaCPF;
import com.parse.FindCallback;
import java.security.NoSuchAlgorithmException;

public class FragmentAnunciar extends Fragment {

    // Campos comuns
    private TextInputEditText edtTitulo, edtDescricao, edtPrecoProduto;
    private Button btnAnuncio;
    private Spinner spnCategoria;
    private RadioGroup rgTipoAnuncio;

    // Campos exclusivos de serviço
    private LinearLayout layoutCamposServico;
    private AutoCompleteTextView actvModalidade;
    private TextInputEditText edtTempoEstimado, edtDisponibilidade;

    // Estado
    private String categoria_selecionada = "";
    private TipoAnuncioEnum tipoSelecionado = TipoAnuncioEnum.PRODUTO;
    private List<String> listaCategoria = new ArrayList<>();
    private ProgressDialog loadInserirAnuncio;

    private static final boolean MONETIZACAO_ATIVA = false;

    private static final List<String> MODALIDADES = Arrays.asList(
            "Selecione a modalidade...",
            "Presencial",
            "Online",
            "Presencial e Online",
            "A domicílio",
            "Presencial e a Domicílio"
    );

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadInserirAnuncio = new ProgressDialog(getContext());
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View viewRoot = inflater.inflate(R.layout.fragment_anunciar, container, false);
        inicializarViews(viewRoot);

        configurarSpinnerListener();
        configurarToggleTipo();
        configurarModalidadeDropdown();
        configurarAberturaManualDropdown(); // ✅ NOVO — fix do dropdown
        configurarBotao();

        Locale mLocale = new Locale("pt", "BR");
        edtPrecoProduto.addTextChangedListener(new MaskReal(edtPrecoProduto, mLocale));
        edtPrecoProduto.setText(String.valueOf(0.00));

        return viewRoot;
    }

    private void inicializarViews(View root) {
        rgTipoAnuncio       = root.findViewById(R.id.rgTipoAnuncio);
        spnCategoria        = root.findViewById(R.id.spnCategoria);
        edtTitulo           = root.findViewById(R.id.txtTitulo);
        edtDescricao        = root.findViewById(R.id.txtDescricao);
        edtPrecoProduto     = root.findViewById(R.id.txtPreco);
        btnAnuncio          = root.findViewById(R.id.btnInserirAnuncio);
        layoutCamposServico = root.findViewById(R.id.layoutCamposServico);
        actvModalidade      = root.findViewById(R.id.actvModalidade);
        edtTempoEstimado    = root.findViewById(R.id.txtTempoEstimado);
        edtDisponibilidade  = root.findViewById(R.id.txtDisponibilidade);
    }

    // ✅ Remove emojis e caracteres especiais — mantém apenas letras, números e espaços
    private String limparCategoria(String categoriaComEmoji) {
        if (categoriaComEmoji == null) return "";
        return categoriaComEmoji.replaceAll("[^\\p{L}\\p{N}\\s]", "").trim();
    }

    private void configurarSpinnerListener() {
        spnCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int pos, long id) {
                // ✅ Salva o valor COM emoji para exibição, a limpeza ocorre ao salvar
                categoria_selecionada = listaCategoria.get(pos);
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });
        carregarCategorias(true);
    }

    private void configurarToggleTipo() {
        rgTipoAnuncio.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbServico) {
                tipoSelecionado = TipoAnuncioEnum.SERVICO;
                layoutCamposServico.setVisibility(View.VISIBLE);
                layoutCamposServico.setAlpha(0f);
                layoutCamposServico.animate().alpha(1f).setDuration(300).start();

                // ✅ FIX: reconfigura o adapter/anchor do dropdown SOMENTE
                // depois que o layout terminou de medir/posicionar a view.
                // Isso resolve o bug de "às vezes a lista de modalidade não abre".
                layoutCamposServico.post(this::configurarModalidadeDropdown);

                carregarCategorias(false);
            } else {
                tipoSelecionado = TipoAnuncioEnum.PRODUTO;
                layoutCamposServico.setVisibility(View.GONE);
                carregarCategorias(true);
            }
        });
    }

    private void carregarCategorias(boolean isProduto) {
        listaCategoria.clear();
        categoria_selecionada = "";

        if (isProduto) {
            for (CategoriaEnum cat : CategoriaEnum.values()) {
                listaCategoria.add(cat.getDescricao());
            }
        } else {
            for (CategoriaServicoEnum cat : CategoriaServicoEnum.values()) {
                listaCategoria.add(cat.getDescricao());
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                listaCategoria
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategoria.setAdapter(adapter);
        spnCategoria.setSelection(0);
    }

    private void configurarModalidadeDropdown() {
        // ✅ Fecha qualquer popup pendente antes de trocar o adapter,
        // evitando estado "fantasma" ancorado nas coordenadas antigas.
        actvModalidade.dismissDropDown();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                MODALIDADES
        );
        actvModalidade.setAdapter(adapter);
        actvModalidade.setText(MODALIDADES.get(0), false);

        // ✅ threshold 0 = mostra a lista completa com 1 toque,
        // mesmo sem digitar nada
        actvModalidade.setThreshold(0);
    }

    // ✅ NOVO — força a abertura do dropdown ao tocar/focar no campo.
    // Necessário porque, em alguns dispositivos, o comportamento padrão
    // do AutoCompleteTextView não reabre o popup de forma confiável
    // depois que o container pai voltou de GONE para VISIBLE.
    private void configurarAberturaManualDropdown() {
        actvModalidade.setOnClickListener(v -> actvModalidade.showDropDown());
        actvModalidade.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) actvModalidade.showDropDown();
        });
    }

    private void configurarBotao() {
        btnAnuncio.setEnabled(true);
        btnAnuncio.setText("Próximo");
        btnAnuncio.setOnClickListener(v -> {
            if (ParseUser.getCurrentUser().getString("cpf") == null) {
                mostrarDialogCpf();
                return;
            }
            prosseguirComAnuncio();
        });
    }

    private void prosseguirComAnuncio() {
        if (validarCampos()) {
            btnAnuncio.setEnabled(false);
            btnAnuncio.setText("Enviando...");
            if (MONETIZACAO_ATIVA) {
                new TarefaAtualizarSaldo().execute(TimeUtils.agora());
            } else {
                new TarefaInserirAnuncio().execute();
            }
        }
    }

    /** Usuários que entraram via login social (Google) não têm CPF cadastrado.
     *  Como o CPF é obrigatório e único por anunciante, pedimos aqui, no momento
     *  de anunciar, em vez de bloquear o cadastro/login inicial. */
    private void mostrarDialogCpf() {
        View viewDialog = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_completar_cpf, null);

        TextInputLayout lytCpf = viewDialog.findViewById(R.id.lyt_dialog_cpf);
        TextInputEditText edtCpfDialog = viewDialog.findViewById(R.id.edt_dialog_cpf);
        edtCpfDialog.addTextChangedListener(Mask.insert("###.###.###-##", edtCpfDialog));

        AlertDialog dialog = new MaterialAlertDialogBuilder(getContext())
                .setTitle("Complete seu cadastro")
                .setMessage("Para anunciar é necessário informar seu CPF. Essa informação é criptografada e usada apenas para evitar contas duplicadas.")
                .setView(viewDialog)
                .setCancelable(false)
                .setPositiveButton("Confirmar", null) // listener customizado abaixo, para controlar o dismiss
                .setNegativeButton("Cancelar", (d, w) -> d.dismiss())
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            Button btnConfirmar = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnConfirmar.setOnClickListener(v -> {
                String cpf = Mask.unmask(edtCpfDialog.getText().toString());

                if (cpf.isEmpty()) {
                    lytCpf.setError("Campo obrigatório");
                    return;
                }
                if (!ValidaCPF.isCPF(cpf)) {
                    lytCpf.setError("CPF inválido!");
                    return;
                }

                lytCpf.setErrorEnabled(false);
                btnConfirmar.setEnabled(false);
                validarESalvarCpf(cpf, dialog, btnConfirmar);
            });
        });

        dialog.show();
    }

    private void validarESalvarCpf(String cpfLimpo, AlertDialog dialog, Button btnConfirmar) {
        String cpfHash;
        try {
            cpfHash = CriptoUtil.criptarUtilMD5(cpfLimpo);
        } catch (NoSuchAlgorithmException e) {
            btnConfirmar.setEnabled(true);
            Toast.makeText(getContext(), "Erro inesperado. Tente novamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        ParseQuery<ParseUser> query = ParseUser.getQuery();
        query.whereEqualTo("cpf", cpfHash);
        query.findInBackground((List<ParseUser> usuariosComMesmoCpf, ParseException e) -> {
            if (e != null) {
                btnConfirmar.setEnabled(true);
                Toast.makeText(getContext(), "Sem conexão. Verifique sua internet e tente novamente.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!usuariosComMesmoCpf.isEmpty()) {
                btnConfirmar.setEnabled(true);
                Toast.makeText(getContext(), "Este CPF já está cadastrado em outra conta.", Toast.LENGTH_LONG).show();
                return;
            }

            ParseUser.getCurrentUser().put("cpf", cpfHash);
            ParseUser.getCurrentUser().saveInBackground(saveErro -> {
                btnConfirmar.setEnabled(true);

                if (saveErro != null) {
                    Toast.makeText(getContext(), "Não foi possível salvar seu CPF. Tente novamente.", Toast.LENGTH_SHORT).show();
                    return;
                }

                dialog.dismiss();
                prosseguirComAnuncio();
            });
        });
    }

    private String inserirAnuncio(boolean isFranquiaMensal) {
        String idProduto = "";
        final String precoProduto = Mask.omlyNumber(edtPrecoProduto.getText().toString());

        // ✅ Remove emojis ANTES de salvar no banco
        final String categoriaParaSalvar = limparCategoria(categoria_selecionada);

        // ── Classe "anuncio" ──────────────────────────────
        final ParseObject anuncioObject = new ParseObject("anuncio");
        anuncioObject.put("usuario", ParseUser.getCurrentUser().getObjectId());
        anuncioObject.put("tipo", tipoSelecionado.getValor());

        // ── Classe "produto" ──────────────────────────────
        final ParseObject produtoObject = new ParseObject("produto");
        produtoObject.put("titulo", edtTitulo.getText().toString());
        produtoObject.put("descricao", edtDescricao.getText().toString());
        produtoObject.put("preco", Integer.parseInt(precoProduto));
        produtoObject.put("status", "veiculando");
        produtoObject.put("dataExpiracao", TimeUtils.adicionarDias(30));
        produtoObject.put("Categoria", categoriaParaSalvar); // ✅ sem emoji + C maiúsculo
        produtoObject.put("anuncio", anuncioObject);

        // ── Campos exclusivos de Serviço ──────────────────
        if (tipoSelecionado == TipoAnuncioEnum.SERVICO) {
            String modalidade = actvModalidade.getText().toString();
            if (!modalidade.equals(MODALIDADES.get(0))) {
                produtoObject.put("modalidade", modalidade);
            }
            String tempo = edtTempoEstimado.getText().toString().trim();
            if (!tempo.isEmpty()) {
                produtoObject.put("tempoEstimado", tempo);
            }
            String disponibilidade = edtDisponibilidade.getText().toString().trim();
            if (!disponibilidade.isEmpty()) {
                produtoObject.put("disponibilidade", disponibilidade);
            }
        }

        try {
            anuncioObject.save();
            produtoObject.save();

            if (!isFranquiaMensal) {
                salvarGasto(1, anuncioObject);
            }
            idProduto = produtoObject.getObjectId();

        } catch (ParseException e) {
            e.printStackTrace();
        }

        return idProduto;
    }

    public boolean validarCampos() {
        String precoProduto = Mask.omlyNumber(edtPrecoProduto.getText().toString());

        if (edtTitulo.getText().toString().isEmpty()) {
            edtTitulo.setError("Campo precisa ser preenchido");
            return false;
        }
        if (edtTitulo.getText().toString().length() < 3) {
            edtTitulo.setError("Título deve ter no mínimo 3 caracteres");
            return false;
        }
        if (edtDescricao.getText().toString().isEmpty()) {
            edtDescricao.setError("Campo precisa ser preenchido");
            return false;
        }
        if (edtDescricao.getText().toString().length() < 2) {
            edtDescricao.setError("Descrição muito curta");
            return false;
        }
        if (precoProduto.isEmpty()) {
            edtPrecoProduto.setError("Informe o preço");
            return false;
        }

        if (tipoSelecionado == TipoAnuncioEnum.SERVICO) {
            String modalidade = actvModalidade.getText().toString();
            if (modalidade.equals(MODALIDADES.get(0)) || modalidade.isEmpty()) {
                Toast.makeText(getContext(),
                        "Selecione a modalidade de atendimento", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        if (!validarCampoCategora()) return false;

        return true;
    }

    public boolean validarCampoCategora() {
        if (spnCategoria.getSelectedItemPosition() == 0) {
            Toast.makeText(getContext(),
                    "Por favor selecione a categoria", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void limparFormulario() {
        edtTitulo.setText("");
        edtTitulo.setError(null);
        edtDescricao.setText("");
        edtDescricao.setError(null);
        edtPrecoProduto.setText("0,00");
        edtPrecoProduto.setError(null);

        actvModalidade.setText(MODALIDADES.get(0), false);
        edtTempoEstimado.setText("");
        edtDisponibilidade.setText("");

        rgTipoAnuncio.check(R.id.rbProduto);

        categoria_selecionada = "";
        spnCategoria.setSelection(0);
    }

    // ── AsyncTasks e demais métodos ───────────────────

    private void salvarGasto(int valor, ParseObject parseObject) {
        ParseObject parseGasto = new ParseObject("Gasto");
        parseGasto.put("user", ParseUser.getCurrentUser().getObjectId());
        parseGasto.put("anuncio", parseObject);
        parseGasto.put("gasto", valor);
        try {
            parseGasto.save();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    public boolean getEndereco() {
        ParseQuery<ParseObject> queryEndereco = ParseQuery.getQuery("Endereco");
        queryEndereco.whereEqualTo("usuario", ParseUser.getCurrentUser().getObjectId());
        try {
            return queryEndereco.count() > 0;
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int pegar_quanto_anuncio_hoje() throws ParseException {
        ParseQuery<ParseObject> anuncio = ParseQuery.getQuery("anuncio");
        anuncio.whereEqualTo("usuario", ParseUser.getCurrentUser().getObjectId());
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);
        calendar.set(java.util.Calendar.MILLISECOND, 0);
        anuncio.whereGreaterThanOrEqualTo("createdAt", calendar.getTime());
        return anuncio.count();
    }

    private class TarefaInserirAnuncio extends AsyncTask<Void, Void, MessagemInserirAnuncio> {
        @Override
        protected void onPreExecute() {
            loadInserirAnuncio.setMessage("Inserindo seu anúncio, por favor aguarde...");
            loadInserirAnuncio.setCancelable(false);
            loadInserirAnuncio.show();
        }

        @Override
        protected MessagemInserirAnuncio doInBackground(Void... voids) {
            MessagemInserirAnuncio msg = new MessagemInserirAnuncio();
            try {
                boolean temEndereco = getEndereco();
                msg.setEndereco(temEndereco);
                int anunciosHoje = pegar_quanto_anuncio_hoje();

                if (!MONETIZACAO_ATIVA && anunciosHoje < 5 && temEndereco) {
                    String idAnuncio = inserirAnuncio(true);
                    msg.setIdAnuncio(idAnuncio);
                    msg.setSaldo(true);
                } else if (!temEndereco) {
                    msg.setEndereco(false);
                    msg.setSaldo(true);
                } else {
                    msg.setSaldo(false);
                }
            } catch (ParseException e) {
                msg.setSucesso(false);
            }
            return msg;
        }

        @Override
        protected void onPostExecute(final MessagemInserirAnuncio msg) {
            btnAnuncio.setEnabled(true);
            btnAnuncio.setText("Próximo");
            String idAnuncio = msg.getIdAnuncio() != null ? msg.getIdAnuncio() : "";

            if (!msg.isSaldo()) {
                new MaterialAlertDialogBuilder(getActivity())
                        .setMessage("Você atingiu o limite de anúncios gratuitos deste mês.")
                        .setPositiveButton("Fazer recarga", (d, w) ->
                                Toast.makeText(getActivity(),
                                        "Em breve!", Toast.LENGTH_SHORT).show())
                        .setNegativeButton("Agora não", null).show();

            } else if (!msg.isEndereco()) {
                new AlertDialog.Builder(getActivity())
                        .setTitle("Atenção")
                        .setIcon(R.drawable.ic_priority_high_red_24dp)
                        .setMessage("Por favor cadastre seu endereço")
                        .setPositiveButton("Ok", (d, w) -> {
                            Intent intent = new Intent(getActivity(), EnderecoActivity.class);
                            intent.putExtra("acao", "cadastrar");
                            startActivity(intent);
                        }).setNegativeButton("Agora não", null).show();

            } else if (!idAnuncio.isEmpty()) {
                new AlertDialog.Builder(getActivity())
                        .setTitle("Parabéns!")
                        .setIcon(R.drawable.ic_sucess_24dp)
                        .setMessage("Seu anúncio foi publicado com sucesso!")
                        .setPositiveButton("Adicionar fotos", (d, w) -> {
                            Intent i = new Intent(getActivity(), ImagemProdutoActivity.class);
                            i.putExtra("idproduto", msg.getIdAnuncio());
                            startActivityForResult(i, 500);
                            limparFormulario();
                        }).setCancelable(false).show();

            } else if (!msg.isSucesso()) {
                Toast.makeText(getContext(),
                        "Falha ao inserir seu anúncio", Toast.LENGTH_SHORT).show();
            }

            loadInserirAnuncio.dismiss();
        }
    }

    private class TarefaAtualizarSaldo extends AsyncTask<java.util.Date, Void, Void> {
        @Override
        protected Void doInBackground(java.util.Date... dates) {
            return null;
        }
        @Override
        protected void onPostExecute(Void aVoid) {
            new TarefaInserirAnuncio().execute();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 500 && resultCode == getActivity().RESULT_OK) {
            Toast.makeText(getContext(),
                    "Anúncio publicado com sucesso!", Toast.LENGTH_SHORT).show();
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.atualizarFragmentAnuncio();
            ViewPager viewPager = mainActivity.findViewById(R.id.viewPager);
            btnAnuncio.setEnabled(true);
            btnAnuncio.setText("Próximo");
            viewPager.setCurrentItem(0);
        }
    }
}