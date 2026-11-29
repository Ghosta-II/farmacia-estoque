package br.edu.farmacia.controller;

import br.edu.farmacia.dto.AlterarLoteRequest;
import br.edu.farmacia.dto.CriarLoteRequest;
import br.edu.farmacia.dto.LoteResponse;
import br.edu.farmacia.service.LoteService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lotes")
public class LoteController {

  private final LoteService loteService;

  public LoteController(LoteService loteService) {
    this.loteService = loteService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LoteResponse cadastrar(@Valid @RequestBody CriarLoteRequest request, Principal principal) {
    return loteService.cadastrar(request, principal.getName());
  }

  @GetMapping
  public List<LoteResponse> listar(@RequestParam(required = false) Long produtoId) {
    return loteService.listar(produtoId);
  }

  @GetMapping("/{id}")
  public LoteResponse buscarPorId(@PathVariable Long id) {
    return loteService.buscarPorId(id);
  }

  @PutMapping("/{id}")
  public LoteResponse alterar(
      @PathVariable Long id, @Valid @RequestBody AlterarLoteRequest request) {
    return loteService.alterar(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void desativar(@PathVariable Long id) {
    loteService.desativar(id);
  }
}
