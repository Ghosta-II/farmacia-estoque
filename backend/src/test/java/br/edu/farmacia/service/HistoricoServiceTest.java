package br.edu.farmacia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.farmacia.domain.Categoria;
import br.edu.farmacia.domain.Lote;
import br.edu.farmacia.domain.MovimentacaoEstoque;
import br.edu.farmacia.domain.Perfil;
import br.edu.farmacia.domain.Produto;
import br.edu.farmacia.domain.TipoMovimentacao;
import br.edu.farmacia.domain.Usuario;
import br.edu.farmacia.dto.MovimentacaoResponse;
import br.edu.farmacia.repository.LoteRepository;
import br.edu.farmacia.repository.MovimentacaoEstoqueRepository;
import br.edu.farmacia.repository.ProdutoRepository;
import br.edu.farmacia.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Cada teste grava no banco de verdade e é desfeito no fim (@Transactional).
// O cenário é o mesmo em todos: um produto, dois lotes, uma entrada no lote A
// e, depois, uma saída do lote B. O banco pode ter outras movimentações: por isso
// quase todos os testes filtram pelo produto criado aqui.
@SpringBootTest
@Transactional
class HistoricoServiceTest {

  private static final LocalDate HOJE = LocalDate.of(2026, 11, 28);
  private static final LocalDate VALIDADE = LocalDate.of(2027, 12, 31);
  private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 11, 20, 9, 0);

  @Autowired private HistoricoService service;
  @Autowired private MovimentacaoEstoqueRepository movimentacoes;
  @Autowired private LoteRepository lotes;
  @Autowired private ProdutoRepository produtos;
  @Autowired private UsuarioRepository usuarios;
  @PersistenceContext private EntityManager entityManager;

  private Produto produto;
  private Lote loteB;
  private MovimentacaoEstoque entrada;
  private MovimentacaoEstoque saida;

  @BeforeEach
  void gravarUmaEntradaEUmaSaida() {
    Usuario auxiliar =
        usuarios.save(Usuario.novo("Jose Aldo", "teste.historico", "hash123", Perfil.AUXILIAR));
    produto =
        produtos.save(
            Produto.novo(
                "T-HIS-01",
                "Dipirona",
                Categoria.MEDICAMENTO,
                "Comprimido",
                "500 mg",
                "Caixa",
                10));
    Lote loteA = salvarLote("T-HIS-LA");
    loteB = salvarLote("T-HIS-LB");

    entrada = movimentacoes.save(MovimentacaoEstoque.registrarEntradaAdicional(loteA, 5, auxiliar));
    saida =
        movimentacoes.save(
            MovimentacaoEstoque.registrarSaida(loteB, 3, "UTI Adulto", auxiliar, HOJE));

    // Manda tudo para o banco e esvazia a memória: o service vai ler do banco de verdade.
    entityManager.flush();
    entityManager.clear();
  }

  @Test
  void semFiltroTrazTudoEAMaisNovaVemPrimeiro() {
    List<MovimentacaoResponse> historico = service.listar(null, null, null, null, null);

    int posicaoDaSaida = posicaoDe(historico, saida);
    int posicaoDaEntrada = posicaoDe(historico, entrada);
    assertTrue(posicaoDaSaida >= 0);
    assertTrue(posicaoDaEntrada >= 0);
    assertTrue(posicaoDaSaida < posicaoDaEntrada);
  }

  @Test
  void filtroPorProdutoTrazSoAsMovimentacoesDele() {
    List<MovimentacaoResponse> historico = service.listar(produto.getId(), null, null, null, null);

    assertEquals(2, historico.size());
    assertEquals(saida.getId(), historico.get(0).id());
    assertEquals(entrada.getId(), historico.get(1).id());
  }

  @Test
  void filtroPorLoteTrazSoAsMovimentacoesDele() {
    List<MovimentacaoResponse> historico = service.listar(null, loteB.getId(), null, null, null);

    assertEquals(1, historico.size());
    assertEquals(saida.getId(), historico.get(0).id());
  }

  @Test
  void filtroPorTipoTrazSoAqueleTipo() {
    List<MovimentacaoResponse> historico =
        service.listar(produto.getId(), null, TipoMovimentacao.ENTRADA, null, null);

    assertEquals(1, historico.size());
    assertEquals(entrada.getId(), historico.get(0).id());
    assertEquals(TipoMovimentacao.ENTRADA, historico.get(0).tipo());
  }

  @Test
  void filtroPorPeriodoIncluiOsDoisDiasDasPontas() {
    Long produtoId = produto.getId();
    List<MovimentacaoResponse> todas = service.listar(produtoId, null, null, null, null);
    LocalDate diaDaEntrada = todas.get(1).registradoEm().toLocalDate();
    LocalDate diaDaSaida = todas.get(0).registradoEm().toLocalDate();

    List<MovimentacaoResponse> noPeriodo =
        service.listar(produtoId, null, null, diaDaEntrada, diaDaSaida);
    List<MovimentacaoResponse> comInicioDepois =
        service.listar(produtoId, null, null, diaDaSaida.plusDays(1), null);
    List<MovimentacaoResponse> comFimAntes =
        service.listar(produtoId, null, null, null, diaDaEntrada.minusDays(1));

    assertEquals(2, noPeriodo.size());
    assertEquals(0, comInicioDepois.size());
    assertEquals(0, comFimAntes.size());
  }

  private Lote salvarLote(String numeroLote) {
    return lotes.save(Lote.novo(produto, numeroLote, "Laboratório Central", VALIDADE, 20, ENTRADA));
  }

  // Devolve em que posição da lista a movimentação está, ou -1 se não está.
  private static int posicaoDe(List<MovimentacaoResponse> lista, MovimentacaoEstoque procurada) {
    for (int posicao = 0; posicao < lista.size(); posicao++) {
      if (lista.get(posicao).id().equals(procurada.getId())) {
        return posicao;
      }
    }
    return -1;
  }
}
