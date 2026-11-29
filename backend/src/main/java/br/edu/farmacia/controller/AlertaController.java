package br.edu.farmacia.controller;

import br.edu.farmacia.dto.AlertasResponse;
import br.edu.farmacia.service.AlertaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alertas")
public class AlertaController {

  private final AlertaService alertaService;

  public AlertaController(AlertaService alertaService) {
    this.alertaService = alertaService;
  }

  @GetMapping
  public AlertasResponse consultar() {
    return alertaService.consultar();
  }
}
