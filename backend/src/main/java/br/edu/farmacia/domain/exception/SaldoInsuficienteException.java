package br.edu.farmacia.domain.exception;

public class SaldoInsuficienteException extends RegraNegocioException {

  public SaldoInsuficienteException(String mensagem) {
    super(mensagem);
  }
}
