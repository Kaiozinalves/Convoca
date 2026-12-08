package com.esports.service;

import com.convoca.framework.domain.Evento;
import com.convoca.framework.domain.Pagamento;
import com.convoca.framework.domain.Reconhecimento;
import com.convoca.framework.domain.enums.StatusPagamento;
import com.convoca.framework.exception.OperacaoInvalidaException;
import com.convoca.framework.exception.RecursoNaoEncontradoException;
import com.convoca.framework.repository.PagamentoRepository;
import com.convoca.framework.repository.ReconhecimentoRepository;
import com.convoca.framework.service.ServicoEvento;
import com.convoca.framework.service.ServicoGrupo;
import com.esports.domain.PerfilGamer;
import com.esports.domain.Premio;
import com.esports.domain.StatusPremio;
import com.esports.dto.response.PremioResponseDTO;
import com.esports.repository.PremioRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class PremioService {

    private static final String CATEGORIA_MVP = "mvp-noite";

    private final PremioRepository premioRepository;
    private final PagamentoRepository pagamentoRepository;
    private final ReconhecimentoRepository reconhecimentoRepository;
    private final ServicoEvento servicoEvento;
    private final ServicoGrupo servicoGrupo;

    public PremioService(PremioRepository premioRepository,
                         PagamentoRepository pagamentoRepository,
                         ReconhecimentoRepository reconhecimentoRepository,
                         ServicoEvento servicoEvento,
                         ServicoGrupo servicoGrupo) {
        this.premioRepository = premioRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.reconhecimentoRepository = reconhecimentoRepository;
        this.servicoEvento = servicoEvento;
        this.servicoGrupo = servicoGrupo;
    }

    @Transactional
    public List<PremioResponseDTO> distribuir(Long eventoId, Long adminId) {
        Evento evento = servicoEvento.buscarEvento(eventoId);
        servicoGrupo.exigirAdmin(adminId, evento.getGrupo());

        if (premioRepository.existsByEventoId(eventoId)) {
            return listarSemValidar(eventoId);
        }

        // A apuração também valida se o prazo de avaliações já terminou.
        servicoEvento.apurar(evento);

        List<Reconhecimento> vencedores = reconhecimentoRepository.findByEventoId(eventoId).stream()
                .filter(reconhecimento -> reconhecimento.getCategoria() != null
                        && CATEGORIA_MVP.equals(reconhecimento.getCategoria().getCodigo()))
                .sorted(Comparator.comparing(reconhecimento -> reconhecimento.getVencedor().getId()))
                .toList();
        if (vencedores.isEmpty()) {
            throw new OperacaoInvalidaException("Não há MVP apurado para receber o prêmio.");
        }

        BigDecimal totalPago = pagamentoRepository.findByEventoIdAndStatus(eventoId, StatusPagamento.PAGO)
                .stream()
                .map(Pagamento::getValor)
                .filter(valor -> valor != null && valor.signum() > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalPago.signum() <= 0) {
            throw new OperacaoInvalidaException("O prêmio só pode ser distribuído depois que houver inscrições pagas.");
        }

        long totalCentavos = totalPago.movePointRight(2).longValueExact();
        long centavosPorVencedor = totalCentavos / vencedores.size();
        long centavosRestantes = totalCentavos % vencedores.size();
        LocalDateTime agora = LocalDateTime.now();
        List<Premio> premios = new ArrayList<>();

        for (int i = 0; i < vencedores.size(); i++) {
            Reconhecimento reconhecimento = vencedores.get(i);
            long parteEmCentavos = centavosPorVencedor + (i < centavosRestantes ? 1 : 0);

            Premio premio = new Premio();
            premio.setEvento(evento);
            premio.setVencedor(reconhecimento.getVencedor());
            premio.setValor(BigDecimal.valueOf(parteEmCentavos, 2));
            premio.setStatus(StatusPremio.PENDENTE);
            premio.setCriadoEm(agora);
            premios.add(premio);
        }
        return premioRepository.saveAll(premios).stream().map(this::paraResponse).toList();
    }

    @Transactional
    public List<PremioResponseDTO> listar(Long eventoId, Long usuarioId) {
        Evento evento = servicoEvento.buscarEvento(eventoId);
        servicoGrupo.exigirParticipante(usuarioId, evento.getGrupo());
        return listarSemValidar(eventoId);
    }

    @Transactional
    public PremioResponseDTO confirmarPagamento(Long eventoId, Long premioId, Long adminId) {
        Premio premio = premioRepository.findById(premioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Prêmio não encontrado."));
        if (!Objects.equals(premio.getEvento().getId(), eventoId)) {
            throw new RecursoNaoEncontradoException("Prêmio não encontrado neste evento.");
        }
        servicoGrupo.exigirAdmin(adminId, premio.getEvento().getGrupo());
        premio.marcarComoPago();
        if (premio.getStatus() != StatusPremio.PAGO) {
            premio.marcarComoPago();
            premio = premioRepository.save(premio);
        }
        return paraResponse(premio);
    }

    private List<PremioResponseDTO> listarSemValidar(Long eventoId) {
        return premioRepository.findByEventoIdOrderByIdAsc(eventoId).stream()
                .map(this::paraResponse)
                .toList();
    }

    private PremioResponseDTO paraResponse(Premio premio) {
        String nickname = premio.getVencedor().getPerfil() instanceof PerfilGamer perfil
                ? perfil.getNickname() : null;
        return new PremioResponseDTO(
                premio.getId(), premio.getEvento().getId(), premio.getVencedor().getId(),
                premio.getVencedor().getUsuario().getId(), nickname, premio.getValor(),
                premio.getStatus(), premio.getCriadoEm(), premio.getPagoEm());
    }
}
