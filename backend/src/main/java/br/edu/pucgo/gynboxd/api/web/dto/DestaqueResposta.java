package br.edu.pucgo.gynboxd.api.web.dto;

/** Secao 4 do Contrato_API_Atividades.md. */
public record DestaqueResposta(
        Long id,
        String nome,
        Integer ano,
        String imagemUrl
) { }
