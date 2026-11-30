package com.esports.dto.response;

import java.math.BigDecimal;

public record GrupoResponseDTO(
        Long id,
        String nome,
        String codigoConvite,
        String jogo,
        BigDecimal valorInscricao,
        Integer quantidadeEquipes
) {
}
