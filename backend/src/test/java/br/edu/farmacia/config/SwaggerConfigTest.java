package br.edu.farmacia.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

// Prova que a documentação da API descreve o token: é isso que faz o botão
// "Authorize" aparecer na página do Swagger.
@SpringBootTest
@AutoConfigureMockMvc
class SwaggerConfigTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void documentacaoDescreveOTokenDeAcesso() throws Exception {
    mockMvc
        .perform(get("/v3/api-docs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.components.securitySchemes.token.scheme").value("bearer"))
        .andExpect(jsonPath("$.security[0].token").isArray());
  }
}
