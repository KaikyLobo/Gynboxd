package br.edu.pucgo.gynboxd.api.web;

/** Erro 404 do contrato, com a mensagem ja pronta para o corpo da resposta. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
