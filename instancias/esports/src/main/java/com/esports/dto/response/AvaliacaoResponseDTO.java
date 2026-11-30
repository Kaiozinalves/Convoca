package com.esports.dto.response;

import java.time.LocalDateTime;

public record AvaliacaoResponseDTO(
        Long id,
        Long eventoId,
        Long avaliadorId,
        Long avaliadoId,
        Integer nota,
        String comentario,
        LocalDateTime dataAvaliacao
) {
}
