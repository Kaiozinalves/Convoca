package com.esports.controller;

import com.esports.dto.request.AcaoUsuarioRequestDTO;
import com.esports.dto.response.ReconhecimentoResponseDTO;
import com.esports.service.EventoEsportsService;
import com.esports.service.ReconhecimentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
@RequestMapping("/api/eventos/{eventoId}/reconhecimentos")
public class ReconhecimentoController {

    private final ReconhecimentoService reconhecimentoService;
    private final EventoEsportsService eventoService;

    public ReconhecimentoController(ReconhecimentoService reconhecimentoService,
                                    EventoEsportsService eventoService) {
        this.reconhecimentoService = reconhecimentoService;
        this.eventoService = eventoService;
    }

    @GetMapping
    public List<ReconhecimentoResponseDTO> listar(@PathVariable Long eventoId,
                                                 @RequestParam Long usuarioId) {
        return reconhecimentoService.listarDoEvento(eventoId, usuarioId);
    }

    @PostMapping("/apurar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apurar(@PathVariable Long eventoId,
                       @Valid @RequestBody AcaoUsuarioRequestDTO request) {
        eventoService.apurar(eventoId, request.usuarioId());
    }
}
