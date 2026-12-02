package br.edu.pucgo.gynboxd.api.web;

import br.edu.pucgo.gynboxd.api.web.dto.ErroResposta.CampoErro;

import java.util.List;

/**
 * Erro 400 do contrato. Carrega a lista de campos invalidos para que a resposta
 * aponte todos de uma vez, e nao apenas o primeiro.
 */
public class RequisicaoInvalidaException extends RuntimeException {

    private final List<CampoErro> campos;

    public RequisicaoInvalidaException(List<CampoErro> campos) {
        super("Um ou mais parametros sao invalidos.");
        this.campos = campos;
    }

    public List<CampoErro> getCampos() {
        return campos;
    }
}
