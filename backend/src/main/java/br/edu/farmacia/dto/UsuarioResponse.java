package br.edu.farmacia.dto;

import br.edu.farmacia.domain.Perfil;
import br.edu.farmacia.domain.Usuario;
import java.time.LocalDateTime;

// O que a API mostra de uma conta. A senha e o hash dela nunca saem daqui.
public record UsuarioResponse(
    Long id,
    String nomeCompleto,
    String login,
    Perfil perfil,
    boolean ativo,
    LocalDateTime criadoEm) {

  public static UsuarioResponse de(Usuario usuario) {
    return new UsuarioResponse(
        usuario.getId(),
        usuario.getNomeCompleto(),
        usuario.getLogin(),
        usuario.getPerfil(),
        usuario.isAtivo(),
        usuario.getCriadoEm());
  }
}
