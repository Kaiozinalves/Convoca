package com.esports.service;

import com.convoca.framework.domain.Avaliacao;
import com.convoca.framework.domain.CheckIn;
import com.convoca.framework.domain.Equipe;
import com.convoca.framework.domain.Evento;
import com.convoca.framework.domain.Grupo;
import com.convoca.framework.domain.Usuario;
import com.convoca.framework.domain.enums.StatusCheckIn;
import com.convoca.framework.repository.CheckInRepository;
import com.convoca.framework.repository.EquipeRepository;
import com.convoca.framework.repository.EventoRepository;
import com.convoca.framework.repository.GrupoRepository;
import com.convoca.framework.exception.RecursoNaoEncontradoException;
import com.convoca.framework.service.ServicoEvento;
import com.convoca.framework.service.ServicoGrupo;
import com.esports.domain.PerfilGamer;
import com.esports.dto.request.AvaliacaoRequestDTO;
import com.esports.dto.request.EventoAgendamentoRequestDTO;
import com.esports.dto.request.FinalizarEventoRequestDTO;
import com.esports.dto.response.AvaliacaoResponseDTO;
import com.esports.dto.response.CheckInResponseDTO;
import com.esports.dto.response.EquipeResponseDTO;
import com.esports.dto.response.EventoResponseDTO;
import com.esports.dto.response.MembroEquipeResponseDTO;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class EventoEsportsService {

    private final ServicoEvento servicoEvento;
    private final ServicoGrupo servicoGrupo;
    private final EventoRepository eventoRepository;
    private final GrupoRepository grupoRepository;
    private final CheckInRepository checkInRepository;
    private final EquipeRepository equipeRepository;

    public EventoEsportsService(ServicoEvento servicoEvento,
                                ServicoGrupo servicoGrupo,
                                EventoRepository eventoRepository,
                                GrupoRepository grupoRepository,
                                CheckInRepository checkInRepository,
                                EquipeRepository equipeRepository) {
        this.servicoEvento = servicoEvento;
        this.servicoGrupo = servicoGrupo;
        this.eventoRepository = eventoRepository;
        this.grupoRepository = grupoRepository;
        this.checkInRepository = checkInRepository;
        this.equipeRepository = equipeRepository;
    }

    @Transactional
    public EventoResponseDTO agendar(Long grupoId, EventoAgendamentoRequestDTO request) {
        Evento evento = servicoEvento.agendar(
                grupoId, request.usuarioId(), request.data(), request.hora(), null);
        return paraEventoResponse(evento);
    }

    @Transactional
    public List<EventoResponseDTO> listarDoGrupo(Long grupoId, Long usuarioId) {
        Grupo grupo = grupoRepository.findById(grupoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Grupo não encontrado."));
        servicoGrupo.exigirParticipante(usuarioId, grupo);
        return eventoRepository.findByGrupoIdOrderByIdDesc(grupoId).stream()
                .map(this::paraEventoResponse)
                .toList();
    }

    @Transactional
    public EventoResponseDTO buscar(Long eventoId, Long usuarioId) {
        Evento evento = servicoEvento.buscarEvento(eventoId);
        servicoGrupo.exigirParticipante(usuarioId, evento.getGrupo());
        return paraEventoResponse(evento);
    }

    @Transactional
    public CheckInResponseDTO confirmarPresenca(Long eventoId, Long usuarioId) {
        return paraCheckInResponse(servicoEvento.confirmarPresenca(eventoId, usuarioId));
    }

    @Transactional
    public void cancelarPresenca(Long eventoId, Long usuarioId) {
        Evento evento = servicoEvento.buscarEvento(eventoId);
        servicoGrupo.exigirParticipante(usuarioId, evento.getGrupo());
        servicoEvento.cancelarPresenca(eventoId, usuarioId);
    }

    @Transactional
    public List<CheckInResponseDTO> listarConfirmados(Long eventoId, Long usuarioId) {
        Evento evento = servicoEvento.buscarEvento(eventoId);
        servicoGrupo.exigirParticipante(usuarioId, evento.getGrupo());
        return checkInRepository.findByEventoIdAndStatus(eventoId,
                        StatusCheckIn.CONFIRMADO).stream()
                .map(this::paraCheckInResponse)
                .toList();
    }

    @Transactional
    public List<EquipeResponseDTO> fecharCheckIn(Long eventoId, Long adminId) {
        Evento evento = servicoEvento.buscarEvento(eventoId);
        servicoGrupo.exigirAdmin(adminId, evento.getGrupo());
        return servicoEvento.fecharCheckIn(evento).stream()
                .map(this::paraEquipeResponse)
                .toList();
    }

    @Transactional
    public List<EquipeResponseDTO> listarEquipes(Long eventoId, Long usuarioId) {
        Evento evento = servicoEvento.buscarEvento(eventoId);
        servicoGrupo.exigirParticipante(usuarioId, evento.getGrupo());
        return equipeRepository.findByEventoId(eventoId).stream()
                .map(this::paraEquipeResponse)
                .toList();
    }

    @Transactional
    public EventoResponseDTO iniciar(Long eventoId, Long adminId) {
        return paraEventoResponse(servicoEvento.iniciar(eventoId, adminId));
    }

    @Transactional
    public EventoResponseDTO finalizar(Long eventoId, FinalizarEventoRequestDTO request) {
        Evento finalizado = servicoEvento.finalizar(
                eventoId, request.usuarioId(), Set.of(), request.prazoAvaliacaoHoras());
        return paraEventoResponse(finalizado);
    }

    @Transactional
    public AvaliacaoResponseDTO avaliar(Long eventoId, AvaliacaoRequestDTO request) {
        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setAvaliador(referenciaUsuario(request.avaliadorId()));
        avaliacao.setAvaliado(referenciaUsuario(request.avaliadoId()));
        avaliacao.setNota(request.nota());
        avaliacao.setComentario(request.comentario());

        Avaliacao salva = servicoEvento.registrarAvaliacao(referenciaEvento(eventoId), avaliacao);
        return paraAvaliacaoResponse(salva);
    }

    @Transactional
    public void apurar(Long eventoId, Long adminId) {
        Evento evento = servicoEvento.buscarEvento(eventoId);
        servicoGrupo.exigirAdmin(adminId, evento.getGrupo());
        servicoEvento.apurar(evento);
    }

    private EventoResponseDTO paraEventoResponse(Evento evento) {
        return new EventoResponseDTO(evento.getId(), evento.getGrupo().getId(),
                evento.getData(), evento.getHora(), evento.getStatus());
    }

    private CheckInResponseDTO paraCheckInResponse(CheckIn checkIn) {
        PerfilGamer perfil = checkIn.getParticipante().getPerfil() instanceof PerfilGamer gamer
                ? gamer : null;
        return new CheckInResponseDTO(checkIn.getId(), checkIn.getEvento().getId(),
                checkIn.getUsuario().getId(), perfil == null ? null : perfil.getNickname(),
                perfil == null ? null : perfil.getRank(),
                checkIn.getStatus(), checkIn.getDataHoraCheckin());
    }

    private EquipeResponseDTO paraEquipeResponse(Equipe equipe) {
        List<MembroEquipeResponseDTO> membros = equipe.getMembros().stream()
                .map(checkIn -> {
                    PerfilGamer perfil = checkIn.getParticipante().getPerfil() instanceof PerfilGamer gamer
                            ? gamer : null;
                    return new MembroEquipeResponseDTO(
                            checkIn.getUsuario().getId(),
                            perfil == null ? null : perfil.getNickname(),
                            perfil == null ? null : perfil.getRank());
                })
                .toList();
        return new EquipeResponseDTO(equipe.getId(), equipe.getNome(), membros);
    }

    private AvaliacaoResponseDTO paraAvaliacaoResponse(Avaliacao avaliacao) {
        return new AvaliacaoResponseDTO(
                avaliacao.getId(), avaliacao.getEvento().getId(),
                avaliacao.getAvaliador().getId(), avaliacao.getAvaliado().getId(),
                avaliacao.getNota(), avaliacao.getComentario(), avaliacao.getDataAvaliacao());
    }

    private Evento referenciaEvento(Long eventoId) {
        Evento evento = new Evento();
        evento.setId(eventoId);
        return evento;
    }

    private Usuario referenciaUsuario(Long usuarioId) {
        Usuario usuario = new Usuario();
        usuario.setId(usuarioId);
        return usuario;
    }
}
