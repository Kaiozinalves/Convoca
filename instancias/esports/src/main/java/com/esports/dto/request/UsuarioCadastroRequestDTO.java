package com.esports.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UsuarioCadastroRequestDTO(
        @NotBlank String nome,
        String apelido,
        @NotBlank @Email String email,
        @NotBlank String senha
) {
}
