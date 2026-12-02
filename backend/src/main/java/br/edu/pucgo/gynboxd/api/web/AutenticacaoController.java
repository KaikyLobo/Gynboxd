package br.edu.pucgo.gynboxd.api.web;

import br.edu.pucgo.gynboxd.api.servico.AutenticacaoServico;
import br.edu.pucgo.gynboxd.api.web.dto.CadastroRequisicao;
import br.edu.pucgo.gynboxd.api.web.dto.LoginRequisicao;
import br.edu.pucgo.gynboxd.api.web.dto.UsuarioResposta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Cadastro e entrada de usuários")
public class AutenticacaoController {

    private final AutenticacaoServico servico;

    public AutenticacaoController(AutenticacaoServico servico) {
        this.servico = servico;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria uma conta",
            description = "A senha é gravada apenas como hash BCrypt e nunca volta na resposta.")
    public UsuarioResposta cadastrar(@Valid @RequestBody CadastroRequisicao requisicao) {
        return servico.cadastrar(requisicao);
    }

    @PostMapping("/login")
    @Operation(summary = "Entra com e-mail e senha",
            description = "Devolve os dados do usuário. Esta versão não emite token de sessão.")
    public UsuarioResposta entrar(@Valid @RequestBody LoginRequisicao requisicao) {
        return servico.autenticar(requisicao);
    }
}
