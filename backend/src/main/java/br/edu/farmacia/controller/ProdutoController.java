package br.edu.farmacia.controller;

import br.edu.farmacia.dto.ErroResponse;
import br.edu.farmacia.dto.ProdutoRequest;
import br.edu.farmacia.dto.ProdutoResponse;
import br.edu.farmacia.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Produtos", description = "Cadastro e consulta de medicamentos e insumos.")
public class ProdutoController {

  private static final String PERFIS_GERENCIA =
      "Perfis permitidos: FARMACEUTICO e FARMACEUTICO_RT.";
  private static final String PERFIS_CONSULTA =
      "Perfis permitidos: AUXILIAR, FARMACEUTICO e FARMACEUTICO_RT.";
  private static final String DADOS_INVALIDOS = "Dados inválidos";
  private static final String PARAMETRO_INVALIDO = "Parâmetro em formato inválido";
  private static final String NAO_AUTENTICADO = "Não autenticado";
  private static final String SEM_PERMISSAO = "Perfil sem permissão";
  private static final String PRODUTO_NAO_ENCONTRADO = "Produto não encontrado";
  private static final String ID_PRODUTO = "ID do produto";

  private final ProdutoService produtoService;

  public ProdutoController(ProdutoService produtoService) {
    this.produtoService = produtoService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Cadastrar produto", description = PERFIS_GERENCIA)
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Produto cadastrado"),
    @ApiResponse(
        responseCode = "400",
        description = DADOS_INVALIDOS,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "Já existe produto com o código interno informado",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public ProdutoResponse cadastrar(@Valid @RequestBody ProdutoRequest request) {
    return produtoService.cadastrar(request);
  }

  @GetMapping
  @Operation(
      summary = "Listar produtos",
      description = "Lista produtos em ordem alfabética. " + PERFIS_CONSULTA)
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Lista de produtos"),
    @ApiResponse(
        responseCode = "400",
        description = PARAMETRO_INVALIDO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content)
  })
  public List<ProdutoResponse> listar(
      @Parameter(description = "Filtra por status ativo (true) ou inativo (false). Opcional.")
          @RequestParam(required = false)
          Boolean ativo) {
    return produtoService.listar(ativo);
  }

  @GetMapping("/{id}")
  @Operation(summary = "Buscar produto por ID", description = PERFIS_CONSULTA)
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Produto encontrado"),
    @ApiResponse(
        responseCode = "400",
        description = PARAMETRO_INVALIDO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = PRODUTO_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public ProdutoResponse buscarPorId(@Parameter(description = ID_PRODUTO) @PathVariable Long id) {
    return produtoService.buscarPorId(id);
  }

  @PutMapping("/{id}")
  @Operation(summary = "Alterar produto", description = PERFIS_GERENCIA)
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Produto atualizado"),
    @ApiResponse(
        responseCode = "400",
        description = DADOS_INVALIDOS,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = PRODUTO_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(
        responseCode = "409",
        description = "Código interno já pertence a outro produto",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public ProdutoResponse alterar(
      @Parameter(description = ID_PRODUTO) @PathVariable Long id,
      @Valid @RequestBody ProdutoRequest request) {
    return produtoService.alterar(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(
      summary = "Desativar produto",
      description =
          "Desativa logicamente o produto (não apaga do banco para preservar o histórico). "
              + PERFIS_GERENCIA)
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Produto desativado", content = @Content),
    @ApiResponse(
        responseCode = "400",
        description = PARAMETRO_INVALIDO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = PRODUTO_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public void desativar(@Parameter(description = ID_PRODUTO) @PathVariable Long id) {
    produtoService.desativar(id);
  }
}
