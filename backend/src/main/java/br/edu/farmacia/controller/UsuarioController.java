package br.edu.farmacia.controller;

import br.edu.farmacia.dto.AlterarUsuarioRequest;
import br.edu.farmacia.dto.CriarUsuarioRequest;
import br.edu.farmacia.dto.ErroResponse;
import br.edu.farmacia.dto.TrocarSenhaRequest;
import br.edu.farmacia.dto.UsuarioResponse;
import br.edu.farmacia.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Contas de usuário. Só o Farmacêutico RT e o Administrador chegam aqui
// (regra no SegurancaConfig).
@RestController
@RequestMapping("/api/usuarios")
@Tag(
    name = "Usuários",
    description = "Gestão de contas de acesso (somente FARMACEUTICO_RT e ADMINISTRADOR).")
public class UsuarioController {

  private static final String DADOS_INVALIDOS = "Dados inválidos";
  private static final String PARAMETRO_INVALIDO = "Parâmetro em formato inválido";
  private static final String NAO_AUTENTICADO = "Não autenticado";
  private static final String SEM_PERMISSAO = "Perfil sem permissão";
  private static final String USUARIO_NAO_ENCONTRADO = "Usuário não encontrado";
  private static final String ID_USUARIO = "ID do usuário";

  private final UsuarioService usuarioService;

  public UsuarioController(UsuarioService usuarioService) {
    this.usuarioService = usuarioService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(
      summary = "Criar usuário",
      description = "Cria uma nova conta com senha de 8 a 30 caracteres (armazenada com BCrypt).")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Usuário criado"),
    @ApiResponse(
        responseCode = "400",
        description = DADOS_INVALIDOS,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "Login já cadastrado",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public UsuarioResponse cadastrar(@Valid @RequestBody CriarUsuarioRequest request) {
    return usuarioService.cadastrar(request);
  }

  @GetMapping
  @Operation(summary = "Listar usuários", description = "Lista todas as contas em ordem de nome.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Lista de usuários"),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content)
  })
  public List<UsuarioResponse> listar() {
    return usuarioService.listar();
  }

  @GetMapping("/{id}")
  @Operation(summary = "Buscar usuário por ID")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
    @ApiResponse(
        responseCode = "400",
        description = PARAMETRO_INVALIDO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = USUARIO_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public UsuarioResponse buscarPorId(@Parameter(description = ID_USUARIO) @PathVariable Long id) {
    return usuarioService.buscarPorId(id);
  }

  @PutMapping("/{id}")
  @Operation(
      summary = "Alterar nome e perfil",
      description = "Atualiza nome completo e perfil do usuário (o login é imutável).")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Usuário atualizado"),
    @ApiResponse(
        responseCode = "400",
        description = DADOS_INVALIDOS,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = USUARIO_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public UsuarioResponse alterar(
      @Parameter(description = ID_USUARIO) @PathVariable Long id,
      @Valid @RequestBody AlterarUsuarioRequest request) {
    return usuarioService.alterar(id, request);
  }

  @PutMapping("/{id}/senha")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Trocar senha do usuário")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Senha alterada", content = @Content),
    @ApiResponse(
        responseCode = "400",
        description = "Senha fora do tamanho permitido (8 a 30 caracteres) ou requisição inválida",
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = USUARIO_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public void trocarSenha(
      @Parameter(description = ID_USUARIO) @PathVariable Long id,
      @Valid @RequestBody TrocarSenhaRequest request) {
    usuarioService.trocarSenha(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(
      summary = "Desativar conta",
      description = "Desativa logicamente a conta. Não é permitido desativar a própria conta.")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Conta desativada", content = @Content),
    @ApiResponse(
        responseCode = "400",
        description = PARAMETRO_INVALIDO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = USUARIO_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(
        responseCode = "409",
        description = "Tentativa de desativar a própria conta",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public void desativar(
      @Parameter(description = ID_USUARIO) @PathVariable Long id, Principal principal) {
    usuarioService.desativar(id, principal.getName());
  }

  @PostMapping("/{id}/reativacao")
  @Operation(summary = "Reativar conta")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Conta reativada"),
    @ApiResponse(
        responseCode = "400",
        description = PARAMETRO_INVALIDO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = USUARIO_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public UsuarioResponse reativar(@Parameter(description = ID_USUARIO) @PathVariable Long id) {
    return usuarioService.reativar(id);
  }
}
