package br.edu.farmacia.service;

import br.edu.farmacia.dto.MovimentacaoResponse;
import br.edu.farmacia.entity.MovimentacaoEstoque;
import br.edu.farmacia.entity.TipoMovimentacao;
import br.edu.farmacia.repository.MovimentacaoEstoqueRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HistoricoService {

  private final MovimentacaoEstoqueRepository movimentacoes;

  public HistoricoService(MovimentacaoEstoqueRepository movimentacoes) {
    this.movimentacoes = movimentacoes;
  }

  // Lista da mais nova para a mais antiga. Filtro que vier vazio (null) não é aplicado.
  public List<MovimentacaoResponse> listar(
      Long produtoId, Long loteId, TipoMovimentacao tipo, LocalDate inicio, LocalDate fim) {
    List<MovimentacaoEstoque> todas = movimentacoes.findAllByOrderByRegistradoEmDescIdDesc();
    List<MovimentacaoResponse> resposta = new ArrayList<>();
    for (MovimentacaoEstoque movimentacao : todas) {
      if (combina(movimentacao, produtoId, loteId, tipo, inicio, fim)) {
        resposta.add(MovimentacaoResponse.de(movimentacao));
      }
    }
    return resposta;
  }

  private static boolean combina(
      MovimentacaoEstoque movimentacao,
      Long produtoId,
      Long loteId,
      TipoMovimentacao tipo,
      LocalDate inicio,
      LocalDate fim) {
    LocalDate dia = movimentacao.getRegistradoEm().toLocalDate();
    if (produtoId != null && !produtoId.equals(movimentacao.getLote().getProduto().getId())) {
      return false;
    }
    if (loteId != null && !loteId.equals(movimentacao.getLote().getId())) {
      return false;
    }
    if (tipo != null && tipo != movimentacao.getTipo()) {
      return false;
    }
    if (inicio != null && dia.isBefore(inicio)) {
      return false;
    }
    return fim == null || !dia.isAfter(fim);
  }
}
