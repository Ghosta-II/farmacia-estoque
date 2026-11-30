package br.edu.farmacia.dto;

import br.edu.farmacia.entity.Perfil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// O login não está aqui de propósito: depois de criada a conta, ele não muda.
public record AlterarUsuarioRequest(
    @NotBlank(message = "O campo nomeCompleto é obrigatório.")
        @Size(max = 150, message = "O campo nomeCompleto deve ter no máximo 150 caracteres.")
        String nomeCompleto,
    @NotNull(message = "O campo perfil é obrigatório.") Perfil perfil) {}
