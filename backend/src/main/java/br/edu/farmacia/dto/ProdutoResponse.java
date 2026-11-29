package br.edu.farmacia.dto;

import br.edu.farmacia.domain.Categoria;
import br.edu.farmacia.domain.Produto;
import java.time.LocalDateTime;

public record ProdutoResponse(
    Long id,
    String codigoInterno,
    String nome,
    Categoria categoria,
    String formaApresentacao,
    String concentracao,
    String unidadeMedida,
    int estoqueMinimo,
    boolean ativo,
    LocalDateTime criadoEm,
    LocalDateTime atualizadoEm) {

  public static ProdutoResponse de(Produto produto) {
    return new ProdutoResponse(
        produto.getId(),
        produto.getCodigoInterno(),
        produto.getNome(),
        produto.getCategoria(),
        produto.getFormaApresentacao(),
        produto.getConcentracao(),
        produto.getUnidadeMedida(),
        produto.getEstoqueMinimo(),
        produto.isAtivo(),
        produto.getCriadoEm(),
        produto.getAtualizadoEm());
  }
}
