package com.esports.controller;

import com.esports.dto.request.AcaoUsuarioRequestDTO;
import com.esports.dto.request.CheckInRequestDTO;
import com.esports.dto.request.EventoAgendamentoRequestDTO;
import com.esports.dto.request.FinalizarEventoRequestDTO;
import com.esports.dto.response.CheckInResponseDTO;
import com.esports.dto.response.EquipeResponseDTO;
import com.esports.dto.response.EventoResponseDTO;
import com.esports.service.EventoEsportsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EventoController {

    private final EventoEsportsService eventoService;

    public EventoController(EventoEsportsService eventoService) {
        this.eventoService = eventoService;
    }

    @PostMapping("/grupos/{grupoId}/eventos")
    @ResponseStatus(HttpStatus.CREATED)
    public EventoResponseDTO agendar(@PathVariable Long grupoId,
                                     @Valid @RequestBody EventoAgendamentoRequestDTO request) {
        return eventoService.agendar(grupoId, request);
    }

    @GetMapping("/grupos/{grupoId}/eventos")
    public List<EventoResponseDTO> listarDoGrupo(@PathVariable Long grupoId,
                                                  @RequestParam Long usuarioId) {
        return eventoService.listarDoGrupo(grupoId, usuarioId);
    }

    @GetMapping("/eventos/{eventoId}")
    public EventoResponseDTO buscar(@PathVariable Long eventoId, @RequestParam Long usuarioId) {
        return eventoService.buscar(eventoId, usuarioId);
    }

    @PostMapping("/eventos/{eventoId}/checkins")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckInResponseDTO confirmarPresenca(@PathVariable Long eventoId,
                                                @Valid @RequestBody CheckInRequestDTO request) {
        return eventoService.confirmarPresenca(eventoId, request.usuarioId());
    }

    @DeleteMapping("/eventos/{eventoId}/checkins/{usuarioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelarPresenca(@PathVariable Long eventoId, @PathVariable Long usuarioId) {
        eventoService.cancelarPresenca(eventoId, usuarioId);
    }

    @GetMapping("/eventos/{eventoId}/checkins")
    public List<CheckInResponseDTO> listarConfirmados(@PathVariable Long eventoId,
                                                      @RequestParam Long usuarioId) {
        return eventoService.listarConfirmados(eventoId, usuarioId);
    }

    @GetMapping("/eventos/{eventoId}/equipes")
    public List<EquipeResponseDTO> listarEquipes(@PathVariable Long eventoId,
                                                 @RequestParam Long usuarioId) {
        return eventoService.listarEquipes(eventoId, usuarioId);
    }

    @PostMapping("/eventos/{eventoId}/fechar-checkin")
    public List<EquipeResponseDTO> fecharCheckIn(@PathVariable Long eventoId,
                                                 @Valid @RequestBody AcaoUsuarioRequestDTO request) {
        return eventoService.fecharCheckIn(eventoId, request.usuarioId());
    }

    @PostMapping("/eventos/{eventoId}/iniciar")
    public EventoResponseDTO iniciar(@PathVariable Long eventoId,
                                     @Valid @RequestBody AcaoUsuarioRequestDTO request) {
        return eventoService.iniciar(eventoId, request.usuarioId());
    }

    @PostMapping("/eventos/{eventoId}/finalizar")
    public EventoResponseDTO finalizar(@PathVariable Long eventoId,
                                       @Valid @RequestBody FinalizarEventoRequestDTO request) {
        return eventoService.finalizar(eventoId, request);
    }

}
