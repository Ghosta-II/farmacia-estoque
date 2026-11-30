package br.edu.farmacia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.edu.farmacia.entity.Categoria;
import br.edu.farmacia.entity.Lote;
import br.edu.farmacia.entity.MovimentacaoEstoque;
import br.edu.farmacia.entity.Perfil;
import br.edu.farmacia.entity.Produto;
import br.edu.farmacia.entity.Usuario;
import br.edu.farmacia.exception.DadoInvalidoException;
import br.edu.farmacia.exception.LoteVencidoException;
import br.edu.farmacia.exception.RegraNegocioException;
import br.edu.farmacia.exception.SaldoInsuficienteException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class RegraFefoTest {

  private static final String FABRICANTE = "Laboratório Central";
  private static final String SETOR_UTI = "UTI Adulto";
  private static final LocalDate HOJE = LocalDate.of(2026, 11, 28);
  private static final LocalDateTime ENTRADA_PADRAO = LocalDateTime.of(2026, 11, 1, 9, 0);

  private final RegraFefo regraFefo = new RegraFefo();

  private static Produto produtoPadrao() {
    return Produto.novo(
        "MED-001", "Amoxicilina", Categoria.MEDICAMENTO, "Cápsula", "500 mg", "Caixa", 15);
  }

  private static Usuario usuarioAuxiliar() {
    return Usuario.novo("Auxiliar Plantão", "aux.plantao", "hash123", Perfil.AUXILIAR);
  }

  @Test
  void executarSaidaEscolhePrimeiroOLoteComValidadeMaisProxima() {
    Produto produto = produtoPadrao();
    Lote venceDepois =
        Lote.novo(produto, "L-2028", FABRICANTE, LocalDate.of(2028, 5, 10), 40, ENTRADA_PADRAO);
    Lote venceAntes =
        Lote.novo(produto, "L-2027", FABRICANTE, LocalDate.of(2027, 2, 15), 30, ENTRADA_PADRAO);

    List<MovimentacaoEstoque> movimentacoes =
        regraFefo.executarSaida(
            List.of(venceDepois, venceAntes), 20, "Pediatria", usuarioAuxiliar(), HOJE);

    assertEquals(1, movimentacoes.size());
    assertSame(venceAntes, movimentacoes.getFirst().getLote());
    assertEquals(20, movimentacoes.getFirst().getQuantidade());
    assertEquals(10, venceAntes.getQuantidadeAtual());
    assertEquals(40, venceDepois.getQuantidadeAtual());
  }

  @Test
  void executarSaidaConsomeMultiplosLotesEmSequenciaFefoQuandoNecessario() {
    Produto produto = produtoPadrao();
    Lote lote1 =
        Lote.novo(produto, "L-01", FABRICANTE, LocalDate.of(2027, 1, 10), 25, ENTRADA_PADRAO);
    Lote lote2 =
        Lote.novo(produto, "L-02", FABRICANTE, LocalDate.of(2027, 4, 20), 30, ENTRADA_PADRAO);
    Lote lote3 =
        Lote.novo(produto, "L-03", FABRICANTE, LocalDate.of(2027, 9, 30), 50, ENTRADA_PADRAO);

    List<MovimentacaoEstoque> movimentacoes =
        regraFefo.executarSaida(
            List.of(lote3, lote1, lote2), 40, "Centro Cirúrgico", usuarioAuxiliar(), HOJE);

    assertEquals(2, movimentacoes.size());
    assertSame(lote1, movimentacoes.get(0).getLote());
    assertEquals(25, movimentacoes.get(0).getQuantidade());
    assertSame(lote2, movimentacoes.get(1).getLote());
    assertEquals(15, movimentacoes.get(1).getQuantidade());

    assertEquals(0, lote1.getQuantidadeAtual());
    assertEquals(15, lote2.getQuantidadeAtual());
    assertEquals(50, lote3.getQuantidadeAtual());
  }

  @Test
  void executarSaidaDesempataMesmaValidadePelaDataDeEntradaMaisAntiga() {
    Produto produto = produtoPadrao();
    LocalDate mesmaValidade = LocalDate.of(2027, 6, 30);
    Lote maisRecente =
        Lote.novo(produto, "L-REC", FABRICANTE, mesmaValidade, 20, ENTRADA_PADRAO.plusDays(5));
    Lote maisAntigo = Lote.novo(produto, "L-ANT", FABRICANTE, mesmaValidade, 20, ENTRADA_PADRAO);

    List<MovimentacaoEstoque> movimentacoes =
        regraFefo.executarSaida(
            List.of(maisRecente, maisAntigo), 15, SETOR_UTI, usuarioAuxiliar(), HOJE);

    assertEquals(1, movimentacoes.size());
    assertSame(maisAntigo, movimentacoes.getFirst().getLote());
    assertEquals(5, maisAntigo.getQuantidadeAtual());
    assertEquals(20, maisRecente.getQuantidadeAtual());
  }

  @Test
  void executarSaidaPulaLotesVencidosInativosEZerados() {
    Produto produto = produtoPadrao();
    Lote vencido = Lote.novo(produto, "L-VENC", FABRICANTE, HOJE.minusDays(1), 100, ENTRADA_PADRAO);
    Lote inativo = Lote.novo(produto, "L-INAT", FABRICANTE, HOJE.plusDays(5), 100, ENTRADA_PADRAO);
    inativo.desativar();
    Lote zerado = Lote.novo(produto, "L-ZERO", FABRICANTE, HOJE.plusDays(10), 0, ENTRADA_PADRAO);
    Lote validoNoDiaDoVencimento =
        Lote.novo(produto, "L-HOJE", FABRICANTE, HOJE, 30, ENTRADA_PADRAO);

    List<MovimentacaoEstoque> movimentacoes =
        regraFefo.executarSaida(
            List.of(vencido, inativo, zerado, validoNoDiaDoVencimento),
            20,
            "Emergência",
            usuarioAuxiliar(),
            HOJE);

    assertEquals(1, movimentacoes.size());
    assertSame(validoNoDiaDoVencimento, movimentacoes.getFirst().getLote());
    assertEquals(10, validoNoDiaDoVencimento.getQuantidadeAtual());
    assertEquals(100, vencido.getQuantidadeAtual());
    assertEquals(100, inativo.getQuantidadeAtual());
  }

  @Test
  void executarSaidaComSaldoTotalInsuficienteLancaExcecaoSemAlterarNenhumLote() {
    Produto produto = produtoPadrao();
    Lote lote1 = Lote.novo(produto, "L-01", FABRICANTE, HOJE.plusDays(10), 20, ENTRADA_PADRAO);
    Lote lote2 = Lote.novo(produto, "L-02", FABRICANTE, HOJE.plusDays(30), 15, ENTRADA_PADRAO);
    List<Lote> lotes = List.of(lote1, lote2);
    Usuario auxiliar = usuarioAuxiliar();

    assertThrows(
        SaldoInsuficienteException.class,
        () -> regraFefo.executarSaida(lotes, 36, SETOR_UTI, auxiliar, HOJE));

    assertEquals(20, lote1.getQuantidadeAtual());
    assertEquals(15, lote2.getQuantidadeAtual());
  }

  @Test
  void executarSaidaQuandoSoExisteEstoqueVencidoLancaLoteVencidoException() {
    Produto produto = produtoPadrao();
    Lote vencido = Lote.novo(produto, "L-VENC", FABRICANTE, HOJE.minusDays(2), 50, ENTRADA_PADRAO);
    List<Lote> lotes = List.of(vencido);
    Usuario auxiliar = usuarioAuxiliar();

    assertThrows(
        LoteVencidoException.class,
        () -> regraFefo.executarSaida(lotes, 10, SETOR_UTI, auxiliar, HOJE));

    assertEquals(50, vencido.getQuantidadeAtual());
  }

  @Test
  void executarSaidaComListaVaziaLancaSaldoInsuficiente() {
    List<Lote> semLotes = List.of();
    Usuario auxiliar = usuarioAuxiliar();

    assertThrows(
        SaldoInsuficienteException.class,
        () -> regraFefo.executarSaida(semLotes, 10, SETOR_UTI, auxiliar, HOJE));
  }

  @Test
  void executarSaidaValidaParametrosUsuarioEMisturaDeProdutos() {
    Produto dipirona = produtoPadrao();
    Produto soro =
        Produto.novo("INS-001", "Soro", Categoria.INSUMO, "Frasco", "0,9%", "Frasco", 20);
    Lote loteDipirona =
        Lote.novo(dipirona, "L-DIP", FABRICANTE, HOJE.plusDays(20), 30, ENTRADA_PADRAO);
    Lote loteSoro = Lote.novo(soro, "L-SOR", FABRICANTE, HOJE.plusDays(20), 30, ENTRADA_PADRAO);
    List<Lote> unicoLote = List.of(loteDipirona);
    List<Lote> listaComNulo = Arrays.asList(loteDipirona, null);
    List<Lote> produtosMisturados = List.of(loteDipirona, loteSoro);
    Usuario auxiliar = usuarioAuxiliar();
    Usuario admin = Usuario.novo("Admin TI", "admin", "hash123", Perfil.ADMINISTRADOR);

    assertThrows(
        DadoInvalidoException.class,
        () -> regraFefo.executarSaida(null, 10, SETOR_UTI, auxiliar, HOJE));
    assertThrows(
        DadoInvalidoException.class,
        () -> regraFefo.executarSaida(listaComNulo, 10, SETOR_UTI, auxiliar, HOJE));
    assertThrows(
        DadoInvalidoException.class,
        () -> regraFefo.executarSaida(unicoLote, 0, SETOR_UTI, auxiliar, HOJE));
    assertThrows(
        DadoInvalidoException.class,
        () -> regraFefo.executarSaida(unicoLote, 10, " ", auxiliar, HOJE));
    assertThrows(
        DadoInvalidoException.class,
        () -> regraFefo.executarSaida(unicoLote, 10, SETOR_UTI, auxiliar, null));
    assertThrows(
        RegraNegocioException.class,
        () -> regraFefo.executarSaida(unicoLote, 10, SETOR_UTI, admin, HOJE));
    assertThrows(
        RegraNegocioException.class,
        () -> regraFefo.executarSaida(produtosMisturados, 10, SETOR_UTI, auxiliar, HOJE));
  }
}
