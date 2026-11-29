package br.edu.farmacia.controller;

import br.edu.farmacia.domain.exception.DadoInvalidoException;
import br.edu.farmacia.domain.exception.RecursoNaoEncontradoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.dto.ErroResponse;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class TratadorDeErros {

  @ExceptionHandler(DadoInvalidoException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErroResponse tratarDadoInvalido(DadoInvalidoException ex) {
    return ErroResponse.de(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErroResponse tratarValidacao(MethodArgumentNotValidException ex) {
    String mensagem =
        ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .distinct()
            .collect(Collectors.joining(" "));
    return ErroResponse.de(HttpStatus.BAD_REQUEST, mensagem);
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class
  })
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ErroResponse tratarRequisicaoMalformada(Exception ex) {
    return ErroResponse.de(
        HttpStatus.BAD_REQUEST, "Requisição inválida ou formato de dado incorreto.");
  }

  @ExceptionHandler(RecursoNaoEncontradoException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public ErroResponse tratarRecursoNaoEncontrado(RecursoNaoEncontradoException ex) {
    return ErroResponse.de(HttpStatus.NOT_FOUND, ex.getMessage());
  }

  @ExceptionHandler(RegraNegocioException.class)
  @ResponseStatus(HttpStatus.CONFLICT)
  public ErroResponse tratarRegraNegocio(RegraNegocioException ex) {
    return ErroResponse.de(HttpStatus.CONFLICT, ex.getMessage());
  }
}
