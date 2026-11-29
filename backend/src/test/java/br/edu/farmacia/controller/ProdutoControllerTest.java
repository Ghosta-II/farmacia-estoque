package br.edu.farmacia.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.farmacia.domain.Categoria;
import br.edu.farmacia.domain.exception.DadoInvalidoException;
import br.edu.farmacia.domain.exception.RecursoNaoEncontradoException;
import br.edu.farmacia.domain.exception.RegraNegocioException;
import br.edu.farmacia.dto.ProdutoRequest;
import br.edu.farmacia.dto.ProdutoResponse;
import br.edu.farmacia.service.ProdutoService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProdutoController.class)
@WithMockUser(username = "farm.produtos")
class ProdutoControllerTest {

  private static final String URL_PRODUTOS = "/api/produtos";
  private static final String URL_PRODUTO_1 = "/api/produtos/1";
  private static final String CODIGO_MED = "MED-001";
  private static final String NOME_DIPIRONA = "Dipirona";
  private static final String FORMA_COMPRIMIDO = "Comprimido";
  private static final String CONCENTRACAO_500 = "500 mg";
  private static final String UNIDADE_CAIXA = "Caixa";
  private static final LocalDateTime DATA_FIXA = LocalDateTime.of(2026, 11, 28, 22, 0);

  @Autowired private MockMvc mockMvc;

  @MockitoBean private ProdutoService produtoService;

  @Test
  void cadastrarRetorna201ComProdutoCriado() throws Exception {
    ProdutoRequest esperado =
        new ProdutoRequest(
            CODIGO_MED,
            NOME_DIPIRONA,
            Categoria.MEDICAMENTO,
            FORMA_COMPRIMIDO,
            CONCENTRACAO_500,
            UNIDADE_CAIXA,
            10);
    ProdutoResponse resposta = respostaPadrao();
    when(produtoService.cadastrar(esperado)).thenReturn(resposta);

    String json =
        """
        {
          "codigoInterno": "MED-001",
          "nome": "Dipirona",
          "categoria": "MEDICAMENTO",
          "formaApresentacao": "Comprimido",
          "concentracao": "500 mg",
          "unidadeMedida": "Caixa",
          "estoqueMinimo": 10
        }
        """;

    mockMvc
        .perform(
            post(URL_PRODUTOS).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.codigoInterno").value(CODIGO_MED))
        .andExpect(jsonPath("$.nome").value(NOME_DIPIRONA))
        .andExpect(jsonPath("$.ativo").value(true));

    verify(produtoService).cadastrar(esperado);
  }

  @Test
  void listarEBuscarPorIdRetornam200() throws Exception {
    ProdutoResponse resposta = respostaPadrao();
    when(produtoService.listar(true)).thenReturn(List.of(resposta));
    when(produtoService.buscarPorId(1L)).thenReturn(resposta);

    mockMvc
        .perform(get(URL_PRODUTOS).param("ativo", "true"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].codigoInterno").value(CODIGO_MED));

    mockMvc
        .perform(get(URL_PRODUTO_1))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.nome").value(NOME_DIPIRONA));
  }

  @Test
  void alterarRetorna200EDesativarRetorna204() throws Exception {
    ProdutoRequest esperado =
        new ProdutoRequest(
            CODIGO_MED,
            "Dipirona Sódica",
            Categoria.MEDICAMENTO,
            FORMA_COMPRIMIDO,
            CONCENTRACAO_500,
            UNIDADE_CAIXA,
            20);
    ProdutoResponse resposta =
        new ProdutoResponse(
            1L,
            CODIGO_MED,
            "Dipirona Sódica",
            Categoria.MEDICAMENTO,
            FORMA_COMPRIMIDO,
            CONCENTRACAO_500,
            UNIDADE_CAIXA,
            20,
            true,
            DATA_FIXA,
            DATA_FIXA);
    when(produtoService.alterar(1L, esperado)).thenReturn(resposta);

    String json =
        """
        {
          "codigoInterno": "MED-001",
          "nome": "Dipirona Sódica",
          "categoria": "MEDICAMENTO",
          "formaApresentacao": "Comprimido",
          "concentracao": "500 mg",
          "unidadeMedida": "Caixa",
          "estoqueMinimo": 20
        }
        """;

    mockMvc
        .perform(
            put(URL_PRODUTO_1).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nome").value("Dipirona Sódica"))
        .andExpect(jsonPath("$.estoqueMinimo").value(20));

    mockMvc.perform(delete(URL_PRODUTO_1).with(csrf())).andExpect(status().isNoContent());

    verify(produtoService).alterar(1L, esperado);
    verify(produtoService).desativar(1L);
  }

  @Test
  void tratadorGlobalDevolve400ParaValidacaoEMalformado404ParaInexistenteE409ParaRegra()
      throws Exception {
    String jsonInvalido =
        """
        {
          "codigoInterno": "",
          "nome": "Dipirona",
          "categoria": "MEDICAMENTO",
          "formaApresentacao": "Comprimido",
          "unidadeMedida": "Caixa",
          "estoqueMinimo": -1
        }
        """;

    mockMvc
        .perform(
            post(URL_PRODUTOS)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonInvalido))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.mensagem").isNotEmpty());

    mockMvc
        .perform(
            post(URL_PRODUTOS)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"categoria\":\"INEXISTENTE\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));

    verifyNoInteractions(produtoService);

    when(produtoService.buscarPorId(99L))
        .thenThrow(new RecursoNaoEncontradoException("Produto não encontrado para o id 99"));
    mockMvc
        .perform(get("/api/produtos/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.mensagem").value("Produto não encontrado para o id 99"));

    ProdutoRequest duplicado =
        new ProdutoRequest(
            CODIGO_MED,
            NOME_DIPIRONA,
            Categoria.MEDICAMENTO,
            FORMA_COMPRIMIDO,
            CONCENTRACAO_500,
            UNIDADE_CAIXA,
            10);
    when(produtoService.cadastrar(duplicado))
        .thenThrow(new RegraNegocioException("Já existe produto cadastrado."));

    String jsonValido =
        """
        {
          "codigoInterno": "MED-001",
          "nome": "Dipirona",
          "categoria": "MEDICAMENTO",
          "formaApresentacao": "Comprimido",
          "concentracao": "500 mg",
          "unidadeMedida": "Caixa",
          "estoqueMinimo": 10
        }
        """;

    mockMvc
        .perform(
            post(URL_PRODUTOS)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonValido))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.mensagem").value("Já existe produto cadastrado."));

    when(produtoService.buscarPorId(2L)).thenThrow(new DadoInvalidoException("Dado inválido."));
    mockMvc
        .perform(get("/api/produtos/2"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.mensagem").value("Dado inválido."));
  }

  private static ProdutoResponse respostaPadrao() {
    return new ProdutoResponse(
        1L,
        CODIGO_MED,
        NOME_DIPIRONA,
        Categoria.MEDICAMENTO,
        FORMA_COMPRIMIDO,
        CONCENTRACAO_500,
        UNIDADE_CAIXA,
        10,
        true,
        DATA_FIXA,
        DATA_FIXA);
  }
}
