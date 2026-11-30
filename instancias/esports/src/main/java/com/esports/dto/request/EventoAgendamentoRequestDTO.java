package com.esports.dto.request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record EventoAgendamentoRequestDTO(
        @NotNull Long usuarioId,
        @NotNull LocalDate data,
        @NotNull LocalTime hora
) {
}
