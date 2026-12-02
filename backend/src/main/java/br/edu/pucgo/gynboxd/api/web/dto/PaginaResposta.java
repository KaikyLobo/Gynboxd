package br.edu.pucgo.gynboxd.api.web.dto;

import java.util.List;

/** Envelope de lista definido na secao 3 do Contrato_API_Eventos.md. */
public record PaginaResposta<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas
) { }
