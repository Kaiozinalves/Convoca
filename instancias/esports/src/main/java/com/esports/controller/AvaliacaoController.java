package com.esports.controller;

import com.esports.dto.request.AvaliacaoRequestDTO;
import com.esports.dto.response.AvaliacaoResponseDTO;
import com.esports.service.EventoEsportsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/eventos/{eventoId}/avaliacoes")
public class AvaliacaoController {

    private final EventoEsportsService eventoService;

    public AvaliacaoController(EventoEsportsService eventoService) {
        this.eventoService = eventoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AvaliacaoResponseDTO avaliar(@PathVariable Long eventoId,
                                        @Valid @RequestBody AvaliacaoRequestDTO request) {
        return eventoService.avaliar(eventoId, request);
    }
}
