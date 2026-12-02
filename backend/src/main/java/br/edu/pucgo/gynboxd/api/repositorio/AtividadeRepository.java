package br.edu.pucgo.gynboxd.api.repositorio;

import br.edu.pucgo.gynboxd.api.dominio.Atividade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    /** O feed vem da mais nova para a mais antiga (secao 3 do contrato). */
    Page<Atividade> findAllByOrderByCriadoEmDesc(Pageable paginacao);
}
