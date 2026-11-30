package br.edu.farmacia.exception;

public class SaldoInsuficienteException extends RegraNegocioException {

  public SaldoInsuficienteException(String mensagem) {
    super(mensagem);
  }
}
