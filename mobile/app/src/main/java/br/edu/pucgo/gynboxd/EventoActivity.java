package br.edu.pucgo.gynboxd;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.DrawableRes;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import br.edu.pucgo.gynboxd.api.ApiClient;
import br.edu.pucgo.gynboxd.api.ApiService;
import br.edu.pucgo.gynboxd.databinding.ActivityEventoBinding;
import com.google.android.material.snackbar.Snackbar;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.TimeZone;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Tela 2: recebe os dados de início, diário e perfil e mantém ações por evento. */
public class EventoActivity extends BaseActivity {
    public static final String EXTRA_ID = "br.edu.pucgo.gynboxd.EXTRA_ID";
    public static final String EXTRA_NOME = "br.edu.pucgo.gynboxd.EXTRA_NOME";
    public static final String EXTRA_SUBTITULO = "br.edu.pucgo.gynboxd.EXTRA_SUBTITULO";
    public static final String EXTRA_DATA = "br.edu.pucgo.gynboxd.EXTRA_DATA";
    public static final String EXTRA_NOTA = "br.edu.pucgo.gynboxd.EXTRA_NOTA";
    public static final String EXTRA_CAPA = "br.edu.pucgo.gynboxd.EXTRA_CAPA";
    public static final String EXTRA_IMAGEM_URL = "br.edu.pucgo.gynboxd.EXTRA_IMAGEM_URL";
    public static final long SEM_DATA = -1L;
    private static final Locale PT_BR = new Locale("pt", "BR");

    private ActivityEventoBinding binding;
    private SharedPreferences preferences;
    private String prefixo;
    private ApiService api;
    private Call<Evento> consultaEvento;
    private Snackbar avisoDetalhes;

    public static Intent criarIntent(Context context, String nome, String subtitulo,
                                     long dataUtcMillis, float nota, @DrawableRes int capaRes) {
        return new Intent(context, EventoDetalheActivity.class)
                .putExtra(EXTRA_NOME, nome)
                .putExtra(EXTRA_SUBTITULO, subtitulo)
                .putExtra(EXTRA_DATA, dataUtcMillis)
                .putExtra(EXTRA_NOTA, nota)
                .putExtra(EXTRA_CAPA, capaRes);
    }

    public static Intent criarIntent(Context context, long eventoId, String nome, String subtitulo,
                                     long dataUtcMillis, float nota, @DrawableRes int capaRes,
                                     String imagemUrl) {
        return criarIntent(context, nome, subtitulo, dataUtcMillis, nota, capaRes)
                .putExtra(EXTRA_ID, eventoId)
                .putExtra(EXTRA_IMAGEM_URL, imagemUrl);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEventoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        aplicarBarrasDoSistema(binding.getRoot(), true);
        configurarNavegacao(binding.bottomNav, R.id.nav_lugares);
        binding.eventoVoltar.setOnClickListener(view -> finish());

        Intent intent = getIntent();
        long eventoId = intent.getLongExtra(EXTRA_ID, 0L);
        if (eventoId > 0) {
            preferences = getSharedPreferences("eventos_detalhes_por_id", MODE_PRIVATE);
            prefixo = eventoId + ":";
            exibirPrevia(intent);
        } else {
            exibirDetalheLocal(intent);
        }

        configurarAlternancia(binding.eventoPresenca, "presenca", "✓", R.string.evento_marcar_presenca);
        configurarAlternancia(binding.eventoFavorito, "favorito", "♥\uFE0E", R.string.evento_favoritar);
        binding.eventoLista.setOnClickListener(view -> abrirListas());
        atualizarBotaoLista();
        if (eventoId > 0 && !BuildConfig.USE_MOCK_DATA) {
            carregarEvento(eventoId);
        }
    }

    private void exibirDetalheLocal(Intent intent) {
        String nome = intent.getStringExtra(EXTRA_NOME);
        if (semTexto(nome)) nome = "Deboxe";
        boolean deboxe = nome.equalsIgnoreCase("Deboxe") || nome.equalsIgnoreCase("Deboxe Imperium");
        prefixo = (deboxe ? "deboxe" : nome.trim().toLowerCase(Locale.ROOT)) + ":";
        preferences = getSharedPreferences("eventos_detalhes", MODE_PRIVATE);
        if (deboxe) migrarEscolhasAnteriores();

        exibirNome(nome);
        String dataTexto = formatarData(intent.getLongExtra(EXTRA_DATA, SEM_DATA));
        if (deboxe) {
            binding.eventoSubtitulo.setText(dataTexto.isEmpty()
                    ? "05-09-2026 · Automotivo" : dataTexto + " · Automotivo");
            binding.eventoCapa.setImageResource(R.drawable.evento_deboxe_capa);
        } else {
            binding.eventoSubtitulo.setText(juntarSubtitulo(dataTexto, intent.getStringExtra(EXTRA_SUBTITULO)));
            exibirCapaLocal(intent);
            float nota = intent.getFloatExtra(EXTRA_NOTA, 0f);
            exibirNota(nota > 0 ? nota : Double.NaN, R.string.evento_sua_nota);
            ocultarConteudoDePrototipo();
            binding.eventoCriticasTitulo.setText(R.string.evento_sem_criticas);
        }
    }

    private void exibirPrevia(Intent intent) {
        String nome = intent.getStringExtra(EXTRA_NOME);
        exibirNome(semTexto(nome) ? getString(R.string.evento_nome_padrao) : nome);
        String data = formatarData(intent.getLongExtra(EXTRA_DATA, SEM_DATA));
        binding.eventoSubtitulo.setText(juntarSubtitulo(data, intent.getStringExtra(EXTRA_SUBTITULO)));
        String imagemUrl = intent.getStringExtra(EXTRA_IMAGEM_URL);
        if (semTexto(imagemUrl)) {
            exibirCapaLocal(intent);
        } else {
            ImageLoader.poster(binding.eventoCapa, imagemUrl);
        }
        exibirNota(intent.getFloatExtra(EXTRA_NOTA, Float.NaN), R.string.evento_nota_da_atividade);
        ocultarConteudoDePrototipo();
        binding.eventoCriticasTitulo.setVisibility(View.GONE);
    }

    private void exibirNome(String nome) {
        binding.eventoNome.setText(nome);
        binding.eventoCapa.setContentDescription(getString(R.string.evento_capa_de, nome));
    }

    private void exibirCapaLocal(Intent intent) {
        int capa = intent.getIntExtra(EXTRA_CAPA, R.drawable.capa_padrao);
        binding.eventoCapa.setImageResource(capa == 0 ? R.drawable.capa_padrao : capa);
    }

    private void exibirNota(double nota, int legenda) {
        boolean temNota = nota >= 0 && nota <= 5;
        binding.eventoNota.setText(temNota ? String.format(PT_BR, "%.1f", nota) : "—");
        binding.eventoNotaLegenda.setText(temNota ? legenda : R.string.evento_sem_nota);
    }

    private void ocultarConteudoDePrototipo() {
        binding.eventoDirecao.setVisibility(View.GONE);
        binding.eventoDescricao.setText(R.string.evento_descricao_pendente);
        binding.eventoTags.setVisibility(View.GONE);
        binding.eventoOrganizacaoTitulo.setVisibility(View.GONE);
        binding.eventoOrganizacao.setVisibility(View.GONE);
        binding.eventoCriticas.setVisibility(View.GONE);
    }

    private void carregarEvento(long eventoId) {
        if (binding == null || isFinishing() || consultaEvento != null) return;
        try {
            if (api == null) api = ApiClient.create(BuildConfig.API_BASE_URL, BuildConfig.DEBUG);
            consultaEvento = api.getEvento(eventoId);
        } catch (IllegalArgumentException e) {
            exibirErro(eventoId);
            return;
        }
        consultaEvento.enqueue(new Callback<Evento>() {
            @Override
            public void onResponse(Call<Evento> call, Response<Evento> response) {
                if (call.isCanceled()) return;
                Evento evento = response.isSuccessful() ? response.body() : null;
                runOnUiThread(() -> concluirConsulta(call, eventoId, evento));
            }

            @Override
            public void onFailure(Call<Evento> call, Throwable error) {
                if (call.isCanceled()) return;
                runOnUiThread(() -> concluirConsulta(call, eventoId, null));
            }
        });
    }

    private void concluirConsulta(Call<Evento> call, long eventoId, Evento evento) {
        if (binding == null || isFinishing() || consultaEvento != call || call.isCanceled()) return;
        consultaEvento = null;
        if (evento == null || evento.id == null || evento.id != eventoId || semTexto(evento.nome)
                || evento.ano == null || evento.ano < 1 || semTexto(evento.local)
                || semTexto(evento.cidade) || semTexto(evento.categoria)
                || evento.totalAvaliacoes == null || evento.totalAvaliacoes < 0) {
            exibirErro(eventoId);
            return;
        }

        long data = SEM_DATA;
        if (evento.data != null) {
            try {
                data = LocalDate.parse(evento.data).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
            } catch (DateTimeParseException | ArithmeticException e) {
                exibirErro(eventoId);
                return;
            }
        }
        exibirEvento(evento, data);
    }

    private void exibirEvento(Evento evento, long data) {
        exibirNome(evento.nome);
        String local = getString(R.string.evento_local_cidade, evento.local, evento.cidade);
        if (data == SEM_DATA) {
            binding.eventoSubtitulo.setText(juntarSubtitulo(evento.ano.toString(), local));
        } else {
            String categoria = "cafe".equals(evento.categoria) ? getString(R.string.evento_categoria_cafe)
                    : evento.categoria.substring(0, 1).toUpperCase(PT_BR) + evento.categoria.substring(1);
            binding.eventoSubtitulo.setText(juntarSubtitulo(formatarData(data), categoria) + "\n" + local);
        }
        ImageLoader.poster(binding.eventoCapa, evento.imagemUrl);
        binding.eventoDescricao.setText(semTexto(evento.descricao)
                ? getString(R.string.evento_descricao_pendente) : evento.descricao);

        double nota = evento.notaMedia == null ? Double.NaN : evento.notaMedia;
        exibirNota(nota, R.string.evento_nota_media);
        if (evento.totalAvaliacoes > 0) {
            int quantidade = evento.totalAvaliacoes == 1L ? 1 : 2;
            String total = NumberFormat.getIntegerInstance(PT_BR).format(evento.totalAvaliacoes);
            String avaliacoes = getResources().getQuantityString(R.plurals.evento_total_avaliacoes, quantidade, total);
            binding.eventoNotaLegenda.setText(nota >= 0 && nota <= 5
                    ? getString(R.string.evento_nota_media_com_total, avaliacoes) : avaliacoes);
        }
        exibirTags(evento.tags);
    }

    private void exibirTags(List<String> tags) {
        if (tags == null) return;
        StringJoiner rotulos = new StringJoiner(" · ");
        for (String tag : tags) {
            if (!semTexto(tag)) rotulos.add(tag);
        }
        if (rotulos.length() == 0) return;

        TextView texto = new TextView(this, null, 0, R.style.EventoText);
        texto.setText(rotulos.toString());
        binding.eventoTags.removeAllViews();
        binding.eventoTags.addView(texto);
        binding.eventoTags.setVisibility(View.VISIBLE);
    }

    private void exibirErro(long eventoId) {
        avisoDetalhes = Snackbar.make(binding.getRoot(), R.string.evento_erro_detalhes, Snackbar.LENGTH_INDEFINITE)
                .setAnchorView(binding.bottomNav)
                .setAction(R.string.evento_tentar_novamente, view -> carregarEvento(eventoId));
        avisoDetalhes.show();
    }

    private static String juntarSubtitulo(String data, String complemento) {
        if (complemento == null || complemento.isEmpty()) return data;
        return data.isEmpty() ? complemento : data + " · " + complemento;
    }

    private static String formatarData(long dataUtcMillis) {
        if (dataUtcMillis == SEM_DATA) return "";
        SimpleDateFormat formato = new SimpleDateFormat("dd-MM-yyyy", PT_BR);
        formato.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formato.format(dataUtcMillis);
    }

    private static boolean semTexto(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void migrarEscolhasAnteriores() {
        SharedPreferences antigo = getSharedPreferences("evento_deboxe", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        for (String key : new String[]{"presenca", "favorito", "lista_0", "lista_1"}) {
            if (!preferences.contains(prefixo + key) && antigo.contains(key)) {
                editor.putBoolean(prefixo + key, antigo.getBoolean(key, false));
            }
        }
        editor.apply();
    }

    private void configurarAlternancia(Button botao, String chave, String simbolo, int descricao) {
        botao.setText(simbolo);
        atualizarBotao(botao, preferences.getBoolean(prefixo + chave, false), descricao);
        botao.setOnClickListener(view -> {
            boolean selecionado = !preferences.getBoolean(prefixo + chave, false);
            preferences.edit().putBoolean(prefixo + chave, selecionado).apply();
            atualizarBotao(botao, selecionado, descricao);
        });
    }

    private void atualizarBotao(Button botao, boolean selecionado, int descricao) {
        botao.setSelected(selecionado);
        botao.setTextColor(ContextCompat.getColor(this, selecionado ? R.color.green : R.color.text_secondary));
        botao.setContentDescription(getString(descricao) + ": "
                + getString(selecionado ? R.string.evento_selecionado : R.string.evento_nao_selecionado));
    }

    private void abrirListas() {
        String[] listas = getResources().getStringArray(R.array.evento_listas);
        boolean[] selecionadas = {
            preferences.getBoolean(prefixo + "lista_0", false),
            preferences.getBoolean(prefixo + "lista_1", false)
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.evento_adicionar_listas)
                .setMultiChoiceItems(listas, selecionadas,
                        (dialog, index, checked) -> selecionadas[index] = checked)
                .setNegativeButton(R.string.evento_cancelar, null)
                .setPositiveButton(R.string.evento_salvar, (dialog, which) -> {
                    preferences.edit()
                            .putBoolean(prefixo + "lista_0", selecionadas[0])
                            .putBoolean(prefixo + "lista_1", selecionadas[1]).apply();
                    atualizarBotaoLista();
                }).show();
    }

    private void atualizarBotaoLista() {
        atualizarBotao(binding.eventoLista,
                preferences.getBoolean(prefixo + "lista_0", false)
                        || preferences.getBoolean(prefixo + "lista_1", false),
                R.string.evento_adicionar_listas);
    }

    @Override
    protected void onDestroy() {
        binding = null;
        if (consultaEvento != null) {
            consultaEvento.cancel();
            consultaEvento = null;
        }
        if (avisoDetalhes != null) {
            avisoDetalhes.dismiss();
            avisoDetalhes = null;
        }
        super.onDestroy();
    }
}
