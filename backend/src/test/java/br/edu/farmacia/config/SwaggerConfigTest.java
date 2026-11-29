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

  private static final String URL_API_DOCS = "/v3/api-docs";
  private static final String SCHEMA_ERRO = "#/components/schemas/ErroResponse";

  @Autowired private MockMvc mockMvc;

  @Test
  void documentacaoDescreveOTokenDeAcesso() throws Exception {
    mockMvc
        .perform(get(URL_API_DOCS))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.components.securitySchemes.token.scheme").value("bearer"))
        .andExpect(jsonPath("$.security[0].token").isArray());
  }

  @Test
  void documentacaoRefleteSegurancaDoLoginTagsERespostasReaisDaApi() throws Exception {
    mockMvc
        .perform(get(URL_API_DOCS))
        .andExpect(status().isOk())
        // Login é público (security vazio) e 401 não carrega corpo JSON nem 404/409 fantasmas.
        .andExpect(jsonPath("$.paths['/api/login'].post.security").isEmpty())
        .andExpect(
            jsonPath("$.paths['/api/login'].post.responses['200'].content['application/json']")
                .exists())
        .andExpect(
            jsonPath(
                    "$.paths['/api/login'].post.responses['400'].content['application/json'].schema.$ref")
                .value(SCHEMA_ERRO))
        .andExpect(jsonPath("$.paths['/api/login'].post.responses['401'].content").doesNotExist())
        .andExpect(jsonPath("$.paths['/api/login'].post.responses['404']").doesNotExist())
        .andExpect(jsonPath("$.paths['/api/login'].post.responses['409']").doesNotExist())
        // Rotas de leitura sem parâmetros não recebem 400/404/409 fantasmas; 401/403 têm corpo
        // vazio.
        .andExpect(jsonPath("$.paths['/api/alertas'].get.responses['400']").doesNotExist())
        .andExpect(jsonPath("$.paths['/api/alertas'].get.responses['404']").doesNotExist())
        .andExpect(jsonPath("$.paths['/api/alertas'].get.responses['409']").doesNotExist())
        .andExpect(jsonPath("$.paths['/api/alertas'].get.responses['401'].content").doesNotExist())
        .andExpect(jsonPath("$.paths['/api/alertas'].get.responses['403'].content").doesNotExist())
        // Histórico e Movimentações compartilham o mesmo grupo "Movimentações".
        .andExpect(jsonPath("$.paths['/api/movimentacoes'].get.tags[0]").value("Movimentações"))
        .andExpect(
            jsonPath("$.paths['/api/movimentacoes/saidas'].post.tags[0]").value("Movimentações"))
        // Erros de negócio expõem ErroResponse em application/json.
        .andExpect(
            jsonPath(
                    "$.paths['/api/produtos'].post.responses['409'].content['application/json'].schema.$ref")
                .value(SCHEMA_ERRO));
  }
}
