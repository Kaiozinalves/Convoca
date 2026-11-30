package com.esports.dto.response;

import com.convoca.framework.domain.enums.StatusEvento;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventoResponseDTO(
        Long id,
        Long grupoId,
        LocalDate data,
        LocalTime hora,
        StatusEvento status
) {
}
