package br.edu.pucgo.gynboxd.api.repositorio;

import br.edu.pucgo.gynboxd.api.dominio.Evento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    /**
     * Filtros opcionais e combinaveis (AND). Quando o parametro vem null, o
     * trecho correspondente nao filtra nada.
     * A comparacao de cidade e feita pelo proprio MySQL com a collation
     * utf8mb4_0900_ai_ci, que ja ignora maiusculas e acentos.
     */
    @Query("""
            select e from Evento e
            where (:categoria is null or e.categoria.slug = :categoria)
              and (:cidade is null or e.local.cidade = :cidade)
              and (:data is null or e.dataInicio = :data)
            """)
    Page<Evento> buscarComFiltros(@Param("categoria") String categoria,
                                  @Param("cidade") String cidade,
                                  @Param("data") LocalDate data,
                                  Pageable paginacao);

    /** Media e total de avaliacoes por evento, para os ids informados. */
    @Query("""
            select r.evento.id as eventoId, avg(r.nota) as media, count(r.nota) as total
            from Registro r
            where r.evento.id in :ids and r.nota is not null
            group by r.evento.id
            """)
    List<AgregadoDeNotas> agregarNotas(@Param("ids") List<Long> ids);

    /** Ids dos eventos com mais registros desde a data informada ("em alta"). */
    @Query("""
            select r.evento.id
            from Registro r
            where r.dataVisita >= :desde
            group by r.evento.id
            order by count(r.id) desc, r.evento.id asc
            """)
    List<Long> idsEmAlta(@Param("desde") LocalDate desde, Pageable paginacao);

    /** Reserva: usado so quando nao ha nenhum registro recente. */
    @Query("select e.id from Evento e order by e.ano desc, e.id desc")
    List<Long> idsMaisRecentes(Pageable paginacao);

    interface AgregadoDeNotas {
        Long getEventoId();

        Double getMedia();

        Long getTotal();
    }
}
