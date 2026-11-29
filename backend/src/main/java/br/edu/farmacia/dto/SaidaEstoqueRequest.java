package br.edu.farmacia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SaidaEstoqueRequest(
    @NotNull(message = "O campo produtoId é obrigatório.") Long produtoId,
    @NotNull(message = "O campo quantidade é obrigatório.")
        @Positive(message = "O campo quantidade deve ser maior que zero.")
        Integer quantidade,
    @NotBlank(message = "O campo setorDestino é obrigatório.") String setorDestino,
    @NotNull(message = "O campo usuarioId é obrigatório.") Long usuarioId) {}
