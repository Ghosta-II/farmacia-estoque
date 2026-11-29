package br.edu.farmacia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.farmacia.domain.Categoria;
import br.edu.farmacia.domain.Lote;
import br.edu.farmacia.domain.MovimentacaoEstoque;
import br.edu.farmacia.domain.Perfil;
import br.edu.farmacia.domain.Produto;
import br.edu.farmacia.domain.TipoMovimentacao;
import br.edu.farmacia.domain.Usuario;
import br.edu.farmacia.domain.exception.RecursoNaoEncontradoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.dto.AlterarLoteRequest;
import br.edu.farmacia.dto.CriarLoteRequest;
import br.edu.farmacia.dto.LoteResponse;
import br.edu.farmacia.repository.LoteRepository;
import br.edu.farmacia.repository.MovimentacaoEstoqueRepository;
import br.edu.farmacia.repository.ProdutoRepository;
import br.edu.farmacia.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class LoteServiceTest {

  private static final String FABRICANTE = "Laboratório Central";
  private static final LocalDate VALIDADE_2027 = LocalDate.of(2027, 6, 30);
  private static final LocalDate VALIDADE_2028 = LocalDate.of(2028, 12, 31);
  private static final Long ID_INEXISTENTE = 999_999L;

  @Autowired private LoteService service;
  @Autowired private LoteRepository lotes;
  @Autowired private ProdutoRepository produtos;
  @Autowired private UsuarioRepository usuarios;
  @Autowired private MovimentacaoEstoqueRepository movimentacoes;
  @PersistenceContext private EntityManager entityManager;

  @Test
  void cadastrarPersisteLoteEGeraMovimentacaoDeEntradaParaUsuarioLogado() {
    Produto produto = salvarProduto("MED-LOT-01", "Dipirona");
    Usuario farmaceutico = salvarUsuario("farm.lote.novo", Perfil.FARMACEUTICO);

    LoteResponse criado =
        service.cadastrar(
            new CriarLoteRequest(produto.getId(), "L-2027-01", FABRICANTE, VALIDADE_2027, 80),
            farmaceutico.getLogin());
    esvaziarMemoria();

    Lote loteNoBanco = lotes.findById(criado.id()).orElseThrow();
    assertTrue(loteNoBanco.isAtivo());
    assertEquals(80, loteNoBanco.getQuantidadeAtual());
    assertNotNull(loteNoBanco.getDataEntrada());
    assertEquals(produto.getId(), criado.produtoId());
    assertEquals("Dipirona", criado.produtoNome());

    List<MovimentacaoEstoque> registradas =
        movimentacoes.findAll().stream()
            .filter(mov -> mov.getLote().getId().equals(criado.id()))
            .toList();
    assertEquals(1, registradas.size());
    MovimentacaoEstoque entrada = registradas.getFirst();
    assertEquals(TipoMovimentacao.ENTRADA, entrada.getTipo());
    assertEquals(80, entrada.getQuantidade());
    assertEquals(farmaceutico.getId(), entrada.getRegistradoPor().getId());
  }

  @Test
  void cadastrarRecusaProdutoInexistenteOuInativoENumeroLoteDuplicado() {
    Produto produto = salvarProduto("MED-LOT-02", "Amoxicilina");
    Produto inativo = salvarProduto("MED-LOT-03", "Produto Inativo");
    inativo.desativar();
    produtos.save(inativo);
    Usuario farmaceutico = salvarUsuario("farm.lote.regra", Perfil.FARMACEUTICO);
    String login = farmaceutico.getLogin();

    service.cadastrar(
        new CriarLoteRequest(produto.getId(), "L-DUP-01", FABRICANTE, VALIDADE_2027, 20), login);

    CriarLoteRequest produtoInexistente =
        new CriarLoteRequest(ID_INEXISTENTE, "L-404", FABRICANTE, VALIDADE_2027, 10);
    CriarLoteRequest produtoInativo =
        new CriarLoteRequest(inativo.getId(), "L-INA", FABRICANTE, VALIDADE_2027, 10);
    CriarLoteRequest numeroDuplicado =
        new CriarLoteRequest(produto.getId(), "  L-DUP-01  ", FABRICANTE, VALIDADE_2028, 15);

    assertThrows(
        RecursoNaoEncontradoException.class, () -> service.cadastrar(produtoInexistente, login));
    assertThrows(RegraNegocioException.class, () -> service.cadastrar(produtoInativo, login));
    assertThrows(RegraNegocioException.class, () -> service.cadastrar(numeroDuplicado, login));
  }

  @Test
  void listarRetornaOrdenadoPorValidadeEFiltraPorProduto() {
    Produto primeiro = salvarProduto("MED-LOT-04", "Paracetamol");
    Produto segundo = salvarProduto("MED-LOT-05", "Omeprazol");
    Usuario farmaceutico = salvarUsuario("farm.lote.lista", Perfil.FARMACEUTICO);
    String login = farmaceutico.getLogin();

    LoteResponse venceDepois =
        service.cadastrar(
            new CriarLoteRequest(primeiro.getId(), "L-2028", FABRICANTE, VALIDADE_2028, 40), login);
    LoteResponse venceAntes =
        service.cadastrar(
            new CriarLoteRequest(primeiro.getId(), "L-2027", FABRICANTE, VALIDADE_2027, 25), login);
    LoteResponse outroProduto =
        service.cadastrar(
            new CriarLoteRequest(
                segundo.getId(), "L-OUTRO", FABRICANTE, LocalDate.of(2029, 1, 15), 10),
            login);
    esvaziarMemoria();

    List<LoteResponse> doPrimeiro = service.listar(primeiro.getId());
    List<LoteResponse> todos = service.listar(null);

    assertEquals(
        List.of(venceAntes.id(), venceDepois.id()),
        doPrimeiro.stream().map(LoteResponse::id).toList());
    // O banco pode ter outros lotes (os de demonstração): o teste olha só os que ele criou.
    List<Long> criados = List.of(venceAntes.id(), venceDepois.id(), outroProduto.id());
    assertEquals(
        List.of(venceAntes.id(), venceDepois.id(), outroProduto.id()),
        todos.stream().map(LoteResponse::id).filter(criados::contains).toList());
    assertThrows(RecursoNaoEncontradoException.class, () -> service.listar(ID_INEXISTENTE));
  }

  @Test
  void alterarAtualizaDadosERecusaNumeroLoteDuplicadoNoMesmoProduto() {
    Produto produto = salvarProduto("MED-LOT-06", "Ibuprofeno");
    Usuario farmaceutico = salvarUsuario("farm.lote.alt", Perfil.FARMACEUTICO);
    String login = farmaceutico.getLogin();

    LoteResponse lote1 =
        service.cadastrar(
            new CriarLoteRequest(produto.getId(), "L-ALT-01", FABRICANTE, VALIDADE_2027, 30),
            login);
    LoteResponse lote2 =
        service.cadastrar(
            new CriarLoteRequest(produto.getId(), "L-ALT-02", FABRICANTE, VALIDADE_2028, 15),
            login);

    LoteResponse alterado =
        service.alterar(
            lote1.id(), new AlterarLoteRequest("L-ALT-01-B", "Novo Fabricante", VALIDADE_2028));
    esvaziarMemoria();

    assertEquals("L-ALT-01-B", alterado.numeroLote());
    assertEquals("Novo Fabricante", alterado.fabricante());
    assertEquals(VALIDADE_2028, alterado.dataValidade());
    assertEquals(30, alterado.quantidadeAtual());

    AlterarLoteRequest duplicado =
        new AlterarLoteRequest(lote2.numeroLote(), FABRICANTE, VALIDADE_2027);
    Long lote1Id = lote1.id();
    assertThrows(RegraNegocioException.class, () -> service.alterar(lote1Id, duplicado));
  }

  @Test
  void desativarMarcaLoteComoInativo() {
    Produto produto = salvarProduto("MED-LOT-07", "Soro Fisiológico");
    Usuario farmaceutico = salvarUsuario("farm.lote.des", Perfil.FARMACEUTICO);

    LoteResponse criado =
        service.cadastrar(
            new CriarLoteRequest(produto.getId(), "L-DES-01", FABRICANTE, VALIDADE_2027, 50),
            farmaceutico.getLogin());

    service.desativar(criado.id());
    esvaziarMemoria();

    assertFalse(lotes.findById(criado.id()).orElseThrow().isAtivo());
    assertThrows(RecursoNaoEncontradoException.class, () -> service.desativar(ID_INEXISTENTE));
  }

  private Produto salvarProduto(String codigo, String nome) {
    return produtos.save(
        Produto.novo(codigo, nome, Categoria.MEDICAMENTO, "Comprimido", "500 mg", "Caixa", 10));
  }

  private Usuario salvarUsuario(String login, Perfil perfil) {
    return usuarios.save(Usuario.novo("Profissional " + login, login, "hash123", perfil));
  }

  private void esvaziarMemoria() {
    entityManager.flush();
    entityManager.clear();
  }
}
