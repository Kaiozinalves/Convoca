package com.esports.dto.response;

import com.convoca.framework.domain.enums.StatusCheckIn;

import java.time.LocalDateTime;

public record CheckInResponseDTO(
        Long id,
        Long eventoId,
        Long usuarioId,
        StatusCheckIn status,
        LocalDateTime dataHoraCheckin
) {
}
