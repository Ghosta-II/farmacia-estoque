package br.edu.farmacia.dto;

import jakarta.validation.constraints.NotBlank;

public record EstornoRequest(@NotBlank(message = "O campo motivo é obrigatório.") String motivo) {}
