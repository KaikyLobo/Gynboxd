package br.edu.pucgo.gynboxd.api.web;

import br.edu.pucgo.gynboxd.api.servico.EventoServico;
import br.edu.pucgo.gynboxd.api.web.dto.EventoResposta;
import br.edu.pucgo.gynboxd.api.web.dto.PaginaResposta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/eventos")
@Tag(name = "Eventos", description = "Bares, cafés, festas e festivais de Goiânia")
public class EventoController {

    private final EventoServico servico;

    public EventoController(EventoServico servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Lista eventos",
            description = "Filtros opcionais e combináveis. Sem resultados devolve 200 com conteudo vazio.")
    public PaginaResposta<EventoResposta> listar(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String cidade,
            @RequestParam(required = false) String data,
            @RequestParam(required = false) Integer pagina,
            @RequestParam(required = false) Integer tamanho) {
        return servico.listar(categoria, cidade, data, pagina, tamanho);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha um evento",
            description = "Mesmos campos de um item da lista, sem envelope.")
    public EventoResposta buscar(@PathVariable Long id) {
        return servico.buscarPorId(id);
    }
}
