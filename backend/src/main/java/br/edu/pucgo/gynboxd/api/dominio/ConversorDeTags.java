package br.edu.pucgo.gynboxd.api.dominio;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.List;

/**
 * A coluna evento.tags e do tipo JSON no MySQL. O Hibernate nao sabe converter
 * uma List<String> para JSON sozinho, entao este conversor faz a traducao nas
 * duas direcoes usando o Jackson (que ja vem com o spring-boot-starter-web).
 */
@Converter
public class ConversorDeTags implements AttributeConverter<List<String>, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<String>> TIPO = new TypeReference<>() { };

    @Override
    public String convertToDatabaseColumn(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(tags);
        } catch (Exception e) {
            throw new IllegalStateException("Nao foi possivel gravar as tags como JSON.", e);
        }
    }

    @Override
    public List<String> convertToEntityAttribute(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return MAPPER.readValue(json, TIPO);
        } catch (Exception e) {
            throw new IllegalStateException("Nao foi possivel ler as tags gravadas como JSON.", e);
        }
    }
}
