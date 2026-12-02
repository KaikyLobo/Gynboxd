package br.edu.pucgo.gynboxd.api.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Secao 2 do Contrato_API_Eventos.md. A ordem dos campos segue o contrato. */
public record EventoResposta(
        Long id,
        String nome,
        Integer ano,
        LocalDate data,
        String local,
        String cidade,
        String categoria,
        List<String> tags,
        String imagemUrl,
        String descricao,
        BigDecimal notaMedia,
        long totalAvaliacoes
) { }
