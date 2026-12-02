package br.edu.pucgo.gynboxd.api.web.dto;

/** Dados publicos do usuario. A senha nunca sai da API, nem com hash. */
public record UsuarioResposta(
        Long id,
        String nome,
        String usuario,
        String email,
        String avatarUrl
) { }
