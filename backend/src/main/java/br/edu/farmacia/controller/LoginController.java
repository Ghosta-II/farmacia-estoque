package br.edu.farmacia.controller;

import br.edu.farmacia.dto.LoginRequest;
import br.edu.farmacia.dto.LoginResponse;
import br.edu.farmacia.dto.UsuarioLogadoResponse;
import br.edu.farmacia.service.LoginService;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LoginController {

  private final LoginService loginService;

  public LoginController(LoginService loginService) {
    this.loginService = loginService;
  }

  // Login ou senha errados e usuário inativo dão a mesma resposta: 401, sem dizer o motivo.
  @PostMapping("/login")
  public ResponseEntity<LoginResponse> entrar(@RequestBody LoginRequest pedido) {
    Optional<String> token = loginService.entrar(pedido.login(), pedido.senha());
    if (token.isEmpty()) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    return ResponseEntity.ok(new LoginResponse(token.get()));
  }

  // Quem está logado, lido direto do token.
  @GetMapping("/eu")
  public UsuarioLogadoResponse eu(@AuthenticationPrincipal Jwt token) {
    return new UsuarioLogadoResponse(token.getSubject(), token.getClaimAsString("scope"));
  }
}
