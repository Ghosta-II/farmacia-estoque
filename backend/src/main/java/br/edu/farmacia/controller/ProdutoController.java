package br.edu.farmacia.controller;

import br.edu.farmacia.dto.ProdutoRequest;
import br.edu.farmacia.dto.ProdutoResponse;
import br.edu.farmacia.service.ProdutoService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/produtos")
public class ProdutoController {

  private final ProdutoService produtoService;

  public ProdutoController(ProdutoService produtoService) {
    this.produtoService = produtoService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ProdutoResponse cadastrar(@Valid @RequestBody ProdutoRequest request) {
    return produtoService.cadastrar(request);
  }

  @GetMapping
  public List<ProdutoResponse> listar(@RequestParam(required = false) Boolean ativo) {
    return produtoService.listar(ativo);
  }

  @GetMapping("/{id}")
  public ProdutoResponse buscarPorId(@PathVariable Long id) {
    return produtoService.buscarPorId(id);
  }

  @PutMapping("/{id}")
  public ProdutoResponse alterar(
      @PathVariable Long id, @Valid @RequestBody ProdutoRequest request) {
    return produtoService.alterar(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void desativar(@PathVariable Long id) {
    produtoService.desativar(id);
  }
}
