package br.edu.pucgo.gynboxd.data;

import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

import br.edu.pucgo.gynboxd.Atividade;
import br.edu.pucgo.gynboxd.Destaque;

import static org.junit.Assert.*;

public class MockHomeRepositoryTest {
    static final String AVALIOU = "{\"id\":1001,\"tipo\":\"avaliou\",\"autor\":\"Marina\","
            + "\"avatarUrl\":null,\"itemCitado\":null,\"eventoId\":7,\"titulo\":\"Café\","
            + "\"ano\":2016,\"nota\":4.5,\"imagemUrl\":null,\"criadoEm\":\"2026-11-29T22:18:45-03:00\"}";

    static String pagina(String itens) {
        return "{\"conteudo\":[" + itens + "],\"pagina\":0,\"tamanho\":20,\"totalElementos\":2,\"totalPaginas\":1}";
    }

    private Resultado<List<Atividade>> lerAtividades(String json) {
        MockHomeRepository repo = new MockHomeRepository(name -> new StringReader(json), Runnable::run, Runnable::run);
        Resultado<List<Atividade>> resultado = new Resultado<>();
        repo.loadAtividades(resultado);
        assertEquals(1, resultado.chamadas);
        return resultado;
    }

    @Test public void leOsDoisAssetsDoAplicativo() throws Exception {
        MockHomeRepository repo = new MockHomeRepository(name -> Files.newBufferedReader(
                Paths.get("app/src/main/assets", name), StandardCharsets.UTF_8), Runnable::run, Runnable::run);
        Resultado<List<Atividade>> atividades = new Resultado<>();
        Resultado<List<Destaque>> destaques = new Resultado<>();
        repo.loadAtividades(atividades);
        repo.loadDestaques(destaques);
        assertNull(atividades.erro);
        assertNull(destaques.erro);
        assertEquals(3, atividades.valor.size());
        assertEquals(Long.valueOf(61), atividades.valor.get(0).eventoId);
        assertEquals("adicionou_lista", atividades.valor.get(1).tipo);
        assertNull(atividades.valor.get(1).nota);
        assertEquals(4, destaques.valor.size());
        assertEquals(Long.valueOf(42), destaques.valor.get(1).id);
        assertNull(destaques.valor.get(2).imagemUrl);
    }

    @Test public void ignoraTipoFuturoAntesDeInterpretarCamposDeOutrosTipos() {
        Resultado<List<Atividade>> resultado = lerAtividades(pagina("{\"tipo\":\"seguiu\",\"id\":{},\"nota\":[]},"
                + AVALIOU + "," + AVALIOU.replace("avaliou", "curtiu").replace("\"itemCitado\":null", "\"itemCitado\":\"Bia\"")
                .replace("4.5", "null")));
        assertNull(resultado.erro);
        assertEquals(2, resultado.valor.size());
        assertEquals(Float.valueOf(4.5f), resultado.valor.get(0).nota);
        assertNull(resultado.valor.get(1).nota);
    }

    @Test public void registroInvalidoNaoViraListaVaziaNemParcial() {
        for (String item : new String[]{"null", "{}", AVALIOU.replace("1001", "-1"), AVALIOU.replace("2016", "\"2016\""),
                AVALIOU.replace("Marina", " "), AVALIOU.replace("4.5", "null"), AVALIOU.replace("4.5", "4.1"),
                AVALIOU.replace("4.5", "0"), AVALIOU.replace("4.5", "5.5"), AVALIOU.replace("-03:00", ""),
                AVALIOU.replace("avaliou", "adicionou_lista"), AVALIOU.replace("avaliou", "curtiu")}) {
            Resultado<List<Atividade>> resultado = lerAtividades(pagina(AVALIOU + "," + item));
            assertNull(resultado.valor);
            assertEquals(item, DataError.Kind.INVALID_DATA, resultado.erro.kind);
        }
    }

    @Test public void leituraAssincronaPodeSerCanceladaAntesDaEntrega() {
        Queue<Runnable> tarefas = new ArrayDeque<>();
        Queue<Runnable> entregas = new ArrayDeque<>();
        MockHomeRepository repo = new MockHomeRepository(name -> new StringReader("{\"conteudo\":[],\"limite\":10}"),
                tarefas::add, entregas::add);
        Resultado<List<Destaque>> resultado = new Resultado<>();
        HomeRepository.Request pedido = repo.loadDestaques(resultado);
        assertTrue(entregas.isEmpty());
        tarefas.remove().run();
        assertEquals(0, resultado.chamadas);
        pedido.cancel();
        entregas.remove().run();
        assertEquals(0, resultado.chamadas);
    }

    @Test public void paginacaoIncompletaOuNegativaEntregaErroDeDados() {
        String vazia = "{\"conteudo\":[],\"pagina\":0,\"tamanho\":20,\"totalElementos\":0,\"totalPaginas\":0}";
        assertTrue(lerAtividades(vazia).valor.isEmpty());
        for (String json : new String[]{vazia.replace(",\"pagina\":0", ""), vazia.replace("\"pagina\":0", "\"pagina\":-1"),
                vazia.replace(",\"tamanho\":20", ""), vazia.replace("20", "0"),
                vazia.replace(",\"totalElementos\":0", ""), vazia.replace("\"totalElementos\":0", "\"totalElementos\":-1"),
                vazia.replace(",\"totalPaginas\":0", ""), vazia.replace("\"totalPaginas\":0", "\"totalPaginas\":-1")}) {
            Resultado<List<Atividade>> resultado = lerAtividades(json);
            assertNull(json, resultado.valor);
            assertEquals(json, DataError.Kind.INVALID_DATA, resultado.erro.kind);
        }
    }

    @Test public void erroAoAbrirAssetEntregaErroUmaVez() {
        MockHomeRepository repo = new MockHomeRepository(name -> { throw new IOException("arquivo ausente"); },
                Runnable::run, Runnable::run);
        Resultado<List<Destaque>> resultado = new Resultado<>();
        repo.loadDestaques(resultado);
        assertEquals(1, resultado.chamadas);
        assertEquals(DataError.Kind.INVALID_DATA, resultado.erro.kind);
    }
}
