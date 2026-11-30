package com.esports.dto.response;

import java.util.List;

public record EquipeResponseDTO(
        Long id,
        String nome,
        List<MembroEquipeResponseDTO> membros
) {
}
