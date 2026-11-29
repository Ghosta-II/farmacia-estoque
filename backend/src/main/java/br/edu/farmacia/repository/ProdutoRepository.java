package br.edu.farmacia.repository;

import br.edu.farmacia.domain.Produto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

  boolean existsByCodigoInterno(String codigoInterno);

  boolean existsByCodigoInternoAndIdNot(String codigoInterno, Long id);

  List<Produto> findAllByOrderByNomeAsc();

  List<Produto> findByAtivoOrderByNomeAsc(boolean ativo);
}
