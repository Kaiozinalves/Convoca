package com.esports.dto.response;

import com.convoca.framework.domain.enums.StatusPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponseDTO(
        Long id,
        Long eventoId,
        Long usuarioId,
        String nomeUsuario,
        String apelidoUsuario,
        BigDecimal valor,
        StatusPagamento status,
        LocalDateTime criadoEm,
        LocalDateTime pagoEm
) {
}
