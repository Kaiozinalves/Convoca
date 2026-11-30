package com.esports.dto.request;

import com.esports.domain.RankCompetitivo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EntrarGrupoRequestDTO(
        @NotNull Long usuarioId,
        @NotBlank String codigoConvite,
        @NotBlank String nickname,
        @NotNull RankCompetitivo rank
) {
}
