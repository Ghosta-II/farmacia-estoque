package br.edu.farmacia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EstornoRequest(
    @NotBlank(message = "O campo motivo é obrigatório.") String motivo,
    @NotNull(message = "O campo usuarioId é obrigatório.") Long usuarioId) {}
