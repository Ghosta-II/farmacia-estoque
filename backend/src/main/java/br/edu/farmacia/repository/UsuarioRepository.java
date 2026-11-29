package br.edu.farmacia.repository;

import br.edu.farmacia.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

  Optional<Usuario> findByLogin(String login);

  boolean existsByLogin(String login);

  List<Usuario> findAllByOrderByNomeCompletoAsc();
}
