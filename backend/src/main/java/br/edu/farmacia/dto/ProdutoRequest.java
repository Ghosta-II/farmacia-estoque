package br.edu.farmacia.dto;

import br.edu.farmacia.entity.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProdutoRequest(
    @NotBlank(message = "O campo codigoInterno é obrigatório.")
        @Size(max = 30, message = "O campo codigoInterno deve ter no máximo 30 caracteres.")
        String codigoInterno,
    @NotBlank(message = "O campo nome é obrigatório.")
        @Size(max = 150, message = "O campo nome deve ter no máximo 150 caracteres.")
        String nome,
    @NotNull(message = "O campo categoria é obrigatório.") Categoria categoria,
    @NotBlank(message = "O campo formaApresentacao é obrigatório.")
        @Size(max = 60, message = "O campo formaApresentacao deve ter no máximo 60 caracteres.")
        String formaApresentacao,
    @Size(max = 60, message = "O campo concentracao deve ter no máximo 60 caracteres.")
        String concentracao,
    @NotBlank(message = "O campo unidadeMedida é obrigatório.")
        @Size(max = 30, message = "O campo unidadeMedida deve ter no máximo 30 caracteres.")
        String unidadeMedida,
    @NotNull(message = "O campo estoqueMinimo é obrigatório.")
        @PositiveOrZero(message = "O campo estoqueMinimo não pode ser negativo.")
        Integer estoqueMinimo) {}
