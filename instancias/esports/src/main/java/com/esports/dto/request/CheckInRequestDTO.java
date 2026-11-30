package com.esports.dto.request;

import jakarta.validation.constraints.NotNull;

public record CheckInRequestDTO(@NotNull Long usuarioId) {
}
