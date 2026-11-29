package br.edu.farmacia.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.farmacia.domain.TipoMovimentacao;
import br.edu.farmacia.dto.EntradaEstoqueRequest;
import br.edu.farmacia.dto.EstornoRequest;
import br.edu.farmacia.dto.MovimentacaoResponse;
import br.edu.farmacia.dto.SaidaEstoqueRequest;
import br.edu.farmacia.service.MovimentacaoService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MovimentacaoController.class)
@WithMockUser(username = MovimentacaoControllerTest.LOGIN_FARMACEUTICO)
class MovimentacaoControllerTest {

  static final String LOGIN_FARMACEUTICO = "carlos.farmaceutico";
  private static final String LOGIN_RT = "elena.rt";
  private static final String PRODUTO_DIPIRONA = "Dipirona";
  private static final String SETOR_UTI = "UTI Adulto";
  private static final String USUARIO_CARLOS = "Carlos";
  private static final String MOTIVO_DUPLICADO = "Lançamento duplicado";
  private static final LocalDateTime REGISTRO_FIXO = LocalDateTime.of(2026, 11, 28, 21, 0);

  @Autowired private MockMvc mockMvc;

  @MockitoBean private MovimentacaoService movimentacaoService;

  @Test
  void registrarEntradaRetorna201ComDadosDaMovimentacao() throws Exception {
    EntradaEstoqueRequest esperado = new EntradaEstoqueRequest(10L, 25);
    MovimentacaoResponse resposta =
        new MovimentacaoResponse(
            1L,
            TipoMovimentacao.ENTRADA,
            25,
            10L,
            "L-2026-01",
            5L,
            PRODUTO_DIPIRONA,
            null,
            null,
            null,
            3L,
            USUARIO_CARLOS,
            REGISTRO_FIXO);
    when(movimentacaoService.registrarEntrada(esperado, LOGIN_FARMACEUTICO)).thenReturn(resposta);

    String json =
        """
        {
          "loteId": 10,
          "quantidade": 25
        }
        """;

    mockMvc
        .perform(
            post("/api/movimentacoes/entradas")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.tipo").value("ENTRADA"))
        .andExpect(jsonPath("$.quantidade").value(25))
        .andExpect(jsonPath("$.loteId").value(10))
        .andExpect(jsonPath("$.registradoPorId").value(3));

    verify(movimentacaoService).registrarEntrada(esperado, LOGIN_FARMACEUTICO);
  }

  @Test
  void registrarSaidaRetorna201ComListaDeMovimentacoesFefo() throws Exception {
    SaidaEstoqueRequest esperado = new SaidaEstoqueRequest(5L, 40, SETOR_UTI);
    MovimentacaoResponse item1 =
        new MovimentacaoResponse(
            2L,
            TipoMovimentacao.SAIDA,
            25,
            10L,
            "L-01",
            5L,
            PRODUTO_DIPIRONA,
            SETOR_UTI,
            null,
            null,
            3L,
            USUARIO_CARLOS,
            REGISTRO_FIXO);
    MovimentacaoResponse item2 =
        new MovimentacaoResponse(
            3L,
            TipoMovimentacao.SAIDA,
            15,
            11L,
            "L-02",
            5L,
            PRODUTO_DIPIRONA,
            SETOR_UTI,
            null,
            null,
            3L,
            USUARIO_CARLOS,
            REGISTRO_FIXO);
    when(movimentacaoService.registrarSaida(esperado, LOGIN_FARMACEUTICO))
        .thenReturn(List.of(item1, item2));

    String json =
        """
        {
          "produtoId": 5,
          "quantidade": 40,
          "setorDestino": "UTI Adulto"
        }
        """;

    mockMvc
        .perform(
            post("/api/movimentacoes/saidas")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].loteId").value(10))
        .andExpect(jsonPath("$[0].quantidade").value(25))
        .andExpect(jsonPath("$[1].loteId").value(11))
        .andExpect(jsonPath("$[1].quantidade").value(15));

    verify(movimentacaoService).registrarSaida(esperado, LOGIN_FARMACEUTICO);
  }

  @Test
  @WithMockUser(username = LOGIN_RT)
  void registrarEstornoRetorna201ComMovimentacaoDeEstorno() throws Exception {
    EstornoRequest esperado = new EstornoRequest(MOTIVO_DUPLICADO);
    MovimentacaoResponse resposta =
        new MovimentacaoResponse(
            9L,
            TipoMovimentacao.ESTORNO,
            20,
            10L,
            "L-01",
            5L,
            PRODUTO_DIPIRONA,
            null,
            2L,
            MOTIVO_DUPLICADO,
            4L,
            "Elena RT",
            REGISTRO_FIXO);
    when(movimentacaoService.registrarEstorno(2L, esperado, LOGIN_RT)).thenReturn(resposta);

    String json =
        """
        {
          "motivo": "Lançamento duplicado"
        }
        """;

    mockMvc
        .perform(
            post("/api/movimentacoes/2/estornos")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(9))
        .andExpect(jsonPath("$.tipo").value("ESTORNO"))
        .andExpect(jsonPath("$.movimentacaoOrigemId").value(2))
        .andExpect(jsonPath("$.motivo").value(MOTIVO_DUPLICADO));

    verify(movimentacaoService).registrarEstorno(2L, esperado, LOGIN_RT);
  }

  @Test
  void requisicoesInvalidasRetornam400SemAcionarService() throws Exception {
    String jsonInvalido =
        """
        {
          "produtoId": 5,
          "quantidade": 0,
          "setorDestino": "   "
        }
        """;

    mockMvc
        .perform(
            post("/api/movimentacoes/saidas")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonInvalido))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(movimentacaoService);
  }
}
