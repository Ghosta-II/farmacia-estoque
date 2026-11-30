package br.edu.farmacia.service;

import br.edu.farmacia.entity.Lote;
import br.edu.farmacia.entity.MovimentacaoEstoque;
import br.edu.farmacia.entity.Usuario;
import br.edu.farmacia.exception.DadoInvalidoException;
import br.edu.farmacia.exception.LoteVencidoException;
import br.edu.farmacia.exception.RegraNegocioException;
import br.edu.farmacia.exception.SaldoInsuficienteException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RegraFefo {

  private static final Comparator<Lote> ORDEM_FEFO =
      Comparator.comparing(Lote::getDataValidade).thenComparing(Lote::getDataEntrada);

  public List<MovimentacaoEstoque> executarSaida(
      List<Lote> lotesDoProduto,
      int quantidadeTotal,
      String setorDestino,
      Usuario registradoPor,
      LocalDate dataReferencia) {
    String setorValidado =
        validarParametros(
            lotesDoProduto, quantidadeTotal, setorDestino, registradoPor, dataReferencia);

    List<Lote> lotesElegiveis = selecionarLotesElegiveisOrdenados(lotesDoProduto, dataReferencia);
    garantirSaldoSuficiente(lotesDoProduto, lotesElegiveis, quantidadeTotal, dataReferencia);

    return consumirEmOrdemFefo(
        lotesElegiveis, quantidadeTotal, setorValidado, registradoPor, dataReferencia);
  }

  private static String validarParametros(
      List<Lote> lotesDoProduto,
      int quantidadeTotal,
      String setorDestino,
      Usuario registradoPor,
      LocalDate dataReferencia) {
    exigirPreenchido(lotesDoProduto, "lista de lotes");
    exigirPositivo(quantidadeTotal, "quantidade");
    String setorValidado = exigirTexto(setorDestino, "setor de destino");
    exigirPreenchido(dataReferencia, "data de referência");
    MovimentacaoEstoque.validarUsuarioParaEstoque(registradoPor);
    validarMesmoProduto(lotesDoProduto);
    return setorValidado;
  }

  private static void validarMesmoProduto(List<Lote> lotes) {
    if (lotes.isEmpty()) {
      return;
    }
    for (Lote lote : lotes) {
      exigirPreenchido(lote, "lote");
    }
    String codigoEsperado = lotes.getFirst().getProduto().getCodigoInterno();
    boolean possuiOutroProduto =
        lotes.stream()
            .anyMatch(lote -> !codigoEsperado.equals(lote.getProduto().getCodigoInterno()));
    if (possuiOutroProduto) {
      throw new RegraNegocioException(
          "Todos os lotes da saída FEFO devem pertencer ao mesmo produto.");
    }
  }

  private static List<Lote> selecionarLotesElegiveisOrdenados(
      List<Lote> lotes, LocalDate dataReferencia) {
    return lotes.stream()
        .filter(lote -> lote.isAtivo() && lote.getQuantidadeAtual() > 0)
        .filter(lote -> !lote.estaVencido(dataReferencia))
        .sorted(ORDEM_FEFO)
        .toList();
  }

  private static void garantirSaldoSuficiente(
      List<Lote> todosOsLotes,
      List<Lote> lotesElegiveis,
      int quantidadeTotal,
      LocalDate dataReferencia) {
    long saldoDisponivel = lotesElegiveis.stream().mapToLong(Lote::getQuantidadeAtual).sum();
    if (saldoDisponivel >= quantidadeTotal) {
      return;
    }
    if (lotesElegiveis.isEmpty() && existeEstoqueVencidoAtivo(todosOsLotes, dataReferencia)) {
      throw new LoteVencidoException(
          "Não há lotes válidos disponíveis para saída; os lotes em estoque estão vencidos.");
    }
    throw new SaldoInsuficienteException(
        "Saldo insuficiente para o produto: disponível "
            + saldoDisponivel
            + ", solicitado "
            + quantidadeTotal
            + ".");
  }

  private static boolean existeEstoqueVencidoAtivo(List<Lote> lotes, LocalDate dataReferencia) {
    return lotes.stream()
        .anyMatch(lote ->
            lote.isAtivo() && lote.getQuantidadeAtual() > 0 && lote.estaVencido(dataReferencia));
  }

  private static List<MovimentacaoEstoque> consumirEmOrdemFefo(
      List<Lote> lotesOrdenados,
      int quantidadeTotal,
      String setorValidado,
      Usuario registradoPor,
      LocalDate dataReferencia) {
    List<MovimentacaoEstoque> movimentacoes = new ArrayList<>();
    int restante = quantidadeTotal;
    for (int indice = 0; indice < lotesOrdenados.size() && restante > 0; indice++) {
      Lote lote = lotesOrdenados.get(indice);
      int quantidadeDoLote = Math.min(restante, lote.getQuantidadeAtual());
      movimentacoes.add(
          MovimentacaoEstoque.registrarSaida(
              lote, quantidadeDoLote, setorValidado, registradoPor, dataReferencia));
      restante -= quantidadeDoLote;
    }
    return List.copyOf(movimentacoes);
  }

  private static String exigirTexto(String valor, String campo) {
    if (valor == null || valor.isBlank()) {
      throw new DadoInvalidoException("O campo " + campo + " é obrigatório.");
    }
    return valor.strip();
  }

  private static void exigirPreenchido(Object valor, String campo) {
    if (valor == null) {
      throw new DadoInvalidoException("O campo " + campo + " é obrigatório.");
    }
  }

  private static void exigirPositivo(int valor, String campo) {
    if (valor <= 0) {
      throw new DadoInvalidoException("O campo " + campo + " deve ser maior que zero.");
    }
  }
}
