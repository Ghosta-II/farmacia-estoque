package br.edu.farmacia.controller;

import br.edu.farmacia.dto.AlterarLoteRequest;
import br.edu.farmacia.dto.CriarLoteRequest;
import br.edu.farmacia.dto.ErroResponse;
import br.edu.farmacia.dto.LoteResponse;
import br.edu.farmacia.service.LoteService;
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
@Tag(name = "Lotes", description = "Controle de lotes, validade e saldo atual por lote.")
public class LoteController {

  private static final String PERFIS_GERENCIA =
      "Perfis permitidos: FARMACEUTICO e FARMACEUTICO_RT.";
  private static final String PERFIS_CONSULTA =
      "Perfis permitidos: AUXILIAR, FARMACEUTICO e FARMACEUTICO_RT.";
  private static final String DADOS_INVALIDOS = "Dados inválidos";
  private static final String PARAMETRO_INVALIDO = "Parâmetro em formato inválido";
  private static final String NAO_AUTENTICADO = "Não autenticado";
  private static final String SEM_PERMISSAO = "Perfil sem permissão";
  private static final String LOTE_NAO_ENCONTRADO = "Lote não encontrado";
  private static final String ID_LOTE = "ID do lote";

  private final LoteService loteService;

  public LoteController(LoteService loteService) {
    this.loteService = loteService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(
      summary = "Cadastrar lote novo",
      description =
          "Cria um lote para um produto ativo e registra automaticamente a movimentação de "
              + "ENTRADA inicial. "
              + PERFIS_GERENCIA)
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Lote cadastrado"),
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
        description = "Produto inativo ou número de lote já cadastrado para o produto",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public LoteResponse cadastrar(@Valid @RequestBody CriarLoteRequest request, Principal principal) {
    return loteService.cadastrar(request, principal.getName());
  }

  @GetMapping
  @Operation(
      summary = "Listar lotes",
      description =
          "Lista lotes ordenados pela data de validade (mais próxima primeiro). " + PERFIS_CONSULTA)
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Lista de lotes"),
    @ApiResponse(
        responseCode = "400",
        description = PARAMETRO_INVALIDO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Produto informado no filtro não encontrado",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public List<LoteResponse> listar(
      @Parameter(description = "ID do produto para filtrar os lotes. Opcional.")
          @RequestParam(required = false)
          Long produtoId) {
    return loteService.listar(produtoId);
  }

  @GetMapping("/{id}")
  @Operation(summary = "Buscar lote por ID", description = PERFIS_CONSULTA)
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Lote encontrado"),
    @ApiResponse(
        responseCode = "400",
        description = PARAMETRO_INVALIDO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = LOTE_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public LoteResponse buscarPorId(@Parameter(description = ID_LOTE) @PathVariable Long id) {
    return loteService.buscarPorId(id);
  }

  @PutMapping("/{id}")
  @Operation(
      summary = "Alterar dados do lote",
      description =
          "Altera número, fabricante e validade (a quantidade só muda por movimentação). "
              + PERFIS_GERENCIA)
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Lote atualizado"),
    @ApiResponse(
        responseCode = "400",
        description = DADOS_INVALIDOS,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = LOTE_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(
        responseCode = "409",
        description = "Número de lote já existe para o mesmo produto",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public LoteResponse alterar(
      @Parameter(description = ID_LOTE) @PathVariable Long id,
      @Valid @RequestBody AlterarLoteRequest request) {
    return loteService.alterar(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(
      summary = "Desativar lote",
      description =
          "Desativa logicamente o lote para impedir novas entradas/saídas. " + PERFIS_GERENCIA)
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Lote desativado", content = @Content),
    @ApiResponse(
        responseCode = "400",
        description = PARAMETRO_INVALIDO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class))),
    @ApiResponse(responseCode = "401", description = NAO_AUTENTICADO, content = @Content),
    @ApiResponse(responseCode = "403", description = SEM_PERMISSAO, content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = LOTE_NAO_ENCONTRADO,
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
  })
  public void desativar(@Parameter(description = ID_LOTE) @PathVariable Long id) {
    loteService.desativar(id);
  }
}
