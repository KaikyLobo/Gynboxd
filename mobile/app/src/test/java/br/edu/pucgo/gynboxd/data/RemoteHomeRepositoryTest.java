package br.edu.pucgo.gynboxd.data;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.net.InetAddress;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import br.edu.pucgo.gynboxd.Atividade;
import br.edu.pucgo.gynboxd.Destaque;
import br.edu.pucgo.gynboxd.Evento;
import br.edu.pucgo.gynboxd.RespostaEventos;
import br.edu.pucgo.gynboxd.api.ApiClient;
import br.edu.pucgo.gynboxd.api.ApiService;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.SocketPolicy;

import static org.junit.Assert.*;

public class RemoteHomeRepositoryTest {
    private MockWebServer servidor;
    private ApiService api;
    private RemoteHomeRepository repo;

    @Before public void iniciar() throws Exception {
        servidor = new MockWebServer();
        // Mesma origem HTTP local explicitamente permitida no build de debug.
        servidor.start(InetAddress.getByName("127.0.0.1"), 0);
        // Evita que DNS reverso do Windows transforme 127.0.0.1 em outro hostname.
        api = ApiClient.create("http://127.0.0.1:" + servidor.getPort() + "/api/", true);
        repo = new RemoteHomeRepository(api, Runnable::run);
    }

    @After public void encerrar() throws Exception {
        servidor.shutdown();
    }

    @Test public void homeUsaAsRotasComOsParametrosDaPrimeiraPagina() throws Exception {
        servidor.enqueue(new MockResponse().setBody(MockHomeRepositoryTest.pagina(MockHomeRepositoryTest.AVALIOU)));
        Resultado<List<Atividade>> atividades = new Resultado<>();
        repo.loadAtividades(atividades);
        atividades.aguardar();
        assertNull(atividades.erro);
        assertEquals(Float.valueOf(4.5f), atividades.valor.get(0).nota);
        assertEquals("/api/atividades?pagina=0&tamanho=20", servidor.takeRequest().getPath());

        servidor.enqueue(new MockResponse().setBody("{\"conteudo\":[],\"limite\":10}"));
        Resultado<List<Destaque>> destaques = new Resultado<>();
        repo.loadDestaques(destaques);
        destaques.aguardar();
        assertTrue(destaques.valor.isEmpty());
        assertEquals("/api/eventos/destaques?limite=10", servidor.takeRequest().getPath());
    }

    @Test public void eventosUsaFiltrosEDetalheUsaId() throws Exception {
        String evento = "{\"id\":42,\"nome\":\"Festival\",\"ano\":2026,\"data\":\"2026-09-05\","
                + "\"local\":\"Centro\",\"cidade\":\"Goiania\",\"categoria\":\"festival\",\"tags\":[\"Rock\"],"
                + "\"imagemUrl\":null,\"descricao\":null,\"notaMedia\":4.3,\"totalAvaliacoes\":15}";
        servidor.enqueue(new MockResponse().setBody("{\"conteudo\":[" + evento + "],\"pagina\":1,"
                + "\"tamanho\":3,\"totalElementos\":4,\"totalPaginas\":2}"));
        RespostaEventos pagina = api.getEventos("festival", "Goiania", "2026-09-05", 1, 3).execute().body();
        assertNotNull(pagina);
        assertEquals(Long.valueOf(4), pagina.totalElementos);
        assertEquals("2026-09-05", pagina.conteudo.get(0).data);
        assertEquals("/api/eventos?categoria=festival&cidade=Goiania&data=2026-09-05&pagina=1&tamanho=3",
                servidor.takeRequest().getPath());
        servidor.enqueue(new MockResponse().setBody(evento));
        Evento detalhe = api.getEvento(42).execute().body();
        assertNotNull(detalhe);
        assertEquals(Double.valueOf(4.3), detalhe.notaMedia);
        assertNull(detalhe.imagemUrl);
        assertEquals("/api/eventos/42", servidor.takeRequest().getPath());
    }

    @Test public void envelopeOuDestaqueInvalidoEntregaErroDeDados() throws Exception {
        for (String corpo : new String[]{"", "{", "null", "{}", "{\"conteudo\":null}", "{'conteudo':[]}",
                "{\"conteudo\": [null]}", "{\"conteudo\":[{\"id\":42,\"nome\":\"Teste\"}]}",
                "{\"conteudo\":[]}", "{\"conteudo\":[],\"limite\":0}", "{\"conteudo\":[],\"limite\":21}",
                "{\"conteudo\":[]} true"}) {
            servidor.enqueue(new MockResponse().setBody(corpo));
            Resultado<List<Destaque>> resultado = new Resultado<>();
            repo.loadDestaques(resultado);
            resultado.aguardar();
            assertNull(resultado.valor);
            assertEquals(corpo, DataError.Kind.INVALID_DATA, resultado.erro.kind);
        }
    }

    @Test public void falhaHttpPreservaStatus() throws Exception {
        servidor.enqueue(new MockResponse().setResponseCode(500));
        Resultado<List<Destaque>> resultado = new Resultado<>();
        repo.loadDestaques(resultado);
        resultado.aguardar();
        assertEquals(DataError.Kind.HTTP, resultado.erro.kind);
        assertEquals(500, resultado.erro.httpStatus);
    }

    @Test public void quedaDoServidorEntregaErroDeRede() throws Exception {
        servidor.enqueue(new MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START));
        Resultado<List<Atividade>> resultado = new Resultado<>();
        repo.loadAtividades(resultado);
        resultado.aguardar();
        assertEquals(DataError.Kind.NETWORK, resultado.erro.kind);
    }

    @Test public void cancelarSuprimeEntregaEnfileirada() throws Exception {
        BlockingQueue<Runnable> entregas = new LinkedBlockingQueue<>();
        repo = new RemoteHomeRepository(api, entregas::add);
        servidor.enqueue(new MockResponse().setBody("{\"conteudo\":[],\"limite\":10}"));
        Resultado<List<Destaque>> resultado = new Resultado<>();
        HomeRepository.Request pedido = repo.loadDestaques(resultado);
        Runnable entrega = entregas.poll(5, TimeUnit.SECONDS);
        assertNotNull(entrega);
        pedido.cancel();
        entrega.run();
        assertEquals(0, resultado.chamadas);
    }

    @Test public void validaEnderecoBaseEExigeHttpsForaDoDebug() {
        for (String url : new String[]{null, "http://localhost/", "file:///teste", "https://usuario@host/",
                "/api/", "https://host/api/?token=a", "https://host/#frag", "https:/host/"}) {
            assertThrows(url, IllegalArgumentException.class, () -> ApiClient.create(url, false));
        }
        assertNotNull(ApiClient.create("https://example.com/api/", false));
        assertThrows(IllegalArgumentException.class, () -> ApiClient.create("http://example.com/", true));
        assertThrows(IllegalArgumentException.class, () -> ApiClient.create("https://example.com:99999/", false));
    }
}
