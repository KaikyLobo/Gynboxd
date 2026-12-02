package br.edu.pucgo.gynboxd.api.web;

import br.edu.pucgo.gynboxd.api.servico.AtividadeServico;
import br.edu.pucgo.gynboxd.api.web.dto.AtividadeResposta;
import br.edu.pucgo.gynboxd.api.web.dto.PaginaResposta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/atividades")
@Tag(name = "Atividades", description = "Feed da tela Início: o que as pessoas andaram fazendo")
public class AtividadeController {

    private final AtividadeServico servico;

    public AtividadeController(AtividadeServico servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Lista as atividades recentes",
            description = "Da mais nova para a mais antiga.")
    public PaginaResposta<AtividadeResposta> listar(
            @RequestParam(required = false) Integer pagina,
            @RequestParam(required = false) Integer tamanho) {
        return servico.listar(pagina, tamanho);
    }
}
