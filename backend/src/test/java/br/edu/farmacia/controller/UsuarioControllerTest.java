package br.edu.farmacia.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// Sobe a aplicação inteira: a segurança, a validação e o tratador de erros são os de verdade.
// Os tokens vêm do login dos usuários iniciais (migração V2).
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UsuarioControllerTest {

  private static final String URL_USUARIOS = "/api/usuarios";
  private static final String SENHA_INICIAL = "farmacia123";
  private static final String SENHA_NOVA = "senha-do-teste";
  private static final String ADMINISTRADOR = "vitor.belfort";
  private static final String FARMACEUTICO = "amanda.nunes";

  @Autowired private MockMvc mockMvc;

  @Test
  void administradorCadastraContaEARespostaNaoMostraASenha() throws Exception {
    mockMvc
        .perform(
            post(URL_USUARIOS)
                .header(HttpHeaders.AUTHORIZATION, tokenDe(ADMINISTRADOR, SENHA_INICIAL))
                .contentType(MediaType.APPLICATION_JSON)
                .content(conta("Demian Maia", "teste.demian", SENHA_NOVA)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").isNumber())
        .andExpect(jsonPath("$.login").value("teste.demian"))
        .andExpect(jsonPath("$.perfil").value("AUXILIAR"))
        .andExpect(jsonPath("$.ativo").value(true))
        .andExpect(jsonPath("$.senha").doesNotExist())
        .andExpect(jsonPath("$.senhaHash").doesNotExist());
  }

  @Test
  void contaCriadaPelaApiConsegueEntrar() throws Exception {
    mockMvc
        .perform(
            post(URL_USUARIOS)
                .header(HttpHeaders.AUTHORIZATION, tokenDe(ADMINISTRADOR, SENHA_INICIAL))
                .contentType(MediaType.APPLICATION_JSON)
                .content(conta("Cris Cyborg", "teste.cyborg", SENHA_NOVA)))
        .andExpect(status().isCreated());

    mockMvc
        .perform(
            get("/api/eu").header(HttpHeaders.AUTHORIZATION, tokenDe("teste.cyborg", SENHA_NOVA)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.login").value("teste.cyborg"));
  }

  @Test
  void loginRepetidoDevolve409() throws Exception {
    mockMvc
        .perform(
            post(URL_USUARIOS)
                .header(HttpHeaders.AUTHORIZATION, tokenDe(ADMINISTRADOR, SENHA_INICIAL))
                .contentType(MediaType.APPLICATION_JSON)
                .content(conta("Outro Anderson", "anderson.silva", SENHA_NOVA)))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.mensagem").value("Já existe usuário com o login anderson.silva."));
  }

  @Test
  void senhaCurtaDevolve400() throws Exception {
    mockMvc
        .perform(
            post(URL_USUARIOS)
                .header(HttpHeaders.AUTHORIZATION, tokenDe(ADMINISTRADOR, SENHA_INICIAL))
                .contentType(MediaType.APPLICATION_JSON)
                .content(conta("Rafael dos Anjos", "teste.rda", "123")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.mensagem").value("O campo senha deve ter de 8 a 30 caracteres."));
  }

  @Test
  void contaInexistenteDevolve404() throws Exception {
    mockMvc
        .perform(
            get(URL_USUARIOS + "/999999")
                .header(HttpHeaders.AUTHORIZATION, tokenDe(ADMINISTRADOR, SENHA_INICIAL)))
        .andExpect(status().isNotFound());
  }

  @Test
  void farmaceuticoNaoCadastraConta() throws Exception {
    mockMvc
        .perform(
            post(URL_USUARIOS)
                .header(HttpHeaders.AUTHORIZATION, tokenDe(FARMACEUTICO, SENHA_INICIAL))
                .contentType(MediaType.APPLICATION_JSON)
                .content(conta("Paulo Borrachinha", "teste.borrachinha", SENHA_NOVA)))
        .andExpect(status().isForbidden());
  }

  private static String conta(String nomeCompleto, String login, String senha) {
    return "{\"nomeCompleto\":\"%s\",\"login\":\"%s\",\"senha\":\"%s\",\"perfil\":\"AUXILIAR\"}"
        .formatted(nomeCompleto, login, senha);
  }

  // Faz o login e devolve o valor pronto para o cabeçalho Authorization.
  private String tokenDe(String login, String senha) throws Exception {
    String corpo = "{\"login\":\"%s\",\"senha\":\"%s\"}".formatted(login, senha);
    String resposta =
        mockMvc
            .perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content(corpo))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    return "Bearer " + JsonPath.read(resposta, "$.token");
  }
}
