package com.esports.dto.response;

public record ReconhecimentoResponseDTO(
        Long id,
        Long eventoId,
        String categoriaCodigo,
        String categoriaRotulo,
        Long vencedorParticipanteId,
        Long vencedorUsuarioId,
        String nicknameVencedor
) {
}
