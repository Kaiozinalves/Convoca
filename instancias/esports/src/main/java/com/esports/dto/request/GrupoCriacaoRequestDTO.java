package com.esports.dto.request;

import com.esports.domain.RankCompetitivo;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record GrupoCriacaoRequestDTO(
        @NotNull Long fundadorId,
        @NotBlank String nome,
        @NotBlank String jogo,
        @DecimalMin("0.00") BigDecimal valorInscricao,
        @Min(2) Integer quantidadeEquipes,
        @NotBlank String nicknameFundador,
        @NotNull RankCompetitivo rankFundador
) {
}
