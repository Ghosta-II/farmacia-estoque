package br.edu.farmacia.service;

import br.edu.farmacia.domain.Produto;
import br.edu.farmacia.domain.exception.DadoInvalidoException;
import br.edu.farmacia.domain.exception.RecursoNaoEncontradoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.dto.ProdutoRequest;
import br.edu.farmacia.dto.ProdutoResponse;
import br.edu.farmacia.repository.ProdutoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProdutoService {

  private final ProdutoRepository produtos;

  public ProdutoService(ProdutoRepository produtos) {
    this.produtos = produtos;
  }

  public ProdutoResponse cadastrar(ProdutoRequest dados) {
    exigirPreenchido(dados, "dados do produto");
    int estoqueMinimo = exigirPreenchido(dados.estoqueMinimo(), "estoque mínimo");

    Produto novo =
        Produto.novo(
            dados.codigoInterno(),
            dados.nome(),
            dados.categoria(),
            dados.formaApresentacao(),
            dados.concentracao(),
            dados.unidadeMedida(),
            estoqueMinimo);
    garantirCodigoUnico(novo.getCodigoInterno(), null);

    return ProdutoResponse.de(produtos.saveAndFlush(novo));
  }

  @Transactional(readOnly = true)
  public List<ProdutoResponse> listar(Boolean ativo) {
    List<Produto> encontrados =
        Optional.ofNullable(ativo)
            .map(produtos::findByAtivoOrderByNomeAsc)
            .orElseGet(produtos::findAllByOrderByNomeAsc);
    return encontrados.stream().map(ProdutoResponse::de).toList();
  }

  @Transactional(readOnly = true)
  public ProdutoResponse buscarPorId(Long id) {
    return ProdutoResponse.de(buscarProduto(id));
  }

  public ProdutoResponse alterar(Long id, ProdutoRequest dados) {
    exigirPreenchido(dados, "dados do produto");
    int estoqueMinimo = exigirPreenchido(dados.estoqueMinimo(), "estoque mínimo");

    Produto produto = buscarProduto(id);
    if (dados.codigoInterno() != null && !dados.codigoInterno().isBlank()) {
      garantirCodigoUnico(dados.codigoInterno().strip(), produto.getId());
    }
    produto.alterarDados(
        dados.codigoInterno(),
        dados.nome(),
        dados.categoria(),
        dados.formaApresentacao(),
        dados.concentracao(),
        dados.unidadeMedida(),
        estoqueMinimo);

    return ProdutoResponse.de(produtos.saveAndFlush(produto));
  }

  public void desativar(Long id) {
    Produto produto = buscarProduto(id);
    produto.desativar();
    produtos.save(produto);
  }

  private Produto buscarProduto(Long id) {
    Long idValidado = exigirPreenchido(id, "id");
    return produtos
        .findById(idValidado)
        .orElseThrow(() ->
            new RecursoNaoEncontradoException("Produto não encontrado para o id " + idValidado));
  }

  private void garantirCodigoUnico(String codigoInterno, Long idIgnorado) {
    boolean duplicado =
        idIgnorado == null
            ? produtos.existsByCodigoInterno(codigoInterno)
            : produtos.existsByCodigoInternoAndIdNot(codigoInterno, idIgnorado);
    if (duplicado) {
      throw new RegraNegocioException(
          "Já existe produto cadastrado com o código interno " + codigoInterno + ".");
    }
  }

  private static <T> T exigirPreenchido(T valor, String campo) {
    return Optional.ofNullable(valor)
        .orElseThrow(() -> new DadoInvalidoException("O campo " + campo + " é obrigatório."));
  }
}
