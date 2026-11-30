package br.edu.farmacia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.farmacia.dto.AlertasResponse;
import br.edu.farmacia.dto.LoteResponse;
import br.edu.farmacia.dto.ProdutoSaldoResponse;
import br.edu.farmacia.entity.Categoria;
import br.edu.farmacia.entity.Lote;
import br.edu.farmacia.entity.Produto;
import br.edu.farmacia.repository.LoteRepository;
import br.edu.farmacia.repository.ProdutoRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

// Cada teste grava no banco de verdade e é desfeito no fim (@Transactional).
// O banco pode ter outros produtos e lotes: por isso cada teste procura só o que ele criou.
@SpringBootTest
@Transactional
class AlertaServiceTest {

  private static final LocalDate HOJE = LocalDate.of(2026, 11, 28);
  private static final LocalDate VALIDADE_LONGE = LocalDate.of(2028, 12, 31);
  private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 11, 20, 9, 0);
  private static final int ESTOQUE_MINIMO = 10;
  private static final int PRODUTO_FORA_DA_LISTA = -1;

  @Autowired private AlertaService service;
  @Autowired private ProdutoRepository produtos;
  @Autowired private LoteRepository lotes;

  @Test
  void loteVencidoComQuantidadeApareceComoVencido() {
    Produto produto = salvarProduto("T-ALR-01");
    Lote vencido = salvarLote(produto, "T-ALR-L1", HOJE.minusDays(1), 20);

    AlertasResponse alertas = service.consultarEm(HOJE);

    assertTrue(temLote(alertas.lotesVencidos(), vencido));
    assertFalse(temLote(alertas.lotesAVencer(), vencido));
  }

  @Test
  void loteQueVenceHojeAindaNaoEstaVencido() {
    Produto produto = salvarProduto("T-ALR-02");
    Lote venceHoje = salvarLote(produto, "T-ALR-L1", HOJE, 20);

    AlertasResponse alertas = service.consultarEm(HOJE);

    assertFalse(temLote(alertas.lotesVencidos(), venceHoje));
    assertTrue(temLote(alertas.lotesAVencer(), venceHoje));
  }

  @Test
  void avisoDeVencimentoValeAteTrintaDias() {
    Produto produto = salvarProduto("T-ALR-03");
    Lote venceEmTrintaDias = salvarLote(produto, "T-ALR-L1", HOJE.plusDays(30), 20);
    Lote venceEmTrintaEUmDias = salvarLote(produto, "T-ALR-L2", HOJE.plusDays(31), 20);

    AlertasResponse alertas = service.consultarEm(HOJE);

    assertTrue(temLote(alertas.lotesAVencer(), venceEmTrintaDias));
    assertFalse(temLote(alertas.lotesAVencer(), venceEmTrintaEUmDias));
  }

  @Test
  void loteVencidoSemQuantidadeNaoAparece() {
    Produto produto = salvarProduto("T-ALR-04");
    Lote vencidoEVazio = salvarLote(produto, "T-ALR-L1", HOJE.minusDays(1), 0);

    AlertasResponse alertas = service.consultarEm(HOJE);

    assertFalse(temLote(alertas.lotesVencidos(), vencidoEVazio));
    assertFalse(temLote(alertas.lotesAVencer(), vencidoEVazio));
  }

  @Test
  void produtoSemLoteApareceComoEsgotado() {
    Produto produto = salvarProduto("T-ALR-05");

    AlertasResponse alertas = service.consultarEm(HOJE);

    assertEquals(0, saldoEm(alertas.produtosEsgotados(), produto));
    assertFalse(temProduto(alertas.produtosPertoDeEsgotar(), produto));
  }

  @Test
  void saldoIgualAoMinimoApareceComoPertoDeEsgotar() {
    Produto produto = salvarProduto("T-ALR-06");
    salvarLote(produto, "T-ALR-L1", VALIDADE_LONGE, ESTOQUE_MINIMO);

    AlertasResponse alertas = service.consultarEm(HOJE);

    assertEquals(ESTOQUE_MINIMO, saldoEm(alertas.produtosPertoDeEsgotar(), produto));
    assertFalse(temProduto(alertas.produtosEsgotados(), produto));
  }

  @Test
  void saldoAcimaDoMinimoSomandoDoisLotesNaoTemAlerta() {
    Produto produto = salvarProduto("T-ALR-07");
    salvarLote(produto, "T-ALR-L1", VALIDADE_LONGE, 6);
    salvarLote(produto, "T-ALR-L2", VALIDADE_LONGE, 5);

    AlertasResponse alertas = service.consultarEm(HOJE);

    assertFalse(temProduto(alertas.produtosEsgotados(), produto));
    assertFalse(temProduto(alertas.produtosPertoDeEsgotar(), produto));
  }

  @Test
  void loteInativoNaoContaNoSaldoNemNosAlertasDeValidade() {
    Produto produto = salvarProduto("T-ALR-08");
    Lote inativo =
        lotes.save(
            new Lote(null, produto, "T-ALR-L1", "Laboratório Central", HOJE, 50, ENTRADA, false));

    AlertasResponse alertas = service.consultarEm(HOJE);

    assertEquals(0, saldoEm(alertas.produtosEsgotados(), produto));
    assertFalse(temLote(alertas.lotesAVencer(), inativo));
  }

  private Produto salvarProduto(String codigo) {
    return produtos.save(
        Produto.novo(
            codigo,
            "Produto " + codigo,
            Categoria.MEDICAMENTO,
            "Comprimido",
            "500 mg",
            "Caixa",
            ESTOQUE_MINIMO));
  }

  private Lote salvarLote(Produto produto, String numeroLote, LocalDate validade, int quantidade) {
    return lotes.save(
        Lote.novo(produto, numeroLote, "Laboratório Central", validade, quantidade, ENTRADA));
  }

  private static boolean temLote(List<LoteResponse> lista, Lote lote) {
    for (LoteResponse item : lista) {
      if (item.id().equals(lote.getId())) {
        return true;
      }
    }
    return false;
  }

  private static boolean temProduto(List<ProdutoSaldoResponse> lista, Produto produto) {
    return saldoEm(lista, produto) != PRODUTO_FORA_DA_LISTA;
  }

  // Devolve o saldo que a lista mostra para o produto, ou -1 se o produto não está na lista.
  private static int saldoEm(List<ProdutoSaldoResponse> lista, Produto produto) {
    for (ProdutoSaldoResponse item : lista) {
      if (item.produtoId().equals(produto.getId())) {
        return item.saldo();
      }
    }
    return PRODUTO_FORA_DA_LISTA;
  }
}
