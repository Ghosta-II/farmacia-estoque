package br.edu.farmacia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.farmacia.domain.Perfil;
import br.edu.farmacia.domain.Usuario;
import br.edu.farmacia.domain.exception.RecursoNaoEncontradoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.dto.AlterarUsuarioRequest;
import br.edu.farmacia.dto.CriarUsuarioRequest;
import br.edu.farmacia.dto.TrocarSenhaRequest;
import br.edu.farmacia.dto.UsuarioResponse;
import br.edu.farmacia.repository.UsuarioRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

// Cada teste grava no banco de verdade e é desfeito no fim (@Transactional).
@SpringBootTest
@Transactional
class UsuarioServiceTest {

  private static final String SENHA = "senha-do-teste";
  private static final String SENHA_NOVA = "outra-senha-123";
  private static final Long ID_INEXISTENTE = 999_999L;

  @Autowired private UsuarioService service;
  @Autowired private UsuarioRepository usuarios;
  @Autowired private PasswordEncoder passwordEncoder;

  @Test
  void cadastrarGravaContaAtivaComASenhaEmHash() {
    UsuarioResponse criado = service.cadastrar(pedido("Rodrigo Minotauro", "teste.minotauro"));

    Usuario noBanco = usuarios.findById(criado.id()).orElseThrow();
    assertTrue(noBanco.podeEntrar());
    assertEquals("teste.minotauro", noBanco.getLogin());
    assertEquals(Perfil.AUXILIAR, noBanco.getPerfil());
    assertNotEquals(SENHA, noBanco.getSenhaHash());
    assertTrue(passwordEncoder.matches(SENHA, noBanco.getSenhaHash()));
  }

  @Test
  void cadastrarRecusaLoginRepetido() {
    service.cadastrar(pedido("Mauricio Shogun", "teste.shogun"));

    assertThrows(
        RegraNegocioException.class,
        () -> service.cadastrar(pedido("Outro Nome", "  teste.shogun  ")));
  }

  @Test
  void listarDevolveAsContasEmOrdemDeNome() {
    UsuarioResponse thiago = service.cadastrar(pedido("Thiago Marreta", "teste.marreta"));
    UsuarioResponse alex = service.cadastrar(pedido("Alex Poatan", "teste.poatan"));

    List<Long> ids = service.listar().stream().map(UsuarioResponse::id).toList();

    assertTrue(ids.contains(alex.id()));
    assertTrue(ids.indexOf(alex.id()) < ids.indexOf(thiago.id()));
  }

  @Test
  void buscarContaInexistenteLancaNaoEncontrado() {
    assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(ID_INEXISTENTE));
  }

  @Test
  void alterarMudaNomeEPerfilEMantemOLogin() {
    UsuarioResponse criado = service.cadastrar(pedido("Jose Aldo", "teste.aldo"));

    UsuarioResponse alterado =
        service.alterar(
            criado.id(), new AlterarUsuarioRequest("Jose Aldo Junior", Perfil.FARMACEUTICO));

    assertEquals("Jose Aldo Junior", alterado.nomeCompleto());
    assertEquals(Perfil.FARMACEUTICO, alterado.perfil());
    assertEquals("teste.aldo", alterado.login());
  }

  @Test
  void trocarSenhaPassaAValerANovaENaoAAntiga() {
    UsuarioResponse criado = service.cadastrar(pedido("Lyoto Machida", "teste.lyoto"));

    service.trocarSenha(criado.id(), new TrocarSenhaRequest(SENHA_NOVA));

    String hash = usuarios.findById(criado.id()).orElseThrow().getSenhaHash();
    assertTrue(passwordEncoder.matches(SENHA_NOVA, hash));
    assertFalse(passwordEncoder.matches(SENHA, hash));
  }

  @Test
  void desativarImpedeAEntrada() {
    UsuarioResponse criado = service.cadastrar(pedido("Junior Cigano", "teste.cigano"));

    service.desativar(criado.id(), "vitor.belfort");

    assertFalse(usuarios.findById(criado.id()).orElseThrow().podeEntrar());
  }

  @Test
  void ninguemDesativaAPropriaConta() {
    UsuarioResponse criado = service.cadastrar(pedido("Fabricio Werdum", "teste.werdum"));

    assertThrows(RegraNegocioException.class, () -> service.desativar(criado.id(), "teste.werdum"));
    assertTrue(usuarios.findById(criado.id()).orElseThrow().podeEntrar());
  }

  @Test
  void reativarLiberaAEntradaDeNovo() {
    UsuarioResponse criado = service.cadastrar(pedido("Glover Teixeira", "teste.glover"));
    service.desativar(criado.id(), "vitor.belfort");

    UsuarioResponse reativado = service.reativar(criado.id());

    assertTrue(reativado.ativo());
  }

  private static CriarUsuarioRequest pedido(String nomeCompleto, String login) {
    return new CriarUsuarioRequest(nomeCompleto, login, SENHA, Perfil.AUXILIAR);
  }
}
