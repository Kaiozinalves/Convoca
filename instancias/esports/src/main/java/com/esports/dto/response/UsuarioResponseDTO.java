package com.esports.dto.response;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String apelido,
        String email
) {
}
