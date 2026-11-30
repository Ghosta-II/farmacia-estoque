package br.edu.farmacia.dto;

import br.edu.farmacia.entity.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// A senha chega aqui como foi digitada; quem a transforma em hash é o UsuarioService.
public record CriarUsuarioRequest(
    @NotBlank(message = "O campo nomeCompleto é obrigatório.")
        @Size(max = 150, message = "O campo nomeCompleto deve ter no máximo 150 caracteres.")
        String nomeCompleto,
    @NotBlank(message = "O campo login é obrigatório.")
        @Size(max = 60, message = "O campo login deve ter no máximo 60 caracteres.")
        String login,
    @NotBlank(message = "O campo senha é obrigatório.")
        @Size(min = 8, max = 30, message = "O campo senha deve ter de 8 a 30 caracteres.")
        String senha,
    @NotNull(message = "O campo perfil é obrigatório.") Perfil perfil) {}
