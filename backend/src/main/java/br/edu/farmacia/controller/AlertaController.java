package br.edu.farmacia.controller;

import br.edu.farmacia.dto.AlertasResponse;
import br.edu.farmacia.service.AlertaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alertas")
@Tag(name = "Alertas", description = "Painel de validade dos lotes e reposição de produtos.")
public class AlertaController {

  private final AlertaService alertaService;

  public AlertaController(AlertaService alertaService) {
    this.alertaService = alertaService;
  }

  @GetMapping
  @Operation(
      summary = "Consultar alertas de validade e estoque",
      description =
          "Retorna quatro listas: lotes vencidos, lotes a vencer no prazo configurado "
              + "(30 dias), produtos ativos com saldo zero e produtos ativos abaixo ou igual ao "
              + "estoque mínimo. Perfis permitidos: AUXILIAR, FARMACEUTICO e FARMACEUTICO_RT.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Painel de alertas"),
    @ApiResponse(responseCode = "401", description = "Não autenticado", content = @Content),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissão", content = @Content)
  })
  public AlertasResponse consultar() {
    return alertaService.consultar();
  }
}
