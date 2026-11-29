package br.edu.farmacia.controller;

import br.edu.farmacia.domain.TipoMovimentacao;
import br.edu.farmacia.dto.MovimentacaoResponse;
import br.edu.farmacia.service.HistoricoService;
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
public class HistoricoController {

  private final HistoricoService historicoService;

  public HistoricoController(HistoricoService historicoService) {
    this.historicoService = historicoService;
  }

  // Todos os filtros são opcionais. As datas vêm no formato 2026-11-29.
  @GetMapping
  public List<MovimentacaoResponse> listar(
      @RequestParam(required = false) Long produtoId,
      @RequestParam(required = false) Long loteId,
      @RequestParam(required = false) TipoMovimentacao tipo,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate inicio,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate fim) {
    return historicoService.listar(produtoId, loteId, tipo, inicio, fim);
  }
}
