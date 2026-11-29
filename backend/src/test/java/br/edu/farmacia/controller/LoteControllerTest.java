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

import br.edu.farmacia.dto.AlterarLoteRequest;
import br.edu.farmacia.dto.CriarLoteRequest;
import br.edu.farmacia.dto.LoteResponse;
import br.edu.farmacia.service.LoteService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LoteController.class)
@WithMockUser(username = LoteControllerTest.LOGIN_FARMACEUTICO)
class LoteControllerTest {

  static final String LOGIN_FARMACEUTICO = "farm.lotes";
  private static final String URL_LOTES = "/api/lotes";
  private static final String URL_LOTE_10 = "/api/lotes/10";
  private static final String NUMERO_LOTE = "L-2027-01";
  private static final String FABRICANTE = "Laboratório Central";
  private static final LocalDate VALIDADE = LocalDate.of(2027, 6, 30);
  private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 11, 28, 22, 0);

  @Autowired private MockMvc mockMvc;

  @MockitoBean private LoteService loteService;

  @Test
  void cadastrarRetorna201RepassandoUsuarioAutenticado() throws Exception {
    CriarLoteRequest esperado = new CriarLoteRequest(5L, NUMERO_LOTE, FABRICANTE, VALIDADE, 50);
    LoteResponse resposta = respostaPadrao();
    when(loteService.cadastrar(esperado, LOGIN_FARMACEUTICO)).thenReturn(resposta);

    String json =
        """
        {
          "produtoId": 5,
          "numeroLote": "L-2027-01",
          "fabricante": "Laboratório Central",
          "dataValidade": "2027-06-30",
          "quantidadeInicial": 50
        }
        """;

    mockMvc
        .perform(post(URL_LOTES).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(10))
        .andExpect(jsonPath("$.numeroLote").value(NUMERO_LOTE))
        .andExpect(jsonPath("$.quantidadeAtual").value(50));

    verify(loteService).cadastrar(esperado, LOGIN_FARMACEUTICO);
  }

  @Test
  void listarEBuscarPorIdRetornam200() throws Exception {
    LoteResponse resposta = respostaPadrao();
    when(loteService.listar(5L)).thenReturn(List.of(resposta));
    when(loteService.buscarPorId(10L)).thenReturn(resposta);

    mockMvc
        .perform(get(URL_LOTES).param("produtoId", "5"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value(10));

    mockMvc
        .perform(get(URL_LOTE_10))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(10))
        .andExpect(jsonPath("$.numeroLote").value(NUMERO_LOTE));
  }

  @Test
  void alterarRetorna200EDesativarRetorna204() throws Exception {
    LocalDate novaValidade = LocalDate.of(2028, 3, 15);
    AlterarLoteRequest esperado =
        new AlterarLoteRequest("L-2027-01-B", "Novo Fabricante", novaValidade);
    LoteResponse resposta =
        new LoteResponse(
            10L, 5L, "Dipirona", "L-2027-01-B", "Novo Fabricante", novaValidade, 50, ENTRADA, true);
    when(loteService.alterar(10L, esperado)).thenReturn(resposta);

    String json =
        """
        {
          "numeroLote": "L-2027-01-B",
          "fabricante": "Novo Fabricante",
          "dataValidade": "2028-03-15"
        }
        """;

    mockMvc
        .perform(
            put(URL_LOTE_10).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.numeroLote").value("L-2027-01-B"))
        .andExpect(jsonPath("$.fabricante").value("Novo Fabricante"));

    mockMvc.perform(delete(URL_LOTE_10).with(csrf())).andExpect(status().isNoContent());

    verify(loteService).alterar(10L, esperado);
    verify(loteService).desativar(10L);
  }

  @Test
  void requisicaoInvalidaRetorna400ComCorpoPadronizadoSemAcionarService() throws Exception {
    String jsonInvalido =
        """
        {
          "produtoId": 5,
          "numeroLote": "   ",
          "fabricante": "Laboratório Central",
          "dataValidade": "2027-06-30",
          "quantidadeInicial": 0
        }
        """;

    mockMvc
        .perform(
            post(URL_LOTES)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonInvalido))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.mensagem").isNotEmpty());

    verifyNoInteractions(loteService);
  }

  private static LoteResponse respostaPadrao() {
    return new LoteResponse(
        10L, 5L, "Dipirona", NUMERO_LOTE, FABRICANTE, VALIDADE, 50, ENTRADA, true);
  }
}
