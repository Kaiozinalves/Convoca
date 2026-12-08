package com.esports.dto.response;

import com.esports.domain.StatusPremio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PremioResponseDTO(
        Long id,
        Long eventoId,
        Long vencedorParticipanteId,
        Long vencedorUsuarioId,
        String nicknameVencedor,
        BigDecimal valor,
        StatusPremio status,
        LocalDateTime criadoEm,
        LocalDateTime pagoEm
) {
}
