package br.edu.farmacia.dto;

import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;

public record ErroResponse(int status, String erro, String mensagem, LocalDateTime momento) {

  public static ErroResponse de(HttpStatus status, String mensagem) {
    return new ErroResponse(
        status.value(), status.getReasonPhrase(), mensagem, LocalDateTime.now());
  }
}
