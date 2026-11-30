package br.edu.farmacia.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.farmacia.entity.Perfil;
import br.edu.farmacia.entity.Usuario;
import br.edu.farmacia.repository.UsuarioRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoginControllerTest {

  private static final String SENHA_INICIAL = "farmacia123";
  private static final String AUXILIAR = "charles.oliveira";

  @Autowired private MockMvc mockMvc;
  @Autowired private UsuarioRepository usuarios;
  @Autowired private PasswordEncoder passwordEncoder;

  @Test
  void loginComSenhaCertaDevolveToken() throws Exception {
    mockMvc
        .perform(pedidoDeLogin(AUXILIAR, SENHA_INICIAL))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").isNotEmpty());
  }

  @Test
  void loginComSenhaErradaDevolve401() throws Exception {
    mockMvc.perform(pedidoDeLogin(AUXILIAR, "senha-errada")).andExpect(status().isUnauthorized());
  }

  @Test
  void usuarioInativoNaoEntraMesmoComASenhaCerta() throws Exception {
    String senha = "senha-do-teste";
    Usuario inativo =
        Usuario.novo(
            "Wanderlei Silva", "teste.wanderlei", passwordEncoder.encode(senha), Perfil.AUXILIAR);
    inativo.desativar();
    usuarios.save(inativo);

    mockMvc.perform(pedidoDeLogin("teste.wanderlei", senha)).andExpect(status().isUnauthorized());
  }

  @Test
  void pedidoSemTokenDevolve401() throws Exception {
    mockMvc.perform(get("/api/eu")).andExpect(status().isUnauthorized());
  }

  @Test
  void pedidoComTokenFalsoDevolve401() throws Exception {
    mockMvc
        .perform(get("/api/eu").header(HttpHeaders.AUTHORIZATION, "Bearer token-falso"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void pedidoComTokenDevolveLoginEPerfil() throws Exception {
    mockMvc
        .perform(get("/api/eu").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDe(AUXILIAR)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.login").value(AUXILIAR))
        .andExpect(jsonPath("$.perfil").value("AUXILIAR"));
  }

  @Test
  void auxiliarNaoAcessaOCadastroDeUsuarios() throws Exception {
    mockMvc
        .perform(
            get("/api/usuarios").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDe(AUXILIAR)))
        .andExpect(status().isForbidden());
  }

  private RequestBuilder pedidoDeLogin(String login, String senha) {
    String corpo = "{\"login\":\"%s\",\"senha\":\"%s\"}".formatted(login, senha);
    return post("/api/login").contentType(MediaType.APPLICATION_JSON).content(corpo);
  }

  private String tokenDe(String login) throws Exception {
    String resposta =
        mockMvc
            .perform(pedidoDeLogin(login, SENHA_INICIAL))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    return JsonPath.read(resposta, "$.token");
  }
}
