package br.edu.farmacia.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.edu.farmacia.domain.exception.DadoInvalidoException;
import br.edu.farmacia.domain.exception.LoteVencidoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.domain.exception.SaldoInsuficienteException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class MovimentacaoEstoqueTest {

  private static final String FABRICANTE = "Laboratório Central";
  private static final String SETOR_UTI = "UTI Adulto";
  private static final LocalDate HOJE = LocalDate.of(2026, 11, 28);
  private static final LocalDate VALIDADE_FUTURA = LocalDate.of(2027, 12, 31);
  private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 11, 20, 8, 30);

  private static Produto produtoPadrao() {
    return Produto.novo(
        "MED-001", "Dipirona", Categoria.MEDICAMENTO, "Comprimido", "500 mg", "Caixa", 10);
  }

  private static Lote loteComSaldo(int quantidade) {
    return Lote.novo(produtoPadrao(), "L2026-01", FABRICANTE, VALIDADE_FUTURA, quantidade, ENTRADA);
  }

  private static Usuario usuarioComPerfil(Perfil perfil) {
    return Usuario.novo("Profissional Teste", "login.teste", "hash123", perfil);
  }

  @Test
  void registrarEntradaLoteNovoMantemSaldoInicialECriaMovimentacao() {
    Lote lote = loteComSaldo(100);
    Usuario auxiliar = usuarioComPerfil(Perfil.AUXILIAR);

    MovimentacaoEstoque entrada = MovimentacaoEstoque.registrarEntradaLoteNovo(lote, auxiliar);

    assertEquals(100, lote.getQuantidadeAtual());
    assertEquals(TipoMovimentacao.ENTRADA, entrada.getTipo());
    assertEquals(100, entrada.getQuantidade());
    assertSame(lote, entrada.getLote());
    assertSame(auxiliar, entrada.getRegistradoPor());
    assertNull(entrada.getId());
    assertNull(entrada.getSetorDestino());
    assertNull(entrada.getMovimentacaoOrigem());
    assertNull(entrada.getMotivo());
    assertNull(entrada.getRegistradoEm());
  }

  @Test
  void registrarEntradaLoteNovoRecusaLoteNuloZeradoOuInativo() {
    Usuario auxiliar = usuarioComPerfil(Perfil.AUXILIAR);
    Lote loteZerado = loteComSaldo(0);
    Lote loteInativo = loteComSaldo(10);
    loteInativo.desativar();

    assertThrows(
        DadoInvalidoException.class,
        () -> MovimentacaoEstoque.registrarEntradaLoteNovo(null, auxiliar));
    assertThrows(
        DadoInvalidoException.class,
        () -> MovimentacaoEstoque.registrarEntradaLoteNovo(loteZerado, auxiliar));
    assertThrows(
        RegraNegocioException.class,
        () -> MovimentacaoEstoque.registrarEntradaLoteNovo(loteInativo, auxiliar));
  }

  @Test
  void registrarEntradaAdicionalCreditaNoLoteECriaMovimentacao() {
    Lote lote = loteComSaldo(40);
    Usuario farmaceutico = usuarioComPerfil(Perfil.FARMACEUTICO);

    MovimentacaoEstoque entrada =
        MovimentacaoEstoque.registrarEntradaAdicional(lote, 25, farmaceutico);

    assertEquals(65, lote.getQuantidadeAtual());
    assertEquals(TipoMovimentacao.ENTRADA, entrada.getTipo());
    assertEquals(25, entrada.getQuantidade());

    assertThrows(
        DadoInvalidoException.class,
        () -> MovimentacaoEstoque.registrarEntradaAdicional(lote, 0, farmaceutico));
    assertEquals(65, lote.getQuantidadeAtual());
  }

  @Test
  void registrarSaidaDebitaDoLoteENaoAlteraSaldoSeDadosForemInvalidos() {
    Lote lote = loteComSaldo(50);
    Usuario auxiliar = usuarioComPerfil(Perfil.AUXILIAR);

    MovimentacaoEstoque saida =
        MovimentacaoEstoque.registrarSaida(lote, 15, "  UTI Adulto  ", auxiliar, HOJE);

    assertEquals(35, lote.getQuantidadeAtual());
    assertEquals(TipoMovimentacao.SAIDA, saida.getTipo());
    assertEquals(15, saida.getQuantidade());
    assertEquals(SETOR_UTI, saida.getSetorDestino());

    assertThrows(
        DadoInvalidoException.class,
        () -> MovimentacaoEstoque.registrarSaida(lote, 10, "   ", auxiliar, HOJE));
    assertEquals(35, lote.getQuantidadeAtual());
  }

  @Test
  void registrarSaidaPropagaErrosDeValidadeESaldoDoLote() {
    Lote lote = loteComSaldo(20);
    Usuario auxiliar = usuarioComPerfil(Perfil.AUXILIAR);
    LocalDate aposValidade = VALIDADE_FUTURA.plusDays(1);

    assertThrows(
        SaldoInsuficienteException.class,
        () -> MovimentacaoEstoque.registrarSaida(lote, 25, SETOR_UTI, auxiliar, HOJE));
    assertThrows(
        LoteVencidoException.class,
        () -> MovimentacaoEstoque.registrarSaida(lote, 5, SETOR_UTI, auxiliar, aposValidade));
    assertEquals(20, lote.getQuantidadeAtual());
  }

  @Test
  void registrarEstornoDeSaidaDevolveSaldoAoLote() {
    Lote lote = loteComSaldo(50);
    Usuario auxiliar = usuarioComPerfil(Perfil.AUXILIAR);
    Usuario rt = usuarioComPerfil(Perfil.FARMACEUTICO_RT);

    MovimentacaoEstoque saidaOriginal =
        MovimentacaoEstoque.registrarSaida(lote, 20, "Pronto Socorro", auxiliar, HOJE);
    assertEquals(30, lote.getQuantidadeAtual());

    MovimentacaoEstoque estorno =
        MovimentacaoEstoque.registrarEstorno(
            saidaOriginal, "  Lançamento em setor errado  ", rt, HOJE);

    assertEquals(50, lote.getQuantidadeAtual());
    assertEquals(TipoMovimentacao.ESTORNO, estorno.getTipo());
    assertEquals(20, estorno.getQuantidade());
    assertSame(saidaOriginal, estorno.getMovimentacaoOrigem());
    assertEquals("Lançamento em setor errado", estorno.getMotivo());
    assertSame(rt, estorno.getRegistradoPor());
  }

  @Test
  void registrarEstornoDeEntradaDebitaDoLoteEBloqueiaSeSaldoJaConsumido() {
    Lote lote = loteComSaldo(30);
    Usuario auxiliar = usuarioComPerfil(Perfil.AUXILIAR);
    Usuario rt = usuarioComPerfil(Perfil.FARMACEUTICO_RT);

    MovimentacaoEstoque entradaAdicional =
        MovimentacaoEstoque.registrarEntradaAdicional(lote, 20, auxiliar);
    MovimentacaoEstoque.registrarSaida(lote, 40, SETOR_UTI, auxiliar, HOJE);
    assertEquals(10, lote.getQuantidadeAtual());

    assertThrows(
        SaldoInsuficienteException.class,
        () ->
            MovimentacaoEstoque.registrarEstorno(
                entradaAdicional, "Quantidade digitada errada", rt, HOJE));
    assertEquals(10, lote.getQuantidadeAtual());

    MovimentacaoEstoque.registrarEntradaAdicional(lote, 15, auxiliar);
    MovimentacaoEstoque estorno =
        MovimentacaoEstoque.registrarEstorno(
            entradaAdicional, "Quantidade digitada errada", rt, HOJE);

    assertEquals(5, lote.getQuantidadeAtual());
    assertEquals(20, estorno.getQuantidade());
  }

  @Test
  void registrarEstornoExigeFarmaceuticoRtEMotivoEImpedeEstornarOutroEstorno() {
    Lote lote = loteComSaldo(50);
    Usuario auxiliar = usuarioComPerfil(Perfil.AUXILIAR);
    Usuario farmaceutico = usuarioComPerfil(Perfil.FARMACEUTICO);
    Usuario rt = usuarioComPerfil(Perfil.FARMACEUTICO_RT);

    MovimentacaoEstoque saida =
        MovimentacaoEstoque.registrarSaida(lote, 10, "Clínica Médica", auxiliar, HOJE);

    assertThrows(
        RegraNegocioException.class,
        () -> MovimentacaoEstoque.registrarEstorno(saida, "Erro", auxiliar, HOJE));
    assertThrows(
        RegraNegocioException.class,
        () -> MovimentacaoEstoque.registrarEstorno(saida, "Erro", farmaceutico, HOJE));
    assertThrows(
        DadoInvalidoException.class,
        () -> MovimentacaoEstoque.registrarEstorno(null, "Erro", rt, HOJE));
    assertThrows(
        DadoInvalidoException.class,
        () -> MovimentacaoEstoque.registrarEstorno(saida, "   ", rt, HOJE));
    assertThrows(
        DadoInvalidoException.class,
        () -> MovimentacaoEstoque.registrarEstorno(saida, "Erro", rt, null));
    assertEquals(40, lote.getQuantidadeAtual());

    MovimentacaoEstoque estorno =
        MovimentacaoEstoque.registrarEstorno(saida, "Correção autorizada", rt, HOJE);
    assertThrows(
        RegraNegocioException.class,
        () -> MovimentacaoEstoque.registrarEstorno(estorno, "Estorno duplo", rt, HOJE));
  }

  @Test
  void bloqueiaUsuarioNuloInativoOuAdministradorEMantemConstrutorProtegidoJpa() {
    Lote lote = loteComSaldo(30);
    Usuario admin = usuarioComPerfil(Perfil.ADMINISTRADOR);
    Usuario inativo = usuarioComPerfil(Perfil.FARMACEUTICO);
    inativo.desativar();

    assertThrows(
        DadoInvalidoException.class,
        () -> MovimentacaoEstoque.registrarEntradaAdicional(lote, 10, null));
    assertThrows(
        RegraNegocioException.class,
        () -> MovimentacaoEstoque.registrarEntradaAdicional(lote, 10, admin));
    assertThrows(
        RegraNegocioException.class,
        () -> MovimentacaoEstoque.registrarSaida(lote, 10, SETOR_UTI, inativo, HOJE));
    assertEquals(30, lote.getQuantidadeAtual());

    MovimentacaoEstoque instanciaJpa = new MovimentacaoEstoque();
    assertNull(instanciaJpa.getId());
  }
}
