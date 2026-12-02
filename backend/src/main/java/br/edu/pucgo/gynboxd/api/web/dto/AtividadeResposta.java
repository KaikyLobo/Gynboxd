package br.edu.pucgo.gynboxd.api.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Secao 2 do Contrato_API_Atividades.md. */
public record AtividadeResposta(
        Long id,
        String tipo,
        String autor,
        String avatarUrl,
        String itemCitado,
        Long eventoId,
        String titulo,
        Integer ano,
        BigDecimal nota,
        String imagemUrl,
        OffsetDateTime criadoEm
) { }
