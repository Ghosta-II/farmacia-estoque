package br.edu.farmacia.service;

import br.edu.farmacia.domain.Usuario;
import br.edu.farmacia.repository.UsuarioRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

  private static final long HORAS_DE_VALIDADE = 8;

  private final UsuarioRepository usuarios;
  private final PasswordEncoder passwordEncoder;
  private final JwtEncoder jwtEncoder;

  public LoginService(
      UsuarioRepository usuarios, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
    this.usuarios = usuarios;
    this.passwordEncoder = passwordEncoder;
    this.jwtEncoder = jwtEncoder;
  }

  // Devolve o token quando o login vale; vazio em qualquer outro caso.
  public Optional<String> entrar(String login, String senha) {
    if (login == null || senha == null) {
      return Optional.empty();
    }
    Optional<Usuario> encontrado = usuarios.findByLogin(login.strip());
    if (encontrado.isEmpty()) {
      return Optional.empty();
    }
    Usuario usuario = encontrado.get();
    if (!usuario.podeEntrar()) {
      return Optional.empty();
    }
    if (!passwordEncoder.matches(senha, usuario.getSenhaHash())) {
      return Optional.empty();
    }
    return Optional.of(gerarToken(usuario));
  }

  // O token leva o login, o perfil e a hora em que deixa de valer.
  private String gerarToken(Usuario usuario) {
    Instant agora = Instant.now();
    JwtClaimsSet dados =
        JwtClaimsSet.builder()
            .subject(usuario.getLogin())
            .claim("scope", usuario.getPerfil().name())
            .issuedAt(agora)
            .expiresAt(agora.plus(HORAS_DE_VALIDADE, ChronoUnit.HOURS))
            .build();
    return jwtEncoder.encode(JwtEncoderParameters.from(dados)).getTokenValue();
  }
}
