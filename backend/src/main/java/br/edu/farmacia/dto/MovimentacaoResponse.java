package br.edu.farmacia.dto;

import br.edu.farmacia.entity.Lote;
import br.edu.farmacia.entity.MovimentacaoEstoque;
import br.edu.farmacia.entity.Produto;
import br.edu.farmacia.entity.TipoMovimentacao;
import br.edu.farmacia.entity.Usuario;
import java.time.LocalDateTime;
import java.util.Optional;

public record MovimentacaoResponse(
    Long id,
    TipoMovimentacao tipo,
    int quantidade,
    Long loteId,
    String numeroLote,
    Long produtoId,
    String produtoNome,
    String setorDestino,
    Long movimentacaoOrigemId,
    String motivo,
    Long registradoPorId,
    String registradoPorNome,
    LocalDateTime registradoEm) {

  public static MovimentacaoResponse de(MovimentacaoEstoque movimentacao) {
    Lote lote = movimentacao.getLote();
    Produto produto = lote.getProduto();
    Usuario usuario = movimentacao.getRegistradoPor();
    Long origemId =
        Optional.ofNullable(movimentacao.getMovimentacaoOrigem())
            .map(MovimentacaoEstoque::getId)
            .orElse(null);

    return new MovimentacaoResponse(
        movimentacao.getId(),
        movimentacao.getTipo(),
        movimentacao.getQuantidade(),
        lote.getId(),
        lote.getNumeroLote(),
        produto.getId(),
        produto.getNome(),
        movimentacao.getSetorDestino(),
        origemId,
        movimentacao.getMotivo(),
        usuario.getId(),
        usuario.getNomeCompleto(),
        movimentacao.getRegistradoEm());
  }
}
