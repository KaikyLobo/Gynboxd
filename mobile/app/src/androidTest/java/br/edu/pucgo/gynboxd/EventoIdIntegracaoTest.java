package br.edu.pucgo.gynboxd;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class EventoIdIntegracaoTest {
    private static final long PRIMEIRA_EDICAO = Long.MAX_VALUE - 1;
    private static final long SEGUNDA_EDICAO = Long.MAX_VALUE;
    private static final String IMAGEM_URL = "https://example.invalid/capa.jpg";

    private final Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Before
    @After
    public void limparEscolhasDoTeste() {
        SharedPreferences.Editor editor = context
                .getSharedPreferences("eventos_detalhes_por_id", Context.MODE_PRIVATE).edit();
        for (long id : new long[]{PRIMEIRA_EDICAO, SEGUNDA_EDICAO}) {
            String prefixo = id + ":";
            for (String chave : new String[]{"favorito", "presenca", "lista_0", "lista_1"}) {
                editor.remove(prefixo + chave);
            }
        }
        editor.commit();
    }

    @Test
    public void previaDoDeboxeRepresentaAEdicaoSelecionada() {
        Intent intent = EventoActivity.criarIntent(context, PRIMEIRA_EDICAO, "Deboxe",
                "2025", EventoActivity.SEM_DATA, 3.5f, R.drawable.capa_padrao, IMAGEM_URL);
        assertEquals(PRIMEIRA_EDICAO, intent.getLongExtra(EventoActivity.EXTRA_ID, 0));
        assertEquals(IMAGEM_URL, intent.getStringExtra(EventoActivity.EXTRA_IMAGEM_URL));

        try (ActivityScenario<EventoDetalheActivity> scenario = ActivityScenario.launch(intent)) {
            scenario.onActivity(activity -> {
                assertEquals("Deboxe", texto(activity, R.id.eventoNome));
                assertEquals("2025", texto(activity, R.id.eventoSubtitulo));
                assertEquals("3,5", texto(activity, R.id.eventoNota));
                assertEquals(activity.getString(R.string.evento_nota_da_atividade),
                        texto(activity, R.id.eventoNotaLegenda));
                assertEquals(activity.getString(R.string.evento_descricao_pendente),
                        texto(activity, R.id.eventoDescricao));
                assertEquals(View.GONE, activity.findViewById(R.id.eventoOrganizacao).getVisibility());
                assertEquals(View.GONE, activity.findViewById(R.id.eventoCriticas).getVisibility());
            });
        }
    }

    @Test
    public void edicoesComMesmoNomeMantemEscolhasPorId() {
        try (ActivityScenario<EventoDetalheActivity> scenario = abrir(PRIMEIRA_EDICAO, "Deboxe")) {
            scenario.onActivity(activity -> {
                activity.findViewById(R.id.eventoFavorito).performClick();
                activity.findViewById(R.id.eventoPresenca).performClick();
                activity.findViewById(R.id.eventoLista).performClick();
            });
            onView(withText("Preciso ir")).perform(click());
            onView(withText("Salvar")).perform(click());
        }
        try (ActivityScenario<EventoDetalheActivity> scenario = abrir(SEGUNDA_EDICAO, "Deboxe")) {
            scenario.onActivity(activity -> {
                assertFalse(activity.findViewById(R.id.eventoFavorito).isSelected());
                assertFalse(activity.findViewById(R.id.eventoPresenca).isSelected());
                assertFalse(activity.findViewById(R.id.eventoLista).isSelected());
            });
        }
        try (ActivityScenario<EventoDetalheActivity> scenario = abrir(PRIMEIRA_EDICAO, "Deboxe Imperium")) {
            scenario.onActivity(activity -> {
                assertTrue(activity.findViewById(R.id.eventoFavorito).isSelected());
                assertTrue(activity.findViewById(R.id.eventoPresenca).isSelected());
                assertTrue(activity.findViewById(R.id.eventoLista).isSelected());
            });
        }
    }

    private ActivityScenario<EventoDetalheActivity> abrir(long eventoId, String nome) {
        return ActivityScenario.launch(EventoActivity.criarIntent(context, eventoId, nome,
                "2025", EventoActivity.SEM_DATA, Float.NaN, R.drawable.capa_padrao, null));
    }

    private static String texto(EventoDetalheActivity activity, int viewId) {
        return ((TextView) activity.findViewById(viewId)).getText().toString();
    }
}
