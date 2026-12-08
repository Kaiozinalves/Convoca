package com.esports.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

public record ErroResponseDTO(
        LocalDateTime dataHora,
        String mensagem,
        Map<String, String> detalhes
) {
}
