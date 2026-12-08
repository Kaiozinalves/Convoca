package com.esports.dto.request;

import jakarta.validation.constraints.NotNull;

public record AcaoUsuarioRequestDTO(@NotNull Long usuarioId) {
}
