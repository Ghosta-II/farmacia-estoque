package br.edu.farmacia.controller;

import br.edu.farmacia.dto.ErroResponse;
import br.edu.farmacia.dto.LoginRequest;
import br.edu.farmacia.dto.LoginResponse;
import br.edu.farmacia.dto.UsuarioLogadoResponse;
import br.edu.farmacia.service.LoginService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Autenticação", description = "Emissão de token JWT e consulta ao usuário autenticado.")
public class LoginController {

  private final LoginService loginService;

  public LoginController(LoginService loginService) {
    this.loginService = loginService;
  }

  // Login ou senha errados e usuário inativo dão a mesma resposta: 401, sem dizer o motivo.
  @PostMapping("/login")
  @SecurityRequirements
  @Operation(
      summary = "Autenticar usuário",
      description =
          "Valida login e senha e devolve um token JWT (Bearer) válido por 8 horas. "
              + "Rota pública; não exige token.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Autenticação realizada com sucesso"),
    @ApiResponse(
        responseCode = "400",
        description = "Requisição inválida ou JSON malformado",
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(
        responseCode = "401",
        description = "Login/senha inválidos ou conta desativada",
        content = @Content)
  })
  public ResponseEntity<LoginResponse> entrar(@RequestBody LoginRequest pedido) {
    Optional<String> token = loginService.entrar(pedido.login(), pedido.senha());
    if (token.isEmpty()) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    return ResponseEntity.ok(new LoginResponse(token.get()));
  }

  // Quem está logado, lido direto do token.
  @GetMapping("/eu")
  @Operation(
      summary = "Consultar usuário logado",
      description = "Retorna o login e o perfil extraídos do token JWT atual.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Dados do usuário autenticado"),
    @ApiResponse(
        responseCode = "401",
        description = "Token ausente, inválido ou expirado",
        content = @Content)
  })
  public UsuarioLogadoResponse eu(@AuthenticationPrincipal Jwt token) {
    return new UsuarioLogadoResponse(token.getSubject(), token.getClaimAsString("scope"));
  }
}
