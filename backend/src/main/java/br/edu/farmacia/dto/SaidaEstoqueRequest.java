package br.edu.farmacia.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SaidaEstoqueRequest(
    @NotNull(message = "O campo produtoId é obrigatório.")
        @Schema(description = "ID do produto a ser retirado", example = "1")
        Long produtoId,
    @NotNull(message = "O campo quantidade é obrigatório.")
        @Positive(message = "O campo quantidade deve ser maior que zero.")
        @Schema(description = "Quantidade total solicitada", example = "20")
        Integer quantidade,
    @NotBlank(message = "O campo setorDestino é obrigatório.")
        @Size(max = 100, message = "O campo setorDestino deve ter no máximo 100 caracteres.")
        @Schema(description = "Setor hospitalar de destino", example = "UTI Adulto")
        String setorDestino) {}
