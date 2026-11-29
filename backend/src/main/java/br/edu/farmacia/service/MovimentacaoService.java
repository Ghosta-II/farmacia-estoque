package br.edu.farmacia.service;

import br.edu.farmacia.domain.Lote;
import br.edu.farmacia.domain.MovimentacaoEstoque;
import br.edu.farmacia.domain.RegraFefo;
import br.edu.farmacia.domain.Usuario;
import br.edu.farmacia.domain.exception.DadoInvalidoException;
import br.edu.farmacia.domain.exception.RecursoNaoEncontradoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.dto.EntradaEstoqueRequest;
import br.edu.farmacia.dto.EstornoRequest;
import br.edu.farmacia.dto.MovimentacaoResponse;
import br.edu.farmacia.dto.SaidaEstoqueRequest;
import br.edu.farmacia.repository.LoteRepository;
import br.edu.farmacia.repository.MovimentacaoEstoqueRepository;
import br.edu.farmacia.repository.ProdutoRepository;
import br.edu.farmacia.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MovimentacaoService {

  private static final String CAMPO_QUANTIDADE = "quantidade";

  private final MovimentacaoEstoqueRepository movimentacoes;
  private final LoteRepository lotes;
  private final ProdutoRepository produtos;
  private final UsuarioRepository usuarios;
  private final RegraFefo regraFefo = new RegraFefo();

  public MovimentacaoService(
      MovimentacaoEstoqueRepository movimentacoes,
      LoteRepository lotes,
      ProdutoRepository produtos,
      UsuarioRepository usuarios) {
    this.movimentacoes = movimentacoes;
    this.lotes = lotes;
    this.produtos = produtos;
    this.usuarios = usuarios;
  }

  public MovimentacaoResponse registrarEntrada(EntradaEstoqueRequest dados, String loginUsuario) {
    exigirPreenchido(dados, "dados da entrada");
    Lote lote = buscarLote(dados.loteId());
    Usuario usuario = buscarUsuarioPorLogin(loginUsuario);
    int quantidade = exigirPreenchido(dados.quantidade(), CAMPO_QUANTIDADE);

    MovimentacaoEstoque entrada =
        MovimentacaoEstoque.registrarEntradaAdicional(lote, quantidade, usuario);
    return MovimentacaoResponse.de(movimentacoes.save(entrada));
  }

  public List<MovimentacaoResponse> registrarSaida(SaidaEstoqueRequest dados, String loginUsuario) {
    return executarSaida(dados, loginUsuario, LocalDate.now());
  }

  List<MovimentacaoResponse> registrarSaidaEmData(
      SaidaEstoqueRequest dados, String loginUsuario, LocalDate dataReferencia) {
    return executarSaida(dados, loginUsuario, dataReferencia);
  }

  public MovimentacaoResponse registrarEstorno(
      Long movimentacaoOrigemId, EstornoRequest dados, String loginUsuario) {
    return executarEstorno(movimentacaoOrigemId, dados, loginUsuario, LocalDate.now());
  }

  MovimentacaoResponse registrarEstornoEmData(
      Long movimentacaoOrigemId,
      EstornoRequest dados,
      String loginUsuario,
      LocalDate dataReferencia) {
    return executarEstorno(movimentacaoOrigemId, dados, loginUsuario, dataReferencia);
  }

  private List<MovimentacaoResponse> executarSaida(
      SaidaEstoqueRequest dados, String loginUsuario, LocalDate dataReferencia) {
    exigirPreenchido(dados, "dados da saída");
    garantirProdutoExistente(dados.produtoId());
    Usuario usuario = buscarUsuarioPorLogin(loginUsuario);
    int quantidade = exigirPreenchido(dados.quantidade(), CAMPO_QUANTIDADE);

    List<Lote> lotesDoProduto = lotes.findByProdutoId(dados.produtoId());
    List<MovimentacaoEstoque> saidas =
        regraFefo.executarSaida(
            lotesDoProduto, quantidade, dados.setorDestino(), usuario, dataReferencia);

    return movimentacoes.saveAll(saidas).stream().map(MovimentacaoResponse::de).toList();
  }

  private MovimentacaoResponse executarEstorno(
      Long movimentacaoOrigemId,
      EstornoRequest dados,
      String loginUsuario,
      LocalDate dataReferencia) {
    exigirPreenchido(dados, "dados do estorno");
    MovimentacaoEstoque origem = buscarMovimentacao(movimentacaoOrigemId);
    Usuario usuario = buscarUsuarioPorLogin(loginUsuario);
    garantirSemEstornoAnterior(origem.getId());

    MovimentacaoEstoque estorno =
        MovimentacaoEstoque.registrarEstorno(origem, dados.motivo(), usuario, dataReferencia);
    return MovimentacaoResponse.de(movimentacoes.save(estorno));
  }

  private void garantirProdutoExistente(Long produtoId) {
    Long idValidado = exigirPreenchido(produtoId, "produtoId");
    if (!produtos.existsById(idValidado)) {
      throw new RecursoNaoEncontradoException("Produto não encontrado para o id " + idValidado);
    }
  }

  private void garantirSemEstornoAnterior(Long movimentacaoOrigemId) {
    if (movimentacoes.existsByMovimentacaoOrigemId(movimentacaoOrigemId)) {
      throw new RegraNegocioException("Esta movimentação já foi estornada.");
    }
  }

  private Lote buscarLote(Long loteId) {
    Long idValidado = exigirPreenchido(loteId, "loteId");
    return lotes
        .findById(idValidado)
        .orElseThrow(
            () -> new RecursoNaoEncontradoException("Lote não encontrado para o id " + idValidado));
  }

  private Usuario buscarUsuarioPorLogin(String login) {
    String loginValidado = exigirTexto(login, "login do usuário");
    return usuarios
        .findByLogin(loginValidado)
        .orElseThrow(() ->
            new RecursoNaoEncontradoException(
                "Usuário não encontrado para o login " + loginValidado));
  }

  private MovimentacaoEstoque buscarMovimentacao(Long movimentacaoId) {
    Long idValidado = exigirPreenchido(movimentacaoId, "movimentacaoOrigemId");
    return movimentacoes
        .findById(idValidado)
        .orElseThrow(() ->
            new RecursoNaoEncontradoException(
                "Movimentação não encontrada para o id " + idValidado));
  }

  private static <T> T exigirPreenchido(T valor, String campo) {
    return Optional.ofNullable(valor)
        .orElseThrow(() -> new DadoInvalidoException("O campo " + campo + " é obrigatório."));
  }

  private static String exigirTexto(String valor, String campo) {
    return Optional.ofNullable(valor)
        .map(String::strip)
        .filter(texto -> !texto.isEmpty())
        .orElseThrow(() -> new DadoInvalidoException("O campo " + campo + " é obrigatório."));
  }
}
