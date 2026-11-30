package br.edu.farmacia.dto;

import br.edu.farmacia.entity.Lote;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoteResponse(
    Long id,
    Long produtoId,
    String produtoNome,
    String numeroLote,
    String fabricante,
    LocalDate dataValidade,
    int quantidadeAtual,
    LocalDateTime dataEntrada,
    boolean ativo) {

  public static LoteResponse de(Lote lote) {
    return new LoteResponse(
        lote.getId(),
        lote.getProduto().getId(),
        lote.getProduto().getNome(),
        lote.getNumeroLote(),
        lote.getFabricante(),
        lote.getDataValidade(),
        lote.getQuantidadeAtual(),
        lote.getDataEntrada(),
        lote.isAtivo());
  }
}
