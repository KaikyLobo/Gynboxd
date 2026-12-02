package br.edu.pucgo.gynboxd.api.web;

import br.edu.pucgo.gynboxd.api.web.dto.ErroResposta;
import br.edu.pucgo.gynboxd.api.web.dto.ErroResposta.CampoErro;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.time.ZoneId;
import java.util.List;

/**
 * Transforma as excecoes em JSON no formato unico da secao 6 do
 * Contrato_API_Eventos.md, usado por toda a API.
 */
@RestControllerAdvice
public class ManipuladorDeErros {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ResponseEntity<ErroResposta> aoReceberRequisicaoInvalida(RequisicaoInvalidaException e,
                                                                    HttpServletRequest requisicao) {
        return montar(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "Um ou mais parâmetros são inválidos.", e.getCampos(), requisicao);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> aoNaoEncontrar(RecursoNaoEncontradoException e,
                                                       HttpServletRequest requisicao) {
        return montar(HttpStatus.NOT_FOUND, "Não encontrado", e.getMessage(), null, requisicao);
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ErroResposta> aoFalharLogin(CredenciaisInvalidasException e,
                                                      HttpServletRequest requisicao) {
        return montar(HttpStatus.UNAUTHORIZED, "Não autorizado", e.getMessage(), null, requisicao);
    }

    /** Dispara quando o corpo JSON nao passa nas anotacoes de validacao. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> aoValidarCorpo(MethodArgumentNotValidException e,
                                                       HttpServletRequest requisicao) {
        List<CampoErro> campos = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> new CampoErro(erro.getField(), mensagemDe(erro)))
                .toList();
        return montar(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "Um ou mais parâmetros são inválidos.", campos, requisicao);
    }

    private String mensagemDe(FieldError erro) {
        return erro.getDefaultMessage() == null ? "Valor inválido." : erro.getDefaultMessage();
    }

    /**
     * Dispara quando o Spring nao consegue converter um parametro da URL, como
     * em GET /eventos/abc, onde "abc" nao vira numero. O contrato manda 400.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResposta> aoConverterParametro(MethodArgumentTypeMismatchException e,
                                                             HttpServletRequest requisicao) {
        CampoErro campo = new CampoErro(e.getName(), "Valor inválido. Informe um número inteiro.");
        return montar(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "Um ou mais parâmetros são inválidos.", List.of(campo), requisicao);
    }

    private ResponseEntity<ErroResposta> montar(HttpStatus status, String erro, String mensagem,
                                                List<CampoErro> campos, HttpServletRequest requisicao) {
        ErroResposta corpo = new ErroResposta(
                status.value(), erro, mensagem, campos,
                requisicao.getRequestURI(), OffsetDateTime.now(FUSO).truncatedTo(ChronoUnit.SECONDS));
        return ResponseEntity.status(status).body(corpo);
    }
}
