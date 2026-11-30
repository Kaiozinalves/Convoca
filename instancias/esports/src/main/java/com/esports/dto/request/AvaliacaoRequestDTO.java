package com.esports.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Min;

public record AvaliacaoRequestDTO(
        @NotNull Long avaliadorId,
        @NotNull Long avaliadoId,
        @NotNull @Min(1) @Max(5) Integer nota,
        @Size(max = 1000) String comentario
) {
}
