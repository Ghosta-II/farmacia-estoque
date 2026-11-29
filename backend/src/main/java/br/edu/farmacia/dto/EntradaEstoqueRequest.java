package br.edu.farmacia.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EntradaEstoqueRequest(
    @NotNull(message = "O campo loteId é obrigatório.") Long loteId,
    @NotNull(message = "O campo quantidade é obrigatório.")
        @Positive(message = "O campo quantidade deve ser maior que zero.")
        Integer quantidade,
    @NotNull(message = "O campo usuarioId é obrigatório.") Long usuarioId) {}
