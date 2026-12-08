package com.esports.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record FinalizarEventoRequestDTO(
        @NotNull Long usuarioId,
        @Min(1) @Max(168) int prazoAvaliacaoHoras
) {
}
