package br.edu.farmacia.controller;

import br.edu.farmacia.domain.TipoMovimentacao;
import br.edu.farmacia.dto.ErroResponse;
import br.edu.farmacia.dto.MovimentacaoResponse;
import br.edu.farmacia.service.HistoricoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Histórico: só consulta. Registrar entrada, saída e estorno continua no MovimentacaoController.
@RestController
@RequestMapping("/api/movimentacoes")
@Tag(
    name = "Movimentações",
    description = "Entradas, saídas por FEFO, estornos e consulta ao histórico.")
public class HistoricoController {

  private final HistoricoService historicoService;

  public HistoricoController(HistoricoService historicoService) {
    this.historicoService = historicoService;
  }

  // Todos os filtros são opcionais. As datas vêm no formato 2026-11-29.
  @GetMapping
  @Operation(
      summary = "Consultar histórico de movimentações",
      description =
          "Retorna as movimentações da mais recente para a mais antiga, com filtros opcionais. "
              + "Perfis permitidos: AUXILIAR, FARMACEUTICO e FARMACEUTICO_RT.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Histórico de movimentações"),
    @ApiResponse(
        responseCode = "400",
        description = "Filtro com formato inválido (ex.: data fora de AAAA-MM-DD ou tipo inválido)",
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissão", content = @Content)
  })
  public List<MovimentacaoResponse> listar(
      @Parameter(description = "Filtrar por ID do produto") @RequestParam(required = false)
          Long produtoId,
      @Parameter(description = "Filtrar por ID do lote") @RequestParam(required = false)
          Long loteId,
      @Parameter(description = "Filtrar por tipo: ENTRADA, SAIDA ou ESTORNO")
          @RequestParam(required = false)
          TipoMovimentacao tipo,
      @Parameter(description = "Data inicial no formato AAAA-MM-DD", example = "2026-11-01")
          @RequestParam(required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate inicio,
      @Parameter(description = "Data final no formato AAAA-MM-DD", example = "2026-11-30")
          @RequestParam(required = false)
          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate fim) {
    return historicoService.listar(produtoId, loteId, tipo, inicio, fim);
  }
}
