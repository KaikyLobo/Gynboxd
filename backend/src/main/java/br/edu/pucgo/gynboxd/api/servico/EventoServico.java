package br.edu.pucgo.gynboxd.api.servico;

import br.edu.pucgo.gynboxd.api.dominio.Evento;
import br.edu.pucgo.gynboxd.api.repositorio.CategoriaRepository;
import br.edu.pucgo.gynboxd.api.repositorio.EventoRepository;
import br.edu.pucgo.gynboxd.api.repositorio.EventoRepository.AgregadoDeNotas;
import br.edu.pucgo.gynboxd.api.web.RecursoNaoEncontradoException;
import br.edu.pucgo.gynboxd.api.web.RequisicaoInvalidaException;
import br.edu.pucgo.gynboxd.api.web.dto.ErroResposta.CampoErro;
import br.edu.pucgo.gynboxd.api.web.dto.DestaqueResposta;
import br.edu.pucgo.gynboxd.api.web.dto.DestaquesEnvelope;
import br.edu.pucgo.gynboxd.api.web.dto.EventoResposta;
import br.edu.pucgo.gynboxd.api.web.dto.PaginaResposta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EventoServico {

    private static final int TAMANHO_MAXIMO = 50;

    private final EventoRepository eventos;
    private final CategoriaRepository categorias;

    public EventoServico(EventoRepository eventos, CategoriaRepository categorias) {
        this.eventos = eventos;
        this.categorias = categorias;
    }

    /**
     * Lista eventos aplicando os filtros opcionais do contrato.
     * Os parametros chegam como texto justamente para que um valor mal formatado
     * entre na lista de erros em vez de estourar antes da validacao - assim a
     * resposta 400 aponta todos os campos invalidos de uma vez.
     */
    @Transactional(readOnly = true)
    public PaginaResposta<EventoResposta> listar(String categoria, String cidade, String data,
                                                 Integer pagina, Integer tamanho) {
        List<CampoErro> erros = new ArrayList<>();

        if (categoria != null && !categorias.existsBySlug(categoria)) {
            List<String> aceitas = categorias.listarSlugs();
            String problema = aceitas.isEmpty()
                    ? "Valor '" + categoria + "' não existe."
                    : "Valor '" + categoria + "' não existe. Use: " + String.join(", ", aceitas) + ".";
            erros.add(new CampoErro("categoria", problema));
        }

        LocalDate dataFiltro = null;
        if (data != null && !data.isBlank()) {
            try {
                dataFiltro = LocalDate.parse(data);
            } catch (DateTimeParseException e) {
                erros.add(new CampoErro("data", "Formato inválido. Use YYYY-MM-DD (ex.: 2026-09-05)."));
            }
        }

        int numeroPagina = pagina == null ? 0 : pagina;
        if (numeroPagina < 0) {
            erros.add(new CampoErro("pagina", "Deve ser zero ou maior."));
        }

        int itensPorPagina = tamanho == null ? 20 : tamanho;
        if (itensPorPagina < 1 || itensPorPagina > TAMANHO_MAXIMO) {
            erros.add(new CampoErro("tamanho", "Deve estar entre 1 e " + TAMANHO_MAXIMO + "."));
        }

        if (!erros.isEmpty()) {
            throw new RequisicaoInvalidaException(erros);
        }

        Page<Evento> pagina1 = eventos.buscarComFiltros(categoria, cidade, dataFiltro,
                PageRequest.of(numeroPagina, itensPorPagina));

        return new PaginaResposta<>(
                comNotas(pagina1.getContent()),
                pagina1.getNumber(),
                pagina1.getSize(),
                pagina1.getTotalElements(),
                pagina1.getTotalPages());
    }

    /**
     * "Em alta essa semana": os eventos com mais registros nos ultimos 7 dias.
     * Sem nenhum registro recente a lista ficaria vazia e o carrossel da home
     * sumiria, entao nesse caso caimos para os eventos mais novos.
     */
    @Transactional(readOnly = true)
    public DestaquesEnvelope destaques(Integer limite) {
        int quantidade = limite == null ? 10 : limite;
        if (quantidade < 1 || quantidade > 20) {
            throw new RequisicaoInvalidaException(
                    List.of(new CampoErro("limite", "Deve estar entre 1 e 20.")));
        }

        PageRequest paginacao = PageRequest.of(0, quantidade);
        List<Long> ids = eventos.idsEmAlta(LocalDate.now().minusDays(7), paginacao);
        if (ids.isEmpty()) {
            ids = eventos.idsMaisRecentes(paginacao);
        }

        // findAllById nao preserva a ordem dos ids, entao reordenamos aqui.
        Map<Long, Evento> porId = eventos.findAllById(ids).stream()
                .collect(Collectors.toMap(Evento::getId, Function.identity()));

        List<DestaqueResposta> conteudo = ids.stream()
                .map(porId::get)
                .filter(e -> e != null)
                .map(e -> new DestaqueResposta(e.getId(), e.getNome(), e.getAno(), e.getImagemUrl()))
                .toList();

        return new DestaquesEnvelope(conteudo, quantidade);
    }

    @Transactional(readOnly = true)
    public EventoResposta buscarPorId(Long id) {
        Evento evento = eventos.findById(id).orElseThrow(() ->
                new RecursoNaoEncontradoException("Evento com id " + id + " não foi encontrado."));
        return comNotas(List.of(evento)).get(0);
    }

    /**
     * Busca a media e o total de avaliacoes de todos os eventos da pagina em uma
     * unica consulta, em vez de uma por evento.
     */
    private List<EventoResposta> comNotas(List<Evento> lista) {
        if (lista.isEmpty()) {
            return List.of();
        }
        List<Long> ids = lista.stream().map(Evento::getId).toList();
        Map<Long, AgregadoDeNotas> porEvento = eventos.agregarNotas(ids).stream()
                .collect(Collectors.toMap(AgregadoDeNotas::getEventoId, Function.identity()));

        return lista.stream().map(e -> paraResposta(e, porEvento.get(e.getId()))).toList();
    }

    private EventoResposta paraResposta(Evento evento, AgregadoDeNotas notas) {
        BigDecimal media = null;
        long total = 0;
        if (notas != null && notas.getMedia() != null) {
            // Uma casa decimal: a media de 4, 5 e 4 vira 4.3, nao 4.333333.
            media = BigDecimal.valueOf(notas.getMedia()).setScale(1, RoundingMode.HALF_UP);
            total = notas.getTotal();
        }

        return new EventoResposta(
                evento.getId(),
                evento.getNome(),
                evento.getAno(),
                evento.getDataInicio(),
                evento.getLocal().getBairro(),
                evento.getLocal().getCidade(),
                evento.getCategoria().getSlug(),
                evento.getTags() == null ? List.of() : evento.getTags(),
                evento.getImagemUrl(),
                evento.getDescricao(),
                media,
                total);
    }
}
