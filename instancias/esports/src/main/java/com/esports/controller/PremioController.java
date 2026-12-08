package com.esports.controller;

import com.esports.dto.request.AcaoUsuarioRequestDTO;
import com.esports.dto.response.PremioResponseDTO;
import com.esports.service.PremioService;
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
@RequestMapping("/api/eventos/{eventoId}/premios")
public class PremioController {

    private final PremioService premioService;

    public PremioController(PremioService premioService) {
        this.premioService = premioService;
    }

    @GetMapping
    public List<PremioResponseDTO> listar(@PathVariable Long eventoId,
                                         @RequestParam Long usuarioId) {
        return premioService.listar(eventoId, usuarioId);
    }

    @PostMapping("/distribuir")
    @ResponseStatus(HttpStatus.CREATED)
    public List<PremioResponseDTO> distribuir(@PathVariable Long eventoId,
                                             @Valid @RequestBody AcaoUsuarioRequestDTO request) {
        return premioService.distribuir(eventoId, request.usuarioId());
    }

    @PostMapping("/{premioId}/confirmar")
    public PremioResponseDTO confirmar(@PathVariable Long eventoId,
                                       @PathVariable Long premioId,
                                       @Valid @RequestBody AcaoUsuarioRequestDTO request) {
        return premioService.confirmarPagamento(eventoId, premioId, request.usuarioId());
    }
}
