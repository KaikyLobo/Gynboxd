package br.edu.pucgo.gynboxd.api.web;

/** Erro 401: e-mail nao cadastrado ou senha errada. */
public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException() {
        super("E-mail ou senha incorretos.");
    }
}
