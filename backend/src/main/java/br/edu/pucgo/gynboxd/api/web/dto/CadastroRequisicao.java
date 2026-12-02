package br.edu.pucgo.gynboxd.api.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroRequisicao(
        @NotBlank @Size(max = 100) String nome,
        @NotBlank @Size(max = 50) String usuario,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(min = 8, max = 72) String senha
) { }
