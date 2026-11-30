package br.edu.farmacia.repository;

import br.edu.farmacia.entity.MovimentacaoEstoque;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoEstoqueRepository extends JpaRepository<MovimentacaoEstoque, Long> {

  boolean existsByMovimentacaoOrigemId(Long movimentacaoOrigemId);

  List<MovimentacaoEstoque> findAllByOrderByRegistradoEmDescIdDesc();
}
