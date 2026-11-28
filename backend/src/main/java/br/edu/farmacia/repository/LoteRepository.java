package br.edu.farmacia.repository;

import br.edu.farmacia.domain.Lote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoteRepository extends JpaRepository<Lote, Long> {}
