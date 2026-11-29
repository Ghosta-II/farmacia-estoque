package br.edu.farmacia.config;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// Prova as regras do SegurancaConfig com os quatro usuários iniciais (migração V2).
// Os pedidos de cadastro e de estorno vão sem corpo: por isso os testes de quem
// "passa pela regra" só conferem que a resposta não é 403 (proibido).
@SpringBootTest
@AutoConfigureMockMvc
class RegrasDeAcessoTest {

  private static final String SENHA_INICIAL = "farmacia123";
  private static final String AUXILIAR = "charles.oliveira";
  private static final String FARMACEUTICO = "amanda.nunes";
  private static final String FARMACEUTICO_RT = "anderson.silva";
  private static final String ADMINISTRADOR = "vitor.belfort";
  private static final int SEM_LOGIN = 401;
  private static final int PROIBIDO = 403;

  @Autowired private MockMvc mockMvc;

  @Test
  void saudeDaAplicacaoAbreSemToken() throws Exception {
    mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
  }

  @Test
  void metricasDoPrometheusAbremSemToken() throws Exception {
    mockMvc.perform(get("/actuator/prometheus")).andExpect(status().isOk());
  }

  @Test
  void documentacaoDaApiNaoPedeToken() throws Exception {
    mockMvc.perform(get("/v3/api-docs")).andExpect(status().is(not(SEM_LOGIN)));
  }

  @Test
  void telaDeLoginAbreSemToken() throws Exception {
    mockMvc.perform(get("/index.html")).andExpect(status().isOk());
  }

  @Test
  void raizLevaParaATelaDeLogin() throws Exception {
    mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("index.html"));
  }

  @Test
  void arquivosDasTelasAbremSemToken() throws Exception {
    mockMvc.perform(get("/js/app.js")).andExpect(status().isOk());
    mockMvc.perform(get("/css/bootstrap.min.css")).andExpect(status().isOk());
  }

  @Test
  void administradorNaoConsultaProduto() throws Exception {
    mockMvc
        .perform(comToken(get("/api/produtos"), ADMINISTRADOR))
        .andExpect(status().isForbidden());
  }

  @Test
  void auxiliarPassaPelaRegraDeConsulta() throws Exception {
    mockMvc.perform(comToken(get("/api/lotes"), AUXILIAR)).andExpect(status().is(not(PROIBIDO)));
  }

  @Test
  void auxiliarNaoCadastraProduto() throws Exception {
    mockMvc.perform(comToken(post("/api/produtos"), AUXILIAR)).andExpect(status().isForbidden());
  }

  @Test
  void auxiliarNaoCadastraLote() throws Exception {
    mockMvc.perform(comToken(post("/api/lotes"), AUXILIAR)).andExpect(status().isForbidden());
  }

  @Test
  void farmaceuticoPassaPelaRegraDeCadastro() throws Exception {
    mockMvc
        .perform(comToken(post("/api/produtos"), FARMACEUTICO))
        .andExpect(status().is(not(PROIBIDO)));
  }

  @Test
  void farmaceuticoNaoRegistraEstorno() throws Exception {
    mockMvc
        .perform(comToken(post("/api/movimentacoes/1/estornos"), FARMACEUTICO))
        .andExpect(status().isForbidden());
  }

  @Test
  void farmaceuticoRtPassaPelaRegraDoEstorno() throws Exception {
    mockMvc
        .perform(comToken(post("/api/movimentacoes/1/estornos"), FARMACEUTICO_RT))
        .andExpect(status().is(not(PROIBIDO)));
  }

  @Test
  void administradorNaoRegistraEntrada() throws Exception {
    mockMvc
        .perform(comToken(post("/api/movimentacoes/entradas"), ADMINISTRADOR))
        .andExpect(status().isForbidden());
  }

  @Test
  void administradorNaoConsultaHistorico() throws Exception {
    mockMvc
        .perform(comToken(get("/api/movimentacoes"), ADMINISTRADOR))
        .andExpect(status().isForbidden());
  }

  @Test
  void auxiliarConsultaHistorico() throws Exception {
    mockMvc.perform(comToken(get("/api/movimentacoes"), AUXILIAR)).andExpect(status().isOk());
  }

  @Test
  void administradorNaoConsultaAlertas() throws Exception {
    mockMvc.perform(comToken(get("/api/alertas"), ADMINISTRADOR)).andExpect(status().isForbidden());
  }

  @Test
  void auxiliarConsultaAlertas() throws Exception {
    mockMvc.perform(comToken(get("/api/alertas"), AUXILIAR)).andExpect(status().isOk());
  }

  private RequestBuilder comToken(MockHttpServletRequestBuilder pedido, String login)
      throws Exception {
    return pedido.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenDe(login));
  }

  private String tokenDe(String login) throws Exception {
    String corpo = "{\"login\":\"%s\",\"senha\":\"%s\"}".formatted(login, SENHA_INICIAL);
    String resposta =
        mockMvc
            .perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content(corpo))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    return JsonPath.read(resposta, "$.token");
  }
}
