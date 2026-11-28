package br.edu.farmacia.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.farmacia.domain.exception.DadoInvalidoException;
import br.edu.farmacia.domain.exception.LoteVencidoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.domain.exception.SaldoInsuficienteException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class LoteTest {

  private static final String FABRICANTE = "Anderson Silva Farmacêutica";
  private static final LocalDate VALIDADE = LocalDate.of(2027, 12, 31);
  private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 11, 21, 19, 0);

  private static Produto produtoDeExemplo() {
    return Produto.novo(
        "MED-001", "Dipirona", Categoria.MEDICAMENTO, "Comprimido", "500 mg", "Caixa", 10);
  }

  @Test
  void novoLoteNasceAtivoSemIdEGuardaOProduto() {
    Produto produto = produtoDeExemplo();

    Lote lote = Lote.novo(produto, "L2026-01", FABRICANTE, VALIDADE, 100, ENTRADA);

    assertTrue(lote.isAtivo());
    assertNull(lote.getId());
    assertSame(produto, lote.getProduto());
    assertEquals(100, lote.getQuantidadeAtual());
  }

  @Test
  void textoObrigatorioAusenteLancaDadoInvalido() {
    assertThrows(
        DadoInvalidoException.class,
        () -> Lote.novo(produtoDeExemplo(), "   ", FABRICANTE, VALIDADE, 100, ENTRADA));
    assertThrows(
        DadoInvalidoException.class,
        () -> Lote.novo(produtoDeExemplo(), "L2026-02", null, VALIDADE, 100, ENTRADA));
  }

  @Test
  void produtoOuDataAusenteLancaDadoInvalido() {
    assertThrows(
        DadoInvalidoException.class,
        () -> Lote.novo(null, "L2026-03", FABRICANTE, VALIDADE, 100, ENTRADA));
    assertThrows(
        DadoInvalidoException.class,
        () -> Lote.novo(produtoDeExemplo(), "L2026-03", FABRICANTE, null, 100, ENTRADA));
    assertThrows(
        DadoInvalidoException.class,
        () -> Lote.novo(produtoDeExemplo(), "L2026-03", FABRICANTE, VALIDADE, 100, null));
  }

  @Test
  void quantidadeNegativaLancaDadoInvalido() {
    assertThrows(
        DadoInvalidoException.class,
        () -> Lote.novo(produtoDeExemplo(), "L2026-04", FABRICANTE, VALIDADE, -1, ENTRADA));

    Lote vazio = Lote.novo(produtoDeExemplo(), "L2026-04", FABRICANTE, VALIDADE, 0, ENTRADA);
    assertEquals(0, vazio.getQuantidadeAtual());
  }

  @Test
  void estaVencidoConsideraValidoAteADataDeValidade() {
    Lote lote = Lote.novo(produtoDeExemplo(), "L2026-05", FABRICANTE, VALIDADE, 50, ENTRADA);

    assertFalse(lote.estaVencido(VALIDADE.minusDays(1)));
    assertFalse(lote.estaVencido(VALIDADE));
    assertTrue(lote.estaVencido(VALIDADE.plusDays(1)));
    assertThrows(DadoInvalidoException.class, () -> lote.estaVencido(null));
  }

  @Test
  void debitarReduzQuantidadeQuandoLoteAtivoValidoEComSaldo() {
    Lote lote = Lote.novo(produtoDeExemplo(), "L2026-06", FABRICANTE, VALIDADE, 50, ENTRADA);

    lote.debitar(20, VALIDADE);
    assertEquals(30, lote.getQuantidadeAtual());

    lote.debitar(30, VALIDADE);
    assertEquals(0, lote.getQuantidadeAtual());
  }

  @Test
  void debitarQuantidadeNaoPositivaLancaDadoInvalido() {
    Lote lote = Lote.novo(produtoDeExemplo(), "L2026-07", FABRICANTE, VALIDADE, 50, ENTRADA);

    assertThrows(DadoInvalidoException.class, () -> lote.debitar(0, VALIDADE));
    assertThrows(DadoInvalidoException.class, () -> lote.debitar(-5, VALIDADE));
    assertEquals(50, lote.getQuantidadeAtual());
  }

  @Test
  void debitarLoteInativoLancaRegraNegocio() {
    Lote lote = Lote.novo(produtoDeExemplo(), "L2026-08", FABRICANTE, VALIDADE, 50, ENTRADA);
    lote.desativar();

    assertThrows(RegraNegocioException.class, () -> lote.debitar(10, VALIDADE));
    assertEquals(50, lote.getQuantidadeAtual());
  }

  @Test
  void debitarLoteVencidoLancaLoteVencidoException() {
    Lote lote = Lote.novo(produtoDeExemplo(), "L2026-09", FABRICANTE, VALIDADE, 50, ENTRADA);

    LoteVencidoException erro =
        assertThrows(LoteVencidoException.class, () -> lote.debitar(10, VALIDADE.plusDays(1)));

    assertInstanceOf(RegraNegocioException.class, erro);
    assertEquals(50, lote.getQuantidadeAtual());
  }

  @Test
  void debitarAcimaDoSaldoLancaSaldoInsuficienteException() {
    Lote lote = Lote.novo(produtoDeExemplo(), "L2026-10", FABRICANTE, VALIDADE, 30, ENTRADA);

    SaldoInsuficienteException erro =
        assertThrows(SaldoInsuficienteException.class, () -> lote.debitar(50, VALIDADE));

    assertInstanceOf(RegraNegocioException.class, erro);
    assertEquals(30, lote.getQuantidadeAtual());
  }

  @Test
  void creditarSomaQuantidadeQuandoLoteAtivoEQuantidadePositiva() {
    Lote lote = Lote.novo(produtoDeExemplo(), "L2026-11", FABRICANTE, VALIDADE, 20, ENTRADA);

    lote.creditar(15);
    assertEquals(35, lote.getQuantidadeAtual());

    assertThrows(DadoInvalidoException.class, () -> lote.creditar(0));
    assertThrows(DadoInvalidoException.class, () -> lote.creditar(-3));

    lote.desativar();
    assertThrows(RegraNegocioException.class, () -> lote.creditar(10));
    assertEquals(35, lote.getQuantidadeAtual());
  }

  @Test
  void alterarDadosAtualizaCamposEditaveisSemAlterarSaldo() {
    Lote lote = Lote.novo(produtoDeExemplo(), "L2026-12", FABRICANTE, VALIDADE, 40, ENTRADA);
    LocalDate novaValidade = LocalDate.of(2028, 6, 30);

    lote.alterarDados("  L2026-12-B  ", "  Novo Fabricante  ", novaValidade);

    assertEquals("L2026-12-B", lote.getNumeroLote());
    assertEquals("Novo Fabricante", lote.getFabricante());
    assertEquals(novaValidade, lote.getDataValidade());
    assertEquals(40, lote.getQuantidadeAtual());
  }

  @Test
  void alterarDadosInvalidoNaoMudaNada() {
    Lote lote = Lote.novo(produtoDeExemplo(), "L2026-13", FABRICANTE, VALIDADE, 40, ENTRADA);

    assertThrows(
        DadoInvalidoException.class, () -> lote.alterarDados("L2026-13-B", FABRICANTE, null));

    assertEquals("L2026-13", lote.getNumeroLote());
    assertEquals(FABRICANTE, lote.getFabricante());
    assertEquals(VALIDADE, lote.getDataValidade());
  }

  @Test
  void desativarEReativarMudamOAtivo() {
    Lote lote = Lote.novo(produtoDeExemplo(), "L2026-14", FABRICANTE, VALIDADE, 10, ENTRADA);

    lote.desativar();
    assertFalse(lote.isAtivo());

    lote.reativar();
    assertTrue(lote.isAtivo());
  }
}
