package br.edu.farmacia.domain;

import br.edu.farmacia.domain.exception.DadoInvalidoException;
import br.edu.farmacia.domain.exception.LoteVencidoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.domain.exception.SaldoInsuficienteException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Lote {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne private Produto produto;

  private String numeroLote;
  private String fabricante;
  private LocalDate dataValidade;
  private int quantidadeAtual;
  private LocalDateTime dataEntrada;
  private boolean ativo;

  protected Lote() {}

  public Lote(
      Long id,
      Produto produto,
      String numeroLote,
      String fabricante,
      LocalDate dataValidade,
      int quantidadeAtual,
      LocalDateTime dataEntrada,
      boolean ativo) {
    exigirPreenchido(produto, "produto");
    exigirPreenchido(dataValidade, "data de validade");
    exigirPreenchido(dataEntrada, "data de entrada");
    exigirNaoNegativo(quantidadeAtual, "quantidade atual");
    this.id = id;
    this.produto = produto;
    this.numeroLote = exigirTexto(numeroLote, "número do lote");
    this.fabricante = exigirTexto(fabricante, "fabricante");
    this.dataValidade = dataValidade;
    this.quantidadeAtual = quantidadeAtual;
    this.dataEntrada = dataEntrada;
    this.ativo = ativo;
  }

  public static Lote novo(
      Produto produto,
      String numeroLote,
      String fabricante,
      LocalDate dataValidade,
      int quantidadeAtual,
      LocalDateTime dataEntrada) {
    return new Lote(
        null, produto, numeroLote, fabricante, dataValidade, quantidadeAtual, dataEntrada, true);
  }

  public void alterarDados(String numeroLote, String fabricante, LocalDate dataValidade) {
    String numeroValidado = exigirTexto(numeroLote, "número do lote");
    String fabricanteValidado = exigirTexto(fabricante, "fabricante");
    exigirPreenchido(dataValidade, "data de validade");
    this.numeroLote = numeroValidado;
    this.fabricante = fabricanteValidado;
    this.dataValidade = dataValidade;
  }

  public boolean estaVencido(LocalDate dataReferencia) {
    exigirPreenchido(dataReferencia, "data de referência");
    return dataValidade.isBefore(dataReferencia);
  }

  public void debitar(int quantidade, LocalDate dataReferencia) {
    exigirPositivo(quantidade, "quantidade");
    if (!ativo) {
      throw new RegraNegocioException("Não é possível retirar itens de um lote inativo.");
    }
    if (estaVencido(dataReferencia)) {
      throw new LoteVencidoException(
          "Não é possível retirar itens do lote " + numeroLote + " porque ele está vencido.");
    }
    if (quantidade > quantidadeAtual) {
      throw new SaldoInsuficienteException(
          "Saldo insuficiente no lote "
              + numeroLote
              + ": disponível "
              + quantidadeAtual
              + ", solicitado "
              + quantidade
              + ".");
    }
    this.quantidadeAtual -= quantidade;
  }

  public void creditar(int quantidade) {
    exigirPositivo(quantidade, "quantidade");
    if (!ativo) {
      throw new RegraNegocioException("Não é possível adicionar itens a um lote inativo.");
    }
    this.quantidadeAtual += quantidade;
  }

  public void desativar() {
    this.ativo = false;
  }

  public void reativar() {
    this.ativo = true;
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

  private static void exigirNaoNegativo(int valor, String campo) {
    if (valor < 0) {
      throw new DadoInvalidoException("O campo " + campo + " não pode ser negativo.");
    }
  }

  private static void exigirPositivo(int valor, String campo) {
    if (valor <= 0) {
      throw new DadoInvalidoException("O campo " + campo + " deve ser maior que zero.");
    }
  }

  public Long getId() {
    return id;
  }

  public Produto getProduto() {
    return produto;
  }

  public String getNumeroLote() {
    return numeroLote;
  }

  public String getFabricante() {
    return fabricante;
  }

  public LocalDate getDataValidade() {
    return dataValidade;
  }

  public int getQuantidadeAtual() {
    return quantidadeAtual;
  }

  public LocalDateTime getDataEntrada() {
    return dataEntrada;
  }

  public boolean isAtivo() {
    return ativo;
  }
}
