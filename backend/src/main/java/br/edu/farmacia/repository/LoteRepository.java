package br.edu.farmacia.repository;

import br.edu.farmacia.domain.Lote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoteRepository extends JpaRepository<Lote, Long> {

  List<Lote> findByProdutoId(Long produtoId);

  List<Lote> findByProdutoIdOrderByDataValidadeAsc(Long produtoId);

  List<Lote> findAllByOrderByDataValidadeAsc();

  boolean existsByProdutoIdAndNumeroLote(Long produtoId, String numeroLote);

  boolean existsByProdutoIdAndNumeroLoteAndIdNot(Long produtoId, String numeroLote, Long id);
}
