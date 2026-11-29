package br.edu.farmacia.service;

import br.edu.farmacia.domain.Usuario;
import br.edu.farmacia.domain.exception.RecursoNaoEncontradoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.dto.AlterarUsuarioRequest;
import br.edu.farmacia.dto.CriarUsuarioRequest;
import br.edu.farmacia.dto.TrocarSenhaRequest;
import br.edu.farmacia.dto.UsuarioResponse;
import br.edu.farmacia.repository.UsuarioRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {

  private final UsuarioRepository usuarios;
  private final PasswordEncoder passwordEncoder;

  public UsuarioService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
    this.usuarios = usuarios;
    this.passwordEncoder = passwordEncoder;
  }

  // A senha digitada vira hash aqui; o banco só recebe o hash.
  public UsuarioResponse cadastrar(CriarUsuarioRequest dados) {
    String senhaHash = passwordEncoder.encode(dados.senha());
    Usuario novo = Usuario.novo(dados.nomeCompleto(), dados.login(), senhaHash, dados.perfil());
    if (usuarios.existsByLogin(novo.getLogin())) {
      throw new RegraNegocioException("Já existe usuário com o login " + novo.getLogin() + ".");
    }
    return UsuarioResponse.de(usuarios.saveAndFlush(novo));
  }

  @Transactional(readOnly = true)
  public List<UsuarioResponse> listar() {
    return usuarios.findAllByOrderByNomeCompletoAsc().stream().map(UsuarioResponse::de).toList();
  }

  @Transactional(readOnly = true)
  public UsuarioResponse buscarPorId(Long id) {
    return UsuarioResponse.de(buscarUsuario(id));
  }

  public UsuarioResponse alterar(Long id, AlterarUsuarioRequest dados) {
    Usuario usuario = buscarUsuario(id);
    usuario.alterarDados(dados.nomeCompleto(), dados.perfil());
    return UsuarioResponse.de(usuarios.save(usuario));
  }

  public void trocarSenha(Long id, TrocarSenhaRequest dados) {
    Usuario usuario = buscarUsuario(id);
    usuario.alterarSenha(passwordEncoder.encode(dados.senha()));
    usuarios.save(usuario);
  }

  // Ninguém desativa a própria conta: evita que o sistema fique sem quem gerencie as contas.
  public void desativar(Long id, String loginDeQuemPediu) {
    Usuario usuario = buscarUsuario(id);
    if (usuario.getLogin().equals(loginDeQuemPediu)) {
      throw new RegraNegocioException("Não é possível desativar a própria conta.");
    }
    usuario.desativar();
    usuarios.save(usuario);
  }

  public UsuarioResponse reativar(Long id) {
    Usuario usuario = buscarUsuario(id);
    usuario.reativar();
    return UsuarioResponse.de(usuarios.save(usuario));
  }

  private Usuario buscarUsuario(Long id) {
    return usuarios
        .findById(id)
        .orElseThrow(
            () -> new RecursoNaoEncontradoException("Usuário não encontrado para o id " + id));
  }
}
