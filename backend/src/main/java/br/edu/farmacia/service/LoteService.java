package br.edu.farmacia.service;

import br.edu.farmacia.domain.Lote;
import br.edu.farmacia.domain.Produto;
import br.edu.farmacia.domain.exception.DadoInvalidoException;
import br.edu.farmacia.domain.exception.RecursoNaoEncontradoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.dto.AlterarLoteRequest;
import br.edu.farmacia.dto.CriarLoteRequest;
import br.edu.farmacia.dto.LoteResponse;
import br.edu.farmacia.repository.LoteRepository;
import br.edu.farmacia.repository.ProdutoRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LoteService {

  private final LoteRepository lotes;
  private final ProdutoRepository produtos;
  private final MovimentacaoService movimentacaoService;

  public LoteService(
      LoteRepository lotes, ProdutoRepository produtos, MovimentacaoService movimentacaoService) {
    this.lotes = lotes;
    this.produtos = produtos;
    this.movimentacaoService = movimentacaoService;
  }

  public LoteResponse cadastrar(CriarLoteRequest dados, String loginUsuario) {
    exigirPreenchido(dados, "dados do lote");
    int quantidadeInicial = exigirPreenchido(dados.quantidadeInicial(), "quantidade inicial");
    Produto produto = buscarProduto(dados.produtoId());
    if (!produto.isAtivo()) {
      throw new RegraNegocioException("Não é possível cadastrar lote para um produto inativo.");
    }

    Lote novo =
        Lote.novo(
            produto,
            dados.numeroLote(),
            dados.fabricante(),
            dados.dataValidade(),
            quantidadeInicial,
            LocalDateTime.now());
    garantirNumeroLoteUnico(produto.getId(), novo.getNumeroLote(), null);

    Lote salvo = lotes.save(novo);
    movimentacaoService.registrarEntradaLoteNovo(salvo, loginUsuario);
    return LoteResponse.de(salvo);
  }

  @Transactional(readOnly = true)
  public List<LoteResponse> listar(Long produtoId) {
    List<Lote> encontrados =
        Optional.ofNullable(produtoId)
            .map(this::listarPorProduto)
            .orElseGet(lotes::findAllByOrderByDataValidadeAsc);
    return encontrados.stream().map(LoteResponse::de).toList();
  }

  @Transactional(readOnly = true)
  public LoteResponse buscarPorId(Long id) {
    return LoteResponse.de(buscarLote(id));
  }

  public LoteResponse alterar(Long id, AlterarLoteRequest dados) {
    exigirPreenchido(dados, "dados do lote");
    Lote lote = buscarLote(id);
    if (dados.numeroLote() != null && !dados.numeroLote().isBlank()) {
      garantirNumeroLoteUnico(lote.getProduto().getId(), dados.numeroLote().strip(), lote.getId());
    }
    lote.alterarDados(dados.numeroLote(), dados.fabricante(), dados.dataValidade());

    return LoteResponse.de(lotes.save(lote));
  }

  public void desativar(Long id) {
    Lote lote = buscarLote(id);
    lote.desativar();
    lotes.save(lote);
  }

  private List<Lote> listarPorProduto(Long produtoId) {
    if (!produtos.existsById(produtoId)) {
      throw new RecursoNaoEncontradoException("Produto não encontrado para o id " + produtoId);
    }
    return lotes.findByProdutoIdOrderByDataValidadeAsc(produtoId);
  }

  private Produto buscarProduto(Long produtoId) {
    Long idValidado = exigirPreenchido(produtoId, "produtoId");
    return produtos
        .findById(idValidado)
        .orElseThrow(() ->
            new RecursoNaoEncontradoException("Produto não encontrado para o id " + idValidado));
  }

  private Lote buscarLote(Long id) {
    Long idValidado = exigirPreenchido(id, "id");
    return lotes
        .findById(idValidado)
        .orElseThrow(
            () -> new RecursoNaoEncontradoException("Lote não encontrado para o id " + idValidado));
  }

  private void garantirNumeroLoteUnico(Long produtoId, String numeroLote, Long idIgnorado) {
    boolean duplicado =
        idIgnorado == null
            ? lotes.existsByProdutoIdAndNumeroLote(produtoId, numeroLote)
            : lotes.existsByProdutoIdAndNumeroLoteAndIdNot(produtoId, numeroLote, idIgnorado);
    if (duplicado) {
      throw new RegraNegocioException(
          "Já existe lote " + numeroLote + " cadastrado para este produto.");
    }
  }

  private static <T> T exigirPreenchido(T valor, String campo) {
    return Optional.ofNullable(valor)
        .orElseThrow(() -> new DadoInvalidoException("O campo " + campo + " é obrigatório."));
  }
}
