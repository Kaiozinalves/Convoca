package com.esports.dto.response;

import com.esports.domain.RankCompetitivo;

public record MembroEquipeResponseDTO(
        Long usuarioId,
        String nickname,
        RankCompetitivo rank
) {
}
