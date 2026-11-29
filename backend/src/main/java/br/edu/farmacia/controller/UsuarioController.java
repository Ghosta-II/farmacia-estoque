package br.edu.farmacia.controller;

import br.edu.farmacia.dto.AlterarUsuarioRequest;
import br.edu.farmacia.dto.CriarUsuarioRequest;
import br.edu.farmacia.dto.TrocarSenhaRequest;
import br.edu.farmacia.dto.UsuarioResponse;
import br.edu.farmacia.service.UsuarioService;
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
public class UsuarioController {

  private final UsuarioService usuarioService;

  public UsuarioController(UsuarioService usuarioService) {
    this.usuarioService = usuarioService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UsuarioResponse cadastrar(@Valid @RequestBody CriarUsuarioRequest request) {
    return usuarioService.cadastrar(request);
  }

  @GetMapping
  public List<UsuarioResponse> listar() {
    return usuarioService.listar();
  }

  @GetMapping("/{id}")
  public UsuarioResponse buscarPorId(@PathVariable Long id) {
    return usuarioService.buscarPorId(id);
  }

  @PutMapping("/{id}")
  public UsuarioResponse alterar(
      @PathVariable Long id, @Valid @RequestBody AlterarUsuarioRequest request) {
    return usuarioService.alterar(id, request);
  }

  @PutMapping("/{id}/senha")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void trocarSenha(@PathVariable Long id, @Valid @RequestBody TrocarSenhaRequest request) {
    usuarioService.trocarSenha(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void desativar(@PathVariable Long id, Principal principal) {
    usuarioService.desativar(id, principal.getName());
  }

  @PostMapping("/{id}/reativacao")
  public UsuarioResponse reativar(@PathVariable Long id) {
    return usuarioService.reativar(id);
  }
}
