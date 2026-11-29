package br.edu.farmacia.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EstornoRequest(
    @NotBlank(message = "O campo motivo é obrigatório.")
        @Size(max = 255, message = "O campo motivo deve ter no máximo 255 caracteres.")
        @Schema(description = "Justificativa do estorno", example = "Quantidade digitada errada")
        String motivo) {}
