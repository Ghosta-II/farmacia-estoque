package br.edu.farmacia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrocarSenhaRequest(
    @NotBlank(message = "O campo senha é obrigatório.")
        @Size(min = 8, max = 30, message = "O campo senha deve ter de 8 a 30 caracteres.")
        String senha) {}
