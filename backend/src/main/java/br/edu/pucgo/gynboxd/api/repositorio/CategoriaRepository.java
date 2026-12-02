package br.edu.pucgo.gynboxd.api.repositorio;

import br.edu.pucgo.gynboxd.api.dominio.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsBySlug(String slug);

    /** Usado na mensagem de erro 400, para listar os valores aceitos. */
    @Query("select c.slug from Categoria c order by c.slug")
    List<String> listarSlugs();
}
