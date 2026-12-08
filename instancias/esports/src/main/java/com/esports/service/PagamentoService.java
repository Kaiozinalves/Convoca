package com.esports.service;

import com.convoca.framework.domain.Evento;
import com.convoca.framework.domain.Pagamento;
import com.convoca.framework.domain.enums.StatusPagamento;
import com.convoca.framework.exception.OperacaoInvalidaException;
import com.convoca.framework.exception.RecursoNaoEncontradoException;
import com.convoca.framework.repository.PagamentoRepository;
import com.convoca.framework.service.ServicoEvento;
import com.convoca.framework.service.ServicoGrupo;
import com.esports.dto.response.PagamentoResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final ServicoEvento servicoEvento;
    private final ServicoGrupo servicoGrupo;

    public PagamentoService(PagamentoRepository pagamentoRepository,
                            ServicoEvento servicoEvento,
                            ServicoGrupo servicoGrupo) {
        this.pagamentoRepository = pagamentoRepository;
        this.servicoEvento = servicoEvento;
        this.servicoGrupo = servicoGrupo;
    }

    @Transactional(readOnly = true)
    public List<PagamentoResponseDTO> listarDoEvento(Long eventoId, Long usuarioId) {
        Evento evento = servicoEvento.buscarEvento(eventoId);
        servicoGrupo.exigirAdmin(usuarioId, evento.getGrupo());
        return pagamentoRepository.findByEventoId(eventoId).stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PagamentoResponseDTO> listarDoUsuario(Long usuarioId) {
        servicoGrupo.buscarUsuario(usuarioId);
        return pagamentoRepository.findByUsuarioId(usuarioId).stream()
                .map(this::paraResponse)
                .toList();
    }

    @Transactional
    public PagamentoResponseDTO confirmarRecebimento(Long pagamentoId, Long adminId) {
        Pagamento pagamento = pagamentoRepository.findById(pagamentoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento não encontrado."));
        servicoGrupo.exigirAdmin(adminId, pagamento.getEvento().getGrupo());
        if (pagamento.getStatus() == StatusPagamento.CANCELADO) {
            throw new OperacaoInvalidaException("Não é possível confirmar um pagamento cancelado.");
        }
        if (pagamento.getStatus() != StatusPagamento.PAGO) {
            pagamento.marcarComoPago();
            pagamento = pagamentoRepository.save(pagamento);
        }
        return paraResponse(pagamento);
    }

    private PagamentoResponseDTO paraResponse(Pagamento pagamento) {
        return new PagamentoResponseDTO(
                pagamento.getId(), pagamento.getEvento().getId(), pagamento.getUsuario().getId(),
                pagamento.getUsuario().getNome(), pagamento.getUsuario().getApelido(),
                pagamento.getValor(), pagamento.getStatus(), pagamento.getCriadoEm(), pagamento.getPagoEm());
    }
}
