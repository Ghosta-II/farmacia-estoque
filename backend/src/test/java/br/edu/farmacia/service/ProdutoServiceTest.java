package br.edu.farmacia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.farmacia.domain.Categoria;
import br.edu.farmacia.domain.Produto;
import br.edu.farmacia.domain.exception.RecursoNaoEncontradoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.dto.ProdutoRequest;
import br.edu.farmacia.dto.ProdutoResponse;
import br.edu.farmacia.repository.ProdutoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ProdutoServiceTest {

  private static final String FORMA_COMPRIMIDO = "Comprimido";
  private static final String UNIDADE_CAIXA = "Caixa";
  private static final String CONCENTRACAO_500 = "500 mg";
  private static final Long ID_INEXISTENTE = 999_999L;

  @Autowired private ProdutoService service;
  @Autowired private ProdutoRepository produtos;
  @PersistenceContext private EntityManager entityManager;

  @Test
  void cadastrarPersisteProdutoAtivoERecusaCodigoInternoDuplicado() {
    ProdutoRequest pedido =
        new ProdutoRequest(
            "MED-SRV-01",
            "Dipirona",
            Categoria.MEDICAMENTO,
            FORMA_COMPRIMIDO,
            CONCENTRACAO_500,
            UNIDADE_CAIXA,
            15);

    ProdutoResponse criado = service.cadastrar(pedido);
    esvaziarMemoria();

    Produto noBanco = produtos.findById(criado.id()).orElseThrow();
    assertTrue(noBanco.isAtivo());
    assertEquals("MED-SRV-01", noBanco.getCodigoInterno());
    assertEquals("Dipirona", noBanco.getNome());
    assertNotNull(noBanco.getCriadoEm());
    assertNotNull(noBanco.getAtualizadoEm());

    ProdutoRequest duplicado =
        new ProdutoRequest(
            "  MED-SRV-01  ",
            "Outro Nome",
            Categoria.MEDICAMENTO,
            FORMA_COMPRIMIDO,
            CONCENTRACAO_500,
            UNIDADE_CAIXA,
            5);
    assertThrows(RegraNegocioException.class, () -> service.cadastrar(duplicado));
  }

  @Test
  void listarRetornaOrdenadoPorNomeEFiltraPorAtivo() {
    ProdutoResponse ativo =
        service.cadastrar(
            new ProdutoRequest(
                "MED-LST-01",
                "Amoxicilina",
                Categoria.MEDICAMENTO,
                "Cápsula",
                CONCENTRACAO_500,
                UNIDADE_CAIXA,
                10));
    ProdutoResponse inativo =
        service.cadastrar(
            new ProdutoRequest(
                "INS-LST-02", "Seringa 10 ml", Categoria.INSUMO, "Unidade", null, "Pacote", 30));
    service.desativar(inativo.id());
    esvaziarMemoria();

    List<ProdutoResponse> todos = service.listar(null);
    List<ProdutoResponse> apenasAtivos = service.listar(true);
    List<ProdutoResponse> apenasInativos = service.listar(false);

    // O banco pode ter outros produtos (os de demonstração): o teste olha só os que ele criou.
    List<Long> criados = List.of(ativo.id(), inativo.id());

    assertEquals(
        List.of(ativo.id(), inativo.id()),
        todos.stream().map(ProdutoResponse::id).filter(criados::contains).toList());
    assertEquals(
        List.of(ativo.id()),
        apenasAtivos.stream().map(ProdutoResponse::id).filter(criados::contains).toList());
    assertEquals(
        List.of(inativo.id()),
        apenasInativos.stream().map(ProdutoResponse::id).filter(criados::contains).toList());
  }

  @Test
  void buscarPorIdRetornaProdutoELanca404QuandoInexistente() {
    ProdutoResponse criado =
        service.cadastrar(
            new ProdutoRequest(
                "MED-BUS-01",
                "Paracetamol",
                Categoria.MEDICAMENTO,
                FORMA_COMPRIMIDO,
                "750 mg",
                UNIDADE_CAIXA,
                20));

    ProdutoResponse encontrado = service.buscarPorId(criado.id());
    assertEquals("Paracetamol", encontrado.nome());
    assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(ID_INEXISTENTE));
  }

  @Test
  void alterarAtualizaDadosERecusaCodigoDeOutroProduto() {
    ProdutoResponse primeiro =
        service.cadastrar(
            new ProdutoRequest(
                "MED-ALT-01",
                "Ibuprofeno",
                Categoria.MEDICAMENTO,
                "Gotas",
                "50 mg/ml",
                "Frasco",
                10));
    ProdutoResponse segundo =
        service.cadastrar(
            new ProdutoRequest(
                "MED-ALT-02",
                "Omeprazol",
                Categoria.MEDICAMENTO,
                "Cápsula",
                "20 mg",
                UNIDADE_CAIXA,
                12));

    ProdutoResponse alterado =
        service.alterar(
            primeiro.id(),
            new ProdutoRequest(
                "MED-ALT-01",
                "Ibuprofeno Infantil",
                Categoria.MEDICAMENTO,
                "Gotas",
                "100 mg/ml",
                "Frasco",
                25));
    esvaziarMemoria();

    assertEquals("Ibuprofeno Infantil", alterado.nome());
    assertEquals("100 mg/ml", alterado.concentracao());
    assertEquals(25, alterado.estoqueMinimo());

    ProdutoRequest conflitoCodigo =
        new ProdutoRequest(
            segundo.codigoInterno(),
            "Ibuprofeno",
            Categoria.MEDICAMENTO,
            "Gotas",
            "50 mg/ml",
            "Frasco",
            10);
    Long primeiroId = primeiro.id();
    assertThrows(RegraNegocioException.class, () -> service.alterar(primeiroId, conflitoCodigo));
  }

  @Test
  void desativarMarcaProdutoComoInativo() {
    ProdutoResponse criado =
        service.cadastrar(
            new ProdutoRequest(
                "INS-DES-01", "Gaze Estéril", Categoria.INSUMO, "Pacote", null, UNIDADE_CAIXA, 40));

    service.desativar(criado.id());
    esvaziarMemoria();

    assertFalse(produtos.findById(criado.id()).orElseThrow().isAtivo());
    assertThrows(RecursoNaoEncontradoException.class, () -> service.desativar(ID_INEXISTENTE));
  }

  private void esvaziarMemoria() {
    entityManager.flush();
    entityManager.clear();
  }
}
