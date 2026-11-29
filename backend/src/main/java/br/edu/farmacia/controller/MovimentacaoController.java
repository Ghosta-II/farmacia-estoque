package br.edu.farmacia.controller;

import br.edu.farmacia.dto.EntradaEstoqueRequest;
import br.edu.farmacia.dto.EstornoRequest;
import br.edu.farmacia.dto.MovimentacaoResponse;
import br.edu.farmacia.dto.SaidaEstoqueRequest;
import br.edu.farmacia.service.MovimentacaoService;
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
public class MovimentacaoController {

  private final MovimentacaoService movimentacaoService;

  public MovimentacaoController(MovimentacaoService movimentacaoService) {
    this.movimentacaoService = movimentacaoService;
  }

  @PostMapping("/entradas")
  @ResponseStatus(HttpStatus.CREATED)
  public MovimentacaoResponse registrarEntrada(
      @Valid @RequestBody EntradaEstoqueRequest request, Principal principal) {
    return movimentacaoService.registrarEntrada(request, principal.getName());
  }

  @PostMapping("/saidas")
  @ResponseStatus(HttpStatus.CREATED)
  public List<MovimentacaoResponse> registrarSaida(
      @Valid @RequestBody SaidaEstoqueRequest request, Principal principal) {
    return movimentacaoService.registrarSaida(request, principal.getName());
  }

  @PostMapping("/{id}/estornos")
  @ResponseStatus(HttpStatus.CREATED)
  public MovimentacaoResponse registrarEstorno(
      @PathVariable Long id, @Valid @RequestBody EstornoRequest request, Principal principal) {
    return movimentacaoService.registrarEstorno(id, request, principal.getName());
  }
}
