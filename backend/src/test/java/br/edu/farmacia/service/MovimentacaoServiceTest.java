package br.edu.farmacia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.edu.farmacia.domain.Categoria;
import br.edu.farmacia.domain.Lote;
import br.edu.farmacia.domain.MovimentacaoEstoque;
import br.edu.farmacia.domain.Perfil;
import br.edu.farmacia.domain.Produto;
import br.edu.farmacia.domain.TipoMovimentacao;
import br.edu.farmacia.domain.Usuario;
import br.edu.farmacia.domain.exception.DadoInvalidoException;
import br.edu.farmacia.domain.exception.RecursoNaoEncontradoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.domain.exception.SaldoInsuficienteException;
import br.edu.farmacia.dto.EntradaEstoqueRequest;
import br.edu.farmacia.dto.EstornoRequest;
import br.edu.farmacia.dto.MovimentacaoResponse;
import br.edu.farmacia.dto.SaidaEstoqueRequest;
import br.edu.farmacia.repository.LoteRepository;
import br.edu.farmacia.repository.MovimentacaoEstoqueRepository;
import br.edu.farmacia.repository.ProdutoRepository;
import br.edu.farmacia.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class MovimentacaoServiceTest {

  private static final String FABRICANTE = "Laboratório Central";
  private static final String SETOR_UTI = "UTI Adulto";
  private static final String LOGIN_INEXISTENTE = "usuario.inexistente";
  private static final LocalDate HOJE = LocalDate.of(2026, 11, 28);
  private static final LocalDate VALIDADE_PADRAO = LocalDate.of(2027, 12, 31);
  private static final LocalDateTime ENTRADA_PADRAO = LocalDateTime.of(2026, 11, 20, 9, 0);
  private static final Long ID_INEXISTENTE = 999_999L;

  @Autowired private MovimentacaoService service;
  @Autowired private MovimentacaoEstoqueRepository movimentacoes;
  @Autowired private LoteRepository lotes;
  @Autowired private ProdutoRepository produtos;
  @Autowired private UsuarioRepository usuarios;
  @PersistenceContext private EntityManager entityManager;

  @Test
  void registrarEntradaCreditaSaldoNoBancoEPersisteMovimentacao() {
    Produto produto = salvarProduto("MED-ENT-01", "Dipirona");
    Lote lote = salvarLote(produto, "L-ENT-01", VALIDADE_PADRAO, 40);
    Usuario farmaceutico = salvarUsuario("farm.entrada", Perfil.FARMACEUTICO);

    MovimentacaoResponse resposta =
        service.registrarEntrada(
            new EntradaEstoqueRequest(lote.getId(), 25), farmaceutico.getLogin());
    esvaziarMemoria();

    Lote loteNoBanco = lotes.findById(lote.getId()).orElseThrow();
    MovimentacaoEstoque gravada = movimentacoes.findById(resposta.id()).orElseThrow();

    assertEquals(65, loteNoBanco.getQuantidadeAtual());
    assertEquals(TipoMovimentacao.ENTRADA, gravada.getTipo());
    assertEquals(25, gravada.getQuantidade());
    assertNotNull(gravada.getRegistradoEm());
    assertEquals(lote.getId(), resposta.loteId());
    assertEquals("L-ENT-01", resposta.numeroLote());
    assertEquals(produto.getId(), resposta.produtoId());
    assertEquals("Dipirona", resposta.produtoNome());
    assertEquals(farmaceutico.getId(), resposta.registradoPorId());
    assertEquals(farmaceutico.getNomeCompleto(), resposta.registradoPorNome());
    assertNull(resposta.movimentacaoOrigemId());
  }

  @Test
  void registrarSaidaConsomeLotesEmOrdemFefoEPersisteSaldosAtualizados() {
    Produto produto = salvarProduto("MED-SAI-01", "Amoxicilina");
    Lote vencido = salvarLote(produto, "L-VENC", HOJE.minusDays(1), 100);
    Lote venceDepois = salvarLote(produto, "L-2028", LocalDate.of(2028, 6, 15), 30);
    Lote venceAntes = salvarLote(produto, "L-2027", LocalDate.of(2027, 3, 10), 25);
    Usuario auxiliar = salvarUsuario("aux.saida", Perfil.AUXILIAR);

    List<MovimentacaoResponse> respostas =
        service.registrarSaidaEmData(
            new SaidaEstoqueRequest(produto.getId(), 40, SETOR_UTI), auxiliar.getLogin(), HOJE);
    esvaziarMemoria();

    assertEquals(2, respostas.size());
    assertEquals(venceAntes.getId(), respostas.get(0).loteId());
    assertEquals(25, respostas.get(0).quantidade());
    assertEquals(venceDepois.getId(), respostas.get(1).loteId());
    assertEquals(15, respostas.get(1).quantidade());
    assertEquals(SETOR_UTI, respostas.get(0).setorDestino());

    assertEquals(0, lotes.findById(venceAntes.getId()).orElseThrow().getQuantidadeAtual());
    assertEquals(15, lotes.findById(venceDepois.getId()).orElseThrow().getQuantidadeAtual());
    assertEquals(100, lotes.findById(vencido.getId()).orElseThrow().getQuantidadeAtual());
  }

  @Test
  void registrarSaidaPublicaUsaDataAtualEComSaldoInsuficienteNaoAlteraLotes() {
    Produto produto = salvarProduto("MED-SAI-02", "Ibuprofeno");
    LocalDate validadeFutura = LocalDate.now().plusYears(2);
    Lote lote = salvarLote(produto, "L-FUT-01", validadeFutura, 30);
    Usuario auxiliar = salvarUsuario("aux.publico", Perfil.AUXILIAR);

    List<MovimentacaoResponse> saidas =
        service.registrarSaida(
            new SaidaEstoqueRequest(produto.getId(), 10, "Pediatria"), auxiliar.getLogin());
    assertEquals(1, saidas.size());
    assertEquals(20, lotes.findById(lote.getId()).orElseThrow().getQuantidadeAtual());

    SaidaEstoqueRequest pedidoAcimaDoSaldo =
        new SaidaEstoqueRequest(produto.getId(), 25, SETOR_UTI);
    assertThrows(
        SaldoInsuficienteException.class,
        () -> service.registrarSaida(pedidoAcimaDoSaldo, auxiliar.getLogin()));
    assertEquals(20, lotes.findById(lote.getId()).orElseThrow().getQuantidadeAtual());
  }

  @Test
  void registrarEstornoDeSaidaReverteSaldoERecusaSegundoEstornoDaMesmaOrigem() {
    Produto produto = salvarProduto("MED-EST-01", "Paracetamol");
    LocalDate validadeFutura = LocalDate.now().plusYears(2);
    Lote lote = salvarLote(produto, "L-EST-01", validadeFutura, 50);
    Usuario auxiliar = salvarUsuario("aux.estorno", Perfil.AUXILIAR);
    Usuario rt = salvarUsuario("rt.estorno", Perfil.FARMACEUTICO_RT);

    MovimentacaoResponse saida =
        service
            .registrarSaida(
                new SaidaEstoqueRequest(produto.getId(), 20, SETOR_UTI), auxiliar.getLogin())
            .getFirst();
    assertEquals(30, lotes.findById(lote.getId()).orElseThrow().getQuantidadeAtual());

    Long saidaId = saida.id();
    EstornoRequest pedidoEstorno = new EstornoRequest("Lançamento em setor errado");
    MovimentacaoResponse estorno = service.registrarEstorno(saidaId, pedidoEstorno, rt.getLogin());
    esvaziarMemoria();

    assertEquals(TipoMovimentacao.ESTORNO, estorno.tipo());
    assertEquals(saidaId, estorno.movimentacaoOrigemId());
    assertEquals(50, lotes.findById(lote.getId()).orElseThrow().getQuantidadeAtual());

    EstornoRequest segundoEstorno = new EstornoRequest("Tentativa duplicada");
    assertThrows(
        RegraNegocioException.class,
        () -> service.registrarEstorno(saidaId, segundoEstorno, rt.getLogin()));
    assertEquals(50, lotes.findById(lote.getId()).orElseThrow().getQuantidadeAtual());
  }

  @Test
  void registrarEstornoDeEntradaDebitaSaldoNoBanco() {
    Produto produto = salvarProduto("MED-EST-02", "Omeprazol");
    Lote lote = salvarLote(produto, "L-EST-02", VALIDADE_PADRAO, 30);
    Usuario auxiliar = salvarUsuario("aux.estorno2", Perfil.AUXILIAR);
    Usuario rt = salvarUsuario("rt.estorno2", Perfil.FARMACEUTICO_RT);

    MovimentacaoResponse entrada =
        service.registrarEntrada(new EntradaEstoqueRequest(lote.getId(), 20), auxiliar.getLogin());
    MovimentacaoResponse estorno =
        service.registrarEstornoEmData(
            entrada.id(), new EstornoRequest("Quantidade digitada incorreta"), rt.getLogin(), HOJE);
    esvaziarMemoria();

    assertEquals(entrada.id(), estorno.movimentacaoOrigemId());
    assertEquals(30, lotes.findById(lote.getId()).orElseThrow().getQuantidadeAtual());
  }

  @Test
  void lancaRecursoNaoEncontradoQuandoIdentificadoresNaoExistemNoBanco() {
    Produto produto = salvarProduto("MED-404", "Soro Fisiológico");
    Lote lote = salvarLote(produto, "L-404", VALIDADE_PADRAO, 20);
    Usuario rt = salvarUsuario("rt.404", Perfil.FARMACEUTICO_RT);

    EntradaEstoqueRequest entradaLoteInexistente = new EntradaEstoqueRequest(ID_INEXISTENTE, 10);
    EntradaEstoqueRequest entradaValida = new EntradaEstoqueRequest(lote.getId(), 10);
    SaidaEstoqueRequest saidaProdutoInexistente =
        new SaidaEstoqueRequest(ID_INEXISTENTE, 10, SETOR_UTI);
    EstornoRequest estornoValido = new EstornoRequest("Correção");

    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> service.registrarEntrada(entradaLoteInexistente, rt.getLogin()));
    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> service.registrarEntrada(entradaValida, LOGIN_INEXISTENTE));
    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> service.registrarSaidaEmData(saidaProdutoInexistente, rt.getLogin(), HOJE));
    assertThrows(
        RecursoNaoEncontradoException.class,
        () -> service.registrarEstornoEmData(ID_INEXISTENTE, estornoValido, rt.getLogin(), HOJE));
  }

  @Test
  void validaRequisicoesECamposObrigatoriosNulos() {
    Produto produto = salvarProduto("MED-NULL", "Gaze Estéril");
    Lote lote = salvarLote(produto, "L-NULL", VALIDADE_PADRAO, 20);
    Usuario auxiliar = salvarUsuario("aux.null", Perfil.AUXILIAR);
    EntradaEstoqueRequest entradaValida = new EntradaEstoqueRequest(lote.getId(), 10);
    EntradaEstoqueRequest entradaSemQuantidade = new EntradaEstoqueRequest(lote.getId(), null);
    EstornoRequest estornoPadrao = new EstornoRequest("Erro");

    assertThrows(
        DadoInvalidoException.class, () -> service.registrarEntrada(null, auxiliar.getLogin()));
    assertThrows(
        DadoInvalidoException.class,
        () -> service.registrarEntrada(entradaSemQuantidade, auxiliar.getLogin()));
    assertThrows(DadoInvalidoException.class, () -> service.registrarEntrada(entradaValida, null));
    assertThrows(DadoInvalidoException.class, () -> service.registrarEntrada(entradaValida, "   "));
    assertThrows(
        DadoInvalidoException.class,
        () -> service.registrarSaidaEmData(null, auxiliar.getLogin(), HOJE));
    assertThrows(
        DadoInvalidoException.class,
        () -> service.registrarEstornoEmData(null, estornoPadrao, auxiliar.getLogin(), HOJE));
    assertThrows(
        DadoInvalidoException.class,
        () -> service.registrarEstornoEmData(lote.getId(), null, auxiliar.getLogin(), HOJE));
  }

  private Produto salvarProduto(String codigo, String nome) {
    return produtos.save(
        Produto.novo(codigo, nome, Categoria.MEDICAMENTO, "Comprimido", "500 mg", "Caixa", 10));
  }

  private Lote salvarLote(Produto produto, String numeroLote, LocalDate validade, int quantidade) {
    return lotes.save(
        Lote.novo(produto, numeroLote, FABRICANTE, validade, quantidade, ENTRADA_PADRAO));
  }

  private Usuario salvarUsuario(String login, Perfil perfil) {
    return usuarios.save(Usuario.novo("Profissional " + login, login, "hash123", perfil));
  }

  private void esvaziarMemoria() {
    entityManager.flush();
    entityManager.clear();
  }
}
