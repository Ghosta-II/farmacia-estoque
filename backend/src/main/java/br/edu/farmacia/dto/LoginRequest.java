package br.edu.farmacia.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
    @Schema(description = "Login do usuário", example = "charles.oliveira") String login,
    @Schema(description = "Senha do usuário", example = "farmacia123") String senha) {}
