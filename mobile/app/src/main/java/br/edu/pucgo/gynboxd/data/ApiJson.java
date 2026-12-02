package br.edu.pucgo.gynboxd.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import br.edu.pucgo.gynboxd.Atividade;
import br.edu.pucgo.gynboxd.Destaque;
import br.edu.pucgo.gynboxd.Evento;
import br.edu.pucgo.gynboxd.RespostaAtividades;
import br.edu.pucgo.gynboxd.RespostaDestaques;
import br.edu.pucgo.gynboxd.RespostaEventos;

/** A mesma leitura do contrato é usada por Retrofit e pelos assets. */
public final class ApiJson {
    public static final Gson GSON = new GsonBuilder()
            .setStrictness(Strictness.STRICT)
            .registerTypeAdapter(RespostaAtividades.class, (JsonDeserializer<RespostaAtividades>)
                    (json, type, context) -> atividades(object(json)))
            .registerTypeAdapter(RespostaDestaques.class, (JsonDeserializer<RespostaDestaques>)
                    (json, type, context) -> destaques(object(json)))
            .registerTypeAdapter(RespostaEventos.class, (JsonDeserializer<RespostaEventos>)
                    (json, type, context) -> eventos(object(json)))
            .registerTypeAdapter(Evento.class, (JsonDeserializer<Evento>)
                    (json, type, context) -> evento(object(json)))
            .create();

    private ApiJson() {}

    private static RespostaAtividades atividades(JsonObject json) {
        RespostaAtividades page = new RespostaAtividades();
        page.conteudo = new ArrayList<>();
        for (JsonElement item : array(json, "conteudo")) {
            JsonObject row = object(item);
            String type = requiredText(row, "tipo");
            switch (type) {
                case "avaliou":
                case "adicionou_lista":
                case "curtiu":
                    page.conteudo.add(atividade(row, type));
                    break;
                default:
                    // O contrato permite novos tipos com outro formato de dados.
                    break;
            }
        }
        page.pagina = integer(json, "pagina", 0, Integer.MAX_VALUE);
        page.tamanho = integer(json, "tamanho", 1, 50);
        page.totalElementos = whole(json, "totalElementos", 0);
        page.totalPaginas = integer(json, "totalPaginas", 0, Integer.MAX_VALUE);
        return page;
    }

    private static Atividade atividade(JsonObject json, String type) {
        Atividade row = new Atividade();
        row.id = whole(json, "id", 1);
        row.tipo = type;
        row.autor = requiredText(json, "autor");
        row.avatarUrl = text(json, "avatarUrl");
        row.itemCitado = text(json, "itemCitado");
        row.eventoId = whole(json, "eventoId", 1);
        row.titulo = requiredText(json, "titulo");
        row.ano = integer(json, "ano", 1, Integer.MAX_VALUE);
        BigDecimal nota = rating(json, "nota");
        if (nota != null && (nota.signum() == 0 || nota.remainder(BigDecimal.valueOf(0.5)).signum() != 0)) {
            throw invalid("nota");
        }
        row.nota = nota == null ? null : nota.floatValue();
        row.imagemUrl = text(json, "imagemUrl");
        row.criadoEm = requiredText(json, "criadoEm");
        try {
            OffsetDateTime.parse(row.criadoEm);
        } catch (DateTimeParseException e) {
            throw invalid("criadoEm");
        }
        if ("avaliou".equals(type)) {
            if (row.nota == null) throw invalid("nota");
            if (row.itemCitado != null) throw invalid("itemCitado");
        } else {
            if (row.itemCitado == null || row.itemCitado.trim().isEmpty()) throw invalid("itemCitado");
            if ("adicionou_lista".equals(type) && row.nota != null) throw invalid("nota");
        }
        return row;
    }

    private static RespostaDestaques destaques(JsonObject json) {
        RespostaDestaques page = new RespostaDestaques();
        page.conteudo = new ArrayList<>();
        for (JsonElement item : array(json, "conteudo")) {
            JsonObject row = object(item);
            Destaque destaque = new Destaque();
            destaque.id = whole(row, "id", 1);
            destaque.nome = requiredText(row, "nome");
            destaque.ano = integer(row, "ano", 1, Integer.MAX_VALUE);
            destaque.imagemUrl = text(row, "imagemUrl");
            page.conteudo.add(destaque);
        }
        page.limite = integer(json, "limite", 1, 20);
        return page;
    }

    private static RespostaEventos eventos(JsonObject json) {
        RespostaEventos page = new RespostaEventos();
        page.conteudo = new ArrayList<>();
        for (JsonElement item : array(json, "conteudo")) {
            page.conteudo.add(evento(object(item)));
        }
        page.pagina = integer(json, "pagina", 0, Integer.MAX_VALUE);
        page.tamanho = integer(json, "tamanho", 1, 50);
        page.totalElementos = whole(json, "totalElementos", 0);
        page.totalPaginas = integer(json, "totalPaginas", 0, Integer.MAX_VALUE);
        return page;
    }

    private static Evento evento(JsonObject json) {
        Evento row = new Evento();
        row.id = whole(json, "id", 1);
        row.nome = requiredText(json, "nome");
        row.ano = integer(json, "ano", 1, Integer.MAX_VALUE);
        row.data = text(json, "data");
        if (row.data != null) {
            try {
                LocalDate.parse(row.data);
            } catch (DateTimeParseException e) {
                throw invalid("data");
            }
        }
        row.local = requiredText(json, "local");
        row.cidade = requiredText(json, "cidade");
        row.categoria = requiredText(json, "categoria");
        if (!json.has("tags")) throw invalid("tags");
        if (!json.get("tags").isJsonNull()) {
            row.tags = new ArrayList<>();
            for (JsonElement tag : array(json, "tags")) {
                if (!tag.isJsonPrimitive() || !tag.getAsJsonPrimitive().isString()) throw invalid("tags");
                row.tags.add(tag.getAsString());
            }
        }
        row.imagemUrl = text(json, "imagemUrl");
        row.descricao = text(json, "descricao");
        BigDecimal nota = rating(json, "notaMedia");
        row.notaMedia = nota == null ? null : nota.doubleValue();
        row.totalAvaliacoes = whole(json, "totalAvaliacoes", 0);
        return row;
    }

    private static JsonObject object(JsonElement element) {
        if (!element.isJsonObject()) throw invalid("objeto");
        return element.getAsJsonObject();
    }

    private static JsonArray array(JsonObject json, String key) {
        JsonElement value = json.get(key);
        if (value == null || !value.isJsonArray()) throw invalid(key);
        return value.getAsJsonArray();
    }

    private static String text(JsonObject json, String key) {
        JsonElement value = json.get(key);
        if (value == null) throw invalid(key);
        if (value.isJsonNull()) return null;
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) throw invalid(key);
        return value.getAsString();
    }

    private static String requiredText(JsonObject json, String key) {
        String value = text(json, key);
        if (value == null || value.trim().isEmpty()) throw invalid(key);
        return value;
    }

    private static BigDecimal number(JsonObject json, String key) {
        JsonElement value = json.get(key);
        if (value == null) throw invalid(key);
        if (value.isJsonNull()) return null;
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) throw invalid(key);
        try {
            return value.getAsBigDecimal();
        } catch (NumberFormatException e) {
            throw invalid(key);
        }
    }

    private static long whole(JsonObject json, String key, long minimum) {
        BigDecimal value = number(json, key);
        if (value == null || value.compareTo(BigDecimal.valueOf(minimum)) < 0) throw invalid(key);
        try {
            return value.longValueExact();
        } catch (ArithmeticException e) {
            throw invalid(key);
        }
    }

    private static int integer(JsonObject json, String key, int minimum, int maximum) {
        long value = whole(json, key, minimum);
        if (value > maximum) throw invalid(key);
        return (int) value;
    }

    private static BigDecimal rating(JsonObject json, String key) {
        BigDecimal value = number(json, key);
        if (value == null) return null;
        if (value.signum() < 0 || value.compareTo(BigDecimal.valueOf(5)) > 0) throw invalid(key);
        return value;
    }

    private static JsonParseException invalid(String field) {
        return new JsonParseException("Campo inválido na resposta da API: " + field);
    }
}
