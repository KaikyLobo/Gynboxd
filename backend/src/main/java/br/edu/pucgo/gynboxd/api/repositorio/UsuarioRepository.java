package br.edu.pucgo.gynboxd.api.repositorio;

import br.edu.pucgo.gynboxd.api.dominio.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUsuario(String usuario);
}
