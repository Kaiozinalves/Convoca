package com.esports.dto.response;

import com.convoca.framework.domain.enums.StatusCheckIn;
import com.esports.domain.RankCompetitivo;

import java.time.LocalDateTime;

public record CheckInResponseDTO(
        Long id,
        Long eventoId,
        Long usuarioId,
        String nickname,
        RankCompetitivo rank,
        StatusCheckIn status,
        LocalDateTime dataHoraCheckin
) {
}
