package br.edu.farmacia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CriarLoteRequest(
    @NotNull(message = "O campo produtoId é obrigatório.") Long produtoId,
    @NotBlank(message = "O campo numeroLote é obrigatório.")
        @Size(max = 60, message = "O campo numeroLote deve ter no máximo 60 caracteres.")
        String numeroLote,
    @NotBlank(message = "O campo fabricante é obrigatório.")
        @Size(max = 150, message = "O campo fabricante deve ter no máximo 150 caracteres.")
        String fabricante,
    @NotNull(message = "O campo dataValidade é obrigatório.") LocalDate dataValidade,
    @NotNull(message = "O campo quantidadeInicial é obrigatório.")
        @Positive(message = "O campo quantidadeInicial deve ser maior que zero.")
        Integer quantidadeInicial) {}
