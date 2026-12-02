package br.edu.pucgo.gynboxd.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import br.edu.pucgo.gynboxd.Evento;
import br.edu.pucgo.gynboxd.RespostaAtividades;
import br.edu.pucgo.gynboxd.RespostaDestaques;
import br.edu.pucgo.gynboxd.RespostaEventos;
import org.junit.Test;
import static org.junit.Assert.*;

public class ApiContractStrictnessTest {
    @Test public void imagemNullableDoDestaqueExigeChaveMasAceitaNull() {
        String semImagem = "{\"conteudo\":[{\"id\":42,\"nome\":\"X\",\"ano\":2026}],\"limite\":10}";
        assertThrows(JsonParseException.class, () -> ApiJson.GSON.fromJson(semImagem, RespostaDestaques.class));
        RespostaDestaques ok = ApiJson.GSON.fromJson(semImagem.replace("\"ano\":2026", "\"ano\":2026,\"imagemUrl\":null"), RespostaDestaques.class);
        assertNull(ok.conteudo.get(0).imagemUrl);
    }

    @Test public void curtiuExigeNotaExplicitaMesmoQuandoNula() {
        String curtiu = MockHomeRepositoryTest.AVALIOU.replace("avaliou", "curtiu")
                .replace("\"itemCitado\":null", "\"itemCitado\":\"Bia\"").replace("4.5", "null");
        assertNull(ApiJson.GSON.fromJson(MockHomeRepositoryTest.pagina(curtiu), RespostaAtividades.class).conteudo.get(0).nota);
        for (String key : new String[]{"avatarUrl", "itemCitado", "nota", "imagemUrl"}) {
            JsonObject row = JsonParser.parseString(curtiu).getAsJsonObject();
            row.remove(key);
            assertThrows(key, JsonParseException.class,
                    () -> ApiJson.GSON.fromJson(MockHomeRepositoryTest.pagina(row.toString()), RespostaAtividades.class));
        }
    }

    @Test public void eventoDistingueNullExplicitoDeCampoOmitido() {
        String evento = "{\"id\":1,\"nome\":\"Café\",\"ano\":2026,\"data\":null,\"local\":\"Centro\","
                + "\"cidade\":\"Goiânia\",\"categoria\":\"cafe\",\"tags\":null,\"imagemUrl\":null,"
                + "\"descricao\":null,\"notaMedia\":null,\"totalAvaliacoes\":0}";
        assertNull(ApiJson.GSON.fromJson(evento, Evento.class).data);
        for (String key : new String[]{"data", "tags", "imagemUrl", "descricao", "notaMedia"}) {
            JsonObject row = JsonParser.parseString(evento).getAsJsonObject();
            row.remove(key);
            assertThrows(key, JsonParseException.class, () -> ApiJson.GSON.fromJson(row, Evento.class));
        }
    }

    @Test public void paginasNaoAceitamTamanhoAcimaDeCinquenta() {
        String page = "{\"conteudo\":[],\"pagina\":0,\"tamanho\":51,\"totalElementos\":0,\"totalPaginas\":0}";
        assertThrows(JsonParseException.class, () -> ApiJson.GSON.fromJson(page, RespostaAtividades.class));
        assertThrows(JsonParseException.class, () -> ApiJson.GSON.fromJson(page, RespostaEventos.class));
    }
}
