package br.edu.farmacia.domain;

import br.edu.farmacia.domain.exception.DadoInvalidoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "movimentacao")
public class MovimentacaoEstoque {

  private static final String CAMPO_LOTE = "lote";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne private Lote lote;

  @Enumerated(EnumType.STRING)
  private TipoMovimentacao tipo;

  private int quantidade;
  private String setorDestino;

  @ManyToOne private MovimentacaoEstoque movimentacaoOrigem;

  private String motivo;

  @ManyToOne private Usuario registradoPor;

  @CreationTimestamp private LocalDateTime registradoEm;

  protected MovimentacaoEstoque() {}

  private MovimentacaoEstoque(
      Lote lote, TipoMovimentacao tipo, int quantidade, Usuario registradoPor) {
    this.lote = lote;
    this.tipo = tipo;
    this.quantidade = quantidade;
    this.registradoPor = registradoPor;
  }

  public static MovimentacaoEstoque registrarEntradaLoteNovo(Lote lote, Usuario registradoPor) {
    exigirPreenchido(lote, CAMPO_LOTE);
    validarUsuarioParaEstoque(registradoPor);
    if (!lote.isAtivo()) {
      throw new RegraNegocioException("Não é possível registrar entrada para um lote inativo.");
    }
    exigirPositivo(lote.getQuantidadeAtual(), "quantidade");
    return new MovimentacaoEstoque(
        lote, TipoMovimentacao.ENTRADA, lote.getQuantidadeAtual(), registradoPor);
  }

  public static MovimentacaoEstoque registrarEntradaAdicional(
      Lote lote, int quantidade, Usuario registradoPor) {
    exigirPreenchido(lote, CAMPO_LOTE);
    validarUsuarioParaEstoque(registradoPor);
    lote.creditar(quantidade);
    return new MovimentacaoEstoque(lote, TipoMovimentacao.ENTRADA, quantidade, registradoPor);
  }

  public static MovimentacaoEstoque registrarSaida(
      Lote lote,
      int quantidade,
      String setorDestino,
      Usuario registradoPor,
      LocalDate dataReferencia) {
    exigirPreenchido(lote, CAMPO_LOTE);
    String setorValidado = exigirTexto(setorDestino, "setor de destino");
    validarUsuarioParaEstoque(registradoPor);
    lote.debitar(quantidade, dataReferencia);

    MovimentacaoEstoque saida =
        new MovimentacaoEstoque(lote, TipoMovimentacao.SAIDA, quantidade, registradoPor);
    saida.setorDestino = setorValidado;
    return saida;
  }

  public static MovimentacaoEstoque registrarEstorno(
      MovimentacaoEstoque movimentacaoOrigem,
      String motivo,
      Usuario registradoPor,
      LocalDate dataReferencia) {
    exigirPreenchido(movimentacaoOrigem, "movimentação de origem");
    String motivoValidado = exigirTexto(motivo, "motivo");
    exigirPreenchido(dataReferencia, "data de referência");
    validarUsuarioParaEstorno(registradoPor);

    Lote lote = movimentacaoOrigem.getLote();
    int quantidade = movimentacaoOrigem.getQuantidade();
    movimentacaoOrigem.getTipo().reverterNoLote(lote, quantidade, dataReferencia);

    MovimentacaoEstoque estorno =
        new MovimentacaoEstoque(lote, TipoMovimentacao.ESTORNO, quantidade, registradoPor);
    estorno.movimentacaoOrigem = movimentacaoOrigem;
    estorno.motivo = motivoValidado;
    return estorno;
  }

  static void validarUsuarioParaEstoque(Usuario usuario) {
    exigirPreenchido(usuario, "usuário responsável");
    if (!usuario.podeEntrar()) {
      throw new RegraNegocioException("Usuário inativo não pode registrar movimentações.");
    }
    if (!usuario.getPerfil().podeAcessarEstoque()) {
      throw new RegraNegocioException(
          "O perfil " + usuario.getPerfil() + " não tem permissão para movimentar o estoque.");
    }
  }

  private static void validarUsuarioParaEstorno(Usuario usuario) {
    validarUsuarioParaEstoque(usuario);
    if (!usuario.getPerfil().podeRegistrarEstorno()) {
      throw new RegraNegocioException("Apenas o Farmacêutico RT pode registrar estornos.");
    }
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

  public Long getId() {
    return id;
  }

  public Lote getLote() {
    return lote;
  }

  public TipoMovimentacao getTipo() {
    return tipo;
  }

  public int getQuantidade() {
    return quantidade;
  }

  public String getSetorDestino() {
    return setorDestino;
  }

  public MovimentacaoEstoque getMovimentacaoOrigem() {
    return movimentacaoOrigem;
  }

  public String getMotivo() {
    return motivo;
  }

  public Usuario getRegistradoPor() {
    return registradoPor;
  }

  public LocalDateTime getRegistradoEm() {
    return registradoEm;
  }
}
