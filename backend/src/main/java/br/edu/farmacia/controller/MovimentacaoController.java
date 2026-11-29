package br.edu.farmacia.controller;

import br.edu.farmacia.dto.EntradaEstoqueRequest;
import br.edu.farmacia.dto.ErroResponse;
import br.edu.farmacia.dto.EstornoRequest;
import br.edu.farmacia.dto.MovimentacaoResponse;
import br.edu.farmacia.dto.SaidaEstoqueRequest;
import br.edu.farmacia.service.MovimentacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movimentacoes")
@Tag(
    name = "Movimentações",
    description = "Entradas, saídas por FEFO, estornos e consulta ao histórico.")
public class MovimentacaoController {

  private static final String PERFIS_ESTOQUE =
      "Perfis permitidos: AUXILIAR, FARMACEUTICO e FARMACEUTICO_RT.";
  private static final String DADOS_INVALIDOS = "Dados inválidos";
  private static final String NAO_AUTENTICADO = "Não autenticado";
  private static final String SEM_PERMISSAO = "Perfil sem permissão";

  private final MovimentacaoService movimentacaoService;

  public MovimentacaoController(MovimentacaoService movimentacaoService) {
    this.movimentacaoService = movimentacaoService;
  }

  @PostMapping("/entradas")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Registrar entrada em lote existente", description = PERFIS_ESTOQUE)
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Entrada registrada"),
    @ApiResponse(
        responseCode = "400",
        description = DADOS_INVALIDOS,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Lote não encontrado",
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(
        responseCode = "409",
        description = "Lote inativo",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public MovimentacaoResponse registrarEntrada(
      @Valid @RequestBody EntradaEstoqueRequest request, Principal principal) {
    return movimentacaoService.registrarEntrada(request, principal.getName());
  }

  @PostMapping("/saidas")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(
      summary = "Registrar saída por FEFO",
      description =
          "Consome automaticamente os lotes ativos e não vencidos do produto, do vencimento mais "
              + "próximo para o mais distante (desempate pela data de entrada). Pode gerar mais "
              + "de uma movimentação se a saída dividir entre lotes. "
              + PERFIS_ESTOQUE)
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Saída registrada"),
    @ApiResponse(
        responseCode = "400",
        description = DADOS_INVALIDOS,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Produto não encontrado",
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(
        responseCode = "409",
        description = "Saldo insuficiente ou apenas lotes vencidos disponíveis",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public List<MovimentacaoResponse> registrarSaida(
      @Valid @RequestBody SaidaEstoqueRequest request, Principal principal) {
    return movimentacaoService.registrarSaida(request, principal.getName());
  }

  @PostMapping("/{id}/estornos")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(
      summary = "Estornar movimentação",
      description =
          "Cria uma movimentação de ESTORNO revertendo o saldo no lote (sem apagar o registro "
              + "original). Não permite estornar um estorno nem estornar duas vezes. "
              + "Perfil permitido: somente FARMACEUTICO_RT.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Estorno registrado"),
    @ApiResponse(
        responseCode = "400",
        description = "Motivo inválido, não informado ou ID em formato inválido",
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(
        responseCode = "403",
        description = "Apenas FARMACEUTICO_RT pode estornar",
        content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Movimentação de origem não encontrada",
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(
        responseCode = "409",
        description =
            "Movimentação já estornada, estorno de estorno, lote inativo, saldo insuficiente ou "
                + "lote vencido",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public MovimentacaoResponse registrarEstorno(
      @Parameter(description = "ID da movimentação de origem") @PathVariable Long id,
      @Valid @RequestBody EstornoRequest request,
      Principal principal) {
    return movimentacaoService.registrarEstorno(id, request, principal.getName());
  }
}
