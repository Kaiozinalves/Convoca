package com.esports.service;

import com.convoca.framework.domain.Reconhecimento;
import com.convoca.framework.repository.ReconhecimentoRepository;
import com.convoca.framework.service.ServicoEvento;
import com.convoca.framework.service.ServicoGrupo;
import com.esports.domain.PerfilGamer;
import com.esports.dto.response.ReconhecimentoResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReconhecimentoService {

    private final ReconhecimentoRepository reconhecimentoRepository;
    private final ServicoEvento servicoEvento;
    private final ServicoGrupo servicoGrupo;

    public ReconhecimentoService(ReconhecimentoRepository reconhecimentoRepository,
                                 ServicoEvento servicoEvento,
                                 ServicoGrupo servicoGrupo) {
        this.reconhecimentoRepository = reconhecimentoRepository;
        this.servicoEvento = servicoEvento;
        this.servicoGrupo = servicoGrupo;
    }

    @Transactional(readOnly = true)
    public List<ReconhecimentoResponseDTO> listarDoEvento(Long eventoId, Long usuarioId) {
        var evento = servicoEvento.buscarEvento(eventoId);
        servicoGrupo.exigirParticipante(usuarioId, evento.getGrupo());
        return reconhecimentoRepository.findByEventoId(eventoId).stream()
                .map(this::paraResponse)
                .toList();
    }

    private ReconhecimentoResponseDTO paraResponse(Reconhecimento reconhecimento) {
        String nickname = null;
        if (reconhecimento.getVencedor().getPerfil() instanceof PerfilGamer perfil) {
            nickname = perfil.getNickname();
        }
        return new ReconhecimentoResponseDTO(
                reconhecimento.getId(),
                reconhecimento.getEvento().getId(),
                reconhecimento.getCategoria().getCodigo(),
                reconhecimento.getCategoria().getRotulo(),
                reconhecimento.getVencedor().getId(),
                reconhecimento.getVencedor().getUsuario().getId(),
                nickname);
    }
}
