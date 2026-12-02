package br.edu.pucgo.gynboxd.api.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Secao 6 do Contrato_API_Eventos.md. O campo "campos" so aparece no 400,
 * por isso o JsonInclude.NON_NULL apenas nele.
 */
public record ErroResposta(
        int status,
        String erro,
        String mensagem,
        @JsonInclude(JsonInclude.Include.NON_NULL) List<CampoErro> campos,
        String caminho,
        OffsetDateTime timestamp
) {
    public record CampoErro(String campo, String problema) { }
}
