package br.edu.pucgo.gynboxd.api.servico;

import br.edu.pucgo.gynboxd.api.dominio.Atividade;
import br.edu.pucgo.gynboxd.api.repositorio.AtividadeRepository;
import br.edu.pucgo.gynboxd.api.web.RequisicaoInvalidaException;
import br.edu.pucgo.gynboxd.api.web.dto.AtividadeResposta;
import br.edu.pucgo.gynboxd.api.web.dto.ErroResposta.CampoErro;
import br.edu.pucgo.gynboxd.api.web.dto.PaginaResposta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class AtividadeServico {

    private static final int TAMANHO_MAXIMO = 50;
    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    private final AtividadeRepository atividades;

    public AtividadeServico(AtividadeRepository atividades) {
        this.atividades = atividades;
    }

    @Transactional(readOnly = true)
    public PaginaResposta<AtividadeResposta> listar(Integer pagina, Integer tamanho) {
        List<CampoErro> erros = new ArrayList<>();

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

        Page<Atividade> pagina1 = atividades.findAllByOrderByCriadoEmDesc(
                PageRequest.of(numeroPagina, itensPorPagina));

        return new PaginaResposta<>(
                pagina1.getContent().stream().map(this::paraResposta).toList(),
                pagina1.getNumber(),
                pagina1.getSize(),
                pagina1.getTotalElements(),
                pagina1.getTotalPages());
    }

    /**
     * A frase exibida no app ("fulano avaliou um role") e montada pelo Android a
     * partir de tipo + itemCitado. A API nao manda texto pronto, so os dados.
     */
    private AtividadeResposta paraResposta(Atividade a) {
        return new AtividadeResposta(
                a.getId(),
                a.getTipo(),
                a.getUsuario().getNome(),
                a.getUsuario().getAvatarUrl(),
                a.getItemCitado(),
                a.getEvento().getId(),
                a.getEvento().getNome(),
                a.getEvento().getAno(),
                a.getRegistro() == null ? null : a.getRegistro().getNota(),
                a.getEvento().getImagemUrl(),
                a.getCriadoEm().atZone(FUSO).toOffsetDateTime().truncatedTo(ChronoUnit.SECONDS));
    }
}
