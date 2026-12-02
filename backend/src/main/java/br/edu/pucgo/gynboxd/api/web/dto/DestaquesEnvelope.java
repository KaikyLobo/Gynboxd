package br.edu.pucgo.gynboxd.api.web.dto;

import java.util.List;

/** Envelope proprio de /eventos/destaques: conteudo + limite (nao e paginado). */
public record DestaquesEnvelope(
        List<DestaqueResposta> conteudo,
        int limite
) { }
