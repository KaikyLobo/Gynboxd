package br.edu.pucgo.gynboxd.api.web.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequisicao(
        @NotBlank String email,
        @NotBlank String senha
) { }
