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

// Sobe a aplicação inteira para provar como os filtros chegam pela URL.
// O token vem do login do Auxiliar inicial (migração V2).
@SpringBootTest
@AutoConfigureMockMvc
class HistoricoControllerTest {

  private static final String URL_HISTORICO = "/api/movimentacoes";
  private static final String MENSAGEM_DE_FILTRO_INVALIDO =
      "Requisição inválida ou formato de dado incorreto.";

  @Autowired private MockMvc mockMvc;

  @Test
  void filtrosValidosDevolvemALista() throws Exception {
    mockMvc
        .perform(
            get(URL_HISTORICO)
                .param("tipo", "SAIDA")
                .param("inicio", "2026-11-01")
                .param("fim", "2026-11-30")
                .header(HttpHeaders.AUTHORIZATION, tokenDoAuxiliar()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray());
  }

  @Test
  void dataForaDoFormatoDevolve400() throws Exception {
    mockMvc
        .perform(
            get(URL_HISTORICO)
                .param("inicio", "29/11/2026")
                .header(HttpHeaders.AUTHORIZATION, tokenDoAuxiliar()))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.mensagem").value(MENSAGEM_DE_FILTRO_INVALIDO));
  }

  @Test
  void tipoQueNaoExisteDevolve400() throws Exception {
    mockMvc
        .perform(
            get(URL_HISTORICO)
                .param("tipo", "DEVOLUCAO")
                .header(HttpHeaders.AUTHORIZATION, tokenDoAuxiliar()))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.mensagem").value(MENSAGEM_DE_FILTRO_INVALIDO));
  }

  // Faz o login e devolve o valor pronto para o cabeçalho Authorization.
  private String tokenDoAuxiliar() throws Exception {
    String corpo = "{\"login\":\"charles.oliveira\",\"senha\":\"farmacia123\"}";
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
