package br.edu.farmacia.dto;

import br.edu.farmacia.entity.Produto;

// Um produto com o saldo dele: a soma das quantidades dos lotes ativos.
public record ProdutoSaldoResponse(
    Long produtoId,
    String codigoInterno,
    String nome,
    String unidadeMedida,
    int saldo,
    int estoqueMinimo) {

  public static ProdutoSaldoResponse de(Produto produto, int saldo) {
    return new ProdutoSaldoResponse(
        produto.getId(),
        produto.getCodigoInterno(),
        produto.getNome(),
        produto.getUnidadeMedida(),
        saldo,
        produto.getEstoqueMinimo());
  }
}
